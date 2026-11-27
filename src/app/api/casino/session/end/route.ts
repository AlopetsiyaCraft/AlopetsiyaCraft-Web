import { NextRequest, NextResponse } from "next/server";
import { eq } from "drizzle-orm";
import { checkBridgeKey } from "@/lib/bridge";
import { db } from "@/lib/db";
import { casinoSessions, users } from "@/lib/db/schema";
import {
  CasinoError,
  closeSessionInTx,
  gameLabel,
  parseNonNegativeInt,
  parsePositiveInt,
} from "@/lib/casino";

const MAX_SESSIONS = 16;
const MAX_CHIPS = 1_000_000_000;

interface EndResult {
  id: number;
  nickname: string;
  finalChips: number | null;
  chips: number | null;
  closed: boolean;
}

/**
 * POST /api/casino/session/end
 * Мост казино: закрывает сессии и возвращает остаток фишек на аккаунт.
 * Повторный вызов идемпотентен: закрытая сессия не начисляется второй раз.
 *
 * Тело: { sessions:[{ id, finalChips? }] }
 * Если finalChips не передан, берётся последний heartbeat (current_chips).
 */
export async function POST(request: NextRequest) {
  if (!checkBridgeKey(request.headers.get("x-api-key"))) {
    return NextResponse.json({ error: "Неверный ключ API" }, { status: 401 });
  }

  try {
    const body = await request.json().catch(() => null);
    const rawSessions = Array.isArray(body?.sessions) ? body.sessions : [];
    if (rawSessions.length < 1 || rawSessions.length > MAX_SESSIONS) {
      return NextResponse.json(
        { ok: false, error: `Нужно от 1 до ${MAX_SESSIONS} сессий` },
        { status: 400 }
      );
    }

    const results = await db.transaction(async (tx): Promise<EndResult[]> => {
      const out: EndResult[] = [];

      for (const raw of rawSessions) {
        const id = parsePositiveInt(raw?.id, Number.MAX_SAFE_INTEGER);
        if (id === null) continue;

        const session = await tx
          .select()
          .from(casinoSessions)
          .where(eq(casinoSessions.id, id))
          .get();

        if (!session) {
          out.push({
            id,
            nickname: "",
            finalChips: null,
            chips: null,
            closed: false,
          });
          continue;
        }

        if (session.status !== "active") {
          const user = await tx
            .select({ chips: users.chips })
            .from(users)
            .where(eq(users.id, session.userId))
            .get();
          out.push({
            id,
            nickname: session.nickname,
            finalChips: session.finalChips,
            chips: user?.chips ?? null,
            closed: true,
          });
          continue;
        }

        const requestedFinal =
          raw?.finalChips === undefined || raw?.finalChips === null
            ? session.currentChips
            : parseNonNegativeInt(raw.finalChips, MAX_CHIPS);
        if (requestedFinal === null) {
          throw new CasinoError(400, `Некорректный finalChips у сессии ${id}`);
        }

        const closed = await closeSessionInTx(
          tx,
          session,
          requestedFinal,
          "closed",
          `Казино: касса (${gameLabel(session.game)})`
        );

        if (!closed) {
          // Параллельный end/recover уже закрыл сессию — не начисляем повторно.
          const fresh = await tx
            .select()
            .from(casinoSessions)
            .where(eq(casinoSessions.id, id))
            .get();
          out.push({
            id,
            nickname: session.nickname,
            finalChips: fresh?.finalChips ?? session.finalChips,
            chips: null,
            closed: true,
          });
          continue;
        }

        out.push({
          id,
          nickname: session.nickname,
          finalChips: requestedFinal,
          chips: closed.chips,
          closed: true,
        });
      }

      return out;
    });

    return NextResponse.json({ ok: true, sessions: results });
  } catch (error) {
    if (error instanceof CasinoError) {
      return NextResponse.json(
        { ok: false, error: error.message },
        { status: error.status }
      );
    }
    console.error("Casino session end error:", error);
    return NextResponse.json(
      { ok: false, error: "Ошибка закрытия сессии казино" },
      { status: 500 }
    );
  }
}
