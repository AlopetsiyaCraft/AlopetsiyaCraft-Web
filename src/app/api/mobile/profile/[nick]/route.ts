import { NextRequest, NextResponse } from "next/server";
import { and, desc, eq, or, sql } from "drizzle-orm";
import { auth } from "@/lib/auth";
import { db } from "@/lib/db";
import {
  friends as friendsTable,
  nameHistory,
  playersOnline,
  userFrames,
  users,
} from "@/lib/db/schema";
import { countAudio, countFriends, countPhotos } from "@/lib/wallPreview";
import {
  mobileProfileFields,
  type MobileProfile,
} from "@/lib/mobileApi";

/**
 * GET /api/mobile/profile/[nick] — публичный профиль игрока для Android.
 *
 * Авторизация обязательна, как и у /profile/[nick] на сайте. Ник ищется без
 * учёта регистра, числовой сегмент — как id пользователя (сначала ник, потом
 * id, ровно как в layout профиля). Отдаёт шапку профиля, кастомизацию,
 * историю ников, онлайн, счётчики и состояние дружбы с текущим зрителем.
 */

/** Безопасно декодирует ник из URL (например, %D0%90 → А). */
function safeDecodeNick(value: string): string {
  try {
    return decodeURIComponent(value);
  } catch {
    return value;
  }
}

export async function GET(
  _request: NextRequest,
  { params }: { params: Promise<{ nick: string }> }
) {
  try {
    const session = await auth();
    if (!session?.user?.id) {
      return NextResponse.json({ error: "Необходима авторизация" }, { status: 401 });
    }
    const viewerId = Number.parseInt(session.user.id, 10);
    if (!Number.isFinite(viewerId) || viewerId <= 0) {
      return NextResponse.json({ error: "Некорректная сессия" }, { status: 401 });
    }

    const { nick } = await params;
    const lookup = safeDecodeNick(nick).trim();
    if (!lookup) {
      return NextResponse.json({ error: "Профиль не найден" }, { status: 404 });
    }

    // Сначала ник (без учёта регистра), затем числовой id — как на сайте.
    let target = await db
      .select()
      .from(users)
      .where(sql`lower(${users.nickname}) = ${lookup.toLowerCase()}`)
      .get();
    if (!target && /^\d+$/.test(lookup)) {
      target = await db
        .select()
        .from(users)
        .where(eq(users.id, Number.parseInt(lookup, 10)))
        .get();
    }
    if (!target) {
      return NextResponse.json({ error: "Профиль не найден" }, { status: 404 });
    }

    const isOwn = target.id === viewerId;

    const [names, frames, onlineRow, friendCount, photoCount, audioCount, relationship] =
      await Promise.all([
        db
          .select()
          .from(nameHistory)
          .where(eq(nameHistory.userId, target.id))
          .orderBy(desc(nameHistory.createdAt))
          .all(),
        db
          .select({ frameId: userFrames.frameId })
          .from(userFrames)
          .where(eq(userFrames.userId, target.id))
          .all(),
        db
          .select({ id: playersOnline.id })
          .from(playersOnline)
          .where(sql`lower(${playersOnline.nickname}) = ${target.nickname.toLowerCase()}`)
          .get(),
        countFriends(target.id),
        countPhotos(target.id),
        countAudio(target.id),
        isOwn
          ? Promise.resolve(null)
          : db
              .select({
                status: friendsTable.status,
                requesterId: friendsTable.requesterId,
              })
              .from(friendsTable)
              .where(
                or(
                  and(
                    eq(friendsTable.userId, target.id),
                    eq(friendsTable.friendId, viewerId)
                  ),
                  and(
                    eq(friendsTable.userId, viewerId),
                    eq(friendsTable.friendId, target.id)
                  )
                )
              )
              .get(),
      ]);

    // История ников: текущий ник и повторы не показываем (как на сайте).
    const seenNames = new Set<string>();
    const previousNames = names
      .filter((entry) => {
        const key = entry.nickname.toLowerCase();
        if (key === target.nickname.toLowerCase() || seenNames.has(key)) return false;
        seenNames.add(key);
        return true;
      })
      .map((entry) => entry.nickname);

    const isFriend = relationship?.status === "accepted";
    const isIncomingRequest =
      relationship?.status === "pending" && relationship.requesterId === target.id;
    const isOutgoingRequest =
      relationship?.status === "pending" && relationship.requesterId === viewerId;

    const profileFields = mobileProfileFields(
      target,
      new Set(frames.map((frame) => frame.frameId))
    );

    const { profileLayout, ...profileHeader } = profileFields;
    const payload: MobileProfile = {
      id: target.id,
      nickname: target.nickname,
      skinUrl: target.skinUrl ?? null,
      bld: target.bld,
      chips: target.chips,
      ...profileHeader,
      previousNames,
      online: onlineRow != null,
      isOwn,
      isFriend,
      isIncomingRequest,
      isOutgoingRequest,
      counts: {
        friends: friendCount,
        photos: photoCount,
        audio: audioCount,
      },
      layout: profileLayout,
    };

    return NextResponse.json(payload, {
      headers: { "cache-control": "private, no-store", vary: "Cookie" },
    });
  } catch (error) {
    console.error("Mobile profile error:", error);
    return NextResponse.json({ error: "Ошибка сервера" }, { status: 500 });
  }
}
