import type { InventoryData, InventoryStack } from "./inventory";
import {
  iconKey,
  localizeEnchantment,
  localizeItemSmart,
  resolveItemIcons,
} from "./mcAssets";

/**
 * Подготовка снимка инвентаря к отображению: русские имена предметов и
 * заклинаний, готовые URL иконок. Общая логика страницы /inventory и
 * мобильного API /api/mobile/inventory.
 */

export interface PreparedStack extends InventoryStack {
  /** URL иконки, отрисованной из ассетов игры, или null — адрес не собрался. */
  icon: string | null;
  /** Переведённые названия заклинаний (null, если нет перевода). */
  enchantmentNames?: (string | null)[];
}

export interface PreparedContainers {
  main: (PreparedStack | null)[];
  armor: (PreparedStack | null)[];
  offhand: (PreparedStack | null)[];
  enderChest: (PreparedStack | null)[];
}

export interface PreparedInventory {
  containers: PreparedContainers;
  xpLevel?: number;
  health?: number;
  healthMax?: number;
  food?: number;
  saturation?: number;
}

const CONTAINER_KEYS = ["main", "armor", "offhand", "enderChest"] as const;

export async function prepareInventory(data: InventoryData): Promise<PreparedInventory> {
  // Собираем все стеки и id заклинаний — переводы резолвим пачками, а не по одному.
  const stacks: InventoryStack[] = [];
  const enchantIds = new Set<string>();
  for (const key of CONTAINER_KEYS) {
    for (const stack of data.containers[key]) {
      if (!stack) continue;
      stacks.push(stack);
      for (const e of stack.enchantments ?? []) enchantIds.add(e.id);
    }
  }

  const [icons, enchantmentNames] = await Promise.all([
    resolveItemIcons(stacks),
    Promise.all(
      [...enchantIds].map(async (id) => [id, await localizeEnchantment(id)] as const)
    ).then((pairs) => new Map(pairs)),
  ]);

  const prepOne = async (stack: InventoryStack | null): Promise<PreparedStack | null> => {
    if (!stack) return null;
    const [name, enchNames] = await Promise.all([
      localizeItemSmart(stack.id, stack.name),
      Promise.all((stack.enchantments ?? []).map((e) => enchantmentNames.get(e.id) ?? null)),
    ]);
    return {
      ...stack,
      icon: icons.get(iconKey(stack.id, stack.name)) ?? null,
      name,
      enchantmentNames: enchNames.length ? enchNames : undefined,
    };
  };

  const containers = {} as PreparedContainers;
  for (const key of CONTAINER_KEYS) {
    containers[key] = await Promise.all(data.containers[key].map(prepOne));
  }

  return {
    containers,
    xpLevel: data.xpLevel,
    health: data.health,
    healthMax: data.healthMax,
    food: data.food,
    saturation: data.saturation,
  };
}
