# Mobile engineering notes — `mobile-v2`

Native Android/Compose app, package `ru.alopetsiyacraft.app`, label `АлопецияКрафт`.
Built from scratch; no UI code is reused from `mobile/` or `native-android/`.

## Toolchain

- Kotlin 2.1.10, AGP 8.9.2, Gradle 8.14.3 wrapper (copied from `mobile/`).
- compileSdk/targetSdk 36, minSdk 26, JVM 17.
- Compose BOM 2025.04.00, Material 3, navigation-compose, lifecycle-runtime-compose.
- OkHttp 4.12, kotlinx-serialization-json 1.8, Coil 2.7, DataStore Preferences 1.1.3.
- Build: `JAVA_HOME="$HOME/.local/jdk/Contents/Home" ./gradlew assembleDebug`
- APK: `app/build/outputs/apk/debug/app-debug.apk`.

## QA finish-gate follow-ups

The independent review (`reviews/`) arrived while Gallery/Lightbox were being built. These
shared foundation issues were fixed and re-checked before packaging:

- `McInput` now sets the text colour explicitly to `#f4f4f4` (entered text previously inherited
  black from the text field default).
- All 2 dp borders are inset strokes (`drawInsetBorder` or Compose `border`) so CSS border-box
  sizing is honoured: panels 343 dp, inputs 44 dp, buttons 39.84/40 dp, menu player card
  294.5 dp, theme switch 36×20 dp.
- The grass strip draws its 3 dp top highlight after/above the notches, so the top is solid.
- Achievement cards only paint a coloured left rail for `goal`/`challenge` frames.
- Player rows have a 2 dp horizontal inset (head at x=34 dp, status square inside 340.5 dp).

## Design system

Tokens are copied from `src/app/globals.css`:

- bg `#121212`, bg-alt `#1b1b1b`, card `#2b2b2b`, card-alt/bubble `#363636`/`#3a3a3a`,
  input `#1b1b1b`, text `#f4f4f4`, secondary `#c4c4c4`, muted `#a0a0a0`, border `#000`.
- mc-green `#5d9c3c`, green-dark `#3f6d28`, green-light `#7dbb52`, gold `#f2c94c`,
  red `#d64545`, blue `#4a90e2`, purple `#8b5cf6`.
- Square corners everywhere. `mc-panel` = 2 dp black border + inset highlight/shadow +
  4 dp hard offset shadow; `mc-panel-flat` has no offset shadow; `mc-inset` inverts the bevel.
- Monocraft 400/600/700 is bundled in `res/font` (from `src/app/fonts`).
- `McPanel`, `McPanelHead`, `McButton`/`McButtonSurface`, `McInput`, `McChip`, `PlayerHead`,
  `SiteHeader`, `MenuDrawer`, `StarfieldCache`, empty/loading/error helpers.
- `PlayerHead` draws the 8×8 face at skin (8,8) and the 8×8 hat at (40,8) with
  `FilterQuality.None`; the frame is blank padding, so the sprite is never clipped.
  No skin → card-alt tile with the nickname initial at 42 % of the inner square.
- Starfield is one deterministic `ImageBitmap` per size, cached in `StarfieldCache`; it is
  generated from the CSS gradient layers, never per frame and never randomly.
- The body has the site's 1 px / 32 dp grid over `#121212`.

## Networking and auth

- One OkHttp client, no automatic redirects, persistent cookie jar. Cookies survive process
  restarts (SharedPreferences for the synchronous CookieJar; DataStore for the base URL).
- NextAuth credentials flow:
  1. `GET /api/auth/csrf`
  2. `POST /api/auth/callback/credentials` (form: `csrfToken`, `nickname`, `password`,
     `callbackUrl=/`), redirects not followed
  3. `GET /api/auth/session`
