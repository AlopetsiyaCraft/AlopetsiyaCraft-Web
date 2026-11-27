/**
 * Простая шина событий чата в памяти процесса (pub/sub).
 *
 * Серверный роут /api/chat/stream подписывается на неё и отдаёт новые
 * сообщения через SSE, а POST-роуты чата публикуют событие сразу после
 * вставки строки в БД. Так сообщения появляются у всех открытых вкладок
 * без поллинга.
 *
 * Ограничения:
 *  - работает только в одном процессе (next start / nodejs runtime);
 *    при нескольких инстансах понадобится внешняя шина (Redis и т.п.);
 *  - набор слушателей живёт в globalThis, чтобы переживать HMR в dev.
 */

export interface ChatEvent {
  id: number;
  nickname: string;
  message: string;
  /** ISO-строка — так же, как её сериализует NextResponse.json. */
  createdAt: string;
  skinUrl: string | null;
  nickColor: string | null;
  nickStyle: string | null;
  title: string | null;
  titlePayload: string | null;
  frame: string | null;
}

type ChatEventListener = (event: ChatEvent) => void;

const globalStore = globalThis as typeof globalThis & {
  __mcChatEventListeners?: Set<ChatEventListener>;
};

/** Активные SSE-подписки. Set, чтобы слушатель не мог зарегистрироваться дважды. */
const listeners = (globalStore.__mcChatEventListeners ??= new Set<ChatEventListener>());

/** Отправляет событие всем подписчикам. Ошибка одного слушателя не ломает остальных. */
export function publishChatEvent(event: ChatEvent) {
  for (const listener of listeners) {
    try {
      listener(event);
    } catch (error) {
      console.error("Chat event listener error:", error);
    }
  }
}

/** Подписывается на события чата. Возвращает функцию отписки. */
export function subscribeChatEvents(listener: ChatEventListener): () => void {
  listeners.add(listener);
  let active = true;
  return () => {
    if (!active) return;
    active = false;
    listeners.delete(listener);
  };
}
