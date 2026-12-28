/**
 * Общий модуль питомцев.
 *
 * Здесь в одном месте живут:
 * - безопасный разбор payload заказа-питомца;
 * - русские названия и иконки мобов;
 * - сборка коллекции со статусами «Активен» / «Убран» и сортировкой;
 * - загрузка коллекции из БД и выбор активного питомца для сайта и мода.
 */

export const DEFAULT_PET_MOB = "minecraft:wolf";
export const DEFAULT_PET_NAME = "Питомец";

export const MOB_LABELS: Record<string, string> = {
  "minecraft:allay": "Оллэй",
  "minecraft:armadillo": "Броненосец",
  "minecraft:axolotl": "Аксолотль",
  "minecraft:bee": "Пчела",
  "minecraft:camel": "Верблюд",
  "minecraft:cat": "Кот",
  "minecraft:chicken": "Курица",
  "minecraft:donkey": "Осёл",
  "minecraft:fox": "Лисёнок",
  "minecraft:frog": "Лягушка",
  "minecraft:goat": "Коза",
  "minecraft:horse": "Лошадь",
  "minecraft:llama": "Лама",
  "minecraft:mule": "Мул",
  "minecraft:ocelot": "Оцелот",
  "minecraft:panda": "Панда",
  "minecraft:parrot": "Попугай",
  "minecraft:polar_bear": "Белый медведь",
  "minecraft:rabbit": "Кролик",
  "minecraft:sniffer": "Нюхач",
  "minecraft:trader_llama": "Лама торговца",
  "minecraft:turtle": "Черепаха",
  "minecraft:wolf": "Волк",
};

export const MOB_ICONS: Record<string, string> = {
  "minecraft:allay": "✨",
  "minecraft:axolotl": "🦎",
  "minecraft:bee": "🐝",
  "minecraft:camel": "🐫",
  "minecraft:cat": "🐱",
  "minecraft:chicken": "🐔",
  "minecraft:donkey": "🫏",
  "minecraft:fox": "🦊",
  "minecraft:frog": "🐸",
  "minecraft:goat": "🐐",
  "minecraft:horse": "🐴",
  "minecraft:llama": "🦙",
  "minecraft:panda": "🐼",
  "minecraft:parrot": "🦜",
  "minecraft:polar_bear": "🐻‍❄️",
  "minecraft:rabbit": "🐰",
  "minecraft:sniffer": "🦕",
  "minecraft:turtle": "🐢",
  "minecraft:wolf": "🐺",
};

export type PetStatus = "active" | "hidden";

export const PET_STATUS_LABELS: Record<PetStatus, string> = {
  active: "Активен",
  hidden: "Убран",
};

export interface ParsedPetPayload {
  mob: string;
  name: string;
}

/** Безопасно разбирает JSON payload питомца с безопасными fallback-значениями. */
export function parsePetPayload(raw: string | null | undefined): ParsedPetPayload {
  try {
    const parsed: unknown = JSON.parse(raw ?? "");
    if (!parsed || typeof parsed !== "object" || Array.isArray(parsed)) {
      return { mob: DEFAULT_PET_MOB, name: DEFAULT_PET_NAME };
    }
    const record = parsed as Record<string, unknown>;
    const mob =
      typeof record.mob === "string" && record.mob.trim()
        ? record.mob.trim()
        : DEFAULT_PET_MOB;
    const name =
      typeof record.name === "string" && record.name.trim()
        ? record.name.trim().slice(0, 32)
        : DEFAULT_PET_NAME;
    return { mob, name };
  } catch {
    return { mob: DEFAULT_PET_MOB, name: DEFAULT_PET_NAME };
  }
}

/** Русское название моба; для неизвестного моба возвращает исходный id. */
export function petMobLabel(mob: string): string {
  return MOB_LABELS[mob] ?? mob;
}

/** Иконка моба; для неизвестного моба возвращает след. */
export function petMobIcon(mob: string): string {
  return MOB_ICONS[mob] ?? "🐾";
}

