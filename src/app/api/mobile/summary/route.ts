import { NextResponse } from "next/server";
import { count, desc, eq } from "drizzle-orm";
import { db } from "@/lib/db";
import { achievements, playerStats, playersOnline, seasons, users } from "@/lib/db/schema";
import { localizeAdvancement } from "@/lib/advancementLang";

/**
 * Сводка для мобильного приложения (Android).
 *
 * GET /api/mobile/summary — публичные данные без авторизации:
 * сезон, онлайн, всего игроков, топ по времени в игре и последние достижения.
 * Ничего приватного здесь нет — всё это и так видно на сайте.
 */

const TOP_LIMIT = 50;
const ACHIEVEMENTS_LIMIT = 10;
const STAT_KEYS = ["play_time", "blocks_mined", "deaths"] as const;

export async function GET() {
  try {
    const [activeSeason, onlineRows, userRows, statRows, latestAchievements, achievementCount] =
      await Promise.all([
        db.select().from(seasons).orderBy(desc(seasons.number)).limit(1).all(),
        db.select({ nickname: playersOnline.nickname }).from(playersOnline).all(),
        db.select({ nickname: users.nickname, skinUrl: users.skinUrl }).from(users).all(),
        db
          .select({
            nickname: playerStats.nickname,
            category: playerStats.category,
            value: playerStats.value,
          })
          .from(playerStats)
          .all(),
        db
          .select({
            id: achievements.id,
            nickname: achievements.nickname,
            advancementId: achievements.advancementId,
            title: achievements.title,
            description: achievements.description,
            icon: achievements.icon,
            createdAt: achievements.createdAt,
            skinUrl: users.skinUrl,
          })
          .from(achievements)
          .leftJoin(users, eq(achievements.nickname, users.nickname))
          .orderBy(desc(achievements.createdAt))
          .limit(ACHIEVEMENTS_LIMIT)
          .all(),
        db.select({ total: count() }).from(achievements).get(),
      ]);

    const skinByNick = new Map<string, string | null>();
    for (const user of userRows) {
      skinByNick.set(user.nickname.toLowerCase(), user.skinUrl);
    }
    const online = new Set(onlineRows.map((row) => row.nickname));

    const byNick = new Map<string, { nickname: string; values: Record<string, number> }>();
    const displayNick = new Map<string, string>();
    for (const user of userRows) {
      const key = user.nickname.toLowerCase();
      displayNick.set(key, user.nickname);
    }
    for (const stat of statRows) {
      const key = stat.nickname.toLowerCase();
      if (!STAT_KEYS.includes(stat.category as (typeof STAT_KEYS)[number])) continue;
      if (!byNick.has(key)) {
        byNick.set(key, { nickname: displayNick.get(key) ?? stat.nickname, values: {} });
      }
      byNick.get(key)!.values[stat.category] = stat.value;
    }

    const players = [...byNick.entries()]
      .map(([key, entry]) => ({
        nickname: entry.nickname,
        skinUrl: skinByNick.get(key) ?? null,
        online: online.has(entry.nickname) || online.has(key),
        playTime: entry.values.play_time ?? 0,
        blocksMined: entry.values.blocks_mined ?? 0,
        deaths: entry.values.deaths ?? 0,
      }))
      .sort((a, b) => b.playTime - a.playTime)
      .slice(0, TOP_LIMIT);

    const payload = {
      season: activeSeason[0]?.number ?? null,
      online: onlineRows.length,
      totalPlayers: userRows.length,
      totalAchievements: achievementCount?.total ?? 0,
      serverAddress:
        process.env.NEXT_PUBLIC_MC_ADDRESS || "192.168.0.187:25565",
      players,
      achievements: latestAchievements.map((row) => {
        const localized = localizeAdvancement(row.advancementId, row.title, row.description);
        return {
          id: row.id,
          nickname: row.nickname,
          title: localized.title,
          description: localized.description,
          icon: row.icon,
          skinUrl: row.skinUrl,
          createdAt: row.createdAt,
        };
      }),
    };

    return NextResponse.json(payload, {
      headers: { "cache-control": "public, max-age=30, stale-while-revalidate=60" },
    });
  } catch (error) {
    console.error("Mobile summary error:", error);
    return NextResponse.json({ error: "Ошибка сервера" }, { status: 500 });
  }
}