- Registration: `POST /api/auth/register` JSON `{nickname,password}` then the same login flow.
- Logout calls `/api/auth/signout` and clears the jar.
- The app starts on Home as a guest. Login is only reachable from “Войти” in the menu.
- Session state is held by `AppViewModel`; Home refresh happens after login/logout/base-URL change.

## Base URL

- Debug default: `http://10.0.2.2:3001`.
- Release default: `http://10.0.2.2:3000`.
- Phone/production can be set to `http://192.168.0.187:3000` (or any origin).
- Long-press the wordmark on Home to open the “Адрес сервера” dialog. The value persists in
  DataStore and the session is re-checked immediately after saving.

## URL handling

- Every relative image/API path (`/uploads/...`, `/api/mc-icon/...`) is resolved against the
  configured site origin (`AppContainer.resolveUrl` / `ApiClient.absolute`).
- `mapUrl` from `/api/mobile/seasons/[number]` is passed through `ApiClient.rewriteHost`:
  `127.0.0.1` / `localhost` / `0.0.0.0` is replaced with the configured site host, preserving
  the map port (8100). No `127.0.0.1` is used in image loading.
- “Карта мира” launches the rewritten URL with `Intent.ACTION_VIEW` (external browser), never an
  embedded WebView.

## App icon

- Adaptive icon: `mipmap-anydpi-v26/ic_launcher(.round)`, foreground
  `drawable-nodpi/ic_launcher_foreground.png`, background `#5d9c3c`.
- Foreground was generated from the System skin: face crop (8,8) + hat crop (40,8), scaled ×42
  with nearest-neighbour to 336 px and padded to 432 px. No letterbox/black bars.
- Launcher evidence: `docs/app-icon-check.png` (Android 16 emulator, adaptive circle mask).
- The System skin was fetched from `/api/chat/head?nickname=System` →
  `/avatars/system.png`.

## Screens in this phase

1. Home (`/`) — guest and logged-in headers, hero, stats, how-to, BlueMap placeholder, chat
   (guest CTA / logged-in composer), season, players, achievements, footer.
2. Menu drawer (right, 86 %, full height) — logged-in player card + account section, guest CTA.
3. Login `/auth/login` — NextAuth form, pending/error states.
4. Register `/auth/register` — validation, API registration, auto-login.
5. Gallery `/gallery` — season tabs, 16:9 rounded thumbnail cards, infinite-scroll plumbing.
6. Lightbox — full-screen viewer, prev/next, counter, share intent, comments/replies/likes,
   mobile comment composer.
7. Profile shell `/profile/{nick}` — cover/avatar/name/chips, self edit only (no header friend
   action), fixed five-tab bar (+ self gear), guest invitation and 404 states.
8. Profile Overview — layout-driven blocks: radar, achievements, audio, stats, photos, top,
   season, friends.
9. Profile Wall — achievements showcase, post/attachment cards, comment tree, like/reply,
   own-wall composer, empty wall, audio/friend sidebar previews.
10. Profile Music `/profile/{nick}/music` — real audio list and single-track playback.
11. Profile Photos `/profile/{nick}/foto` — public empty/grid, own uploader, albums, lightbox.
12. Profile Friends `/profile/{nick}/friends` — public read-only list, self search/requests.
13. Statistics `/stats` — guest/logged leaderboard, comparison radar/rows, achievements.
14. My Audio `/music` → own `/profile/{nick}/music` — owner upload/search/disc/delete.
15. Profile Settings `/profile/settings` — account, appearance, customization, Discord.
16. Layout editor `/profile/settings/layout` — order, visibility and width of 8 blocks.

Bottom tabs are intentionally absent outside the profile. Gallery is a normal NavHost route
and the lightbox is a full-screen overlay over the still-mounted gallery.

## Gallery and lightbox

- Gallery uses `/api/mobile/gallery?limit=24` for the guest/all-seasons first page and
  `/api/photos?limit=24&offset=&seasonId=` for logged-in feeds, season filters and additional
  pages. This preserves the site's visibility: logged-in users see registered-only photos that
  the public mobile feed omits (7 vs 6 in the demo DB).
