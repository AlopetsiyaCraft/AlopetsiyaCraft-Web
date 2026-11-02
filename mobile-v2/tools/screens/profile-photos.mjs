import path from "node:path";
import { captureBoth, gotoAndSettle } from "../lib/device.mjs";
import { collectAndWrite } from "../lib/inspect.mjs";
import { BOTTOM_NAV_BLOCKS, PROFILE_HEADER_BLOCKS } from "./profile-shared.mjs";

const CONTENT = "main > div:last-child";

const BLOCKS = [
  { key: "header", selector: "header.mc-site-header", children: true },
  ...PROFILE_HEADER_BLOCKS,
  { key: "desktop-tabs", selector: "main > nav.mc-panel-flat" },
  ...BOTTOM_NAV_BLOCKS,

  { key: "photos-content", selector: CONTENT, children: true },
  { key: "empty", selector: "main .mc-inset.py-10" },

  { key: "upload-panel", selector: `${CONTENT} > .mc-panel:nth-child(1)`, children: true, fields: true },
  { key: "upload-head", selector: `${CONTENT} > .mc-panel:nth-child(1) .mc-head` },
  { key: "upload-body", selector: `${CONTENT} > .mc-panel:nth-child(1) .mc-head + div`, children: true },
  { key: "upload-dropzone", selector: `${CONTENT} > .mc-panel:nth-child(1) div[class*="h-32"]` },
  { key: "upload-file-input", selector: `${CONTENT} input[type="file"]` },
  { key: "upload-season", selector: `${CONTENT} > .mc-panel:nth-child(1) select:nth-of-type(1)` },
  { key: "upload-album", selector: `${CONTENT} > .mc-panel:nth-child(1) .grid select` },
  { key: "upload-caption", selector: `${CONTENT} input[placeholder="Подпись (необязательно)"]` },
  { key: "upload-visibility", selector: `${CONTENT} > .mc-panel:nth-child(1) .grid .flex.gap-2` },
  { key: "upload-vis-public", selector: `${CONTENT} > .mc-panel:nth-child(1) .grid .flex.gap-2 > button:nth-child(1)` },
  { key: "upload-vis-registered", selector: `${CONTENT} > .mc-panel:nth-child(1) .grid .flex.gap-2 > button:nth-child(2)` },
  {
    key: "upload-submit",
    selector: `${CONTENT} > .mc-panel:nth-child(1) .space-y-3 > div:last-child button.mc-btn-primary`,
  },

  { key: "albums-panel", selector: `${CONTENT} > .mc-panel:nth-child(2)`, children: true, fields: true },
  { key: "albums-head", selector: `${CONTENT} > .mc-panel:nth-child(2) .mc-head` },
  { key: "albums-input", selector: `${CONTENT} input[placeholder="Название нового альбома"]` },
  { key: "albums-create", selector: `${CONTENT} > .mc-panel:nth-child(2) button.mc-btn-primary` },
  { key: "albums-hint", selector: `${CONTENT} > .mc-panel:nth-child(2) p.text-xs` },
];

const ROUTES = {
  user: "/profile/AlexMilash/foto",
  self: "/profile/e2e_runner/foto",
};

export default {
  name: "profile-photos",
  route: ROUTES.user,
  requiresAuth: true,
  states: ["user", "self"],
  primary: "user",
  async run({ page, outDir, state }) {
    const route = ROUTES[state];
    await gotoAndSettle(page, route, { waitFor: "main" });
    // На вкладке «Фото» данные подгружаются клиентом.
    await page.waitForTimeout(900);
    const suffix = state === "user" ? "default" : state;
    const screenshots = await captureBoth(page, outDir, suffix);
    const metricsFile = path.join(outDir, state === "user" ? "metrics.json" : `metrics-${state}.json`);
    const metrics = await collectAndWrite(page, BLOCKS, metricsFile);
    return { route, screenshots, metricsFile, blocks: metrics.blocks.length };
  },
};
