import fs from "node:fs";
import path from "node:path";
import { CONTEXT_OPTIONS } from "./config.mjs";

/** Отключаем только движение — layout и статические стили не меняются. */
const FREEZE_CSS = `
*, *::before, *::after {
  animation: none !important;
  transition: none !important;
  caret-color: transparent !important;
  scroll-behavior: auto !important;
}
/* Служебные оверлеи Next dev (индикатор сборки, diag-плашка): в проде их нет. */
nextjs-portal, #mc-diag, [data-nextjs-toast], #__next-build-watcher { display: none !important; }
`;

const HIDE_SCROLLBARS_CSS = `
html { scrollbar-width: none !important; }
::-webkit-scrollbar { width: 0 !important; height: 0 !important; }
`;

/** Прячем только скроллбар документа, оставляя скроллбары внутренних областей. */
const HIDE_DOCUMENT_SCROLLBARS_CSS = `
html { scrollbar-width: none !important; }
html::-webkit-scrollbar { width: 0 !important; height: 0 !important; }
`;

const HIDE_SCROLLBARS_STYLE_ID = "mc-harness-hide-scrollbars";

export async function createContext(browser, { storageState } = {}) {
  const context = await browser.newContext({
    ...CONTEXT_OPTIONS,
    ...(storageState ? { storageState } : {}),
  });
  // Служебные оверлеи Next dev перехватывают клики и попадают в кадр.
  // В production-сборке их нет, поэтому для эталона скрываем их с самого старта.
  await context.addInitScript(() => {
    const css = "nextjs-portal, #mc-diag, [data-nextjs-toast] { display: none !important; }";
    const inject = () => {
      const style = document.createElement("style");
      style.id = "mc-harness-hide-dev-overlays";
      style.textContent = css;
      document.head?.appendChild(style);
    };
    if (document.head) inject();
    else document.addEventListener("DOMContentLoaded", inject, { once: true });
  });
  return context;
}

/** Страница с таймаутами под dev-сервер (первая компиляция маршрута бывает долгой). */
export async function openPage(context) {
  const page = await context.newPage();
  page.setDefaultTimeout(30_000);
  page.setDefaultNavigationTimeout(90_000);
  page.on("pageerror", (error) => {
    console.error(`[pageerror] ${error.message}`);
  });
  return page;
}

export async function waitForHydration(page, timeout = 15_000) {
  await page
    .waitForFunction(() => window.__mcHydrated === true, null, { timeout })
    .catch(() => {
      console.warn("warning: window.__mcHydrated так и не появился — страница без React?");
    });
}

export async function waitForFonts(page, timeout = 5_000) {
  await page.evaluate(async (ms) => {
    await Promise.race([
      document.fonts.ready,
      new Promise((resolve) => setTimeout(resolve, ms)),
    ]);
  }, timeout);
}

/** Догружает lazy-картинки: прокручиваем страницу до низа и возвращаемся наверх. */
export async function preloadLazyContent(page) {
  await page.evaluate(async () => {
    const step = Math.max(200, Math.floor(window.innerHeight * 0.8));
    const height = document.documentElement.scrollHeight;
    for (let y = 0; y < height; y += step) {
      window.scrollTo(0, y);
      await new Promise((resolve) => setTimeout(resolve, 60));
    }
    window.scrollTo(0, height);
    await new Promise((resolve) => setTimeout(resolve, 120));
    window.scrollTo(0, 0);
    await new Promise((resolve) => setTimeout(resolve, 120));
  });
  await page.evaluate(async () => {
    const images = [...document.images].filter((img) => !img.complete);
    await Promise.all(
      images.map(
        (img) =>
          new Promise((resolve) => {
            img.addEventListener("load", resolve, { once: true });
            img.addEventListener("error", resolve, { once: true });
            setTimeout(resolve, 2_000);
          })
      )
    );
  });
}

/**
 * Загружает страницу и приводит её в детерминированное состояние:
 * шрифты загружены, React загидрирован, lazy-контент подгружен, скролл наверху.
 */
export async function gotoAndSettle(page, pathname, { waitFor, hydrate = true } = {}) {
  await page.goto(pathname, { waitUntil: "domcontentloaded" });
  await page.waitForSelector("body", { state: "attached" });
  if (hydrate) await waitForHydration(page);
  if (waitFor) await page.waitForSelector(waitFor, { state: "visible" });
  await waitForFonts(page);
  await preloadLazyContent(page);
  await page.evaluate(() => window.scrollTo(0, 0));
  await page.waitForTimeout(150);
}

