import path from "node:path";
import { captureBoth, captureViewport, gotoAndSettle } from "../lib/device.mjs";
import { collectAndWrite } from "../lib/inspect.mjs";

const MAIN = "main";
const CATALOG = `${MAIN} > div.flex.flex-col.gap-6`;
const GRID = `${CATALOG} > div.grid.grid-cols-1.gap-4`;
const CARD1 = `${GRID} > article:nth-child(1)`;

const BLOCKS = [
  { key: "header", selector: "header.mc-site-header", children: true },
  { key: "shop-main", selector: MAIN, children: true },
  { key: "title-block", selector: `${MAIN} > div.mb-6`, nth: 0 },
  { key: "title", selector: `${MAIN} h1` },
  { key: "subtitle", selector: `${MAIN} h1 + p` },
  { key: "daily-wheel-wrap", selector: `${MAIN} > div.mb-6`, nth: 1 },
  { key: "daily-wheel", selector: `${MAIN} > div.mb-6 > section.mc-panel`, children: true, fields: true },
  { key: "daily-wheel-head", selector: `${MAIN} > div.mb-6 > section.mc-panel .mc-head` },

  { key: "catalog", selector: CATALOG, children: true },
  { key: "balance-row", selector: `${CATALOG} > div.flex.flex-wrap.items-center` },
  { key: "balance-panel", selector: `${CATALOG} .mc-panel-flat` },
  { key: "balance-label", selector: `${CATALOG} .mc-panel-flat > span:first-child` },
  { key: "balance-value", selector: `${CATALOG} .mc-panel-flat .font-mono` },
  { key: "categories", selector: `${CATALOG} .no-scrollbar` },
  { key: "category-all", selector: `${CATALOG} .no-scrollbar button:nth-child(1)` },
  { key: "category-cosmetic", selector: `${CATALOG} .no-scrollbar button:nth-child(2)` },
  { key: "category-custom", selector: `${CATALOG} .no-scrollbar button:nth-child(3)` },
  { key: "category-service", selector: `${CATALOG} .no-scrollbar button:nth-child(4)` },

  { key: "product-grid", selector: GRID, children: true },
  { key: "card-1", selector: CARD1, children: true, fields: true },
  { key: "card-1-title", selector: `${CARD1} h2` },
  { key: "card-1-desc", selector: `${CARD1} h2 + p` },
  { key: "card-1-icon", selector: `${CARD1} .mc-inset` },
  { key: "card-1-price", selector: `${CARD1} .font-mono` },
  { key: "card-1-buy", selector: `${CARD1} button.mc-btn-primary` },
  { key: "card-2", selector: `${GRID} > article:nth-child(2)`, children: true },
  { key: "card-3", selector: `${GRID} > article:nth-child(3)`, children: true },
  { key: "card-4", selector: `${GRID} > article:nth-child(4)`, children: true },

  { key: "purchases", selector: `${CATALOG} > section.mc-panel`, children: true },
  { key: "purchases-head", selector: `${CATALOG} > section.mc-panel > .mc-head` },
  { key: "purchases-empty", selector: `${CATALOG} > section.mc-panel > div.p-6` },

  { key: "services", selector: `${MAIN} > section.mt-8`, children: true },
  { key: "services-title", selector: `${MAIN} > section.mt-8 h2` },
  { key: "service-grid", selector: `${MAIN} > section.mt-8 .grid` },
  { key: "service-1", selector: `${MAIN} > section.mt-8 .grid > div:nth-child(1)`, children: true },
];

export default {
  name: "shop",
  route: "/shop",
  requiresAuth: true,
  states: ["user"],
  primary: "user",
  async run({ page, outDir }) {
    await gotoAndSettle(page, "/shop", { waitFor: "main h1" });
    await page.waitForTimeout(900);
    const screenshots = await captureBoth(page, outDir, "default");
    const metricsFile = path.join(outDir, "metrics.json");
    const metrics = await collectAndWrite(page, BLOCKS, metricsFile);

    // Дополнительно: каталог и сервисы в кадре.
    await page.evaluate(() => {
      const grid = document.querySelector("main > div.flex.flex-col.gap-6 > div.grid");
      if (grid) window.scrollTo(0, grid.getBoundingClientRect().top + window.scrollY - 96);
    });
    await page.waitForTimeout(200);
    screenshots.catalog = await captureViewport(page, outDir, "catalog");

    await page.evaluate(() => {
      const services = document.querySelector("main > section.mt-8");
      if (services) window.scrollTo(0, services.getBoundingClientRect().top + window.scrollY - 96);
    });
    await page.waitForTimeout(200);
    screenshots.services = await captureViewport(page, outDir, "services");

    return { route: "/shop", screenshots, metricsFile, blocks: metrics.blocks.length };
  },
};
