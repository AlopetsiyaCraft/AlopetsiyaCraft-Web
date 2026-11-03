import { and, eq, gte, sql } from "drizzle-orm";
import type { LibSQLDatabase } from "drizzle-orm/libsql";
import type * as schemaTypes from "@/lib/db/schema";
import { db } from "@/lib/db";
import {
  marketListings,
  marketSales,
  notifications,
  playerInventories,
  shopOrders,
  users,
  walletLedger,
} from "@/lib/db/schema";
import { parseInventoryData, type ContainerKey, type InventoryStack } from "@/lib/inventory";
import { localizeItemSmart, itemRenderIconUrl } from "@/lib/mcAssets";
import { notifyDiscordEvent, notifyDiscordUser } from "@/lib/discord";
import { adjustBld } from "@/lib/economy";

/** Клиент БД, с которым умеют работать функции маркета (прод или тест). */
export type MarketDb = LibSQLDatabase<typeof schemaTypes>;

/** Комиссия маркета в процентах: уходит из выплаты продавцу. */
export const MARKET_FEE_PERCENT = 5;

export function feeFor(priceBld: number): number {
  return Math.max(0, Math.round((priceBld * MARKET_FEE_PERCENT) / 100));
}

/** Статистика цены предмета — те же цифры, что на /market/[key]. */
export function marketPriceStats(
  listings: readonly { priceBld: number }[],
  sales: readonly { priceBld: number }[]
): {
  floorPrice: number | null;
  lastSalePrice: number | null;
  averagePrice: number | null;
  maxPrice: number | null;
} {
  return {
    floorPrice: listings[0]?.priceBld ?? null,
    lastSalePrice: sales[0]?.priceBld ?? null,
    averagePrice: sales.length
      ? Math.round(sales.reduce((sum, sale) => sum + sale.priceBld, 0) / sales.length)
      : null,
    maxPrice: sales.length ? Math.max(...sales.map((sale) => sale.priceBld)) : null,
  };
}

/** Итоги продавца/покупателя по списку сделок — как на /market/my. */
export function marketTotalsForUser(
  sales: readonly {
    sellerId: number;
    buyerId: number;
    priceBld: number;
    feeBld: number;
  }[],
  userId: number
): { earned: number; spent: number } {
  let earned = 0;
  let spent = 0;
  for (const sale of sales) {
    if (sale.sellerId === userId) earned += sale.priceBld - sale.feeBld;
    if (sale.buyerId === userId) spent += sale.priceBld;
  }
  return { earned, spent };
}

export function marketItemKey(material: string): string {
  return material.trim().toLowerCase();
}

/** Название и иконка предмета для витрины. */
export async function resolveItemMeta(
  material: string,
  fallbackName?: string | null
): Promise<{ title: string; icon: string }> {
  const title = await localizeItemSmart(material, fallbackName || material);
  const icon = itemRenderIconUrl(material, fallbackName || null) ?? "";
  return { title, icon };
}

/** Человеческое название предмета для заказа моду. */
export function itemDisplayName(stack: InventoryStack): string {
  return stack.name || stack.id;
}

/** Превращает стек инвентаря в payload для мода (kind=item). */
export function stackToShopPayload(stack: InventoryStack): Record<string, unknown> {
  const enchants: Record<string, number> = {};
  for (const enchantment of stack.enchantments ?? []) {
    enchants[enchantment.id] = enchantment.lvl;
  }
  return {
    material: stack.id,
    count: 1,
    name: stack.name,
    lore: stack.lore ?? [],
    enchants,
  };
}

/**
 * Списывает один предмет из последнего снимка инвентаря игрока.
 * Возвращает стек для лота или ошибку.
 *
 * Запись — оптимистичный compare-and-swap: читаем снимок, считаем новый JSON
 * и пишем его только если в БД всё ещё лежит прочитанная строка. Два
 * параллельных лота из одного слота больше не могут создать дубль предмета:
 * второй UPDATE вернёт 0 изменённых строк и перечитает снимок.
 */
