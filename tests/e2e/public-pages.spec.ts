import { test, expect } from "@playwright/test";

/**
 * Публичные разделы, которые открыты без входа. Проверяем, что страница
 * отдаётся с сервера и её ключевые контролы отрисованы.
 */
test.describe("Публичные страницы", () => {
  test("галерея загружается и показывает фильтр сезонов", async ({ page }) => {
    const response = await page.goto("/gallery");
    expect(response?.status()).toBe(200);

    await expect(page.getByRole("heading", { level: 1, name: "Галерея" })).toBeVisible();
    await expect(page.getByRole("button", { name: "Все сезоны" })).toBeVisible();
  });

  test("маркет загружается и показывает поиск и действия", async ({ page }) => {
    const response = await page.goto("/market");
    expect(response?.status()).toBe(200);

    await expect(page.getByRole("heading", { level: 1, name: "Маркет" })).toBeVisible();
    await expect(page.getByPlaceholder("Поиск по предмету")).toBeVisible();
    await expect(page.getByRole("button", { name: "Найти" })).toBeVisible();
    await expect(page.getByRole("link", { name: "Продать предмет" })).toHaveAttribute(
      "href",
      "/market/sell"
    );
    await expect(page.getByRole("link", { name: "Мои лоты" })).toHaveAttribute(
      "href",
      "/market/my"
    );
  });
});
