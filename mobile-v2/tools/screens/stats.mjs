import path from "node:path";
import { captureBoth, captureViewport, gotoAndSettle, writeJson } from "../lib/device.mjs";
import { collectMetrics } from "../lib/inspect.mjs";

const TABLE = "main > section.mc-panel:nth-of-type(1)";
const COMPARE = "main > section.mc-panel:nth-of-type(2)";
const ACHIEVEMENTS = "main > section.mc-panel:nth-of-type(3)";

const BLOCKS = [
  { key: "header", selector: "header.mc-site-header", children: true },
  { key: "main", selector: "main" },
  { key: "title-block", selector: "main > div.flex.flex-wrap.items-end" },
  { key: "title", selector: "main h1" },

  { key: "table-panel", selector: TABLE },
  { key: "table-head", selector: `${TABLE} > .mc-head` },
  { key: "table-scroll", selector: `${TABLE} .stats-scroll`, text: false },
  { key: "table", selector: `${TABLE} table`, text: false },
  { key: "thead", selector: `${TABLE} thead`, text: false },
  { key: "tbody", selector: `${TABLE} tbody`, text: false },
  { key: "header-row", selector: `${TABLE} thead tr`, text: false },
  { key: "row-1", selector: `${TABLE} tbody tr:nth-child(1)`, text: false },
  { key: "row-2", selector: `${TABLE} tbody tr:nth-child(2)`, text: false },
  { key: "row-3", selector: `${TABLE} tbody tr:nth-child(3)`, text: false },
  { key: "row-6", selector: `${TABLE} tbody tr:nth-child(6)`, text: false },
  { key: "rank-1", selector: `${TABLE} tbody tr:nth-child(1) td:nth-child(1)` },
  { key: "rank-2", selector: `${TABLE} tbody tr:nth-child(2) td:nth-child(1)` },
  { key: "rank-3", selector: `${TABLE} tbody tr:nth-child(3) td:nth-child(1)` },
  { key: "player-1", selector: `${TABLE} tbody tr:nth-child(1) td:nth-child(2)` },
  { key: "player-6", selector: `${TABLE} tbody tr:nth-child(6) td:nth-child(2)` },
  { key: "viewer-chip", selector: `${TABLE} tbody tr:nth-child(6) .mc-chip` },
  { key: "active-header", selector: `${TABLE} thead th[aria-sort="descending"]` },

  { key: "compare-panel", selector: COMPARE },
  { key: "compare-head", selector: `${COMPARE} > .mc-head` },
  { key: "compare-form", selector: `${COMPARE} form` },
  { key: "compare-a", selector: `${COMPARE} select[name="a"]` },
  { key: "compare-b", selector: `${COMPARE} select[name="b"]` },
  { key: "compare-submit", selector: `${COMPARE} form button` },
  { key: "compare-grid", selector: `${COMPARE} > div.grid` },
  { key: "compare-legend", selector: `${COMPARE} > div.grid > div:first-child > div.mb-2` },
  { key: "compare-radar", selector: `${COMPARE} svg` },
  { key: "compare-stat-1", selector: `${COMPARE} > div.grid > div:nth-child(2) > div:nth-child(1)` },
  { key: "compare-stat-9", selector: `${COMPARE} > div.grid > div:nth-child(2) > div:nth-child(9)` },

  { key: "achievements-panel", selector: ACHIEVEMENTS },
  { key: "achievements-head", selector: `${ACHIEVEMENTS} > .mc-head` },
  { key: "achievements-grid", selector: `${ACHIEVEMENTS} > .grid` },
  { key: "achievement-1", selector: `${ACHIEVEMENTS} .grid > div:nth-child(1)`, children: true },
  { key: "achievement-8", selector: `${ACHIEVEMENTS} .grid > div:nth-child(8)` },
];

function round(n) {
  return Math.round(n * 100) / 100;
}

