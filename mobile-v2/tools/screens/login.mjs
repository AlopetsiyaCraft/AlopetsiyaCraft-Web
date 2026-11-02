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
  { key: "panel-body", selector: "body > div.mc-hero-bg > .mc-panel > div.p-6" },
  { key: "intro", selector: "body > div.mc-hero-bg > .mc-panel > div.p-6 > p:first-child" },
  { key: "form", selector: "body > div.mc-hero-bg form", fields: true },
  { key: "field-nickname", selector: "body > div.mc-hero-bg form > div:nth-of-type(1)" },
  { key: "label-nickname", selector: 'label[for="login-nickname"]' },
  { key: "input-nickname", selector: "#login-nickname" },
  { key: "field-password", selector: "body > div.mc-hero-bg form > div:nth-of-type(2)" },
  { key: "label-password", selector: 'label[for="login-password"]' },
  { key: "input-password", selector: "#login-password" },
  { key: "submit", selector: 'body > div.mc-hero-bg form button[type="submit"]' },
  { key: "footer-note", selector: "body > div.mc-hero-bg form + p" },
  { key: "register-link", selector: 'a[href="/auth/register"]' },
  { key: "back-link", selector: "body > div.mc-hero-bg > a:last-child" },
];

export default {
  name: "login",
  route: "/auth/login",
  states: ["guest"],
  primary: "guest",
  async run({ page, outDir }) {
    await gotoAndSettle(page, "/auth/login", { waitFor: "form" });
    const screenshots = await captureBoth(page, outDir, "default");
    const metricsFile = path.join(outDir, "metrics.json");
    const metrics = await collectAndWrite(page, BLOCKS, metricsFile);
    return { screenshots, metricsFile, blocks: metrics.blocks.length };
  },
};