- Grid thumbnails request 700×394 and are decoded no larger than needed; Coil's memory/disk
  cache is shared. The card outer radius 6 dp / inner 3 dp and the 4 dp hard shadow are the only
  non-square surfaces.
- Lightbox: `GET /api/photos/[id]/comments`, `POST /api/photos/[id]/comments`,
  `POST /api/photos/[id]/comments/[commentId]/like`. Comments are only shown for a logged-in
  session (same as `isLoggedIn && <CommentTree>`).
- Photo image is requested at 800×900 max and `ContentScale.Fit`; the photo area height uses the
  decoded aspect ratio, capped at 55 % of the screen height.
- Share launches `Intent.ACTION_SEND` with the configured-origin `/gallery?photo=<id>` link.
- The mobile composer is a top sheet inside the status-bar safe area; the textarea autofocuses
  and the keyboard cannot cover it.
- Debug-only deep start for QA/screenshot work:
  `adb shell am start -n ru.alopetsiyacraft.app/.MainActivity --es start_route gallery`.

## Profile shell, overview, wall

- Routes: `profile/{nick}` and the five tab suffixes `overview` (bare route), `wall`, `music`,
  `foto`, `friends`. All use one AppRoot-scoped `ProfileViewModel`; switching tabs does not
  refetch the profile. `profile/{nick}` and `profile/{nick}/wall` share the same payload.
- `GET /api/mobile/profile/{nick}`: 401 renders the site-style login invitation (never opens
  Login automatically), 404 renders “ПРОФИЛЬ НЕ НАЙДЕН”; other errors offer retry. The header
  uses `profileBgUrl` first, then `profileBg` presets/hex, 96 dp player head or the “Нет скина”
  tile, 4 dp frame ring, custom nick colour, previous-name badge/dropdown, role/date/online
  chips and social chips.
- There are **no friend/request buttons in the header**. Non-self profiles match the site card
  exactly (343 × 327.17 dp, grid start 459.17 dp); self keeps the site's 32 dp edit button and
  369.97 dp card. Friend request/respond/delete belong to the Friends tab in the next batch.
- The header avatar is a true **96 × 96** square (frame outer **104 × 104**) placed by a custom
  overlay layout: it consumes only the lower 48 dp of layout height but draws the full head at
  content (34, 250)–(130, 346). The self “Нет скина” tile is also 96 × 96. This fixes the
  previous 96 × 48 squash without changing the card heights.
- Overview audio rows use **44 × 44** covers, **14/20** titles and **12/16** artists; five rows
  plus four 2 dp dividers keep the panel at **336.38 dp**. The Friends block is a compact
  **3-column grid** of **36 × 36** heads with 12/16 names below, 4 dp tile gap, 4 dp
  top/bottom body padding, 64 dp body and 108.38 dp outer (raw 216.5 px = 108.25 dp at 2×
  pixel rounding); self empty state remains 112.38.
- Wall post heights were restored to **157.5 / 436.25 dp** measured (site 157.66/436.5) by
  using the site's effective 9.6 dp pre-chip spacing and a 14 dp comment-list→input gap. The
  comments chip is **172.56 × 26.05 dp** with the **💬** emoji, replacing the 14 dp outline
  vector.
- Fixed profile tab bar: 2 dp top border, 55.59 dp row + navigation-bar inset, 71 dp tabs
  (61.8 dp + 44 dp gear when self), active tile `#5d9c3c` with black border. The bar overlays
  the list; the list ends with 112 dp + navigation inset padding. It exists only on profile
  routes.
- Overview reads `profile.layout` order/visibility. At 375 dp the site is single-column, so
  every visible block is 343 dp wide with 16 dp gaps; width values are retained for wide
  layouts. Radar points/labels are computed once from `/api/mobile/stats`; the canvas does not
  recalculate while scrolling. Stats cells are 153.5 × 58.19 dp; the “обновлено” footer uses
  `statsUpdatedAt` (`dd.MM.yyyy, HH:mm:ss`) and is omitted when that field is null.
