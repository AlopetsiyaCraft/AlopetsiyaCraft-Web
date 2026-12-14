import { NextRequest, NextResponse } from "next/server";
import { and, eq, sql } from "drizzle-orm";
import { db } from "@/lib/db";
import { shopOrders, users } from "@/lib/db/schema";
import { checkBridgeKey } from "@/lib/bridge";

function parsePetPayload(raw: string): { mob: string; name: string } {
  try {
    const parsed = JSON.parse(raw) as Record<string, unknown>;
    return {
      mob: typeof parsed.mob === "string" ? parsed.mob : "minecraft:wolf",
      name: typeof parsed.name === "string" ? parsed.name.slice(0, 32) : "Питомец",
    };
  } catch {
    return { mob: "minecraft:wolf", name: "Питомец" };
  }
}

/**
 * GET /api/pets/active — выбор активных питомцев для серверного мода.
 * POST /api/pets/active — тот же выбор из игровых команд /pet.
 * Оба требуют x-api-key = CHAT_API_KEY.
 */
export async function GET(request: NextRequest) {
  if (!checkBridgeKey(request.headers.get("x-api-key"))) {
    return NextResponse.json({ error: "Неверный ключ API" }, { status: 401 });
  }

  const rows = await db
    .select({
      nickname: users.nickname,
      orderId: shopOrders.id,
      payload: shopOrders.payload,
    })
    .from(users)
    .innerJoin(shopOrders, eq(shopOrders.id, users.activePetOrderId))
    .where(and(eq(shopOrders.kind, "pet"), eq(shopOrders.status, "delivered")))
    .all();

  return NextResponse.json({
    players: rows.map((row) => ({
      nickname: row.nickname,
      orderId: row.orderId,
      ...parsePetPayload(row.payload),
    })),
  });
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

  const raw = body?.orderId;
  const orderId = raw == null || raw === 0 || raw === "0" ? null : Number(raw);
  if (orderId != null && (!Number.isInteger(orderId) || orderId <= 0)) {
    return NextResponse.json({ error: "Некорректный orderId" }, { status: 400 });
  }

  if (orderId != null) {
    const order = await db
      .select({ id: shopOrders.id })
      .from(shopOrders)
      .where(
        and(
          eq(shopOrders.id, orderId),
          eq(shopOrders.userId, user.id),
          eq(shopOrders.kind, "pet"),
          eq(shopOrders.status, "delivered")
        )
      )
      .get();
    if (!order) {
      return NextResponse.json({ error: "Питомец не найден" }, { status: 404 });
    }
  }

  await db
    .update(users)
    .set({ activePetOrderId: orderId })
    .where(eq(users.id, user.id))
    .run();

  return NextResponse.json({ ok: true, activePetOrderId: orderId });
}
