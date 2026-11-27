import { and, desc, eq, gte, sql } from "drizzle-orm";
import type { LibSQLDatabase } from "drizzle-orm/libsql";
import type * as schemaTypes from "@/lib/db/schema";
import { discRequests, users, walletLedger } from "@/lib/db/schema";
import { DISC_PRICE_BLD } from "@/lib/currency";

/**
 * Экономика аудио: покупка пластинок и возвраты.
 *
 * Правила денег на сайте:
 *   - списание — всегда условный UPDATE с `bld >= amount` и проверкой
 *     `rowsAffected`, иначе параллельные запросы уводят баланс в минус;
 *   - каждое движение пишется в wallet_ledger (это и есть история /wallet);
 *   - пока заявка в статусе pending, повторный запрос возвращает её же и не
 *     списывает деньги второй раз (см. uq_disc_requests_pending_track);
 *   - после выдачи (done) можно заказать новую копию — она снова стоит
 *     DISC_PRICE_BLD, количество копий не ограничено.
 */
export type EconomyDb = LibSQLDatabase<typeof schemaTypes>;

/** Незавершённая заявка: повторный запрос должен вернуть её, а не купить ещё. */
const PENDING_STATUS = "pending" as const;

/**
 * Меняет баланс BLD и пишет строку в wallet_ledger.
 * Отрицательный delta списывает не больше, чем есть на счету (в минус не уводит).
 * Возвращает баланс после операции.
 */
export async function adjustBld(
  database: EconomyDb,
  params: {
    userId: number;
    delta: number;
    reason: string;
    refType?: string | null;
    refId?: number | null;
  }
): Promise<number> {
  const { userId, delta, reason } = params;
  if (delta === 0) {
    const row = await database
      .select({ bld: users.bld })
      .from(users)
      .where(eq(users.id, userId))
      .get();
    return row?.bld ?? 0;
  }

  if (delta > 0) {
    await database
      .update(users)
      .set({ bld: sql`bld + ${delta}` })
      .where(eq(users.id, userId))
      .run();
    const row = await database
      .select({ bld: users.bld })
      .from(users)
      .where(eq(users.id, userId))
      .get();
    const balance = row?.bld ?? 0;
    await database
      .insert(walletLedger)
      .values({
        userId,
        currency: "bld",
        amount: delta,
        balanceAfter: balance,
        reason,
        refType: params.refType ?? null,
        refId: params.refId ?? null,
      })
      .run();
    return balance;
  }

  const amount = -delta;
  const before = await database
    .select({ bld: users.bld })
    .from(users)
    .where(eq(users.id, userId))
    .get();
  await database
    .update(users)
    .set({ bld: sql`bld - MIN(bld, ${amount})` })
    .where(eq(users.id, userId))
    .run();
  const after = await database
    .select({ bld: users.bld })
    .from(users)
    .where(eq(users.id, userId))
    .get();
  const balance = after?.bld ?? 0;
  const actual = Math.max(0, (before?.bld ?? 0) - balance);
  if (actual > 0) {
    await database
      .insert(walletLedger)
      .values({
        userId,
        currency: "bld",
        amount: -actual,
        balanceAfter: balance,
        reason,
        refType: params.refType ?? null,
        refId: params.refId ?? null,
      })
      .run();
  }
  return balance;
}

/**
 * alreadyOwned = true — вернули уже существующую pending-заявку, денег не
 * списали. false — создали новую заявку (первую покупку или ещё одну копию).
 */
export type DiscPurchaseResult =
  | { ok: true; requestId: number; alreadyOwned: boolean; balance: number }
  | { ok: false; error: string; status: number };

/**
 * Заказ пластинки: атомарное списание + запись в ledger + защита от дублей.
 *
 * Пока по треку есть pending-заявка, повторный запрос (например, после
 * таймаута или двойного клика) возвращает её id без второго списания.
 * Заявки done не блокируют новую покупку: после выдачи можно заказать ещё
 * одну копию, и каждая копия снова стоит DISC_PRICE_BLD.
 * Параллельные запросы дополнительно ловит частичный уникальный индекс
 * uq_disc_requests_pending_track; проигравший возвращает списанное.
 */
