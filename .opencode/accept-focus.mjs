import { chromium } from "playwright";
import fs from "node:fs";
import path from "node:path";

const BASE = "http://127.0.0.1:3000";
const OUT = path.resolve(".opencode/reports/shots");
const browser = await chromium.launch({ headless: true });
const result = {};

const rect = (b) => ({ x: +b.x.toFixed(1), y: +b.y.toFixed(1), width: +b.width.toFixed(1), height: +b.height.toFixed(1), right: +b.right.toFixed(1), bottom: +b.bottom.toFixed(1) });

for (const size of [{ w: 375, h: 812 }, { w: 768, h: 1024 }, { w: 1280, h: 800 }]) {
  const ctx = await browser.newContext({ viewport: { width: size.w, height: size.h }, deviceScaleFactor: 1, locale: "ru-RU" });
  const page = await ctx.newPage();
  const k = String(size.w);
  result[k] = {};

  // ---- shop ----
  await page.goto(BASE + "/shop", { waitUntil: "load" });
  await page.waitForSelector("main article");
  await page.waitForTimeout(500);
  result[k].shop = await page.evaluate(() => {
    const r = (el) => { const b = el.getBoundingClientRect(); return { x: +b.x.toFixed(1), y: +b.y.toFixed(1), width: +b.width.toFixed(1), height: +b.height.toFixed(1), right: +b.right.toFixed(1), bottom: +b.bottom.toFixed(1) }; };
    const article = document.querySelector("main article");
    const price = [...article.querySelectorAll("span")].find((el) => /^\s*[\d\s.,]+\s*BLD\s*$/i.test(el.textContent || ""));
    const cta = article.querySelector("a.mc-btn, button.mc-btn");
    const ab = r(article), pb = price ? r(price) : null, cb = cta ? r(cta) : null;
    const inView = (b) => !!b && b.y >= 0 && b.bottom <= window.innerHeight + 0.5 && b.x >= 0 && b.right <= window.innerWidth + 0.5;
    const topAtCta = cb ? document.elementFromPoint(cb.x + cb.width / 2, cb.y + cb.height / 2) : null;
    return {
      title: (article.querySelector("h2,h3")?.textContent || "").trim(),
      article: ab, price: pb, priceText: price?.textContent.trim(),
      cta: cb, ctaText: cta?.textContent.trim(), ctaTag: cta?.tagName,
      articleInView: inView(ab), priceInView: inView(pb), ctaInView: inView(cb),
      firstProductFullyVisible: inView(ab) && inView(pb) && inView(cb),
      ctaTopElementIsCta: !!topAtCta && (topAtCta === cta || cta.contains(topAtCta)),
    };
  });

  // ---- stats ----
  await page.goto(BASE + "/stats", { waitUntil: "load" });
  await page.waitForSelector(".stats-scroll table");
  await page.waitForTimeout(400);
  result[k].stats = await page.evaluate(() => {
    const r = (el) => { const b = el.getBoundingClientRect(); return { x: +b.x.toFixed(1), y: +b.y.toFixed(1), width: +b.width.toFixed(1), height: +b.height.toFixed(1), right: +b.right.toFixed(1), bottom: +b.bottom.toFixed(1) }; };
    const sc = document.querySelector(".stats-scroll");
    const table = sc.querySelector("table");
    const ths = [...table.querySelectorAll("thead th")];
    const headerItems = [];
    for (const th of ths) {
      const target = th.querySelector("a") || th;
      headerItems.push({
        thFont: parseFloat(getComputedStyle(th).fontSize),
        textFont: parseFloat(getComputedStyle(target).fontSize),
        text: (th.textContent || "").trim().replace(/\s+/g, " "),
      });
    }
    const firstRow = table.querySelector("tbody tr");
    const playerCell = firstRow.querySelectorAll("td")[1];
    const before = { cell: r(playerCell), scroller: r(sc), scrollLeft: sc.scrollLeft };
    sc.scrollLeft = 300; void sc.offsetWidth;
    const after = { cell: r(playerCell), scroller: r(sc), scrollLeft: sc.scrollLeft };
    const hint = [...document.querySelectorAll("div")].find((el) => /^←?\s*прокрути\s*→?$/i.test((el.textContent || "").trim()));
    return {
      scroller: r(sc), table: { ...r(table), w: table.getBoundingClientRect().width },
      scrollWidth: sc.scrollWidth, clientWidth: sc.clientWidth,
      scrollable: sc.scrollWidth > sc.clientWidth + 2,
      hintVisible: !!hint && !!(hint.offsetWidth || hint.offsetHeight),
      hintText: hint ? hint.textContent.trim().replace(/\s+/g, " ") : null,
      headerItems,
      minHeaderTextFont: Math.min(...headerItems.map((h) => h.textFont)),
      maxHeaderTextFont: Math.max(...headerItems.map((h) => h.textFont)),
      before, after,
      stickyPinnedAfterScroll: after.scrollLeft === 300 && Math.abs(after.cell.x - after.scroller.x) <= 1.5,
      stickyCellStillAtScrollerLeft: after.cell.x <= after.scroller.x + 1.5,
      anchors: [...playerCell.querySelectorAll("a")].map((a) => ({ aria: a.getAttribute("aria-label"), text: a.textContent.trim(), href: a.getAttribute("href") })),
      otherInteractive: playerCell.querySelectorAll("button,[role=link],[onclick]").length,
      tdTagCount: playerCell.querySelectorAll("a,p,span,button").length,
    };
  });

  // ---- home ----
  await page.goto(BASE + "/", { waitUntil: "load" });
  await page.waitForTimeout(1800);
  result[k].home = await page.evaluate(() => {
    const r = (el) => { const b = el.getBoundingClientRect(); return { x: +b.x.toFixed(1), y: +b.y.toFixed(1), width: +b.width.toFixed(1), height: +b.height.toFixed(1), right: +b.right.toFixed(1), bottom: +b.bottom.toFixed(1) }; };
    const visible = (el) => { const cs = getComputedStyle(el); const b = el.getBoundingClientRect(); return cs.display !== "none" && cs.visibility !== "hidden" && b.width > 0 && b.height > 0; };
    const dt = [...document.querySelectorAll("dt")].find((x) => /Сейчас в сети/i.test(x.textContent || ""));
    const heroDd = dt ? dt.parentElement.querySelector("dd") : null;
    const panelHead = [...document.querySelectorAll(".mc-head")].find((h) => /Игроки/.test(h.textContent || ""));
    const panelRight = panelHead ? panelHead.querySelector(":scope > span:last-child") : null;
    const panelNumbers = panelHead ? [...panelHead.querySelectorAll("*")].filter((e) => e.children.length === 0 && /\d/.test(e.textContent || "")).map((e) => e.textContent.trim()) : [];
    const chips = [...document.querySelectorAll(".mc-chip")].filter(visible).map((el) => (el.textContent || "").trim().replace(/\s+/g, " "));
    const hero = document.querySelector("main section");
    const heroChips = hero ? [...hero.querySelectorAll(".mc-chip")].filter(visible).map((el) => el.textContent.trim()) : [];
    const bodyText = document.body.innerText;
    return {
      heroOnlineLabel: dt?.textContent.trim(), heroOnlineValue: heroDd?.textContent.trim(),
      playersPanelHeadText: panelHead?.textContent.trim().replace(/\s+/g, " "),
      playersPanelNumbers: panelNumbers,
      onlineOccurrences: (bodyText.match(/в сети/gi) || []).length,
      heroOnlineRects: heroDd ? r(heroDd) : null,
      playersPanelRect: panelHead ? r(panelHead) : null,
      chips, heroChips,
      statusBlockPresent: /Сервер принимает игроков/.test(bodyText),
      copyIpButtons: [...document.querySelectorAll("button")].filter((b) => /Скопировать IP/.test(b.getAttribute("title") || "")).length,
      ipTexts: [...document.querySelectorAll("body *")].filter((el) => el.children.length === 0 && /\b\d{1,3}(?:\.\d{1,3}){3}(?::\d+)?\b/.test(el.textContent || "")).map((el) => el.textContent.trim()),
      duplicateCounters: {
        playersHero: [...document.querySelectorAll("dt")].find((x) => /^Игроков$/.test(x.textContent.trim()))?.parentElement.querySelector("dd")?.textContent.trim(),
        achievements: [...document.querySelectorAll("dt")].find((x) => /^Достижений$/.test(x.textContent.trim()))?.parentElement.querySelector("dd")?.textContent.trim(),
      },
    };
  });
  // scroll to players panel and capture proof of duplicate online (if present)
  const panel = await page.$(".mc-head");
  await page.evaluate(() => {
    const h = [...document.querySelectorAll(".mc-head")].find((x) => /Игроки/.test(x.textContent || ""));
    if (h) h.scrollIntoView({ block: "center" });
  });
  await page.waitForTimeout(300);
  await page.screenshot({ path: path.join(OUT, `accept-home-${k}-online-panel.png`) });

  // ---- gallery ----
  await page.goto(BASE + "/gallery", { waitUntil: "load" });
  await page.waitForFunction(() => document.querySelectorAll("main .grid > button").length > 0 || /Фото пока нет/.test(document.querySelector("main")?.innerText || ""), { timeout: 15000 }).catch(() => {});
  await page.waitForTimeout(500);
  result[k].gallery = await page.evaluate(() => {
    const cards = [...document.querySelectorAll("main .grid > button")];
    const radii = cards.map((c) => getComputedStyle(c).borderTopLeftRadius);
    const texts = (document.querySelector("main")?.innerText || "").split("\n").map((s) => s.trim()).filter(Boolean);
    return {
      cards: cards.length,
      radii: [...new Set(radii)],
      anyRoundedCard: radii.some((x) => (parseFloat(x) || 0) > 0),
      visibleTexts: texts.slice(0, 14),
      hintLike: texts.filter((t) => /нажми|клик|подсказ|открой|смотри/i.test(t)),
      titleAttrs: [...document.querySelectorAll("main [title]")].map((e) => e.getAttribute("title")),
      tooltips: [...document.querySelectorAll("main [data-tooltip], main [role=tooltip]")].length,
    };
  });

  await ctx.close();
}
await browser.close();
fs.writeFileSync(".opencode/reports/accept-focus.json", JSON.stringify(result, null, 2));
console.log(JSON.stringify(result, null, 2));
