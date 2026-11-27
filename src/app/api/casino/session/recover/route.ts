import { NextRequest, NextResponse } from "next/server";
import { and, eq } from "drizzle-orm";
import { checkBridgeKey } from "@/lib/bridge";
import { db } from "@/lib/db";
import { casinoSessions } from "@/lib/db/schema";
import {
  CasinoError,
  closeSessionInTx,
  gameLabel,
  normalizeNickname,
} from "@/lib/casino";

/**
 * POST /api/casino/session/recover
 * Мост казино: вызывается модом при старте сервера. После краша или
 * перезапуска игровое состояние столов потеряно, поэтому все активные
 * сессии этого сервера закрываются по последнему heartbeat — игрок
 * получает обратно последний сохранённый стек.
 *
 * Тело: { serverId }
 */
export async function POST(request: NextRequest) {
  if (!checkBridgeKey(request.headers.get("x-api-key"))) {
    return NextResponse.json({ error: "Неверный ключ API" }, { status: 401 });
  }

  try {
    const body = await request.json().catch(() => null);
    const serverId = normalizeNickname(body?.serverId, 64);
    if (!serverId) {
      return NextResponse.json(
        { ok: false, error: "serverId обязателен" },
        { status: 400 }
      );
    }

    const sessions = await db.transaction(async (tx) => {
      const active = await tx
        .select()
        .from(casinoSessions)
        .where(
          and(
            eq(casinoSessions.serverId, serverId),
            eq(casinoSessions.status, "active")
          )
        )
        .all();

      const results: Array<{
        id: number;
        nickname: string;
        game: string;
        finalChips: number;
        chips: number | null;
      }> = [];

      for (const session of active) {
        const closed = await closeSessionInTx(
          tx,
          session,
          session.currentChips,
          "recovered",
          `Казино: восстановление после рестарта (${gameLabel(session.game)})`
        );
        if (!closed) continue;
        results.push({
          id: session.id,
          nickname: session.nickname,
          game: session.game,
          finalChips: session.currentChips,
          chips: closed.chips,
        });
      }

      return results;
    });

    return NextResponse.json({ ok: true, sessions });
  } catch (error) {
    if (error instanceof CasinoError) {
      return NextResponse.json(
        { ok: false, error: error.message },
        { status: error.status }
      );
    }
    console.error("Casino session recover error:", error);
    return NextResponse.json(
      { ok: false, error: "Ошибка восстановления сессий казино" },
      { status: 500 }
    );
  }
}
