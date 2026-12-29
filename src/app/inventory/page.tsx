import Link from "next/link";
import { redirect } from "next/navigation";
import { auth } from "@/lib/auth";
import { db } from "@/lib/db";
import { seasons, users, playerInventories, inventorySnapshots } from "@/lib/db/schema";
import { desc, eq } from "drizzle-orm";
import Header from "@/components/Header";
import InventoryGrid from "@/components/InventoryGrid";
import SnapshotHistory, {
  type SnapshotSummary,
} from "@/components/SnapshotHistory";
import { parseInventoryData } from "@/lib/inventory";
import { prepareInventory } from "@/lib/inventoryPrepare";
import { loadPetCollection } from "@/lib/pets";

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

function Vital({ icon, value, color }: { icon: string; value: string; color: string }) {
  return (
    <div className="mc-inset flex items-center gap-2 px-4 py-3">
      <span className="text-lg leading-none" aria-hidden="true">{icon}</span>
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
      .select({
        id: users.id,
        name: users.nickname,
        skinUrl: users.skinUrl,
        role: users.role,
        bld: users.bld,
      })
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

  const pets = !viewingOther ? await loadPetCollection(viewer.id) : [];
  const activePet = pets.find((pet) => pet.status === "active") ?? null;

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

        <div className="flex flex-col gap-5 sm:flex-row sm:items-start">
          <div className="flex min-w-0 flex-1 flex-col gap-5">
            {!prepared ? (
              <section className="mc-panel overflow-hidden">
                <div className="mc-head">Инвентарь</div>
                <div className="p-8 text-center text-[var(--text-muted)] text-sm flex flex-col items-center gap-4">
                  <div className="flex flex-wrap justify-center gap-6 opacity-70 pointer-events-none">
                    <span className="text-[40px]">🎒</span>
                    <span className="text-[40px]">🗡️</span>
                    <span className="text-[40px]">🛡️</span>
                  </div>
                  <div className="flex flex-col gap-1">
                    <span>Инвентарь ещё не сохранялся.</span>
                    <span>
                      Зайдите на сервер и выйдите из игры — мод AlopetsiyaInventory снимет
                      инвентарь и пришлёт сюда (кнопка «Инвентарь» в профиле).
                    </span>
                  </div>
                </div>
              </section>
            ) : (
              <>
                <section className="mc-panel overflow-hidden">
                  <div className="mc-head">Характеристики</div>
                  <div className="flex flex-wrap items-center gap-3 p-4">
                    <Vital icon="❤️" value={`${prepared.health ?? "?"} / ${prepared.healthMax ?? "?"}`} color="text-[var(--mc-red)]" />
                    <Vital icon="🍖" value={`${prepared.food ?? "?"} / 20`} color="text-yellow-400" />
                    <Vital icon="✨" value={`Уровень ${prepared.xpLevel ?? "?"}`} color="text-[#a78bfa]" />
                    {prepared.saturation !== undefined && (
                      <Vital icon="💧" value={`Насыщение ${Math.round(prepared.saturation * 10) / 10}`} color="text-sky-400" />
                    )}
                  </div>
                </section>

                <InventoryGrid containers={prepared.containers} updatedAt={updatedAt} />

                {isAdmin && (
                  <SnapshotHistory
                    snapshots={history}
                    nickname={viewingOther ? displayNickname : viewer.name}
                  />
                )}

                <section className="mc-panel overflow-hidden">
                  <div className="mc-head">О снимке</div>
                  <div className="px-4 py-3 text-sm text-[var(--text-muted)]">
                    Нет снимка онлайн — сайт показывает последний сохранённый при
                    выходе с сервера (админ видит историю и может откатить к любой
                    точке — применится при следующем входе игрока). Данные присылает
                    мод{" "}
                    <span className="font-mono text-[var(--text-secondary)]">AlopetsiyaInventory</span>.
                  </div>
                </section>
              </>
            )}
          </div>

          {!viewingOther && (
            <aside className="w-full shrink-0 sm:w-52 lg:w-64">
              <section className="mc-panel overflow-hidden">
                <div className="mc-head flex items-center justify-between gap-2">
                  <span>Питомцы</span>
                  <Link
                    href="/profile/settings#pets"
                    className="text-[0.62rem] font-normal normal-case tracking-normal text-[var(--mc-green-light)] hover:underline"
                  >
                    Вся коллекция
                  </Link>
                </div>
                {pets.length === 0 ? (
                  <div className="flex flex-col items-start gap-3 px-4 py-3 text-sm">
                    <span className="text-[var(--text-muted)]">Питомцев пока нет.</span>
                    <Link
                      href="/shop"
                      className="mc-btn mc-btn-primary px-3 py-1.5 text-xs"
                    >
                      В магазин
                    </Link>
                  </div>
                ) : (
                  <div className="flex flex-col gap-3 px-4 py-3 text-sm">
                    <span className="flex items-center gap-2">
                      <span className="text-2xl leading-none" aria-hidden="true">
                        {activePet?.mobIcon ?? "🐾"}
                      </span>
                      <span className="min-w-0">
                        <span className="block text-[0.58rem] uppercase tracking-widest text-[var(--text-muted)]">
                          Активный питомец
                        </span>
                        <span className="block truncate font-bold">
                          {activePet
                            ? `${activePet.name} · ${activePet.mobLabel}`
                            : "не выбран"}
                        </span>
                      </span>
                    </span>
                    <span className="text-xs text-[var(--text-secondary)]">
                      В коллекции:{" "}
                      <b className="font-mono text-[var(--text)]">{pets.length}</b>
                    </span>
                  </div>
                )}
              </section>
            </aside>
          )}
        </div>
      </main>
    </div>
  );
}

export const metadata = {
  title: "Инвентарь",
  description: "Текущий инвентарь вашего игрока на сервере: предметы, броня, эндер-сундук",
};