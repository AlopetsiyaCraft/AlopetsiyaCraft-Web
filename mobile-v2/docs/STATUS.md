# Build status board

Update this file after each handoff. Keep it short.

## Current phase

Phase 1 — foundation, backend contracts, first screens (Home, Menu, Login, Register).

## Owners and current tasks

- Backend architect: mobile API additions. See `docs/api/mobile-contracts.md`.
- Frontend/spec engineer: **done — batches 1–3.** Playwright harness in `mobile-v2/tools/`;
  all reference specs in `mobile-v2/specs/{home,menu,login,register,gallery,lightbox,
  profile-overview,profile-wall,profile-music,profile-photos,profile-friends,settings,my-audio,
  market,shop,seasons,chat,inventory,wallet,notifications}/` (`spec.md`, `site*.png`,
  `metrics*.json`). Batch 3 covers friends (public/self), full settings + layout editor,
  empty own audio + upload modal, market/detail/my/sell, shop catalog + disabled buys,
  seasons list/map/results/photos/build, docked+season chat, empty inventory/wallet/notifications.
  Harness supports auth-state reuse, menu, profile tabs, lightbox, scenario captures,
  viewport/full-page states and computed-CSS dumps. See `tools/README.md`.
  Data gaps: no active market lots (detail uses a historical item); no inventory snapshot and
  `?nick=` is admin-only, so no populated inventory; both profile photo tabs empty; no
  notifications/unread sample; shop BLD=0 so all buys are disabled; season 1 results/build
  missing; no floating chat or reply UI at 375; wall has one post; no viewer-liked comment.
  Web layout defects to review: notification panel clips 17px off-screen; market search sorts
  overlap the input at 375; settings layout hints are squeezed by the select.
- Mobile engineer: **done for phase 1.** Gradle scaffold, design tokens, component library,
  cached starfield, `PlayerHead` face+hat crop with initial fallback, persistent cookie auth
  (NextAuth CSRF form + session), configurable base URL (long-press wordmark), adaptive
  System-head icon, guest and logged-in Home, menu drawer, Login, Register.
  Build: `JAVA_HOME="$HOME/.local/jdk/Contents/Home" ./gradlew assembleDebug` → OK.
  APK: `mobile-v2/app/build/outputs/apk/debug/app-debug.apk`.
  Evidence + side-by-sides: `specs/{home,menu,login,register}/{app*.png,compare*.png,notes.md}`;
  implementation notes: `docs/ui-notes.md`; icon check: `docs/app-icon-check.png`.
  Verified: login, cookie persistence across restart, logout, duplicate-nickname registration
  error, external map launch, 375×812 comparison at density 320.
- QA: Home/Menu/Login/Register references are ready; all remaining screen references are now
  in `mobile-v2/specs/` for the next implementation batch.

## Decisions

- New project: `mobile-v2/`, package `ru.alopetsiyacraft.app`.
- Dev site: port 3001 from this worktree. Production 3000 stays untouched.
- Debug base URL: `http://10.0.2.2:3001`; production URL is configurable.
- UI is built only against 375px reference screenshots.
- Reference captures: 375×812, DPR 2, `localhost:3001`, baseline 2026-11-02 (batch 1 22:39,
  batch 2 23:04, batch 3 23:39 MSK).
  `127.0.0.1:3001` renders SSR but does not hydrate in Next dev (cannot open the menu);
  `localhost:3001` is the same server/DB and hydrates correctly.
- Auth state for private pages is reused from `mobile-v2/specs/.auth/state.json`; never re-login
  in a loop (10 attempts / 10 min).

## Backend

- Mobile API endpoints implemented and tested against port 3001: extended
  `GET /api/mobile/me`; added `profile/[nick]`, `stats`, `inventory`, `wallet`,
  `notifications`, `seasons/[number]`.
- Shared logic extracted without UI changes: `src/lib/statsLeaderboard.ts` (site
  `/stats` + mobile stats) and `src/lib/inventoryPrepare.ts` (site `/inventory` +
  mobile inventory).
- Contract shapes and exact curl results: `mobile-v2/docs/api/mobile-contracts.md`,
  `mobile-v2/docs/api/API-STATUS.md`.
- No schema changes. Existing mobile endpoints and site pages re-checked. Lint has
  only pre-existing errors in `scripts/patch-skinview3d.js`; typecheck passes.

## Blocker log

- Dev origin `127.0.0.1:3001` does not hydrate (HMR/dev-origin rejected); the harness uses
  `localhost:3001`. No site code changed; production build is unaffected.
