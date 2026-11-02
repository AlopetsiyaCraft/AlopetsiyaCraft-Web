import { chromium } from "playwright";
import fs from "node:fs";
import path from "node:path";

const BASE = process.env.E2E_BASE_URL ?? "http://127.0.0.1:3000";
const OUT = path.resolve(".opencode/reports/shots");
fs.mkdirSync(OUT, { recursive: true });

const SIZES = [
  { w: 375, h: 812 },
  { w: 768, h: 1024 },
  { w: 1280, h: 800 },
];
const PAGES = [
  { key: "home", url: "/" },
  { key: "market", url: "/market" },
  { key: "shop", url: "/shop" },
  { key: "stats", url: "/stats" },
  { key: "gallery", url: "/gallery" },
];

const out = { base: BASE, startedAt: new Date().toISOString(), sizes: [], results: {}, errors: [] };

const rect = (r) =>
  r && { x: +r.x.toFixed(1), y: +r.y.toFixed(1), width: +r.width.toFixed(1), height: +r.height.toFixed(1), right: +r.right.toFixed(1), bottom: +r.bottom.toFixed(1) };

async function common(page) {
  return page.evaluate(() => {
    const vw = window.innerWidth;
    const all = [...document.querySelectorAll("body *")];
    const offenders = [];
    for (const el of all) {
      const cs = getComputedStyle(el);
      if (cs.position === "fixed") continue;
      const r = el.getBoundingClientRect();
      if (r.width === 0 && r.height === 0) continue;
      if (r.right > vw + 1) {
        offenders.push({
          tag: el.tagName.toLowerCase(),
          cls: (el.className && String(el.className).slice(0, 90)) || "",
          right: +r.right.toFixed(1),
          width: +r.width.toFixed(1),
          text: (el.textContent || "").trim().slice(0, 60),
        });
      }
    }
    return {
      innerWidth: vw,
      innerHeight: window.innerHeight,
      docScrollWidth: document.documentElement.scrollWidth,
      bodyScrollWidth: document.body.scrollWidth,
      docClientWidth: document.documentElement.clientWidth,
      overflow: document.documentElement.scrollWidth > vw + 1,
      horizontalScrollbar: window.innerWidth - document.documentElement.clientWidth,
      offenders: offenders.slice(0, 10),
      offenderCount: offenders.length,
    };
  });
}

async function openPage(browser, url, size) {
  const ctx = await browser.newContext({
    viewport: { width: size.w, height: size.h },
    deviceScaleFactor: 1,
    locale: "ru-RU",
    timezoneId: "Europe/Moscow",
  });
  const page = await ctx.newPage();
  const consoleErrors = [];
  page.on("console", (m) => {
    if (m.type() === "error") consoleErrors.push(m.text().slice(0, 300));
  });
  page.on("pageerror", (e) => consoleErrors.push("pageerror: " + String(e).slice(0, 300)));
  const resp = await page.goto(BASE + url, { waitUntil: "load", timeout: 30000 });
  await page.evaluate(() => document.fonts.ready).catch(() => {});
  return { ctx, page, consoleErrors, status: resp?.status() ?? null };
}

const browser = await chromium.launch({ headless: true });

