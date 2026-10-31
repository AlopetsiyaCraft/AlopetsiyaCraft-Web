import Link from "next/link";
import { desc, inArray, sql } from "drizzle-orm";
import { db } from "@/lib/db";
import { shopOrders, users } from "@/lib/db/schema";
import PlayerHead from "@/components/mc/PlayerHead";
import { Panel, PanelHead } from "@/components/mc/Panel";

const HEAD_ICON = (
  <svg className="h-4 w-4" fill="none" stroke="currentColor" strokeWidth={2.2} viewBox="0 0 24 24">
    <path strokeLinecap="square" d="M4 7h16l-1.5 10H5.5zM9 7V5a3 3 0 016 0v2" />
  </svg>
);

/** «5 мин назад», «2 ч назад», «3 дн назад». */
function timeAgo(date: Date): string {
  const diff = Math.max(0, Math.floor((Date.now() - date.getTime()) / 1000));
  if (diff < 60) return "только что";
  if (diff < 3600) return `${Math.floor(diff / 60)} мин назад`;
  if (diff < 86400) return `${Math.floor(diff / 3600)} ч назад`;
  return `${Math.floor(diff / 86400)} дн назад`;
}

/**
 * Последние покупки в магазине: кто, что и за сколько взял.
 * Показываем выданные и ожидающие заказы — неудачные на главной не нужны.
 */
export default async function HomeRecentPurchases({ limit = 4 }: { limit?: number }) {
  const orders = await db
    .select({
      id: shopOrders.id,
      nickname: shopOrders.nickname,
      productTitle: shopOrders.productTitle,
      priceBld: shopOrders.priceBld,
      status: shopOrders.status,
      createdAt: shopOrders.createdAt,
    })
    .from(shopOrders)
    .where(inArray(shopOrders.status, ["delivered", "pending"]))
    .orderBy(desc(shopOrders.createdAt))
    .limit(limit)
    .all();

  const nicknames = [...new Set(orders.map((order) => order.nickname.toLowerCase()))];
  const registered = nicknames.length
    ? await db
        .select({ nickname: users.nickname, skinUrl: users.skinUrl })
        .from(users)
        .where(inArray(sql`lower(${users.nickname})`, nicknames))
        .all()
    : [];

  const skinByNick = new Map<string, string | null>();
  const displayNick = new Map<string, string>();
  for (const user of registered) {
    const key = user.nickname.toLowerCase();
    skinByNick.set(key, user.skinUrl);
    displayNick.set(key, user.nickname);
  }

  return (
    <Panel className="overflow-hidden">
      <PanelHead
        title="Последние покупки"
        icon={HEAD_ICON}
        right={
          <Link
            href="/shop"
            className="border-2 border-transparent px-1.5 py-0.5 text-[0.6rem] uppercase tracking-[0.06em] text-[var(--text-muted)] transition-colors hover:border-black hover:bg-[var(--hover)] hover:text-[var(--text)]"
          >
            Магазин →
          </Link>
        }
      />

      <div className="p-2">
        {orders.length === 0 ? (
          <p className="py-6 text-center text-sm text-[var(--text-muted)]">Покупок пока нет</p>
        ) : (
          <ul className="flex flex-col gap-1">
            {orders.map((order) => {
              const key = order.nickname.toLowerCase();
              return (
                <li key={order.id} className="mc-panel-flat flex items-center gap-2 px-2 py-1.5">
                  <PlayerHead
                    skinUrl={skinByNick.get(key) ?? null}
                    nickname={order.nickname}
                    size={24}
                  />
                  <div className="min-w-0 flex-1">
                    <div className="truncate text-xs font-semibold leading-tight">
                      {displayNick.get(key) ?? order.nickname}
                    </div>
                    <div className="truncate text-[0.7rem] leading-tight text-[var(--text-secondary)]">
                      {order.productTitle}
                    </div>
                  </div>
                  <div className="flex shrink-0 flex-col items-end">
                    <span className="font-mono text-[0.7rem] text-[var(--mc-gold)]">
                      {order.priceBld.toLocaleString("ru-RU")} BLD
                    </span>
                    <span
                      className="text-[0.6rem] leading-tight"
                      style={{
                        color:
                          order.status === "delivered"
                            ? "var(--mc-green-light)"
                            : "var(--text-muted)",
                      }}
                    >
                      {order.status === "delivered" ? "выдано" : timeAgo(order.createdAt)}
                    </span>
                  </div>
                </li>
              );
            })}
          </ul>
        )}
      </div>
    </Panel>
  );
}
