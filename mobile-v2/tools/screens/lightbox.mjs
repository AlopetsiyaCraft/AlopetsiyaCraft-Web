import path from "node:path";
import {
  captureBoth,
  captureViewport,
  gotoAndSettle,
  openLightbox,
  writeJson,
} from "../lib/device.mjs";
import { collectAndWrite } from "../lib/inspect.mjs";

const ROOT = "div.fixed.inset-0.z-\\[70\\]";

const BLOCKS = [
  { key: "root", selector: ROOT },
  { key: "panel", selector: `${ROOT} > .mc-panel` },
  { key: "photo-col", selector: `${ROOT} > .mc-panel > div:nth-child(1)` },
  { key: "photo-wrap", selector: `${ROOT} > .mc-panel > div:nth-child(1) > div:nth-child(1)` },
  { key: "photo", selector: `${ROOT} > .mc-panel > div:nth-child(1) img`, images: true },
  { key: "close", selector: `${ROOT} button[aria-label="Закрыть"]` },
  { key: "prev", selector: `${ROOT} button[aria-label="Предыдущее фото"]` },
  { key: "next", selector: `${ROOT} button[aria-label="Следующее фото"]` },
  { key: "counter", selector: `${ROOT} .absolute.bottom-2.left-1\\/2` },
  { key: "photo-bar", selector: `${ROOT} > .mc-panel > div:nth-child(1) > div:nth-child(2)` },
  { key: "season-link", selector: `${ROOT} > .mc-panel > div:nth-child(1) a[href^="/gallery?season="]` },
  { key: "share", selector: `${ROOT} button[title="Скопировать ссылку на фото"]` },

  { key: "aside", selector: `${ROOT} aside`, children: true },
  { key: "meta", selector: `${ROOT} aside > div:first-child` },
  { key: "author-link", selector: `${ROOT} aside > div:first-child a` },
  { key: "meta-season", selector: `${ROOT} aside > div:first-child a + div` },
  { key: "comments-wrap", selector: `${ROOT} aside > div:nth-child(2)` },
  { key: "comments-border", selector: `${ROOT} aside > div:nth-child(2) > div:nth-child(2)` },
  { key: "comments-inner", selector: `${ROOT} aside > div:nth-child(2) > div:nth-child(2) > div` },
  { key: "comments-title", selector: `${ROOT} aside h3` },
  { key: "comments-list", selector: `${ROOT} aside h3 + div` },
  { key: "comment-root-1", selector: `${ROOT} aside h3 + div > div:nth-child(1) > div:nth-child(1)`, children: true },
  { key: "comment-reply-1", selector: `${ROOT} aside h3 + div > div:nth-child(1) > div:nth-child(2)`, children: true },
  { key: "comment-reply-2", selector: `${ROOT} aside h3 + div > div:nth-child(1) > div:nth-child(3)` },
  { key: "composer-bar", selector: `${ROOT} aside .md\\:hidden.border-t-2` },
  { key: "composer-button", selector: `${ROOT} aside button.mc-input` },
];

const REPLY_BLOCKS = [
  ...BLOCKS,
  { key: "reply-mode-button", selector: `${ROOT} aside button.mc-input` },
  { key: "reply-banner", selector: `${ROOT} aside .mc-inset.shrink-0`, children: true },
  {
    key: "reply-banner-cancel",
    selector: `${ROOT} aside .mc-inset.shrink-0 button[title="Отменить ответ"]`,
  },
  {
    key: "reply-selected-button",
    selector: `${ROOT} aside [class*="group/comment"] button`,
  },
];

const COMPOSER_BLOCKS = [
  { key: "dialog", selector: 'div[role="dialog"]' },
  { key: "dialog-overlay", selector: 'div[role="dialog"] > button[aria-label="Закрыть"]' },
  { key: "dialog-panel", selector: 'div[role="dialog"] > div' },
  { key: "dialog-head", selector: 'div[role="dialog"] .mc-head' },
  { key: "dialog-title", selector: 'div[role="dialog"] .mc-head > span:first-child' },
  { key: "dialog-counter", selector: 'div[role="dialog"] .mc-head > span:nth-child(2)' },
  { key: "dialog-textarea", selector: 'div[role="dialog"] textarea' },
  { key: "dialog-cancel", selector: 'div[role="dialog"] button.mc-btn:not(.mc-btn-primary)' },
  { key: "dialog-send", selector: 'div[role="dialog"] button.mc-btn-primary' },
];

