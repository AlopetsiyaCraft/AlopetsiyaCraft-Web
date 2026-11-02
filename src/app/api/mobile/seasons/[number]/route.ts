import { NextRequest, NextResponse } from "next/server";
import { and, asc, count, eq } from "drizzle-orm";
import { auth } from "@/lib/auth";
import { db } from "@/lib/db";
import {
  chatLogs,
  photos,
  seasonEvents,
  seasonResults,
  seasonRewards,
  seasons,
} from "@/lib/db/schema";
import type { MobileSeasonDetail } from "@/lib/mobileApi";

/**
 * GET /api/mobile/seasons/[number] — агрегат экрана сезона для Android.
 *
 * Публичный, как /seasons/[number]. Отдаёт шапку сезона, таймлайн, награды,
 * победителей и ссылку на BlueMap. Скриншоты и чат НЕ дублируются: их уже
 * отдают /api/photos?seasonId=<id> и /api/chat?seasonId=<id>, поэтому здесь
 * только счётчики и готовые ссылки на эти эндпоинты.
 */

const BLUEMAP_URL = (process.env.BLUEMAP_URL ?? "http://127.0.0.1:8100").replace(
  /\/+$/,
  ""
);

export async function GET(
  _request: NextRequest,
  { params }: { params: Promise<{ number: string }> }
) {
  try {
    const { number } = await params;
    const seasonNumber = Number.parseInt(number, 10);
    if (!Number.isFinite(seasonNumber)) {
      return NextResponse.json({ error: "Сезон не найден" }, { status: 404 });
    }

    const season = await db
      .select()
      .from(seasons)
      .where(eq(seasons.number, seasonNumber))
      .get();
    if (!season) {
      return NextResponse.json({ error: "Сезон не найден" }, { status: 404 });
    }

    const session = await auth();
    const photoWhere = and(
      eq(photos.seasonId, season.id),
      session?.user?.id ? undefined : eq(photos.visibility, "public")
    );

    const [events, rewards, winners, photoCount, chatCount] = await Promise.all([
      db
        .select()
        .from(seasonEvents)
        .where(eq(seasonEvents.seasonId, season.id))
        .orderBy(asc(seasonEvents.startsAt))
        .all(),
      db
        .select()
        .from(seasonRewards)
        .where(eq(seasonRewards.seasonId, season.id))
        .orderBy(asc(seasonRewards.place), asc(seasonRewards.id))
        .all(),
      db
        .select()
        .from(seasonResults)
        .where(eq(seasonResults.seasonId, season.id))
        .orderBy(asc(seasonResults.place))
        .all(),
      db.select({ total: count() }).from(photos).where(photoWhere).get(),
      db
        .select({ total: count() })
        .from(chatLogs)
        .where(eq(chatLogs.seasonId, season.id))
        .get(),
    ]);

    const totalRewardBld = rewards.reduce((sum, reward) => sum + reward.rewardBld, 0);
    const totalRewardChips = rewards.reduce(
      (sum, reward) => sum + reward.rewardChips,
      0
    );

    const payload: MobileSeasonDetail = {
      id: season.id,
      number: season.number,
      name: season.name,
      description: season.description ?? null,
      isActive: season.isActive,
      modpackUrl: season.modpackUrl ?? null,
      createdAt: season.createdAt.toISOString(),
      mapUrl: BLUEMAP_URL,
      results: {
        events: events.map((event) => ({
          id: event.id,
          title: event.title,
          description: event.description ?? null,
          startsAt: event.startsAt.toISOString(),
          endsAt: event.endsAt ? event.endsAt.toISOString() : null,
          icon: event.icon,
        })),
        rewards: rewards.map((reward) => ({
          id: reward.id,
          place: reward.place ?? null,
          title: reward.title,
          description: reward.description ?? null,
          rewardBld: reward.rewardBld,
          rewardChips: reward.rewardChips,
        })),
        winners: winners.map((winner) => ({
          id: winner.id,
          place: winner.place,
          nickname: winner.nickname,
          note: winner.note ?? null,
          rewardBld: winner.rewardBld,
          rewardChips: winner.rewardChips,
        })),
        totalRewardBld,
        totalRewardChips,
      },
      counts: {
        photos: photoCount?.total ?? 0,
        chatMessages: chatCount?.total ?? 0,
      },
      resources: {
        photos: `/api/photos?seasonId=${season.id}&limit=24&offset=0`,
        chat: `/api/chat?seasonId=${season.id}&limit=50`,
      },
    };

    return NextResponse.json(payload, {
      headers: { "cache-control": "no-store" },
    });
  } catch (error) {
    console.error("Mobile season detail error:", error);
    return NextResponse.json({ error: "Ошибка сервера" }, { status: 500 });
  }
}
