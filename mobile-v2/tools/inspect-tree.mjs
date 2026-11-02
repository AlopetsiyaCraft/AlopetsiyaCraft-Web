#!/usr/bin/env node
/**
 * Печатает дерево DOM с координатами и видимым текстом.
 *
 *   node mobile-v2/tools/inspect-tree.mjs --url / --depth 4
 *   node mobile-v2/tools/inspect-tree.mjs --url /profile --auth --depth 3
 */
import { chromium } from "playwright";
import { assertSiteUp, ensureAuthState } from "./lib/auth.mjs";
import { AUTH_STATE_PATH } from "./lib/config.mjs";
import { createContext, gotoAndSettle, openLightbox, openMenu, openPage, pageSummary } from "./lib/device.mjs";
import { inspectTree } from "./lib/inspect.mjs";

function arg(name, fallback = undefined) {
  const index = process.argv.indexOf(`--${name}`);
  if (index === -1) return fallback;
  const value = process.argv[index + 1];
  return value && !value.startsWith("--") ? value : true;
}

const url = String(arg("url", "/"));
const depth = Number(arg("depth", 4));
const max = Number(arg("max", 160));
const root = String(arg("root", "body"));
const withAuth = Boolean(arg("auth", false));
const withMenu = Boolean(arg("menu", false));
const withLightbox = Boolean(arg("lightbox", false));

await assertSiteUp();
if (withAuth) await ensureAuthState();

const browser = await chromium.launch({ headless: true });
try {
  const context = await createContext(browser, { storageState: withAuth ? AUTH_STATE_PATH : undefined });
  const page = await openPage(context);
  await gotoAndSettle(page, url);
  if (withMenu) await openMenu(page);
  if (withLightbox) await openLightbox(page);
  const summary = await pageSummary(page);
  console.log(
    `url=${summary.url}\nviewport=${summary.innerWidth}x${summary.innerHeight} dpr=${summary.devicePixelRatio} ` +
      `scroll=${summary.scrollWidth}x${summary.scrollHeight} hydrated=${summary.hydrated}`
  );
  console.log(await inspectTree(page, { maxDepth: depth, maxNodes: max, root }));
} finally {
  await browser.close();
}
