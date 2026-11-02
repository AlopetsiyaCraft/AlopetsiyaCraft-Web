/**
 * Общие утилиты и типы ответов для JSON-API мобильного приложения.
 *
 * Здесь только чистые функции без обращений к БД, чтобы их можно было
 * переиспользовать в роутах /api/mobile/*.
 */

/** Разбор ?limit=: отсутствующее/битое значение заменяется на fallback. */
export function parseLimit(
  raw: string | null | undefined,
  fallback: number,
  max: number
): number {
  const parsed = Number.parseInt(raw ?? "", 10);
  if (!Number.isFinite(parsed) || parsed < 1) return fallback;
  return Math.min(parsed, max);
}

/** Сколько слотов контейнера занято (null/дырки не считаются). */
export function occupiedSlotCount(container: readonly (unknown | null)[] | undefined): number {
  if (!container) return 0;
  let occupied = 0;
  for (const slot of container) {
    if (slot != null) occupied += 1;
  }
  return occupied;
}

/**
 * Количество предметов в лоте. В item_data лежит снимок стека, но у старых
 * лотов поле может отсутствовать — тогда считаем, что предмет один.
 */
export function listingItemCount(itemData: string | null | undefined): number {
  if (!itemData) return 1;
  try {
    const parsed = JSON.parse(itemData) as { count?: unknown } | null;
    const count = Number(parsed?.count);
    return Number.isFinite(count) && count > 0 ? Math.floor(count) : 1;
  } catch {
    return 1;
  }
}

export interface MobileGalleryItem {
  id: number;
  url: string;
  thumbUrl: string;
  caption: string | null;
  nickname: string;
  skinUrl: string | null;
  seasonId: number;
  createdAt: string;
}

export interface MobileMarketItem {
  id: number;
  itemKey: string;
  itemName: string;
  count: number;
  priceBld: number;
  seller: string;
  sellerSkinUrl: string | null;
  createdAt: string;
  /** Готовая иконка предмета (/api/mc-icon/...) или null. */
  icon: string | null;
}

export interface MobileShopProduct {
  id: number;
  name: string;
  description: string;
  /** В shop_products нет цены в фишках — поле всегда null, оставлено для контракта. */
  priceChips: number | null;
  priceBld: number;
  /** Готовая картинка товара; null, если у товара только эмодзи-иконка. */
  imageUrl: string | null;
  kind: string;
  /** Эмодзи-иконка из shop_products.icon (дополнительное поле для UI). */
  icon: string;
}

export interface MobileFriend {
  nickname: string;
  skinUrl: string | null;
  online: boolean;
}

export interface MobileWalletEntry {
  id: number;
  amount: number;
  reason: string;
  createdAt: string;
  /** "bld" | "chips" — дополнительное поле, чтобы сумма была однозначной. */
  currency: "bld" | "chips";
}

export interface MobileNotification {
  id: number;
  text: string;
  createdAt: string;
  read: boolean;
  /** Дополнительные поля исходного уведомления. */
  type: string;
  body: string | null;
  link: string | null;
}

export interface MobileInventorySummary {
  main: number;
  armor: number;
  offhand: number;
  enderChest: number;
}

export interface MobileMe {
  nickname: string;
  skinUrl: string | null;
  bld: number;
  chips: number;
  friends: MobileFriend[];
  friendRequests: number;
  unreadNotifications: number;
  inventory: MobileInventorySummary;
  wallet: MobileWalletEntry[];
  notifications: MobileNotification[];
}
