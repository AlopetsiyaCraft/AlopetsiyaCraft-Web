import { and, desc, eq, lt, sql } from "drizzle-orm";
import { db } from "./db";
import { casinoSessions, users, walletLedger } from "./db/schema";

export type CasinoGame = "blackjack" | "texas_holdem" | "durak";

export const CASINO_GAMES: readonly CasinoGame[] = [
  "blackjack",
  "texas_holdem",
  "durak",
];

export const CASINO_GAME_LABELS: Record<CasinoGame, string> = {
  blackjack: "Блэкджек",
  texas_holdem: "Техасский Холдем",
  durak: "Дурак",
};

/** Ошибка бизнес-логики казино; статус — HTTP-код, если понадобится. */
export class CasinoError extends Error {
  constructor(
    public readonly status: number,
    message: string
  ) {
    super(message);
    this.name = "CasinoError";
  }
}

export type CasinoSessionRow = typeof casinoSessions.$inferSelect;
type Tx = Parameters<Parameters<typeof db.transaction>[0]>[0];

export function isCasinoGame(value: unknown): value is CasinoGame {
  return typeof value === "string" && (CASINO_GAMES as readonly string[]).includes(value);
}

export function gameLabel(game: CasinoGame): string {
  return CASINO_GAME_LABELS[game] ?? game;
}

export function normalizeNickname(value: unknown, max = 32): string {
  return typeof value === "string" ? value.trim().slice(0, max) : "";
}

/** Целое положительное число в допустимом диапазоне. */
export function parsePositiveInt(value: unknown, max: number): number | null {
  const number = Number(value);
  if (!Number.isInteger(number) || number <= 0 || number > max) return null;
  return number;
}

/** Целое неотрицательное число в допустимом диапазоне (0 — допустим). */
export function parseNonNegativeInt(value: unknown, max: number): number | null {
  const number = Number(value);
  if (!Number.isInteger(number) || number < 0 || number > max) return null;
  return number;
}

/**
 * Закрывает активную сессию и возвращает остаток на аккаунт.
 *
 * Сначала атомарно «забираем» сессию условным UPDATE ... WHERE status='active':
 * при двух параллельных end/recover только один получит строку и начислит
 * фишки. Если начисление упадёт, транзакция откатит и claim, и баланс.
 */
export async function closeSessionInTx(
  tx: Tx,
  session: CasinoSessionRow,
  finalChips: number,
  status: "closed" | "recovered",
  reason: string
): Promise<{ chips: number; credited: boolean } | null> {
  if (!Number.isInteger(finalChips) || finalChips < 0) {
    throw new CasinoError(400, "Некорректный остаток фишек");
  }

  const claimed = await tx
    .update(casinoSessions)
    .set({
      status,
      finalChips,
      currentChips: finalChips,
      updatedAt: new Date(),
      closedAt: new Date(),
    })
    .where(
      and(eq(casinoSessions.id, session.id), eq(casinoSessions.status, "active"))
    )
    .returning({ id: casinoSessions.id })
    .get();

  if (!claimed) return null;

  const updated = await tx
    .update(users)
    .set({ chips: sql`${users.chips} + ${finalChips}` })
    .where(eq(users.id, session.userId))
    .returning({ chips: users.chips })
    .get();

  if (!updated) {
    throw new CasinoError(404, "Аккаунт сессии не найден");
  }

  if (finalChips !== 0) {
    await tx
      .insert(walletLedger)
      .values({
        userId: session.userId,
        currency: "chips",
        amount: finalChips,
        balanceAfter: updated.chips,
        reason,
        refType: "casino_session",
        refId: session.id,
      })
      .run();
  }

  return { chips: updated.chips, credited: finalChips !== 0 };
}

/**
 * Страховка от «зависших» сессий: если сервер упал и не прислал end,
 * сессия без heartbeat дольше 15 минут закрывается по последнему стеку.
 * Heartbeat отправляется раз в 30 секунд, так что живую игру это не заденет.
 */
export async function recoverStaleSessions(maxAgeMinutes = 15): Promise<number> {
  const cutoff = new Date(Date.now() - maxAgeMinutes * 60_000);

  return db.transaction(async (tx) => {
    const stale = await tx
      .select()
      .from(casinoSessions)
      .where(
        and(
          eq(casinoSessions.status, "active"),
          lt(casinoSessions.updatedAt, cutoff)
        )
      )
      .all();

    let closed = 0;
    for (const session of stale) {
      const result = await closeSessionInTx(
        tx,
        session,
        session.currentChips,
        "recovered",
        `Казино: восстановление сессии (${gameLabel(session.game)})`
      );
      if (result) closed += 1;
    }
    return closed;
  });
}

export async function activeCasinoSessionsForUser(userId: number) {
  return db
    .select()
    .from(casinoSessions)
    .where(
      and(eq(casinoSessions.userId, userId), eq(casinoSessions.status, "active"))
    )
    .orderBy(desc(casinoSessions.startedAt))
    .all();
}

export function casinoSessionTotal(sessions: CasinoSessionRow[]): number {
  return sessions.reduce((sum, session) => sum + (session.currentChips ?? 0), 0);
}
