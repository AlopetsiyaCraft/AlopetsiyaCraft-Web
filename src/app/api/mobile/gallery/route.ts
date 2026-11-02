import { NextRequest, NextResponse } from "next/server";
import { desc, eq } from "drizzle-orm";
import { db } from "@/lib/db";
import { photos, users } from "@/lib/db/schema";
import { photoThumbUrl, photoUrl } from "@/lib/photos";
import { parseLimit, type MobileGalleryItem } from "@/lib/mobileApi";

/**
 * GET /api/mobile/gallery?limit=48 — публичная галерея для Android-приложения.
 *
 * Отдаются только фото с visibility = "public" (фото для зарегистрированных
 * не утекают в публичный эндпоинт), новые сначала. limit зажимается в 1..100,
 * по умолчанию 48. createdAt — ISO 8601 (тот же формат, что в /api/chat).
 */
const DEFAULT_LIMIT = 48;
const MAX_LIMIT = 100;

export async function GET(request: NextRequest) {
  try {
    const limit = parseLimit(request.nextUrl.searchParams.get("limit"), DEFAULT_LIMIT, MAX_LIMIT);

    const rows = await db
      .select({
        id: photos.id,
        fileName: photos.fileName,
        caption: photos.caption,
        seasonId: photos.seasonId,
        createdAt: photos.createdAt,
        nickname: users.nickname,
        skinUrl: users.skinUrl,
      })
      .from(photos)
      .leftJoin(users, eq(photos.userId, users.id))
      .where(eq(photos.visibility, "public"))
      // id — тай-брейкер: при одинаковом createdAt порядок не «прыгает».
      .orderBy(desc(photos.createdAt), desc(photos.id))
      .limit(limit)
      .all();

    const items: MobileGalleryItem[] = rows.map((row) => ({
      id: row.id,
      url: photoUrl(row.fileName),
      // Миниатюры генерируются при загрузке под детерминированными именами;
      // в схеме отдельной колонки нет. Если файла нет — клиент берёт url.
      thumbUrl: photoThumbUrl(row.fileName),
      caption: row.caption,
      nickname: row.nickname ?? "unknown",
      skinUrl: row.skinUrl ?? null,
      seasonId: row.seasonId,
      createdAt: row.createdAt.toISOString(),
    }));

    return NextResponse.json(items, {
      headers: { "cache-control": "public, max-age=30, stale-while-revalidate=60" },
    });
  } catch (error) {
    console.error("Mobile gallery error:", error);
    return NextResponse.json({ error: "Ошибка сервера" }, { status: 500 });
  }
}