export async function takeInventoryItem(
  nickname: string,
  container: ContainerKey,
  slot: number,
  database: MarketDb = db
): Promise<{ stack: InventoryStack } | { error: string }> {
  const key = nickname.toLowerCase();

  for (let attempt = 0; attempt < 5; attempt++) {
    const row = await database
      .select({ data: playerInventories.data })
      .from(playerInventories)
      .where(eq(playerInventories.nickname, key))
      .get();
    if (!row) return { error: "Инвентарь ещё не сохранялся — зайди на сервер и выйди" };

    const inventory = parseInventoryData(row.data);
    if (!inventory) return { error: "Не удалось прочитать инвентарь" };
    const list = inventory.containers[container];
    const stack = list?.[slot];
    if (!stack) {
      return {
        error:
          attempt === 0
            ? "Предмет не найден — обнови снимок инвентаря"
            : "Инвентарь обновился — обнови снимок и попробуй снова",
      };
    }

    list[slot] = stack.count > 1 ? { ...stack, count: stack.count - 1 } : null;

    const updated = await database
      .update(playerInventories)
      .set({ data: JSON.stringify(inventory), updatedAt: new Date() })
      .where(
        and(eq(playerInventories.nickname, key), eq(playerInventories.data, row.data))
      )
      .run();
    if (updated.rowsAffected > 0) {
      return { stack: { ...stack, count: 1 } };
    }
  }

  return { error: "Инвентарь постоянно меняется — попробуй ещё раз" };
}

/** Возвращает предмет в снимок инвентаря (отмена лота). */
export async function returnInventoryItem(
  nickname: string,
  stack: InventoryStack,
  database: MarketDb = db
): Promise<boolean> {
  const key = nickname.toLowerCase();

  for (let attempt = 0; attempt < 5; attempt++) {
    const row = await database
      .select({ data: playerInventories.data })
      .from(playerInventories)
      .where(eq(playerInventories.nickname, key))
      .get();
    if (!row) return false;
    const inventory = parseInventoryData(row.data);
    if (!inventory) return false;

    let placed = false;
    const containers: ContainerKey[] = ["main", "enderChest"];
    for (const container of containers) {
      const list = inventory.containers[container];
      // Сначала добиваем существующую стопку того же предмета.
      for (let i = 0; i < list.length && !placed; i++) {
        const existing = list[i];
        if (existing && existing.id === stack.id && existing.count < 64) {
          list[i] = { ...existing, count: existing.count + 1 };
          placed = true;
        }
      }
      // Затем — первый свободный слот.
      for (let i = 0; i < list.length && !placed; i++) {
        if (list[i] == null) {
          list[i] = { ...stack, count: 1 };
          placed = true;
        }
      }
      if (placed) break;
    }
    if (!placed) return false;

    const updated = await database
      .update(playerInventories)
      .set({ data: JSON.stringify(inventory), updatedAt: new Date() })
      .where(
        and(eq(playerInventories.nickname, key), eq(playerInventories.data, row.data))
      )
      .run();
    if (updated.rowsAffected > 0) return true;
  }

  return false;
}

/** Создаёт заказ на выдачу предмета покупателю. */
export async function createDeliveryOrder(
  params: {
    buyerId: number;
    buyerNickname: string;
    listing: {
      itemKey: string;
      title: string;
      material: string;
      itemData: string;
      priceBld: number;
    };
  },
  database: MarketDb = db
): Promise<number | null> {
  let stack: InventoryStack | null = null;
  try {
    stack = JSON.parse(params.listing.itemData) as InventoryStack;
  } catch {
    stack = null;
  }
  const payload = stack
    ? stackToShopPayload(stack)
    : { material: params.listing.material, count: 1 };

  const inserted = await database
    .insert(shopOrders)
    .values({
      userId: params.buyerId,
      productId: null,
      nickname: params.buyerNickname,
      productTitle: `Маркет: ${params.listing.title}`,
      kind: "item",
      priceBld: params.listing.priceBld,
      payload: JSON.stringify(payload),
      status: "pending",
    })
    .run();
  return Number(inserted.lastInsertRowid);
}

