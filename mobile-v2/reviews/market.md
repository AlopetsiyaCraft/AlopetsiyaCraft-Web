# Market review

**Verdict: match**

The sales feed row and head are now fixed; active lots in detail and My use the real seller
head and item count.

Fresh install of `mobile-v2/app/build/outputs/apk/debug/app-debug.apk` (built 2026-11-03
15:23), 375×812 dp, logged in as `e2e_runner`.

## Evidence

- Site: `specs/market/site.png`, `site-full.png`, `site-detail.png`, `site-my.png`,
  `site-sell.png`, metrics
- App: `reviews/evidence/market-375.png`, `market-feed-375.png`,
  `market-detail-375.png`, `market-detail-history-375.png`, `market-my-375.png`,
  `market-my-active-375.png`, `market-my-cancelled-375.png`, `market-my-sold-375.png`,
  `market-sell-375.png`, `market-sell-form-375.png`, `market-buy-dialog-375.png`,
  `market-buy-result-375.png`
- 1:1 comparisons: `market-compare-main-375.png`, `market-compare-detail-375.png`,
  `market-compare-my-375.png`, `market-compare-sell-375.png` — **1504×1489**; app crop
  removes only the 87 px status bar and 48 px gesture area, site cropped to 1489 px from
  the top. No resize.

## Main page

- Header 80, content title at **112**; subtitle, 0 BLD chip, `МОИ ЛОТЫ`, `ПРОДАТЬ ПРЕДМЕТ`
  and the 2×2 stats grid match. Values: **ЛОТОВ 0 / ЗАЯВОК 0 / СДЕЛОК 13 / СРЕДНЯЯ 112
  BLD**.
- Search/sort overlap **is preserved**, as required: search field **26.38 dp**, `НАЙТИ`
  **71.61 dp at x50.38**, sort chips start at **x80.13** (93 / 84.88 / 93 dp) and overlap
  the field/button. No redesign.
- Empty inset **343×128 at y520.34**.
- Sales panel head is now **43.89 dp**; each feed row **67.25 dp**. The row uses a 32 dp
  icon, **12 px / 58.19 dp** title truncated to `Jungle...`, **9.6 px** seller→buyer inline
  at **x144.19**, **12 px** price at **x297**, and **9.28 px** date wrapped to the second
  line at **x30**. All 12 rendered rows match the site anatomy. The only residual page
  delta is the same **~+2 dp H1 line-box offset** noted before; it does not alter the row
  or head dimensions.

## Detail

- Back link, 64 dp item icon, truncated title, material, note, 0/90 BLD chip and
  `ПРОДАТЬ ТАКОЙ` render; stats cards **165.5×81.92** and the chart has **550/279/7**
  y labels, `24.10 / 12 сделок / 24.10` x labels and gold points/area.
- The active-lot fixture shows the real `testik123` player head (28 dp) and
  **`3 шт. · 03.11`**, price and `КУПИТЬ`; My active shows the real `e2e_runner` head
  (36 dp) and **`3 шт. · 03.11`**. The buy-order form retains **156.91×33.33** and
  **150.09×32** controls.
- The populated skin/feed icons use `FilterQuality.None` in detail, matching pixelation
  better; the main feed's 32 dp icons use default Coil filtering and are slightly softer
  than the site's `image-rendering: pixelated`.

## My / sell / buy actions

- `/market/my` empty state matches; active/cancelled/sold states were exercised with
  temporary real fixtures:
  - active diamond lot **100 BLD**, `СНЯТЬ`; My row uses the e2e head and `3 шт.`;
  - cancel returned it and showed active 0; inventory returned to 3;
  - sold history `ПРОДАЛ · Jungle Game Chair · +9 BLD · → testik123`, earned 9, spent 10.
- `/market/sell` empty state matches; with a temporary diamond snapshot, the populated form
  showed `Алмаз · 3 шт.`, price field and `ВЫСТАВИТЬ ЛОТ`, created the lot, then displayed
  `Алмаз · 2 шт.` and `Лот выставлен`.
- Buy flow was re-exercised on this build: confirmation and `POST /api/market/listings/{id}/buy`
  succeeded (buyer 100→90, seller +9 after fee, sale and delivery created); the active
  lot’s seller head and `1 шт.`/`3 шт.` count are live values.

All fixtures/orders/wallet/sale rows and inventory were removed; counts are back
to 14 listings / 1 order / 13 sales / 28 shop orders / 67 wallet rows; `e2e_runner` BLD 0,
chips 0. The final active-lot fixture used testik123 and e2e_runner heads/counts only and
was removed.

## Safe area / limitations

No bottom navigation on any market page; header sticky, bottom padding respects the
gesture bar. Market main/detail/my are parsed from authenticated SSR HTML via JSoup, so
markup changes can silently change stats/history; that is an implementation risk, not a
current visual mismatch. No bottom bar or fake data was introduced.

No app or spec code was edited and nothing was committed.
