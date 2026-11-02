import fs from "node:fs";
import path from "node:path";
import { pageSummary, writeJson } from "./device.mjs";

/**
 * Извлекает из живого DOM ровно то, что нужно для pixel-accurate спеки:
 * прямоугольники, box-model, типографику, цвета, рамки, тени, слои и текст.
 *
 * Все размеры — CSS px относительно левого верхнего угла документа при
 * scrollY = 0 (для fixed-элементов совпадает с viewport).
 */
export async function collectMetrics(page, blocks) {
  const summary = await pageSummary(page);
  const items = await page.evaluate((defs) => {
    const round = (n) => Math.round(n * 100) / 100;
    const pick = [
      "display", "position", "top", "right", "bottom", "left", "zIndex", "transform", "translate", "scale", "rotate",
      "width", "height", "minWidth", "maxWidth", "minHeight", "maxHeight",
      "paddingTop", "paddingRight", "paddingBottom", "paddingLeft",
      "marginTop", "marginRight", "marginBottom", "marginLeft",
      "gap", "rowGap", "columnGap", "boxSizing",
      "fontFamily", "fontSize", "fontWeight", "lineHeight", "letterSpacing",
      "textTransform", "textAlign", "textDecorationLine", "textShadow", "whiteSpace",
      "color", "backgroundColor", "backgroundImage", "backgroundSize", "backgroundPosition",
      "borderTopWidth", "borderTopStyle", "borderTopColor",
      "borderRightWidth", "borderRightStyle", "borderRightColor",
      "borderBottomWidth", "borderBottomStyle", "borderBottomColor",
      "borderLeftWidth", "borderLeftStyle", "borderLeftColor",
      "borderRadius", "boxShadow", "opacity", "overflow", "overflowX", "overflowY",
      "flexDirection", "flexWrap", "flexGrow", "flexShrink", "alignItems", "justifyContent",
      "gridTemplateColumns", "gridTemplateRows", "aspectRatio", "objectFit",
      "backdropFilter", "filter", "content", "pointerEvents", "transitionProperty", "transitionDuration", "transitionTimingFunction",
    ];

    function rectOf(el) {
      const r = el.getBoundingClientRect();
      return {
        x: round(r.left + window.scrollX),
        y: round(r.top + window.scrollY),
        width: round(r.width),
        height: round(r.height),
        viewportX: round(r.left),
        viewportY: round(r.top),
      };
    }

    function styleOf(el, pseudo = null) {
      const style = getComputedStyle(el, pseudo);
      const out = {};
      for (const key of pick) out[key] = style[key];
      return out;
    }

    function textOf(el) {
      return (el.innerText ?? "").replace(/\n{3,}/g, "\n\n").trim();
    }

    function readBlock(def) {
      const nodes = document.querySelectorAll(def.selector);
      const el = nodes[def.nth ?? 0];
      if (!el) {
        return { key: def.key, selector: def.selector, found: false, matchCount: nodes.length };
      }
      const style = getComputedStyle(el);
      const isVisible =
        style.display !== "none" &&
        style.visibility !== "hidden" &&
        Number(style.opacity) > 0 &&
        el.getBoundingClientRect().width > 0 &&
        el.getBoundingClientRect().height > 0;

      const block = {
        key: def.key,
        selector: def.selector,
        nth: def.nth ?? 0,
        matchCount: nodes.length,
        found: true,
        visible: isVisible,
        tag: el.tagName.toLowerCase(),
        id: el.id || null,
        className: typeof el.className === "string" ? el.className : "",
        rect: rectOf(el),
        scroll: { width: el.scrollWidth, height: el.scrollHeight },
        text: def.text === false ? "" : textOf(el),
        attributes: Object.fromEntries(
          [...el.attributes]
            .filter((a) =>
              ["id", "name", "type", "aria-label", "role", "href", "title", "placeholder", "aria-hidden"].includes(a.name)
            )
            .map((a) => [a.name, a.value])
        ),
        style: styleOf(el),
      };

      if (def.pseudo) block.pseudo = styleOf(el, def.pseudo);

      if (def.children) {
        block.children = [...el.children]
          .filter((child) => {
            const cs = getComputedStyle(child);
            const r = child.getBoundingClientRect();
            return cs.display !== "none" && r.width > 0 && r.height > 0;
          })
          .slice(0, 40)
          .map((child) => ({
            tag: child.tagName.toLowerCase(),
            className: typeof child.className === "string" ? child.className : "",
            rect: rectOf(child),
            position: getComputedStyle(child).position,
            fontSize: getComputedStyle(child).fontSize,
            fontWeight: getComputedStyle(child).fontWeight,
            color: getComputedStyle(child).color,
            text: (child.innerText ?? "").replace(/\s+/g, " ").trim().slice(0, 160),
          }));
      }

      if (def.images) {
        block.images = [...el.querySelectorAll("img")]
          .slice(0, 12)
          .map((img) => ({
            src: img.currentSrc || img.src,
            alt: img.alt,
            naturalWidth: img.naturalWidth,
            naturalHeight: img.naturalHeight,
            rect: rectOf(img),
          }));
      }

      if (def.fields) {
        block.fields = [...el.querySelectorAll("input, textarea, select, button, label, a")]
          .filter((field) => {
            const cs = getComputedStyle(field);
            const r = field.getBoundingClientRect();
            return cs.display !== "none" && r.width > 0 && r.height > 0;
          })
          .slice(0, 40)
          .map((field) => ({
            tag: field.tagName.toLowerCase(),
            type: field.getAttribute("type"),
            name: field.getAttribute("name"),
            href: field.getAttribute("href"),
            placeholder: field.getAttribute("placeholder"),
            text: (field.innerText ?? "").replace(/\s+/g, " ").trim().slice(0, 160),
            rect: rectOf(field),
            style: (() => {
              const cs = getComputedStyle(field);
              return {
                display: cs.display,
                position: cs.position,
                paddingTop: cs.paddingTop,
                paddingRight: cs.paddingRight,
                paddingBottom: cs.paddingBottom,
                paddingLeft: cs.paddingLeft,
                marginTop: cs.marginTop,
                marginBottom: cs.marginBottom,
                fontSize: cs.fontSize,
                fontWeight: cs.fontWeight,
                lineHeight: cs.lineHeight,
                letterSpacing: cs.letterSpacing,
                textTransform: cs.textTransform,
                color: cs.color,
                backgroundColor: cs.backgroundColor,
                borderTopWidth: cs.borderTopWidth,
                borderBottomWidth: cs.borderBottomWidth,
                borderTopColor: cs.borderTopColor,
                boxShadow: cs.boxShadow,
                borderRadius: cs.borderRadius,
                gap: cs.gap,
              };
            })(),
          }));
      }

      return block;
    }

    return defs.map(readBlock);
  }, blocks);
  return {
    capturedAt: new Date().toISOString(),
    page: summary,
    viewport: { width: 375, height: 812, deviceScaleFactor: 2 },
    blocks: items,
  };
}

