import { test, expect } from "@playwright/test";

/**
 * /stats — лидерборд игроков одной широкой таблицей (min-width: 900px).
 * Ключевое поведение: таблица скроллится внутри своего контейнера, а колонка
 * «Игрок» остаётся приклеенной к левому краю.
 */
test.describe("Статистика", () => {
  test("показывает таблицу рейтинга и закреплённую колонку игрока", async ({ page }) => {
    // 800px уже уже таблицы (900px) — появляется горизонтальный скролл.
    await page.setViewportSize({ width: 800, height: 900 });

    const response = await page.goto("/stats");
    expect(response?.status()).toBe(200);

    await expect(page.getByRole("heading", { level: 1, name: "Статистика" })).toBeVisible();

    const region = page.getByRole("region", { name: "Таблица рейтинга игроков" });
    const table = region.getByRole("table");
    await expect(table).toBeVisible();
    await expect(table.locator("tbody tr").first()).toBeVisible();

    const playerHeader = table.getByRole("columnheader", { name: "Игрок", exact: true });
    await expect(playerHeader).toBeVisible();
    await expect(playerHeader).toHaveCSS("position", "sticky");

    const regionBox = await region.boundingBox();
    expect(regionBox).not.toBeNull();

    // Прокручиваем вправо: колонка «Игрок» прилипает к левому краю контейнера
    // (перекрывая уехавшую колонку «#») и дальше не двигается.
    const scrollLeft = await region.evaluate((el) => {
      el.scrollLeft = 300;
      return el.scrollLeft;
    });
    expect(scrollLeft).toBeGreaterThan(0);

    const pinned = await playerHeader.boundingBox();
    expect(pinned).not.toBeNull();
    expect(Math.abs((pinned?.x ?? 0) - (regionBox?.x ?? 0))).toBeLessThan(2);

    await region.evaluate((el) => {
      el.scrollLeft = el.scrollWidth;
    });

    await expect
      .poll(async () => {
        const box = await playerHeader.boundingBox();
        return Math.abs((box?.x ?? Number.NEGATIVE_INFINITY) - (pinned?.x ?? 0));
      })
      .toBeLessThan(1);
  });

  test("на ширине 375px страница не переполняется по горизонтали", async ({ page }) => {
    await page.setViewportSize({ width: 375, height: 812 });

    const response = await page.goto("/stats");
    expect(response?.status()).toBe(200);
    await expect(page.getByRole("heading", { level: 1, name: "Статистика" })).toBeVisible();

    const metrics = await page.evaluate(() => ({
      docScrollWidth: document.documentElement.scrollWidth,
      bodyScrollWidth: document.body.scrollWidth,
      clientWidth: document.documentElement.clientWidth,
    }));

    // +1 — допуск на субпиксельное округление.
    expect(metrics.docScrollWidth).toBeLessThanOrEqual(metrics.clientWidth + 1);
    expect(metrics.bodyScrollWidth).toBeLessThanOrEqual(metrics.clientWidth + 1);

    // Широкая таблица живёт в собственном скролл-контейнере, а не растягивает страницу.
    const region = page.getByRole("region", { name: "Таблица рейтинга игроков" });
    const sizes = await region.evaluate((el) => ({
      scrollWidth: el.scrollWidth,
      clientWidth: el.clientWidth,
    }));
    expect(sizes.scrollWidth).toBeGreaterThan(sizes.clientWidth);
  });
});
