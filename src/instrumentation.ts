import type { Instrumentation } from "next";

/**
 * Глобальный перехват серверных ошибок Next.js.
 * Складываем их в таблицу server_events, чтобы админ видел проблемы
 * без чтения консоли сервера.
 */
export const onRequestError: Instrumentation.onRequestError = async (
  err,
  request,
  context
) => {
  try {
    const { logServerEvent } = await import("@/lib/serverEvents");
    const message = err instanceof Error ? err.message : String(err);
    const digest =
      typeof err === "object" && err !== null && "digest" in err
        ? String((err as { digest?: unknown }).digest)
        : undefined;
    const stack = err instanceof Error ? err.stack?.slice(0, 3000) : undefined;

    await logServerEvent({
      level: "error",
      kind: `${context.routerKind} · ${context.routeType}`,
      path: request.path,
      method: request.method,
      message,
      details: JSON.stringify({
        digest,
        routePath: context.routePath,
        stack,
      }),
    });
  } catch (logError) {
    console.error("instrumentation: не удалось записать ошибку:", logError);
  }
};
