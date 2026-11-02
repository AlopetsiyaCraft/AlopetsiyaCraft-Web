import {
  peekRateLimit,
  rateLimit,
  resetRateLimit,
  type RateLimitResult,
} from "./rateLimit";

/**
 * Единые правила лимита попыток входа. Используются и формой входа
 * (server action — только для сообщения), и `authorize()` из lib/auth.ts,
 * где счётчик реально увеличивается. Так прямой POST на
 * /api/auth/callback/credentials не обходит защиту от перебора.
 */
export const LOGIN_WINDOW_MS = 10 * 60_000;
export const LOGIN_IP_LIMIT = 10;
export const LOGIN_NICK_LIMIT = 20;

/**
 * IP клиента за туннелем/прокси.
 *
 * Первые элементы X-Forwarded-For приходят от клиента и подделываются, а
 * последний добавляет ближайший доверенный прокси (cloudflared/туннель) —
 * его и берём. CF-Connecting-IP Cloudflare перезаписывает на своей стороне,
 * поэтому он годится как запасной вариант.
 */
export function clientIpFromHeaders(headers: Headers | null | undefined): string {
  if (!headers) return "unknown";

  const forwarded = headers.get("x-forwarded-for");
  if (forwarded) {
    const hops = forwarded
      .split(",")
      .map((hop) => hop.trim())
      .filter(Boolean);
    const last = hops[hops.length - 1];
    if (last) return last;
  }

  const cloudflare = headers.get("cf-connecting-ip")?.trim();
  if (cloudflare) return cloudflare;

  return headers.get("x-real-ip")?.trim() || "unknown";
}

function loginKeys(nickname: string, ip: string) {
  return {
    nick: `login:nick:${nickname.trim().toLowerCase()}`,
    ip: `login:ip:${ip}`,
  };
}

/** Проверяет лимит без увеличения счётчиков (для сообщения в форме). */
export function peekLoginRateLimit(nickname: string, ip: string): RateLimitResult {
  const keys = loginKeys(nickname, ip);
  const byIp = peekRateLimit(keys.ip, LOGIN_IP_LIMIT);
  if (!byIp.ok) return byIp;
  return peekRateLimit(keys.nick, LOGIN_NICK_LIMIT);
}

/** Увеличивает счётчики и сообщает, можно ли пробовать пароль. */
export function takeLoginRateLimit(nickname: string, ip: string): RateLimitResult {
  const keys = loginKeys(nickname, ip);
  const byIp = rateLimit(keys.ip, LOGIN_IP_LIMIT, LOGIN_WINDOW_MS);
  const byNick = rateLimit(keys.nick, LOGIN_NICK_LIMIT, LOGIN_WINDOW_MS);
  return !byIp.ok ? byIp : byNick;
}

/** Успешный вход не должен оставлять игрока в блокировке. */
export function resetLoginRateLimit(nickname: string, ip: string) {
  const keys = loginKeys(nickname, ip);
  resetRateLimit(keys.nick);
  resetRateLimit(keys.ip);
}
