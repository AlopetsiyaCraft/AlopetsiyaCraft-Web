import { auth } from "@/lib/auth";
import { Suspense } from "react";
import { db } from "@/lib/db";
import { achievements, playersOnline, seasons, users } from "@/lib/db/schema";
import { desc, eq, count } from "drizzle-orm";
import Header from "@/components/Header";
import Hero from "@/components/Hero";
import ServerIp from "@/components/mc/ServerIp";
import DockedChat from "@/components/DockedChat";
import PlayersOnline from "@/components/PlayersOnline";
import AchievementsPanel from "@/components/achievements/AchievementsPanel";
import HomeCurrentSeason from "@/components/HomeCurrentSeason";
import BlueMapSection from "@/components/BlueMapSection";
import BlueMapSkeleton from "@/components/BlueMapSkeleton";

const POSSIBILITIES = [
  {
    tag: "Create",
    title: "Техника и транспорт",
    text: "Поезда, самолёты, механизмы и пушки — Create, Aeronautics и Big Cannons.",
    icon: "M12 15a3 3 0 100-6 3 3 0 000 6zM19.4 15a1.7 1.7 0 00.34 1.87l.06.06a2 2 0 11-2.83 2.83l-.06-.06a1.7 1.7 0 00-1.87-.34 1.7 1.7 0 00-1 1.55V21a2 2 0 11-4 0v-.09a1.7 1.7 0 00-1.11-1.55 1.7 1.7 0 00-1.87.34l-.06.06a2 2 0 11-2.83-2.83l.06-.06a1.7 1.7 0 00.34-1.87 1.7 1.7 0 00-1.55-1H3a2 2 0 110-4h.09a1.7 1.7 0 001.55-1.11 1.7 1.7 0 00-.34-1.87l-.06-.06a2 2 0 112.83-2.83l.06.06a1.7 1.7 0 001.87.34H9a1.7 1.7 0 001-1.55V3a2 2 0 114 0v.09a1.7 1.7 0 001 1.55 1.7 1.7 0 001.87-.34l.06-.06a2 2 0 112.83 2.83l-.06.06a1.7 1.7 0 00-.34 1.87V9a1.7 1.7 0 001.55 1H21a2 2 0 110 4h-.09a1.7 1.7 0 00-1.55 1z",
  },
  {
    tag: "Voice",
    title: "Голосовой чат",
    text: "Simple Voice Chat: общайся с теми, кто рядом, прямо в игре.",
    icon: "M12 15a3 3 0 003-3V6a3 3 0 10-6 0v6a3 3 0 003 3zM19 11a7 7 0 01-14 0M12 18v4m-4 0h8",
  },
  {
    tag: "Музыка",
    title: "Свои пластинки",
    text: "Загрузи трек на сайт — и слушай его в игре с кастомной пластинки.",
    icon: "M9 18V5l10-2v12M9 18a3 3 0 11-3-3M19 15a3 3 0 11-3-3",
  },
  {
    tag: "Данжи",
    title: "Приключения",
    text: "YUNG's данжи и крепости, Lootr-сундуки и новые структуры для исследования.",
    icon: "M3 20l9-16 9 16H3zm9-6v3m0-7h.01",
  },
];

