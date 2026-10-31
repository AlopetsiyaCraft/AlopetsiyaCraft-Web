import { subscribeChatEvents } from "@/lib/chatEvents";
import type { NextRequest } from "next/server";

/**
 * GET /api/chat/stream — поток новых сообщений чата через Server-Sent Events.
 *
 * Каждое событие — одна строка `data: {json}\n\n` с полями ChatEvent
 * (см. src/lib/chatEvents.ts). Формат совпадает с элементами истории
 * GET /api/chat?limit=50, поэтому клиент просто добавляет их в конец списка.
 *
 * Подписка живёт в памяти процесса: события публикуют POST /api/chat и
 * POST /api/chat/from-server. Пинг-комментарий раз в 25 секунд не даёт
 * прокси/браузеру закрыть простаивающее соединение.
 */

// Поток бесконечный и зависит от подписок — кэшировать нельзя.
export const dynamic = "force-dynamic";
// Pub/sub живёт в памяти процесса, поэтому нужен именно nodejs-рантайм.
export const runtime = "nodejs";

const encoder = new TextEncoder();
const PING_INTERVAL_MS = 25_000;

export async function GET(request: NextRequest) {
  let closeStream: () => void = () => {};

  const stream = new ReadableStream<Uint8Array>({
    start(controller) {
      let closed = false;
      let unsubscribe: () => void = () => {};
      let pingTimer: ReturnType<typeof setInterval> | null = null;

      const cleanup = () => {
        if (closed) return;
        closed = true;
        unsubscribe();
        if (pingTimer !== null) {
          clearInterval(pingTimer);
          pingTimer = null;
        }
        request.signal.removeEventListener("abort", cleanup);
        try {
          controller.close();
        } catch {
          // Поток уже закрыт/отменён потребителем — ничего страшного.
        }
      };
      closeStream = cleanup;

      const send = (chunk: string) => {
        if (closed) return;
        try {
          controller.enqueue(encoder.encode(chunk));
        } catch {
          // Клиент отключился раньше, чем сработал abort.
          cleanup();
        }
      };

      // Первый комментарий сразу отправляет заголовки и открывает поток.
      send(": connected\n\n");

      unsubscribe = subscribeChatEvents((event) => {
        send(`data: ${JSON.stringify(event)}\n\n`);
      });

      pingTimer = setInterval(() => {
        send(`: ping ${Date.now()}\n\n`);
      }, PING_INTERVAL_MS);
      // Таймер пинга не должен удерживать процесс при завершении сервера.
      (pingTimer as { unref?: () => void }).unref?.();

      request.signal.addEventListener("abort", cleanup, { once: true });
      if (request.signal.aborted) cleanup();
    },
    cancel() {
      // Браузер закрыл EventSource.
      closeStream();
    },
  });

  return new Response(stream, {
    headers: {
      "Content-Type": "text/event-stream; charset=utf-8",
      "Cache-Control": "no-cache, no-transform",
      Connection: "keep-alive",
      "X-Accel-Buffering": "no",
    },
  });
}
