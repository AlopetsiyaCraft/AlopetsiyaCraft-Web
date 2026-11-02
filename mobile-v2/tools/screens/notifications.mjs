import path from "node:path";
import { captureBoth, gotoAndSettle, openNotifications } from "../lib/device.mjs";
import { collectAndWrite } from "../lib/inspect.mjs";

const PANEL = "header .mc-panel.absolute";

const BLOCKS = [
  { key: "header", selector: "header.mc-site-header", children: true },
  { key: "bell", selector: 'header button[aria-label="Уведомления"]' },
  { key: "badge", selector: 'header button[aria-label="Уведомления"] > span' },
  { key: "panel", selector: PANEL, children: true },
  { key: "panel-head", selector: `${PANEL} > .mc-head` },
  { key: "panel-title", selector: `${PANEL} > .mc-head` },
  { key: "mark-all", selector: `${PANEL} .mc-head button` },
  { key: "panel-scroll", selector: `${PANEL} .max-h-80` },
  { key: "empty", selector: `${PANEL} .p-4.text-center` },
  { key: "loading", selector: `${PANEL} .p-4.text-center` },
  { key: "item-list", selector: `${PANEL} ul` },
  { key: "item-1", selector: `${PANEL} ul > li:nth-child(1)`, children: true },
  { key: "item-1-body", selector: `${PANEL} ul > li:nth-child(1) > div` },
  { key: "item-1-dot", selector: `${PANEL} ul > li:nth-child(1) span[aria-hidden]` },
];

export default {
  name: "notifications",
  route: "/ (bell panel)",
  requiresAuth: true,
  states: ["user"],
  primary: "user",
  async run({ page, outDir }) {
    await gotoAndSettle(page, "/", { waitFor: "main h1" });
    // Уведомления подгружаются клиентом после открытия.
    await openNotifications(page);
    await page.waitForTimeout(900);
    const screenshots = await captureBoth(page, outDir, "default");
    // captureBoth сбрасывает scroll, но панель fixed/absolute в шапке остаётся открытой.
    const metricsFile = path.join(outDir, "metrics.json");
    const metrics = await collectAndWrite(page, BLOCKS, metricsFile);
    return { route: "/ (bell panel open)", screenshots, metricsFile, blocks: metrics.blocks.length };
  },
};
