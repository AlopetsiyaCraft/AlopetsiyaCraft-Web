import Link from "next/link";
import { desc, eq } from "drizzle-orm";
import { db } from "@/lib/db";
import { playerStats, users } from "@/lib/db/schema";
import PlayerHead from "@/components/mc/PlayerHead";
import { Panel, PanelHead } from "@/components/mc/Panel";
import { PLAY_TIME_KEY, formatPlayTimeTicks } from "@/lib/stats";

/** Цвета первых трёх мест: золото, серебро, бронза. */
const MEDALS = ["#f2c94c", "#c9c9c9", "#c98b4b"];

const HEAD_ICON = (
  <svg className="h-4 w-4" fill="none" stroke="currentColor" strokeWidth={2.2} viewBox="0 0 24 24">
    <path strokeLinecap="square" d="M7 4h10v6a5 5 0 01-10 0zM7 6H4v2a3 3 0 003 3M17 6h3v2a3 3 0 01-3 3M9 20h6m-3-4v4" />
  </svg>
);

interface TopPlayer {
  nickname: string;
  skinUrl: string | null;
  playTime: number;
}

/**
 * Топ игроков по времени в игре. Никнеймы сравниваются без учёта регистра,
 * а показывается ник из профиля сайта (если аккаунт есть).
 */
async function getTopPlayers(limit: number): Promise<TopPlayer[]> {
  const [statRows, registered] = await Promise.all([
    db
      .select({ nickname: playerStats.nickname, value: playerStats.value })
      .from(playerStats)
      .where(eq(playerStats.category, PLAY_TIME_KEY))
      .orderBy(desc(playerStats.value))
      .all(),
    db.select({ nickname: users.nickname, skinUrl: users.skinUrl }).from(users).all(),
  ]);

  const displayNick = new Map<string, string>();
  const skinByNick = new Map<string, string | null>();
  for (const user of registered) {
    const key = user.nickname.toLowerCase();
    displayNick.set(key, user.nickname);
    skinByNick.set(key, user.skinUrl);
  }

  const best = new Map<string, number>();
  for (const row of statRows) {
    const key = row.nickname.toLowerCase();
    best.set(key, Math.max(best.get(key) ?? 0, row.value));
  }

  return [...best.entries()]
    .sort((a, b) => b[1] - a[1])
    .slice(0, limit)
    .map(([key, playTime]) => ({
      nickname: displayNick.get(key) ?? key,
      skinUrl: skinByNick.get(key) ?? null,
      playTime,
    }));
}

/** Панель «Больше всех в игре» — время в игре, с головами и медалями за места. */
export default async function HomeTopPlayers({ limit = 5 }: { limit?: number }) {
  const players = await getTopPlayers(limit);

  return (
    <Panel className="overflow-hidden">
      <PanelHead
        title="Больше всех в игре"
        icon={HEAD_ICON}
        right={
          <Link
            href="/stats"
            className="border-2 border-transparent px-1.5 py-0.5 text-[0.6rem] uppercase tracking-[0.06em] text-[var(--text-muted)] transition-colors hover:border-black hover:bg-[var(--hover)] hover:text-[var(--text)]"
          >
            Статистика →
          </Link>
        }
      />

      <div className="p-2">
        {players.length === 0 ? (
          <p className="py-6 text-center text-sm text-[var(--text-muted)]">Пока нет статистики</p>
        ) : (
          <ul className="flex flex-col gap-1">
            {players.map((player, index) => (
              <li
                key={player.nickname}
                className="mc-panel-flat flex items-center gap-2 px-2 py-1.5"
              >
                <span
                  className="w-4 shrink-0 text-center font-mono text-[0.7rem] font-bold"
                  style={{ color: MEDALS[index] ?? "var(--text-muted)" }}
                >
                  {index + 1}
                </span>
                <PlayerHead skinUrl={player.skinUrl} nickname={player.nickname} size={24} />
                <Link
                  href={`/profile/${encodeURIComponent(player.nickname)}`}
                  className="min-w-0 flex-1 truncate text-xs font-semibold transition-colors hover:text-[var(--mc-green-light)]"
                >
                  {player.nickname}
                </Link>
                <span className="shrink-0 font-mono text-[0.7rem] text-[var(--mc-gold)]">
                  {formatPlayTimeTicks(player.playTime)}
                </span>
              </li>
            ))}
          </ul>
        )}
      </div>
    </Panel>
  );
}
