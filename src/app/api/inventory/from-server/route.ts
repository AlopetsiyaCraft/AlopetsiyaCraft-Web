import { NextRequest, NextResponse } from "next/server";
import { db } from "@/lib/db";
import { playerInventories, inventorySnapshots } from "@/lib/db/schema";
import { checkBridgeKey } from "@/lib/bridge";
import { CONTAINER_SIZES, type InventoryStack } from "@/lib/inventory";
import { desc, eq, sql } from "drizzle-orm";

const MAX_NICKNAME = 32;
const MAX_STACK_NAME = 120;
// Отбрасываем «мусорные» предметы, если мод вдруг прислал что-то левое.
const MAX_ITEM_ID = 64;
const MAX_LORE_LINES = 20;
const MAX_LORE_CHARS = 300;
const MAX_ENCHANTMENTS = 32;
/** Лимит на размер JSON, чтобы мод не мог положить сайт гигантским ответом. */
const MAX_DATA_BYTES = 512 * 1024;
/** Сколько последних снимков истории хранить на игрока. */
const MAX_SNAPSHOTS = 50;
/** Причины снимков, которые шлёт мод. */
const SNAPSHOT_REASONS = new Set(["join", "leave", "stop", "periodic", "snapshot"]);

/** Тело запроса от мода: поля проверяются поштучно, поэтому вход — unknown. */
type SnapshotBody = {
  nickname?: unknown;
  containers?: Record<string, unknown>;
  xpLevel?: unknown;
  health?: unknown;
  healthMax?: unknown;
  food?: unknown;
  saturation?: unknown;
  updatedAt?: unknown;
  reason?: unknown;
};

/** JSON без поля updatedAt (ключ дедупликации истории). */
function stripUpdatedAt(json: string): string {
  try {
    const o = JSON.parse(json) as Record<string, unknown>;
    delete o.updatedAt;
    return JSON.stringify(o);
  } catch {
    return json;
  }
}

/**
 * Мост инвентарей: мод AlopetsiyaInventory шлёт снимок инвентаря игрока при
 * выходе с сервера (и при входе / остановке сервера).
 *
 * POST /api/inventory/from-server  — тело:
 *   {
 *     nickname: "Steve",
 *     containers: { main: [null|stack…36], armor: [4], offhand: [1], enderChest: [27] },
 *     xpLevel?, health?, healthMax?, food?, saturation?, updatedAt?
 *   }
 *   stack = { id: "minecraft:diamond_sword", count, name, [damage, maxDamage],
 *             [enchantments: [{id, lvl}]], [lore: [string]] }
 *
 * Ник хранится в нижнем регистре (в игре ники регистронезависимы), снимок на
 * пару (ник, данные) просто перезаписывается — у игрока всегда ровно один
 * «текущий» инвентарь. Требует header `x-api-key` = CHAT_API_KEY.
 */
