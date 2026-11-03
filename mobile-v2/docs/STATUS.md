# Build status board

Update this file after each handoff. Keep it short.

## Current phase

Phase 6 — Seasons and Chat on top of Market/Shop, profile, Statistics, My Audio and the
phase-1 foundation/Gallery/Lightbox.

## Owners and current tasks

- Backend architect: mobile API additions. See `docs/api/mobile-contracts.md`.
- Frontend/spec engineer: **done — batches 1–3 + Statistics.** Playwright harness in
  `mobile-v2/tools/`; all reference specs in `mobile-v2/specs/{home,menu,login,register,gallery,
  lightbox,profile-overview,profile-wall,profile-music,profile-photos,profile-friends,settings,
  my-audio,market,shop,seasons,chat,inventory,wallet,notifications,stats}/` (`spec.md`,
  `site*.png`, `metrics*.json`). Batch 3 covers friends (public/self), full settings + layout
  editor, empty own audio + upload modal, market/detail/my/sell, shop catalog + disabled buys,
  seasons list/map/results/photos/build, docked+season chat, empty inventory/wallet/notifications.
  Stats adds the 900px leaderboard in a 339px scrollport, sticky player column, sortable headers,
  comparison/radar and achievements, logged-in + guest + scrolled + `?sort=deaths` captures.
  Harness supports auth-state reuse, menu, profile tabs, lightbox, scenario captures,
  viewport/full-page states, computed-CSS dumps and an opt-in `showScrollbars` mode for
  `.stats-scroll` (classic 12px bar; only the document scrollbar is hidden). See `tools/README.md`.
  Data gaps: no active market lots (detail uses a historical item); no inventory snapshot and
  `?nick=` is admin-only, so no populated inventory; both profile photo tabs empty; no
  notifications/unread sample; shop BLD=0 so all buys are disabled; season 1 results/build
  missing; no floating chat or reply UI at 375; wall has one post; no viewer-liked comment; the
  stats empty state (no rows) is not reachable with the current 11-row DB.
  Web layout defects to review: notification panel clips 17px off-screen; market search sorts
  overlap the input at 375; settings layout hints are squeezed by the select; stats comparison
  selects are 88px and clip the selected names; the default active `В ИГРЕ` sort header is
  off-screen at `scrollLeft = 0`.
