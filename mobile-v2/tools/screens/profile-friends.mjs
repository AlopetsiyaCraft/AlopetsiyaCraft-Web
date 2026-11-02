import path from "node:path";
import { captureBoth, gotoAndSettle } from "../lib/device.mjs";
import { collectAndWrite } from "../lib/inspect.mjs";
import { BOTTOM_NAV_BLOCKS } from "./profile-shared.mjs";

const CONTENT = "main > div:last-child";

const BLOCKS = [
  { key: "header", selector: "header.mc-site-header", children: true },
  { key: "desktop-tabs", selector: "main > nav.mc-panel-flat" },
  ...BOTTOM_NAV_BLOCKS,
  { key: "friends-content", selector: CONTENT, children: true },
  { key: "friends-title", selector: "main h1" },
  { key: "other-title", selector: `${CONTENT} > h1` },
  { key: "add-panel", selector: "main .mc-panel.p-4", fields: true },
  { key: "add-title", selector: "main .mc-panel.p-4 h3" },
  { key: "search-input", selector: 'main input[placeholder="Ник или часть ника"]' },
  { key: "find-button", selector: "main .mc-panel.p-4 button.mc-btn-primary" },
  { key: "friends-section", selector: "main section" },
  { key: "friends-section-title", selector: "main section h2" },
  { key: "friends-empty", selector: "main section p" },
  { key: "friend-grid", selector: "main .grid", children: true },
  { key: "friend-card-1", selector: "main .grid > a:nth-child(1)", children: true, images: true },
  { key: "friend-name", selector: "main .grid > a:nth-child(1) .block.truncate" },
  { key: "friend-since", selector: "main .grid > a:nth-child(1) .text-\\[0\\.6rem\\]" },
];

const ROUTES = {
  user: "/profile/AlexMilash/friends",
  self: "/profile/e2e_runner/friends",
};

export default {
  name: "profile-friends",
  route: ROUTES.user,
  requiresAuth: true,
  states: ["user", "self"],
  primary: "user",
  async run({ page, outDir, state }) {
    const route = ROUTES[state];
    await gotoAndSettle(page, route, { waitFor: "main" });
    // FriendsTab подгружает заявки/друзей клиентом.
    await page.waitForTimeout(900);
    const suffix = state === "user" ? "default" : state;
    const screenshots = await captureBoth(page, outDir, suffix);
    const metricsFile = path.join(outDir, state === "user" ? "metrics.json" : `metrics-${state}.json`);
    const metrics = await collectAndWrite(page, BLOCKS, metricsFile);
    return { route, screenshots, metricsFile, blocks: metrics.blocks.length };
  },
};