export interface SaleResult {
  ok: boolean;
  error?: string;
  feeBld?: number;
  sellerGain?: number;
  refundBld?: number;
  /** Сколько BLD возвращено покупателю при откате неудачной сделки. */
  refundedBld?: number;
}

/**
 * Завершает продажу лота.
 *
 * payment = "charge" — покупатель платит сейчас (прямая покупка).
 * payment = "reserved" — BLD уже списаны при создании заявки, разницу
 * возвращаем покупателю.
 *
 * Если после движения денег что-то падает, catch возвращает лот в продажу и
 * компенсирует все начисления: покупатель не остаётся без денег и предмета,
 * а компенсации попадают в wallet_ledger отдельными строками.
 */
export async function completeSale(params: {
  listing: {
    id: number;
    sellerId: number;
    sellerNickname: string;
    itemKey: string;
    title: string;
    material: string;
    icon: string;
    itemData: string;
    priceBld: number;
  };
  buyer: { id: number; nickname: string };
  payment: "charge" | "reserved";
  reservedBld?: number;
  database?: MarketDb;
}): Promise<SaleResult> {
  const { listing, buyer } = params;
  const database = params.database ?? db;
  if (listing.sellerId === buyer.id) {
    return { ok: false, error: "Нельзя купить свой лот" };
  }

  const claimed = await database
    .update(marketListings)
    .set({
      status: "sold",
      buyerId: buyer.id,
      buyerNickname: buyer.nickname,
      soldAt: new Date(),
    })
    .where(and(eq(marketListings.id, listing.id), eq(marketListings.status, "active")))
    .run();
  if (claimed.rowsAffected === 0) {
    return { ok: false, error: "Лот уже продан" };
  }

  const fee = feeFor(listing.priceBld);
  const sellerGain = listing.priceBld - fee;
  const reservedTotal = params.reservedBld ?? listing.priceBld;
  let refund = 0;
  let buyerCharged = 0;
  let buyerRefunded = 0;
  let sellerCredited = 0;

  try {
    if (params.payment === "charge") {
      const charged = await database
        .update(users)
        .set({ bld: sql`bld - ${listing.priceBld}` })
        .where(and(eq(users.id, buyer.id), gte(users.bld, listing.priceBld)))
        .run();
      if (charged.rowsAffected === 0) {
        await database
          .update(marketListings)
          .set({ status: "active", buyerId: null, buyerNickname: null, soldAt: null })
          .where(eq(marketListings.id, listing.id))
          .run();
        return { ok: false, error: "Недостаточно BLD" };
      }
      buyerCharged = listing.priceBld;

      const buyerRow = await database
        .select({ bld: users.bld })
        .from(users)
        .where(eq(users.id, buyer.id))
        .get();
      await database
        .insert(walletLedger)
        .values({
          userId: buyer.id,
          currency: "bld",
          amount: -listing.priceBld,
          balanceAfter: buyerRow?.bld ?? 0,
          reason: `Маркет: ${listing.title}`,
          refType: "market_listing",
          refId: listing.id,
        })
        .run();
    } else {
      refund = Math.max(0, reservedTotal - listing.priceBld);
      if (refund > 0) {
        await adjustBld(database, {
          userId: buyer.id,
          delta: refund,
          reason: `Маркет: разница по заявке (${listing.title})`,
          refType: "market_listing",
          refId: listing.id,
        });
        buyerRefunded = refund;
      }
    }

    await adjustBld(database, {
      userId: listing.sellerId,
      delta: sellerGain,
      reason: `Маркет: продажа ${listing.title} (комиссия ${fee} BLD)`,
      refType: "market_listing",
      refId: listing.id,
    });
    sellerCredited = sellerGain;

    const orderId = await createDeliveryOrder(
      {
        buyerId: buyer.id,
        buyerNickname: buyer.nickname,
        listing,
      },
      database
    );
    if (!orderId) {
      throw new Error("Не удалось создать заказ на выдачу предмета");
    }

    const link = `/market/${encodeURIComponent(listing.itemKey)}`;
    await database
      .insert(notifications)
      .values({
        userId: listing.sellerId,
        type: "market",
        title: "Предмет продан",
        body: `${listing.title} — ${listing.priceBld} BLD (на баланс ${sellerGain})`,
        link,
      })
      .run();
    await database
      .insert(notifications)
      .values({
        userId: buyer.id,
        type: "market",
        title: "Покупка на маркете",
        body: `${listing.title} — ${listing.priceBld} BLD. Предмет выдадут в игре.`,
        link,
      })
      .run();

    await database
      .insert(marketSales)
      .values({
        itemKey: listing.itemKey,
        title: listing.title,
        material: listing.material,
        icon: listing.icon,
        priceBld: listing.priceBld,
        feeBld: fee,
        sellerId: listing.sellerId,
        sellerNickname: listing.sellerNickname,
        buyerId: buyer.id,
        buyerNickname: buyer.nickname,
      })
      .run();
  } catch (error) {
    console.error("Market sale error:", error);

    // Лот снова в продажу: предмет остаётся представленным лотом и не теряется.
    try {
      await database
        .update(marketListings)
        .set({ status: "active", buyerId: null, buyerNickname: null, soldAt: null })
        .where(and(eq(marketListings.id, listing.id), eq(marketListings.status, "sold")))
        .run();
    } catch (revertError) {
      console.error("Market listing revert error:", revertError);
    }

    // Снимаем с продавца уже начисленную выплату (не больше, чем у него есть).
    if (sellerCredited > 0) {
      try {
        await adjustBld(database, {
          userId: listing.sellerId,
          delta: -sellerCredited,
          reason: `Маркет: откат продажи ${listing.title}`,
          refType: "market_listing",
          refId: listing.id,
        });
      } catch (refundError) {
        console.error("Market seller rollback error:", refundError);
      }
    }

    // Покупателю возвращаем всё, что он заплатил: при charge — списанное
    // сейчас, при reserved — остаток от резерва (разницу уже вернули выше).
    const buyerRefund =
      params.payment === "charge"
        ? buyerCharged
        : Math.max(0, reservedTotal - buyerRefunded);
    let refundedBld = 0;
    if (buyerRefund > 0) {
      try {
        await adjustBld(database, {
          userId: buyer.id,
          delta: buyerRefund,
          reason: `Маркет: возврат за неудачную сделку (${listing.title})`,
          refType: "market_listing",
          refId: listing.id,
        });
        refundedBld = buyerRefund;
      } catch (refundError) {
        console.error("Market buyer refund error:", refundError);
      }
    }

    return {
      ok: false,
      error: "Не удалось завершить сделку — средства возвращены",
      refundedBld,
    };
  }

  // Discord — после успешной сделки и вне блока денег: сбой вебхука
  // не должен откатывать уже завершённую покупку.
  try {
    await notifyDiscordUser(
      listing.sellerId,
      `💰 Продан «${listing.title}» за ${listing.priceBld} BLD. На баланс: ${sellerGain} BLD.`
    );
    await notifyDiscordUser(
      buyer.id,
      `🛒 Куплен «${listing.title}» за ${listing.priceBld} BLD. Предмет выдадут в игре.`
    );
    await notifyDiscordEvent({
      title: "Сделка на маркете",
      description: `${listing.title} · ${listing.priceBld} BLD\n${listing.sellerNickname} → ${buyer.nickname}`,
      link: `/market/${encodeURIComponent(listing.itemKey)}`,
    });
  } catch (notifyError) {
    console.error("Market Discord notify error:", notifyError);
  }

  return { ok: true, feeBld: fee, sellerGain, refundBld: refund };
}