- Wall: `GET /api/wall?userId=`; posts keep author frame/colour, text, photos, footer chip and
  comment count. Comments load on demand, flatten replies one level, and use
  `POST /api/wall/[id]/comments`, `POST /api/wall/[id]/comments/[commentId]/like`.
  Comments are shown for logged-in profiles only (the profile itself is auth-gated). Reply
  opens the same top composer pattern as the lightbox; sending appends the row.
- Own wall adds the text/photo composer (`POST /api/wall`, up to 6 own photos). Focusing the
  inline textarea scrolls the wall after the IME settles, so the field and publish button stay
  above the keyboard. The demo account has no photos, so the attach picker is hidden; the API
  path is implemented.
- Profile payload previews: `friendsPreview` fills the Overview friends rows and Wall sidebar
  with real heads/names (no placeholder row); `photosPreview` fills the photo grid;
  `audioPreview` fills the audio block and Wall audio panel; `statsUpdatedAt` renders the exact
  site footer (`обновлено 10.10.2026, 05:06:09`), or the footer is omitted when null;
  `topRanks` supplies the real ranks; `featuredAchievements` supplies the target's six
  achievements. Because the payload has raw titles, `/api/achievements/latest` is used only as
  an id-keyed Russian localization lookup.
- Achievements: the target set/order comes from `featuredAchievements`; the latest endpoint is
  only a localization dictionary by id. The Overview uses the localized copy (“Верхом на
  ветре” / “Полный котолог” / “Не дуйся”); the Wall showcase uses the raw DB titles
  (“Who Needs Rockets?” / “A Complete Catalogue” / “Blowback”), matching each site page.
- Debug deep starts: `--es start_route 'profile/AlexMilash'`,
  `'profile/AlexMilash/wall'`, `'profile/e2e_runner'`, `'stats'`, `'music'`.

## Profile music, photos, friends

- All three tabs hide the profile header card below 1024 px, like the site: content starts at
  content y 112, above the fixed 55.59 dp tab bar. The tab bar stays 71 dp per tab on public
  profiles, 61.8 dp + the 44 × 43.59 dp gear on self.
- **Music** loads `/api/audio?user={nick}` and keeps the 7-row `mc-panel`: 343 dp wide, rows
  69 dp with 1 px dividers, last row 68 dp, number/play/cover/text columns at the spec x
  positions. One `MediaPlayer` exists at a time; tapping another row releases the old one,
  tapping the active row pauses/resumes, and `DisposableEffect` releases on tab leave. The
  active row turns `#5d9c3c` with the two-bar pause glyph and appends the real duration before
  `недавно`. No mini-player/seek/volume UI at 375; that matches the hidden web player.
- **Photos** is read-only for other profiles (343 × 104 empty inset, no uploader). Own profile
  renders the 343 × 551 upload panel, 343 × 175 albums panel and 343 × 124 own empty inset,
  with the measured field positions from `specs/profile-photos/spec.md`. The picker copies the
  content URI into cache, enforces image types/12 MB, previews locally, then sends multipart
  `file`, `seasonId`, optional `albumId`, `visibility`, `caption` to `/api/photos`; album CRUD
  uses `/api/albums`. Populated grids use live data and open the existing `PhotoLightbox`.
  Season is required; errors and `Фото загружено!` are inline, never fabricated.
- **Friends** uses `GET /api/mobile/profile/{nick}/friends` for read-only profiles and
  `/api/friends` for self. Public cards are the 2-column 165.5 × 58.39 dp tiles with 32 dp
  heads and the `с dd.MM.yyyy` line. Self has the 343 × 110.84 add panel, 307 × 42.84 search
  row, `НАЙТИ` (disabled below 2 chars), then `Мои друзья (N)`; incoming/outgoing cards show
  accept/reject/cancel and messages (`Заявка отправлена`, `Вы друзья!`, errors). Accepted self
  cards are full-width because the site's `sm:grid-cols-2` only starts at 640 px; this keeps
  the `в друзьях с …` line readable. Every action refreshes the list and calls
  `vm.syncFriends(...)` so Overview/Wall counts/previews stay current.