/** Точные метрики широкой таблицы: скролл, sticky-колонка, видимые столбцы. */
async function collectTable(page, viewerNickname) {
  return page.evaluate((viewer) => {
    const round = (n) => Math.round(n * 100) / 100;
    const rect = (el) => {
      const b = el.getBoundingClientRect();
      return {
        x: round(b.left),
        y: round(b.top + window.scrollY),
        width: round(b.width),
        height: round(b.height),
        viewportX: round(b.left),
        viewportY: round(b.top),
      };
    };
    const pick = (el, keys) => Object.fromEntries(keys.map((k) => [k, getComputedStyle(el)[k]]));

    const box = document.querySelector(".stats-scroll");
    const table = box.querySelector("table");
    const thead = table.tHead;
    const tbody = table.tBodies[0];
    const heads = [...thead.rows[0].cells];
    const rows = [...tbody.rows];
    const boxRect = box.getBoundingClientRect();
    const stickyHeader = heads.find((h) => getComputedStyle(h).position === "sticky");
    const stickyBody = rows[0]?.cells[1] ?? null;
    const stickyRect = stickyHeader.getBoundingClientRect();

    function visiblePx(el, isSticky) {
      const r = el.getBoundingClientRect();
      let left = Math.max(r.left, boxRect.left);
      // Sticky-колонка игрока перекрывает уехавшие под неё столбцы.
      if (!isSticky && box.scrollLeft > 0 && r.right > stickyRect.left && r.left < stickyRect.right) {
        left = Math.max(left, stickyRect.right);
      }
      const right = Math.min(r.right, boxRect.right);
      return Math.max(0, right - left);
    }

    const columns = heads.map((h, i) => {
      const link = h.querySelector("a");
      const isSticky = getComputedStyle(h).position === "sticky";
      const visible = visiblePx(h, isSticky);
      return {
        index: i,
        text: h.innerText.replace(/\s+/g, " ").trim(),
        offsetX: h.offsetLeft,
        rect: rect(h),
        width: round(h.getBoundingClientRect().width),
        sticky: isSticky,
        position: getComputedStyle(h).position,
        left: getComputedStyle(h).left,
        zIndex: getComputedStyle(h).zIndex,
        active: h.getAttribute("aria-sort") === "descending",
        ariaSort: h.getAttribute("aria-sort"),
        href: link?.getAttribute("href") ?? null,
        bg: getComputedStyle(h).backgroundColor,
        color: getComputedStyle(h).color,
        labelFontSize: getComputedStyle(link ?? h).fontSize,
        labelFontWeight: getComputedStyle(link ?? h).fontWeight,
        labelLineHeight: getComputedStyle(link ?? h).lineHeight,
        labelLetterSpacing: getComputedStyle(link ?? h).letterSpacing,
        labelColor: link ? getComputedStyle(link).color : null,
        visiblePx: round(visible),
        fullyVisible: visible >= h.getBoundingClientRect().width - 0.5,
      };
    });

    const rowData = rows.map((row, index) => {
      const playerCell = row.cells[1];
      const head = playerCell.querySelector("div.relative");
      const headInner = head?.querySelector("div.relative");
      const skinNode = head
        ? [...head.querySelectorAll("div")].find(
            (el) => getComputedStyle(el).backgroundImage !== "none"
          )
        : null;
      const name = playerCell.querySelector("a[class*='max-w']");
      const chip = playerCell.querySelector(".mc-chip");
      const activeIndex = columns.findIndex((c) => c.active);
      return {
        index,
        rank: row.cells[0].innerText.trim(),
        rect: rect(row),
        bg: getComputedStyle(row).backgroundColor,
        cells: [...row.cells].map((cell, i) => ({
          index: i,
          text: cell.innerText.replace(/\s+/g, " ").trim(),
          rect: rect(cell),
          position: getComputedStyle(cell).position,
          left: getComputedStyle(cell).left,
          zIndex: getComputedStyle(cell).zIndex,
          bg: getComputedStyle(cell).backgroundColor,
          color: getComputedStyle(cell).color,
          fontSize: getComputedStyle(cell).fontSize,
          fontWeight: getComputedStyle(cell).fontWeight,
          lineHeight: getComputedStyle(cell).lineHeight,
          textAlign: getComputedStyle(cell).textAlign,
          active: i === activeIndex,
        })),
        player: {
          head: head ? rect(head) : null,
          initial: headInner?.innerText.trim() || null,
          skinImage: skinNode ? getComputedStyle(skinNode).backgroundImage : null,
          name: name ? { rect: rect(name), text: name.innerText.trim() } : null,
          chip: chip
            ? {
                rect: rect(chip),
                text: chip.innerText.trim(),
                ...pick(chip, ["fontSize", "lineHeight", "color", "backgroundColor", "padding", "borderRadius"]),
              }
            : null,
        },
      };
    });

    const viewerRow = rowData.find(
      (row) => row.player.chip?.text.toLowerCase() === "ты" ||
        row.player.name?.text.toLowerCase() === (viewer ?? "").toLowerCase()
    );

    const scrollbarRules = [];
    for (const sheet of document.styleSheets) {
      let rules;
      try {
        rules = sheet.cssRules;
      } catch {
        continue;
      }
      for (const rule of rules) {
        if (rule.selectorText?.includes(".stats-scroll") && rule.selectorText.includes("scrollbar")) {
          scrollbarRules.push({ selector: rule.selectorText, css: rule.style.cssText });
        }
      }
    }

    return {
      box: rect(box),
      boxStyle: pick(box, [
        "overflowX",
        "overflowY",
        "overscrollBehaviorX",
        "scrollbarWidth",
        "height",
        "width",
      ]),
      clientWidth: box.clientWidth,
      clientHeight: box.clientHeight,
      scrollWidth: box.scrollWidth,
      scrollHeight: box.scrollHeight,
      scrollLeft: round(box.scrollLeft),
      maxScrollLeft: box.scrollWidth - box.clientWidth,
      offsetHeight: box.offsetHeight,
      table: {
        rect: rect(table),
        minWidth: getComputedStyle(table).minWidth,
        width: round(table.getBoundingClientRect().width),
        height: round(table.getBoundingClientRect().height),
      },
      headHeight: round(thead.getBoundingClientRect().height),
      bodyHeight: round(tbody.getBoundingClientRect().height),
      rowCount: rows.length,
      rowHeights: [...new Set(rows.map((r) => round(r.getBoundingClientRect().height)))],
      columns,
      visibleColumns: columns
        .filter((c) => c.visiblePx > 0)
        .map((c) => ({
          text: c.text,
          visiblePx: c.visiblePx,
          fullyVisible: c.fullyVisible,
          sticky: c.sticky,
        })),
      fullyVisibleColumns: columns.filter((c) => c.fullyVisible).map((c) => c.text),
      partiallyVisibleColumns: columns.filter((c) => c.visiblePx > 0 && !c.fullyVisible).map((c) => c.text),
      rows: rowData,
      viewerRow,
      sticky: {
        header: stickyHeader
          ? {
              rect: rect(stickyHeader),
              ...pick(stickyHeader, ["position", "left", "zIndex", "backgroundColor"]),
            }
          : null,
        body: stickyBody
          ? {
              rect: rect(stickyBody),
              ...pick(stickyBody, ["position", "left", "zIndex", "backgroundColor"]),
            }
          : null,
      },
      scrollbarRules,
    };
  }, viewerNickname);
}

