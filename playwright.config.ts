import { defineConfig, devices } from "@playwright/test";

/**
 * E2E-конфигурация.
 *
 * Сайт уже поднят (launchd) на 127.0.0.1:3000 — Playwright его НЕ запускает,
 * только ходит на baseURL. Другой адрес можно задать через E2E_BASE_URL.
 *
 * trace:
 *   - CI:        on-first-retry — трасса пишется на повторной попытке;
 *   - локально:  retries=0, поэтому retain-on-failure — иначе падение
 *                осталось бы без трассы и его нельзя было бы разобрать.
 */
const baseURL = process.env.E2E_BASE_URL ?? "http://127.0.0.1:3000";
const isCI = !!process.env.CI;

export default defineConfig({
  testDir: "./tests/e2e",
  fullyParallel: true,
  forbidOnly: isCI,
  retries: isCI ? 1 : 0,
  workers: isCI ? 4 : undefined,
  timeout: 30_000,
  expect: { timeout: 10_000 },
  outputDir: "test-results",
  reporter: [
    ["list"],
    ["html", { open: "never", outputFolder: "playwright-report" }],
  ],
  globalSetup: "./tests/e2e/global-setup.ts",
  use: {
    baseURL,
    locale: "ru-RU",
    timezoneId: "Europe/Moscow",
    actionTimeout: 10_000,
    navigationTimeout: 20_000,
    trace: isCI ? "on-first-retry" : "retain-on-failure",
    screenshot: "only-on-failure",
    video: isCI ? "retain-on-failure" : "off",
  },
  projects: [
    {
      name: "chromium",
      use: { ...devices["Desktop Chrome"] },
    },
  ],
});
