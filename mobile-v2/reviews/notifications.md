# Notifications review

**Verdict: match** — the bell, badge, anchored panel, empty/read/unread states and
mark-all behaviour match the site reference. The panel's left-edge clamp is the documented
deliberate fix for the web clip; the only integration gap is the acknowledged
wallet/inventory link fallback.

Captured on **emulator-5556** (parallel pass; 5554 remained with Wallet QA), installed
`mobile-v2/app/build/outputs/apk/debug/app-debug.apk` built 2026-11-03 18:48, **375×812 dp**
(750×1624 px / density 320), logged in as `e2e_runner`. Server `http://10.0.2.2:3001`.
All dp values below are raw pixels ÷ 2. Emulator restored to 1080×2400 / density 420.

## Evidence

- Site: `specs/notifications/site.png`, `site-full.png`, `metrics.json`
- App: `reviews/evidence/notif-01-empty.png` (empty), `notif-02-badge1.png`,
  `notif-03-badge1-closed.png`, `notif-05-read-both.png`, `notif-06-badge0-closed.png`,
  `notif-07-badge9.png`, `notif-08-list-scrolled.png`, `notif-09-item-read-inline.png`,
  `notif-10-mark-all.png`, `notif-11-badge9plus-closed.png`,
  `notif-12-badge9plus-panel.png`, `notif-13-long-body.png`,
  `notif-14-link-shop.png`, `notif-15-link-market.png`, `notif-16-link-seasons.png`,
  `notif-17-link-wallet-toast.png`, `notif-18-link-profile-pomya.png`,
  `notif-19-link-inventory-toast.png`, `notif-20-empty-after-cleanup.png`,
  `notif-22-loading.png`, `notif-23-error.png`, `notif-24-retry-ok.png`,
  `notif-26-guest-header.png`, `notif-28-final-empty-home.png`
- Measurements were taken from the 2× screenshots (colour runs and `uiautomator` bounds).

## Bell and header

- Content begins at **y 43.5 dp** (status-bar/safe inset). Logged-in header **80 dp**
  (10 grass + 68 row + 2 border), guest **72 dp** — same as the site's 80/72.
- Bell **36×36 dp at x 267, header-relative y 26** (screen y 69.5–105.5), icon **16 dp**,
  `mc-panel-flat` #363636, 2 dp black border. This is the site's x 267 / y 26 / 36×36
  exactly. `contentDescription` is `Уведомления` at 0 and appends
  `, непрочитанных: N` when unread (accessibility improvement).
- Guest: no bell, only the menu button (`notif-26-guest-header.png`). Bell is present on
  Home, Profile, Shop, Market and Seasons headers.
- Badge: **16×16 dp**, red **#d64545**, 1 dp black border, **8.8 sp** white text, offset
  **4 dp top / 4 dp right**; `1` at 1 unread, `9` at 9, **`9+` at 10** (10 unread shows
  `9+`, not `10+`). At 9+ the text still fits the 16 dp square. No badge at 0.
  Measured outer red-border box `582–613 × 131–162 px` = 16×16 dp, top-right overflow 4 dp
  past the 36 dp bell.

## Panel

- Outer **320 dp** wide at **x 8**, right edge **328** (`x 16–655 px`), top **113.5 dp**
  = bell bottom 105.5 + **8**. Header-relative y is **70 dp**, exactly the site's panel y.
  Height is content-driven: empty **113.5 dp**, max list **361.5 dp** (37.5 head + 320 list
  + 4 borders).
- **Deliberate deviation:** the web panel is `right:0` on the 36 dp bell and starts at
  **x −17**, clipping `УВЕДОМЛЕНИЯ`. At 375 the app clamps the left edge to 8 dp, so the
  right edge is **328** — 25 dp past the bell's right edge (303). With a fixed 320 dp width,
  right-aligning to the bell and staying on-screen at 375 are mutually exclusive; this is
  the spec's recommended 8 dp clamp, not a regression.
- `mc-panel`: #2b2b2b, 2 dp black border, inset highlight/shadow, hard **4 dp** black
  shadow to the right/bottom. It is a Popup at z 50, overlays the hero/page without
  shifting layout. Status bar/gesture areas are respected.