export interface PetOrderRow {
  id: number;
  title: string;
  payload: string;
  kind: string;
  status: string;
  createdAt: Date | number | string;
}

export interface Pet {
  id: number;
  title: string;
  name: string;
  mob: string;
  mobLabel: string;
  mobIcon: string;
  /** Время покупки в миллисекундах UTC. */
  createdAt: number;
  createdAtLabel: string;
  status: PetStatus;
  statusLabel: string;
}

function toTimestamp(value: Date | number | string): number {
  if (value instanceof Date) return value.getTime();
  if (typeof value === "number") return value;
  const parsed = new Date(value).getTime();
  return Number.isFinite(parsed) ? parsed : 0;
}

/** Форматирует дату покупки в детерминированном виде (МСК). */
export function formatPetPurchaseDate(value: Date | number | string): string {
  const timestamp = toTimestamp(value);
  if (!timestamp) return "—";
  return new Intl.DateTimeFormat("ru-RU", {
    day: "2-digit",
    month: "2-digit",
    year: "numeric",
    timeZone: "Europe/Moscow",
  }).format(new Date(timestamp));
}

/**
 * Собирает коллекцию выданных питомцев пользователя:
 * - учитывает только kind='pet' и status='delivered';
 * - игнорирует active_pet_order_id, если он не указывает на выданный
 *   pet-заказ этого пользователя;
 * - оставляет по одному питомцу каждого вида (моба), предпочитая активного;
 * - сортирует по дате покупки от новых к старым, не переставляя активного.
 */
export function buildPetCollection(
  rows: readonly PetOrderRow[],
  activePetOrderId: number | null | undefined
): Pet[] {
  const delivered = rows.filter(
    (row) => row.kind === "pet" && row.status === "delivered"
  );
  const activeExists =
    typeof activePetOrderId === "number" &&
    Number.isInteger(activePetOrderId) &&
    delivered.some((row) => row.id === activePetOrderId);
  const activeId = activeExists ? activePetOrderId : null;

  const sorted = delivered
    .map((row) => {
      const parsed = parsePetPayload(row.payload);
      const status: PetStatus = row.id === activeId ? "active" : "hidden";
      const createdAt = toTimestamp(row.createdAt);
      return {
        id: row.id,
        title: row.title,
        name: parsed.name,
        mob: parsed.mob,
        mobLabel: petMobLabel(parsed.mob),
        mobIcon: petMobIcon(parsed.mob),
        createdAt,
        createdAtLabel: formatPetPurchaseDate(createdAt),
        status,
        statusLabel: PET_STATUS_LABELS[status],
      };
    })
    .sort((a, b) => {
      if (b.createdAt !== a.createdAt) return b.createdAt - a.createdAt;
      return b.id - a.id;
    });

  // По одному питомцу каждого вида: если среди дублей есть активный,
  // оставляем именно его, иначе — самого нового.
  const uniqueByMob = new Map<string, Pet>();
  for (const pet of sorted) {
    const key = pet.mob.toLowerCase();
    const existing = uniqueByMob.get(key);
    if (!existing || (pet.status === "active" && existing.status !== "active")) {
      uniqueByMob.set(key, pet);
    }
  }

  return [...uniqueByMob.values()].sort((a, b) => {
    if (b.createdAt !== a.createdAt) return b.createdAt - a.createdAt;
    return b.id - a.id;
  });
}

/** Загружает коллекцию выданных питомцев пользователя из БД. */
export async function loadPetCollection(userId: number): Promise<Pet[]> {
  const [{ db }, { shopOrders, users }, { and, desc, eq }] = await Promise.all([
    import("./db"),
    import("./db/schema"),
    import("drizzle-orm"),
  ]);

  const [user, rows] = await Promise.all([
    db
      .select({ activePetOrderId: users.activePetOrderId })
      .from(users)
      .where(eq(users.id, userId))
      .get(),
    db
      .select({
        id: shopOrders.id,
        title: shopOrders.productTitle,
        payload: shopOrders.payload,
        kind: shopOrders.kind,
        status: shopOrders.status,
        createdAt: shopOrders.createdAt,
      })
      .from(shopOrders)
      .where(
        and(
          eq(shopOrders.userId, userId),
          eq(shopOrders.kind, "pet"),
          eq(shopOrders.status, "delivered")
        )
      )
      .orderBy(desc(shopOrders.createdAt), desc(shopOrders.id))
      .all(),
  ]);

  return buildPetCollection(rows, user?.activePetOrderId);
}

