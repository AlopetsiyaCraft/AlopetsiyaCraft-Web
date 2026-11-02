import path from "node:path";
import { captureBoth, gotoAndSettle, openMenu } from "../lib/device.mjs";
import { collectAndWrite } from "../lib/inspect.mjs";

const BLOCKS = [
  { key: "overlay", selector: "div.fixed.inset-0.z-\\[60\\]" },
  { key: "drawer", selector: 'aside[aria-label="Меню сайта"]', children: true, fields: true },
  { key: "drawer-head", selector: 'aside[aria-label="Меню сайта"] > .mc-head', children: true },
  { key: "drawer-grass", selector: 'aside[aria-label="Меню сайта"] .mc-head > span:first-child' },
  { key: "drawer-title", selector: 'aside[aria-label="Меню сайта"] .mc-head > span:nth-child(2)' },
  { key: "drawer-close", selector: 'aside[aria-label="Меню сайта"] button[aria-label="Закрыть меню"]' },
  { key: "drawer-scroll", selector: 'aside[aria-label="Меню сайта"] > div.flex-1' },
  { key: "player-card", selector: 'aside[aria-label="Меню сайта"] .mc-panel-flat.mb-4', children: true },
  { key: "player-card-head", selector: 'aside[aria-label="Меню сайта"] .mc-panel-flat.mb-4 > div' },
  { key: "player-card-text", selector: 'aside[aria-label="Меню сайта"] .mc-panel-flat.mb-4 > span' },
  { key: "player-card-name", selector: 'aside[aria-label="Меню сайта"] .mc-panel-flat.mb-4 span > span:nth-child(1)' },
  { key: "player-card-bld", selector: 'aside[aria-label="Меню сайта"] .mc-panel-flat.mb-4 span > span:nth-child(2)' },
  { key: "player-card-chevron", selector: 'aside[aria-label="Меню сайта"] .mc-panel-flat.mb-4 > svg' },

  { key: "section-sections", selector: 'aside[aria-label="Меню сайта"] section:nth-of-type(1)', children: true, fields: true },
  { key: "label-sections", selector: 'aside[aria-label="Меню сайта"] section:nth-of-type(1) > div:first-child' },
  { key: "panel-sections", selector: 'aside[aria-label="Меню сайта"] section:nth-of-type(1) .mc-panel-flat' },
  { key: "row-stats", selector: 'aside[aria-label="Меню сайта"] a[href="/stats"]' },
  { key: "row-gallery", selector: 'aside[aria-label="Меню сайта"] a[href="/gallery"]' },
  { key: "row-market", selector: 'aside[aria-label="Меню сайта"] a[href="/market"]' },
  { key: "row-shop", selector: 'aside[aria-label="Меню сайта"] a[href="/shop"]' },
  { key: "row-seasons", selector: 'aside[aria-label="Меню сайта"] a[href="/seasons"]' },

  { key: "section-account", selector: 'aside[aria-label="Меню сайта"] section:nth-of-type(2)', children: true },
  { key: "label-account", selector: 'aside[aria-label="Меню сайта"] section:nth-of-type(2) > div:first-child' },
  { key: "panel-account", selector: 'aside[aria-label="Меню сайта"] section:nth-of-type(2) .mc-panel-flat' },
  { key: "row-inventory", selector: 'aside[aria-label="Меню сайта"] a[href="/inventory"]' },
  { key: "row-wallet", selector: 'aside[aria-label="Меню сайта"] a[href="/wallet"]' },
  { key: "row-music", selector: 'aside[aria-label="Меню сайта"] a[href="/music"]' },
  { key: "row-settings", selector: 'aside[aria-label="Меню сайта"] a[href="/profile/settings"]' },

  { key: "section-theme", selector: 'aside[aria-label="Меню сайта"] section.mb-4:last-of-type', children: true },
  { key: "label-theme", selector: 'aside[aria-label="Меню сайта"] section.mb-4:last-of-type > div:first-child' },
  { key: "theme-row", selector: 'aside[aria-label="Меню сайта"] button[role="switch"]' },
  { key: "theme-icon", selector: 'aside[aria-label="Меню сайта"] button[role="switch"] > span:first-child' },
  { key: "theme-track", selector: 'aside[aria-label="Меню сайта"] button[role="switch"] > span:nth-child(3)' },
  { key: "theme-thumb", selector: 'aside[aria-label="Меню сайта"] button[role="switch"] > span:nth-child(3) > span' },

  { key: "drawer-cta-wrap", selector: 'aside[aria-label="Меню сайта"] div.mt-2' },
  { key: "logout-button", selector: 'aside[aria-label="Меню сайта"] div.mt-2 > button' },
  { key: "login-cta", selector: 'aside[aria-label="Меню сайта"] div.mt-2 > a' },
];

export default {
  name: "menu",
  route: "/",
  states: ["user", "guest"],
  primary: "user",
  async run({ page, outDir, state }) {
    await gotoAndSettle(page, "/", { waitFor: "main h1" });
    await openMenu(page);

    const suffix = state === "user" ? "default" : state;
    const screenshots = await captureBoth(page, outDir, suffix);
    const metricsFile = path.join(outDir, state === "user" ? "metrics.json" : `metrics-${state}.json`);
    const metrics = await collectAndWrite(page, BLOCKS, metricsFile);

    // Дополнительное доказательство: низ выдвижного меню (кнопка «Выйти»)
    // за пределами 812px и виден только после скролла самой панели.
    if (state === "user") {
      await page
        .locator('aside[aria-label="Меню сайта"] > div.flex-1')
        .evaluate((el) => {
          el.scrollTop = el.scrollHeight;
        });
      await page.waitForTimeout(200);
      await page.screenshot({ path: path.join(outDir, "site-scrolled.png"), fullPage: false });
      screenshots.scrolled = path.join(outDir, "site-scrolled.png");
    }

    return { screenshots, metricsFile, blocks: metrics.blocks.length };
  },
};