export async function freezeMotion(page, { hideScrollbars = true } = {}) {
  await page.addStyleTag({ content: FREEZE_CSS });
  const css =
    hideScrollbars === "document"
      ? HIDE_DOCUMENT_SCROLLBARS_CSS
      : hideScrollbars
        ? HIDE_SCROLLBARS_CSS
        : null;
  await page.evaluate(
    ({ css, id }) => {
      document.getElementById(id)?.remove();
      if (!css) return;
      const style = document.createElement("style");
      style.id = id;
      style.textContent = css;
      document.head.appendChild(style);
    },
    { css, id: HIDE_SCROLLBARS_STYLE_ID }
  );
  await page.waitForTimeout(80);
}

export function shotPaths(outDir, state = "default") {
  const isPrimary = state === "default";
  return {
    viewport: path.join(outDir, isPrimary ? "site.png" : `site-${state}.png`),
    full: path.join(outDir, isPrimary ? "site-full.png" : `site-${state}-full.png`),
  };
}

/** Проверяет ширину и фиксирует движение. Возвращает пути кадров. */
async function prepareShot(page, outDir, options = {}) {
  fs.mkdirSync(outDir, { recursive: true });
  await freezeMotion(page, options);
  const widths = await page.evaluate(() => ({
    innerWidth: window.innerWidth,
    clientWidth: document.documentElement.clientWidth,
    scrollWidth: document.documentElement.scrollWidth,
  }));
  if (widths.clientWidth !== 375) {
    console.warn(`warning: clientWidth=${widths.clientWidth}, ожидалось 375`);
  }
  if (widths.scrollWidth > 375) {
    console.warn(`warning: горизонтальный оверфлоу, scrollWidth=${widths.scrollWidth}`);
  }
}

/** Только viewport, без сброса скролла (для состояний после прокрутки/клика). */
export async function captureViewport(page, outDir, state = "default", options = {}) {
  await prepareShot(page, outDir, options);
  const paths = shotPaths(outDir, state);
  await page.screenshot({ path: paths.viewport, fullPage: false });
  return paths.viewport;
}

/** Только полная страница. */
export async function captureFull(page, outDir, state = "default", options = {}) {
  await prepareShot(page, outDir, options);
  const paths = shotPaths(outDir, state);
  await page.screenshot({ path: paths.full, fullPage: true });
  return paths.full;
}

/**
 * Снимает viewport и полную страницу с верхней точки страницы.
 */
export async function captureBoth(page, outDir, state = "default", options = {}) {
  await page.evaluate(() => window.scrollTo(0, 0));
  await prepareShot(page, outDir, options);
  const paths = shotPaths(outDir, state);
  await page.screenshot({ path: paths.viewport, fullPage: false });
  await page.screenshot({ path: paths.full, fullPage: true });
  return paths;
}

/** Открывает правый drawer «Меню». У гостя — бургер, у вошедшего — кнопка с головой. */
export async function openMenu(page) {
  const user = await getSessionUser(page);
  if (user) {
    await page.locator('header button[aria-haspopup="menu"]').click();
  } else {
    await page.locator('header button[aria-label="Открыть меню"]').click();
  }
  await page.waitForFunction(() => {
    const aside = document.querySelector('aside[aria-label="Меню сайта"]');
    return aside?.getAttribute("aria-hidden") === "false";
  });
  await page.waitForTimeout(320);
}

export async function closeMenu(page) {
  await page.locator('aside[aria-label="Меню сайта"] button[aria-label="Закрыть меню"]').click();
  await page.waitForFunction(() => {
    const aside = document.querySelector('aside[aria-label="Меню сайта"]');
    return aside?.getAttribute("aria-hidden") === "true";
  });
  await page.waitForTimeout(320);
}

/** Открывает панель уведомлений из колокольчика в шапке. */
export async function openNotifications(page) {
  const bell = page.locator('header button[aria-label="Уведомления"]');
  await bell.click();
  await page.waitForFunction(() => {
    const button = document.querySelector('header button[aria-label="Уведомления"]');
    return button?.getAttribute("aria-expanded") === "true";
  });
  await page.waitForTimeout(500);
}