- Debug starts: `--es start_route 'profile/AlexMilash/music'`, `'profile/e2e_runner/foto'`,
  `'profile/e2e_runner/friends'`.
- Evidence: `specs/profile-music/`, `specs/profile-photos/`, `specs/profile-friends/`.

## Statistics and My Audio

- **Statistics** is a public page, no bottom bar. The shared `SiteHeader` gives 80 dp logged /
  72 dp guest; the content starts 32 dp below and the title line is forced to 28.5 dp so the
  table panel lands at content **160.5 / 152.5**, 343 × 506.3. The leaderboard is one 900 dp
  table inside a 339 dp horizontal scrollport, not stacked cards. Header 30.92 dp, 11 rows ×
  38 dp, custom 12 dp scrollbar (thumb 127.69 dp, draggable). Column widths are the logged
  (player 209.48 dp) or guest (176.88 dp) sets from the spec; the player column is overlaid and
  pinned once scrollX > 40, while `#` scrolls away. Header links refetch
  `/api/mobile/stats?sort=` (default `play_time`, active header/body tint, `СМЕРТЕЙ` verified);
  the default active `В ИГРЕ` header is intentionally off-screen at scrollX 0. The viewer row
  gets the 21.97 dp `ТЫ` chip. The comparison panel uses the 343 × 1108.45 geometry: 88 dp
  selects in one row, `СРАВНИТЬ`, a two-polygon 9-axis radar, and nine 62.63 dp bar rows (last
  52.63). The 8-row achievements panel is 343 × 642.75.
- **My Audio** keeps the site redirect model: `/music` resolves `AppViewModel.me` and replaces
  itself with `profile/{me}/music`; guests go to login. The owner state adds the 6-line intro,
  144.02 dp search field + 186.98 dp upload button, exact 124 dp empty inset, and owner action
  rows (disc/delete). Track playback reuses the single `MediaPlayer`; search is local; delete
  confirms before `DELETE /api/audio/{id}`. Upload uses real `GetContent` pickers, validates
  MP3/15 MB, center-crops the cover to 512 × 512 PNG, and posts `file` + `cover` to
  `/api/audio/upload`; the overlay sits in the content box above the tab bar but below the
  header, matching the site's 343 × 269.19 modal. A selected cover auto-sizes the button to
  **187.5 × 40 dp** (full `ОБЛОЖКА ГОТОВА ✓`), shows a **64 × 64** preview with a **32 × 32**
  `✕` clear target, and grows the modal below the idle height. A counting request body feeds the
  inline progress bar. Discs call `POST /api/audio/{id}/disc` and poll the request status; the demo
  account's 0 BLD produces the server's `Недостаточно болдов` error, shown inline.
- Evidence: `specs/stats/` (default, sorted, max scroll, guest, page-scrolled compare and
  achievements) and `specs/my-audio/` (empty, idle modal, selected fixture, populated, playing).

## Profile settings and layout editor

- Routes `profile/settings` and `profile/settings/layout` are standalone pages under the site
  header, with **no profile card and no bottom tab bar**. The profile gear/edit action and drawer
  `Настройки` now navigate here; the blocks card opens the layout page.