- Mobile engineer: **phase 1 + Gallery/Lightbox + full profile batch + Statistics + My Audio +
  Settings/layout editor + Market + Shop + Seasons + Chat done.**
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
  Profile batch: `profile/{nick}`, `profile/{nick}/wall|music|foto|friends`;
  `GET /api/mobile/profile/{nick}`; guest login card (no auto-login), 404 card, profile header
  (banner/avatar/frame/nick colour/previous names/chips/socials), self edit only (no friend
  buttons in the header — those live in the Friends tab), fixed profile tab bar with self gear,
  Overview from `profile.layout` (radar, achievements, audio, stats, photos, top, season,
  friends), Wall (showcase, post/attachments, comments/replies/likes, comment composer, own
  text+photo composer, empty state), wall sidebar (audio/friends).
  Music: real `/api/audio?user=` list, 69 dp rows, one `MediaPlayer` (release on tab leave,
  green/pause active row, no phone mini-player). Photos: read-only empty/grid + shared lightbox,
  own multipart upload (file/season/album/visibility/caption), album create/rename/delete,
  filter chips. Friends: public read-only 2-column grid, self search/add, incoming
  accept/reject, outgoing cancel, accepted list/remove; Overview/Wall previews sync.
  Build: `JAVA_HOME="$HOME/.local/jdk/Contents/Home" ./gradlew assembleDebug` → OK.
  Evidence: `specs/profile-overview/{app,app-self,compare,compare-self}.png`,
  `specs/profile-wall/{app,app-post,app-comments,app-empty,app-composer,compare*}.png`,
  `specs/profile-music/{app,app-playing,compare,compare-playing}.png`,
  `specs/profile-photos/{app,app-self,app-self-scroll,compare,compare-self}.png`,
  `specs/profile-friends/{app,app-self,app-search,app-requests,app-accepted,compare*}.png`,
  `specs/stats/{app,app-sorted,app-scrolled,app-guest,app-compare,app-achievements,compare*}.png`,
  `specs/my-audio/{app,app-upload,app-upload-selected,app-populated,app-playing,compare*}.png`,
  `specs/settings/{app,app-appearance*,app-customization*,app-blocks,app-discord,app-layout*,
  compare*}.png`,
  all `notes.md`; implementation notes: `docs/ui-notes.md`.
  Verified: Home player → profile, drawer “Мой профиль”, all five profile tabs, gear/edit
  placeholder, wall comment expansion, reply, comment like toggle (temporary fixture),
  own-wall publish, keyboard-safe composer, guest/404, 375×812 comparisons.
  Profile-tab verification: music playback/release, own photo picker+preview+multipart upload,
  album create, populated grid/lightbox, friend search/add/accept/reject/cancel/remove. All
  temporary photo/album/friend rows, generated files and notifications were removed.
  Statistics: `/stats` guest/logged, 900 dp table in a 339 dp scrollport with the player column
  sticky after 40 dp, 12 dp custom scrollbar, header-link sorting (`deaths` verified),
  green/tinted active column, viewer `ТЫ` chip, comparison form/radar/9 stat rows, 8 latest
  achievements. My Audio: `/music` redirects to the own profile audio tab; owner intro/search,
  upload modal with MP3+1:1 cover, auto-sized selected-cover label, 64 dp preview/clear, real
  multipart upload, playback, search, delete confirmation;
  disc request reaches `/api/audio/{id}/disc` (demo BLD=0 blocks issuing). Temp upload/audio
  files were removed; account is back to 0 tracks.
  Settings/layout: `/profile/settings` standalone page (no bottom bar), nickname card,
  appearance (skin/cape/model), profile customization (colors/background/frame/socials/featured),
  blocks card and Discord OAuth external browser; `/profile/settings/layout` with eight
  visibility/width/order rows. Skin viewer is 300×400 left-aligned at x42 (placeholder centre
  192); customization save auto-sizes 168.27→239.47×40 with the full dirty label. Verified
  reversible skin/cape uploads and deletes, model wide→slim→wide, profile save/revert, layout
  hide/reorder/width save and reset, Discord browser launch. Settings data comes from
  `/api/mobile/me` (credits/frames/bg-unlock/Discord/achievements); no HTML scraping. Name-change success remains blocked by 0 paid credits; custom background upload by the
  locked 100 BLD purchase. Temp skin/cape files/history removed; DB is back to baseline. Build OK.
  Header fix: non-self friend action and its 48 dp row were removed. Alex header is
  343×327.17 with grid start 459.17; self is 343×369.97 with edit at 427.97 and grid 501.97.
  New `/api/mobile/profile/[nick]` fields are wired: real friends/photos/audio previews,
  `statsUpdatedAt` footer, target `featuredAchievements` (localized by id), and real
  `topRanks`. No placeholder friend rows or guessed “обновлено недавно” remain.
  Wall was recaptured after the shared header/preview fixes: app.png/app-post.png/
  app-comments.png/app-empty.png/app-composer.png regenerated at 375×812; comparisons are
  1504×1489 true 1:1 system-bar-only crops (no resize). Alex wall header is 343×327.17 with
  content at 459.17; friends sidebar is real testik123; audio and showcase use previews/raw
  titles. No wall placeholders remain.
  Profile QA fixes: avatar now renders 96×96 (frame 104×104, self no-skin 96×96), not 96×48;
  Overview audio rows use 44 covers / 14-20 title / 12-16 artist; Friends is a 3-column grid
  with 36 dp heads and names below (outer 108.38); wall collapsed/expanded post is
  157.5/436.25 measured (site 157.66/436.5); comments chip is 172.56×26.05 with the 💬 emoji.
  Overview evidence now also includes app-audio.png/app-friends.png; all comparisons are
  1504×1489 with no rescaling. Friends follow-up: the non-empty body uses 4 dp top/bottom
  padding (not 12), so the 56 dp tile row fits in a 64 dp body and the outer panel is
  108.38 dp (raw 216.5 px = 108.25 dp at 2× rounding); the previous 126.5 dp build is gone.
  Market + Shop: routes `market`, `market/detail/{key}`, `market/my`, `market/sell`, `shop`
  (drawer links wired). Market feed now matches the site row exactly: 67.25 dp, 32 dp icon,
  58.19 dp title (`Jungle...`), seller at 144.19, price at 297, date wrapped at x30; head
  43.89 dp and list starts aligned. Search/sort keeps the documented 375 px overlap but the
  field/`НАЙТИ` still opens a working dialog. Shop balance auto-grows: 127.38 at 0/75,
  **154.03×42.92 at 100 BLD**, 167.36 at 1000, all one line.
  JSON refactor: main -> `GET /api/mobile/market/main?q=&sort=`, detail ->
  `/api/mobile/market/{key}`, my/sales -> `/api/mobile/market/my`, products ->
  `/api/mobile/shop` (category/maxPerUser/casePrizes), purchases -> paginated
  `/api/mobile/shop/orders?limit=50&offset=N`, balances/spin ->
  `/api/mobile/shop/state`. `ShopRepository.kt`, JSoup, RSC parsing and all market/shop
  HTML reads are deleted; grep for the old parser/HTML symbols returns none.
  Verified with temporary fixtures: market sell/list, cancel (item returned), buy
  (100→90 buyer, +9 seller, sale/delivery), buy-order reserve/cancel, `КУПИЛ`/`ПРОДАЛ`
  history; shop buy («Титул в чате», 100→75), server `createdAt` order rows, daily spin
  (+25 chips, countdown after reload), category filters and all eight case prize rows.
  Cleaned to 14 listings / 1 order / 13 sales / 28 shop orders / 67 wallet rows / 8 spins,
  0 BLD/0 chips/no snapshot. Active-lot rows now use server `sellerSkinUrl` in `PlayerHead`
  and real `itemCount`; verified with temporary 64- and 7-item lots (real/fallback heads).
  Build OK; emulator restored to 1080×2400/density 420.
  Seasons: `/seasons` list and `/seasons/{number}/{map|results|screenshots|chat|build}`;
  `seasons/{number}` defaults to map. Tab panel is **343×86.53 dp** (row tops 248/285.27,
  widths 79.02/79.02/70.42/61.81/87.63); map inset is **315×216 at x30** with the grey
  line-art glyph; photo cards are **343×201.69/323×181.69** with inside mat, 6 dp outer
  radius and 4 dp shadow; build uses a 60 dp emoji box, 16/24 missing-link text, 32 dp gap
  and 16 dp inset gap. Data from `/api/seasons` and `/api/mobile/seasons/{number}`;
  screenshots use `/api/photos?seasonId=` and the shared lightbox; season chat uses
  `/api/chat?seasonId=`. BlueMap port 8100 is down, so the placeholder plus external
  `ОТКРЫТЬ КАРТУ` launch is shown; no WebView. Season chat empty is 294 dp with two-line
  title; populated log is newest-first, 14/12 rows, 16 dp padding, 40.375 dp head, 600 dp
  internal scroll. Evidence: `specs/seasons/{app*.png,compare*.png,notes.md}`.
  Chat: Home docked panel has the site head/320 dp body/composer dimensions, guest CTA,
  chronological auto-follow (disabled when scrolled up), 30 dp heads, nick colors, system
  gold rows, no reply UI. The non-wrapping hint clips to `Написать сообщ` in the 178.44 dp
  input. History is `/api/chat?limit=50`; live updates use `/api/chat/stream` SSE with a
  15 s polling fallback; send uses `POST /api/chat` and clears on success. Final retest:
  app send id 598 and SSE POST id 599 both appeared once; both test rows were deleted
  (`e2e_` count 0). Evidence: `specs/chat/{app*.png,compare*.png,notes.md}`.
  Build OK; emulator restored to 1080×2400/density 420.

- QA: Home/Menu/Login/Register references are ready; all remaining screen references are now
  in `mobile-v2/specs/` for the next implementation batch.

## Decisions

- New project: `mobile-v2/`, package `ru.alopetsiyacraft.app`.
- Dev site: port 3001 from this worktree. Production 3000 stays untouched.
- Debug base URL: `http://10.0.2.2:3001`; production URL is configurable.
- UI is built only against 375px reference screenshots.
- Reference captures: 375×812, DPR 2, `localhost:3001`, baseline 2026-11-02 (batch 1 22:39,
  batch 2 23:04, batch 3 23:39 MSK) + batch 4 Statistics 2026-11-03.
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