export async function collectAndWrite(page, blocks, file) {
  const metrics = await collectMetrics(page, blocks);
  metrics.viewport = { width: 375, height: 812, deviceScaleFactor: 2 };
  writeJson(file, metrics);
  return metrics;
}

/** Печатает дерево элементов с координатами — для поиска селекторов. */
export async function inspectTree(page, { maxDepth = 4, maxNodes = 160, root = "body" } = {}) {
  return page.evaluate(
    ({ maxDepth, maxNodes, root }) => {
      const lines = [];
      const skip = new Set(["SCRIPT", "STYLE", "LINK", "META", "NOSCRIPT", "PATH", "SVG", "DEFS", "CIRCLE", "RECT", "LINE", "POLYGON", "G"]);
      let count = 0;
      const rootEl = document.querySelector(root) ?? document.body;

      function walk(el, depth) {
        if (count >= maxNodes || depth > maxDepth) return;
        if (skip.has(el.tagName)) return;
        const rect = el.getBoundingClientRect();
        if (rect.width === 0 || rect.height === 0) return;
        const style = getComputedStyle(el);
        if (style.display === "none" || style.visibility === "hidden") return;
        count += 1;

        const cls = typeof el.className === "string" ? el.className : "";
        const text = (el.innerText ?? "").replace(/\s+/g, " ").trim().slice(0, 80);
        const fixed = style.position === "fixed" ? " fixed" : style.position === "sticky" ? " sticky" : "";
        lines.push(
          `${"  ".repeat(depth)}<${el.tagName.toLowerCase()}${el.id ? `#${el.id}` : ""}` +
            `${cls ? `.${cls.split(/\s+/).slice(0, 3).join(".")}` : ""}> ` +
            `[${Math.round(rect.left * 100) / 100}, ${Math.round(rect.top * 100) / 100}, ` +
            `${Math.round(rect.width * 100) / 100} x ${Math.round(rect.height * 100) / 100}]` +
            `${fixed}${text ? ` «${text}»` : ""}`
        );

        for (const child of el.children) walk(child, depth + 1);
      }

      walk(rootEl, 0);
      return lines.join("\n");
    },
    { maxDepth, maxNodes, root }
  );
}

