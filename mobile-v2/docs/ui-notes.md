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

Bottom tabs are intentionally absent on Home. They belong only inside the profile screens later.

## Evidence

- `specs/home/{app.png,app-user.png,compare.png,notes.md}`
- `specs/menu/{app.png,app-guest.png,compare.png,compare-guest.png,notes.md}`
- `specs/login/{app.png,compare.png,notes.md}`
- `specs/register/{app.png,compare.png,notes.md}`

Screenshots were taken at 750×1624 / density 320 (375×812 dp). System bar areas are cropped in
Home/Menu comparisons and visible in the full Login/Register images. The emulator was restored
to 1080×2400 / density 420 afterwards.

## Known limitations / next up

- Achievements marquee is rendered in its untransformed start state (the reference harness also
  disables animation); it is not yet animated.
- Chat is read/send capable, but reactions/replies/linkify are not implemented.
- Light theme is not implemented; the drawer row is dark-only and says so when tapped.
- Profile, gallery, market, shop, seasons pages, notifications and the global data wiring are the
  next screens; drawer links currently show a “Раздел в разработке” note rather than navigating.
- Achievements/player/chat content is live, so it will differ from the captured references.
