import { NextRequest, NextResponse } from "next/server";
import { desc, eq } from "drizzle-orm";
import { db } from "@/lib/db";
import { marketListings, users } from "@/lib/db/schema";
import { listingItemCount, parseLimit, type MobileMarketItem } from "@/lib/mobileApi";

/**
 * GET /api/mobile/market?limit=50 — активные лоты маркета для Android.
 *
 * «Активный» — тот же критерий, что и на /market: status = "active".
 * Проданные и снятые лоты в публичный список не попадают. limit 1..50,
 * по умолчанию 50. createdAt — ISO 8601.
 */
const DEFAULT_LIMIT = 50;
const MAX_LIMIT = 50;

export async function GET(request: NextRequest) {
  try {
    const limit = parseLimit(request.nextUrl.searchParams.get("limit"), DEFAULT_LIMIT, MAX_LIMIT);

    const rows = await db
      .select({
        id: marketListings.id,
        itemKey: marketListings.itemKey,
        title: marketListings.title,
        itemData: marketListings.itemData,
        icon: marketListings.icon,
        priceBld: marketListings.priceBld,
        sellerNickname: marketListings.sellerNickname,
        sellerSkinUrl: users.skinUrl,
        createdAt: marketListings.createdAt,
      })
      .from(marketListings)
      .leftJoin(users, eq(marketListings.sellerId, users.id))
      .where(eq(marketListings.status, "active"))
      .orderBy(desc(marketListings.createdAt), desc(marketListings.id))
      .limit(limit)
      .all();

    const items: MobileMarketItem[] = rows.map((row) => ({
      id: row.id,
      itemKey: row.itemKey,
      itemName: row.title,
      count: listingItemCount(row.itemData),
      priceBld: row.priceBld,
      seller: row.sellerNickname,
      sellerSkinUrl: row.sellerSkinUrl ?? null,
      createdAt: row.createdAt.toISOString(),
      // Дополнительно: готовая иконка предмета из ассетов сервера.
      icon: row.icon || null,
    }));

    return NextResponse.json(items, {
      headers: { "cache-control": "public, max-age=10, stale-while-revalidate=20" },
    });
  } catch (error) {
    console.error("Mobile market error:", error);
    return NextResponse.json({ error: "Ошибка сервера" }, { status: 500 });
  }
}
