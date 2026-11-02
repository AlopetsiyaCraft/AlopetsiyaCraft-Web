# Wallet — `/wallet` (empty balances / exchange card)

Source: `src/app/wallet/page.tsx`, `WalletExchange`.
Auth-gated. Captured **2026-11-02 23:39 MSK**, 375 × 812, DPR 2, dark, logged in as
`e2e_runner` (0 BLD, 0 chips, no ledger entries).

Screenshots:

| File | What |
|---|---|
| `site.png` | viewport at scrollY = 0 |
| `site-full.png` | full page 750 × 2058 (1029.36 CSS) |
| `metrics.json` | computed metrics |

---

## 1. Page shell

- Sticky site header **375 × 80** at y 0, z 50 (logged-in).
- Main x 0, y 80, **375 × 949.36**, padding `32px 16px`, max-width 768; no bottom bar.
- Body `#121212`; shared tokens (`home/spec.md` §1).
- Title block x 16, y **112**, **343 × 72.5**:
  - H1 `КОШЕЛЁК`: 343 × 28.5, 30/28.5 700 uppercase, shadow 3 px.
  - Subtitle: y **144.5**, **343 × 40**, 14/20 `#c4c4c4`:
    `Болды — для покупок на сайте. Фишки — для казино в Minecraft.`
- Body column x 16, y **204.5**, **343 × 620.48**, gap 24.

## 2. Balance cards

- BLD card: x 16, y **204.5**, **343 × 156**, `mc-panel`, padding **20**.
  - Header row: 28 × 28 `mc-panel-flat` coin icon + label `БОЛДЫ` **11.2 px / 16.8 px**, 700 uppercase
    letter-spacing 1.568, muted.
  - Value: x 38, y **266.5**, **299 × 32**, font **30 px / 30 px monospace** (400),
    `#7dbb52`: `0` + `BLD` **14 px / 20 px** muted.
  - Note: x 38, y 306.5, 299 × 32, 12/16 muted:
    `Покупки на сайте: пластинки и не только.`
- Chips card: x 16, y **376.5**, **343 × 140**, `mc-panel`, padding 20.
  - Label `ФИШКИ`; value `0` + `фишек` at y 438.5, 30/30 mono gold `#f2c94c`.
  - Note at y 478.5, 12/16 muted: `Казино на сервере — только за фишки.`
- Both cards: 2 px black border, inset highlight/shadow, 4 px offset.

## 3. Converter card

- Panel x 16, y **540.5**, **343 × 284.48**, `mc-panel`, overflow hidden.
- Head: x 18, y 542.5, **339 × 40.38**, `mc-head` title `КОНВЕРТЕР`.
- Body x 18, y 582.88, **339 × 240.11**, padding **20**.
  - Rule text x 38, y 602.88, **299 × 40**, 14/20 muted:
    `1 BLD = 25 фишек. Обратно — целыми пачками по 25 фишек.`
  - Direction row x 38, y **658.88**, **299 × 37.27**, gap 8:
    - `БОЛДЫ → ФИШКИ` **145.5 × 37.27**, active: bg `#5d9c3c`, text `#0f1a08`;
    - `ФИШКИ → БОЛДЫ` **145.5 × 37.27**, inactive: bg `#121212`, text `#c4c4c4`.
    Both 11.52/17.28 700 uppercase, padding 8/12, border 2 black.
  - Amount row at y **712.14**: label `Сколько` **11.2 px / 16 px**, uppercase, letter-spacing 0.56 px, muted at x 38;
    number input **234.81 × 42.84** at x **102.19**, `mc-input`, font 16/22.857,
    padding 8/11.2, placeholder `10`.
  - `ОБМЕНЯТЬ` button x 38, y **766.98**, **104.14 × 36**, `mc-btn-primary`,
    padding 8/15.2, 12/16 600; **disabled while amount is empty** (opacity .55).
  - Live preview appears next to/below the input after a valid amount
    (`Фишек получишь: N фишек` / `Болдов получишь: N BLD`); error/success messages appear
    below the row (`#d64545` / `#7dbb52`). None are present idle.

## 4. History

- Panel x 16, y **844.98**, **343 × 152.38**, `mc-panel`.
- Head x 18, y 846.98, **339 × 40.38**: `ИСТОРИЯ ОПЕРАЦИЙ` + `последние 0`
  (9.6 px / 14.4 px normal-case muted).
- Empty body x 18, y 887.36, **339 × 108**, padding **24**, 14/20 muted:
  `Операций пока нет. Здесь появятся покупки, бонусы и обмены.`
- With entries, rows show reason, signed amount (`+` green / `−` red), balance-after and
  date in a 4-part flex row; not captured.
- Page ends at **1029.36** (217.36 below the viewport).

## 5. Exact visible text

```
КОШЕЛЁК
Болды — для покупок на сайте. Фишки — для казино в Minecraft.
БОЛДЫ
0
BLD
Покупки на сайте: пластинки и не только.
ФИШКИ
0
фишек
Казино на сервере — только за фишки.
КОНВЕРТЕР
1 BLD = 25 фишек. Обратно — целыми пачками по 25 фишек.
БОЛДЫ → ФИШКИ
ФИШКИ → БОЛДЫ
Сколько
ОБМЕНЯТЬ
ИСТОРИЯ ОПЕРАЦИЙ
последние 0
Операций пока нет. Здесь появятся покупки, бонусы и обмены.
```

## 6. Dynamic values

- BLD/chips balances, ledger entries/counts, conversion preview/result/error;
- conversion direction, amount, busy state;
- header BLD chip (hidden on mobile header but present in data).

Static: page/title/card/panel geometry, labels, empty history text, 25:1 rule.

## 7. Fixed / safe area / interaction

- Sticky header z 50; no bottom bar. Page scrolls.
- Conversion calls `/api/wallet/exchange`; disabled until a positive integer amount is
  entered. No exchange was submitted.
- On Android apply status/navigation-bar insets; keep the converter above the IME when the
  number keyboard is open.

## 8. Data limitation

- The test account is empty: 0 BLD, 0 chips, 0 ledger entries. Filled history/positive-red
  rows are not captured. No exchange was performed.
