import path from "node:path";
import { captureBoth, gotoAndSettle } from "../lib/device.mjs";
import { collectAndWrite } from "../lib/inspect.mjs";

const BLOCKS = [
  { key: "header", selector: "header.mc-site-header", children: true },
  { key: "main", selector: "main", children: true },
  { key: "title-block", selector: "main > div.flex.flex-wrap" },
  { key: "title", selector: "main h1" },
  { key: "title-name", selector: "main h1 span" },
  { key: "empty", selector: "main > div.p-8", children: true },
  { key: "empty-icons", selector: "main > div.p-8 .flex.flex-wrap.justify-center" },
  { key: "empty-copy", selector: "main > div.p-8 .flex.flex-col" },
];

export default {
  name: "inventory",
  route: "/inventory",
  requiresAuth: true,
  states: ["user", "nick"],
  primary: "user",
  async run({ page, outDir, state }) {
    const route = state === "nick" ? "/inventory?nick=AlexMilash" : "/inventory";
    await gotoAndSettle(page, route, { waitFor: "main h1" });
    const suffix = state === "user" ? "default" : "nick";
    const screenshots = await captureBoth(page, outDir, suffix);
    const metricsFile = path.join(outDir, state === "user" ? "metrics.json" : `metrics-${state}.json`);
    const metrics = await collectAndWrite(page, BLOCKS, metricsFile);
    return { route, screenshots, metricsFile, blocks: metrics.blocks.length };
  },
};
