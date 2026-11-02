import { redirect } from "next/navigation";
import { auth } from "@/lib/auth";
import { db } from "@/lib/db";
import { seasons, users, playerInventories, inventorySnapshots } from "@/lib/db/schema";
import { desc, eq } from "drizzle-orm";
import Header from "@/components/Header";
import PixelIcon from "@/components/mc/PixelIcon";
import InventoryGrid, {
  type PreparedContainers,
  type PreparedStack,
} from "@/components/InventoryGrid";
import SnapshotHistory, {
  type SnapshotSummary,
} from "@/components/SnapshotHistory";
import {
  parseInventoryData,
  type InventoryData,
  type InventoryStack,
} from "@/lib/inventory";
import { iconKey, localizeEnchantment, localizeItemSmart, resolveItemIcons } from "@/lib/mcAssets";

const CONTAINER_KEYS = ["main", "armor", "offhand", "enderChest"] as const;

/**
 * Страница «Инвентарь»: показывает последний снимок инвентаря владельца
 * аккаунта (иконки из ванильных ассетов 1.21.1, русские имена предметов).
 * Снимок шлёт серверный мод AlopetsiyaInventory при выходе игрока с сервера
 * (и при входе / остановке сервера) в POST /api/inventory/from-server.
 *
 * Админ (users.role = "admin"): селектор игроков и ?nick=xxx — просмотр
 * чужого инвентаря + история снимков и отложенный откат к точке истории
 * (применяется модом при следующем входе игрока). Обычные пользователи
 * видят только свой инвентарь, без истории.
 *
 * Страница личная: данные инвентаря привязаны к нику Minecraft владельца
 * аккаунта (ключ — ник в нижнем регистре), поэтому без логина недоступна.
 */

interface Props {
  containers: PreparedContainers;
  xpLevel?: number;
  health?: number;
  healthMax?: number;
  food?: number;
  saturation?: number;
}

async function prepareInventory(data: InventoryData): Promise<Props> {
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
    containers: containers as PreparedContainers,
    xpLevel: data.xpLevel,
    health: data.health,
    healthMax: data.healthMax,
    food: data.food,
    saturation: data.saturation,
  };
}

function Vital({
  icon,
  value,
  color,
}: {
  icon: "heart" | "food" | "xp" | "drop";
  value: string;
  color: string;
}) {
  return (
    <div className="mc-panel flex items-center gap-2 px-4 py-3">
      <PixelIcon name={icon} className="h-5 w-5 shrink-0" />
      <span className={`text-sm font-semibold font-mono ${color}`}>{value}</span>
    </div>
  );
}