/** Печатает метрики одного элемента (CLI dump-css). */
export async function dumpSelectors(page, selectors) {
  const results = await page.evaluate((selectors) => {
    function read(el, selector, pseudo) {
      if (!el) return null;
      const rect = el.getBoundingClientRect();
      const style = getComputedStyle(el, pseudo);
      const pick = [
        "display", "position", "top", "right", "bottom", "left", "zIndex", "transform", "translate", "scale", "rotate",
        "width", "height", "minWidth", "maxWidth", "minHeight", "maxHeight",
        "paddingTop", "paddingRight", "paddingBottom", "paddingLeft",
        "marginTop", "marginRight", "marginBottom", "marginLeft",
        "gap", "rowGap", "columnGap", "boxSizing",
        "fontFamily", "fontSize", "fontWeight", "lineHeight", "letterSpacing",
        "textTransform", "textAlign", "textDecorationLine", "textShadow", "whiteSpace",
        "color", "backgroundColor", "backgroundImage", "backgroundSize", "backgroundPosition",
        "borderTopWidth", "borderTopStyle", "borderTopColor",
        "borderRightWidth", "borderRightStyle", "borderRightColor",
        "borderBottomWidth", "borderBottomStyle", "borderBottomColor",
        "borderLeftWidth", "borderLeftStyle", "borderLeftColor",
        "borderRadius", "boxShadow", "opacity", "overflow", "overflowX", "overflowY",
        "flexDirection", "flexWrap", "flexGrow", "flexShrink", "alignItems", "justifyContent",
        "gridTemplateColumns", "gridTemplateRows", "aspectRatio", "objectFit",
        "backdropFilter", "filter", "content", "pointerEvents", "transitionProperty", "transitionDuration", "transitionTimingFunction",
      ];
      const computed = {};
      for (const key of pick) computed[key] = style[key];
      return {
        selector,
        pseudo: pseudo || null,
        tag: el.tagName.toLowerCase(),
        className: typeof el.className === "string" ? el.className : "",
        rect: {
          x: round(rect.left + window.scrollX),
          y: round(rect.top + window.scrollY),
          width: round(rect.width),
          height: round(rect.height),
          viewportX: round(rect.left),
          viewportY: round(rect.top),
        },
        scroll: { width: el.scrollWidth, height: el.scrollHeight },
        text: (el.innerText ?? "").replace(/\n{2,}/g, "\n").trim(),
        attributes: Object.fromEntries(
          [...el.attributes]
            .filter((a) => ["id", "name", "type", "aria-label", "role", "href", "title", "placeholder"].includes(a.name))
            .map((a) => [a.name, a.value])
        ),
        style: computed,
      };
    }
    const round = (n) => Math.round(n * 100) / 100;
    return selectors.map(({ key, selector, pseudo }) => {
      const el = document.querySelector(selector);
      const data = read(el, selector, pseudo);
      return { key, selector, found: !!data, ...(data ?? {}) };
    });
  }, selectors);
  return results;
}

