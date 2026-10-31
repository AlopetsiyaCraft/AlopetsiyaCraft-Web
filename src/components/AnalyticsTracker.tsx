"use client";

import { useEffect } from "react";
import { usePathname } from "next/navigation";

const SESSION_KEY = "analyticsSession";

function randomId(): string {
  if (typeof crypto !== "undefined" && typeof crypto.randomUUID === "function") {
    return crypto.randomUUID();
  }
  // randomUUID работает только в secure context (https/localhost), а сайт
  // открывают и по локальной сети (http://192.168.x.x) — генерируем вручную.
  const bytes = new Uint8Array(16);
  if (typeof crypto !== "undefined" && typeof crypto.getRandomValues === "function") {
    crypto.getRandomValues(bytes);
  } else {
    for (let i = 0; i < bytes.length; i++) bytes[i] = Math.floor(Math.random() * 256);
  }
  return Array.from(bytes, (b) => b.toString(16).padStart(2, "0")).join("");
}

function getSessionId(): string {
  try {
    const saved = localStorage.getItem(SESSION_KEY);
    if (saved && /^[a-zA-Z0-9_-]{8,64}$/.test(saved)) return saved;
    const id = randomId();
    localStorage.setItem(SESSION_KEY, id);
    return id;
  } catch {
    return randomId();
  }
}

/**
 * Простая аналитика просмотров: анонимный id в localStorage, путь страницы
 * и источник. Нужна только чтобы видеть мёртвые разделы в /admin/analytics.
 */
export default function AnalyticsTracker() {
  const pathname = usePathname();

  useEffect(() => {
    if (!pathname) return;
    // Служебные адреса не считаем.
    if (pathname.startsWith("/api") || pathname.startsWith("/_next")) return;

    const source =
      document.documentElement.dataset.telegram === "1" || /tgWebApp/i.test(location.hash)
        ? "telegram"
        : "web";

    const payload = JSON.stringify({
      path: pathname,
      sessionId: getSessionId(),
      source,
      referrer: document.referrer || null,
    });

    fetch("/api/analytics/view", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: payload,
      keepalive: true,
    }).catch(() => {
      // Аналитика не должна мешать сайту.
    });
  }, [pathname]);

  return null;
}
