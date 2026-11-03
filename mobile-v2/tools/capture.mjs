#!/usr/bin/env node
/**
 * Снимает эталонные скриншоты и метрики живой вёрстки для мобильных спек.
 *
 *   node mobile-v2/tools/capture.mjs                 # все четыре экрана
 *   node mobile-v2/tools/capture.mjs home menu       # только выбранные
 *   node mobile-v2/tools/capture.mjs --force-auth    # перелогиниться (осторожно, лимит 10/10мин)
 *
 * На каждый экран:
 *   mobile-v2/specs/<screen>/site.png       — viewport 375x812 @2x
 *   mobile-v2/specs/<screen>/site-full.png  — вся страница
 *   mobile-v2/specs/<screen>/metrics.json   — computed CSS / rects / text
 *
 * Вторичные состояния (гость/вошедший) получают суффикс: site-user.png,
 * site-guest.png и metrics-<state>.json.
 */
import fs from "node:fs";
import path from "node:path";
import { chromium } from "playwright";
import { assertSiteUp, ensureAuthState } from "./lib/auth.mjs";
import {
  AUTH_STATE_PATH,
  BASE_URL,
  SPECS_DIR,
  screenDir,
} from "./lib/config.mjs";
import { createContext, openPage, writeJson } from "./lib/device.mjs";
import { SCREENS } from "./screens/index.mjs";

const forceAuth = process.argv.includes("--force-auth");
const requested = process.argv.slice(2).filter((v) => !v.startsWith("--") && v !== "all");

const selected = requested.length
  ? SCREENS.filter((screen) => requested.includes(screen.name))
  : SCREENS;

if (selected.length === 0) {
  console.error(`Неизвестный экран. Доступны: ${SCREENS.map((s) => s.name).join(", ")}`);
  process.exit(2);
}

await assertSiteUp();
const needsAuth = selected.some(
  (screen) => screen.requiresAuth ?? screen.states.includes("user")
);
if (needsAuth) {
  await ensureAuthState({ force: forceAuth });
}

// По умолчанию headless Chromium скрывает все скроллбары флагом
// --hide-scrollbars. Для экранов с внутренней горизонтальной прокруткой
// (stats) его отключаем, а скроллбар документа прячем отдельным CSS.
const needsVisibleScrollbars = selected.some((screen) => screen.showScrollbars);
const browser = await chromium.launch({
  headless: true,
  ...(needsVisibleScrollbars ? { ignoreDefaultArgs: ["--hide-scrollbars"] } : {}),
});
const summaryPath = path.join(SPECS_DIR, "capture-summary.json");
let previousSummary = {};
try {
  previousSummary = JSON.parse(fs.readFileSync(summaryPath, "utf8"));
} catch {
  previousSummary = {};
}
const selectedKeys = new Set(
  selected.flatMap((screen) => screen.states.map((state) => `${screen.name}:${state}`))
);
const summary = {
  baseURL: BASE_URL,
  viewport: { width: 375, height: 812, deviceScaleFactor: 2 },
  capturedAt: new Date().toISOString(),
  // Не теряем записи предыдущих экранов при частичном прогоне.
  screens: (previousSummary.screens ?? []).filter(
    (entry) => !selectedKeys.has(`${entry.name}:${entry.state}`)
  ),
};

try {
  for (const screen of selected) {
    const outDir = screenDir(screen.name);
    fs.mkdirSync(outDir, { recursive: true });
    for (const state of screen.states) {
      const storageState = state === "guest" ? undefined : AUTH_STATE_PATH;
      const context = await createContext(browser, { storageState });
      const page = await openPage(context);
      try {
        console.log(`\n▶ ${screen.name} (${state}) → ${path.relative(process.cwd(), outDir)}`);
        const result = await screen.run({ page, outDir, state });
        summary.screens.push({
          name: screen.name,
          route: result.route ?? screen.route,
          state,
          primary: state === screen.primary,
          ...result,
        });
        if (result.screenshots?.viewport) {
          console.log(`  ✓ ${path.relative(process.cwd(), result.screenshots.viewport)}`);
        }
        if (result.screenshots?.full) {
          console.log(`  ✓ ${path.relative(process.cwd(), result.screenshots.full)}`);
        }
        if (result.screenshots?.scrolled) {
          console.log(`  ✓ ${path.relative(process.cwd(), result.screenshots.scrolled)}`);
        }
        console.log(`  ✓ ${path.relative(process.cwd(), result.metricsFile)} (${result.blocks} блоков)`);
      } finally {
        await context.close();
      }
    }
  }
} finally {
  await browser.close();
}

writeJson(summaryPath, summary);
console.log(`\nГотово. Сводка: ${path.relative(process.cwd(), summaryPath)}`);
