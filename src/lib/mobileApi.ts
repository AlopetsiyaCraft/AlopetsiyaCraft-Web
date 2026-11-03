/**
 * Общие утилиты и типы ответов для JSON-API мобильного приложения.
 *
 * Здесь только чистые функции (разбор query, маппинг полей профиля) без
 * обращений к БД, чтобы их можно было переиспользовать в роутах /api/mobile/*.
 */

import {
  nickColorValue,
  parseSocials,
  type Socials,
} from "./profileCustomization";
import {
  parseProfileLayout,
  type ProfileBlock,
} from "./profileLayout";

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

/** Разбор ?offset=: отрицательное/битое значение превращается в 0. */
export function parseOffset(raw: string | null | undefined): number {
  const parsed = Number.parseInt(raw ?? "", 10);
  if (!Number.isFinite(parsed) || parsed < 0) return 0;
  return parsed;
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

export interface MobileCounts {
  friends: number;
  photos: number;
  audio: number;
}

/**
 * Поля кастомизации профиля, общие для /me и /profile/[nick].
 * profileBg — id пресета, hex-цвет или "default"; profileBgUrl — готовый
 * путь к загруженному фону; profileFrame — только реально разблокированная
 * рамка (как на сайте), иначе null.
 */
export interface MobileProfileFields {
  role: string;
  createdAt: string;
  nickColor: string | null;
  profileBg: string;
  profileBgUrl: string | null;
  profileFrame: string | null;
  socials: Socials;
  profileLayout: ProfileBlock[];
}

/** Строка users, нужная для маппинга кастомизации профиля. */
export interface MobileProfileSource {
  role: string;
  createdAt: Date;
  nickColor: string | null;
  profileBg: string | null;
  profileBgImage: string | null;
  profileFrame: string | null;
  socials: string | null;
  profileLayout: string | null;
}

export function mobileProfileFields(
  row: MobileProfileSource,
  unlockedFrameIds: ReadonlySet<string>
): MobileProfileFields {
  return {
    role: row.role,
    createdAt: row.createdAt.toISOString(),
    nickColor: nickColorValue(row.nickColor),
    profileBg: row.profileBg?.trim() || "default",
    profileBgUrl: row.profileBgImage?.trim() || null,
    profileFrame:
      row.profileFrame && unlockedFrameIds.has(row.profileFrame)
        ? row.profileFrame
        : null,
    socials: parseSocials(row.socials),
    profileLayout: parseProfileLayout(row.profileLayout),
  };
}

export interface MobileMeAchievement {
  id: number;
  title: string;
  description: string | null;
  icon: string;
  frame: "task" | "goal" | "challenge";
  createdAt: string;
}

export interface MobileMe extends MobileProfileFields {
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
  counts: MobileCounts;
  online: boolean;
  /** Настройки аккаунта, чтобы Android не парсил HTML страницы /profile/settings. */
  skinModel: "wide" | "slim";
  capeUrl: string | null;
  nameChangeCredits: number;
  profileBgUnlocked: boolean;
  /** "none" всегда первый, затем купленные рамки из user_frames. */
  unlockedFrames: string[];
  discordId: string | null;
  discordOauthConfigured: boolean;
  /** Все достижения ника, новые сверху; максимум 100 (см. контракт). */
  achievements: MobileMeAchievement[];
}

export interface MobileFriendPreview {
  id: number;
  nickname: string;
  skinUrl: string | null;
  since: string;
}

export interface MobilePhotoPreview {
  id: number;
  url: string;
  thumbUrl: string;
  caption: string | null;
  createdAt: string;
}

export interface MobileAudioPreview {
  id: number;
  title: string;
  artist: string | null;
  coverUrl: string | null;
  coverThumbUrl: string | null;
  url: string;
  createdAt: string;
}

export interface MobileAchievementPreview {
  id: number;
  title: string;
  description: string | null;
  icon: string;
  frame: "task" | "goal" | "challenge";
  createdAt: string;
}

export interface MobileTopRank {
  category: string;
  value: number;
  rank: number;
}

export interface MobileFriendEntry {
  id: number;
  nickname: string;
  skinUrl: string | null;
  since: string;
}

export interface MobileProfileFriends {
  accepted: MobileFriendEntry[];
  incoming: MobileFriendEntry[];
  outgoing: MobileFriendEntry[];
  isOwn: boolean;
}

export interface MobileProfile extends Omit<MobileProfileFields, "profileLayout"> {
  id: number;
  nickname: string;
  skinUrl: string | null;
  bld: number;
  chips: number;
  previousNames: string[];
  online: boolean;
  isOwn: boolean;
  isFriend: boolean;
  isIncomingRequest: boolean;
  isOutgoingRequest: boolean;
  counts: MobileCounts;
  /** Раскладка блоков «Обзора» (синоним profileLayout из /me). */
  layout: ProfileBlock[];
  /** Блок «Друзья» на вкладке «Обзор». */
  friendsPreview: MobileFriendPreview[];
  /** Блок «Фото» на вкладке «Обзор». */
  photosPreview: MobilePhotoPreview[];
  /** Блок «Аудио» на вкладке «Обзор». */
  audioPreview: MobileAudioPreview[];
  /** Максимум player_stats.updated_at по игроку, либо null. */
  statsUpdatedAt: string | null;
  /** Закреплённые достижения или последние 6 — как на сайте. */
  featuredAchievements: MobileAchievementPreview[];
  /** Топы игрока по категориям: только значения > 0, максимум 8. */
  topRanks: MobileTopRank[];
}

export interface MobileStatCategory {
  key: string;
  label: string;
  hint: string;
  format: "raw" | "playtime" | "distance";
}

export interface MobileStatsRow {
  nickname: string;
  skinUrl: string | null;
  /** Все категории из STAT_CATEGORIES; отсутствующие значения — 0. */
  values: Record<string, number>;
}

export interface MobileStats {
  sort: string;
  categories: MobileStatCategory[];
  rows: MobileStatsRow[];
  total: number;
  viewer: string | null;
}

export interface MobileInventoryEnchantment {
  id: string;
  lvl: number;
  name: string | null;
}

export interface MobileInventoryItem {
  /** Индекс внутри контейнера — порядок как в игре. */
  slot: number;
  key: string;
  name: string;
  count: number;
  icon: string | null;
  lore: string[];
  damage?: number;
  maxDamage?: number;
  enchantments?: MobileInventoryEnchantment[];
}

export type MobileInventoryContainer = (MobileInventoryItem | null)[];

export interface MobileInventoryContainers {
  main: MobileInventoryContainer;
  armor: MobileInventoryContainer;
  offhand: MobileInventoryContainer;
  enderChest: MobileInventoryContainer;
}

export interface MobileInventory {
  nickname: string;
  displayNickname: string;
  updatedAt: string | null;
  hasSnapshot: boolean;
  containers: MobileInventoryContainers;
  xpLevel: number | null;
  health: number | null;
  healthMax: number | null;
  food: number | null;
  saturation: number | null;
}

export interface MobileWalletLedgerEntry {
  id: number;
  currency: "bld" | "chips";
  amount: number;
  balanceAfter: number;
  reason: string;
  createdAt: string;
}

export interface MobileWallet {
  bld: number;
  chips: number;
  entries: MobileWalletLedgerEntry[];
  total: number;
}

export interface MobileNotificationItem {
  id: number;
  type: string;
  title: string;
  body: string | null;
  link: string | null;
  createdAt: string;
  readAt: string | null;
}

export interface MobileNotifications {
  unread: number;
  items: MobileNotificationItem[];
  total: number;
}

export interface MobileSeasonEvent {
  id: number;
  title: string;
  description: string | null;
  startsAt: string;
  endsAt: string | null;
  icon: string;
}

export interface MobileSeasonReward {
  id: number;
  place: number | null;
  title: string;
  description: string | null;
  rewardBld: number;
  rewardChips: number;
}

export interface MobileSeasonWinner {
  id: number;
  place: number;
  nickname: string;
  note: string | null;
  rewardBld: number;
  rewardChips: number;
}

export interface MobileSeasonDetail {
  id: number;
  number: number;
  name: string;
  description: string | null;
  isActive: boolean;
  modpackUrl: string | null;
  createdAt: string;
  /** Адрес BlueMap, который открывает мобильный WebView. */
  mapUrl: string;
  results: {
    events: MobileSeasonEvent[];
    rewards: MobileSeasonReward[];
    winners: MobileSeasonWinner[];
    totalRewardBld: number;
    totalRewardChips: number;
  };
  /** Только счётчики: сами фото и чат отдают существующие API. */
  counts: {
    photos: number;
    chatMessages: number;
  };
  resources: {
    photos: string;
    chat: string;
  };
}
