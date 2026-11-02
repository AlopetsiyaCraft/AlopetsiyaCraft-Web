import path from "node:path";
import { fileURLToPath } from "node:url";

/**
 * Единая конфигурация стенда мобильных спек.
 *
 * 375x812 CSS px + DPR 2 — эталон, под который верстается Android-приложение
 * (1 CSS px == 1 dp, поэтому скриншот 750x1624 физических пикселей).
 */
const here = path.dirname(fileURLToPath(import.meta.url));

export const ROOT = path.resolve(here, "../../..");
export const MOBILE_V2 = path.resolve(ROOT, "mobile-v2");
export const SPECS_DIR = path.resolve(MOBILE_V2, "specs");
export const AUTH_STATE_PATH = path.resolve(SPECS_DIR, ".auth/state.json");
export const AUTH_HISTORY_PATH = path.resolve(SPECS_DIR, ".auth/login-attempts.json");

/**
 * ВАЖНО: именно localhost, а не 127.0.0.1.
 *
 * Next 16 dev на 127.0.0.1 отдаёт SSR, но блокирует dev-origin: HMR-сокет
 * обрывается, React не гидрируется, и меню/лайтбокс не открываются. На
 * localhost тот же сервер (порт 3001, та же БД) гидрируется штатно.
 * Это ограничение dev-сервера, а не сайта: production-сборка работает на обоих.
 * Хост можно переопределить через MC_BASE_URL.
 */
export const BASE_URL = process.env.MC_BASE_URL ?? "http://localhost:3001";

export const VIEWPORT = { width: 375, height: 812 };
export const DEVICE_SCALE_FACTOR = 2;

/** Android Chrome UA: сайт не должен зависеть от UA, но эмулируем телефон честно. */
export const USER_AGENT =
  "Mozilla/5.0 (Linux; Android 14; Pixel 7) AppleWebKit/537.36 (KHTML, like Gecko) " +
  "Chrome/140.0.0.0 Mobile Safari/537.36";

export const CONTEXT_OPTIONS = {
  baseURL: BASE_URL,
  viewport: VIEWPORT,
  deviceScaleFactor: DEVICE_SCALE_FACTOR,
  isMobile: true,
  hasTouch: true,
  locale: "ru-RU",
  timezoneId: "Europe/Moscow",
  colorScheme: "dark",
  reducedMotion: "no-preference",
  forcedColors: "none",
  userAgent: USER_AGENT,
  serviceWorkers: "block",
};

/** Тестовая учётка из BRIEF.md. */
export const CREDENTIALS = {
  nickname: process.env.MC_E2E_USER ?? "e2e_runner",
  password: process.env.MC_E2E_PASSWORD ?? "E2e-runner-pass-1",
};

/** Лимит сайта: 10 попыток входа с одного IP за 10 минут. */
export const LOGIN_LIMIT = { attempts: 10, windowMs: 10 * 60 * 1000 };

/** Куда пишем скриншоты и метрики каждой спекой. */
export function screenDir(name) {
  return path.resolve(SPECS_DIR, name);
}
