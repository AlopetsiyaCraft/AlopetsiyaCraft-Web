#!/usr/bin/env node
/**
 * Читает metrics.json и печатает компактную таблицу для написания спеки.
 *
 *   node mobile-v2/tools/report-metrics.mjs mobile-v2/specs/home/metrics.json
 *   node mobile-v2/tools/report-metrics.mjs mobile-v2/specs/menu/metrics.json --key drawer
 *   node mobile-v2/tools/report-metrics.mjs mobile-v2/specs/login/metrics.json --key form --json
 */
import fs from "node:fs";
import path from "node:path";

function arg(name, fallback = undefined) {
  const index = process.argv.indexOf(`--${name}`);
  if (index === -1) return fallback;
  const value = process.argv[index + 1];
  return value && !value.startsWith("--") ? value : true;
}

const file = process.argv[2];
if (!file) {
  console.error("Укажите путь к metrics.json");
  process.exit(2);
}
const data = JSON.parse(fs.readFileSync(path.resolve(file), "utf8"));
const keyFilter = arg("key", null);
const asJson = process.argv.includes("--json");
const textLimit = Number(arg("text", 80));

const blocks = keyFilter
  ? data.blocks.filter((b) => b.key.includes(String(keyFilter)))
  : data.blocks;

if (asJson) {
  console.log(JSON.stringify({ page: data.page, blocks }, null, 2));
  process.exit(0);
}

console.log(
  `# ${path.basename(file)} — ${data.page.url}\n` +
    `viewport ${data.page.innerWidth}x${data.page.innerHeight} @${data.page.devicePixelRatio}x, ` +
    `scroll ${data.page.scrollWidth}x${data.page.scrollHeight}, hydrated=${data.page.hydrated}\n`
);

for (const block of blocks) {
  if (!block.found) {
    console.log(`\n## ${block.key} — NOT FOUND (${block.selector})`);
    continue;
  }
  const s = block.style;
  const rect = block.rect;
  console.log(`\n## ${block.key} <${block.tag}> ${block.visible ? "" : "(hidden)"}`);
  console.log(
    `rect x=${rect.x} y=${rect.y} w=${rect.width} h=${rect.height}` +
      `  pos=${s.position} z=${s.zIndex} display=${s.display}`
  );
  console.log(
    `pad ${s.paddingTop}/${s.paddingRight}/${s.paddingBottom}/${s.paddingLeft}` +
      `  margin ${s.marginTop}/${s.marginRight}/${s.marginBottom}/${s.marginLeft}` +
      `  gap=${s.gap}`
  );
  console.log(
    `font ${s.fontSize} ${s.fontWeight} lh=${s.lineHeight} ls=${s.letterSpacing}` +
      ` tt=${s.textTransform} align=${s.textAlign} family=${s.fontFamily}`
  );
  console.log(
    `color ${s.color}  bg ${s.backgroundColor}` +
      (s.backgroundImage && s.backgroundImage !== "none" ? `  bgImage=${s.backgroundImage.slice(0, 90)}` : "")
  );
  console.log(
    `border ${s.borderTopWidth}/${s.borderRightWidth}/${s.borderBottomWidth}/${s.borderLeftWidth} ` +
      `${s.borderTopStyle} ${s.borderTopColor}  radius=${s.borderRadius}`
  );
  console.log(`shadow ${s.boxShadow}`);
  if (s.textShadow && s.textShadow !== "none") console.log(`text-shadow ${s.textShadow}`);
  if (s.transform && s.transform !== "none") console.log(`transform ${s.transform}`);
  if (s.backdropFilter && s.backdropFilter !== "none") console.log(`backdrop ${s.backdropFilter}`);
  if (block.text) console.log(`text ${JSON.stringify(block.text.slice(0, textLimit * 4))}`);
  if (block.attributes && Object.keys(block.attributes).length) {
    console.log(`attrs ${JSON.stringify(block.attributes)}`);
  }
  if (block.children) {
    console.log("children:");
    for (const child of block.children) {
      console.log(
        `  - <${child.tag}${child.className ? ` class="${child.className.slice(0, 50)}"` : ""}> ` +
          `[${child.rect.x}, ${child.rect.y}, ${child.rect.width} x ${child.rect.height}] ` +
          `${child.fontSize}/${child.fontWeight} ${child.color} «${child.text.slice(0, textLimit)}»`
      );
    }
  }
  if (block.fields) {
    console.log("fields:");
    for (const field of block.fields) {
      console.log(
        `  - <${field.tag}${field.type ? ` type=${field.type}` : ""}${field.name ? ` name=${field.name}` : ""}` +
          `${field.href ? ` href=${field.href}` : ""}> [${field.rect.x}, ${field.rect.y}, ` +
          `${field.rect.width} x ${field.rect.height}] ${field.style.fontSize}/${field.style.fontWeight} ` +
          `pad=${field.style.paddingTop}/${field.style.paddingRight}/${field.style.paddingBottom}/${field.style.paddingLeft} ` +
          `bg=${field.style.backgroundColor} border=${field.style.borderTopWidth} ` +
          `«${field.text.slice(0, textLimit)}»`
      );
    }
  }
  if (block.images?.length) {
    console.log("images:");
    for (const image of block.images) {
      console.log(
        `  - [${image.rect.x}, ${image.rect.y}, ${image.rect.width} x ${image.rect.height}] ` +
          `${image.naturalWidth}x${image.naturalHeight} alt="${image.alt}" ${image.src}`
      );
    }
  }
}
