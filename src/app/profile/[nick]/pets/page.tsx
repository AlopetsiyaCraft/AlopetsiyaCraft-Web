import Link from "next/link";
import { notFound } from "next/navigation";
import { and, desc, eq } from "drizzle-orm";
import { auth } from "@/lib/auth";
import { db } from "@/lib/db";
import { shopOrders, users } from "@/lib/db/schema";
import PetSelectButton from "@/components/PetSelectButton";

const MOB_LABELS: Record<string, string> = {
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

const MOB_ICONS: Record<string, string> = {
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

function parsePet(raw: string): { mob: string; name: string } {
  try {
    const parsed = JSON.parse(raw) as Record<string, unknown>;
    return {
      mob: typeof parsed.mob === "string" ? parsed.mob : "minecraft:wolf",
      name:
        typeof parsed.name === "string" && parsed.name.trim()
          ? parsed.name.trim().slice(0, 32)
          : "Питомец",
    };
  } catch {
    return { mob: "minecraft:wolf", name: "Питомец" };
  }
}

export default async function ProfilePetsPage({
  params,
}: {
  params: Promise<{ nick: string }>;
}) {
  const { nick } = await params;
  const session = await auth();
  const viewerId = session?.user?.id ? parseInt(session.user.id, 10) : null;

  const target = await db
    .select({
      id: users.id,
      nickname: users.nickname,
      activePetOrderId: users.activePetOrderId,
    })
    .from(users)
    .where(eq(users.nickname, nick))
    .get();
  if (!target) notFound();
  const isOwn = viewerId === target.id;

  const rows = await db
    .select({
      id: shopOrders.id,
      title: shopOrders.productTitle,
      payload: shopOrders.payload,
      createdAt: shopOrders.createdAt,
    })
    .from(shopOrders)
    .where(
      and(
        eq(shopOrders.userId, target.id),
        eq(shopOrders.kind, "pet"),
        eq(shopOrders.status, "delivered")
      )
    )
    .orderBy(desc(shopOrders.id))
    .all();

  const pets = rows.map((row) => ({
    id: row.id,
    title: row.title,
    createdAt: row.createdAt,
    ...parsePet(row.payload),
  }));
  const activeId = target.activePetOrderId ?? null;

  return (
    <div className="flex flex-col gap-4">
      <section className="mc-panel overflow-hidden">
        <div className="mc-head flex items-center justify-between gap-2">
          <span>Питомцы</span>
          <span className="text-[0.58rem] font-normal normal-case tracking-normal text-[var(--text-muted)]">
            {pets.length} в коллекции
          </span>
        </div>
        <div className="border-b-2 border-black/40 px-4 py-3 text-sm text-[var(--text-secondary)]">
          {isOwn
            ? "Активный питомец следует за тобой в игре. Одновременно можно держать только одного — остальные ждут в коллекции. Смена применяется в течение ~10 секунд."
            : "Питомцы игрока. Активный питомец следует за хозяином в игре."}
        </div>

        {pets.length === 0 ? (
          <div className="flex flex-col items-start gap-3 p-5">
            <p className="text-sm text-[var(--text-muted)]">
              {isOwn
                ? "У тебя пока нет питомцев."
                : "У игрока пока нет питомцев."}
            </p>
            {isOwn && (
              <Link href="/shop" className="mc-btn mc-btn-primary px-3 py-1.5 text-xs">
                Перейти в магазин
              </Link>
            )}
          </div>
        ) : (
          <div className="grid grid-cols-1 gap-3 p-4 sm:grid-cols-2 lg:grid-cols-3">
            {pets.map((pet) => {
              const active = pet.id === activeId;
              return (
                <article
                  key={pet.id}
                  className={`relative flex flex-col border-2 p-3 ${
                    active
                      ? "border-[var(--mc-green-light)] bg-[var(--mc-green)]/10"
                      : "border-black/50 bg-[var(--bg-alt)]"
                  }`}
                >
                  {active && (
                    <span className="mc-chip absolute right-2 top-2 text-[0.58rem] text-[var(--mc-green-light)]">
                      Активный
                    </span>
                  )}
                  <div className="text-4xl leading-none">
                    {MOB_ICONS[pet.mob] ?? "🐾"}
                  </div>
                  <h2 className="mt-2 truncate text-sm font-bold">{pet.name}</h2>
                  <p className="mt-0.5 text-xs text-[var(--text-muted)]">
                    {MOB_LABELS[pet.mob] ?? pet.mob}
                  </p>
                  <p className="mt-1 font-mono text-[0.62rem] text-[var(--text-muted)]">
                    заказ #{pet.id}
                  </p>
                  {isOwn && (
                    <PetSelectButton orderId={pet.id} active={active} />
                  )}
                </article>
              );
            })}
          </div>
        )}
      </section>
    </div>
  );
}
