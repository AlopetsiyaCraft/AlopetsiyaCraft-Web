import { chromium, request } from "playwright";
import fs from "node:fs";
import path from "node:path";
import {
  AUTH_HISTORY_PATH,
  AUTH_STATE_PATH,
  BASE_URL,
  CONTEXT_OPTIONS,
  CREDENTIALS,
  LOGIN_LIMIT,
} from "./config.mjs";

export class AuthBlockedError extends Error {
  constructor(message) {
    super(message);
    this.name = "AuthBlockedError";
  }
}

/** Быстрая проверка, что dev-сайт вообще отвечает. */
export async function assertSiteUp() {
  let res;
  try {
    res = await fetch(BASE_URL, { redirect: "manual" });
  } catch (error) {
    throw new Error(`Сайт ${BASE_URL} недоступен: ${error.message}`);
  }
  if (res.status >= 500) {
    throw new Error(`Сайт ${BASE_URL} отвечает ${res.status}`);
  }
}

/** Читает сохранённую сессию из storage state. null — файла нет или сессия протухла. */
export async function sessionUser(statePath = AUTH_STATE_PATH) {
  if (!fs.existsSync(statePath)) return null;
  const context = await request.newContext({
    baseURL: BASE_URL,
    storageState: statePath,
    maxRedirects: 0,
  });
  try {
    const res = await context.get("/api/auth/session");
    if (!res.ok()) return null;
    const data = await res.json().catch(() => null);
    return data?.user ?? null;
  } catch {
    return null;
  } finally {
    await context.dispose();
  }
}

function readAttempts() {
  try {
    const parsed = JSON.parse(fs.readFileSync(AUTH_HISTORY_PATH, "utf8"));
    return Array.isArray(parsed) ? parsed.filter((n) => typeof n === "number") : [];
  } catch {
    return [];
  }
}

function writeAttempts(attempts) {
  fs.mkdirSync(path.dirname(AUTH_HISTORY_PATH), { recursive: true });
  fs.writeFileSync(AUTH_HISTORY_PATH, `${JSON.stringify(attempts, null, 2)}\n`);
}

/**
 * Не даёт случайно сжечь лимит логинов: считает отправки формы за окно
 * 10 минут и отказывается продолжать, если запас меньше двух попыток.
 * Успешный вход сбрасывает счётчик на сервере — историю тоже чистим.
 */
function guardLoginBudget() {
  const now = Date.now();
  const recent = readAttempts().filter((ts) => now - ts < LOGIN_LIMIT.windowMs);
  if (recent.length >= LOGIN_LIMIT.attempts - 2) {
    const oldest = Math.min(...recent);
    const retryAt = new Date(oldest + LOGIN_LIMIT.windowMs);
    throw new AuthBlockedError(
      `Лимит логинов почти исчерпан: ${recent.length}/${LOGIN_LIMIT.attempts} за 10 минут. ` +
        `Повторите после ${retryAt.toLocaleTimeString("ru-RU")} или переиспользуйте ` +
        `mobile-v2/specs/.auth/state.json.`
    );
  }
  return recent;
}

function recordAttempt(recent) {
  writeAttempts([...recent, Date.now()]);
}

/**
 * Гарантирует живой storage state для приватных страниц.
 *
 * 1. Если state.json существует и /api/auth/session отдаёт пользователя — переиспользуем.
 * 2. Иначе один раз логинимся через настоящую форму. Никаких повторов в цикле:
 *    при ошибке пароля/рейт-лимите бросаем исключение и останавливаемся.
 */
export async function ensureAuthState({ force = false, log = console.log } = {}) {
  if (!force) {
    const user = await sessionUser();
    if (user) {
      log(`auth: переиспользую сессию ${user.name ?? user.email ?? ""} из ${AUTH_STATE_PATH}`);
      return { reused: true, user };
    }
  }

  const recent = guardLoginBudget();
  const browser = await chromium.launch({ headless: true });
  try {
    const context = await browser.newContext(CONTEXT_OPTIONS);
    const page = await context.newPage();
    page.setDefaultTimeout(30_000);
    page.setDefaultNavigationTimeout(90_000);

    log(`auth: вход как ${CREDENTIALS.nickname} на ${BASE_URL}`);
    await page.goto("/auth/login", { waitUntil: "domcontentloaded" });
    await page.locator('input[name="nickname"]').fill(CREDENTIALS.nickname);
    await page.locator('input[name="password"]').fill(CREDENTIALS.password);

    recordAttempt(recent);
    await page.locator('form button[type="submit"]').click();

    const rejected = page.getByText("Неверный никнейм или пароль");
    const rateLimited = page.getByText(/Слишком много попыток входа/);
    const empty = page.getByText("Введите никнейм и пароль");

    const outcome = await Promise.race([
      page
        .waitForURL((url) => !url.pathname.startsWith("/auth/login"), { timeout: 30_000 })
        .then(() => "ok")
        .catch(() => null),
      rejected.waitFor({ timeout: 30_000 }).then(() => "rejected").catch(() => null),
      rateLimited.waitFor({ timeout: 30_000 }).then(() => "rate-limited").catch(() => null),
      empty.waitFor({ timeout: 30_000 }).then(() => "empty").catch(() => null),
    ]);

    if (outcome === "rate-limited") {
      throw new AuthBlockedError(
        "Сайт отклонил вход по лимиту (10 попыток / 10 минут). Останавливаюсь, " +
          "чтобы не усугублять блокировку. Повторите позже."
      );
    }
    if (outcome === "rejected") {
      throw new AuthBlockedError("Неверный никнейм или пароль тестовой учётки. Проверьте MC_E2E_USER/MC_E2E_PASSWORD.");
    }
    if (outcome === "empty") {
      throw new AuthBlockedError("Форма входа не приняла пустые поля — вероятно, значения не заполнились.");
    }
    if (outcome !== "ok") {
      throw new Error("Не удалось определить результат входа (ни редирект, ни сообщение об ошибке).");
    }

    await page.waitForLoadState("domcontentloaded");
    const user = await sessionUserFromPage(page);
    if (!user) {
      throw new Error("После входа /api/auth/session не вернул пользователя.");
    }

    fs.mkdirSync(path.dirname(AUTH_STATE_PATH), { recursive: true });
    await context.storageState({ path: AUTH_STATE_PATH });
    writeAttempts([]); // успешный вход сбросил серверный счётчик
    log(`auth: сессия сохранена в ${AUTH_STATE_PATH}`);
    return { reused: false, user };
  } finally {
    await browser.close();
  }
}

async function sessionUserFromPage(page) {
  return page.evaluate(async () => {
    const res = await fetch("/api/auth/session", { cache: "no-store" });
    if (!res.ok) return null;
    const data = await res.json().catch(() => null);
    return data?.user ?? null;
  });
}
