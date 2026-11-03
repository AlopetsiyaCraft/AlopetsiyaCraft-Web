import { NextResponse } from "next/server";
import { asc, eq } from "drizzle-orm";
import { db } from "@/lib/db";
import { shopProducts } from "@/lib/db/schema";
import { itemRenderIconUrl } from "@/lib/mcAssets";
import { casePrizeChances } from "@/lib/shop";
import type { MobileShopProduct } from "@/lib/mobileApi";

/**
 * GET /api/mobile/shop — доступные товары магазина для Android.
 *
 * «Доступный» = shop_products.is_active (ровно как на /shop). Порядок —
 * sort_order, затем id.
 *
 * Маппинг под реальную схему:
 *   name        <- title
 *   priceBld    <- price_bld
 *   kind        <- kind
 *   imageUrl    <- иконка предмета из payload.material (только kind="item"),
 *                  иначе null: картинок у остальных товаров в схеме нет.
 *   priceChips  <- null: в shop_products цены в фишках не существует,
 *                  все товары продаются только за BLD.
 * Дополнительно отдаём icon — эмодзи из shop_products.icon.
 */
export async function GET() {
  try {
    const rows = await db
      .select()
      .from(shopProducts)
      .where(eq(shopProducts.isActive, true))
      .orderBy(asc(shopProducts.sortOrder), asc(shopProducts.id))
      .all();

    const items: MobileShopProduct[] = rows.map((row) => ({
      id: row.id,
      name: row.title,
      description: row.description,
      priceChips: null,
      priceBld: row.priceBld,
      imageUrl: productImageUrl(row.kind, row.payload),
      kind: row.kind,
      icon: row.icon,
      category: row.category,
      maxPerUser: row.maxPerUser ?? null,
      casePrizes:
        row.kind === "case" ? casePrizeChances(row.payload) : undefined,
    }));

    return NextResponse.json(items, {
      headers: { "cache-control": "public, max-age=60, stale-while-revalidate=120" },
    });
  } catch (error) {
    console.error("Mobile shop error:", error);
    return NextResponse.json({ error: "Ошибка сервера" }, { status: 500 });
  }
}

/**
 * Картинка товара. В каталоге есть только эмодзи-иконка, но у кастомных
 * предметов в payload лежит material — для них можно отдать рендер иконки.
 */
function productImageUrl(kind: string, payload: string): string | null {
  if (kind !== "item") return null;
  try {
    const parsed = JSON.parse(payload) as { material?: unknown; name?: unknown } | null;
    const material = typeof parsed?.material === "string" ? parsed.material.trim() : "";
    if (!material) return null;
    const name = typeof parsed?.name === "string" ? parsed.name : null;
    return itemRenderIconUrl(material, name) || null;
  } catch {
    return null;
  }
}
