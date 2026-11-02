import path from "node:path";
import { captureBoth, gotoAndSettle, preloadLazyContent } from "../lib/device.mjs";
import { collectAndWrite } from "../lib/inspect.mjs";

const BLOCKS = [
  { key: "header", selector: "header.mc-site-header", children: true },
  { key: "header-grass", selector: "header .mc-grass-line" },
  { key: "header-bar", selector: "header > div.border-b-2" },
  { key: "header-actions", selector: "header .mx-auto > div.flex.items-center.gap-2" },
  { key: "notifications", selector: "header button.mc-panel-flat.relative" },
  { key: "user-chip", selector: 'header button[aria-haspopup="menu"]' },

  { key: "main", selector: "main", children: true },
  { key: "title-block", selector: "main > div.flex.flex-wrap" },
  { key: "title", selector: "main h1" },

  { key: "feed", selector: "main > div.flex.flex-col.gap-4", children: true },
  { key: "season-tabs", selector: "main .mc-panel-flat.no-scrollbar", fields: true },
  { key: "tab-all", selector: "main .mc-panel-flat.no-scrollbar button:nth-child(1)" },
  { key: "tab-season-4", selector: "main .mc-panel-flat.no-scrollbar button:nth-child(2)" },
  { key: "tab-season-3", selector: "main .mc-panel-flat.no-scrollbar button:nth-child(3)" },
  { key: "tab-season-2", selector: "main .mc-panel-flat.no-scrollbar button:nth-child(4)" },
  { key: "tab-season-1", selector: "main .mc-panel-flat.no-scrollbar button:nth-child(5)" },

  { key: "grid", selector: "main .grid.grid-cols-1.gap-4", children: true },
  { key: "card-1", selector: "main .grid.grid-cols-1.gap-4 > button:nth-child(1)", children: true, images: true },
  { key: "card-1-inner", selector: "main .grid.grid-cols-1.gap-4 > button:nth-child(1) > span" },
  { key: "card-1-img", selector: "main .grid.grid-cols-1.gap-4 > button:nth-child(1) img" },
  { key: "card-2", selector: "main .grid.grid-cols-1.gap-4 > button:nth-child(2)", images: true },
  { key: "card-3", selector: "main .grid.grid-cols-1.gap-4 > button:nth-child(3)" },
  { key: "card-4", selector: "main .grid.grid-cols-1.gap-4 > button:nth-child(4)" },
  { key: "card-5", selector: "main .grid.grid-cols-1.gap-4 > button:nth-child(5)" },
  { key: "card-6", selector: "main .grid.grid-cols-1.gap-4 > button:nth-child(6)" },
  { key: "card-7", selector: "main .grid.grid-cols-1.gap-4 > button:nth-child(7)" },
];

export default {
  name: "gallery",
  route: "/gallery",
  requiresAuth: true,
  states: ["user"],
  primary: "user",
  async run({ page, outDir }) {
    await gotoAndSettle(page, "/gallery", { waitFor: "main h1" });
    // Догружаем все 7 карточек и их миниатюры.
    await preloadLazyContent(page);
    await page.evaluate(() => window.scrollTo(0, 0));
    const screenshots = await captureBoth(page, outDir, "default");
    const metricsFile = path.join(outDir, "metrics.json");
    const metrics = await collectAndWrite(page, BLOCKS, metricsFile);

    // Дополнительное состояние: фильтр «Сезон 3».
    await page.getByRole("button", { name: "Сезон 3", exact: true }).click();
    await page.waitForFunction(() => !document.querySelector('main [aria-busy="true"]'), null, {
      timeout: 20_000,
    });
    await page.waitForTimeout(600);
    await preloadLazyContent(page);
    await page.evaluate(() => window.scrollTo(0, 0));
    screenshots.season3 = await captureBoth(page, outDir, "season-3");
    const metricsSeason3File = path.join(outDir, "metrics-season-3.json");
    const metricsSeason3 = await collectAndWrite(page, BLOCKS, metricsSeason3File);

    return {
      screenshots,
      metricsFile,
      blocks: metrics.blocks.length,
      metricsSeason3File,
      season3Blocks: metricsSeason3.blocks.length,
    };
  },
};
