import { NextResponse } from "next/server";
import { auth } from "@/lib/auth";
import {
  activeCasinoSessionsForUser,
  casinoSessionTotal,
  recoverStaleSessions,
} from "@/lib/casino";

/**
 * GET /api/wallet/sessions — активные кассы казино текущего игрока.
 * Нужны для карточки «Фишки в игре» в кошельке и мобильном приложении.
 */
export async function GET() {
  try {
    const session = await auth();
    if (!session?.user?.id) {
      return NextResponse.json({ error: "Необходима авторизация" }, { status: 401 });
    }
    const userId = parseInt(session.user.id, 10);
    if (!Number.isFinite(userId) || userId <= 0) {
      return NextResponse.json({ error: "Некорректная сессия" }, { status: 401 });
    }

    // Если сервер упал, сессии без heartbeat закрываются по последнему стеку.
    await recoverStaleSessions().catch((error) => {
      console.error("Casino stale recovery error:", error);
    });

    const sessions = await activeCasinoSessionsForUser(userId);
    return NextResponse.json(
      {
        sessions: sessions.map((row) => ({
          id: row.id,
          game: row.game,
          buyIn: row.buyIn,
          currentChips: row.currentChips,
          startedAt: row.startedAt.toISOString(),
          updatedAt: row.updatedAt.toISOString(),
        })),
        inGameChips: casinoSessionTotal(sessions),
      },
      { headers: { "cache-control": "private, no-store", vary: "Cookie" } }
    );
  } catch (error) {
    console.error("Wallet sessions error:", error);
    return NextResponse.json({ error: "Ошибка сервера" }, { status: 500 });
  }
}
