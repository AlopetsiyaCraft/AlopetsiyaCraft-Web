import { NextRequest, NextResponse } from "next/server";
import { and, eq } from "drizzle-orm";
import { auth } from "@/lib/auth";
import { db } from "@/lib/db";
import { shopOrders, users } from "@/lib/db/schema";

/**
 * POST /api/pets/activate { orderId: number | null }
 *
 * Выбор активного питомца. Серверный мод AlopetsiyaPets опрашивает
 * /api/pets/active и оставляет в мире только выбранное животное.
 */
export async function POST(request: NextRequest) {
  const session = await auth();
  if (!session?.user?.id) {
    return NextResponse.json({ error: "Необходима авторизация" }, { status: 401 });
  }
  const userId = parseInt(session.user.id, 10);
  if (!Number.isFinite(userId)) {
    return NextResponse.json({ error: "Некорректная сессия" }, { status: 401 });
  }

  const body = await request.json().catch(() => null);
  const raw = body?.orderId;
  const orderId =
    raw == null || raw === 0 || raw === "0" ? null : Number(raw);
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
          eq(shopOrders.userId, userId),
          eq(shopOrders.kind, "pet"),
          eq(shopOrders.status, "delivered")
        )
      )
      .get();
    if (!order) {
      return NextResponse.json(
        { error: "Питомец не найден или ещё не выдан" },
        { status: 404 }
      );
    }
  }

  await db
    .update(users)
    .set({ activePetOrderId: orderId })
    .where(eq(users.id, userId))
    .run();

  return NextResponse.json({ ok: true, activePetOrderId: orderId });
}
