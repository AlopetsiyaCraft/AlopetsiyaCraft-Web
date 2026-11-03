import { NextRequest, NextResponse } from "next/server";
import { and, count, desc, eq, sql } from "drizzle-orm";
import { auth } from "@/lib/auth";
import { db } from "@/lib/db";
import { shopOrders } from "@/lib/db/schema";
import {
  parseLimit,
  parseOffset,
  type MobileShopOrder,
  type MobileShopOrders,
} from "@/lib/mobileApi";

/**
 * GET /api/mobile/shop/orders?limit=50&offset=0 — «Мои покупки» для Android.
 *
 * Auth required. Постраничный список заказов (новые сверху), total — всего
 * заказов. totalSpent — сумма price_bld по заказам pending/delivered:
 * возвращённые (refunded) и failed деньги не считаются потраченными.
 * Страницы дают клиенту все покупки для подсчёта max_per_user.
 */

const DEFAULT_LIMIT = 50;
const MAX_LIMIT = 100;

export async function GET(request: NextRequest) {
  try {
    const session = await auth();
    if (!session?.user?.id) {
      return NextResponse.json({ error: "Необходима авторизация" }, { status: 401 });
    }
    const userId = Number.parseInt(session.user.id, 10);
    if (!Number.isFinite(userId) || userId <= 0) {
      return NextResponse.json({ error: "Некорректная сессия" }, { status: 401 });
    }

    const limit = parseLimit(
      request.nextUrl.searchParams.get("limit"),
      DEFAULT_LIMIT,
      MAX_LIMIT
    );
    const offset = parseOffset(request.nextUrl.searchParams.get("offset"));

    const [rows, totalRow, spentRow] = await Promise.all([
      db
        .select({
          id: shopOrders.id,
          productId: shopOrders.productId,
          productTitle: shopOrders.productTitle,
          kind: shopOrders.kind,
          priceBld: shopOrders.priceBld,
          status: shopOrders.status,
          createdAt: shopOrders.createdAt,
          error: shopOrders.error,
        })
        .from(shopOrders)
        .where(eq(shopOrders.userId, userId))
        .orderBy(desc(shopOrders.createdAt), desc(shopOrders.id))
        .limit(limit)
        .offset(offset)
        .all(),
      db
        .select({ total: count() })
        .from(shopOrders)
        .where(eq(shopOrders.userId, userId))
        .get(),
      db
        .select({
          total: sql<number>`coalesce(sum(${shopOrders.priceBld}), 0)`,
        })
        .from(shopOrders)
        .where(
          and(
            eq(shopOrders.userId, userId),
            sql`${shopOrders.status} IN ('pending', 'delivered')`
          )
        )
        .get(),
    ]);

    const orders: MobileShopOrder[] = rows.map((row) => ({
      id: row.id,
      productId: row.productId ?? null,
      title: row.productTitle,
      kind: row.kind,
      priceBld: row.priceBld,
      status: row.status,
      createdAt: row.createdAt.toISOString(),
      error: row.error ?? null,
    }));

    const payload: MobileShopOrders = {
      orders,
      total: totalRow?.total ?? 0,
      totalSpent: Number(spentRow?.total ?? 0),
      limit,
      offset,
    };

    return NextResponse.json(payload, {
      headers: { "cache-control": "private, no-store", vary: "Cookie" },
    });
  } catch (error) {
    console.error("Mobile shop orders error:", error);
    return NextResponse.json({ error: "Ошибка сервера" }, { status: 500 });
  }
}
