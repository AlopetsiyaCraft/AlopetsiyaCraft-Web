import { NextRequest, NextResponse } from "next/server";
import { and, eq } from "drizzle-orm";
import { checkBridgeKey } from "@/lib/bridge";
import { db } from "@/lib/db";
import { casinoSessions } from "@/lib/db/schema";
import { parseNonNegativeInt, parsePositiveInt } from "@/lib/casino";

const MAX_SESSIONS = 16;
const MAX_CHIPS = 1_000_000_000;

/**
 * POST /api/casino/session/heartbeat
 * Мост казино: обновляет последний известный стек активных сессий.
 * Нужен, чтобы после краша сервера вернуть игрокам хотя бы последний
 * сохранённый остаток, а не весь бай-ин и не ноль.
 *
 * Тело: { sessions:[{ id, currentChips }] }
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

    let updated = 0;
    for (const raw of rawSessions) {
      const id = parsePositiveInt(raw?.id, Number.MAX_SAFE_INTEGER);
      const currentChips = parseNonNegativeInt(raw?.currentChips, MAX_CHIPS);
      if (id === null || currentChips === null) continue;

      const result = await db
        .update(casinoSessions)
        .set({ currentChips, updatedAt: new Date() })
        .where(
          and(eq(casinoSessions.id, id), eq(casinoSessions.status, "active"))
        )
        .run();
      updated += result.rowsAffected;
    }

    return NextResponse.json({ ok: true, updated });
  } catch (error) {
    console.error("Casino heartbeat error:", error);
    return NextResponse.json(
      { ok: false, error: "Ошибка heartbeat казино" },
      { status: 500 }
    );
  }
}
