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
 * Регистрация: не больше 5 попыток с одного IP за 10 минут. Ключ по IP
 * разбирается той же функцией, что и для входа (последний хоп XFF, а не
 * подставляемый клиентом первый).
 */
export const REGISTER_WINDOW_MS = 10 * 60_000;
export const REGISTER_IP_LIMIT = 5;

function isInternalHop(ip: string): boolean {
  const clean = ip.replace(/^\[|\]$/g, "").replace(/^::ffff:/, "");
  if (clean === "::1" || clean === "127.0.0.1" || clean === "localhost") return true;
  if (/^10\./.test(clean) || /^192\.168\./.test(clean)) return true;
  if (/^172\.(1[6-9]|2\d|3[01])\./.test(clean)) return true;
  return false;
}

/**
 * IP клиента за туннелем/прокси.
 *
 * CF-Connecting-IP Cloudflare перезаписывает на своей стороне — берём первым.
 * X-Real-IP ставит nginx. В X-Forwarded-For первые элементы приходят от
 * клиента, последний добавляет ближайший прокси. Но локальный туннель
 * (cloudflared/fortunnels) дописывает в конец свой 127.0.0.1 — тогда реальный
 * клиент это первый хоп. Если последний хоп публичный, он и есть клиент.
 *
 * Остаточное допущение: при прямом доступе к порту 3000 клиент может
 * подставить X-Forwarded-For сам. Снаружи сайт доступен только через туннель.
 */
export function clientIpFromHeaders(headers: Headers | null | undefined): string {
  if (!headers) return "unknown";

  const cloudflare = headers.get("cf-connecting-ip")?.trim();
  if (cloudflare) return cloudflare;

  const real = headers.get("x-real-ip")?.trim();
  if (real) return real;

  const forwarded = headers.get("x-forwarded-for");
  if (forwarded) {
    const hops = forwarded
      .split(",")
      .map((hop) => hop.trim())
      .filter(Boolean);
    if (hops.length > 0) {
      const last = hops[hops.length - 1];
      if (isInternalHop(last) && hops.length > 1) return hops[0];
      return last;
    }
  }

  return "unknown";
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

/**
 * Увеличивает счётчик попыток регистрации с IP. Общий и для
 * `/api/auth/register`, и для server action формы, чтобы ни один путь
 * не обходил лимит.
 */
export function takeRegisterRateLimit(ip: string): RateLimitResult {
  return rateLimit(`register:ip:${ip}`, REGISTER_IP_LIMIT, REGISTER_WINDOW_MS);
}

/** Сообщение формы о блокировке регистрации. */
export function registerRateLimitMessage(result: RateLimitResult): string {
  const minutes = Math.max(1, Math.ceil(result.retryAfterMs / 60_000));
  return `Слишком много попыток регистрации. Подождите ${minutes} мин. и попробуйте снова.`;
}
