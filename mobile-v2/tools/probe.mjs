#!/usr/bin/env node
/**
 * Проверка возможностей стенда, которыми пользуются спеки:
 * вход → меню → вкладки профиля → лайтбокс галереи.
 *
 *   node mobile-v2/tools/probe.mjs
 *
 * Скриншоты доказательств: mobile-v2/specs/probe/*.png
 * Пароль/лимит логина общие с capture.mjs — состояние переиспользуется.
 */
import fs from "node:fs";
import path from "node:path";
import { chromium } from "playwright";
import { assertSiteUp, ensureAuthState } from "./lib/auth.mjs";
import { AUTH_STATE_PATH, SPECS_DIR } from "./lib/config.mjs";
import {
  captureBoth,
  closeMenu,
  createContext,
  getSessionUser,
  gotoAndSettle,
  navigateProfileTab,
  openLightbox,
  openMenu,
  openPage,
} from "./lib/device.mjs";

const outDir = path.join(SPECS_DIR, "probe");
fs.mkdirSync(outDir, { recursive: true });

await assertSiteUp();
await ensureAuthState();

const results = [];
const record = (name, ok, detail = "") => {
  results.push({ name, ok, detail });
  console.log(`${ok ? "PASS" : "FAIL"}  ${name}${detail ? ` — ${detail}` : ""}`);
};

const browser = await chromium.launch({ headless: true });
try {
  const context = await createContext(browser, { storageState: AUTH_STATE_PATH });
  const page = await openPage(context);

  await gotoAndSettle(page, "/", { waitFor: "main h1" });
  const user = await getSessionUser(page);
  record("session", !!user, user?.name ?? "нет пользователя");
  if (!user?.name) throw new Error("Нет сессии — дальше проверять нечего");

  await openMenu(page);
  const drawerState = await page.evaluate(() => {
    const aside = document.querySelector('aside[aria-label="Меню сайта"]');
    return {
      hidden: aside?.getAttribute("aria-hidden"),
      width: aside?.getBoundingClientRect().width,
      left: aside?.getBoundingClientRect().left,
      hasPlayerCard: !!aside?.querySelector(".mc-panel-flat.mb-4"),
    };
  });
  record(
    "menu open",
    drawerState.hidden === "false" && drawerState.width === 322.5 && drawerState.left === 52.5,
    JSON.stringify(drawerState)
  );
  await captureBoth(page, outDir, "menu");
  await closeMenu(page);
  record(
    "menu close",
    (await page.getAttribute('aside[aria-label="Меню сайта"]', "aria-hidden")) === "true"
  );

  const profileUrl = `/profile/${encodeURIComponent(user.name)}`;
  await gotoAndSettle(page, profileUrl, { waitFor: 'nav[aria-label="Разделы профиля"]' });
  const tabs = [
    ["Стена", `${profileUrl}/wall`],
    ["Аудио", `${profileUrl}/music`],
    ["Фото", `${profileUrl}/foto`],
    ["Друзья", `${profileUrl}/friends`],
    ["Обзор", profileUrl],
  ];
  for (const [title, expectedPath] of tabs) {
    await navigateProfileTab(page, title);
    const url = new URL(page.url());
    record(`tab ${title}`, url.pathname === expectedPath, url.pathname);
  }

  await openLightbox(page);
  const lightbox = await page.evaluate(() => {
    const close = document.querySelector('button[aria-label="Закрыть"]');
    const root = close?.closest(".fixed.inset-0");
    const counter = [...document.querySelectorAll("span,div")].find((el) =>
      /^\d+\s*\/\s*\d+$/.test(el.textContent?.trim() ?? "")
    );
    return {
      fixedRoot: !!root,
      zIndex: root ? getComputedStyle(root).zIndex : null,
      counter: counter?.textContent?.trim() ?? null,
    };
  });
  record("lightbox open", lightbox.fixedRoot && lightbox.zIndex === "70", JSON.stringify(lightbox));
  await captureBoth(page, outDir, "lightbox");
} finally {
  await browser.close();
}

const failed = results.filter((r) => !r.ok);
console.log(`\n${results.length - failed.length}/${results.length} проверок пройдено`);
if (failed.length) process.exit(1);
