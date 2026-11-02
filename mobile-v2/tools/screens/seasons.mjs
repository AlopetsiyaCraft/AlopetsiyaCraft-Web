import path from "node:path";
import { captureBoth, gotoAndSettle } from "../lib/device.mjs";
import { collectAndWrite } from "../lib/inspect.mjs";

const COMMON = [
  { key: "header", selector: "header.mc-site-header", children: true },
  { key: "main", selector: "main", children: true },
];

const LIST_BLOCKS = [
  ...COMMON,
  { key: "title-row", selector: "main > div.mb-6" },
  { key: "title", selector: "main h1" },
  { key: "total-chip", selector: "main .mc-chip" },
  { key: "season-grid", selector: "main .grid.grid-cols-1", children: true },
  { key: "season-4", selector: "main .grid.grid-cols-1 > a:nth-child(1)", children: true },
  { key: "season-4-strip", selector: "main .grid.grid-cols-1 > a:nth-child(1) > div:first-child" },
  { key: "season-4-eyebrow", selector: "main .grid.grid-cols-1 > a:nth-child(1) .font-mono" },
  { key: "season-4-name", selector: "main .grid.grid-cols-1 > a:nth-child(1) h2" },
  { key: "season-4-chip", selector: "main .grid.grid-cols-1 > a:nth-child(1) .mc-chip" },
  { key: "season-3", selector: "main .grid.grid-cols-1 > a:nth-child(2)" },
  { key: "season-2", selector: "main .grid.grid-cols-1 > a:nth-child(3)" },
  { key: "season-1", selector: "main .grid.grid-cols-1 > a:nth-child(4)" },
];

const SEASON_BLOCKS = [
  ...COMMON,
  { key: "season-header", selector: "main > div.mb-8", children: true },
  { key: "season-eyebrow", selector: "main > div.mb-8 > div" },
  { key: "season-title", selector: "main > div.mb-8 h1" },
  { key: "season-tabs", selector: "main > nav.mc-panel-flat", children: true },
  { key: "tab-results", selector: 'main > nav.mc-panel-flat a[href$="/results"]' },
  { key: "tab-map", selector: 'main > nav.mc-panel-flat a[href$="/map"]' },
  { key: "tab-screenshots", selector: 'main > nav.mc-panel-flat a[href$="/screenshots"]' },
  { key: "tab-chat", selector: 'main > nav.mc-panel-flat a[href$="/chat"]' },
  { key: "tab-build", selector: 'main > nav.mc-panel-flat a[href$="/build"]' },
];

const MAP_BLOCKS = [
  ...SEASON_BLOCKS,
  { key: "map-panel", selector: "main > section.mb-6", children: true },
  { key: "map-panel-card", selector: "main > section.mb-6 .mc-panel" },
  { key: "map-head", selector: "main > section.mb-6 .mc-head" },
  { key: "map-placeholder", selector: "main > section.mb-6 .mc-inset" },
];

const RESULTS_BLOCKS = [
  ...SEASON_BLOCKS,
  { key: "results-content", selector: "main > div.flex.flex-col.gap-5", children: true },
  { key: "results-title", selector: "main > div.flex.flex-col.gap-5 h2" },
  { key: "timeline", selector: "main > div.flex.flex-col.gap-5 section.mc-panel", nth: 0, children: true },
  { key: "timeline-head", selector: "main > div.flex.flex-col.gap-5 section.mc-panel", nth: 0 },
  { key: "timeline-empty", selector: "main > div.flex.flex-col.gap-5 section.mc-panel", nth: 0 },
  { key: "rewards", selector: "main > div.flex.flex-col.gap-5 section.mc-panel", nth: 1, children: true },
  { key: "rewards-head", selector: "main > div.flex.flex-col.gap-5 section.mc-panel", nth: 1 },
  { key: "winners", selector: "main > div.flex.flex-col.gap-5 section.mc-panel", nth: 2, children: true },
  { key: "winners-head", selector: "main > div.flex.flex-col.gap-5 section.mc-panel", nth: 2 },
  { key: "winners-empty", selector: "main > div.flex.flex-col.gap-5 section.mc-panel", nth: 2 },
];

const SHOTS_BLOCKS = [
  ...SEASON_BLOCKS,
  { key: "shots-content", selector: "main > div.py-8", children: true },
  { key: "shots-feed", selector: "main > div.py-8 > div" },
  { key: "shots-grid", selector: "main > div.py-8 .grid.grid-cols-1", children: true },
  { key: "shot-1", selector: "main > div.py-8 .grid.grid-cols-1 > button:nth-child(1)", children: true, images: true },
];

const BUILD_BLOCKS = [
  ...SEASON_BLOCKS,
  { key: "build-content", selector: "main > div.py-8", children: true },
  { key: "build-panel", selector: "main > div.py-8 .mc-panel", children: true },
  { key: "build-icon", selector: "main > div.py-8 .mc-panel .text-6xl" },
  { key: "build-title", selector: "main > div.py-8 .mc-panel h3" },
  { key: "build-desc", selector: "main > div.py-8 .mc-panel h3 + p" },
  { key: "build-missing", selector: "main > div.py-8 .mc-panel .mc-inset" },
  { key: "build-instructions", selector: "main > div.py-8 .mc-panel ol" },
];

const ROUTES = {
  list: "/seasons",
  map: "/seasons/1",
  results: "/seasons/1/results",
  screenshots: "/seasons/1/screenshots",
  build: "/seasons/1/build",
};

const STATE_BLOCKS = {
  list: LIST_BLOCKS,
  map: MAP_BLOCKS,
  results: RESULTS_BLOCKS,
  screenshots: SHOTS_BLOCKS,
  build: BUILD_BLOCKS,
};

export default {
  name: "seasons",
  route: "/seasons",
  requiresAuth: false,
  states: ["list", "map", "results", "screenshots", "build"],
  primary: "list",
  async run({ page, outDir, state }) {
    await gotoAndSettle(page, ROUTES[state], { waitFor: "main h1" });
    // /seasons/1 редиректит на /seasons/1/map — фиксируем фактический URL.
    const finalUrl = new URL(page.url()).pathname;
    const suffix = state === "list" ? "default" : state;
    const screenshots = await captureBoth(page, outDir, suffix);
    const metricsFile = path.join(outDir, state === "list" ? "metrics.json" : `metrics-${state}.json`);
    const metrics = await collectAndWrite(page, STATE_BLOCKS[state], metricsFile);
    return {
      route: finalUrl,
      screenshots,
      metricsFile,
      blocks: metrics.blocks.length,
    };
  },
};
