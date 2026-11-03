import { NextRequest, NextResponse } from "next/server";
import { and, asc, desc, eq, inArray } from "drizzle-orm";
import { auth } from "@/lib/auth";
import { db } from "@/lib/db";
import {
  marketListings,
  marketOrders,
  marketSales,
  users,
} from "@/lib/db/schema";
import { MARKET_FEE_PERCENT, marketPriceStats } from "@/lib/market";
import {
  listingItemCount,
  type MobileMarketDetail,
  type MobileMarketListing,
  type MobileMarketOrder,
  type MobileMarketSale,
} from "@/lib/mobileApi";

/**
 * GET /api/mobile/market/[key] — карточка предмета на маркете.
 *
 * Auth required. Те же выборки, что на /market/[key]: активные лоты
 * (дешёвые сверху), активные заявки (дорогие сверху), последние 40 сделок.
 * 404, если предмет не встречается ни в лотах, ни в заявках, ни в сделках.
 * В market_* нет category/description — отдаём null.
 */

const MAX_SALES = 40;

function safeDecodeKey(value: string): string {
  try {
    return decodeURIComponent(value).toLowerCase();
  } catch {
    return value.toLowerCase();
  }
}

export async function GET(
  _request: NextRequest,
  { params }: { params: Promise<{ key: string }> }
) {
  try {
    const session = await auth();
    if (!session?.user?.id) {
      return NextResponse.json({ error: "Необходима авторизация" }, { status: 401 });
    }
    const viewerId = Number.parseInt(session.user.id, 10);
    if (!Number.isFinite(viewerId) || viewerId <= 0) {
      return NextResponse.json({ error: "Некорректная сессия" }, { status: 401 });
    }

    const { key } = await params;
    const itemKey = safeDecodeKey(key);

    const [me, listings, orders, sales] = await Promise.all([
      db
        .select({ id: users.id, nickname: users.nickname, bld: users.bld })
        .from(users)
        .where(eq(users.id, viewerId))
        .get(),
      db
        .select()
        .from(marketListings)
        .where(
          and(
            eq(marketListings.itemKey, itemKey),
            eq(marketListings.status, "active")
          )
        )
        .orderBy(asc(marketListings.priceBld), asc(marketListings.createdAt))
        .all(),
      db
        .select()
        .from(marketOrders)
        .where(
          and(
            eq(marketOrders.itemKey, itemKey),
            eq(marketOrders.status, "active")
          )
        )
        .orderBy(desc(marketOrders.priceBld), asc(marketOrders.createdAt))
        .all(),
      db
        .select()
        .from(marketSales)
        .where(eq(marketSales.itemKey, itemKey))
        .orderBy(desc(marketSales.createdAt))
        .limit(MAX_SALES)
        .all(),
    ]);

    if (!me) {
      return NextResponse.json({ error: "Аккаунт не найден" }, { status: 404 });
    }

    const known = listings[0] ?? sales[0] ?? orders[0];
    if (!known) {
      return NextResponse.json({ error: "Предмет не найден" }, { status: 404 });
    }

    const stats = marketPriceStats(listings, sales);
    const bld = me.bld ?? 0;

    const sellerIds = [...new Set(listings.map((listing) => listing.sellerId))];
    const sellerRows =
      sellerIds.length > 0
        ? await db
            .select({ id: users.id, skinUrl: users.skinUrl })
            .from(users)
            .where(inArray(users.id, sellerIds))
            .all()
        : [];
    const sellerSkinById = new Map(
      sellerRows.map((seller) => [seller.id, seller.skinUrl])
    );

    const mobileListings: MobileMarketListing[] = listings.map((listing) => {
      const isOwn = listing.sellerId === viewerId;
      return {
        id: listing.id,
        itemKey: listing.itemKey,
        sellerId: listing.sellerId,
        sellerNickname: listing.sellerNickname,
        sellerSkinUrl: sellerSkinById.get(listing.sellerId) ?? null,
        title: listing.title,
        icon: listing.icon || null,
        itemCount: listingItemCount(listing.itemData),
        priceBld: listing.priceBld,
        createdAt: listing.createdAt.toISOString(),
        isOwn,
        canBuy: !isOwn && bld >= listing.priceBld,
        canCancel: isOwn,
      };
    });

    const mobileSales: MobileMarketSale[] = sales.map((sale) => ({
      id: sale.id,
      itemKey: sale.itemKey,
      title: sale.title,
      icon: sale.icon || null,
      sellerId: sale.sellerId,
      sellerNickname: sale.sellerNickname,
      buyerId: sale.buyerId,
      buyerNickname: sale.buyerNickname,
      priceBld: sale.priceBld,
      feeBld: sale.feeBld,
      createdAt: sale.createdAt.toISOString(),
    }));

    const mobileOrders: MobileMarketOrder[] = orders.map((order) => {
      const isOwn = order.userId === viewerId;
      return {
        id: order.id,
        itemKey: order.itemKey,
        userId: order.userId,
        nickname: order.nickname,
        title: order.title,
        icon: order.icon || null,
        priceBld: order.priceBld,
        status: order.status,
        createdAt: order.createdAt.toISOString(),
        isOwn,
        canCancel: isOwn,
      };
    });

    const payload: MobileMarketDetail = {
      itemKey,
      name: known.title,
      icon: known.icon || null,
      material: known.material,
      category: null,
      description: null,
      activeListingCount: listings.length,
      ...stats,
      bestOrderPrice: orders[0]?.priceBld ?? null,
      feePercent: MARKET_FEE_PERCENT,
      bld,
      listings: mobileListings,
      sales: mobileSales,
      orders: mobileOrders,
    };

    return NextResponse.json(payload, {
      headers: { "cache-control": "private, no-store", vary: "Cookie" },
    });
  } catch (error) {
    console.error("Mobile market detail error:", error);
    return NextResponse.json({ error: "Ошибка сервера" }, { status: 500 });
  }
}
