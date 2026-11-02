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
- Mobile engineer: **phase 1 + Gallery/Lightbox done.**
  Foundation: Gradle scaffold, design tokens, component library, cached starfield, `PlayerHead`
  face+hat crop with initial fallback, persistent NextAuth cookie auth, configurable base URL,
  adaptive System-head icon, Home/Menu/Login/Register.
  New: Gallery (`/gallery`) and full-screen Lightbox (prev/next, counter, share intent,
  comments/replies/likes, reply banner, top comment composer, safe-area/keyboard handling,
  guest comments hidden).
  Build: `JAVA_HOME="$HOME/.local/jdk/Contents/Home" ./gradlew assembleDebug` → OK.
  APK: `mobile-v2/app/build/outputs/apk/debug/app-debug.apk`.
  Evidence: `specs/{home,menu,login,register,gallery,lightbox}/{app*.png,compare*.png,notes.md}`;
  implementation notes: `docs/ui-notes.md`; icon check: `docs/app-icon-check.png`.
  Verified: login, cookie persistence, logout, duplicate-nickname error, external map/share
  intents, season filter, lightbox prev/next, comment like toggle+restore, reply banner,
  composer + keyboard, posted comment, guest comments hidden, 375×812 comparisons.
  Note: verification posted one `test` comment to dev photo id 12 (not production).
  QA finish-gate review arrived during this phase; fixed its foundation findings:
  typed `McInput` text is now `#f4f4f4`; all 2 dp borders are inset (panel 343 dp,
  input 44 dp, button 39.84/40 dp, menu card 294.5 dp, switch 36×20 dp); grass top highlight
  is solid; achievement rails only for goal/challenge; players rows inset 2 dp.
  Re-verified: filled input glyphs, panel/input/button pixel widths, menu player card width,
  players head at x68 px, achievement rail removal, solid grass top 3 dp.
  Lightbox QA re-review (`reviews/lightbox.md`) fixed: added the missing 2 dp divider after the
  photo bar (content y 266.5–268 dp; meta/comments boundary 340.5–344 dp), removed 12 dp of
  composer bottom padding (panel content bottom now 444–447 px), moved close to content
  x329–365 dp and arrows to x14/x317. Lightbox evidence and comparisons regenerated.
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

## QA — finish gate

Re-reviewed 2026-11-03 the latest `app-debug.apk` at 375×812 dp (750×1624 px, density 320);
emulator restored to 1080×2400 / density 420. Full reviews and independent captures:
`mobile-v2/reviews/{home,menu,login,register,gallery,lightbox,summary}.md` and
`mobile-v2/reviews/evidence/`.

- Verdicts: **Home match, Menu match, Login match, Register match, Gallery match, Lightbox
  match.**
- Previous five blockers all pass on the current APK: typed input text is `#f4f4f4`; 2 dp
  borders are inset (343 dp panels, 44 dp inputs, 39.84/40 dp buttons, 36×20 dp switch);
  common achievement cards have no green rail; players head/status are at 34 dp/331–340.5 dp;
  grass top 3 dp is solid `#7dbb52` with notches below.
- Lightbox blockers fixed: bar/meta divider at content 266.5–268 dp (site 267–268.5);
  composer panel bottom content 444–447 px / 224 dp (site 224.19); close and arrows at the
  site x positions. No regression in photo, meta, comments, reply state or safe area.
- Gallery matches default and “Сезон 3” filtered states; only font-advance tab widths differ
  by 1–2 dp. Lightbox’s 67.5 dp shorter comment viewport is accepted as the safe-area
  consequence and is not counted as compression.
- Passing: right-side full-height menu with “МЕНЮ”/X/player card; app icon without
  letterboxing; no-skin PlayerHead fallback and unclipped head framing; safe areas at
  375×812. Font advance differences with identical line breaks were accepted as
  rasterisation; starfield is an approximation.
