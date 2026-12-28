import { NextRequest, NextResponse } from "next/server";
import { sql } from "drizzle-orm";
import { db } from "@/lib/db";
import { users } from "@/lib/db/schema";
import { checkBridgeKey } from "@/lib/bridge";
import { applyActivePetSelection, loadActivePetPlayers } from "@/lib/pets";

/**
 * GET /api/pets/active — выбор активных питомцев для серверного мода.
 * POST /api/pets/active — тот же выбор из игровых команд /pet.
 * Оба требуют x-api-key = CHAT_API_KEY.
 */
export async function GET(request: NextRequest) {
  if (!checkBridgeKey(request.headers.get("x-api-key"))) {
    return NextResponse.json({ error: "Неверный ключ API" }, { status: 401 });
  }

  const players = await loadActivePetPlayers();
  return NextResponse.json({ players });
}

export async function POST(request: NextRequest) {
  if (!checkBridgeKey(request.headers.get("x-api-key"))) {
    return NextResponse.json({ error: "Неверный ключ API" }, { status: 401 });
  }

  const body = await request.json().catch(() => null);
  const nickname =
    typeof body?.nickname === "string" ? body.nickname.trim() : "";
  if (!nickname) {
    return NextResponse.json({ error: "nickname обязателен" }, { status: 400 });
  }

  const user = await db
    .select({ id: users.id })
    .from(users)
    .where(sql`lower(${users.nickname}) = ${nickname.toLowerCase()}`)
    .get();
  if (!user) {
    return NextResponse.json({ error: "Игрок не найден" }, { status: 404 });
  }

  const result = await applyActivePetSelection(user.id, body?.orderId);
  if (!result.ok) {
    return NextResponse.json({ error: result.error }, { status: result.status });
  }

  return NextResponse.json({ ok: true, activePetOrderId: result.orderId });
}
