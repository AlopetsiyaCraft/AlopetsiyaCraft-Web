import { NextRequest, NextResponse } from "next/server";
import { auth } from "@/lib/auth";
import { applyActivePetSelection } from "@/lib/pets";

/**
 * POST /api/pets/activate { orderId: number | null }
 *
 * Выбор активного питомца. Серверный мод AlopetsiyaPets опрашивает
 * /api/pets/active и оставляет в мире только выбранное животное.
 * Валидация общая с POST /api/pets/active (игровые команды /pet).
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
  const result = await applyActivePetSelection(userId, body?.orderId);
  if (!result.ok) {
    return NextResponse.json({ error: result.error }, { status: result.status });
  }

  return NextResponse.json({ ok: true, activePetOrderId: result.orderId });
}