for (const size of SIZES) {
  const widthKey = String(size.w);
  const sizeResult = { ...size, pages: {} };
  out.sizes.push(sizeResult);

  for (const p of PAGES) {
    const { ctx, page, status, consoleErrors } = await openPage(browser, p.url, size);
    const shot = path.join(OUT, `accept-${p.key}-${widthKey}.png`);
    const res = { url: p.url, httpStatus: status, screenshot: shot, consoleErrors };
    try {
      // Broad settle: page-specific readiness below, then one frame.
      await page.waitForSelector("main", { timeout: 15000 });
      await page.waitForTimeout(600);

      if (p.key === "market") {
        await page.waitForSelector('input[name="q"]', { timeout: 10000 });
        res.market = await page.evaluate(() => {
          const r = (el) => {
            const b = el.getBoundingClientRect();
            return { x: +b.x.toFixed(1), y: +b.y.toFixed(1), width: +b.width.toFixed(1), height: +b.height.toFixed(1), right: +b.right.toFixed(1), bottom: +b.bottom.toFixed(1) };
          };
          const input = document.querySelector('input[name="q"]');
          const form = input.closest("form");
          const btn = [...form.querySelectorAll("button")].find((b) => /Найти/.test(b.textContent));
          const group = document.querySelector('[role="group"][aria-label="Сортировка"]');
          const ib = r(input), bb = r(btn), fb = r(form), gb = r(group);
          const inter = (a, b) =>
            Math.max(0, Math.min(a.right, b.right) - Math.max(a.x, b.x)) *
            Math.max(0, Math.min(a.bottom, b.bottom) - Math.max(a.y, b.y));
          const cx = bb.x + bb.width / 2, cy = bb.y + bb.height / 2;
          const topEl = document.elementFromPoint(cx, cy);
          const topIsButton = !!topEl && (topEl === btn || btn.contains(topEl));
          return {
            input: ib,
            form: fb,
            button: bb,
            sorts: gb,
            buttonSortsOverlapPx2: +inter(bb, gb).toFixed(1),
            formSortsOverlapPx2: +inter(fb, gb).toFixed(1),
            buttonInsideViewport: bb.x >= 0 && bb.right <= window.innerWidth + 0.5 && bb.y >= 0 && bb.bottom <= window.innerHeight + 0.5,
            buttonTopElement: topIsButton ? "button" : (topEl ? `${topEl.tagName.toLowerCase()}.${String(topEl.className).slice(0, 60)}` : "none"),
            buttonTopIsButton: topIsButton,
            sortsTop: gb.y,
            formBottom: fb.bottom,
            sortsOnOwnRow: gb.y >= fb.bottom - 1,
            inputText: input.value,
          };
        });
      }

      if (p.key === "shop") {
        await page.waitForSelector("main article", { timeout: 15000 });
        res.shop = await page.evaluate(() => {
          const r = (el) => {
            const b = el.getBoundingClientRect();
            return { x: +b.x.toFixed(1), y: +b.y.toFixed(1), width: +b.width.toFixed(1), height: +b.height.toFixed(1), right: +b.right.toFixed(1), bottom: +b.bottom.toFixed(1) };
          };
          const article = document.querySelector("main article");
          const priceEl = [...article.querySelectorAll("span,div,p")].find(
            (el) => /^\s*[\d\s.,]+\s*BLD\s*$/i.test(el.textContent || "") && el.children.length === 0
          );
          const buy = article.querySelector("button");
          const wheel = document.querySelector("main details");
          const ab = r(article), pb = priceEl ? r(priceEl) : null, bb = buy ? r(buy) : null, wb = wheel ? r(wheel) : null;
          const inView = (b) => b && b.y >= 0 && b.bottom <= window.innerHeight + 0.5;
          return {
            articleTitle: (article.querySelector("h2,h3")?.textContent || "").trim().slice(0, 80),
            article: ab,
            price: pb,
            priceText: priceEl ? priceEl.textContent.trim() : null,
            buyButton: bb,
            buyButtonText: buy ? buy.textContent.trim().replace(/\s+/g, " ").slice(0, 80) : null,
            wheelSummary: wheel ? r(wheel) : null,
            articleInViewport: inView(ab),
            priceInViewport: inView(pb),
            buyButtonInViewport: inView(bb),
            firstProductFullyVisible: inView(ab) && inView(pb) && inView(bb),
          };
        });
      }

      if (p.key === "stats") {
        await page.waitForSelector(".stats-scroll table", { timeout: 15000 });
        res.stats = await page.evaluate(() => {
          const r = (el) => {
            const b = el.getBoundingClientRect();
            return { x: +b.x.toFixed(1), y: +b.y.toFixed(1), width: +b.width.toFixed(1), height: +b.height.toFixed(1), right: +b.right.toFixed(1), bottom: +b.bottom.toFixed(1) };
          };
          const scroller = document.querySelector(".stats-scroll");
          const table = scroller.querySelector("table");
          const ths = [...table.querySelectorAll("thead th")];
          const headerFonts = ths.map((th) => parseFloat(getComputedStyle(th).fontSize));
          const hintEl = [...document.querySelectorAll("div")].find((el) => /прокрути/i.test(el.textContent || "") && el.children.length <= 5 && (el.textContent || "").trim().length < 40);
          const hintVisible = !!hintEl && !!(hintEl.offsetWidth || hintEl.offsetHeight || hintEl.getClientRects().length);
          const firstRow = table.querySelector("tbody tr");
          const playerCell = firstRow.querySelectorAll("td")[1];
          const before = {
            scroller: r(scroller),
            playerCell: r(playerCell),
            scrollLeft: scroller.scrollLeft,
          };
          scroller.scrollLeft = 300;
          // force layout read after assignment
          void scroller.offsetWidth;
          const after = {
            scroller: r(scroller),
            playerCell: r(playerCell),
            scrollLeft: scroller.scrollLeft,
          };
          const anchors = [...playerCell.querySelectorAll("a")].map((a) => ({
            text: (a.textContent || "").trim().slice(0, 40),
            aria: a.getAttribute("aria-label"),
            href: a.getAttribute("href"),
            rect: r(a),
          }));
          const otherInteractive = [...playerCell.querySelectorAll("button,[role=link],[onclick]")].length;
          return {
            scroller: r(scroller),
            table: r(table),
            scrollWidth: scroller.scrollWidth,
            clientWidth: scroller.clientWidth,
            scrollable: scroller.scrollWidth > scroller.clientWidth + 2,
            hintText: hintEl ? hintEl.textContent.trim().replace(/\s+/g, " ") : null,
            hintVisible,
            headerFontSizes: headerFonts,
            minHeaderFontSize: Math.min(...headerFonts),
            allHeadersAbove9px: headerFonts.every((f) => f > 9),
            userSelect: getComputedStyle(scroller).userSelect,
            before,
            after,
            stickyStayed: Math.abs(after.playerCell.x - before.playerCell.x) <= 1 && after.playerCell.x <= after.scroller.x + 1,
            playerCellAnchors: anchors,
            playerCellAnchorCount: anchors.length,
            playerCellOtherInteractive: otherInteractive,
            playerCellHtmlSnippet: playerCell.innerHTML.slice(0, 500),
          };
        });
        await page.screenshot({ path: path.join(OUT, `accept-stats-${widthKey}-scrolled.png`) });
        // reset scroll for the main viewport screenshot
        await page.evaluate(() => {
          const s = document.querySelector(".stats-scroll");
          if (s) s.scrollLeft = 0;
        });
        await page.waitForTimeout(150);
      }

      if (p.key === "home") {
        await page.waitForTimeout(1200); // client panels (players/chat/season) hydrate
        res.home = await page.evaluate(() => {
          const visible = (el) => {
            const cs = getComputedStyle(el);
            const b = el.getBoundingClientRect();
            return cs.display !== "none" && cs.visibility !== "hidden" && b.width > 0 && b.height > 0;
          };
          const text = document.body.innerText;
          const onlineMatches = [...text.matchAll(/(\d[\d\s.,]*)\s*в сети/gi)].map((m) => ({
            raw: m[0].trim(),
            number: m[1].trim(),
          }));
          const hero = document.querySelector("main section");
          const chips = [...document.querySelectorAll(".mc-chip")].filter(visible).map((el) => (el.textContent || "").trim().replace(/\s+/g, " "));
          const heroChips = hero ? [...hero.querySelectorAll(".mc-chip")].filter(visible).map((el) => el.textContent.trim()) : [];
          const statusBlock = /Сервер принимает игроков/.test(text);
          const ipButtons = [...document.querySelectorAll("button")].filter((b) => /Скопировать IP/.test(b.getAttribute("title") || "") || /скопир/i.test(b.textContent || ""));
          const serverIpInstances = [...document.querySelectorAll("body *")].filter((el) => el.children.length === 0 && /(?:[a-z0-9-]+\.)+(?:ru|com|net|org|io)(?::\d+)?/i.test(el.textContent || "")).map((el) => el.textContent.trim());
          const heroOnlineLabel = [...document.querySelectorAll("dt")].find((dt) => /Сейчас в сети/i.test(dt.textContent || ""));
          const heroOnlineValue = heroOnlineLabel ? heroOnlineLabel.parentElement.querySelector("dd")?.textContent.trim() : null;
          const summary = { onlineMatches, heroOnlineValue, chips, heroChips, statusBlock, ipButtons: ipButtons.length, serverIpInstances };
          return summary;
        });
      }

      if (p.key === "gallery") {
        // wait for cards or an explicit empty/error state
        await page
          .waitForFunction(
            () =>
              document.querySelectorAll("main .grid > button").length > 0 ||
              /Фото пока нет|Не удалось загрузить/.test(document.querySelector("main")?.innerText || ""),
            { timeout: 15000 }
          )
          .catch(() => {});
        await page.waitForTimeout(500);
        res.gallery = await page.evaluate(() => {
          const visible = (el) => {
            const cs = getComputedStyle(el);
            const b = el.getBoundingClientRect();
            return cs.display !== "none" && cs.visibility !== "hidden" && b.width > 0 && b.height > 0;
          };
          const cards = [...document.querySelectorAll("main .grid > button")].filter(visible);
          const radii = cards.map((c) => parseFloat(getComputedStyle(c).borderRadius) || 0);
          const descendantsRounded = [];
          for (const c of cards) {
            for (const el of [c, ...c.querySelectorAll("*")]) {
              const br = getComputedStyle(el).borderTopLeftRadius;
              const v = parseFloat(br) || 0;
              if (v > 0 && descendantsRounded.length < 10) {
                descendantsRounded.push({ tag: el.tagName.toLowerCase(), cls: String(el.className || "").slice(0, 80), radius: br });
              }
            }
          }
          const mainText = document.querySelector("main")?.innerText || "";
          const hintPhrases = ["Нажми", "нажми", "подсказ", "Подсказ", "кликни", "Кликни"];
          const hintTexts = hintPhrases.filter((h) => mainText.includes(h));
          const titles = [...document.querySelectorAll("main [title]")].map((el) => el.getAttribute("title"));
          const empty = /Фото пока нет/.test(mainText);
          const error = /Не удалось загрузить/.test(mainText);
          const firstCard = cards[0];
          const cardRadius = firstCard ? getComputedStyle(firstCard).borderRadius : null;
          return {
            cardCount: cards.length,
            empty,
            error,
            cardRadii: radii.slice(0, 12),
            allCardRadiiZero: radii.every((x) => x === 0),
            roundedDescendantCount: descendantsRounded.length,
            roundedDescendants: descendantsRounded,
            cardRadius,
            hintTexts,
            titles,
            firstCardHtml: firstCard ? firstCard.outerHTML.slice(0, 400) : null,
          };
        });
      }

      res.common = await common(page);
      await page.screenshot({ path: shot, fullPage: false });
      const buf = fs.readFileSync(shot);
      res.screenshotBytes = buf.length;
    } catch (e) {
      res.fatal = String(e && e.stack ? e.stack : e).slice(0, 1500);
      out.errors.push({ page: p.key, width: size.w, error: res.fatal });
      try {
        await page.screenshot({ path: shot, fullPage: false });
        res.screenshot = shot;
      } catch {}
    }
    sizeResult.pages[p.key] = res;
    await ctx.close();
  }
}

await browser.close();
out.finishedAt = new Date().toISOString();
fs.writeFileSync(".opencode/reports/accept-measurements.json", JSON.stringify(out, null, 2));
console.log(JSON.stringify(out, null, 2));
