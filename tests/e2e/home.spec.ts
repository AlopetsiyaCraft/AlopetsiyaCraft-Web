import { test, expect } from "@playwright/test";

/**
 * Главная — витрина сайта. Проверяем, что страница отдаётся, заголовок и
 * основная навигация на месте (роли/тексты вместо CSS-классов, чтобы тест
 * пережил редизайн).
 */
test.describe("Главная страница", () => {
  test("открывается, показывает заголовок и основную навигацию", async ({ page }) => {
    const response = await page.goto("/");
    expect(response?.status()).toBe(200);

    await expect(page).toHaveTitle(/АлопецияКрафт/);
    await expect(
      page.getByRole("heading", { level: 1, name: /Алопеция\s*Крафт/ })
    ).toBeVisible();

    const header = page.getByRole("banner");
    await expect(header.getByRole("link", { name: "Статистика" }).first()).toBeVisible();
    await expect(header.getByRole("link", { name: "Галерея" }).first()).toBeVisible();
    await expect(header.getByRole("link", { name: "Маркет" }).first()).toBeVisible();
    await expect(header.getByRole("link", { name: "Магазин" }).first()).toBeVisible();
  });
});
