# Wallet — remaining work

Route: **`/wallet`** → Compose destination **`wallet`** (branch `mobile-v2-wallet`).
Reference: `mobile-v2/specs/wallet/{spec.md,site.png}`; site sources
`src/app/wallet/page.tsx`, `src/components/WalletExchange.tsx`.

## Implemented

- Logged-in screen: 375 dp site shell — header, `КОШЕЛЁК` + subtitle,
  BLD card (156 dp), chips card (140 dp), converter panel (284.48 dp idle),
  history panel (152.38 dp empty), no bottom bar.
- Converter: both directions, 25:1 rule copy, numeric amount (keyboard Done submits),
  live preview (`Фишек получишь` / `Болдов получишь` / `Минимум для обмена`),
  disabled submit until a positive amount, busy state, API success/error messages,
  re-fetch of balances + ledger after exchange.
- History: `GET /api/mobile/wallet?limit=20&offset=` pages of 20;
  reason, signed amount, balance-after, and `dd.MM, HH:mm` Europe/Moscow date;
  20-row pagination footer (`Назад`/`Вперёд`, range, total) when `total > 20`.
- Empty state: exact site copy and «последние 0» head.
- Auth gate: guest sees a site-style login invitation panel instead of the site's
  redirect; no data request is made while logged out. `sessionReady` prevents a
  guest/loading flash.
- Safe areas (`statusBars` + `navigationBars`) and IME padding around the scroll
  viewport so the converter stays above the keyboard.
- Focus handling: `BringIntoViewRequester` on the converter, triggered by field focus,
  IME and converter-height changes; the request includes the navigation-bar inset +
  12 dp so the submit/error stay above the keyboard (not just the field).
- H1 uses `TextOverflow.Visible` so the Ё diaeresis paints outside the fixed 28.5 dp
  line box without changing the title/subtitle layout.
- Minimal navigation wiring only: drawer «Кошелёк», shop service card, debug
  `start_route=wallet`.

## Files

New:
- `mobile-v2/app/src/main/java/ru/alopetsiyacraft/app/core/net/WalletModels.kt`
- `mobile-v2/app/src/main/java/ru/alopetsiyacraft/app/ui/wallet/WalletScreen.kt`
- `mobile-v2/app/src/main/java/ru/alopetsiyacraft/app/ui/wallet/WalletViewModel.kt`
- `mobile-v2/app/src/main/java/ru/alopetsiyacraft/app/ui/wallet/WalletFormat.kt`
- `mobile-v2/app/src/main/res/drawable/ic_coin.xml`

Modified:
- `mobile-v2/app/src/main/java/ru/alopetsiyacraft/app/core/net/ApiClient.kt`
  (`getMobileWallet`, `exchangeWallet`)
- `mobile-v2/app/src/main/java/ru/alopetsiyacraft/app/ui/nav/AppRoot.kt`
  (`wallet` start route/destination; shop and drawer navigation)

## Spec gaps / assumptions

- `/wallet` is auth-gated on the site and redirects guests. There is no guest
  capture; the app keeps the site card style (grass strip, `mc-head`, green
  button) with copy written for this screen. Login currently returns to Home,
  not back to `/wallet`.
- Only the logged-in **empty** wallet was captured (0 BLD, 0 chips, 0 rows).
  Populated rows follow the page.tsx markup (reason / signed amount / balance /
  date) but are not visually verified. The site has no pagination UI; the app
  adds a footer because the mobile API exposes `limit`/`offset`/`total` and the
  task asks for 20-row pages.
- Live preview, busy, success and error states are not in the capture. Copy and
  ordering come from `WalletExchange.tsx`; at 375 the site stacks preview/button
  below the amount row, so the converter panel grows when a preview/message is
  visible. The idle panel keeps the measured 284.48 dp.
- The coin is a new local vector approximation of the site's inline SVG coin
  (same 16 dp stroke coin inside a 28 dp `mc-panel-flat`). Not compared on device.
- Amount input accepts digits only (max 9), then `> 0` is required; balance
  sufficiency is still enforced by `POST /api/wallet/exchange`, exactly as on
  the site (402 `Недостаточно болдов/фишек`).
- The site head shows `последние {rows loaded}` (20 max). The app keeps that
  accent for the current page and puts the absolute range/total in the footer.
- Pass 1 shipped without DB writes. Pass 2 used temporary balances for the real
  exchange checks and restored them (see QA pass 2).

## Build

```
cd mobile-v2
JAVA_HOME="$HOME/.local/jdk/Contents/Home" ./gradlew assembleDebug
```

Result: **BUILD SUCCESSFUL** (2026-11-03, incremental after the final edits).
APK: `mobile-v2/app/build/outputs/apk/debug/app-debug.apk`.
Warnings in the build are the pre-existing project ones; the wallet code adds none.

## QA pass 2 (title + IME)

Installed on `emulator-5554`, 750×1624 px @ 320 dpi (375×812 dp), logged in as
`e2e_runner`. Evidence: `mobile-v2/specs/wallet/{wallet-title-compare-375.png,
wallet-ime-375.png, wallet-compare-375.png, app.png, app-converter.png,
wallet-preview-*.png, wallet-error-*.png, notes.md}`.

- **H1 Ё fixed.** `TextOverflow.Visible` on the existing 30/28.5 title style. H1 text
  bounds are still content y112–140.5 and subtitle y144.5–184.5. Site title ink is
  y216–279 px; app content ink is y215–278 px (dots included), so the 1 px delta is
  font rasterisation only.
- **Focus fixed.** From scrollY 0, focus auto-scrolls ≈348 dp and puts the converter at
  y236–521 dp with the IME top at y557 (36 dp gap). The field outline is y405–454,
  the submit is y463–499 (58 dp above the IME). Dynamic preview/error growth re-runs
  the request, so errors remain visible above the keyboard.
- Re-verified previews and real POST error paths: `Недостаточно болдов`,
  `Можно обменять минимум 25 фишек`, `Недостаточно фишек`; the disabled empty-amount
  state still holds. Also ran both real success exchanges with temporary balances:
  `100/100 → 4 BLD → 96/200` (`Обменяно 4 BLD → 100 фишек`) and
  `90 chips → 99/125` (`Обменяно 75 фишек → 3 BLD`, remainder 15 stays). Temporary
  balances and ledger rows were removed; `e2e_runner` is back to 0/0, 0 rows.
- Emulator restored to 1080×2400 / density 420.

## Needs visual/interaction verification

1. ~~375 dp screenshot vs `site.png` shell/title/history.~~ Verified in pass 2;
   `wallet-compare-375.png` is 1504×1489 with only system insets cropped.
2. Logged-in populated history: 20-row page, pagination next/prev, long reason
   truncation, negative red / positive green amounts, ru number grouping,
   Europe/Moscow date (previous QA evidence; unchanged by pass 2).
3. ~~Exchange success copy + refreshed balances/ledger.~~ Verified in pass 2 with
   temporary 100/100 balances; both directions, success copy, refreshed ledger and
   remainder behaviour passed. Account restored to 0/0.
4. ~~Guest invitation, status/navigation insets, keyboard lift.~~ Guest gate unchanged;
   focus/IME verified in pass 2. Menu/shop navigation unchanged.
5. ~~No bottom tab bar / sticky header.~~ Verified in pass 1.
