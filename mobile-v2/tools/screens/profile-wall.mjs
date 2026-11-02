import path from "node:path";
import { captureBoth, captureFull, captureViewport, gotoAndSettle } from "../lib/device.mjs";
import { collectAndWrite } from "../lib/inspect.mjs";
import { BOTTOM_NAV_BLOCKS, PROFILE_HEADER_BLOCKS } from "./profile-shared.mjs";

const LEFT = "main > div:last-child > div:first-child";
const FEED = `${LEFT} > div.flex.flex-col.gap-4`;
const POST = `${FEED} > .mc-panel.p-4`;
const SIDEBAR = "main > div:last-child > aside";

const BASE_BLOCKS = [
  { key: "header", selector: "header.mc-site-header", children: true },
  ...PROFILE_HEADER_BLOCKS,
  { key: "desktop-tabs", selector: "main > nav.mc-panel-flat" },
  ...BOTTOM_NAV_BLOCKS,

  { key: "wall-content", selector: "main > div:last-child", children: true },
  { key: "wall-left", selector: LEFT, children: true },
  { key: "showcase", selector: `${LEFT} > section.mc-panel`, children: true },
  { key: "showcase-head", selector: `${LEFT} > section.mc-panel > .mc-head` },
  { key: "showcase-grid", selector: `${LEFT} > section.mc-panel .grid` },
  { key: "showcase-card-1", selector: `${LEFT} > section.mc-panel .grid > div:nth-child(1)`, children: true },
  { key: "showcase-card-2", selector: `${LEFT} > section.mc-panel .grid > div:nth-child(2)` },
  { key: "showcase-card-3", selector: `${LEFT} > section.mc-panel .grid > div:nth-child(3)` },

  { key: "wall-feed", selector: FEED, children: true },
  { key: "post-1", selector: POST, children: true },
  { key: "post-head", selector: `${POST} > div.flex.items-center.gap-3` },
  { key: "post-avatar", selector: `${POST} > div.flex.items-center.gap-3 > span`, images: true },
  { key: "post-author", selector: `${POST} > div.flex.items-center.gap-3 a` },
  { key: "post-date", selector: `${POST} > div.flex.items-center.gap-3 .text-xs` },
  { key: "post-text", selector: `${POST} > p` },
  { key: "post-footer", selector: `${POST} > div.mt-3` },
  { key: "post-comments-toggle", selector: `${POST} button.mc-chip` },

  { key: "wall-sidebar", selector: SIDEBAR, children: true },
  { key: "side-audio", selector: `${SIDEBAR} > section:nth-child(1)`, children: true },
  { key: "side-audio-head", selector: `${SIDEBAR} > section:nth-child(1) .mc-head` },
  { key: "side-audio-row-1", selector: `${SIDEBAR} > section:nth-child(1) button.group:nth-of-type(1)`, children: true },
  { key: "side-friends", selector: `${SIDEBAR} > section:nth-child(2)`, children: true },
  { key: "side-friends-head", selector: `${SIDEBAR} > section:nth-child(2) .mc-head` },
];

const EXPANDED_BLOCKS = [
  ...BASE_BLOCKS,
  { key: "post-comments", selector: `${POST} .mt-3 > div.mt-3` },
  { key: "comments-tree", selector: `${POST} .mt-3 > div.mt-3 > div` },
  { key: "comment-root-1", selector: `${POST} .mt-3 > div.mt-3 [class*="group/comment"]`, children: true },
  { key: "comments-input", selector: `${POST} input[placeholder="Написать комментарий…"]` },
  { key: "comments-send", selector: `${POST} .mt-3 > div.mt-3 button.mc-btn-primary` },
  { key: "comments-login-hint", selector: `${POST} .mt-3 > div.mt-3 p` },
];

export default {
  name: "profile-wall",
  route: "/profile/AlexMilash/wall",
  requiresAuth: true,
  states: ["user"],
  primary: "user",
  async run({ page, outDir }) {
    await gotoAndSettle(page, "/profile/AlexMilash/wall", { waitFor: "main h1" });
    const screenshots = await captureBoth(page, outDir, "default");
    const metricsFile = path.join(outDir, "metrics.json");
    const metrics = await collectAndWrite(page, BASE_BLOCKS, metricsFile);

    // Скриншот самой стены: при scroll 0 пост скрыт за нижним навбаром.
    await page.evaluate(() => {
      const post = document.querySelector("main > div:last-child > div:first-child > div.flex.flex-col.gap-4 > .mc-panel.p-4");
      if (post) window.scrollTo(0, post.getBoundingClientRect().top + window.scrollY - 96);
    });
    await page.waitForTimeout(200);
    screenshots.post = await captureViewport(page, outDir, "post");

    // Раскрываем комментарии (только чтение, без создания).
    await page.locator("main > div:last-child > div:first-child > div.flex.flex-col.gap-4 > .mc-panel.p-4 button.mc-chip").click();
    await page.locator('main input[placeholder="Написать комментарий…"]').waitFor({ state: "visible" });
    // Не снимаем «Комментариев пока нет», пока клиентский fetch реально не вернёт строки.
    await page
      .locator('main > div:last-child > div:first-child > div.flex.flex-col.gap-4 > .mc-panel.p-4 [class*="group/comment"]')
      .first()
      .waitFor({ state: "visible", timeout: 20_000 });
    await page.waitForTimeout(300);
    await page.evaluate(() => {
      const post = document.querySelector("main > div:last-child > div:first-child > div.flex.flex-col.gap-4 > .mc-panel.p-4");
      if (post) window.scrollTo(0, post.getBoundingClientRect().top + window.scrollY - 96);
    });
    await page.waitForTimeout(200);
    screenshots.comments = await captureViewport(page, outDir, "comments");
    screenshots.commentsFull = await captureFull(page, outDir, "comments");
    const metricsCommentsFile = path.join(outDir, "metrics-comments.json");
    const metricsComments = await collectAndWrite(page, EXPANDED_BLOCKS, metricsCommentsFile);

    return {
      route: "/profile/AlexMilash/wall",
      screenshots,
      metricsFile,
      blocks: metrics.blocks.length,
      metricsCommentsFile,
      commentsBlocks: metricsComments.blocks.length,
    };
  },
};
