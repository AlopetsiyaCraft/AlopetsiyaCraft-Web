import { NextResponse } from "next/server";
import { and, asc, count, desc, eq, inArray, isNull, ne, or } from "drizzle-orm";
import { auth } from "@/lib/auth";
import { db } from "@/lib/db";
import {
  achievements,
  friends as friendsTable,
  notifications,
  playerInventories,
  playersOnline,
  userFrames,
  users,
  walletLedger,
} from "@/lib/db/schema";
import { localizeAdvancement } from "@/lib/advancementLang";
import { parseInventoryData } from "@/lib/inventory";
import { countAudio, countPhotos } from "@/lib/wallPreview";
import {
  mobileProfileFields,
  occupiedSlotCount,
  type MobileFriend,
  type MobileInventorySummary,
  type MobileMe,
  type MobileMeAchievement,
  type MobileNotification,
  type MobileWalletEntry,
} from "@/lib/mobileApi";

/**
 * GET /api/mobile/me — личный кабинет для Android-приложения.
 *
 * Требует cookie-сессию NextAuth (та же, что у сайта). Отдаёт профиль,
 * балансы, принятых друзей, число входящих заявок, сводку последнего
 * снимка инвентаря, последние 10 операций кошелька и 10 уведомлений.
 * Ответ приватный: cache-control no-store.
 */

const RECENT_LIMIT = 10;