export async function purchaseDisc(
  database: EconomyDb,
  params: { userId: number; trackId: number; nickname: string }
): Promise<DiscPurchaseResult> {
  const { userId, trackId, nickname } = params;

  const existing = await database
    .select({ id: discRequests.id })
    .from(discRequests)
    .where(
      and(
        eq(discRequests.trackId, trackId),
        eq(discRequests.userId, userId),
        eq(discRequests.status, PENDING_STATUS)
      )
    )
    .orderBy(desc(discRequests.id))
    .limit(1)
    .get();

  if (existing) {
    const row = await database
      .select({ bld: users.bld })
      .from(users)
      .where(eq(users.id, userId))
      .get();
    return {
      ok: true,
      requestId: existing.id,
      alreadyOwned: true,
      balance: row?.bld ?? 0,
    };
  }

  // Списание только при достаточном балансе: параллельный запрос не уводит в минус.
  const charged = await database
    .update(users)
    .set({ bld: sql`bld - ${DISC_PRICE_BLD}` })
    .where(and(eq(users.id, userId), gte(users.bld, DISC_PRICE_BLD)))
    .run();

  if (charged.rowsAffected === 0) {
    return {
      ok: false,
      error: `Недостаточно болдов: пластинка стоит ${DISC_PRICE_BLD} BLD`,
      status: 402,
    };
  }

  let requestId: number;
  try {
    const inserted = await database
      .insert(discRequests)
      .values({ userId, trackId, nickname })
      .returning({ id: discRequests.id })
      .get();
    requestId = inserted.id;
  } catch (error) {
    // Гонка: пока шла наша покупка, по этому треку уже создали заявку.
    // Возвращаем списанное и отдаём существующую заявку.
    console.error("Disc request insert error:", error);
    const pending = await database
      .select({ id: discRequests.id })
      .from(discRequests)
      .where(
        and(
          eq(discRequests.trackId, trackId),
          eq(discRequests.userId, userId),
          eq(discRequests.status, PENDING_STATUS)
        )
      )
      .orderBy(desc(discRequests.id))
      .limit(1)
      .get();

    const balance = await adjustBld(database, {
      userId,
      delta: DISC_PRICE_BLD,
      reason: "Возврат за дублирующую заявку на пластинку",
      refType: "disc_request",
      refId: pending?.id ?? null,
    });

    if (pending) {
      return { ok: true, requestId: pending.id, alreadyOwned: true, balance };
    }
    return {
      ok: false,
      error: "Не удалось создать заявку — болды возвращены на баланс",
      status: 500,
    };
  }

  const balanceRow = await database
    .select({ bld: users.bld })
    .from(users)
    .where(eq(users.id, userId))
    .get();
  const balance = balanceRow?.bld ?? 0;

  try {
    await database
      .insert(walletLedger)
      .values({
        userId,
        currency: "bld",
        amount: -DISC_PRICE_BLD,
        balanceAfter: balance,
        reason: "Покупка пластинки",
        refType: "disc_request",
        refId: requestId,
      })
      .run();
  } catch (error) {
    // Не оставляем списание без записи в истории: отменяем заявку и возвращаем деньги.
    console.error("Disc ledger insert error:", error);
    const marked = await database
      .update(discRequests)
      .set({
        status: "failed",
        error: "Не удалось записать операцию",
        completedAt: new Date(),
      })
      .where(and(eq(discRequests.id, requestId), eq(discRequests.status, "pending")))
      .run();
    if (marked.rowsAffected > 0) {
      try {
        await adjustBld(database, {
          userId,
          delta: DISC_PRICE_BLD,
          reason: "Возврат за пластинку: операция не сохранилась",
          refType: "disc_request",
          refId: requestId,
        });
      } catch (refundError) {
        // Баланс уже мог быть возвращён до сбоя записи в историю — повторно
        // не начисляем, иначе получится лишняя эмиссия.
        console.error("Disc ledger refund error:", refundError);
      }
    }
    return {
      ok: false,
      error: "Не удалось сохранить покупку — болды возвращены на баланс",
      status: 500,
    };
  }

  return { ok: true, requestId, alreadyOwned: false, balance };
}

/**
 * Возврат BLD за все ещё не выданные заявки по треку (удаление трека).
 * Заявки атомарно переводим в failed одним UPDATE ... RETURNING — второй
 * параллельный вызов не получит те же строки и не вернёт деньги дважды.
 */
export async function refundPendingDiscsForTrack(
  database: EconomyDb,
  trackId: number,
  reason: string
): Promise<number> {
  const claimed = await database
    .update(discRequests)
    .set({ status: "failed", error: reason, completedAt: new Date() })
    .where(and(eq(discRequests.trackId, trackId), eq(discRequests.status, "pending")))
    .returning({ id: discRequests.id, userId: discRequests.userId })
    .all();

  for (const request of claimed) {
    await adjustBld(database, {
      userId: request.userId,
      delta: DISC_PRICE_BLD,
      reason: `Возврат за пластинку: ${reason}`,
      refType: "disc_request",
      refId: request.id,
    });
  }

  return claimed.length;
}
