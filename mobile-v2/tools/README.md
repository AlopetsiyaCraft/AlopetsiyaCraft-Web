# Mobile spec harness (Playwright)

Reference capture for the Android copy: **375 × 812 CSS px**, DPR 2, Android Chrome UA,
`isMobile`, `hasTouch`, `ru-RU`, `Europe/Moscow`, dark colour scheme. 1 CSS px = 1 dp.

Screenshots and measured JSON go to `mobile-v2/specs/<screen>/`; human-readable specs are
`mobile-v2/specs/<screen>/spec.md`.

> The harness never changes site code. It only runs a browser against the already-running dev
> server and reads the DOM.

---

## 1. Requirements

- Node 20+ (this repo uses Node 26).
- `playwright` + Chromium from the repo devDependencies (`node_modules/playwright`). The installed
  Chromium build lives in `~/Library/Caches/ms-playwright`; no extra install is needed on this
  machine. If it is missing, run `npx playwright install chromium` from the repo root.
- The dev site on **port 3001**:
  `http://localhost:3001` (SSR + client hydration).
- Test account from `mobile-v2/docs/BRIEF.md`: `e2e_runner / E2e-runner-pass-1`.

### Why `localhost`, not `127.0.0.1`

The Next 16 dev server on this machine rejects `127.0.0.1` as a dev origin for the client runtime:
SSR renders, but the HMR socket fails and React never hydrates, so the menu cannot open. On
`localhost:3001` the **same server and DB** hydrate normally. This is a dev-server limitation, not
a site bug. The harness therefore defaults to `http://localhost:3001`.

Override only if needed:

```bash
MC_BASE_URL=http://127.0.0.1:3001 node mobile-v2/tools/capture.mjs login
```

(Static screens work on either host; interactive screens need a hydrating origin.)

## 2. Quick start

From the repo root:

```bash
# all reference screens (21 modules; some have several states/routes)
node mobile-v2/tools/capture.mjs

# one or several
node mobile-v2/tools/capture.mjs home
node mobile-v2/tools/capture.mjs menu login register
node mobile-v2/tools/capture.mjs gallery lightbox profile-overview profile-wall profile-music profile-photos
node mobile-v2/tools/capture.mjs profile-friends settings my-audio market shop seasons chat inventory wallet notifications stats

# verify menu / profile tabs / lightbox still work (9 checks)
node mobile-v2/tools/probe.mjs

# inspect the live DOM tree of a page
node mobile-v2/tools/inspect-tree.mjs --url / --depth 4
node mobile-v2/tools/inspect-tree.mjs --url / --auth --menu --depth 5

# dump computed CSS for selected elements
node mobile-v2/tools/dump-css.mjs --url /auth/login \
  --selector "panel=.mc-panel" \
  --selector "submit=form button[type=submit]"

# print metrics.json as a readable report
node mobile-v2/tools/report-metrics.mjs mobile-v2/specs/home/metrics.json --key hero
```

All scripts import `playwright` from the repo’s `node_modules`, so they work when run from the
repo root or from `mobile-v2/`.

## 3. Commands

| Script | Purpose |
|---|---|
| `tools/capture.mjs [screen…]` | Captures screenshots + `metrics.json` for all or selected screens |
| `tools/probe.mjs` | End-to-end check of the harness features: session, menu open/close, all five profile tabs, gallery lightbox |
| `tools/inspect-tree.mjs` | Prints a DOM outline with rects and text. Flags: `--url`, `--auth`, `--menu`, `--lightbox`, `--depth`, `--max`, `--root` |
| `tools/dump-css.mjs` | Prints/emits computed CSS + rects for arbitrary selectors. Flags: `--url`, `--auth`, `--selector "key=css"` (repeatable), `--pseudo`, `--json`, `--out` |
| `tools/report-metrics.mjs` | Human-readable report from a `metrics.json`; `--key`, `--json`, `--text` |
| `tools/lib/auth.mjs` | One-time login, storage-state reuse, attempt-budget guard |
| `tools/lib/device.mjs` | Device context, navigation, menu/lightbox/tab helpers, deterministic screenshots |
| `tools/lib/inspect.mjs` | Computed-style / rect / text extraction and DOM outline |
| `tools/screens/*.mjs` | Per-screen block definitions and capture flow |

Add a screen by creating `tools/screens/<name>.mjs` (same shape as the existing modules) and
registering it in `tools/screens/index.mjs`.

## 4. Authentication

- State file: **`mobile-v2/specs/.auth/state.json`** (cookies + localStorage). It is git-ignored by
  `mobile-v2/specs/.auth/.gitignore`.
- The harness reuses the state when `/api/auth/session` still returns a user. It logs in **once**
  through the real form only when the state is missing/expired.
- Login limit: **10 attempts / 10 minutes**. The harness writes attempt timestamps to
  `specs/.auth/login-attempts.json` and refuses to continue when fewer than 2 attempts remain.
  A successful login clears the history.
- If the site itself reports the rate limit, the script stops with `AuthBlockedError`. Do not loop
  retries. Wait for the window to reset, or use a still-valid `state.json`.
- `--force-auth` re-logs in deliberately; use it sparingly.

```bash
node mobile-v2/tools/capture.mjs home --force-auth   # burns one attempt
```

## 5. Output conventions

For screen `home`:

```
mobile-v2/specs/home/
  site.png            viewport at scrollY=0 (750×1624 physical / 375×812 CSS)
  site-full.png       full page (750 × page-height)
  site-user.png       secondary state: logged-in viewport
  site-user-full.png  secondary state: logged-in full page
  metrics.json        primary state (guest)
  metrics-user.json   secondary state
  spec.md             written spec
```

Primary/secondary states per screen:

| Screen | Primary | Secondary |
|---|---|---|
| Home | guest | logged in (`site-user`) |
| Menu | logged in, player card | guest (`site-guest`) |
| Login | guest | — |
| Register | guest | — |
| Gallery | logged in, “Все сезоны” | filtered (`site-season-3`) |
| Lightbox | first gallery photo open | comments scrolled, reply, composer (`site-comments-scrolled`, `site-reply`, `site-composer`) |
| Profile overview | AlexMilash | self e2e_runner (`site-self`) |
| Profile wall | collapsed post | post scrolled, comments expanded (`site-post`, `site-comments`, `site-comments-full`) |
| Profile audio | idle / 7 tracks | playing (`site-playing`) |
| Profile photos | AlexMilash empty | own uploader (`site-self`) |
| Profile friends | AlexMilash read-only list | own tab (`site-self`) |
| Settings | account settings | block layout (`site-layout`) |
| My audio | own empty library | upload modal (`site-upload`) |
| Market | catalog (0 active lots) | detail, my lots, sell (`site-detail`, `site-my`, `site-sell`) |
| Shop | page top | catalog, services (`site-catalog`, `site-services`) |
| Seasons | list | map/results/screenshots/build (`site-map` …) |
| Chat | Home docked chat | guest (`site-guest`), season chat (`site-season-chat`) |
| Inventory | own empty | `?nick=` ignored for non-admin (`site-nick`) |
| Wallet | empty balances | — |
| Notifications | empty bell panel | — |
| Stats | logged in, table at scrollLeft 0 | scrolled right (`site-scrolled`), sorted (`site-sorted`), guest (`site-guest`) |

Menu also writes `site-scrolled.png` (drawer panel scrolled to the bottom, so the “Выйти” row is
visible). `probe/` holds flow-proof screenshots and is not a design reference.
Secondary states use the `site-<state>.png` / `site-<state>-full.png` / `metrics-<state>.json`
naming. Some screens add scenario captures (`site-season-3`, `site-comments-scrolled`,
`site-reply`, `site-composer`, `site-post`, `site-comments`, `site-playing`, `site-scrolled`,
`site-sorted`) with their own `metrics-*.json` where useful.

`metrics.json` contains, per block: selector, rect in document/viewport coordinates, visibility,
computed display/position/z-index/translate, box model, typography, colours, background image,
all four borders, radius, box-shadow, text-shadow, backdrop-filter, inner text, attributes,
direct children, form fields and images. `page` contains viewport/scroll size, DPR, body/html
styles, hydration flag and localStorage.

## 6. Determinism

Before each frame the harness:

1. navigates with `domcontentloaded` and waits for React (`window.__mcHydrated`);
2. waits for `document.fonts.ready`;
3. scrolls through the page to trigger lazy images, waits for image loads, returns to top;
4. hides scrollbars by default (the `stats` screen sets `showScrollbars: true` so its 12 px
   `.stats-scroll` bar is rendered; only the document scrollbar is hidden there) and hides Next
   dev overlays (`nextjs-portal`, `#mc-diag`, the “build issue” badge);
5. disables CSS animations/transitions (`animation:none`, `transition:none`) so the frame is
   stable. Layout and static styles are unaffected; marquees are captured at their start offset.

It does **not** freeze the clock or API data. Dynamic values (online counts, seasons, dates, chat,
player lists, achievements, BLD, nicknames, profile customisation/layout, gallery photos,
lightbox comments/likes, audio/photo counts) are listed in each spec and must not be compared
literally. The dev overlay is hidden because it is tooling, not site UI; production has none.

Full-page screenshots of the Menu capture the fixed drawer only in the first 812 px. The drawer’s
inner scroll is not expanded by `fullPage`; use `site-scrolled.png` for the bottom.

## 7. Safe-area note

Reference screenshots start at the top of the **web viewport** (y = 0). The site only applies
Telegram safe-area variables inside Telegram; in a normal browser the header/drawer touch y = 0.
On Android add the status-bar inset above the header (`72` guest / `80` logged-in visual height
excludes it), the navigation-bar inset below the footer/drawer content, and keep horizontal
`env(safe-area-inset-left/right)` handling. Do not shrink the measured boxes.

## 8. Troubleshooting

| Symptom | Fix |
|---|---|
| `window.__mcHydrated` never true | Use `http://localhost:3001`, not `127.0.0.1`; reload once after the first route compile |
| Menu/lightbox click intercepted by `nextjs-portal` | Already hidden by `createContext`; if you write a custom script, reuse `createContext` |
| `AuthBlockedError` rate limit | Stop; wait for the 10-minute window or reuse a valid `state.json` |
| First navigation slow/timeout | Dev Turbopack compiles routes on demand; timeouts are 30 s / 90 s |
| Screenshot differs by 1–2 px | Ensure DPR 2, viewport 375×812, `localhost`, and that the capture used the harness’s freeze CSS |