- Settings root uses 48 dp top/bottom padding and 16 dp sides. Back link at content y131, H1 at
  176, first card at 230.8. Cards are 343 dp wide: nickname 219.22, appearance 1108.38,
  customization 1540.11, blocks 220.38, Discord 288.38, separated by 24 dp. Appearance preserves
  the 300 × 400 viewer at x42 (right edge 342, placeholder centre 192), 291 dp content column,
  196 dp model inset, 144 dp dropzone and 100 dp help inset. Customization uses fixed section
  heights (184 / 379.77 / 100 / 455.97 / 168 / 40) with 24 dp gaps; its 291 dp social inputs are
  41.33 dp high. Save is 168.27 × 40 idle and auto-sizes to 239.47 × 40 when dirty so
  `СОХРАНИТЬ ОФОРМЛЕНИЕ` is never clipped. The Discord card uses the real OAuth URL in the system browser and does not fake
  a linked state.
- Layout list has the eight fixed row heights from the site (143.39 / 114.61 / 129 / 114.61 /
  114.61 / 100.22 ×3), 8 dp gaps and the same narrow 48.34 dp title/hint column. Width select is
  164.38 × 36, visibility toggle 16.31 high, arrow buttons 27.56 × 23.44, actions 193.69/97.77 ×
  32. Rows preserve the web's odd wrap/overflow behavior rather than silently redesigning them.
- Edits use `/api/user/name`, `/api/user/skin`, `/api/user/skin-model`, `/api/user/cape`,
  `/api/user/profile`, `/api/user/profile-bg`, `/api/profile/layout` and `/api/discord/me`.
  Settings reads `nameChangeCredits`, `profileBgUnlocked`, `unlockedFrames`, `discordId`,
  `discordOauthConfigured`, `achievements`, `skinModel`, `capeUrl` and the existing profile
  fields directly from `/api/mobile/me`. No HTML fetching/scraping remains; featured IDs come
  from the mobile profile API.
- Evidence: `specs/settings/` (top, appearance x2, customization x3, blocks, Discord, layout x2,
  top and five section comparisons).

## Evidence

- `specs/home/{app.png,app-user.png,compare.png,notes.md}`
- `specs/menu/{app.png,app-guest.png,compare.png,compare-guest.png,notes.md}`
- `specs/login/{app.png,compare.png,notes.md}`
- `specs/register/{app.png,compare.png,notes.md}`
- `specs/gallery/{app.png,app-season-3.png,compare.png,compare-season-3.png,notes.md}`
- `specs/lightbox/{app.png,app-reply.png,app-composer.png,compare*.png,notes.md}`
- `specs/profile-overview/{app.png,app-self.png,compare.png,compare-self.png,notes.md}`
- `specs/profile-wall/{app.png,app-post.png,app-comments.png,app-empty.png,app-composer.png,compare*.png,notes.md}`
- `specs/profile-music/{app.png,app-playing.png,compare.png,compare-playing.png,notes.md}`
- `specs/profile-photos/{app.png,app-self.png,app-self-scroll.png,compare.png,compare-self.png,notes.md}`
- `specs/profile-friends/{app.png,app-self.png,app-search.png,app-requests.png,app-accepted.png,compare*.png,notes.md}`
- `specs/stats/{app.png,app-sorted.png,app-scrolled.png,app-guest.png,app-compare.png,app-achievements.png,compare*.png,notes.md}`
- `specs/my-audio/{app.png,app-upload.png,app-upload-selected.png,app-populated.png,app-playing.png,compare*.png,notes.md}`
- `specs/settings/{app.png,app-appearance*.png,app-customization*.png,app-blocks.png,app-discord.png,app-layout*.png,compare*.png,notes.md}`
- `specs/market/{app-main.png,app-feed.png,app-detail*.png,app-my*.png,app-sell*.png,app-buy*.png,compare*.png,notes.md}`
- `specs/shop/{app-wheel.png,app-catalog*.png,app-services.png,app-balance-100.png,app-balance-1000.png,app-buy*.png,app-purchases.png,app-spin*.png,compare*.png,notes.md}`
- `specs/seasons/{app.png,app-map.png,app-results.png,app-screenshots.png,app-build.png,app-chat.png,app-lightbox.png,compare*.png,notes.md}`
- `specs/chat/{app.png,app-guest.png,app-season-chat.png,app-season-chat-filled.png,compare*.png,notes.md}`

