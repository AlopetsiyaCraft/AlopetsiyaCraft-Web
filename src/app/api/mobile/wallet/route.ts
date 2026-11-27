import { NextRequest, NextResponse } from "next/server";
import { and, count, desc, eq, sql } from "drizzle-orm";
import { auth } from "@/lib/auth";
import { db } from "@/lib/db";
import { casinoSessions, walletLedger } from "@/lib/db/schema";
import { getWallet } from "@/lib/wallet";
import {
  parseLimit,
  parseOffset,
  type MobileWallet,
  type MobileWalletLedgerEntry,
} from "@/lib/mobileApi";

/**
 * GET /api/mobile/wallet?limit=50&offset=0 — балансы и история операций.
 *
 * Требует авторизацию. Те же поля, что показывает /wallet: валюта, сумма,
 * баланс после операции, причина и дата. Новые операции сверху, id —
 * тай-брейкер при одинаковом createdAt.
 */

const DEFAULT_LIMIT = 50;
const MAX_LIMIT = 100;

export async function GET(request: NextRequest) {
  try {
    const session = await auth();
    if (!session?.user?.id) {
      return NextResponse.json({ error: "Необходима авторизация" }, { status: 401 });
    }
    const userId = Number.parseInt(session.user.id, 10);
    if (!Number.isFinite(userId) || userId <= 0) {
      return NextResponse.json({ error: "Некорректная сессия" }, { status: 401 });
    }

    const limit = parseLimit(
      request.nextUrl.searchParams.get("limit"),
      DEFAULT_LIMIT,
      MAX_LIMIT
    );
    const offset = parseOffset(request.nextUrl.searchParams.get("offset"));

    const [wallet, rows, totalRow, casinoRow] = await Promise.all([
      getWallet(userId),
      db
        .select({
          id: walletLedger.id,
          currency: walletLedger.currency,
          amount: walletLedger.amount,
          balanceAfter: walletLedger.balanceAfter,
          reason: walletLedger.reason,
          createdAt: walletLedger.createdAt,
        })
        .from(walletLedger)
        .where(eq(walletLedger.userId, userId))
        .orderBy(desc(walletLedger.createdAt), desc(walletLedger.id))
        .limit(limit)
        .offset(offset)
        .all(),
      db
        .select({ total: count() })
        .from(walletLedger)
        .where(eq(walletLedger.userId, userId))
        .get(),
      db
        .select({
          total: sql<number>`coalesce(sum(${casinoSessions.currentChips}), 0)`,
        })
        .from(casinoSessions)
        .where(
          and(
            eq(casinoSessions.userId, userId),
            eq(casinoSessions.status, "active")
          )
        )
        .get(),
    ]);

    if (!wallet) {
      return NextResponse.json({ error: "Аккаунт не найден" }, { status: 404 });
    }

    const entries: MobileWalletLedgerEntry[] = rows.map((row) => ({
      id: row.id,
      currency: row.currency,
      amount: row.amount,
      balanceAfter: row.balanceAfter,
      reason: row.reason,
      createdAt: row.createdAt.toISOString(),
    }));

    const payload: MobileWallet = {
      bld: wallet.bld,
      chips: wallet.chips,
      inGameChips: casinoRow?.total ?? 0,
      entries,
      total: totalRow?.total ?? 0,
    };

    return NextResponse.json(payload, {
      headers: { "cache-control": "private, no-store", vary: "Cookie" },
    });
  } catch (error) {
    console.error("Mobile wallet error:", error);
    return NextResponse.json({ error: "Ошибка сервера" }, { status: 500 });
  }
}