export function printDump(results) {
  for (const item of results) {
    if (!item.found) {
      console.log(`\n### ${item.key} — НЕ НАЙДЕН (${item.selector})`);
      continue;
    }
    console.log(`\n### ${item.key}  <${item.tag}>  ${item.selector}`);
    console.log(
      `rect: x=${item.rect.x} y=${item.rect.y} w=${item.rect.width} h=${item.rect.height} ` +
        `(viewport x=${item.rect.viewportX} y=${item.rect.viewportY})`
    );
    if (item.text) console.log(`text: ${JSON.stringify(item.text)}`);
    const important = [
      "display", "position", "top", "left", "zIndex", "width", "height",
      "paddingTop", "paddingRight", "paddingBottom", "paddingLeft",
      "marginTop", "marginRight", "marginBottom", "marginLeft",
      "gap", "fontSize", "fontWeight", "lineHeight", "letterSpacing",
      "textTransform", "textAlign", "color", "backgroundColor",
      "borderTopWidth", "borderTopStyle", "borderTopColor",
      "borderRadius", "boxShadow", "opacity", "overflow",
      "flexDirection", "alignItems", "justifyContent", "gridTemplateColumns",
    ];
    for (const key of important) {
      const value = item.style[key];
      if (value && value !== "normal" && value !== "none" && value !== "0px" && value !== "rgba(0, 0, 0, 0)") {
        console.log(`${key}: ${value}`);
      }
    }
  }
}

export function writeText(file, text) {
  fs.mkdirSync(path.dirname(file), { recursive: true });
  fs.writeFileSync(file, `${text}\n`);
}

/**
 * DOM-структура блока в компактном виде. Используется для спек: порядок
 * дочерних блоков, их размеры и видимый текст.
 */
export async function collectOutline(page, selector) {
  return page.evaluate((selector) => {
    const root = document.querySelector(selector);
    if (!root) return null;
    const skip = new Set(["SCRIPT", "STYLE", "LINK", "META", "NOSCRIPT", "PATH", "SVG", "DEFS", "CIRCLE", "RECT", "LINE", "POLYGON", "G"]);
    const round = (n) => Math.round(n * 100) / 100;
    const result = [];

    function walk(el, depth) {
      if (skip.has(el.tagName)) return;
      const rect = el.getBoundingClientRect();
      if (rect.width === 0 || rect.height === 0) return;
      const style = getComputedStyle(el);
      if (style.display === "none" || style.visibility === "hidden") return;
      if (depth > 6) return;
      const ownText = [...el.childNodes]
        .filter((n) => n.nodeType === Node.TEXT_NODE)
        .map((n) => n.textContent ?? "")
        .join("")
        .replace(/\s+/g, " ")
        .trim();
      result.push({
        depth,
        tag: el.tagName.toLowerCase(),
        className: typeof el.className === "string" ? el.className : "",
        rect: { x: round(rect.left), y: round(rect.top), w: round(rect.width), h: round(rect.height) },
        position: style.position,
        display: style.display,
        fontSize: style.fontSize,
        fontWeight: style.fontWeight,
        color: style.color,
        text: ownText,
      });
      for (const child of el.children) walk(child, depth + 1);
    }

    walk(root, 0);
    return result;
  }, selector);
}
