import Link from "next/link";
import { auth } from "@/lib/auth";
import { db } from "@/lib/db";
import { playerStats, seasons, users, achievements } from "@/lib/db/schema";
import { desc, eq } from "drizzle-orm";
import Header from "@/components/Header";
import PlayerHead from "@/components/mc/PlayerHead";
import AchievementIcon from "@/components/achievements/AchievementIcon";
import StatsCompare from "@/components/stats/StatsCompare";
import { localizeAdvancement } from "@/lib/advancementLang";
import {
  STAT_CATEGORIES,
  STAT_CATEGORY_KEYS,
  PLAY_TIME_KEY,
  formatStatValue,
} from "@/lib/stats";

/**
 * Статистика сервера: лидерборды по категориям (как лидерборды osu!).
 * Данные присылает мост (мод chatbridge / скрипт на хосте) в
 * POST /api/stats/from-server — значения ванильной статистики Minecraft.
 */

const MEDALS = ["#f2c94c", "#c9c9c9", "#c98b4b"];

/** Короткие подписи столбцов таблицы (полные — в подсказке при наведении). */
const COLUMN_LABELS: Record<string, string> = {
  deaths: "Смертей",
  mob_kills: "Мобов",
  player_kills: "Игроков",
  blocks_mined: "Блоков",
  walk_one_cm: "Пешком",
  damage_dealt: "Урон +",
  damage_taken: "Урон −",
  jumps: "Прыжков",
  play_time: "В игре",
};

interface Row {
  nickname: string;
  skinUrl: string | null;
  /** Значения по всем категориям: ключ категории → число (0, если данных нет). */
  values: Map<string, number>;
}

async function getLeaderboard(
  sortKey: string
): Promise<{ rows: Row[]; total: number }> {
  // База лидерборда — все зарегистрированные пользователи сайта: они видны
  // всегда, даже если ещё не заходили на сервер (у них 0 по всем категориям,
  // поэтому сортируются вниз). К ним подмешиваются ники, присланные сервером
  // (на случай, если в статах есть игрок без аккаунта на сайте).
  const registeredUsers = await db
    .select({ nickname: users.nickname, skinUrl: users.skinUrl })
    .from(users)
    .all();

  const statRows = await db
    .select({
      nickname: playerStats.nickname,
      category: playerStats.category,
      value: playerStats.value,
    })
    .from(playerStats)
    .all();

  // Ключи — в нижнем регистре: никнеймы Minecraft уникальны без учёта регистра,
  // а на сайте регистрация может отличаться по регистру (AlexMilash vs alexmilash).
  const valuesByNick = new Map<string, Map<string, number>>();
  const nicks = new Set<string>();
  for (const u of registeredUsers) nicks.add(u.nickname.toLowerCase());
  for (const s of statRows) {
    const key = s.nickname.toLowerCase();
    nicks.add(key);
    if (!valuesByNick.has(key)) valuesByNick.set(key, new Map());
    valuesByNick.get(key)!.set(s.category, s.value);
  }

  // Отображаем ник как в профиле (для зарегистрированных), иначе — как прислал сервер.
  const displayNick = new Map<string, string>();
  for (const u of registeredUsers) displayNick.set(u.nickname.toLowerCase(), u.nickname);
  for (const n of nicks) if (!displayNick.has(n)) displayNick.set(n, n);

  const skinByNick = new Map<string, string | null>();
  for (const u of registeredUsers) skinByNick.set(u.nickname.toLowerCase(), u.skinUrl);

  const playtime = (values: Map<string, number>) => values.get(PLAY_TIME_KEY) ?? 0;

  const rows = [...nicks]
    .map((key) => ({
      nickname: displayNick.get(key)!,
      skinUrl: skinByNick.get(key) ?? null,
      values: valuesByNick.get(key) ?? new Map(),
    }))
    .sort(
      (a, b) =>
        (b.values.get(sortKey) ?? 0) - (a.values.get(sortKey) ?? 0) ||
        playtime(b.values) - playtime(a.values) ||
        a.nickname.localeCompare(b.nickname, "ru")
    );

  return { rows, total: rows.length };
}

/**
 * Одна таблица со всеми игроками и всеми категориями сразу, как рейтинг
 * на osu!: клик по заголовку столбца сортирует и подсвечивает его.
 */
