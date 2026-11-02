import { NextResponse } from "next/server";
import { eq } from "drizzle-orm";
import { auth } from "@/lib/auth";
import { db } from "@/lib/db";
import { playerInventories, users } from "@/lib/db/schema";
import {
  CONTAINER_SIZES,
  parseInventoryData,
  type ContainerKey,
} from "@/lib/inventory";
import {
  prepareInventory,
  type PreparedContainers,
  type PreparedStack,
} from "@/lib/inventoryPrepare";
import type {
  MobileInventory,
  MobileInventoryContainer,
  MobileInventoryContainers,
} from "@/lib/mobileApi";

/**
 * GET /api/mobile/inventory — последний снимок инвентаря текущего игрока.
 *
 * Требует авторизацию (как /inventory). Снимок привязан к нику Minecraft
 * в нижнем регистре. Имена и иконки предметов готовит та же функция, что и
 * страница /inventory. Пустые слоты остаются null, порядок массива — игровой.
 */

function emptyContainers(): MobileInventoryContainers {
  const make = (size: number): MobileInventoryContainer =>
    Array.from({ length: size }, () => null);
  return {
    main: make(CONTAINER_SIZES.main),
    armor: make(CONTAINER_SIZES.armor),
    offhand: make(CONTAINER_SIZES.offhand),
    enderChest: make(CONTAINER_SIZES.enderChest),
  };
}

function mapContainers(prepared: PreparedContainers): MobileInventoryContainers {
  const mapOne = (stack: PreparedStack | null, slot: number) => {
    if (!stack) return null;
    const enchantments = stack.enchantments?.map((enchantment, index) => ({
      id: enchantment.id,
      lvl: enchantment.lvl,
      name: stack.enchantmentNames?.[index] ?? null,
    }));
    return {
      slot,
      key: stack.id,
      name: stack.name,
      count: stack.count,
      icon: stack.icon,
      lore: stack.lore ?? [],
      ...(stack.damage !== undefined ? { damage: stack.damage } : {}),
      ...(stack.maxDamage !== undefined ? { maxDamage: stack.maxDamage } : {}),
      ...(enchantments && enchantments.length > 0 ? { enchantments } : {}),
    };
  };

  const containers = {} as MobileInventoryContainers;
  for (const key of Object.keys(CONTAINER_SIZES) as ContainerKey[]) {
    containers[key] = prepared[key].map(mapOne);
  }
  return containers;
}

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

    const viewer = await db
      .select({ nickname: users.nickname })
      .from(users)
      .where(eq(users.id, userId))
      .get();
    if (!viewer) {
      return NextResponse.json({ error: "Аккаунт не найден" }, { status: 404 });
    }

    const inventoryRow = await db
      .select()
      .from(playerInventories)
      .where(eq(playerInventories.nickname, viewer.nickname.toLowerCase()))
      .get();

    const data = inventoryRow ? parseInventoryData(inventoryRow.data) : null;
    const prepared = data ? await prepareInventory(data) : null;

    const payload: MobileInventory = {
      nickname: viewer.nickname,
      displayNickname: inventoryRow?.displayNickname || viewer.nickname,
      updatedAt: inventoryRow?.updatedAt
        ? inventoryRow.updatedAt.toISOString()
        : null,
      hasSnapshot: prepared != null,
      containers: prepared ? mapContainers(prepared.containers) : emptyContainers(),
      xpLevel: prepared?.xpLevel ?? null,
      health: prepared?.health ?? null,
      healthMax: prepared?.healthMax ?? null,
      food: prepared?.food ?? null,
      saturation: prepared?.saturation ?? null,
    };

    return NextResponse.json(payload, {
      headers: { "cache-control": "private, no-store", vary: "Cookie" },
    });
  } catch (error) {
    console.error("Mobile inventory error:", error);
    return NextResponse.json({ error: "Ошибка сервера" }, { status: 500 });
  }
}