- Head: **316×37.5 dp** inner, #363636, 10.88/16.32 sp **700**, uppercase, letter-spacing
  1.088 sp, padding 9.6/14.4, 2 dp bottom border; `УВЕДОМЛЕНИЯ` exact. `Прочитать все`
  (9.28 sp, green #7dbb52) appears at unread > 0 and is hidden at 0.
- Empty: 316×72 dp, padding 16, **14/20 sp #a0a0a0** centred, copy exactly
  `Пока пусто. Здесь появятся заявки, комментарии и заказы.`
- Loading `Загрузка…` and error `Не удалось загрузить уведомления` + `ПОВТОРИТЬ` are
  present; both are panel states added on Android (the spec documents loading only).
- Scroll region max **320 dp** (640 px), 20 items loaded (API/page size 20; a 21st row is
  not loaded, matching the site's `limit=20`). Rows scroll under the fixed head. Android's
  `verticalScroll` shows no persistent custom scrollbar; the clipped next row is the
  affordance. This is a platform difference, not a content/layout error.

## Rows and states

- Row: padding **12/10 dp**, gap 10, type dot **8×8** at x22 (after 10 panel inner + 12
  padding), title **14/19.25 sp** (site `leading-snug`), body **12/16 sp** with **2-line
  clamp**, time **9.28/14 sp** muted, unread right dot **6×6** green, divider **2 dp**
  black/40. Measured row heights **91.5 / 89.5 dp** for two-line-body rows.
  The spec's “14/20 title, 12/16 timestamp” does not match the current live source: the
  title comes from `leading-snug` (14/19.25) and the timestamp from `text-[0.58rem]`
  (9.28 sp). The app matches those live values; its 14 dp timestamp line box is 6 dp
  shorter than the site's inherited 20 px line box, so a two-line row is ~91.5 dp instead
  of ~97.25 dp. No content clips and the type dot/time stay aligned; this is the accepted
  font/line-box difference, with the spec's item values treated as stale.
- Unread row background measured **(47,52,45)** = `rgba(93,156,60,.08)` over #2b2b2b,
  exact; read row #2b2b2b transparent. Type dots verified: friend/friend_accept
  **#7dbb52**, comment **#4a90e2**, shop/currency **#f2c94c**, system **#a0a0a0**.
- Long body clamps to exactly two lines with an ellipsis and keeps the timestamp visible
  (`notif-13-long-body.png`).
- Dates render `dd.MM, HH:mm` (`03.11, 18:59`, `02.11, 19:01`) from the API ISO value,
  matching the site `Intl` output for the same timestamps.

Interactions verified with temporary fixtures:

- **Per-item read, no link:** tapping `Обновление сервера` marked it read in the DB, kept
  the panel open, removed the tint/right dot and decremented badge 9 → 8
  (`notif-09-item-read-inline.png`).
- **Per-item read, link:** tapping the valid `pomya` row opened the profile and set
  `read_at`; shop, market and `seasons/4` rows opened the Shop, Market and Season 4 screens
  and closed the panel (`notif-14`–`notif-16`, `notif-18`).
- **Mark all:** `Прочитать все` cleared 8 unread in one request, hid itself, removed all
  tints/dots and cleared the badge; DB `read_at` set on every row (`notif-10`).
- **Badge states:** 1 (`notif-02/03`), 9 (`notif-07`), 9+ at 10 unread
  (`notif-11/12`), 0 (`notif-06`).
- **20 rows:** scrolled from `Новая заявка в друзья` through 20 distinct rows to
  `Заявка принята` (`notif-08`); the oldest fixture was correctly outside the page.
- **Dismissal:** outside tap closes; system Back closes; tapping the bell again closes.
  The Android popup consumes the outside tap instead of click-through; page scrolling
  under the panel is not possible while it is open (platform behaviour, no layout shift).
- **Loading/error/retry:** delaying the notifications endpoint (test proxy on host only,
  base URL switched at runtime and restored) showed `Загрузка…`; returning 503 showed the
  red error + `ПОВТОРИТЬ`; retry with the endpoint restored returned the empty state.
- **Wallet/inventory fallback (acknowledged):** `/wallet` and `/inventory` rows close the
  panel, mark read and show Toast `Раздел в разработке`
  (`notif-17-link-wallet-toast.png`, `notif-19-link-inventory-toast.png`). This is a real
  router gap: the app has Wallet/Inventory screens and the server emits `/wallet` for shop
  refunds, but `openNotificationLink` has no `/wallet` or `/inventory` branch. It is
  recorded as an accepted known gap for this pass, not a panel design blocker.

## Cleanup

- Temporary fixtures used the `e2e_runner` account only; DB baseline was 0 notifications,
  0 unread. All fixture rows (ids 102–123) were deleted; final
  `select count(*), sum(read_at is null)` = **0, 0**. No balances, orders or other tables
  touched.
- Base URL restored to `http://10.0.2.2:3001`, session left logged in as `e2e_runner`.
  Test proxy stopped; no app/spec/backend edits; nothing committed.
- Display restored to 1080×2400 / density 420 after the final capture of the empty Home
  panel (`notif-28-final-empty-home.png`).

## Differences from the reference

1. Panel x **8** vs site **−17** (documented clamp); right edge 328 vs 303.
2. Panel screen y **113.5** vs site 70 because of the Android status-bar inset; the
   header-relative y is exactly 70 and the bell-bottom gap is exactly 8.
3. Item title/timestamp line heights follow the live source, not the spec's rounded
   `14/20` and `12/16`; glyph sizes match the source, the app's 14 dp timestamp line box
   makes a two-line row ~6 dp shorter than the web line box.
4. No persistent custom scrollbar (Android scroll affordance); no hover colour (touch).
5. Loading/error/retry are Android additions; the panel remains functional through both.
6. Acknowledged wallet/inventory notification-link fallback (toast instead of navigating).
