# Shop — Android implementation evidence

Captured 2026-11-03 at 375×812 dp (750×1624 px, density 320), dark, logged in as
`e2e_runner`, dev site `http://10.0.2.2:3001`. Reference: `spec.md`, `site*.png`.

## Files

| File | State |
|---|---|
| `app-wheel.png` | `/shop` top: title, daily wheel, spin button, balances |
| `app-catalog.png` | catalog with balance/categories and first cards |
| `app-catalog-card.png` | catalog scrolled to the reference card position |
| `app-cases.png` | case cards with the restored eight prize rows |
| `app-services.png` | purchases empty + services |
| `app-balance-100.png` | 100 BLD, auto-sized balance panel (154.03 dp) |
| `app-balance-1000.png` | 1000 BLD, auto-sized one-line balance panel |
| `app-buy-dialog.png` | buy confirmation for «Титул в чате» |
| `app-buy-success.png` | purchase success, balance 75 BLD, message |
| `app-purchases.png` | JSON order row for the shop purchase |
| `app-spin-result.png` | daily spin result (+25 chips) |
| `app-spin-countdown.png` | reloaded unavailable state with countdown |
| `compare-*.png` | 1:1 site/app comparisons; app removes 87 px status + 48 px gesture, site is cropped to 1489 px (no resize) |
| `compare-cases.png` | 1:1 crop of the case card and all eight prize rows |

## API wiring

- Products → `GET /api/mobile/shop` (now uses server `category`, `maxPerUser`,
  `casePrizes`).
- Purchases/counts → paginated `GET /api/mobile/shop/orders?limit=50&offset=N`, paged
  until `total` is reached.
- Balance/chips/spin availability/prize sectors → `GET /api/mobile/shop/state`.
- Buy → `POST /api/shop/buy`; spin → `POST /api/daily-bonus/spin`.
- `ShopRepository.kt` (RSC extraction) is deleted. There is no `getShopHtml`,
  `parseShopBootstrap`, `initialOrders`, `purchasedCounts` or RSC marker code left.

## Balance fix (verified)

- 0/75 BLD: **127.38×42.92**; `БАЛАНС 0 BLD` one line.
- 100 BLD: **154.03×42.92**; label/value/unit one line, no `B`/`LD` wrapping.
- 1000 BLD: **167.36×42.92** (one extra digit); all text one line.
- Width is derived from the digit count of the balance:
  `127.38 + 13.325 × (digits − 1)`, with 2 digits and fewer staying at the 127.38 minimum.

## Other visual states

- Wheel panel **343×615.14**, hub 72 dp, eight server-provided prize sectors; tokens are
  simplified Canvas glyphs (documented approximation).
- Categories now come directly from the server `category` field; widths
  **52.38 / 101.13 / 76.75 / 76.75**; filtering exercised (`УСЛУГИ` showed only the
  name-change product, `КОСМЕТИКА` showed title/nick/cape/frames).
- 14 products render one column with 48 dp icons, 343-wide cards and 32 dp controls.
  `maxPerUser` comes from the endpoint; the frames/background show `до 1 шт.` and the
  computed purchase count. 0 BLD shows disabled `НЕ ХВАТАЕТ N BLD`.
- Case cards render `ВОЗМОЖНЫЕ ПРИЗЫ` with all eight server-provided label/chance rows
  (for example `40 BLD 34%` … `Питомец: кот 3%`).
- Purchases and max-per-user counts use every page of the paginated orders endpoint;
  order dates are the server `createdAt`.
- Services/cards unchanged: 10 BLD / `К МУЗЫКЕ`, `1 BLD = 25 фишек` / `В КОШЁЛЁК`.

## Actions verified

1. **Purchase** — temporary 100 BLD, first product 25 BLD; confirm dialog,
   `POST /api/shop/buy`, balance 100→75, success message, order row `#66` visible.
   `/api/mobile/shop/orders` returned the order and `totalSpent`.
2. **Spin** — state endpoint reported `available:true`; spin returned `+25 chips`,
   balance 75 BLD / 25 chips, hub `ЖДИ`, countdown shown. Relaunch showed the same
   unavailable state parsed from `dailySpin.nextAt`.
3. **Categories / disabled buys** verified at 0 BLD after cleanup.

All fixtures, shop orders, wallet ledger rows, daily-spin rows and the temporary BLD/chips
were removed. Final: `e2e_runner` 0 BLD / 0 chips / daily bonus null, 28 shop orders,
67 wallet rows.

## Blockers / limitations

- The daily wheel is a Canvas approximation with simplified gold/purple token glyphs.
