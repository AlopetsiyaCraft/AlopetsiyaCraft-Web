import path from "node:path";
import { captureBoth, gotoAndSettle } from "../lib/device.mjs";
import { collectAndWrite } from "../lib/inspect.mjs";

const MAIN = "main";
const CONVERTER = `${MAIN} .mc-panel.overflow-hidden`;

const BLOCKS = [
  { key: "header", selector: "header.mc-site-header", children: true },
  { key: "wallet-main", selector: MAIN, children: true },
  { key: "title-block", selector: `${MAIN} > div.flex.flex-wrap` },
  { key: "title", selector: `${MAIN} h1` },
  { key: "subtitle", selector: `${MAIN} > div.flex.flex-wrap p` },
  { key: "wallet-body", selector: `${MAIN} > div.flex.flex-col.gap-6` },

  { key: "balances", selector: `${MAIN} .grid.grid-cols-1`, children: true },
  { key: "bld-card", selector: `${MAIN} .grid.grid-cols-1 > .mc-panel`, nth: 0, children: true },
  { key: "bld-label", selector: `${MAIN} .grid.grid-cols-1 > .mc-panel`, nth: 0 },
  { key: "bld-value", selector: `${MAIN} .grid.grid-cols-1 > .mc-panel:nth-child(1) .font-mono` },
  { key: "bld-note", selector: `${MAIN} .grid.grid-cols-1 > .mc-panel:nth-child(1) p` },
  { key: "chips-card", selector: `${MAIN} .grid.grid-cols-1 > .mc-panel`, nth: 1, children: true },
  { key: "chips-value", selector: `${MAIN} .grid.grid-cols-1 > .mc-panel:nth-child(2) .font-mono` },
  { key: "chips-note", selector: `${MAIN} .grid.grid-cols-1 > .mc-panel:nth-child(2) p` },

  { key: "converter", selector: CONVERTER, children: true },
  { key: "converter-head", selector: `${CONVERTER} > .mc-head` },
  { key: "converter-body", selector: `${CONVERTER} > .p-5`, fields: true },
  { key: "converter-rule", selector: `${CONVERTER} > .p-5 > p` },
  { key: "direction-row", selector: `${CONVERTER} .mb-4.flex.gap-2`, children: true },
  { key: "direction-bld", selector: `${CONVERTER} .mb-4.flex.gap-2 > button:nth-child(1)` },
  { key: "direction-chips", selector: `${CONVERTER} .mb-4.flex.gap-2 > button:nth-child(2)` },
  { key: "amount-input", selector: `${CONVERTER} input[type="number"]` },
  { key: "exchange", selector: `${CONVERTER} button.mc-btn-primary` },

  { key: "history", selector: `${MAIN} > section.mc-panel`, children: true },
  { key: "history-head", selector: `${MAIN} > section.mc-panel > .mc-head` },
  { key: "history-empty", selector: `${MAIN} > section.mc-panel > div.p-6` },
];

export default {
  name: "wallet",
  route: "/wallet",
  requiresAuth: true,
  states: ["user"],
  primary: "user",
  async run({ page, outDir }) {
    await gotoAndSettle(page, "/wallet", { waitFor: "main h1" });
    const screenshots = await captureBoth(page, outDir, "default");
    const metricsFile = path.join(outDir, "metrics.json");
    const metrics = await collectAndWrite(page, BLOCKS, metricsFile);
    return { route: "/wallet", screenshots, metricsFile, blocks: metrics.blocks.length };
  },
};
