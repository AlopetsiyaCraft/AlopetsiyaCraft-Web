# Market — Android implementation evidence

Captured 2026-11-03 at 375×812 dp (750×1624 px, density 320), dark, logged in as
`e2e_runner`, dev site `http://10.0.2.2:3001`. Reference: `spec.md`, `site*.png`.

## Files

| File | State |
|---|---|
| `app-main.png` | `/market`: 0 lots, 0 orders, 13 sales, empty state, sales feed |
| `app-feed.png` | feed scrolled to inspect row anatomy |
| `app-detail.png` | `/market/charta:jungle_game_chair` top: item, stats, chart |
| `app-detail-lot.png` | temporary active lot: real seller head + 64-item count |
| `app-detail-history.png` | detail history rows |
| `app-detail-orders.png` | buy-order form and how-it-works |
| `app-my.png` | `/market/my` empty reference state |
| `app-sell.png` | `/market/sell` empty reference state |
| `app-my-bought.png` | real buy-history row from the JSON API (`КУПИЛ`) |
| `app-my-order.png` | active buy-order row with `СНЯТЬ` |
| `app-my-order-cancelled.png` | after cancelling the order |
| `app-my-active.png` | temporary active diamond lot |
| `app-my-sold.png` | temporary sold-history row (`ПРОДАЛ +9 BLD → testik123`) |
| `app-my-active-head.png` | temporary My lot: real seller head + 7-item count |
| `app-buy-result.png` | after buying a temporary 10 BLD lot |
| `compare-*.png` | 1:1 site/app side-by-side; app removes only 87 px status + 48 px gesture, site is cropped to 1489 px from the top (no resize) |

## API wiring

- Main stats/catalog/recent sales/viewer → `GET /api/mobile/market/main?q=&sort=`
  (`MobileMarketMainDto`); search and sort are now server-side.
- `/market/{key}` → `GET /api/mobile/market/{encodedKey}` (`MobileMarketDetailDto`).
- `/market/my` → `GET /api/mobile/market/my` (`MobileMarketMyDto`); active orders,
  sold/bought history and totals all come from this payload.
- Active listing rows use the new `sellerSkinUrl` directly in `PlayerHead` and the real
  `itemCount` (parsed from `item_data.count`) instead of a hardcoded 1. Detail rows show
  the seller head/name + `64 шт. · 03.11`; My rows use the seller head and `7 шт. · 03.11`.
- Buy/cancel/order/listing actions remain `POST /api/market/...`.
- **No HTML/RSC/JSoup parsing remains anywhere in market code.** The old
  `getMarketMainHtml`/`parseMarketMain` path is deleted, as are the JSoup dependency and all
  authenticated page reads.

Code references: `MarketViewModel.loadMain/loadDetail/loadMy`, `MarketRepository.
mainSnapshot/detailSnapshot/mySnapshot`, `ApiClient.getMobileMarketMain/
getMobileMarketDetail/getMobileMarketMy`.

## Feed fix (verified)

- Row height **67.25 dp**; 32 dp icon at x30; title 12/16 at x74 with width **58.19 dp**
  and ellipsis (`Jungle...`); seller→buyer 9.6/13.44 at **x144.19**; price 12/16 at
  **x297**, width 48; date 9.28/13.42 wrapped to the second line at **x30**.
- Head is **43.89 dp**; the panel top was adjusted by the 2.16 dp accumulated line-box
  offset so the panel/list align with the site (measured against site 672.34/718.23).
- Search/sort 375 px defect remains untouched: query 26.38 dp, `НАЙТИ` 71.61 at x50.38,
  chips from x80.13. A tap on the field/button opens the dialog; applying a query/sort
  calls the page with `q`/`sort` parameters and renders the returned catalog.

## Actions verified

1. **Detail API + buy** — with a temporary `testik123` lot at 10 BLD and 100 BLD on
   `e2e_runner`, the JSON detail returned `activeListingCount 1`, `canBuy true`. Buy
   confirmation called `POST /api/market/listings/28/buy`; buyer 100→90, seller +9,
   detail reloaded from `/api/mobile/market/{key}` with 13 sales and updated stats.
2. **Buy history** — `/api/mobile/market/my` returned role `bought`, amount 10,
   counterparty `testik123`; My rendered `КУПИЛ`, `−10 BLD`, `← testik123`, total spent 10.
3. **Buy order** — created a 20 BLD order via `POST /api/market/orders`; My showed an
   active order row with `СНЯТЬ`, and cancel called `POST /api/market/orders/9/cancel`
   (balance restored 70→90).
4. **Sell/cancel** — temporary diamond snapshot, sell form created listing `#29`, My
   showed it under active lots; cancel returned the diamond (inventory 3) and listing
   became `cancelled`.
5. **Sold history** — temporary sale (seller `e2e_runner`, buyer `testik123`, 10 BLD,
   fee 1); My rendered `ПРОДАЛ`, `+9 BLD`, `→ testik123`, earned 9.
6. **Listing skin/count fields** — inserted active listings with
   `item_data.count = 64` (seller `testik123`) and `7` (seller `e2e_runner`); detail
   rendered the real testik skin and `64 шт.`; My rendered the real self skin and
   `7 шт.` after temporarily giving `e2e_runner` a skin URL. Rows fell back to
   `PlayerHead` initials when the URL is null after cleanup.

All temporary listings/orders/sales/shop delivery orders/wallet rows/notifications and
the inventory snapshot were removed. Final counts: 14 listings, 1 order, 13 sales,
28 shop orders, 67 wallet rows; `e2e_runner` 0 BLD, 0 chips, daily bonus null, no snapshot.

## Blockers / limitations

- Web font advances differ slightly from Compose Monocraft; the feed widths are explicitly
  fixed to the site metrics.
- The active-lot row uses the short `dd.MM` date to keep the seller head, count, price and
  action on one row at 375 dp.
