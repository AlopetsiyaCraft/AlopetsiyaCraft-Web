/**
 * Журнал серверных событий: ошибки (через instrumentation.onRequestError)
 * и медленные запросы к БД. Пишется в таблицу server_events и показывается
 * в админке (/admin/system).
 *
 * Запись не должна ронять обработчик и не должна рекурсивно логировать сама
 * себя — для этого используется флаг в globalThis.
 */

interface LogInput {
  level: "error" | "slow";
  kind?: string;
  path?: string | null;
  method?: string | null;
  message: string;
  details?: string | null;
  durationMs?: number | null;
}

const globalStore = globalThis as typeof globalThis & {
  __mcLoggingServerEvent?: boolean;
};

export async function logServerEvent(input: LogInput): Promise<void> {
  if (globalStore.__mcLoggingServerEvent) return;
  globalStore.__mcLoggingServerEvent = true;
  try {
    const [{ db }, { serverEvents }] = await Promise.all([
      import("@/lib/db"),
      import("@/lib/db/schema"),
    ]);
    await db
      .insert(serverEvents)
      .values({
        level: input.level,
        kind: (input.kind ?? "").slice(0, 120),
        path: input.path ? input.path.slice(0, 300) : null,
        method: input.method ? input.method.slice(0, 12) : null,
        message: input.message.slice(0, 800),
        details: input.details ? input.details.slice(0, 4000) : null,
        durationMs: input.durationMs != null ? Math.round(input.durationMs) : null,
      })
      .run();
  } catch (error) {
    // Не логируем ошибку логирования в БД — только в консоль.
    console.error("serverEvents: не удалось записать событие:", error);
  } finally {
    globalStore.__mcLoggingServerEvent = false;
  }
}
