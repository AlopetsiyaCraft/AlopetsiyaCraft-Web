#!/usr/bin/env node
/**
 * Дамп computed CSS для выбранных элементов — то, по чему пишется спека.
 *
 *   node mobile-v2/tools/dump-css.mjs --url /auth/login \
 *     --selector "panel=.mc-panel" --selector "submit=form button[type=submit]"
 *   node mobile-v2/tools/dump-css.mjs --url / --auth --selector "header=.mc-site-header" --json
 *
 * Формат --selector: "ключ=css-селектор" (ключ нужен только для читаемого вывода).
 * --pseudo ::before — снять стили псевдоэлемента у всех селекторов.
 */
import fs from "node:fs";
import path from "node:path";
import { chromium } from "playwright";
import { assertSiteUp, ensureAuthState } from "./lib/auth.mjs";
import { AUTH_STATE_PATH } from "./lib/config.mjs";
import { createContext, gotoAndSettle, openPage, pageSummary } from "./lib/device.mjs";
import { dumpSelectors, printDump } from "./lib/inspect.mjs";

function arg(name, fallback = undefined) {
  const index = process.argv.indexOf(`--${name}`);
  if (index === -1) return fallback;
  const value = process.argv[index + 1];
  return value && !value.startsWith("--") ? value : true;
}

function argAll(name) {
  const values = [];
  process.argv.forEach((value, index) => {
    if (value === `--${name}` && process.argv[index + 1] && !process.argv[index + 1].startsWith("--")) {
      values.push(process.argv[index + 1]);
    }
  });
  return values;
}

const url = String(arg("url", "/"));
const withAuth = Boolean(arg("auth", false));
const pseudo = arg("pseudo", null);
const asJson = Boolean(arg("json", false));
const out = arg("out", null);
const rawSelectors = argAll("selector");
if (rawSelectors.length === 0) {
  console.error("Нужен хотя бы один --selector \"ключ=css-селектор\"");
  process.exit(2);
}

const selectors = rawSelectors.map((raw, index) => {
  const eq = raw.indexOf("=");
  if (eq === -1) return { key: `el${index + 1}`, selector: raw, pseudo: pseudo || null };
  return { key: raw.slice(0, eq), selector: raw.slice(eq + 1), pseudo: pseudo || null };
});

await assertSiteUp();
if (withAuth) {
  // В JSON-режиме служебный лог входа не должен попадать в stdout.
  await ensureAuthState({ log: asJson ? (...args) => console.error(...args) : console.log });
}

const browser = await chromium.launch({ headless: true });
try {
  const context = await createContext(browser, { storageState: withAuth ? AUTH_STATE_PATH : undefined });
  const page = await openPage(context);
  await gotoAndSettle(page, url);
  const summary = await pageSummary(page);
  const results = await dumpSelectors(page, selectors);
  const payload = { url: summary.url, page: summary, elements: results };

  if (asJson) {
    const text = `${JSON.stringify(payload, null, 2)}\n`;
    if (typeof out === "string") {
      fs.mkdirSync(path.dirname(path.resolve(out)), { recursive: true });
      fs.writeFileSync(path.resolve(out), text);
      console.log(`written ${path.resolve(out)}`);
    } else {
      console.log(text);
    }
  } else {
    console.log(`url=${summary.url} viewport=${summary.innerWidth}x${summary.innerHeight} dpr=${summary.devicePixelRatio}`);
    printDump(results);
  }
} finally {
  await browser.close();
}
