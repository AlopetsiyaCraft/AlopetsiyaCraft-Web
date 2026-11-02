import path from "node:path";
import { captureBoth, gotoAndSettle } from "../lib/device.mjs";
import { collectAndWrite } from "../lib/inspect.mjs";

const COMMON = [
  { key: "header", selector: "header.mc-site-header", children: true },
  { key: "main", selector: "main", children: true },
];

const MARKET_BLOCKS = [
  ...COMMON,
  { key: "title-block", selector: "main > div.mb-5.flex.flex-wrap" },
  { key: "title", selector: "main h1" },
  { key: "subtitle", selector: "main h1 + p" },
  { key: "actions", selector: "main > div.mb-5 > div.flex.flex-wrap.items-center" },
  { key: "balance", selector: "main .mc-chip.font-mono" },
  { key: "my-lots-link", selector: 'main a[href="/market/my"]' },
  { key: "sell-link", selector: 'main a[href="/market/sell"]' },
  { key: "stats-grid", selector: "main > div.mb-4.grid.grid-cols-2", children: true },
  { key: "stat-1", selector: "main > div.mb-4.grid.grid-cols-2 > .mc-panel", nth: 0, children: true },
  { key: "stat-2", selector: "main > div.mb-4.grid.grid-cols-2 > .mc-panel", nth: 1 },
  { key: "stat-3", selector: "main > div.mb-4.grid.grid-cols-2 > .mc-panel", nth: 2 },
  { key: "stat-4", selector: "main > div.mb-4.grid.grid-cols-2 > .mc-panel", nth: 3 },
  { key: "search-row", selector: "main > div.mb-4.flex.flex-wrap" },
  { key: "search-form", selector: "main form" },
  { key: "search-input", selector: "main form input" },
  { key: "sort-buttons", selector: "main form + div.flex.gap-1", children: true },
  { key: "sort-1", selector: "main form + div.flex.gap-1 > a:nth-child(1)" },
  { key: "sort-2", selector: "main form + div.flex.gap-1 > a:nth-child(2)" },
  { key: "sort-3", selector: "main form + div.flex.gap-1 > a:nth-child(3)" },
  { key: "empty", selector: "main .mc-inset.p-8" },
  { key: "sales", selector: "main section.mc-panel", children: true },
  { key: "sales-head", selector: "main section.mc-panel > .mc-head" },
  { key: "sales-list", selector: "main section.mc-panel ul", children: true },
  { key: "sale-1", selector: "main section.mc-panel ul > li:nth-child(1)", children: true },
  { key: "footnote", selector: "main > p.mt-4" },
];

const DETAIL_BLOCKS = [
  ...COMMON,
  { key: "back", selector: 'main a[href="/market"]' },
  { key: "item-header", selector: "main > div.mb-4.flex.flex-wrap" },
  { key: "item-icon", selector: "main > div.mb-4.flex.flex-wrap .mc-inset" },
  { key: "item-title", selector: "main h1" },
  { key: "item-key", selector: "main h1 + p" },
  { key: "item-note", selector: "main h1 + p + p" },
  { key: "detail-actions", selector: "main > div.mb-4 > div.flex.flex-wrap.items-center" },
  { key: "detail-balance", selector: "main .mc-chip.font-mono" },
  { key: "sell-this", selector: 'main a[href^="/market/sell"]' },
  { key: "detail-stats", selector: "main > div.mb-4.grid.grid-cols-2", children: true },
  { key: "detail-stat-1", selector: "main > div.mb-4.grid.grid-cols-2 > .mc-panel", nth: 0, children: true },
  { key: "detail-stat-2", selector: "main > div.mb-4.grid.grid-cols-2 > .mc-panel", nth: 1 },
  { key: "detail-stat-3", selector: "main > div.mb-4.grid.grid-cols-2 > .mc-panel", nth: 2 },
  { key: "detail-stat-4", selector: "main > div.mb-4.grid.grid-cols-2 > .mc-panel", nth: 3 },
  { key: "detail-content", selector: "main > div.grid.grid-cols-1.gap-4", children: true },
  { key: "chart", selector: "main > div.grid.grid-cols-1.gap-4 section.mc-panel", nth: 0, children: true },
  { key: "chart-head", selector: "main > div.grid.grid-cols-1.gap-4 section.mc-panel", nth: 0 },
  { key: "listings", selector: "main > div.grid.grid-cols-1.gap-4 section.mc-panel", nth: 1, children: true },
  { key: "listings-head", selector: "main > div.grid.grid-cols-1.gap-4 section.mc-panel", nth: 1 },
  { key: "listings-empty", selector: "main > div.grid.grid-cols-1.gap-4 section.mc-panel:nth-of-type(2) .p-6" },
  { key: "sales-history", selector: "main > div.grid.grid-cols-1.gap-4 section.mc-panel", nth: 2, children: true },
  { key: "sales-history-head", selector: "main > div.grid.grid-cols-1.gap-4 section.mc-panel", nth: 2 },
  { key: "sales-history-list", selector: "main > div.grid.grid-cols-1.gap-4 section.mc-panel", nth: 2 },
  { key: "orders", selector: "main > div.grid.grid-cols-1.gap-4 > div:nth-child(2) section", nth: 0, children: true, fields: true },
  { key: "orders-head", selector: "main > div.grid.grid-cols-1.gap-4 > div:nth-child(2) section", nth: 0 },
  { key: "order-input", selector: 'main input[type="number"]' },
  { key: "order-submit", selector: "main > div.grid.grid-cols-1.gap-4 > div:nth-child(2) button.mc-btn-primary" },
  { key: "how-it-works", selector: "main > div.grid.grid-cols-1.gap-4 > div:nth-child(2) section.mc-panel.p-3" },
];

