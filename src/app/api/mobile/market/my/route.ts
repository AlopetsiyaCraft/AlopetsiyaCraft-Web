import { NextResponse } from "next/server";
import { and, count, desc, eq, or } from "drizzle-orm";
import { auth } from "@/lib/auth";
import { db } from "@/lib/db";
import {
  marketListings,
  marketOrders,
  marketSales,
  users,
} from "@/lib/db/schema";
import { marketTotalsForUser } from "@/lib/market";
import {
  listingItemCount,
  type MobileMarketListing,
  type MobileMarketMy,
  type MobileMarketMySale,
  type MobileMarketOrder,
} from "@/lib/mobileApi";

/**
 * GET /api/mobile/market/my — «Мои лоты» для Android.
 *
 * Auth required. Активные лоты, активные и отменённые заявки, последние 30
 * сделок (продажи и покупки). Итоги earned/spent считаются по этим 30 сделкам,
 * как на /market/my. canCancel у активных лотов/заявок — UI-подсказка:
 * сервер всё равно проверит владельца, статус и место в инвентаре.
 */

const MAX_SALES = 30;

export async function GET() {
  try {
    const session = await auth();
    if (!session?.user?.id) {
      return NextResponse.json({ error: "Необходима авторизация" }, { status: 401 });
    }
    const userId = Number.parseInt(session.user.id, 10);
    if (!Number.isFinite(userId) || userId <= 0) {
      return NextResponse.json({ error: "Некорректная сессия" }, { status: 401 });
    }

    const [
      me,
      listings,
      activeOrders,
      cancelledOrders,
      sales,
      soldCountRow,
      boughtCountRow,
    ] = await Promise.all([
      db
        .select({
          id: users.id,
          nickname: users.nickname,
          skinUrl: users.skinUrl,
          bld: users.bld,
        })
        .from(users)
        .where(eq(users.id, userId))
        .get(),
      db
        .select()
        .from(marketListings)
        .where(
          and(
            eq(marketListings.sellerId, userId),
            eq(marketListings.status, "active")
          )
        )
        .orderBy(desc(marketListings.createdAt))
        .all(),
      db
        .select()
        .from(marketOrders)
        .where(
          and(eq(marketOrders.userId, userId), eq(marketOrders.status, "active"))
        )
        .orderBy(desc(marketOrders.createdAt))
        .all(),
      db
        .select()
        .from(marketOrders)
        .where(
          and(
            eq(marketOrders.userId, userId),
            eq(marketOrders.status, "cancelled")
          )
        )
        .orderBy(desc(marketOrders.createdAt))
        .all(),
      db
        .select()
        .from(marketSales)
        .where(or(eq(marketSales.sellerId, userId), eq(marketSales.buyerId, userId)))
        .orderBy(desc(marketSales.createdAt))
        .limit(MAX_SALES)
        .all(),
      db
        .select({ total: count() })
        .from(marketSales)
        .where(eq(marketSales.sellerId, userId))
        .get(),
      db
        .select({ total: count() })
        .from(marketSales)
        .where(eq(marketSales.buyerId, userId))
        .get(),
    ]);

    if (!me) {
      return NextResponse.json({ error: "Аккаунт не найден" }, { status: 404 });
    }

    const mobileListings: MobileMarketListing[] = listings.map((listing) => ({
      id: listing.id,
      itemKey: listing.itemKey,
      sellerId: listing.sellerId,
      sellerNickname: listing.sellerNickname,
      sellerSkinUrl: me.skinUrl ?? null,
      title: listing.title,
      icon: listing.icon || null,
      itemCount: listingItemCount(listing.itemData),
      priceBld: listing.priceBld,
      createdAt: listing.createdAt.toISOString(),
      isOwn: true,
      canBuy: false,
      canCancel: true,
    }));

    const mapOrder = (order: typeof marketOrders.$inferSelect): MobileMarketOrder => ({
      id: order.id,
      itemKey: order.itemKey,
      userId: order.userId,
      nickname: order.nickname,
      title: order.title,
      icon: order.icon || null,
      priceBld: order.priceBld,
      status: order.status,
      createdAt: order.createdAt.toISOString(),
      isOwn: order.userId === userId,
      canCancel: order.status === "active",
    });

    const mobileSales: MobileMarketMySale[] = sales.map((sale) => {
      const sold = sale.sellerId === userId;
      return {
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
        role: sold ? "sold" : "bought",
        counterparty: sold ? sale.buyerNickname : sale.sellerNickname,
        amountBld: sold ? sale.priceBld - sale.feeBld : sale.priceBld,
      };
    });

    const { earned, spent } = marketTotalsForUser(sales, userId);

    const payload: MobileMarketMy = {
      bld: me.bld ?? 0,
      listings: mobileListings,
      orders: {
        active: activeOrders.map(mapOrder),
        cancelled: cancelledOrders.map(mapOrder),
      },
      sales: mobileSales,
      totalEarned: earned,
      totalSpent: spent,
      counts: {
        activeListings: mobileListings.length,
        activeOrders: activeOrders.length,
        cancelledOrders: cancelledOrders.length,
        sold: soldCountRow?.total ?? 0,
        bought: boughtCountRow?.total ?? 0,
      },
    };

    return NextResponse.json(payload, {
      headers: { "cache-control": "private, no-store", vary: "Cookie" },
    });
  } catch (error) {
    console.error("Mobile market my error:", error);
    return NextResponse.json({ error: "Ошибка сервера" }, { status: 500 });
  }
}
