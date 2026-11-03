# Shop review

**Verdict: match**

The catalog **БАЛАНС** panel now auto-sizes at 0/100/1000 BLD. Case prize rows and the
JSON-backed purchases/orders state are present.

Fresh install of `mobile-v2/app/build/outputs/apk/debug/app-debug.apk` (built 2026-11-03
15:23), 375×812 dp, logged in as `e2e_runner`.

## Evidence

- Site: `specs/shop/site.png`, `site-catalog.png`, `site-services.png`, metrics
- App: `reviews/evidence/shop-wheel-375.png`, `shop-catalog-375.png`, `shop-balance-100-375.png`, `shop-balance-1000-375.png`,
  `shop-cases-375.png`, `shop-services-375.png`,
  `shop-purchases-375.png`, `shop-buy-dialog-375.png`, `shop-buy-success-375.png`,
  `shop-spin-result-375.png`
- 1:1 comparisons: `shop-compare-wheel-375.png`, `shop-compare-services-375.png` —
  **1504×1489**; app removes only the 87 px status bar and 48 px gesture area, site cropped
  to 1489 px from the top. No resizing.
- Balance evidence: `shop-balance-100-375.png`, `shop-balance-1000-375.png`; site
  auto-width at 100 BLD is **154.03 dp** (`shop-balance-site-100-375.png`).
- Case evidence: `shop-cases-375.png` (both case cards with 8 prize rows).

## Shell and wheel

- Header 80, 16 dp sides, no bottom bar. Title at 112; subtitle 3 lines.
- Wheel panel **343×615.14**; app panel top **230.5** vs site **228.5** (+2 dp from the
  H1 line-box). Head 41.19 with gold ★ and `РАЗ В ДЕНЬ`; wheel **303 dp**; hub **72 dp**.
- Eight 45° sectors reproduce the site labels exactly:
  `1 BLD`, `25 BLD`, `3 BLD`, `5 BLD`, `10 BLD`, `25 фишек`, `50 фишек`, `100 фишек`.
  The custom Canvas matches sector colours, token positions and label angles. Tokens are
  simplified (`B` gold square / `≡` purple square) rather than the site's stacked gold and
  purple chips; this is the documented visual approximation, not the blocker.
- Spin states verified with a real daily spin on this build: hub becomes **`ЖДИ`**,
  countdown **`Следующая попытка через 08:15:28`**, result **`Выпало +3 BLD`**, balance
  **78 BLD / 0 фишек** after the test purchase; the action is no longer offered. The
  result is the API’s returned prize, not a hardcoded value. The spin row/wallet state was
  removed afterwards.
- Wheel/button/copy/balance safe area is intact; no text clips in the wheel panel.

## Catalog — fix verified

- Balance panel measured at **0 / 100 / 1000 BLD**: **127.5 / 154.0 / 167.5 dp**
  (source formula 127.38 / 154.03 / 167.36; sub-dp rounding). Site at 100 BLD is
  **154.03×42.92**. Label/value/`BLD` stay on one line at all three values; no clipping.
- Categories: **52.38 / 101.13 / 76.75 / 76.75 dp**, gap 4; active `ВСЕ` green; client-side
  filtering present.
- **14 products** now load from the JSON APIs in one column, 343 wide, 20 padding, 48 icon,
  12/16 buy controls, two case cards with **8 prize rows/chances each**, `до 1 шт.` limits
  and disabled `НЕ ХВАТАЕТ N BLD` controls at 0 BLD.
- Item icons are emoji/text on the cards, matching the site's icon treatment; no clipping
  found in card titles/descriptions/prize lists.
- Purchases: empty state matches; after a real purchase on this build, `МОИ ПОКУПКИ`
  showed `#67 Титул в чате −25 BLD ЖДЁТ ВЫДАЧИ 03.11., 15:41`, balance **75 BLD**.
  Purchase dialog and success message match the site copy.

## Services

- Section and two cards match: **КАСТОМНАЯ ПЛАСТИНКА** 10 BLD / `К МУЗЫКЕ`, and
  **КАЗИНО-ФИШКИ** `1 BLD = 25 фишек` / `В КОШЕЛЁК`, with the CD/slot icons.
- No clipping; `К МУЗЫКЕ` routes to the music tab and `В КОШЕЛЁК` opens the external wallet.

## Actions and cleanup

- Temporary 100 BLD purchase: confirmation, `POST /api/shop/buy`, balance 75, order row and
  success message all verified.
- Daily spin: `POST /api/daily-bonus/spin` returned +3 BLD; hub/countdown/result verified.
- Disabled 0 BLD state was rechecked after cleanup; every buy control is disabled.
- Temporary BLD/chips, purchase order, wallet rows and daily-spin rows were removed; final
  `e2e_runner` balance is **0 BLD / 0 chips**, daily spin state null, shop orders back to 28,
  wallet rows 67.

No bottom navigation; header sticky and gesture area respected. Product-card icons are
emoji glyphs, as on the site, so there is no bitmap pixelation to compare. The wheel
Canvas/token approximation is accepted as documented.

The catalog, purchases, order list and wheel prizes now come from
`/api/mobile/shop/products`, `/api/mobile/shop/state` and `/api/mobile/shop/orders`; no
Shop SSR/RSC parser remains. Only the residual **+2 dp** H1 line-box offset at the top of
wheel/catalog remains, accepted.

The 1000 BLD balance screenshot is `shop-balance-1000-375.png`; all temporary BLD/chips,
orders, wallet and spin rows were restored to 0/0, 28 orders, 67 wallet rows and 8 spins.

No app or spec code was edited and nothing was committed.
