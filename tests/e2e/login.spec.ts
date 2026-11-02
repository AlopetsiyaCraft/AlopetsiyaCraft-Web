import { test, expect } from "@playwright/test";

/**
 * Вход. Канонический адрес формы — /auth/login (пути /login на сайте нет).
 * Тест анонимный: перед ним нет storageState.
 */
test.describe("Вход", () => {
  test("страница входа показывает форму с полями и ссылкой на регистрацию", async ({ page }) => {
    const response = await page.goto("/auth/login");
    expect(response?.status()).toBe(200);

    await expect(page).toHaveTitle(/Вход/);
    await expect(page.getByText("Вход в аккаунт")).toBeVisible();

    const form = page.locator("form").first();
    await expect(form).toBeVisible();
    await expect(form.getByLabel("Никнейм Minecraft")).toBeVisible();
    await expect(form.getByLabel("Пароль")).toBeVisible();
    await expect(form.getByRole("button", { name: "Войти" })).toBeEnabled();

    await expect(page.getByRole("link", { name: "Зарегистрироваться" })).toHaveAttribute(
      "href",
      "/auth/register"
    );
    await expect(page.getByRole("link", { name: "← На главную" })).toHaveAttribute("href", "/");
  });
});
