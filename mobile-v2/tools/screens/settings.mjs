import path from "node:path";
import { captureBoth, gotoAndSettle } from "../lib/device.mjs";
import { collectAndWrite } from "../lib/inspect.mjs";

const ROOT = "div.max-w-4xl";

const BLOCKS = [
  { key: "header", selector: "header.mc-site-header", children: true },
  { key: "settings-root", selector: ROOT },
  { key: "back-link", selector: `${ROOT} a[href="/profile"]` },
  { key: "settings-title", selector: `${ROOT} h1` },
  { key: "admin-link", selector: `${ROOT} a[href="/admin"]` },

  { key: "settings-cards", selector: `${ROOT} .space-y-6`, children: true },
  { key: "nickname-card", selector: `${ROOT} .space-y-6 > .mc-panel`, nth: 0, children: true, fields: true },
  { key: "nickname-head", selector: `${ROOT} .space-y-6 > .mc-panel:nth-child(1) > .mc-head` },
  { key: "nickname-input", selector: `${ROOT} .space-y-6 > .mc-panel:nth-child(1) input` },
  { key: "nickname-submit", selector: `${ROOT} .space-y-6 > .mc-panel:nth-child(1) button.mc-btn-primary` },
  { key: "nickname-hint", selector: `${ROOT} .space-y-6 > .mc-panel:nth-child(1) p.text-xs` },
  { key: "name-credits", selector: `${ROOT} .space-y-6 > .mc-panel:nth-child(1) p.text-xs span` },

  { key: "appearance-card", selector: `${ROOT} .space-y-6 > .mc-panel`, nth: 1, children: true, fields: true },
  { key: "appearance-viewer", selector: `${ROOT} div[class*="w-[300px]"]` },
  { key: "model-inset", selector: `${ROOT} div.space-y-4 > .mc-inset`, nth: 0, fields: true },
  { key: "skin-dropzone", selector: `${ROOT} .border-dashed` },
  { key: "skin-file-input", selector: `${ROOT} input[type="file"]` },
  { key: "download-help", selector: `${ROOT} div.space-y-4 > .mc-inset`, nth: 1 },

  { key: "customization-wrap", selector: `${ROOT} > div.mt-6`, nth: 0 },
  { key: "customization-card", selector: `${ROOT} > div.mt-6 > .mc-panel`, nth: 0, children: true },
  { key: "customization-head", selector: `${ROOT} > div.mt-6 > .mc-panel > .mc-head` },
  { key: "customization-form", selector: `${ROOT} > div.mt-6 form`, fields: true },
  { key: "nick-color-section", selector: `${ROOT} > div.mt-6 form > section`, nth: 0, children: true, fields: true },
  { key: "profile-bg-section", selector: `${ROOT} > div.mt-6 form > section`, nth: 1, children: true, fields: true },
  { key: "frame-section", selector: `${ROOT} > div.mt-6 form > section`, nth: 2, children: true, fields: true },
  { key: "socials-section", selector: `${ROOT} > div.mt-6 form > section`, nth: 3, fields: true },
  { key: "featured-section", selector: `${ROOT} > div.mt-6 form > section`, nth: 4, children: true },
  { key: "customization-save", selector: `${ROOT} > div.mt-6 form button[type="submit"]` },

  { key: "blocks-card", selector: `${ROOT} > div.mt-6 > section.mc-panel`, children: true },
  { key: "blocks-card-head", selector: `${ROOT} > div.mt-6 > section.mc-panel > .mc-head` },
  { key: "blocks-card-link", selector: `${ROOT} > div.mt-6 > section.mc-panel a` },

  { key: "discord-card", selector: `${ROOT} > div.mt-6:last-child > .mc-panel`, children: true, fields: true },
  { key: "discord-head", selector: `${ROOT} > div.mt-6:last-child > .mc-panel > .mc-head` },
  { key: "discord-text", selector: `${ROOT} > div.mt-6:last-child > .mc-panel p` },
  { key: "discord-action", selector: `${ROOT} > div.mt-6:last-child > .mc-panel .mc-btn` },
];

const LAYOUT_BLOCKS = [
  { key: "header", selector: "header.mc-site-header", children: true },
  { key: "layout-root", selector: ROOT },
  { key: "back-link", selector: `${ROOT} a[href="/profile/settings"]` },
  { key: "layout-title", selector: `${ROOT} h1` },
  { key: "layout-intro", selector: `${ROOT} p` },
  { key: "layout-list", selector: `${ROOT} ul`, children: true },
  { key: "layout-row-1", selector: `${ROOT} ul > li`, nth: 0, children: true, fields: true },
  { key: "layout-row-2", selector: `${ROOT} ul > li`, nth: 1 },
  { key: "layout-row-3", selector: `${ROOT} ul > li`, nth: 2 },
  { key: "layout-row-4", selector: `${ROOT} ul > li`, nth: 3 },
  { key: "layout-row-5", selector: `${ROOT} ul > li`, nth: 4 },
  { key: "layout-row-6", selector: `${ROOT} ul > li`, nth: 5 },
  { key: "layout-row-7", selector: `${ROOT} ul > li`, nth: 6 },
  { key: "layout-row-8", selector: `${ROOT} ul > li`, nth: 7 },
  { key: "layout-actions", selector: `${ROOT} > div.flex.flex-col.gap-3 > div.flex.flex-wrap.gap-2` },
  { key: "layout-save", selector: `${ROOT} button.mc-btn-primary` },
  { key: "layout-reset", selector: `${ROOT} .flex.flex-wrap.gap-2 > button:nth-child(2)` },
  { key: "layout-hint", selector: `${ROOT} p.text-xs` },
];

export default {
  name: "settings",
  route: "/profile/settings",
  requiresAuth: true,
  states: ["user", "layout"],
  primary: "user",
  async run({ page, outDir, state }) {
    const route = state === "layout" ? "/profile/settings/layout" : "/profile/settings";
    await gotoAndSettle(page, route, { waitFor: "h1" });
    await page.waitForTimeout(400);
    const suffix = state === "user" ? "default" : state;
    const screenshots = await captureBoth(page, outDir, suffix);
    const metricsFile = path.join(outDir, state === "user" ? "metrics.json" : `metrics-${state}.json`);
    const blocks = state === "user" ? BLOCKS : LAYOUT_BLOCKS;
    const metrics = await collectAndWrite(page, blocks, metricsFile);
    return { route, screenshots, metricsFile, blocks: metrics.blocks.length };
  },
};