function StatsTable({
  rows,
  sortKey,
  tabHref,
  viewerNickname,
}: {
  rows: Row[];
  sortKey: string;
  tabHref: (key: string) => string;
  viewerNickname: string | null;
}) {
  return (
    <section className="mc-panel overflow-hidden">
      <div className="mc-head">
        <span className="min-w-0 flex-1 truncate">Рейтинг игроков</span>
      </div>

      <div
        className="stats-scroll"
        tabIndex={0}
        role="region"
        aria-label="Таблица рейтинга игроков"
      >
        <table className="w-full min-w-[900px] border-collapse text-left">
          <thead>
            <tr className="border-b-2 border-black bg-[var(--card-alt)]">
              <th
                scope="col"
                className="w-10 px-2 py-2 text-center text-[0.58rem] font-bold uppercase tracking-[0.08em] text-[var(--text-muted)]"
              >
                #
              </th>
              <th
                scope="col"
                className="sticky left-0 z-20 bg-[var(--card-alt)] px-2 py-2 text-[0.58rem] font-bold uppercase tracking-[0.08em] text-[var(--text-muted)]"
              >
                Игрок
              </th>
              {STAT_CATEGORIES.map((category) => {
                const active = category.key === sortKey;
                return (
                  <th
                    key={category.key}
                    scope="col"
                    title={category.hint}
                    aria-sort={active ? "descending" : undefined}
                    className={`px-1 py-2 text-center ${
                      active ? "bg-[var(--mc-green)]" : ""
                    }`}
                  >
                    <Link
                      href={tabHref(category.key)}
                      className={`block whitespace-nowrap px-1 text-[0.58rem] font-bold uppercase tracking-[0.06em] transition-colors ${
                        active
                          ? "text-[#0f1a08]"
                          : "text-[var(--text-muted)] hover:text-[var(--text)]"
                      }`}
                    >
                      {COLUMN_LABELS[category.key] ?? category.label}
                    </Link>
                  </th>
                );
              })}
            </tr>
          </thead>

          <tbody>
            {rows.map((row, index) => {
              const rank = index + 1;
              const isViewer =
                viewerNickname !== null && row.nickname.toLowerCase() === viewerNickname;

              return (
                <tr
                  key={row.nickname}
                  className="group border-b-2 border-black/40 last:border-b-2 hover:bg-[var(--hover)]"
                >
                  <td
                    className="px-2 py-1.5 text-center font-mono text-xs"
                    style={
                      rank <= 3
                        ? { color: MEDALS[rank - 1], fontWeight: 700 }
                        : { color: "var(--text-muted)" }
                    }
                  >
                    {rank}
                  </td>

                  <td className="sticky left-0 z-10 bg-[var(--card)] px-2 py-1.5 group-hover:bg-[var(--hover)]">
                    <div className="flex min-w-0 items-center gap-2">
                      <Link
                        href={`/profile/${encodeURIComponent(row.nickname)}`}
                        className="shrink-0"
                        aria-label={`Профиль ${row.nickname}`}
                      >
                        <PlayerHead
                          skinUrl={row.skinUrl}
                          nickname={row.nickname}
                          size={24}
                        />
                      </Link>
                      <Link
                        href={`/profile/${encodeURIComponent(row.nickname)}`}
                        className="inline-block min-w-0 max-w-[150px] truncate text-xs font-semibold transition-colors hover:text-[var(--mc-green-light)]"
                      >
                        {row.nickname}
                      </Link>
                      {isViewer && (
                        <span className="mc-chip shrink-0 text-[0.55rem] text-[var(--mc-green-light)]">
                          ты
                        </span>
                      )}
                    </div>
                  </td>

                  {STAT_CATEGORIES.map((category) => {
                    const active = category.key === sortKey;
                    return (
                      <td
                        key={category.key}
                        className={`whitespace-nowrap px-1.5 py-1.5 text-center font-mono text-xs ${
                          active
                            ? "bg-[rgba(125,187,82,0.12)] font-semibold text-[var(--text)]"
                            : "text-[var(--text-secondary)]"
                        }`}
                      >
                        {formatStatValue(category, row.values.get(category.key) ?? 0)}
                      </td>
                    );
                  })}
                </tr>
              );
            })}
          </tbody>
        </table>
      </div>
    </section>
  );
}

