# Build status board

Update this file after each handoff. Keep it short.

## Current phase

Phase 1 — foundation, backend contracts, first screens (Home, Menu, Login, Register).

## Owners and current tasks

- Backend architect: mobile API additions. See `docs/api/mobile-contracts.md`.
- Frontend/spec engineer: **done — batches 1–2.** Playwright harness in `mobile-v2/tools/`;
  specs/measured references in `mobile-v2/specs/{home,menu,login,register}/` and
  `mobile-v2/specs/{gallery,lightbox,profile-overview,profile-wall,profile-music,profile-photos}/`
  (`spec.md`, `site*.png`, `metrics*.json`). Batch 2 includes gallery filters, lightbox
  comments/reply/composer, rich and self profile headers, wall comments, 7-track audio and both
  empty/own photo states. Harness supports auth-state reuse, menu, profile tabs, lightbox,
  scenario captures and computed-CSS dumps. See `tools/README.md`.
  Data gaps: both profile photo tabs are empty (no populated photo grid reference); the wall has
  one post/3 comments; no comment is liked by the viewer (filled-heart state from source only).
- Mobile engineer: Gradle scaffold, design system, networking/auth, app icon, head crop, then
  Home / Menu / Login / Register.
- QA: waiting for the first app build; Home/Menu/Login/Register references are ready.

## Decisions

- New project: `mobile-v2/`, package `ru.alopetsiyacraft.app`.
- Dev site: port 3001 from this worktree. Production 3000 stays untouched.
- Debug base URL: `http://10.0.2.2:3001`; production URL is configurable.
- UI is built only against 375px reference screenshots.
- Reference captures: 375×812, DPR 2, `localhost:3001`, baseline 2026-11-02 (batch 1 22:39,
  batch 2 23:04 MSK).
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
