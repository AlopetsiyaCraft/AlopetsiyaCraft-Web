# Wallet — Android evidence (QA pass 2)

Built and installed on **emulator-5554** only; **750 × 1624 px @ 320 dpi = 375 × 812 dp**,
logged in as `e2e_runner`, base URL `http://10.0.2.2:3001`. App screenshots include the
87 px status bar and 48 px gesture area; comparisons crop only those system insets.

## Fixes

### 1. H1 `КОШЕЛЁК` ⬅ Ё restored

The H1 used Compose's default `TextOverflow.Clip` with a 28.5 dp line box, so the Ё
diaeresis was clipped while the text layout stayed correct. The title now uses
`TextOverflow.Visible`; line height, font size (30/28.5), layout box and baseline are
unchanged.

Measured on the device (content coordinates, status bar removed):

| Item | Site | App |
|---|---|---|
| H1 text layout | x16, y112, 28.5 dp high | x16, **y112–140.5**, 28.5 dp high |
| H1 glyph ink incl. Ё | x30–321 px, y216–279 px | x31–321 px, **y215–278 px** |
| Main cap top / bottom | y229 / y279 px | **y229 / y278 px** |
| Subtitle layout | y144.5–184.5, 40 dp | **y144.5–184.5**, 40 dp |

The diaeresis is present in `wallet-title-compare-375.png` (site top, app bottom);
the 1 px (0.5 dp) ink shift is font rasterisation, not a layout change. The guest screen
uses the same `WalletTitleBlock`, so it gets the same fix.

### 2. Focus keeps the whole converter above the IME

`ExchangePanel` now owns a `BringIntoViewRequester`; a 120 ms debounced effect runs on
amount-field focus, IME inset changes and converter size changes. The requested rect is
extended below the panel by the navigation-bar inset + 12 dp, because the IME inset
excludes the navigation strip that the keyboard also covers.

Reproduced from **scrollY = 0** (cold start), tapping the amount field:

| Measurement | Value (full-screen dp) |
|---|---|
| Keyboard top | **y557** (raw 1114 px; IME inset 510 px / 255 dp) |
| Converter panel | **y236–521**, height 285 dp (source 284.48) |
| Amount field outline | **x99–340, y405–454** (field row 42.84 dp + 2 dp focus ring) |
| `ОБМЕНЯТЬ` outer button | **x38–142, y463–499**, 36 dp high |
| Gap, panel bottom → IME | **36 dp** |
| Gap, submit bottom → IME | **58 dp** |
| Automatic scroll offset | **≈348 dp** from scrollY 0 |

No manual swipe. Dynamic converter growth is covered too: the effect re-runs when the
preview/error/success changes the panel height, so `Недостаточно болдов` remains fully
visible while the keyboard is open (`wallet-error-bld-375.png`).

## Validation / exchange checks

The code path was exercised against the real API. A temporary balance of
**100 BLD / 100 chips** was used, then both exchanges were run:

1. BLD → chips, `10` → preview `Фишек получишь: 250 фишек`; POST returns
   `Недостаточно болдов` in red. Button re-enables, amount/preview persist.
2. Chips → BLD, `10` → preview `Минимум для обмена: 25 фишек`; POST returns
   `Можно обменять минимум 25 фишек` in red.
3. Chips → BLD, `25` → preview `Болдов получишь: 1 BLD`; POST returns
   `Недостаточно фишек`.
4. Empty amount keeps `ОБМЕНЯТЬ` disabled at 0.55 opacity.
5. **BLD → chips success:** `4 BLD` → `100 фишек`. Balances `100/100 → 96/200`,
   success `Обменяно 4 BLD → 100 фишек`, ledger rows `−4 BLD` (96) and `+100 фишек`
   (200). See `wallet-success-bld-375.png`.
6. **Chips → BLD success:** `90 chips` → spends 75, receives 3. Balances
   `96/200 → 99/125` (remainder stays), success `Обменяно 75 фишек → 3 BLD`,
   ledger rows `+3 BLD` (99) and `−75 фишек` (125). See
   `wallet-success-chips-375.png`.

Both success messages stay fully above the IME thanks to the height-triggered
re-scroll. Temporary balances and the four ledger rows (`id 189–192`) were removed;
`e2e_runner` is back to **0 BLD / 0 chips**, 0 ledger rows, `wallet_ledger` sequence 188.

## Evidence

| File | What |
|---|---|
| `app.png` | Logged-in page top, fixed H1, 750 × 1624 |
| `app-converter.png` | Converter + empty history after a manual scroll |
| `wallet-title-compare-375.png` | 620 × 310 title crop: site top, app bottom |
| `wallet-compare-375.png` | 1504 × 1489 1:1 idle comparison; only system insets cropped |
| `wallet-ime-375.png` | Focus from scrollY 0, keyboard open, whole converter above IME |
| `wallet-preview-bld-375.png` | BLD preview 250 chips |
| `wallet-error-bld-375.png` | `Недостаточно болдов`, fully above IME |
| `wallet-preview-chips-min-375.png` | minimum-25 chips preview |
| `wallet-error-chips-375.png` | `Можно обменять минимум 25 фишек` |
| `wallet-error-chips-insufficient-375.png` | `Недостаточно фишек` at 25 chips |
| `wallet-balances-100-375.png` | Temporary 100 BLD / 100 chips before the success runs |
| `wallet-success-bld-375.png` | `4 BLD → 100 фишек`; 96/200 |
| `wallet-success-chips-375.png` | `90 chips → 3 BLD`; 99/125, 75 spent |

## Notes / limitations

- Pagination, guest gate, drawer/shop entry points and empty history are unchanged and
  were not re-captured in this pass (previous review covers them).
- Emulator restored to **1080 × 2400 / density 420** after capture.
