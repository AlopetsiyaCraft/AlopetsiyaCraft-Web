import path from "node:path";
import { captureBoth, captureViewport, gotoAndSettle } from "../lib/device.mjs";
import { collectAndWrite } from "../lib/inspect.mjs";
import { BOTTOM_NAV_BLOCKS, PROFILE_HEADER_BLOCKS } from "./profile-shared.mjs";

const CONTENT = "main > div:last-child";
const PANEL = `${CONTENT} > .mc-panel.divide-y`;

const BASE_BLOCKS = [
  { key: "header", selector: "header.mc-site-header", children: true },
  ...PROFILE_HEADER_BLOCKS,
  { key: "desktop-tabs", selector: "main > nav.mc-panel-flat" },
  ...BOTTOM_NAV_BLOCKS,

  { key: "music-content", selector: CONTENT, children: true },
  { key: "music-title", selector: `${CONTENT} h1` },
  { key: "music-title-accent", selector: `${CONTENT} h1 span:nth-child(1)` },
  { key: "music-title-count", selector: `${CONTENT} h1 span:nth-child(2)` },
  { key: "track-panel", selector: PANEL, children: true },

  { key: "track-1", selector: `${PANEL} > div:nth-child(1)`, children: true },
  { key: "track-1-number", selector: `${PANEL} > div:nth-child(1) > span` },
  { key: "track-1-play", selector: `${PANEL} > div:nth-child(1) > button` },
  { key: "track-1-cover", selector: `${PANEL} > div:nth-child(1) > div.w-9`, images: true },
  { key: "track-1-text", selector: `${PANEL} > div:nth-child(1) > div.flex-1` },
  { key: "track-2", selector: `${PANEL} > div:nth-child(2)` },
  { key: "track-3", selector: `${PANEL} > div:nth-child(3)` },
  { key: "track-4", selector: `${PANEL} > div:nth-child(4)` },
  { key: "track-5", selector: `${PANEL} > div:nth-child(5)` },
  { key: "track-6", selector: `${PANEL} > div:nth-child(6)` },
  { key: "track-7", selector: `${PANEL} > div:nth-child(7)` },
  { key: "mini-player", selector: "div.fixed.z-40" },
];

const PLAYING_BLOCKS = [
  ...BASE_BLOCKS,
  { key: "track-1-active", selector: `${PANEL} > div:nth-child(1)`, children: true },
  { key: "mini-player", selector: "div.fixed.z-40" },
];

export default {
  name: "profile-music",
  route: "/profile/AlexMilash/music",
  requiresAuth: true,
  states: ["user"],
  primary: "user",
  async run({ page, outDir }) {
    await gotoAndSettle(page, "/profile/AlexMilash/music", { waitFor: "main > div:last-child h1" });
    const screenshots = await captureBoth(page, outDir, "default");
    const metricsFile = path.join(outDir, "metrics.json");
    const metrics = await collectAndWrite(page, BASE_BLOCKS, metricsFile);

    // Запускаем первый трек. На 375 мини-плеер скрыт (sm:block), поэтому
    // доказательство — активная строка/LIVE, а не транспортная панель.
    await page.locator(`${PANEL} > div:nth-child(1) > button`).click();
    await page.waitForTimeout(700);
    screenshots.playing = await captureViewport(page, outDir, "playing");
    const metricsPlayingFile = path.join(outDir, "metrics-playing.json");
    const metricsPlaying = await collectAndWrite(page, PLAYING_BLOCKS, metricsPlayingFile);

    return {
      route: "/profile/AlexMilash/music",
      screenshots,
      metricsFile,
      blocks: metrics.blocks.length,
      metricsPlayingFile,
      playingBlocks: metricsPlaying.blocks.length,
    };
  },
};
