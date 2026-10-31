import { drizzle } from "drizzle-orm/libsql";
import { createDbClient } from "./bootstrap";
import * as schema from "./schema";

/**
 * Клиент БД с замером времени запросов: запросы дольше SLOW_QUERY_MS
 * попадают в журнал server_events (админка → Система → Диагностика).
 */
const SLOW_QUERY_MS = 250;

const globalStore = globalThis as typeof globalThis & {
  __mcLoggingServerEvent?: boolean;
};

function reportSlowQuery(kind: string, durationMs: number) {
  if (globalStore.__mcLoggingServerEvent) return;
  globalStore.__mcLoggingServerEvent = true;
  void import("@/lib/serverEvents")
    .then(({ logServerEvent }) =>
      logServerEvent({
        level: "slow",
        kind: `db:${kind}`,
        message: `Медленный запрос к базе: ${Math.round(durationMs)} мс`,
        durationMs,
      })
    )
    .catch(() => {
      // журнал не должен влиять на работу сайта
    })
    .finally(() => {
      globalStore.__mcLoggingServerEvent = false;
    });
}

function timedMethod<A extends unknown[], R>(
  fn: (...args: A) => Promise<R>,
  kind: string
): (...args: A) => Promise<R> {
  return async (...args: A) => {
    const start = performance.now();
    try {
      return await fn(...args);
    } finally {
      const ms = performance.now() - start;
      if (ms >= SLOW_QUERY_MS) reportSlowQuery(kind, ms);
    }
  };
}

/** Оборачивает методы клиента libsql, не меняя его поведение. */
function wrapClient<T extends object>(client: T): T {
  return new Proxy(client, {
    get(target, prop) {
      const value = Reflect.get(target, prop, target);
      if (typeof value === "function") {
        if (prop === "execute" || prop === "batch" || prop === "executeMultiple") {
          return timedMethod(
            value.bind(target) as (...args: unknown[]) => Promise<unknown>,
            String(prop)
          );
        }
        return value.bind(target);
      }
      return value;
    },
  });
}

export const db = drizzle(wrapClient(createDbClient()), { schema });