export async function GET() {
  try {
    const session = await auth();
    if (!session?.user?.id) {
      return NextResponse.json({ error: "Необходима авторизация" }, { status: 401 });
    }
    const userId = Number.parseInt(session.user.id, 10);
    if (!Number.isFinite(userId) || userId <= 0) {
      return NextResponse.json({ error: "Некорректная сессия" }, { status: 401 });
    }

    const me = await db
      .select({
        nickname: users.nickname,
        skinUrl: users.skinUrl,
        bld: users.bld,
        chips: users.chips,
        role: users.role,
        createdAt: users.createdAt,
        nickColor: users.nickColor,
        profileBg: users.profileBg,
        profileBgImage: users.profileBgImage,
        profileFrame: users.profileFrame,
        socials: users.socials,
        profileLayout: users.profileLayout,
        skinModel: users.skinModel,
        capeUrl: users.capeUrl,
        nameChangeCredits: users.nameChangeCredits,
        profileBgUnlocked: users.profileBgUnlocked,
        discordId: users.discordId,
      })
      .from(users)
      .where(eq(users.id, userId))
      .get();
    if (!me) {
      return NextResponse.json({ error: "Аккаунт не найден" }, { status: 404 });
    }

    // Друзья — принятые записи, где я с любой стороны пары.
    const friendPair = or(eq(friendsTable.userId, userId), eq(friendsTable.friendId, userId));

    const [
      friendRows,
      incomingRow,
      unreadRow,
      inventoryRow,
      walletRows,
      notificationRows,
      onlineRows,
      frameRows,
      photoCount,
      audioCount,
      achievementRows,
    ] = await Promise.all([
        db
          .select({
            userId: friendsTable.userId,
            friendId: friendsTable.friendId,
          })
          .from(friendsTable)
          .where(and(friendPair, eq(friendsTable.status, "accepted")))
          .orderBy(friendsTable.createdAt)
          .all(),
        db
          .select({ total: count() })
          .from(friendsTable)
          .where(
            and(
              friendPair,
              eq(friendsTable.status, "pending"),
              // Входящая заявка — та, где запросил не я.
              ne(friendsTable.requesterId, userId)
            )
          )
          .get(),
        db
          .select({ total: count() })
          .from(notifications)
          .where(and(eq(notifications.userId, userId), isNull(notifications.readAt)))
          .get(),
        db
          .select({ data: playerInventories.data })
          .from(playerInventories)
          .where(eq(playerInventories.nickname, me.nickname.toLowerCase()))
          .get(),
        db
          .select({
            id: walletLedger.id,
            currency: walletLedger.currency,
            amount: walletLedger.amount,
            reason: walletLedger.reason,
            createdAt: walletLedger.createdAt,
          })
          .from(walletLedger)
          .where(eq(walletLedger.userId, userId))
          .orderBy(desc(walletLedger.createdAt), desc(walletLedger.id))
          .limit(RECENT_LIMIT)
          .all(),
        db
          .select({
            id: notifications.id,
            type: notifications.type,
            title: notifications.title,
            body: notifications.body,
            link: notifications.link,
            readAt: notifications.readAt,
            createdAt: notifications.createdAt,
          })
          .from(notifications)
          .where(eq(notifications.userId, userId))
          .orderBy(desc(notifications.createdAt), desc(notifications.id))
          .limit(RECENT_LIMIT)
          .all(),
        db.select({ nickname: playersOnline.nickname }).from(playersOnline).all(),
        db
          .select({ frameId: userFrames.frameId })
          .from(userFrames)
          .where(eq(userFrames.userId, userId))
          .orderBy(asc(userFrames.createdAt), asc(userFrames.id))
          .all(),
        countPhotos(userId),
        countAudio(userId),
        db
          .select({
            id: achievements.id,
            title: achievements.title,
            description: achievements.description,
            advancementId: achievements.advancementId,
            icon: achievements.icon,
            frame: achievements.frame,
            createdAt: achievements.createdAt,
          })
          .from(achievements)
          .where(eq(achievements.nickname, me.nickname))
          .orderBy(desc(achievements.createdAt), desc(achievements.id))
          .limit(100)
          .all(),
      ]);

    const otherIds = [
      ...new Set(friendRows.map((row) => (row.userId === userId ? row.friendId : row.userId))),
    ];
    const otherUsers =
      otherIds.length > 0
        ? await db
            .select({ id: users.id, nickname: users.nickname, skinUrl: users.skinUrl })
            .from(users)
            .where(inArray(users.id, otherIds))
            .all()
        : [];
    const otherById = new Map(otherUsers.map((user) => [user.id, user]));

    // players_online хранит ник в игровом регистре — сравниваем без учёта регистра.
    const onlineSet = new Set(onlineRows.map((row) => row.nickname.toLowerCase()));
    const friends: MobileFriend[] = [];
    for (const row of friendRows) {
      const other = otherById.get(row.userId === userId ? row.friendId : row.userId);
      if (!other) continue;
      friends.push({
        nickname: other.nickname,
        skinUrl: other.skinUrl ?? null,
        online: onlineSet.has(other.nickname.toLowerCase()),
      });
    }

    const inventory = parseInventoryData(inventoryRow?.data);
    const inventorySummary: MobileInventorySummary = {
      main: occupiedSlotCount(inventory?.containers.main),
      armor: occupiedSlotCount(inventory?.containers.armor),
      offhand: occupiedSlotCount(inventory?.containers.offhand),
      enderChest: occupiedSlotCount(inventory?.containers.enderChest),
    };

    const wallet: MobileWalletEntry[] = walletRows.map((row) => ({
      id: row.id,
      amount: row.amount,
      reason: row.reason,
      createdAt: row.createdAt.toISOString(),
      currency: row.currency,
    }));

    const notificationItems: MobileNotification[] = notificationRows.map((row) => ({
      id: row.id,
      // text — основная строка; body отдаём отдельно как дополнительный текст.
      text: row.title,
      createdAt: row.createdAt.toISOString(),
      read: row.readAt != null,
      type: row.type,
      body: row.body ?? null,
      link: row.link ?? null,
    }));

    // "none" всегда доступен и идёт первым; остальные — в порядке покупки.
    const unlockedFrames = [
      "none",
      ...new Set(
        frameRows
          .map((frame) => frame.frameId)
          .filter((frameId) => frameId && frameId !== "none")
      ),
    ];

    // Настройки показывают локализованные достижения (как /profile/settings).
    const achievementItems: MobileMeAchievement[] = achievementRows.map((row) => {
      const localized = localizeAdvancement(
        row.advancementId,
        row.title,
        row.description
      );
      return {
        id: row.id,
        title: localized.title,
        description: localized.description ?? null,
        icon: row.icon,
        frame: row.frame,
        createdAt: row.createdAt.toISOString(),
      };
    });

    // Та же проверка, что в /profile/settings: нужны оба ключа Discord OAuth.
    const discordOauthConfigured =
      Boolean(process.env.DISCORD_CLIENT_ID) &&
      Boolean(process.env.DISCORD_CLIENT_SECRET);

    const payload: MobileMe = {
      nickname: me.nickname,
      skinUrl: me.skinUrl ?? null,
      bld: me.bld,
      chips: me.chips,
      ...mobileProfileFields(me, new Set(frameRows.map((frame) => frame.frameId))),
      friends,
      friendRequests: incomingRow?.total ?? 0,
      unreadNotifications: unreadRow?.total ?? 0,
      inventory: inventorySummary,
      wallet,
      notifications: notificationItems,
      counts: {
        friends: friendRows.length,
        photos: photoCount,
        audio: audioCount,
      },
      online: onlineSet.has(me.nickname.toLowerCase()),
      skinModel: me.skinModel,
      capeUrl: me.capeUrl ?? null,
      nameChangeCredits: me.nameChangeCredits,
      profileBgUnlocked: me.profileBgUnlocked,
      unlockedFrames,
      discordId: me.discordId ?? null,
      discordOauthConfigured,
      achievements: achievementItems,
    };

    return NextResponse.json(payload, {
      headers: { "cache-control": "private, no-store", vary: "Cookie" },
    });
  } catch (error) {
    console.error("Mobile me error:", error);
    return NextResponse.json({ error: "Ошибка сервера" }, { status: 500 });
  }
}