export default async function Home() {
  const session = await auth();
  const [allSeasons, userRows, achievementRows, onlineRows] = await Promise.all([
    db.select().from(seasons).orderBy(desc(seasons.number)).all(),
    db.select({ total: count() }).from(users).get(),
    db.select({ total: count() }).from(achievements).get(),
    db.select({ total: count() }).from(playersOnline).get(),
  ]);

  let user = null;
  if (session?.user?.id) {
    user = await db
      .select({ name: users.nickname, skinUrl: users.skinUrl, bld: users.bld })
      .from(users)
      .where(eq(users.id, parseInt(session.user.id)))
      .get();
  }

  const activeSeason = allSeasons.find((s) => s.isActive) ?? allSeasons[0] ?? null;

  return (
    <div className="flex min-h-screen flex-col bg-[var(--bg)]">
      <Header
        seasons={allSeasons}
        user={user ? { name: user.name, skinUrl: user.skinUrl, bld: user.bld } : undefined}
        isLoggedIn={!!session}
      />

      <main className="flex-1">
        <Hero
          activeSeason={activeSeason?.number ?? null}
          totalPlayers={userRows?.total ?? 0}
          totalAchievements={achievementRows?.total ?? 0}
          online={onlineRows?.total ?? 0}
        />

        {/* Возможности сервера */}
        <section className="mx-auto max-w-7xl px-4 py-10">
          <div className="mc-panel overflow-hidden">
            <div className="mc-head">
              <span className="flex shrink-0 items-center text-[var(--mc-green-light)]">
                <svg className="h-4 w-4" fill="none" stroke="currentColor" strokeWidth={2.2} viewBox="0 0 24 24">
                  <path strokeLinecap="square" d="M12 3l2.4 5.2 5.6.7-4.1 3.9 1 5.6-4.9-2.7-4.9 2.7 1-5.6L4 8.9l5.6-.7z" />
                </svg>
              </span>
              <span className="min-w-0 flex-1 truncate">Возможности сервера</span>
              <span className="mc-chip text-[0.55rem] text-[var(--text-muted)]">
                моды · общение · музыка
              </span>
            </div>

            <div className="grid grid-cols-1 gap-px bg-black/40 sm:grid-cols-2 lg:grid-cols-4">
              {POSSIBILITIES.map((item) => (
                <div key={item.title} className="flex flex-col gap-2 bg-[var(--card)] p-4">
                  <div className="flex items-center gap-2">
                    <span className="mc-panel-flat flex h-9 w-9 shrink-0 items-center justify-center bg-[var(--mc-green-dark)]">
                      <svg className="h-4 w-4 text-white" fill="none" stroke="currentColor" strokeWidth={2.2} viewBox="0 0 24 24">
                        <path strokeLinecap="square" d={item.icon} />
                      </svg>
                    </span>
                    <span className="mc-chip text-[0.52rem] uppercase text-[var(--text-muted)]">
                      {item.tag}
                    </span>
                  </div>
                  <div className="text-sm font-bold uppercase tracking-[0.08em]">
                    {item.title}
                  </div>
                  <p className="text-sm leading-snug text-[var(--text-secondary)]">
                    {item.text}
                  </p>
                </div>
              ))}
            </div>
          </div>
        </section>

        {/* Как зайти */}
        <section className="mx-auto max-w-7xl px-4 pb-12">
          <div className="mc-panel overflow-hidden">
            <div className="mc-head">
              <span className="flex shrink-0 items-center text-[var(--mc-green-light)]">
                <svg className="h-4 w-4" fill="none" stroke="currentColor" strokeWidth={2.2} viewBox="0 0 24 24">
                  <path strokeLinecap="square" d="M5 3v4M3 5h4M18 17v4m-2-2h4M13 3l2.286 6.857L21 12l-5.714 2.143L13 21l-2.286-6.857L5 12l5.714-2.143z" />
                </svg>
              </span>
              <span className="min-w-0 flex-1 truncate">Как зайти на сервер</span>
            </div>
            <div className="grid grid-cols-1 gap-px bg-black/50 sm:grid-cols-3">
              {[
                {
                  n: 1,
                  title: "Открой Minecraft",
                  text: "Java Edition 1.21.1, любой лаунчер.",
                },
                {
                  n: 2,
                  title: "Добавь сервер",
                  text: "«Сетевая игра» → «Добавить сервер» и вставь IP.",
                },
                {
                  n: 3,
                  title: "Заходи в игру",
                  text: "Ник — как на сайте, чтобы видеть статистику и профиль.",
                },
              ].map((step) => (
                <div key={step.n} className="flex items-start gap-3 bg-[var(--card)] p-4">
                  <span className="flex h-8 w-8 shrink-0 items-center justify-center border-2 border-black bg-[var(--mc-green)] font-mono text-base font-bold text-[#0f1a08]">
                    {step.n}
                  </span>
                  <div className="min-w-0">
                    <div className="text-sm font-bold uppercase tracking-[0.08em]">{step.title}</div>
                    <p className="mt-1 text-sm leading-snug text-[var(--text-secondary)]">{step.text}</p>
                  </div>
                </div>
              ))}
            </div>
            <div className="flex flex-col gap-3 border-t-2 border-black bg-[var(--card-alt)] p-3 sm:flex-row sm:items-center sm:justify-between">
              <span className="text-xs uppercase tracking-wider text-[var(--text-muted)]">
                Адрес сервера
              </span>
              <ServerIp compact />
            </div>
          </div>
        </section>

        {/* Карта + чат + сезон + игроки + достижения */}
        <section id="map" className="mx-auto max-w-7xl px-4 pb-14">
          <div className="grid grid-cols-1 gap-6 lg:grid-cols-3">
            <div className="lg:col-span-2">
              <Suspense fallback={<BlueMapSkeleton />}>
                <BlueMapSection />
              </Suspense>
              <DockedChat isLoggedIn={!!session} />
            </div>
            <div className="flex flex-col gap-6">
              <HomeCurrentSeason />
              <PlayersOnline />
              <AchievementsPanel lanes={3} />
            </div>
          </div>
        </section>
      </main>

      <footer className="border-t-2 border-black bg-[var(--bg-alt)]">
        <div className="mc-grass-line" />
        <div className="mx-auto flex max-w-7xl flex-col items-center justify-between gap-3 px-4 py-6 text-sm text-[var(--text-muted)] sm:flex-row">
          <span>© {new Date().getFullYear()} АлопецияКрафт</span>
          <span className="text-center text-xs">
            Не является официальным продуктом Minecraft. Не одобрено Mojang AB.
          </span>
        </div>
      </footer>
    </div>
  );
}
