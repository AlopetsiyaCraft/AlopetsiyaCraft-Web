import { NextRequest, NextResponse } from "next/server";
import { and, desc, eq, gt, inArray, or, sql } from "drizzle-orm";
import { auth } from "@/lib/auth";
import { db } from "@/lib/db";
import {
  achievements,
  friends as friendsTable,
  nameHistory,
  playerStats,
  playersOnline,
  userFrames,
  users,
} from "@/lib/db/schema";
import {
  countAudio,
  countFriends,
  countPhotos,
  loadAudioPreview,
  loadFriendPreview,
  loadPhotoPreview,
} from "@/lib/wallPreview";
import { parseFeaturedAchievements } from "@/lib/profileCustomization";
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
    const featuredIds = parseFeaturedAchievements(target.featuredAchievements);
    const achievementFields = {
      id: achievements.id,
      title: achievements.title,
      description: achievements.description,
      icon: achievements.icon,
      frame: achievements.frame,
      createdAt: achievements.createdAt,
    };

    const [
      names,
      frames,
      onlineRow,
      friendCount,
      photoCount,
      audioCount,
      relationship,
      friendPreview,
      photoPreview,
      audioPreviewRows,
      statRows,
      featuredRows,
    ] = await Promise.all([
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
        loadFriendPreview(target.id, 6),
        loadPhotoPreview(target.id, 6),
        loadAudioPreview(target.id, 5),
        db
          .select({
            category: playerStats.category,
            value: playerStats.value,
            updatedAt: playerStats.updatedAt,
          })
          .from(playerStats)
          .where(sql`lower(${playerStats.nickname}) = ${target.nickname.toLowerCase()}`)
          .all(),
        featuredIds.length > 0
          ? db
              .select(achievementFields)
              .from(achievements)
              .where(
                and(
                  eq(achievements.nickname, target.nickname),
                  inArray(achievements.id, featuredIds)
                )
              )
              .all()
          : db
              .select(achievementFields)
              .from(achievements)
              .where(eq(achievements.nickname, target.nickname))
              .orderBy(desc(achievements.createdAt))
              .limit(6)
              .all(),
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

    // Тот же расчёт, что на /profile/[nick]: максимум updated_at и места
    // по категориям (только значения > 0, максимум 8 строк).
    const statsUpdatedAt =
      statRows.length > 0
        ? new Date(
            Math.max(...statRows.map((row) => row.updatedAt.getTime()))
          ).toISOString()
        : null;
    const ranked = await Promise.all(
      statRows
        .filter((row) => row.value > 0)
        .map(async (row) => {
          const higher = await db
            .select({ total: sql<number>`count(*)` })
            .from(playerStats)
            .where(
              and(
                eq(playerStats.category, row.category),
                gt(playerStats.value, row.value)
              )
            )
            .get();
          return {
            category: row.category,
            value: row.value,
            rank: (higher?.total ?? 0) + 1,
          };
        })
    );
    const topRanks = ranked.sort((a, b) => a.rank - b.rank).slice(0, 8);

    // Закреплённые достижения идут в сохранённом порядке; если список пуст —
    // последние 6, как в блоке «Достижения» на сайте.
    const featuredAchievements = (
      featuredIds.length > 0
        ? [...featuredRows].sort(
            (a, b) => featuredIds.indexOf(a.id) - featuredIds.indexOf(b.id)
          )
        : featuredRows
    ).map((row) => ({
      id: row.id,
      title: row.title,
      description: row.description ?? null,
      icon: row.icon,
      frame: row.frame,
      createdAt: row.createdAt.toISOString(),
    }));

    const friendsPreview = friendPreview.map((friend) => ({
      id: friend.id,
      nickname: friend.nickname,
      skinUrl: friend.skinUrl,
      since: new Date(friend.since).toISOString(),
    }));
    const photosPreview = photoPreview.map((photo) => ({
      id: photo.id,
      url: photo.url,
      thumbUrl: photo.thumbUrl,
      caption: photo.caption,
      createdAt: new Date(photo.createdAt).toISOString(),
    }));
    const audioPreview = audioPreviewRows.map((track) => ({
      id: track.id,
      title: track.title,
      artist: track.artist,
      coverUrl: track.coverUrl,
      coverThumbUrl: track.coverThumbUrl,
      url: track.url,
      createdAt: new Date(track.createdAt).toISOString(),
    }));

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
      friendsPreview,
      photosPreview,
      audioPreview,
      statsUpdatedAt,
      featuredAchievements,
      topRanks,
    };

    return NextResponse.json(payload, {
      headers: { "cache-control": "private, no-store", vary: "Cookie" },
    });
  } catch (error) {
    console.error("Mobile profile error:", error);
    return NextResponse.json({ error: "Ошибка сервера" }, { status: 500 });
  }
}