export async function POST(request: NextRequest) {
  if (!checkBridgeKey(request.headers.get("x-api-key"))) {
    return NextResponse.json({ error: "Неверный ключ API" }, { status: 401 });
  }

  const raw = await request.text().catch(() => "");
  if (!raw) return NextResponse.json({ error: "Пустое тело" }, { status: 400 });
  if (raw.length > MAX_DATA_BYTES) {
    return NextResponse.json({ error: "Слишком большой снимок инвентаря" }, { status: 413 });
  }

  let body: SnapshotBody;
  try {
    body = JSON.parse(raw) as SnapshotBody;
  } catch {
    return NextResponse.json({ error: "Некорректный JSON" }, { status: 400 });
  }

  const nickname =
    typeof body?.nickname === "string" ? body.nickname.trim().slice(0, MAX_NICKNAME) : "";
  if (!nickname) {
    return NextResponse.json({ error: "Поле nickname обязательно" }, { status: 400 });
  }
  if (!body.containers || typeof body.containers !== "object") {
    return NextResponse.json({ error: "Поле containers обязательно" }, { status: 400 });
  }

  // Собираем «чистую» копию: фиксированная длина контейнеров, валидные поля.
  const containers: Record<string, (InventoryStack | null)[]> = {};
  for (const [key, size] of Object.entries(CONTAINER_SIZES)) {
    const src = Array.isArray(body.containers[key]) ? body.containers[key] : [];
    const cleaned: (InventoryStack | null)[] = [];
    for (let i = 0; i < size; i++) {
      cleaned.push(cleanStack(src[i]));
    }
    containers[key] = cleaned;
  }

  const cleaned: { nickname: string; containers: Record<string, (InventoryStack | null)[]> } & Record<string, unknown> = {
    nickname,
    containers,
  };
  for (const num of ["xpLevel", "health", "healthMax", "food", "saturation", "updatedAt"] as const) {
    if (typeof body[num] === "number" && Number.isFinite(body[num])) {
      cleaned[num] = body[num];
    }
  }
  const cleanedJson = JSON.stringify(cleaned);

  // Ключ для дедупликации истории: content без updatedAt (он меняется на
  // каждой отправке и ломал бы сравнение «ничего не изменилось»).
  const dedupObject = { ...cleaned } as Record<string, unknown>;
  delete dedupObject.updatedAt;
  const dedupKey = JSON.stringify(dedupObject);

  try {
    await db
      .insert(playerInventories)
      .values({
        nickname: nickname.toLowerCase(),
        displayNickname: nickname,
        data: cleanedJson,
        updatedAt: new Date(),
      })
      .onConflictDoUpdate({
        target: playerInventories.nickname,
        set: {
          displayNickname: sql`excluded.display_nickname`,
          data: sql`excluded.data`,
          updatedAt: sql`excluded.updated_at`,
        },
      })
      .run();

    // История снимков: пропускаем, если содержимое не изменилось с прошлого
    // раза (иначе АФК-игрок каждые 10 минут плодил бы одинаковые записи).
    const reason =
      typeof body.reason === "string" && SNAPSHOT_REASONS.has(body.reason)
        ? body.reason
        : "snapshot";
    const last = await db
      .select({ data: inventorySnapshots.data })
      .from(inventorySnapshots)
      .where(eq(inventorySnapshots.nickname, nickname.toLowerCase()))
      .orderBy(desc(inventorySnapshots.id))
      .limit(1)
      .get();
    if (!last || stripUpdatedAt(last.data) !== dedupKey) {
      await db
        .insert(inventorySnapshots)
        .values({
          nickname: nickname.toLowerCase(),
          displayNickname: nickname,
          data: cleanedJson,
          reason,
          capturedAt: Math.floor(Date.now()),
        })
        .run();
    }

    // Оставляем последние MAX_SNAPSHOTS записей на игрока.
    const nick = nickname.toLowerCase();
    await db.$client.execute({
      sql: `DELETE FROM inventory_snapshots WHERE nickname = ? AND id NOT IN (
        SELECT id FROM (
          SELECT id FROM inventory_snapshots
          WHERE nickname = ?
          ORDER BY id DESC
          LIMIT ?
        )
      )`,
      args: [nick, nick, MAX_SNAPSHOTS],
    });
  } catch (error) {
    console.error("Inventory bridge error:", error);
    return NextResponse.json({ error: "Ошибка сервера" }, { status: 500 });
  }

  return NextResponse.json({ message: "OK" });
}

function cleanStack(raw: unknown): InventoryStack | null {
  if (!raw || typeof raw !== "object") return null;
  const src = raw as Record<string, unknown>;
  const id = typeof src.id === "string" ? src.id.trim().slice(0, MAX_ITEM_ID) : "";
  if (!id || id === "minecraft:air") return null;

  const stack: InventoryStack = {
    id: id.toLowerCase(),
    count: typeof src.count === "number" && src.count > 0 ? Math.min(99, Math.floor(src.count)) : 1,
    name: typeof src.name === "string" ? String(src.name).trim().slice(0, MAX_STACK_NAME) : id,
  };
  if (typeof src.damage === "number") stack.damage = Math.max(0, Math.floor(src.damage));
  if (typeof src.maxDamage === "number") stack.maxDamage = Math.max(1, Math.floor(src.maxDamage));

  if (Array.isArray(src.enchantments)) {
    const ench = src.enchantments
      .filter((e): e is { id: string; lvl?: unknown } => {
        if (!e || typeof e !== "object") return false;
        return typeof (e as { id?: unknown }).id === "string";
      })
      .slice(0, MAX_ENCHANTMENTS)
      .map((e) => ({ id: String(e.id).slice(0, MAX_ITEM_ID), lvl: Math.min(255, Math.floor(Number(e.lvl) || 1)) }));
    if (ench.length) stack.enchantments = ench;
  }

  if (Array.isArray(src.lore)) {
    const lore = src.lore
      .filter((l): l is string => typeof l === "string" && l.trim().length > 0)
      .slice(0, MAX_LORE_LINES)
      .map((l) => l.slice(0, MAX_LORE_CHARS));
    if (lore.length) stack.lore = lore;
  }

  return stack;
}