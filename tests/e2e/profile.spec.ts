import { test, expect } from "@playwright/test";
import { AUTH_STATE_PATH, MISSING_PROFILE_NICK } from "./helpers";

/**
 * Профиль видят только зарегистрированные, поэтому обе проверки идут с
 * сессией E2E-аккаунта (её готовит global-setup). Данные — из живого рейтинга,
 * ничего не захардкожено: берём первого игрока из /stats.
 */
test.use({ storageState: AUTH_STATE_PATH });

test.describe("Профиль игрока", () => {
  test("переход в профиль по нику из рейтинга", async ({ page }) => {
    await page.goto("/stats");

    const table = page.getByRole("region", { name: "Таблица рейтинга игроков" }).getByRole("table");
    const firstRow = table.locator("tbody tr").first();
    await expect(firstRow).toBeVisible();

    // У аватара ссылка имеет aria-label «Профиль <ник>» — берём ник оттуда.
    const avatarLink = firstRow.getByRole("link", { name: /^Профиль / });
    const nickname = ((await avatarLink.getAttribute("aria-label")) ?? "").replace(/^Профиль\s+/, "");
    expect(nickname, "в первой строке рейтинга должен быть игрок").not.toBe("");

    await firstRow.getByRole("link", { name: nickname, exact: true }).click();

    await expect(page).toHaveURL(
      (url) => decodeURIComponent(url.pathname) === `/profile/${nickname}`
    );
    await expect(
      page.getByRole("heading", { level: 1, name: nickname, exact: true })
    ).toBeVisible();
    await expect(page).toHaveTitle(new RegExp(`^Профиль ${nickname}`));
  });

  test("несуществующий профиль отдаёт 404 со страницей «Страница не найдена»", async ({
    page,
  }) => {
    const response = await page.goto(`/profile/${MISSING_PROFILE_NICK}`);

    expect(response?.status()).toBe(404);
    await expect(
      page.getByRole("heading", { level: 1, name: "Страница не найдена" })
    ).toBeVisible();
    await expect(page.getByRole("link", { name: "На главную" })).toHaveAttribute("href", "/");
  });
});