async function collectCommentStates(page) {
  return page.evaluate((rootSelector) => {
    const root = document.querySelector(rootSelector);
    if (!root) return [];
    return [...root.querySelectorAll('aside [class*="group/comment"]')]
      .slice(0, 10)
      .map((row) => {
        const like = row.querySelector('[title="Оценить"], [title="Убрать оценку"]');
        const heart = like?.querySelector("svg");
        const count = like?.querySelector("span");
        return {
          text: (row.innerText ?? "").split("\n").slice(0, 3).join(" | ").slice(0, 160),
          likeTitle: like?.getAttribute("title") ?? null,
          heartFill: heart?.getAttribute("fill") ?? null,
          likeCount: count?.textContent?.trim() ?? null,
        };
      });
  }, ROOT);
}

export default {
  name: "lightbox",
  route: "/gallery (opened photo 1/7)",
  requiresAuth: true,
  states: ["user"],
  primary: "user",
  async run({ page, outDir }) {
    await openLightbox(page, { index: 0 });
    await page.waitForTimeout(250);

    const screenshots = await captureBoth(page, outDir, "default");
    const metricsFile = path.join(outDir, "metrics.json");
    const metrics = await collectAndWrite(page, BLOCKS, metricsFile);
    metrics.commentStates = await collectCommentStates(page);
    writeJson(metricsFile, metrics);

    // Прокручиваем только список комментариев (панель и композер остаются на месте).
    const scroll = await page.evaluate((rootSelector) => {
      const aside = document.querySelector(`${rootSelector} aside`);
      const h3 = aside?.querySelector("h3");
      const list = h3?.nextElementSibling;
      if (!list) return null;
      list.scrollTop = list.scrollHeight;
      return {
        scrollTop: list.scrollTop,
        scrollHeight: list.scrollHeight,
        clientHeight: list.clientHeight,
      };
    }, ROOT);
    await page.waitForTimeout(200);
    screenshots.commentsScrolled = await captureViewport(page, outDir, "comments-scrolled");
    const metricsScrolledFile = path.join(outDir, "metrics-comments-scrolled.json");
    const metricsScrolled = await collectAndWrite(page, BLOCKS, metricsScrolledFile);
    metricsScrolled.commentScroll = scroll;
    writeJson(metricsScrolledFile, metricsScrolled);

    // Возвращаемся к началу списка и показываем состояние «Ответить».
    await page.evaluate((rootSelector) => {
      const aside = document.querySelector(`${rootSelector} aside`);
      const h3 = aside?.querySelector("h3");
      if (h3?.nextElementSibling) h3.nextElementSibling.scrollTop = 0;
    }, ROOT);
    await page.waitForTimeout(150);
    const replyButton = page.locator(`${ROOT} aside h3 + div button`, { hasText: "Ответить" }).first();
    await replyButton.click();
    await page.waitForTimeout(200);
    screenshots.reply = await captureViewport(page, outDir, "reply");
    const metricsReplyFile = path.join(outDir, "metrics-reply.json");
    const metricsReply = await collectAndWrite(page, REPLY_BLOCKS, metricsReplyFile);

    // Мобильный композер (без отправки). Кнопка-триггер — единственный
    // button.mc-input в панели; reply-баннер добавляет свои кнопки выше.
    await page.locator(`${ROOT} aside button.mc-input`).click();
    await page.locator('div[role="dialog"] textarea').waitFor({ state: "visible" });
    await page.waitForTimeout(250);
    screenshots.composer = await captureViewport(page, outDir, "composer");
    const metricsComposerFile = path.join(outDir, "metrics-composer.json");
    const metricsComposer = await collectAndWrite(page, COMPOSER_BLOCKS, metricsComposerFile);

    return {
      route: "/gallery (opened photo 1/7)",
      screenshots,
      metricsFile,
      blocks: metrics.blocks.length,
      metricsScrolledFile,
      metricsReplyFile,
      metricsComposerFile,
      metricsComposer,
    };
  },
};