export default async function InventoryPage({
  searchParams,
}: {
  searchParams: Promise<{ nick?: string }>;
}) {
  const session = await auth();
  if (!session?.user?.id) {
    redirect(`/auth/login?callbackUrl=${encodeURIComponent("/inventory")}`);
  }

  const [viewer, allSeasons] = await Promise.all([
    db
.select({ name: users.nickname, skinUrl: users.skinUrl, role: users.role, bld: users.bld })
      .from(users)
      .where(eq(users.id, parseInt(session.user.id, 10)))
      .get(),
    db.select().from(seasons).orderBy(desc(seasons.number)).all(),
  ]);

  if (!viewer) redirect("/auth/login");

  const isAdmin = viewer.role === "admin";
  const sp = await searchParams;
  const nickParam = typeof sp.nick === "string" ? sp.nick.trim().toLowerCase() : "";
  const ownNick = viewer.name.toLowerCase();
  // Админ может смотреть других через ?nick=; обычный пользователь — только себя.
  const targetNick = isAdmin && nickParam ? nickParam : ownNick;
  const viewingOther = targetNick !== ownNick;

  const [row, playersRows, historyRows] = await Promise.all([
    db
      .select()
      .from(playerInventories)
      .where(eq(playerInventories.nickname, targetNick))
      .get(),
    isAdmin
      ? db.$client.execute({
          sql: "SELECT nickname, display_nickname, MAX(captured_at) AS last_captured FROM inventory_snapshots GROUP BY nickname ORDER BY last_captured DESC",
        })
      : null,
    isAdmin
      ? db
          .select({
            id: inventorySnapshots.id,
            displayNickname: inventorySnapshots.displayNickname,
            data: inventorySnapshots.data,
            reason: inventorySnapshots.reason,
            capturedAt: inventorySnapshots.capturedAt,
          })
          .from(inventorySnapshots)
          .where(eq(inventorySnapshots.nickname, targetNick))
          .orderBy(desc(inventorySnapshots.id))
          .limit(50)
      : null,
  ]);

  const data = row ? parseInventoryData(row.data) : null;
  const prepared = data ? await prepareInventory(data) : null;
  const updatedAt = row?.updatedAt ?? null;
  const displayNickname = row?.displayNickname || targetNick;

  // Суммарии истории для панели отката (считаем на сервере).
  type HistoryRow = {
    id: number;
    displayNickname: string;
    data: string;
    reason: string;
    capturedAt: number;
  };
  const history: SnapshotSummary[] = (historyRows ?? []).map((h: HistoryRow) => {
    const inv = parseInventoryData(h.data);
    let itemCount = 0;
    let totalCount = 0;
    if (inv) {
      for (const key of CONTAINER_KEYS) {
        for (const stack of inv.containers[key]) {
          if (stack) {
            itemCount++;
            totalCount += stack.count;
          }
        }
      }
    }
    return {
      id: h.id,
      displayNickname: h.displayNickname || targetNick,
      reason: h.reason,
      capturedAt: h.capturedAt,
      itemCount,
      totalCount,
      xpLevel: inv?.xpLevel ?? 0,
      health: inv?.health ?? 0,
      food: inv?.food ?? 0,
    };
  });

  const adminPlayers: { nickname: string; displayNickname: string; lastCaptured: number }[] =
    playersRows
      ? (playersRows.rows as unknown as {
          nickname: string;
          display_nickname: string;
          last_captured: number;
        }[]).map((r) => ({
          nickname: r.nickname,
          displayNickname: r.display_nickname || r.nickname,
          lastCaptured: r.last_captured,
        }))
      : [];

  return (
    <div className="flex min-h-screen flex-col bg-[var(--bg)]">
      <Header
        seasons={allSeasons}
        user={viewer ? { name: viewer.name, skinUrl: viewer.skinUrl, bld: viewer.bld } : undefined}
        isLoggedIn={!!session}
      />

      <main className="mx-auto flex w-full max-w-7xl flex-1 flex-col gap-5 px-4 py-8">
        <div className="flex flex-wrap items-end justify-between gap-3">
          <div>
            <h1 className="mc-title text-3xl sm:text-4xl">Инвентарь</h1>
            <p className="mt-1 text-sm text-[var(--text-secondary)]">
              {viewingOther ? `${displayNickname} · просмотр администратора` : viewer.name}
              {updatedAt ? ` · снимок от ${new Date(updatedAt).toLocaleString("ru-RU")}` : ""}
            </p>
          </div>
          {prepared && (
            <span className="mc-chip text-[0.65rem] text-[var(--mc-green-light)]">
              AlopetsiyaInventory
            </span>
          )}
        </div>

        {isAdmin && (
          <section className="mc-panel-flat flex flex-wrap items-center gap-2 p-2.5">
            <span className="mr-1 text-[0.65rem] uppercase tracking-widest text-[var(--text-muted)]">Игроки:</span>
            <a
              href="/inventory"
              className={`border-2 px-3 py-1 text-xs font-semibold transition-colors ${
                !viewingOther
                  ? "border-black bg-[var(--mc-green)] text-[#0f1a08]"
                  : "border-black bg-[var(--bg)] text-[var(--text-secondary)] hover:bg-[var(--hover)]"
              }`}
            >
              {viewer.name}
            </a>
            {adminPlayers.map((p) => (
              <a
                key={p.nickname}
                href={`/inventory?nick=${encodeURIComponent(p.nickname)}`}
                className={`border-2 px-3 py-1 text-xs font-semibold transition-colors ${
                  targetNick === p.nickname && viewingOther
                    ? "border-black bg-[var(--mc-green)] text-[#0f1a08]"
                    : "border-black bg-[var(--bg)] text-[var(--text-secondary)] hover:bg-[var(--hover)]"
                }`}
              >
                {p.displayNickname}
              </a>
            ))}
          </section>
        )}

        {!prepared ? (
          <div className="mc-inset flex flex-col items-center gap-4 p-8 text-center text-sm text-[var(--text-muted)]">
            <div className="flex flex-wrap justify-center gap-6 opacity-70" aria-hidden>
              <PixelIcon name="bag" className="h-10 w-10" />
              <PixelIcon name="sword" className="h-10 w-10" />
              <PixelIcon name="shield" className="h-10 w-10" />
            </div>
            <div className="flex flex-col gap-1">
              <span>Инвентарь ещё не сохранялся.</span>
              <span>
                Зайди на сервер и выйди из игры — мод AlopetsiyaInventory снимет
                инвентарь и пришлёт сюда (кнопка «Инвентарь» в профиле).
              </span>
            </div>
          </div>
        ) : (
          <>
            <div className="flex flex-wrap items-center gap-3">
              <Vital icon="heart" value={`${prepared.health ?? "?"} / ${prepared.healthMax ?? "?"}`} color="text-[var(--mc-red)]" />
              <Vital icon="food" value={`${prepared.food ?? "?"} / 20`} color="text-yellow-400" />
              <Vital icon="xp" value={`Уровень ${prepared.xpLevel ?? "?"}`} color="text-[#a78bfa]" />
              {prepared.saturation !== undefined && (
                <Vital icon="drop" value={`Насыщение ${Math.round(prepared.saturation * 10) / 10}`} color="text-sky-400" />
              )}
            </div>

            <InventoryGrid containers={prepared.containers} updatedAt={updatedAt} />

            {isAdmin && (
              <SnapshotHistory
                snapshots={history}
                nickname={viewingOther ? displayNickname : viewer.name}
              />
            )}

            <div className="text-sm text-[var(--text-muted)] border-t-2 border-black pt-4">
              Нет снимка онлайн — сайт показывает последний сохранённый при
              выходе с сервера (админ видит историю и может откатить к любой
              точке — применится при следующем входе игрока). Данные присылает
              мод{" "}
              <span className="font-mono text-[var(--text-secondary)]">AlopetsiyaInventory</span>.
            </div>
          </>
        )}
      </main>
    </div>
  );
}

export const metadata = {
  title: "Инвентарь",
  description: "Текущий инвентарь вашего игрока на сервере: предметы, броня, эндер-сундук",
};