Screenshots were taken at 750×1624 / density 320 (375×812 dp). System bar areas are cropped in
Home/Menu comparisons and visible in the full Login/Register images. Profile comparisons are
true 1:1 crops: only the Android status bar (87 px) and gesture area (48 px) are removed from
the app; the site is cropped to the same 1489 px from its top. Each half is 750×1489 and every
profile comparison is 1504×1489, with no resizing or vertical rescaling. Market/Shop
comparisons use the same 750×1489 halves in 1520×1549 canvases. The fixed profile tab
bar remains in the app half because only system insets are cropped. The emulator was restored
to 1080×2400 / density 420 afterwards.

## Known limitations / next up

- Achievements marquee is rendered in its untransformed start state (the reference harness also
  disables animation); it is not yet animated.
- Chat is read/send capable, but reactions/replies/linkify are not implemented.
- Light theme is not implemented; the drawer row is dark-only and says so when tapped.
- Comment hearts are only visible when `likeCount > 0` (the site's mobile behavior). The like
  tooltip with mini heads and hover affordances are web-only.
- Gallery pagination is implemented but the demo has only 7 photos, so no second page was
  exercised. Zero-like comment hearts cannot be liked on Android because they are hidden, as on
  the site at mobile width.
- Verification added one real comment (`test`) to photo id 12 in the dev DB; comments there go
  from 0 to 1. No production data/source was touched.
- The non-self header matches the site card exactly; no friend/request buttons exist there.
- The new profile preview fields are wired. If a profile reports a non-zero friend count but
  an empty `friendsPreview`, the preview is hidden rather than filled with a fake row. A null
  `statsUpdatedAt` omits the footer instead of guessing.
- `featuredAchievements` carries raw DB titles; the app uses the latest endpoint only as a
  localization lookup. An older achievement outside that feed falls back to its raw title.
- Comment hearts remain hidden at zero likes (site mobile behavior); the wall like path was
  verified with a temporary fixture and then removed. Wall post deletion and comment
  edit/delete are not implemented; photo attachments are implemented but the demo account has
  no photos, so that branch is not captured.
- The 375 dp layout is single-column; per-block `half`/`third` widths are read from the layout
  but only visible on a future wide layout.
- Profile Audio/Photos/Friends are implemented. The site has no populated photo grid/album
  chip/upload-success reference (both profiles were empty), so those app states are built from
  `PhotoTab`/Gallery anatomy and marked unreferenced in `specs/profile-photos/notes.md`; the
  album-name placeholder clips after “Название нового” at the fixed 193.41 dp width.
- Friends incoming/outgoing and accepted-self states have no site screenshot (no fixtures in
  the capture); they were exercised with temporary DB rows and removed. The public list stays
  2-column at 375; the self accepted list is 1-column to match `sm:grid-cols-2` and keep the
  since-date visible.
- Profile Settings is implemented; the gear/edit action and drawer row now open
  `/profile/settings`, and the profile-blocks card opens `/profile/settings/layout`. The gear
  itself remains the 44 dp control from the profile reference.
- Settings data comes from `/api/mobile/me`; the old authenticated settings-HTML parser has
  been removed. Edits use the real `/api/user/*` and `/api/profile/layout` endpoints.
- Name-change success needs a paid credit (demo 0); custom-background upload needs the 100 BLD
  unlock (demo locked). The 3D skin viewer is represented by a 2D PNG preview in the same
  300 × 400 inset; the empty reference state is exact. Discord OAuth opens in the external
  browser and has no native callback.
- Statistics: empty and fewer-than-two-player states have no capture; the app renders the
  documented inset / skips compare. The compare selects intentionally clip nicknames at 375.
- My Audio: the owner populated row, disc-issued state and delete confirmation have no site
  reference. The demo account has 0 tracks/0 BLD and is back to that baseline; the temporary
  `Test Song` upload was deleted with its audio/cover files. The app center-crops covers
  automatically instead of the web's interactive crop modal, and the upload progress bar is
  implemented but the 12 KB test finished before a progress frame was captured.
- Wall was recaptured with the corrected header and real previews. Its comparisons use the
  same 1:1 system-bar-only crop as the Overview (app 87 px status + 48 px gesture; site
  1489 px from top; 1504×1489 canvases, no resize).
- Market search/sort is deliberately not redesigned: the 26.38 dp query field, 71.61 dp
  submit and overlapping sort chips reproduce the 375 px web defect. Tapping the field or
  `НАЙТИ` opens a working dialog. The feed row now uses the site metrics exactly: 67.25 dp
  row, 58.19 dp truncated title, inline seller/price and a wrapped date line. Detail,
  sales history and My use `GET /api/mobile/market/{key}` and `/api/mobile/market/my`; main
  stats/catalog/sales use `/api/mobile/market/main?q=&sort=`. JSoup and all market/shop HTML
  reading are gone. Item icons use Coil sampling and can look slightly softer than the web
  `pixelated` images. Active-lot rows use `sellerSkinUrl` (`PlayerHead` fallback) and real
  `itemCount`; verified with temporary 64/7-item listings. Buy/order/sell/cancel were tested
  with temporary DB fixtures and fully reverted.
- Shop products, orders and daily-availability now use `/api/mobile/shop`,
  paginated `/api/mobile/shop/orders` and `/api/mobile/shop/state`; the RSC extractor is
  deleted. Server `category`, `maxPerUser` and `casePrizes` are rendered directly, including
  all eight case prize rows. Balance auto-sizes from 127.38 to **154.03×42.92 at 100 BLD**
  and 167.36 at 1000, one line. Buy/spin still use `/api/shop/buy` and
  `/api/daily-bonus/spin`; `createdAt` now comes from the buy response. The wheel is a Canvas
  approximation with server-provided sectors and simplified token glyphs. The 0 BLD
  reference is captured; populated purchases/spin used temporary fixtures and were reverted.

- Seasons: `/seasons` and all five tabs are implemented; `/seasons/{n}` defaults to map.
  The list uses 343×136 cards (8 dp strip, 20 dp gaps). The tab panel is **343×86.53 dp**
  (8/6 padding; widths 79.02/79.02/70.42/61.81/87.63). Map inset is **315×216 at x30** with
  the grey line-art glyph; photo cards are **343×201.69** (inside mat, 6 dp radius,
  4 dp shadow); build uses a 60 dp emoji box, 16/24 missing link, 32 dp pre-block gap and
  16 dp inset gap. Results/build use `/api/mobile/seasons/{number}`, screenshots use
  `/api/photos?seasonId=` and the existing lightbox; season chat is read-only.
  BlueMap port 8100 is down, so the map tab is the site placeholder plus external browser
  launch; no WebView. Season 1 has no events/rewards/winners/modpack URL, so only empty
  states are referenced; season 4 provides the populated read-only chat log.
- Chat: Home docked panel is in flow (no floating window at 375), body 320 dp, composer 70 dp
  logged / 66 guest, 30 dp heads, nick colors, gold SYSTEM rows and no reply UI. The
  placeholder is non-wrapping and character-clipped to `Написать сообщ`. History is merged
  by id; SSE `/api/chat/stream` is backed by 15 s polling; the list follows the newest
  message until the reader scrolls up. Season chat empty is 294 dp with a two-line title;
  populated season 4 is newest-first with 14/12 rows, 16 dp padding, 40.375 dp head and a
  600 dp internal scroll. Final send/SSE retest ids 598/599 were deleted (0 e2e rows).
- Notifications, inventory, wallet and the remaining screens are next; unimplemented drawer
  rows show a “Раздел в разработке” note.
- Achievements/player/chat/gallery/comment content is live, so it will differ from captures.