/** Значения селектов сравнения и геометрия радара/строк. */
async function collectCompare(page) {
  return page.evaluate(() => {
    const round = (n) => Math.round(n * 100) / 100;
    const rect = (el) => {
      const b = el.getBoundingClientRect();
      return {
        x: round(b.left),
        y: round(b.top + window.scrollY),
        width: round(b.width),
        height: round(b.height),
        viewportX: round(b.left),
        viewportY: round(b.top),
      };
    };
    const panel = document.querySelector("main > section.mc-panel:nth-of-type(2)");
    if (!panel) return null;
    const form = panel.querySelector("form");
    const selects = [...panel.querySelectorAll("select")].map((s) => ({
      name: s.name,
      value: s.value,
      rect: rect(s),
      fontSize: getComputedStyle(s).fontSize,
      lineHeight: getComputedStyle(s).lineHeight,
      padding: [
        getComputedStyle(s).paddingTop,
        getComputedStyle(s).paddingRight,
        getComputedStyle(s).paddingBottom,
        getComputedStyle(s).paddingLeft,
      ],
    }));
    const radar = panel.querySelector("svg");
    const statRows = [...panel.querySelectorAll("div.flex.min-w-0.flex-col > div")].map(
      (row) => ({ rect: rect(row), text: row.innerText.replace(/\n/g, " | ") })
    );
    return {
      panel: rect(panel),
      form: rect(form),
      selects,
      button: rect(panel.querySelector("button")),
      legend: panel.querySelector("div.mb-2")?.innerText.replace(/\n/g, " | "),
      radar: radar ? rect(radar) : null,
      statRows,
    };
  });
}

