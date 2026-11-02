import path from "node:path";
import { captureBoth, gotoAndSettle } from "../lib/device.mjs";
import { collectAndWrite } from "../lib/inspect.mjs";
import { BOTTOM_NAV_BLOCKS, PROFILE_HEADER_BLOCKS } from "./profile-shared.mjs";

const GRID = "main > div:last-child > div > div.grid";

const BLOCKS = [
  { key: "header", selector: "header.mc-site-header", children: true },
  { key: "header-actions", selector: "header .mx-auto > div.flex.items-center.gap-2" },
  ...PROFILE_HEADER_BLOCKS,
  { key: "desktop-tabs", selector: "main > nav.mc-panel-flat" },
  ...BOTTOM_NAV_BLOCKS,

  { key: "overview-content", selector: "main > div:last-child", children: true },
  { key: "overview-grid", selector: GRID, children: true },

  { key: "block-1", selector: `${GRID} > div:nth-child(1)`, children: true },
  { key: "block-1-panel", selector: `${GRID} > div:nth-child(1) section.mc-panel` },
  { key: "block-1-head", selector: `${GRID} > div:nth-child(1) .mc-head` },
  { key: "block-1-body", selector: `${GRID} > div:nth-child(1) .mc-head + div` },

  { key: "block-2", selector: `${GRID} > div:nth-child(2)`, children: true },
  { key: "block-2-panel", selector: `${GRID} > div:nth-child(2) section.mc-panel` },
  { key: "block-2-head", selector: `${GRID} > div:nth-child(2) .mc-head` },
  { key: "block-2-body", selector: `${GRID} > div:nth-child(2) .mc-head + div` },

  { key: "block-3", selector: `${GRID} > div:nth-child(3)`, children: true },
  { key: "block-3-panel", selector: `${GRID} > div:nth-child(3) section.mc-panel` },
  { key: "block-3-head", selector: `${GRID} > div:nth-child(3) .mc-head` },
  { key: "block-3-body", selector: `${GRID} > div:nth-child(3) .mc-head + div` },

  { key: "block-4", selector: `${GRID} > div:nth-child(4)`, children: true },
  { key: "block-4-panel", selector: `${GRID} > div:nth-child(4) section.mc-panel` },
  { key: "block-4-head", selector: `${GRID} > div:nth-child(4) .mc-head` },
  { key: "block-4-body", selector: `${GRID} > div:nth-child(4) .mc-head + div` },

  { key: "block-5", selector: `${GRID} > div:nth-child(5)`, children: true },
  { key: "block-5-panel", selector: `${GRID} > div:nth-child(5) section.mc-panel` },
  { key: "block-5-head", selector: `${GRID} > div:nth-child(5) .mc-head` },
  { key: "block-5-body", selector: `${GRID} > div:nth-child(5) .mc-head + div` },

  { key: "block-6", selector: `${GRID} > div:nth-child(6)`, children: true },
  { key: "block-6-panel", selector: `${GRID} > div:nth-child(6) section.mc-panel` },
  { key: "block-6-head", selector: `${GRID} > div:nth-child(6) .mc-head` },
  { key: "block-6-body", selector: `${GRID} > div:nth-child(6) .mc-head + div` },

  { key: "block-7", selector: `${GRID} > div:nth-child(7)`, children: true },
  { key: "block-7-panel", selector: `${GRID} > div:nth-child(7) section.mc-panel` },
  { key: "block-7-head", selector: `${GRID} > div:nth-child(7) .mc-head` },
  { key: "block-7-body", selector: `${GRID} > div:nth-child(7) .mc-head + div` },

  { key: "block-8", selector: `${GRID} > div:nth-child(8)`, children: true },
  { key: "block-8-panel", selector: `${GRID} > div:nth-child(8) section.mc-panel` },
  { key: "block-8-head", selector: `${GRID} > div:nth-child(8) .mc-head` },
  { key: "block-8-body", selector: `${GRID} > div:nth-child(8) .mc-head + div` },
];

const ROUTES = {
  user: "/profile/AlexMilash",
  self: "/profile/e2e_runner",
};

export default {
  name: "profile-overview",
  route: ROUTES.user,
  requiresAuth: true,
  states: ["user", "self"],
  primary: "user",
  async run({ page, outDir, state }) {
    const route = ROUTES[state];
    await gotoAndSettle(page, route, { waitFor: "main h1" });
    const suffix = state === "user" ? "default" : state;
    const screenshots = await captureBoth(page, outDir, suffix);
    const metricsFile = path.join(outDir, state === "user" ? "metrics.json" : `metrics-${state}.json`);
    const metrics = await collectAndWrite(page, BLOCKS, metricsFile);
    return { route, screenshots, metricsFile, blocks: metrics.blocks.length };
  },
};