const MY_BLOCKS = [
  ...COMMON,
  { key: "title-block", selector: "main > div.mb-5.flex.flex-wrap" },
  { key: "title", selector: "main h1" },
  { key: "subtitle", selector: "main h1 + p" },
  { key: "actions", selector: "main > div.mb-5 > div.flex.flex-wrap.items-center" },
  { key: "balance", selector: "main .mc-chip.font-mono" },
  { key: "sell-link", selector: 'main a[href="/market/sell"]' },
  { key: "back", selector: 'main a[href="/market"]' },
  { key: "stats-grid", selector: "main > div.mb-4.grid.grid-cols-2", children: true },
  { key: "stat-1", selector: "main > div.mb-4.grid.grid-cols-2 > .mc-panel", nth: 0, children: true },
  { key: "stat-2", selector: "main > div.mb-4.grid.grid-cols-2 > .mc-panel", nth: 1 },
  { key: "stat-3", selector: "main > div.mb-4.grid.grid-cols-2 > .mc-panel", nth: 2 },
  { key: "stat-4", selector: "main > div.mb-4.grid.grid-cols-2 > .mc-panel", nth: 3 },
  { key: "my-lots", selector: "main section.mc-panel", nth: 0, children: true },
  { key: "my-orders", selector: "main section.mc-panel", nth: 1, children: true },
  { key: "my-history", selector: "main section.mc-panel", nth: 2, children: true },
];

const SELL_BLOCKS = [
  ...COMMON,
  { key: "title-block", selector: "main > div.mb-5.flex.flex-wrap" },
  { key: "title", selector: "main h1" },
  { key: "subtitle", selector: "main h1 + p" },
  { key: "actions", selector: "main > div.mb-5 > div.flex.items-center" },
  { key: "my-lots", selector: 'main a[href="/market/my"]' },
  { key: "back", selector: 'main a[href="/market"]' },
  { key: "empty", selector: "main .mc-inset.p-8", children: true },
];

const ROUTES = {
  user: "/market",
  detail: "/market/charta%3Ajungle_game_chair",
  my: "/market/my",
  sell: "/market/sell",
};

const STATE_BLOCKS = {
  user: MARKET_BLOCKS,
  detail: DETAIL_BLOCKS,
  my: MY_BLOCKS,
  sell: SELL_BLOCKS,
};

export default {
  name: "market",
  route: ROUTES.user,
  requiresAuth: true,
  states: ["user", "detail", "my", "sell"],
  primary: "user",
  async run({ page, outDir, state }) {
    const route = ROUTES[state];
    await gotoAndSettle(page, route, { waitFor: "main h1" });
    await page.waitForTimeout(400);
    const suffix = state === "user" ? "default" : state;
    const screenshots = await captureBoth(page, outDir, suffix);
    const metricsFile = path.join(outDir, state === "user" ? "metrics.json" : `metrics-${state}.json`);
    const metrics = await collectAndWrite(page, STATE_BLOCKS[state], metricsFile);
    return { route, screenshots, metricsFile, blocks: metrics.blocks.length };
  },
};