export default async function StatsPage({
  searchParams,
}: {
  searchParams: Promise<{ sort?: string; a?: string; b?: string }>;
}) {
  const sp = await searchParams;
  const session = await auth();
  const allSeasons = await db.select().from(seasons).orderBy(desc(seasons.number)).all();

  const viewer = session?.user?.id
    ? await db
        .select({ name: users.nickname, skinUrl: users.skinUrl, bld: users.bld })
        .from(users)
        .where(eq(users.id, parseInt(session.user.id, 10)))
        .get()
    : null;

  // Сортировка по умолчанию — «Время в игре»; клик по заголовку столбца
  // переключает её через ?sort=ключ_категории.
  const sortKey =
    typeof sp?.sort === "string" && STAT_CATEGORY_KEYS.has(sp.sort)
      ? sp.sort
      : PLAY_TIME_KEY;

  const { rows } = await getLeaderboard(sortKey);
  const recentAchievements = await db
    .select({
      id: achievements.id,
      nickname: achievements.nickname,
      title: achievements.title,
      description: achievements.description,
      advancementId: achievements.advancementId,
      icon: achievements.icon,
      frame: achievements.frame,
      createdAt: achievements.createdAt,
      skinUrl: users.skinUrl,
    })
    .from(achievements)
    .leftJoin(users, eq(achievements.nickname, users.nickname))
    .orderBy(desc(achievements.createdAt))
    .limit(8)
    .all();
  const viewerNickname = viewer?.name?.toLowerCase() ?? null;

  const byNick = new Map(rows.map((row) => [row.nickname.toLowerCase(), row]));
  const pickRow = (nickname?: string) =>
    nickname ? byNick.get(nickname.toLowerCase()) : undefined;
  const compareA =
    pickRow(sp.a) ??
    (viewerNickname ? byNick.get(viewerNickname) : undefined) ??
    rows[0];
  let compareB =
    pickRow(sp.b) ??
    rows.find(
      (row) => row.nickname.toLowerCase() !== compareA?.nickname.toLowerCase()
    );
  if (
    compareB &&
    compareA &&
    compareB.nickname.toLowerCase() === compareA.nickname.toLowerCase()
  ) {
    compareB = rows.find(
      (row) => row.nickname.toLowerCase() !== compareA.nickname.toLowerCase()
    );
  }

  const tabHref = (key: string) => {
    const query = new URLSearchParams();
    query.set("sort", key);
    if (sp.a) query.set("a", sp.a);
    if (sp.b) query.set("b", sp.b);
    return `/stats?${query.toString()}`;
  };

  return (
    <div className="flex min-h-screen flex-col bg-[var(--bg)]">
      <Header
        seasons={allSeasons}
        user={viewer ? { name: viewer.name, skinUrl: viewer.skinUrl, bld: viewer.bld } : undefined}
        isLoggedIn={!!session}
      />

      <main className="mx-auto flex w-full max-w-5xl flex-1 flex-col gap-5 px-4 py-8">
        <div className="flex flex-wrap items-end justify-between gap-3">
          <div>
            <h1 className="mc-title text-3xl sm:text-4xl">Статистика</h1>
          </div>
          <span className="mc-chip text-[0.65rem] text-[var(--text-secondary)]">
            Игроков: {rows.length}
          </span>
        </div>

        {rows.length === 0 ? (
          <div className="mc-inset p-8 text-center text-sm text-[var(--text-muted)]">
            Пока нет данных — статистика появится, когда сервер начнёт присылать её на сайт.
          </div>
        ) : (
          <>
            <StatsTable rows={rows} sortKey={sortKey} tabHref={tabHref} viewerNickname={viewerNickname} />

            {compareA && compareB && (
              <StatsCompare rows={rows} a={compareA} b={compareB} sortKey={sortKey} />
            )}

            {recentAchievements.length > 0 && (
              <section className="mc-panel overflow-hidden">
                <div className="mc-head">
                  <span className="min-w-0 flex-1 truncate">Последние достижения</span>
                  <span className="mc-chip text-[0.58rem] text-[var(--text-muted)]">
                    {recentAchievements.length}
                  </span>
                </div>
                <div className="grid grid-cols-1 gap-px bg-black/40 sm:grid-cols-2">
                  {recentAchievements.map((achievement) => {
                    const localized = localizeAdvancement(
                      achievement.advancementId,
                      achievement.title,
                      achievement.description
                    );
                    return (
                      <div key={achievement.id} className="flex gap-2 bg-[var(--card)] p-2.5">
                        <PlayerHead
                          skinUrl={achievement.skinUrl}
                          nickname={achievement.nickname}
                          size={30}
                        />
                        <div className="min-w-0 flex-1">
                          <div className="truncate text-xs font-semibold">
                            {localized.title}
                          </div>
                          <Link
                            href={`/profile/${encodeURIComponent(achievement.nickname)}`}
                            className="text-[0.6rem] text-[var(--mc-green-light)] hover:underline"
                          >
                            {achievement.nickname}
                          </Link>
                          {localized.description && (
                            <p className="line-clamp-1 text-[0.58rem] text-[var(--text-muted)]">
                              {localized.description}
                            </p>
                          )}
                        </div>
                        <span className="flex h-8 w-8 shrink-0 items-center justify-center border-2 border-black bg-[var(--bg)]">
                          <AchievementIcon icon={achievement.icon} className="h-5 w-5" />
                        </span>
                      </div>
                    );
                  })}
                </div>
              </section>
            )}

          </>
        )}
      </main>
    </div>
  );
}

export const metadata = {
  title: "Статистика",
  description: "Топ игроков сервера по всем категориям статистики, сортировка по клику",
};