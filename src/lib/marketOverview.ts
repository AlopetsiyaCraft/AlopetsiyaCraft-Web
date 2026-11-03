import { count, desc, eq, sql } from "drizzle-orm";
import { db } from "./db";
import { marketListings, marketOrders, marketSales } from "./db/schema";

/**
 * Общая сборка главной страницы маркета (/market и /api/mobile/market/main):
 * каталог по itemKey, спрос, последние сделки и статистика. Логика фильтра/
 * сортировки тоже здесь, чтобы сайт и приложение не расходились.
 */

export interface MarketCatalogRow {
  itemKey: string;
  title: string;
  icon: string;
  material: string;
  supply: number;
  floor: number;
  lastSale: number | null;
  demand: number;
}

export interface MarketOverviewStats {
  listingTotal: number;
  orderTotal: number;
  recentSalesCount: number;
  averageSale: number;
  volume: number;
}

export interface MarketOverview {
  stats: MarketOverviewStats;
  catalog: MarketCatalogRow[];
  recentSales: Array<typeof marketSales.$inferSelect>;
}

export async function loadMarketOverview(): Promise<MarketOverview> {
  const [catalogRows, demandRows, recentSales, listingTotal, orderTotal] =
    await Promise.all([
      db
        .select({
          itemKey: marketListings.itemKey,
          title: sql<string>`min(${marketListings.title})`,
          icon: sql<string>`min(${marketListings.icon})`,
          material: sql<string>`min(${marketListings.material})`,
          supply: count(),
          floor: sql<number>`min(${marketListings.priceBld})`,
        })
        .from(marketListings)
        .where(eq(marketListings.status, "active"))
        .groupBy(marketListings.itemKey)
        .all(),
      db
        .select({ itemKey: marketOrders.itemKey, demand: count() })
        .from(marketOrders)
        .where(eq(marketOrders.status, "active"))
        .groupBy(marketOrders.itemKey)
        .all(),
      db
        .select()
        .from(marketSales)
        .orderBy(desc(marketSales.createdAt))
        .limit(60)
        .all(),
      db
        .select({ total: count() })
        .from(marketListings)
        .where(eq(marketListings.status, "active"))
        .get(),
      db
        .select({ total: count() })
        .from(marketOrders)
        .where(eq(marketOrders.status, "active"))
        .get(),
    ]);

  const demandByKey = new Map(demandRows.map((row) => [row.itemKey, row.demand]));
  const lastSaleByKey = new Map<string, number>();
  for (const sale of recentSales) {
    if (!lastSaleByKey.has(sale.itemKey)) {
      lastSaleByKey.set(sale.itemKey, sale.priceBld);
    }
  }

  const catalog: MarketCatalogRow[] = catalogRows.map((row) => ({
    itemKey: row.itemKey,
    title: row.title,
    icon: row.icon,
    material: row.material,
    supply: Number(row.supply),
    floor: Number(row.floor),
    lastSale: lastSaleByKey.get(row.itemKey) ?? null,
    demand: demandByKey.get(row.itemKey) ?? 0,
  }));

  const volume = recentSales.reduce((sum, sale) => sum + sale.priceBld, 0);

  return {
    stats: {
      listingTotal: listingTotal?.total ?? 0,
      orderTotal: orderTotal?.total ?? 0,
      recentSalesCount: recentSales.length,
      averageSale:
        recentSales.length > 0 ? Math.round(volume / recentSales.length) : 0,
      volume,
    },
    catalog,
    recentSales,
  };
}

/** Фильтр/сортировка каталога точно как на /market. */
export function filterAndSortMarketCatalog(
  catalog: readonly MarketCatalogRow[],
  q: string,
  sort: string
): MarketCatalogRow[] {
  const query = q.trim().toLowerCase();
  const filtered = query
    ? catalog.filter(
        (item) =>
          item.title.toLowerCase().includes(query) ||
          item.material.toLowerCase().includes(query) ||
          item.itemKey.toLowerCase().includes(query)
      )
    : catalog;

  return [...filtered].sort((a, b) => {
    if (sort === "price") return a.floor - b.floor;
    if (sort === "name") return a.title.localeCompare(b.title, "ru");
    if (sort === "new") return 0;
    return b.supply - a.supply;
  });
}
