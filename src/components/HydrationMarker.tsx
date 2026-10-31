"use client";

import { useEffect } from "react";

/**
 * Ставит флаг «React загидрировался». Его проверяет /diag.js: если через
 * несколько секунд флага нет, вверху страницы показывается ошибка загрузки JS.
 */
export default function HydrationMarker() {
  useEffect(() => {
    (window as Window & { __mcHydrated?: boolean }).__mcHydrated = true;
  }, []);

  return null;
}
