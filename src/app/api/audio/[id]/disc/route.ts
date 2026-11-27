import { NextRequest, NextResponse } from "next/server";
import { eq } from "drizzle-orm";
import { auth } from "@/lib/auth";
import { db } from "@/lib/db";
import { audioTracks } from "@/lib/db/schema";
import { purchaseDisc } from "@/lib/economy";

/**
 * POST /api/audio/[id]/disc — создать заявку на пластинку.
 * Только владелец трека. Мод периодически забирает pending-заявки
 * (см. GET /api/discs/poll) и выдаёт игроку пластинку в инвентарь.
 * Заказ платный: списывается DISC_PRICE_BLD болдов (возврат при неудаче —
 * см. POST /api/discs/result).
 *
 * Идемпотентно только для незавершённой заявки: повторный запрос (например,
 * после таймаута) возвращает её id и не списывает деньги второй раз.
 * После выдачи (done) можно заказать новую копию — снова за DISC_PRICE_BLD.
 * Количество копий не ограничено.
 */
export async function POST(
  _request: NextRequest,
  { params }: { params: Promise<{ id: string }> }
) {
  const session = await auth();
  if (!session?.user?.id || !session?.user?.name) {
    return NextResponse.json({ error: "Необходима авторизация" }, { status: 401 });
  }
  const userId = parseInt(session.user.id, 10);

  const { id } = await params;
  const trackId = parseInt(id, 10);
  if (!Number.isFinite(trackId)) {
    return NextResponse.json({ error: "Неверный id трека" }, { status: 400 });
  }

  const track = await db
    .select({ id: audioTracks.id, userId: audioTracks.userId })
    .from(audioTracks)
    .where(eq(audioTracks.id, trackId))
    .limit(1)
    .get();

  if (!track) {
    return NextResponse.json({ error: "Трек не найден" }, { status: 404 });
  }

  if (track.userId !== userId) {
    return NextResponse.json(
      { error: "Пластинку можно сделать только из своего трека" },
      { status: 403 }
    );
  }

  const result = await purchaseDisc(db, {
    userId,
    trackId,
    // Ник должен совпадать с ником аккаунта (по нему мод найдёт игрока на сервере).
    nickname: session.user.name,
  });

  if (!result.ok) {
    return NextResponse.json({ error: result.error }, { status: result.status });
  }

  return NextResponse.json(
    {
      requestId: result.requestId,
      alreadyOwned: result.alreadyOwned,
      bld: result.balance,
    },
    { status: result.alreadyOwned ? 200 : 201 }
  );
}