async function writeMetrics(page, blocks, file, viewerNickname) {
  const metrics = await collectMetrics(page, blocks);
  metrics.table = await collectTable(page, viewerNickname);
  metrics.compare = await collectCompare(page);
  writeJson(file, metrics);
  return metrics;
}

/** Компактная выжимка для capture-summary.json (без 11 строк значений). */
function tableSummary(table) {
  return {
    clientWidth: table.clientWidth,
    scrollWidth: table.scrollWidth,
    scrollLeft: table.scrollLeft,
    maxScrollLeft: table.maxScrollLeft,
    headHeight: table.headHeight,
    bodyHeight: table.bodyHeight,
    rowCount: table.rowCount,
    rowHeights: table.rowHeights,
    columns: table.columns.map((column) => ({
      text: column.text,
      x: column.rect.x,
      width: column.width,
      offsetX: column.offsetX,
      sticky: column.sticky,
      active: column.active,
      visiblePx: column.visiblePx,
      fullyVisible: column.fullyVisible,
    })),
    visibleColumns: table.visibleColumns,
    fullyVisibleColumns: table.fullyVisibleColumns,
    partiallyVisibleColumns: table.partiallyVisibleColumns,
    sticky: table.sticky,
    scrollbarRules: table.scrollbarRules,
  };
}

async function scrollTableTo(page, target) {
  await page.evaluate((to) => {
    const box = document.querySelector(".stats-scroll");
    box.scrollLeft = to === "max" ? box.scrollWidth - box.clientWidth : Number(to);
  }, target);
  await page.waitForTimeout(180);
}

const ROUTES = {
  user: "/stats",
  guest: "/stats",
};

export default {
  name: "stats",
  route: "/stats",
  requiresAuth: false,
  showScrollbars: true,
  states: ["user", "guest"],
  primary: "user",
  async run({ page, outDir, state }) {
    const suffix = state === "user" ? "default" : state;
    await gotoAndSettle(page, ROUTES[state], { waitFor: "main h1" });
    await page.waitForTimeout(400);

    // Скроллбары не скрываем: у .stats-scroll постоянный 12px scrollbar,
    // он и есть главная подсказка о горизонтальной прокрутке.
    const screenshots = await captureBoth(page, outDir, suffix, { hideScrollbars: "document" });
    const metricsFile = path.join(outDir, state === "user" ? "metrics.json" : "metrics-guest.json");
    const metrics = await writeMetrics(
      page,
      BLOCKS,
      metricsFile,
      state === "user" ? "e2e_runner" : null
    );

    if (state !== "user") {
      return {
        route: ROUTES[state],
        screenshots,
        metricsFile,
        blocks: metrics.blocks.length,
        table: tableSummary(metrics.table),
      };
    }

    // Уводим широкую таблицу вправо до упора: sticky-колонка игрока остаётся,
    // открываются «ПРЫЖКОВ» и «В ИГРЕ».
    await page.evaluate(() => window.scrollTo(0, 0));
    await scrollTableTo(page, "max");
    screenshots.scrolled = await captureViewport(page, outDir, "scrolled", { hideScrollbars: "document" });
    const metricsScrolledFile = path.join(outDir, "metrics-scrolled.json");
    const metricsScrolled = await writeMetrics(
      page,
      BLOCKS,
      metricsScrolledFile,
      "e2e_runner"
    );

    // Сортировка кликом по заголовку — отдельный реальный URL ?sort=deaths.
    await gotoAndSettle(page, "/stats?sort=deaths", { waitFor: "main h1" });
    await page.waitForTimeout(300);
    const sorted = await captureBoth(page, outDir, "sorted", { hideScrollbars: "document" });
    screenshots.sorted = sorted.viewport;
    screenshots.sortedFull = sorted.full;
    const metricsSortedFile = path.join(outDir, "metrics-sorted.json");
    const metricsSorted = await writeMetrics(
      page,
      BLOCKS,
      metricsSortedFile,
      "e2e_runner"
    );

    return {
      route: "/stats (+ ?sort=deaths)",
      screenshots,
      metricsFile,
      metricsScrolledFile,
      metricsSortedFile,
      blocks: metrics.blocks.length,
      table: tableSummary(metrics.table),
      tableScrolled: tableSummary(metricsScrolled.table),
      tableSorted: tableSummary(metricsSorted.table),
    };
  },
};
