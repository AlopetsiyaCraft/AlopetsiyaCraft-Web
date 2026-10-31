"use client";

import { useSyncExternalStore } from "react";

/** Телефон — тот же брейкпоинт, что `sm` в Tailwind (до 640px). */
const MOBILE_QUERY = "(max-width: 639px)";

function subscribe(callback: () => void): () => void {
  const mq = window.matchMedia(MOBILE_QUERY);
  mq.addEventListener("change", callback);
  return () => mq.removeEventListener("change", callback);
}

function getSnapshot(): boolean {
  return window.matchMedia(MOBILE_QUERY).matches;
}

/** На сервере и до гидратации считаем, что это не телефон. */
function getServerSnapshot(): boolean {
  return false;
}

/**
 * true на телефоне. Нужен там, где поведение отличается не только стилями:
 * например, на мобилке чат всегда встроен в страницу, а плеер не показывается
 * отдельным окном (управление уходит в шторку уведомлений).
 */
export function useIsMobile(): boolean {
  return useSyncExternalStore(subscribe, getSnapshot, getServerSnapshot);
}
