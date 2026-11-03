import { NextRequest, NextResponse } from "next/server";
import { eq } from "drizzle-orm";
import { auth } from "@/lib/auth";
import { db } from "@/lib/db";
import { users } from "@/lib/db/schema";
import {
  filterAndSortMarketCatalog,
  loadMarketOverview,
} from "@/lib/marketOverview";
import type {
  MobileMarketCatalogRow,
  MobileMarketMain,
  MobileMarketRecentSale,
} from "@/lib/mobileApi";

/**
 * GET /api/mobile/market/main?q=&sort=supply|price|name
 *
 * Auth optional: гостю viewer=null, залогиненному — его bld. Данные и
 * фильтр/сортировка полностью совпадают с /market: каталог по itemKey,
 * спрос, последние 60 сделок и те же stats.
 */

const SORTS = new Set(["supply", "price", "name", "new"]);

export async function GET(request: NextRequest) {
  try {
    const session = await auth();
    const viewerId = session?.user?.id
      ? Number.parseInt(session.user.id, 10)
      : null;
    const q = (request.nextUrl.searchParams.get("q") ?? "").trim();
    const rawSort = request.nextUrl.searchParams.get("sort") ?? "supply";
    const sort = SORTS.has(rawSort) ? rawSort : "supply";

    const [overview, viewer] = await Promise.all([
      loadMarketOverview(),
      viewerId && Number.isFinite(viewerId) && viewerId > 0
        ? db
            .select({ bld: users.bld })
            .from(users)
            .where(eq(users.id, viewerId))
            .get()
        : null,
    ]);

    const catalog: MobileMarketCatalogRow[] = filterAndSortMarketCatalog(
      overview.catalog,
      q,
      sort
    ).map((row) => ({
      itemKey: row.itemKey,
      title: row.title,
      icon: row.icon || null,
      material: row.material,
      supply: row.supply,
      floor: row.floor,
      lastSale: row.lastSale,
      demand: row.demand,
    }));

    const recentSales: MobileMarketRecentSale[] = overview.recentSales.map(
      (sale) => ({
        id: sale.id,
        itemKey: sale.itemKey,
        title: sale.title,
        icon: sale.icon || null,
        sellerNickname: sale.sellerNickname,
        buyerNickname: sale.buyerNickname,
        priceBld: sale.priceBld,
        createdAt: sale.createdAt.toISOString(),
      })
    );

    const payload: MobileMarketMain = {
      q,
      sort,
      stats: overview.stats,
      catalog,
      recentSales,
      viewer: viewer ? { bld: viewer.bld ?? 0 } : null,
    };

    return NextResponse.json(payload, {
      headers: { "cache-control": "no-store" },
    });
  } catch (error) {
    console.error("Mobile market main error:", error);
    return NextResponse.json({ error: "Ошибка сервера" }, { status: 500 });
  }
}
