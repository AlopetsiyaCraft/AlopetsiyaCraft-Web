import path from "node:path";
import { captureBoth, captureViewport, gotoAndSettle } from "../lib/device.mjs";
import { collectAndWrite } from "../lib/inspect.mjs";

const CHAT = "main > section#map > div.grid > div:nth-child(1) > div.mb-6";
const PANEL = `${CHAT} > .mc-panel`;

const HOME_BLOCKS = [
  { key: "header", selector: "header.mc-site-header", children: true },
  { key: "chat-wrap", selector: CHAT, children: true },
  { key: "chat-panel", selector: PANEL },
  { key: "chat-head", selector: `${PANEL} > .mc-head` },
  { key: "live-chip", selector: `${PANEL} .mc-head .mc-chip` },
  { key: "chat-body", selector: `${PANEL} .custom-scrollbar` },
  { key: "messages", selector: `${PANEL} .custom-scrollbar > div`, children: true },
  { key: "message-1", selector: `${PANEL} .custom-scrollbar > div:nth-child(1)`, children: true },
  { key: "message-last", selector: `${PANEL} .custom-scrollbar > div:last-child`, children: true },
  { key: "composer", selector: `${PANEL} > div:last-child`, fields: true },
  { key: "login-cta", selector: `${PANEL} > div:last-child a` },
  { key: "chat-input", selector: `${PANEL} > div:last-child input` },
  { key: "chat-send", selector: `${PANEL} > div:last-child button` },
];

const SEASON_CHAT_BLOCKS = [
  { key: "header", selector: "header.mc-site-header", children: true },
  { key: "main", selector: "main", children: true },
  { key: "season-header", selector: "main > div.mb-8", children: true },
  { key: "season-eyebrow", selector: "main > div.mb-8 > div" },
  { key: "season-title", selector: "main > div.mb-8 h1" },
  { key: "season-tabs", selector: "main > nav.mc-panel-flat", children: true },
  { key: "tab-chat", selector: 'main > nav.mc-panel-flat a[href$="/chat"]' },
  { key: "empty-content", selector: "main > div.py-8", children: true },
  { key: "empty-panel", selector: "main > div.py-8 .mc-panel", children: true },
  { key: "empty-icon", selector: "main > div.py-8 .text-6xl" },
  { key: "empty-title", selector: "main > div.py-8 h3" },
  { key: "empty-text", selector: "main > div.py-8 h3 + p" },
];

async function scrollToChat(page) {
  await page.evaluate((selector) => {
    const chat = document.querySelector(selector);
    if (chat) window.scrollTo(0, chat.getBoundingClientRect().top + window.scrollY - 96);
  }, CHAT);
  await page.waitForTimeout(250);
}

async function waitForMessages(page) {
  await page
    .waitForFunction(
      () => {
        const body = document.querySelector("main > section#map .custom-scrollbar");
        return !!body && body.querySelectorAll(":scope > div").length > 0;
      },
      null,
      { timeout: 20_000 }
    )
    .catch(() => console.warn("warning: сообщения чата не появились за 20 с"));
  await page.waitForTimeout(300);
}

export default {
  name: "chat",
  route: "/ (docked chat) + /seasons/1/chat",
  requiresAuth: true,
  states: ["user", "guest"],
  primary: "user",
  async run({ page, outDir, state }) {
    await gotoAndSettle(page, "/", { waitFor: "main h1" });
    await waitForMessages(page);
    await scrollToChat(page);
    const suffix = state === "user" ? "default" : "guest";
    const screenshots = { viewport: await captureViewport(page, outDir, suffix) };
    const metricsFile = path.join(outDir, state === "user" ? "metrics.json" : "metrics-guest.json");
    const metrics = await collectAndWrite(page, HOME_BLOCKS, metricsFile);

    if (state === "user") {
      await gotoAndSettle(page, "/seasons/1/chat", { waitFor: "main h1" });
      screenshots.seasonChat = await captureBoth(page, outDir, "season-chat");
      const seasonMetricsFile = path.join(outDir, "metrics-season-chat.json");
      const seasonMetrics = await collectAndWrite(page, SEASON_CHAT_BLOCKS, seasonMetricsFile);
      return {
        route: "/ + /seasons/1/chat",
        screenshots,
        metricsFile,
        blocks: metrics.blocks.length,
        seasonMetricsFile,
        seasonBlocks: seasonMetrics.blocks.length,
      };
    }

    return {
      route: "/ (docked chat, guest)",
      screenshots,
      metricsFile,
      blocks: metrics.blocks.length,
    };
  },
};
