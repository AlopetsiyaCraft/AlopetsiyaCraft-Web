import { NextRequest, NextResponse } from "next/server";
import { unlink } from "fs/promises";
import { eq } from "drizzle-orm";
import { auth } from "@/lib/auth";
import { db } from "@/lib/db";
import { audioTracks, discRequests } from "@/lib/db/schema";
import { resolveAudioPath, pixelCoverFileName, thumbCoverFileName } from "@/lib/audio";
import { refundPendingDiscsForTrack } from "@/lib/economy";

/**
 * DELETE /api/audio/[id] — удаление трека (только владелец).
 * Заявки на пластинку по этому треку удаляются, но за ещё не выданные
 * (pending) заявки игроку возвращаются болды — оплата не должна пропадать.
 */
export async function DELETE(
  _request: NextRequest,
  { params }: { params: Promise<{ id: string }> }
) {
  const session = await auth();
  if (!session?.user?.id) {
    return NextResponse.json({ error: "Необходима авторизация" }, { status: 401 });
  }
  const userId = parseInt(session.user.id, 10);

  const { id } = await params;
  const trackId = parseInt(id, 10);
  if (!Number.isFinite(trackId)) {
    return NextResponse.json({ error: "Неверный id трека" }, { status: 400 });
  }

  const track = await db
    .select({
      id: audioTracks.id,
      userId: audioTracks.userId,
      fileName: audioTracks.fileName,
      coverFileName: audioTracks.coverFileName,
    })
    .from(audioTracks)
    .where(eq(audioTracks.id, trackId))
    .limit(1)
    .get();

  if (!track) {
    return NextResponse.json({ error: "Трек не найден" }, { status: 404 });
  }

  if (track.userId !== userId) {
    return NextResponse.json({ error: "Нельзя удалить чужой трек" }, { status: 403 });
  }

  // Возвращаем болды за оплаченные, но ещё не выданные пластинки.
  // Заявки атомарно переводим в failed (повторный DELETE не вернёт дважды),
  // после чего удаляем: внешний ключ не даст удалить сам трек.
  let refunded = 0;
  try {
    refunded = await refundPendingDiscsForTrack(db, trackId, "Трек был удалён");
  } catch (error) {
    console.error("Disc refund on track delete error:", error);
    return NextResponse.json(
      { error: "Не удалось вернуть болды за заявки — трек не удалён" },
      { status: 500 }
    );
  }

  await db.delete(discRequests).where(eq(discRequests.trackId, trackId)).run();

  await db.delete(audioTracks).where(eq(audioTracks.id, trackId)).run();

  const path = resolveAudioPath(String(track.userId), track.fileName);
  if (path) {
    unlink(path).catch(() => {});
  }
  if (track.coverFileName) {
    const coverPath = resolveAudioPath(String(track.userId), track.coverFileName);
    if (coverPath) {
      unlink(coverPath).catch(() => {});
    }
    // Производные миниатюры обложки (пиксель для пака, thumb для списков).
    const pixelPath = resolveAudioPath(String(track.userId), pixelCoverFileName(track.coverFileName));
    if (pixelPath) {
      unlink(pixelPath).catch(() => {});
    }
    const thumbPath = resolveAudioPath(String(track.userId), thumbCoverFileName(track.coverFileName));
    if (thumbPath) {
      unlink(thumbPath).catch(() => {});
    }
  }

  return NextResponse.json({ message: "Трек удалён", refunded });
}