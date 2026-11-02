import { chromium, request } from "@playwright/test";
import { existsSync } from "node:fs";
import { mkdir } from "node:fs/promises";
import path from "node:path";
import { AUTH_STATE_PATH, E2E_NICK, E2E_PASSWORD } from "./helpers";

/**
 * Один раз на прогон готовит сессию E2E-аккаунта в AUTH_STATE_PATH.
 *
 * Логика:
 *  1. Если сохранённая cookie-сессия ещё жива (`/profile` отвечает редиректом
 *     на `/profile/<ник>`, а не на `/auth/login`) — переиспользуем её и в сеть
 *     за логином не ходим. Это важно: у формы входа есть rate limit
 *     10 попыток / 10 минут с одного IP, а тесты гоняются пачками.
 *  2. Иначе пробуем войти; если аккаунта ещё нет — регистрируем его.
 *
 * Данные не «подкладываются» в БД напрямую: и вход, и регистрация идут через
 * настоящие формы сайта.
 */
export default async function globalSetup() {
  const baseURL = process.env.E2E_BASE_URL ?? "http://127.0.0.1:3000";

  if (await sessionIsAlive(baseURL)) return;

  await mkdir(path.dirname(AUTH_STATE_PATH), { recursive: true });

  const browser = await chromium.launch();
  try {
    const context = await browser.newContext({ baseURL, locale: "ru-RU" });
    const page = await context.newPage();

    await page.goto("/auth/login");
    await page.getByLabel("Никнейм Minecraft").fill(E2E_NICK);
    await page.getByLabel("Пароль").fill(E2E_PASSWORD);
    await page.getByRole("button", { name: "Войти" }).click();

    const loginRejected = page.getByText("Неверный никнейм или пароль");
    const rateLimited = page.getByText(/Слишком много попыток входа/);

    const loggedIn = await Promise.race([
      page
        .waitForURL((url) => !url.pathname.startsWith("/auth/login"), { timeout: 20_000 })
        .then(() => true)
        .catch(() => false),
      loginRejected
        .waitFor({ timeout: 20_000 })
        .then(() => false)
        .catch(() => false),
      rateLimited
        .waitFor({ timeout: 20_000 })
        .then(() => {
          throw new Error(
            "E2E: сработал rate limit логина (10 попыток / 10 минут). " +
              "Подождите или удалите .auth/e2e-user.json только если сессия протухла."
          );
        })
        .catch((error: unknown) => {
          if (error instanceof Error && error.message.startsWith("E2E:")) throw error;
          return false;
        }),
    ]);

    if (!loggedIn) {
      await registerAccount(page);
    }

    await expectProfilePage(page);

    await context.storageState({ path: AUTH_STATE_PATH });
  } finally {
    await browser.close();
  }
}

/** Жива ли сохранённая сессия: `/profile` ведёт на `/profile/<ник>`, а не на логин. */
async function sessionIsAlive(baseURL: string): Promise<boolean> {
  if (!existsSync(AUTH_STATE_PATH)) return false;

  const context = await request.newContext({
    baseURL,
    storageState: AUTH_STATE_PATH,
    maxRedirects: 0,
  });
  try {
    const response = await context.get("/profile");
    const location = response.headers()["location"] ?? "";
    return response.status() === 307 && /\/profile\//.test(location);
  } catch {
    return false;
  } finally {
    await context.dispose();
  }
}

async function registerAccount(page: import("@playwright/test").Page) {
  await page.goto("/auth/register");
  await page.getByLabel("Никнейм Minecraft").fill(E2E_NICK);
  await page.getByLabel("Пароль", { exact: true }).fill(E2E_PASSWORD);
  await page.getByLabel("Подтвердите пароль").fill(E2E_PASSWORD);
  await page.getByRole("button", { name: "Зарегистрироваться" }).click();

  const taken = page.getByText("Этот никнейм уже занят");
  const registered = await Promise.race([
    page
      .waitForURL((url) => !url.pathname.startsWith("/auth/register"), { timeout: 20_000 })
      .then(() => true)
      .catch(() => false),
    taken
      .waitFor({ timeout: 20_000 })
      .then(() => false)
      .catch(() => false),
  ]);

  if (!registered) {
    throw new Error(
      `E2E: не удалось ни войти, ни зарегистрировать аккаунт «${E2E_NICK}». ` +
        "Похоже, ник занят другим паролем — задайте E2E_USER/E2E_PASSWORD."
    );
  }
}

/** Проверяем, что сессия действительно даёт доступ к профилю. */
async function expectProfilePage(page: import("@playwright/test").Page) {
  await page.goto("/profile");
  await page.waitForURL(/\/profile\/[^/]+$/, { timeout: 20_000 });
  const heading = page.getByRole("heading", { level: 1 });
  await heading.waitFor({ state: "visible", timeout: 20_000 });
}
