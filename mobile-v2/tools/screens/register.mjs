import path from "node:path";
import { captureBoth, gotoAndSettle } from "../lib/device.mjs";
import { collectAndWrite } from "../lib/inspect.mjs";

const BLOCKS = [
  { key: "page", selector: "body > div.mc-hero-bg", children: true },
  { key: "logo", selector: "body > div.mc-hero-bg > a:first-child" },
  { key: "logo-mark", selector: "body > div.mc-hero-bg > a:first-child > span:first-child" },
  { key: "wordmark", selector: "body > div.mc-hero-bg > a:first-child > span:nth-child(2)" },
  { key: "wordmark-main", selector: "body > div.mc-hero-bg > a:first-child > span:nth-child(2) > span:nth-child(1)" },
  { key: "wordmark-accent", selector: "body > div.mc-hero-bg > a:first-child > span:nth-child(2) > span:nth-child(2)" },
  { key: "panel", selector: "body > div.mc-hero-bg > .mc-panel", children: true },
  { key: "panel-grass", selector: "body > div.mc-hero-bg > .mc-panel > .mc-grass-line" },
  { key: "panel-head", selector: "body > div.mc-hero-bg > .mc-panel > .mc-head", children: true },
  { key: "panel-head-title", selector: "body > div.mc-hero-bg > .mc-panel > .mc-head > span:nth-child(1)" },
  { key: "panel-head-chip", selector: "body > div.mc-hero-bg > .mc-panel > .mc-head > span:nth-child(2)" },
  { key: "panel-body", selector: "body > div.mc-hero-bg > .mc-panel > div.p-6" },
  { key: "form", selector: "body > div.mc-hero-bg form", fields: true },
  { key: "field-nickname", selector: "body > div.mc-hero-bg form > div:nth-of-type(1)" },
  { key: "label-nickname", selector: 'label[for="register-nickname"]' },
  { key: "input-nickname", selector: "#register-nickname" },
  { key: "hint-nickname", selector: "body > div.mc-hero-bg form > div:nth-of-type(1) > p" },
  { key: "field-password", selector: "body > div.mc-hero-bg form > div:nth-of-type(2)" },
  { key: "label-password", selector: 'label[for="register-password"]' },
  { key: "input-password", selector: "#register-password" },
  { key: "field-confirm", selector: "body > div.mc-hero-bg form > div:nth-of-type(3)" },
  { key: "label-confirm", selector: 'label[for="register-password-confirm"]' },
  { key: "input-confirm", selector: "#register-password-confirm" },
  { key: "submit", selector: 'body > div.mc-hero-bg form button[type="submit"]' },
  { key: "footer-note", selector: "body > div.mc-hero-bg form + p" },
  { key: "login-link", selector: 'a[href="/auth/login"]' },
  { key: "back-link", selector: "body > div.mc-hero-bg > a:last-child" },
];

export default {
  name: "register",
  route: "/auth/register",
  states: ["guest"],
  primary: "guest",
  async run({ page, outDir }) {
    await gotoAndSettle(page, "/auth/register", { waitFor: "form" });
    const screenshots = await captureBoth(page, outDir, "default");
    const metricsFile = path.join(outDir, "metrics.json");
    const metrics = await collectAndWrite(page, BLOCKS, metricsFile);
    return { screenshots, metricsFile, blocks: metrics.blocks.length };
  },
};