/**
 * Разбирает входящий orderId для выбора активного питомца.
 * null / 0 / "0" означают «снять активного питомца».
 */
export function parseActivePetOrderInput(
  raw: unknown
): { ok: true; orderId: number | null } | { ok: false; error: string } {
  if (raw == null || raw === 0 || raw === "0") {
    return { ok: true, orderId: null };
  }
  const orderId = Number(raw);
  if (!Number.isInteger(orderId) || orderId <= 0) {
    return { ok: false, error: "Некорректный orderId" };
  }
  return { ok: true, orderId };
}

export type PetSelectionResult =
  | { ok: true; orderId: number | null }
  | { ok: false; status: number; error: string };

/**
 * Общая проверка и запись активного питомца для POST /api/pets/activate
 * и POST /api/pets/active (игровые команды /pet).
 */
export async function applyActivePetSelection(
  userId: number,
  rawOrderId: unknown
): Promise<PetSelectionResult> {
  const parsed = parseActivePetOrderInput(rawOrderId);
  if (!parsed.ok) {
    return { ok: false, status: 400, error: parsed.error };
  }

  const [{ db }, { shopOrders, users }, { and, eq }] = await Promise.all([
    import("./db"),
    import("./db/schema"),
    import("drizzle-orm"),
  ]);

  if (parsed.orderId != null) {
    const order = await db
      .select({ id: shopOrders.id })
      .from(shopOrders)
      .where(
        and(
          eq(shopOrders.id, parsed.orderId),
          eq(shopOrders.userId, userId),
          eq(shopOrders.kind, "pet"),
          eq(shopOrders.status, "delivered")
        )
      )
      .get();
    if (!order) {
      return {
        ok: false,
        status: 404,
        error: "Питомец не найден или ещё не выдан",
      };
    }
  }

  await db
    .update(users)
    .set({ activePetOrderId: parsed.orderId })
    .where(eq(users.id, userId))
    .run();

  return { ok: true, orderId: parsed.orderId };
}

export interface ActivePetBridgePlayer {
  nickname: string;
  orderId: number;
  mob: string;
  name: string;
  mobLabel: string;
  mobIcon: string;
}

/**
 * Актуальные активные питомцы для серверного мода.
 * Возвращает только записи, где active_pet_order_id указывает на выданный
 * pet-заказ того же пользователя; устаревшие/чужие/невыданные заказы
 * отбрасываются.
 */
export async function loadActivePetPlayers(): Promise<ActivePetBridgePlayer[]> {
  const [{ db }, { shopOrders, users }, { and, eq }] = await Promise.all([
    import("./db"),
    import("./db/schema"),
    import("drizzle-orm"),
  ]);

  const rows = await db
    .select({
      nickname: users.nickname,
      orderId: shopOrders.id,
      payload: shopOrders.payload,
    })
    .from(users)
    .innerJoin(shopOrders, eq(shopOrders.id, users.activePetOrderId))
    .where(
      and(
        eq(shopOrders.userId, users.id),
        eq(shopOrders.kind, "pet"),
        eq(shopOrders.status, "delivered")
      )
    )
    .all();

  return rows.map((row) => {
    const parsed = parsePetPayload(row.payload);
    return {
      nickname: row.nickname,
      orderId: row.orderId,
      mob: parsed.mob,
      name: parsed.name,
      mobLabel: petMobLabel(parsed.mob),
      mobIcon: petMobIcon(parsed.mob),
    };
  });
}
