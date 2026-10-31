import Link from "next/link";
import { desc, eq } from "drizzle-orm";
import { db } from "@/lib/db";
import { playerStats, seasons } from "@/lib/db/schema";
import { Panel, PanelHead } from "@/components/mc/Panel";
import { PLAY_TIME_KEY, formatPlayTimeTicks } from "@/lib/stats";

const HEAD_ICON = (
  <svg className="h-4 w-4" fill="none" stroke="currentColor" strokeWidth={2.2} viewBox="0 0 24 24">
    <path strokeLinecap="square" d="M12 3l2.6 5.6L21 9.2l-4.4 4.3 1 6.1L12 16.8 6.4 19.6l1-6.1L3 9.2l6.4-.6z" />
  </svg>
);

const RU_DATE = new Intl.DateTimeFormat("ru-RU", {
  day: "numeric",
  month: "long",
  year: "numeric",
});

/** Панель «Текущий сезон»: номер, название, старт, сколько идёт и суммарный наигрыш. */
export default async function HomeCurrentSeason() {
  const [active, latest, playRows] = await Promise.all([
    db.select().from(seasons).where(eq(seasons.isActive, true)).get(),
    db.select().from(seasons).orderBy(desc(seasons.number)).get(),
    db
      .select({ nickname: playerStats.nickname, value: playerStats.value })
      .from(playerStats)
      .where(eq(playerStats.category, PLAY_TIME_KEY))
      .all(),
  ]);

  const season = active ?? latest;

  if (!season) {
    return (
      <Panel className="overflow-hidden">
        <PanelHead title="Текущий сезон" icon={HEAD_ICON} />
        <p className="py-8 text-center text-sm text-[var(--text-muted)]">Сезон ещё не начался</p>
      </Panel>
    );
  }

  // Суммарный наигрыш: один и тот же ник мог прийти с разным регистром —
  // берём максимум по нику, чтобы не посчитать игрока дважды.
  const bestByNick = new Map<string, number>();
  for (const row of playRows) {
    const key = row.nickname.toLowerCase();
    bestByNick.set(key, Math.max(bestByNick.get(key) ?? 0, row.value));
  }
  const totalTicks = [...bestByNick.values()].reduce((sum, value) => sum + value, 0);

  const startedAt = new Date(season.createdAt);
  // Серверный компонент: время считается один раз на запрос страницы.
  // eslint-disable-next-line react-hooks/purity
  const days = Math.max(1, Math.floor((Date.now() - startedAt.getTime()) / 86_400_000));

  return (
    <Panel className="overflow-hidden">
      <PanelHead
        title="Текущий сезон"
        icon={HEAD_ICON}
        right={
          <Link
            href={`/seasons/${season.number}`}
            className="border-2 border-transparent px-1.5 py-0.5 text-[0.6rem] uppercase tracking-[0.06em] text-[var(--text-muted)] transition-colors hover:border-black hover:bg-[var(--hover)] hover:text-[var(--text)]"
          >
            Подробнее →
          </Link>
        }
      />

      <div className="relative overflow-hidden p-3">
        <span
          aria-hidden
          className="pointer-events-none absolute -right-2 -top-7 select-none font-mono text-[6rem] font-bold leading-none text-[var(--mc-green-light)] opacity-[0.08]"
        >
          {season.number}
        </span>

        <div className="relative">
          <div className="mb-1 flex items-center gap-2">
            <span className="mc-chip text-[0.6rem] text-[var(--mc-green-light)]">
              Сезон {season.number}
            </span>
            {season.isActive && (
              <span className="flex items-center gap-1 text-[0.6rem] uppercase tracking-[0.08em] text-[var(--text-muted)]">
                <span className="h-2 w-2 animate-pulse bg-[var(--mc-green-light)]" />
                идёт
              </span>
            )}
          </div>

          <h3 className="text-lg font-bold leading-tight">{season.name}</h3>

          {season.description && (
            <p className="mt-1 line-clamp-2 text-xs text-[var(--text-secondary)]">
              {season.description}
            </p>
          )}

          <div className="mt-3 grid grid-cols-2 gap-2">
            <div className="mc-inset px-2 py-1.5">
              <div className="text-[0.6rem] uppercase tracking-[0.08em] text-[var(--text-muted)]">
                Старт
              </div>
              <div className="mt-0.5 text-xs font-semibold">{RU_DATE.format(startedAt)}</div>
            </div>
            <div className="mc-inset px-2 py-1.5">
              <div className="text-[0.6rem] uppercase tracking-[0.08em] text-[var(--text-muted)]">
                Длится
              </div>
              <div className="mt-0.5 text-xs font-semibold text-[var(--mc-gold)]">
                {days.toLocaleString("ru-RU")} дн
              </div>
            </div>
          </div>

          <div className="mc-inset mt-2 flex items-center justify-between gap-2 px-2 py-1.5">
            <span className="text-[0.6rem] uppercase tracking-[0.08em] text-[var(--text-muted)]">
              Наиграно всего
            </span>
            <span className="font-mono text-sm font-bold text-[var(--mc-gold)]">
              {formatPlayTimeTicks(totalTicks)}
            </span>
          </div>

          {season.modpackUrl && (
            <a
              href={season.modpackUrl}
              target="_blank"
              rel="noopener noreferrer"
              className="mc-btn mt-2 block w-full px-2 py-1.5 text-center text-[0.7rem]"
            >
              Скачать модпак
            </a>
          )}
        </div>
      </div>
    </Panel>
  );
}