/** Переход по нижним вкладкам профиля (Обзор / Стена / Аудио / Фото / Друзья). */
export async function navigateProfileTab(page, title) {
  const nav = page.locator('nav[aria-label="Разделы профиля"]');
  await nav.waitFor({ state: "visible" });
  const link = nav.locator(`a[title="${title}"]`);
  const href = await link.getAttribute("href");
  const targetPath = new URL(href, page.url()).pathname;
  const currentPath = new URL(page.url()).pathname;

  await link.click();
  if (targetPath !== currentPath) {
    // Dev-сервер компилирует маршрут при первом переходе — ждём именно URL,
    // а не фиксированную паузу.
    await page.waitForURL((url) => url.pathname === targetPath, { timeout: 30_000 });
  }
  await page.waitForLoadState("domcontentloaded");
  await waitForFonts(page);
  await page.waitForTimeout(150);
}

/**
 * Открывает лайтбокс фото из /gallery (по индексу, 0 = первое) и ждёт
 * загрузку комментариев для залогиненного зрителя.
 */
export async function openLightbox(page, { index = 0 } = {}) {
  await gotoAndSettle(page, "/gallery", { waitFor: "main" });
  const photos = page.locator('main button[aria-label]');
  await photos.nth(index).waitFor({ state: "visible", timeout: 20_000 });
  await photos.nth(index).click();
  await page.locator('button[aria-label="Закрыть"]').first().waitFor({ state: "visible" });
  const title = page.locator('div.fixed.inset-0.z-\\[70\\] aside h3').first();
  if (await title.count()) {
    await page
      .waitForFunction(
        () => {
          const h = document.querySelector('div.fixed.inset-0.z-\\[70\\] aside h3');
          return !!h && /Комментарии \(\d+\)/.test(h.textContent ?? "");
        },
        null,
        { timeout: 20_000 }
      )
      .catch(() => {
        console.warn("warning: комментарии в лайтбоксе не догрузились за 20 с");
      });
  }
  await page.waitForTimeout(300);
}

/** Пользователь из /api/auth/session, либо null для гостя. */
export async function getSessionUser(page) {
  return page.evaluate(async () => {
    const res = await fetch("/api/auth/session", { cache: "no-store" });
    if (!res.ok) return null;
    const data = await res.json().catch(() => null);
    return data?.user ?? null;
  });
}

/** Короткая сводка состояния страницы для metrics.json. */
export async function pageSummary(page) {
  return page.evaluate(() => {
    const root = document.documentElement;
    const body = document.body;
    const rootStyle = getComputedStyle(root);
    const bodyStyle = getComputedStyle(body);
    return {
      url: location.href,
      title: document.title,
      innerWidth: window.innerWidth,
      innerHeight: window.innerHeight,
      devicePixelRatio: window.devicePixelRatio,
      clientWidth: root.clientWidth,
      scrollWidth: root.scrollWidth,
      scrollHeight: root.scrollHeight,
      scrollX: window.scrollX,
      scrollY: window.scrollY,
      readyState: document.readyState,
      hydrated: window.__mcHydrated === true,
      html: {
        fontSize: rootStyle.fontSize,
        background: rootStyle.backgroundColor,
        color: rootStyle.color,
        fontFamily: rootStyle.fontFamily,
        overflow: rootStyle.overflow,
      },
      body: {
        backgroundColor: bodyStyle.backgroundColor,
        backgroundImage: bodyStyle.backgroundImage,
        color: bodyStyle.color,
        fontFamily: bodyStyle.fontFamily,
        paddingLeft: bodyStyle.paddingLeft,
        paddingRight: bodyStyle.paddingRight,
        paddingTop: bodyStyle.paddingTop,
        paddingBottom: bodyStyle.paddingBottom,
        overflow: bodyStyle.overflow,
      },
      localStorage: (() => {
        try {
          return { ...localStorage };
        } catch {
          return {};
        }
      })(),
    };
  });
}

/** Пишет JSON с метриками в папку скрина. */
export function writeJson(file, data) {
  fs.mkdirSync(path.dirname(file), { recursive: true });
  fs.writeFileSync(file, `${JSON.stringify(data, null, 2)}\n`);
}
