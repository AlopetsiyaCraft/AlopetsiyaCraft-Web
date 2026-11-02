import { db } from "./db";
import { playerStats, users } from "./db/schema";
import { PLAY_TIME_KEY } from "./stats";

/**
 * Общий лидерборд статистики: используется страницей /stats и мобильным
 * API /api/mobile/stats. Логика одна и та же, чтобы сайт и приложение
 * показывали одинаковые места и значения.
 */

export interface LeaderboardRow {
  nickname: string;
  skinUrl: string | null;
  /** Значения по всем категориям: ключ категории → число (0, если данных нет). */
  values: Map<string, number>;
}

export async function getLeaderboard(
  sortKey: string
): Promise<{ rows: LeaderboardRow[]; total: number }> {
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
