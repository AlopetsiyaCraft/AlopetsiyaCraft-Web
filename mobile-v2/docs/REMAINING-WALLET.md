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
- No DB seeding, no exchange submitted, no balance changes in this phase.

## Build

```
cd mobile-v2
JAVA_HOME="$HOME/.local/jdk/Contents/Home" ./gradlew assembleDebug
```

Result: **BUILD SUCCESSFUL** (2026-11-03, incremental after the final edits).
APK: `mobile-v2/app/build/outputs/apk/debug/app-debug.apk`.
Warnings in the build are the pre-existing project ones; the wallet code adds none.

## Needs visual/interaction verification (not done here)

1. 375 dp screenshot vs `site.png`: title/subtitle wrap, card heights, converter
   head/body split, input x=102.19, button 104.14×36, empty history 152.38.
2. Logged-in populated history: 20-row page, pagination next/prev, long reason
   truncation, negative red / positive green amounts, ru number grouping,
   Europe/Moscow date (compare a known ledger row).
3. Exchange both directions on a test account: preview values, minimum-25 case,
   insufficient funds, success copy + refreshed balances/ledger, keyboard action.
4. Guest invitation, menu/shop entry, back/home, status + navigation bar insets,
   IME lift and scroll-to-field.
5. Confirm no bottom tab bar and that the sticky header does not scroll away.
