import path from "node:path";
import { captureBoth, captureViewport, gotoAndSettle } from "../lib/device.mjs";
import { collectAndWrite } from "../lib/inspect.mjs";
import { BOTTOM_NAV_BLOCKS } from "./profile-shared.mjs";

const CONTENT = "main > div:last-child";
const SEARCH_ROW = `${CONTENT} > div.flex.items-center.gap-3`;

const BLOCKS = [
  { key: "header", selector: "header.mc-site-header", children: true },
  { key: "desktop-tabs", selector: "main > nav.mc-panel-flat" },
  ...BOTTOM_NAV_BLOCKS,
  { key: "audio-content", selector: CONTENT, children: true },
  { key: "title-block", selector: `${CONTENT} > div:first-child`, children: true },
  { key: "title", selector: `${CONTENT} h1` },
  { key: "title-count", selector: `${CONTENT} h1 span` },
  { key: "intro", selector: `${CONTENT} > div:first-child p` },
  { key: "search-row", selector: SEARCH_ROW },
  { key: "search", selector: `${SEARCH_ROW} input[type="search"]` },
  { key: "upload-button", selector: `${SEARCH_ROW} button.mc-btn-primary` },
  { key: "empty", selector: `${CONTENT} .mc-inset.py-10` },
];

const MODAL_BLOCKS = [
  { key: "modal-overlay", selector: "div.fixed.inset-0.z-40" },
  { key: "modal-panel", selector: "div.fixed.inset-0.z-40 > .mc-panel", children: true, fields: true },
  { key: "modal-head", selector: "div.fixed.inset-0.z-40 .mc-head" },
  { key: "modal-title", selector: "div.fixed.inset-0.z-40 .mc-head h2" },
  { key: "modal-close", selector: 'div.fixed.inset-0.z-40 button[title="Закрыть"]' },
  { key: "modal-step-1", selector: "div.fixed.inset-0.z-40 > .mc-panel > div:nth-child(2)" },
  { key: "modal-audio-input", selector: "div.fixed.inset-0.z-40 input[type='file']", nth: 0 },
  { key: "modal-step-2", selector: "div.fixed.inset-0.z-40 > .mc-panel > div:nth-child(3)" },
  { key: "modal-cover-label", selector: "div.fixed.inset-0.z-40 label.mc-btn" },
  { key: "modal-cover-input", selector: "div.fixed.inset-0.z-40 input[type='file']", nth: 1 },
  { key: "modal-actions", selector: "div.fixed.inset-0.z-40 > .mc-panel > div:last-child" },
  { key: "modal-cancel", selector: "div.fixed.inset-0.z-40 > .mc-panel > div:last-child button:nth-child(1)" },
  { key: "modal-upload", selector: "div.fixed.inset-0.z-40 > .mc-panel > div:last-child button:nth-child(2)" },
];

export default {
  name: "my-audio",
  route: "/music → /profile/e2e_runner/music",
  requiresAuth: true,
  states: ["user"],
  primary: "user",
  async run({ page, outDir }) {
    await gotoAndSettle(page, "/music", { waitFor: "main > div:last-child h1" });
    // /music — redirect; убеждаемся, что оказались на своём профиле.
    await page.waitForURL(/\/profile\/[^/]+\/music$/, { timeout: 30_000 });
    await page.waitForTimeout(700);
    const screenshots = await captureBoth(page, outDir, "default");
    const metricsFile = path.join(outDir, "metrics.json");
    const metrics = await collectAndWrite(page, BLOCKS, metricsFile);

    // Открываем реальную модалку загрузки (без выбора файлов и без отправки).
    await page.locator(`${SEARCH_ROW} button.mc-btn-primary`).click();
    await page.locator("div.fixed.inset-0.z-40 .mc-panel").waitFor({ state: "visible" });
    await page.waitForTimeout(200);
    screenshots.upload = await captureViewport(page, outDir, "upload");
    const metricsUploadFile = path.join(outDir, "metrics-upload.json");
    const metricsUpload = await collectAndWrite(page, MODAL_BLOCKS, metricsUploadFile);

    return {
      route: "/profile/e2e_runner/music",
      screenshots,
      metricsFile,
      blocks: metrics.blocks.length,
      metricsUploadFile,
      uploadBlocks: metricsUpload.blocks.length,
    };
  },
};
