/**
 * Простое ограничение частоты запросов в памяти процесса.
 * Нужно для защиты входа от перебора пароля (брутфорса).
 *
 * Счётчики живут в globalThis, чтобы переживать горячую перезагрузку в dev.
 * Для одного инстанса сайта этого достаточно; при нескольких инстансах
 * понадобится внешнее хранилище (Redis и т.п.).
 */

interface Bucket {
  count: number;
  resetAt: number;
}

const globalStore = globalThis as typeof globalThis & {
  __mcRateLimitBuckets?: Map<string, Bucket>;
  __mcRateLimitLastSweep?: number;
};

const buckets = (globalStore.__mcRateLimitBuckets ??= new Map<string, Bucket>());

/**
 * Жёсткий потолок числа бакетов. Ключи приходят из неаутентифицированного
 * ввода (ник при входе, например), поэтому без предела карта росла бы по
 * числу уникальных ключей. 10 000 записей — это единицы мегабайт.
 */
const MAX_BUCKETS = 10_000;

/** Выкидываем все просроченные записи. */
function purgeExpired(now: number) {
  for (const [key, bucket] of buckets) {
    if (bucket.resetAt <= now) buckets.delete(key);
  }
}

/**
 * Освобождает место под новый ключ: сначала чистит просроченные, затем
 * вытесняет самые старые по порядку вставки (Map хранит его). Активные
 * бакеты при этом тоже могут быть вытеснены — это осознанный компромисс
 * ради ограниченной памяти, при переполнении лимит по конкретному ключу
 * может начаться заново.
 */
function makeRoom(now: number) {
  if (buckets.size < MAX_BUCKETS) return;
  purgeExpired(now);
  while (buckets.size >= MAX_BUCKETS) {
    const oldest = buckets.keys().next();
    if (oldest.done) break;
    buckets.delete(oldest.value);
  }
}

/** Раз в минуту выкидываем просроченные записи, чтобы карта не росла. */
function sweep(now: number) {
  const last = globalStore.__mcRateLimitLastSweep ?? 0;
  if (now - last < 60_000) return;
  globalStore.__mcRateLimitLastSweep = now;
  purgeExpired(now);
}

export interface RateLimitResult {
  ok: boolean;
  /** Сколько миллисекунд осталось до сброса (0, если лимит не достигнут). */
  retryAfterMs: number;
}

/**
 * Проверяет и увеличивает счётчик для ключа.
 * @param key Уникальный ключ, например `login:ip:1.2.3.4`
 * @param limit Сколько запросов разрешено за окно
 * @param windowMs Длина окна в миллисекундах
 */
export function rateLimit(key: string, limit: number, windowMs: number): RateLimitResult {
  const now = Date.now();
  sweep(now);

  const bucket = buckets.get(key);
  if (!bucket || bucket.resetAt <= now) {
    if (!bucket) makeRoom(now);
    buckets.set(key, { count: 1, resetAt: now + windowMs });
    return { ok: true, retryAfterMs: 0 };
  }
  if (bucket.count >= limit) {
    return { ok: false, retryAfterMs: bucket.resetAt - now };
  }
  bucket.count += 1;
  return { ok: true, retryAfterMs: 0 };
}

/**
 * Возвращает текущее состояние лимита, не увеличивая счётчик.
 * Нужно, чтобы форма входа могла показать сообщение о блокировке до
 * вызова authorize(), а сам счётчик увеличивался ровно один раз — на сервере.
 */
export function peekRateLimit(key: string, limit: number): RateLimitResult {
  const now = Date.now();
  const bucket = buckets.get(key);
  if (!bucket || bucket.resetAt <= now) {
    return { ok: true, retryAfterMs: 0 };
  }
  if (bucket.count >= limit) {
    return { ok: false, retryAfterMs: bucket.resetAt - now };
  }
  return { ok: true, retryAfterMs: 0 };
}

/** Сбрасывает счётчик (например, после успешного входа). */
export function resetRateLimit(key: string) {
  buckets.delete(key);
}
