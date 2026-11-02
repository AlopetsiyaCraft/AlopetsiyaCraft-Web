import { NextRequest, NextResponse } from "next/server";
import { auth } from "@/lib/auth";
import {
  PLAY_TIME_KEY,
  STAT_CATEGORIES,
  STAT_CATEGORY_KEYS,
} from "@/lib/stats";
import { getLeaderboard } from "@/lib/statsLeaderboard";
import type { MobileStats, MobileStatsRow } from "@/lib/mobileApi";

/**
 * GET /api/mobile/stats?sort=play_time — полный лидерборд для Android.
 *
 * Публичный, как и /stats. sort — ключ категории из STAT_CATEGORIES;
 * неизвестное значение заменяется на play_time (поведение страницы).
 * В каждой строке отдаются все категории, чтобы клиент мог сортировать
 * локально без повторных запросов.
 */
export async function GET(request: NextRequest) {
  try {
    const rawSort = request.nextUrl.searchParams.get("sort");
    const sort =
      rawSort && STAT_CATEGORY_KEYS.has(rawSort) ? rawSort : PLAY_TIME_KEY;

    const session = await auth();
    const { rows } = await getLeaderboard(sort);

    const mobileRows: MobileStatsRow[] = rows.map((row) => {
      const values: Record<string, number> = {};
      for (const category of STAT_CATEGORIES) {
        values[category.key] = row.values.get(category.key) ?? 0;
      }
      return {
        nickname: row.nickname,
        skinUrl: row.skinUrl,
        values,
      };
    });

    const payload: MobileStats = {
      sort,
      categories: STAT_CATEGORIES.map((category) => ({
        key: category.key,
        label: category.label,
        hint: category.hint,
        format: category.format,
      })),
      rows: mobileRows,
      total: mobileRows.length,
      viewer: session?.user?.name ?? null,
    };

    return NextResponse.json(payload, {
      headers: { "cache-control": "no-store" },
    });
  } catch (error) {
    console.error("Mobile stats error:", error);
    return NextResponse.json({ error: "Ошибка сервера" }, { status: 500 });
  }
}
