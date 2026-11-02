# Market — `/market`, item detail, `/market/my`, `/market/sell`

Source: `src/app/market/page.tsx`, `src/app/market/[key]/page.tsx`, `/market/my`,
`/market/sell`, `MarketBuyButton`, `MarketOrderForm`, `MarketPriceChart`.
Captured **2026-11-02 23:41 MSK**, 375 × 812, DPR 2, dark, logged in as `e2e_runner`.

Screenshots:

| File | What |
|---|---|
| `site.png` | `/market` main page (0 active lots, 13 sales) |
| `site-full.png` | full main page 750 × 3274 (1637.23 CSS) |
| `site-detail.png` | `/market/charta%3Ajungle_game_chair` item detail |
| `site-detail-full.png` | full detail page 750 × 3350 (1675.41 CSS) |
| `site-my.png` / `site-my-full.png` | `/market/my` (861.47 CSS) |
| `site-sell.png` / `site-sell-full.png` | `/market/sell` (812 CSS) |
| `metrics.json`, `metrics-detail.json`, `metrics-my.json`, `metrics-sell.json` | metrics per route |

The market is public; the logged-in state adds BLD balance and links. **There are no active
market listings or buy orders in the demo DB** (stats: 0 lots, 0 orders, 13 historical
sales). The detail page therefore uses a real historical item, not an active lot; see §8.

---

## 1. Shared frame

- Sticky site header **375 × 80** at y 0, z 50 (logged-in).
- No bottom navigation on market pages.
- Main: width 375, y 80; padding `32px 16px`; max-width 1152.
- Page heights: market **1637.23**, detail **1675.41**, my **861.47**, sell **812**.

## 2. Main market — block order

| # | Block | x | y | w | h |
|---|---|---|---|---|---|
| 1 | Title block | 16 | **112** | 343 | 136.5 |
| 1a | H1 `МАРКЕТ` | 16 | 112 | 343 | 28.5 |
| 1b | Subtitle | 16 | 144.5 | 343 | 60 |
| 1c | Action row | 16 | **216.5** | 335.61 | 32 |
| 2 | Stats grid | 16 | **268.5** | 343 | 175.84 |
| 3 | Search/sort row | 16 | **460.34** | 343 | 44 |
| 4 | Empty lots | 16 | **520.34** | 343 | 128 |
| 5 | Recent sales | 16 | **672.34** | 343 | 852.89 |
| 6 | Footnote | 16 | 1541.23 | 343 | 64 |

- H1 30/28.5 700 uppercase, shadow 3 px. Subtitle 14/20 `#c4c4c4`:
  `Покупка и продажа предметов между игроками за BLD. Комиссия маркета — 5%.`
- Action row (gap 8):
  - balance chip `0 BLD` **63.03 × 26.05** at x 16, y 219.47 (`mc-chip`, 11.52/17.28
    mono gold);
  - `МОИ ЛОТЫ` button x 87.03, y 216.5, **97.77 × 32**;
  - `ПРОДАТЬ ПРЕДМЕТ` primary button x 192.8, **158.81 × 32**.
  Buttons: 12/16 600, padding 6/12, uppercase.
- Stats: 2 columns, gap 12, cells **165.5 × 81.92**, `mc-panel`, padding 16.
  Label **9.28 px / 13.92 px**, uppercase, letter-spacing 1.3 px, muted; value
  **18 px / 28 px monospace**, gold.
  `ЛОТОВ 0`, `ЗАЯВОК 0`, `СДЕЛОК (ЛЕНТА) 13`, `СРЕДНЯЯ СДЕЛКА 112 BLD`.
- Search/sort row:
  - form x 16, y 460.34, **56.13 × 44**, flex gap 8;
  - search input `name="q"` **26.38 × 44** (12 px padding; placeholder clipped), search
    button `НАЙТИ` x **50.38**, **71.61 × 44** (overflows the form to x 121.99);
  - sort buttons begin at x **80.13**, y 472.03: `ПО ЛОТАМ` **93**, `ДЕШЁВЫЕ` **84.88**,
    `ПО ИМЕНИ` **93**, height 32.31, 10.88/16.32 700. They overlap the search input/button.
    This is a real 375 px layout bug; see §8.
  - Active sort `ПО ЛОТАМ` green; others dark with black border.
- Empty inset x 16, y **520.34**, **343 × 128**, `mc-inset`, padding 32, text centred
  14/20 muted:
  `На маркете пока нет лотов. Стань первым — выстави предмет из инвентаря.`
- Recent sales panel x 16, y 672.34, **343 × 852.89**, `mc-panel`.
  - Head **339 × 43.89** at (18,674.34), title `ПОСЛЕДНИЕ СДЕЛКИ` + chip `13`.
  - List **339 × 805**; head count is 13, and the captured feed renders **12 rows**
    (67.25 high), padding 8/12, divided by 2 px lines. First row:
    `Jungle Game Chair` (14/20), `testik123 → AlexMilash`, `99 BLD` (mono gold),
    `24.10.2026` (mono 9.92/13.42 muted); item icon 48 × 48.
  - Footnote 12/16 muted: `Предметы списываются из последнего снимка инвентаря. Пока мод не поддерживает резерв …`.
- Main uses the empty state because no active listings exist; sales history still renders.

## 3. Item detail — `/market/charta%3Ajungle_game_chair`

The chosen item is the real historical item `charta:jungle_game_chair`
(“Jungle Game Chair”), with 12 sales in the DB and **0 active listings/orders**.

| Block | x | y | w | h |
|---|---|---|---|---|
| Back link | 16 | 115 | 158.67 | 19 |
| Item header | 16 | **156** | 343 | 118.8 |
| Item icon | 16 | 156 | 64 | 64 |
| Title | 92 | 156 | 267 | 22.8 |
| Item key | 92 | 178.8 | 267 | 16 |
| Note | 92 | 198.8 | 267 | 32 |
| Actions | 16 | **242.8** | 212.41 | 32 |
| Stats grid | 16 | **290.8** | 343 | 175.84 |
| Content column | 16 | **482.64** | 343 | 1160.77 |
| Price chart | 16 | 482.64 | 343 | 204.58 |
| Lots | 16 | 703.22 | 343 | 135.89 |
| Sales history | 16 | 855.11 | 343 | 450.38 |
| Buy orders | 16 | **1321.48** | 343 | 193.92 |
| How it works | 16 | 1531.41 | 343 | 112 |

- Item title 24/22.8 700 uppercase; long titles truncate at 267 px (`JUNGLE GAME CH…`
  in the capture). Key 12/16 mono muted; note 12/16 secondary.
- Stats (2×2, 165.5 × 81.92): `МИНИМАЛЬНАЯ ЦЕНА —`, `ПОСЛЕДНЯЯ СДЕЛКА 99 BLD`,
  `СРЕДНЯЯ 114 BLD`, `МАКСИМУМ 550 BLD`; labels 9.28/13.92, values 18/28 gold.
- Chart panel 343 × 204.58: head **43.89** with `ГРАФИК ЦЕНЫ` + chip `12 СДЕЛОК`,
  body 156.69 with a green price chart, y labels 7/279/550 and date labels 24.10.
- Lots panel 343 × 135.89: head 43.89 `ЛОТЫ 0`; empty 339 × 88:
  `Активных лотов нет. Можно оставить заявку на покупку.`
- Sales history panel 343 × 450.38: head 40.38; list 406, 12 rows with date/time,
  buyer→seller, price; no buy controls here.
- Buy orders panel 343 × 193.92: head 43.89 `ЗАЯВКИ НА ПОКУПКУ 0`; body 146.03 with
  `Лучшая заявка: —`, label `ЦЕНА ЗАЯВКИ, BLD`, number input **156.91 × 33.33** at
  (30,1431.3), and `КУПИТЬ ПО ЦЕНЕ` button **150.09 × 32** at (194.91,1432.63), disabled
  state not shown. No order was submitted.
- How it works panel 343 × 112, padding 12; 12/16 muted.
- No active lot / buy button exists for this item; the page is historical-only.

## 4. `/market/my`

- Main y 80, **781.47** tall; page **861.47**.
- Title block y 112 h 116.5: h1 `МОИ ЛОТЫ` 30/28.5; subtitle 14/20 40;
  action row y 196.5 with `0 BLD`, `ПРОДАТЬ ПРЕДМЕТ` (158.81×32), `← МАРКЕТ` (97.77×32).
- Stats 2×2 at y 248.5, 165.5 × 81.92 each:
  `АКТИВНЫХ ЛОТОВ 0`, `АКТИВНЫХ ЗАЯВОК 0`, `ЗАРАБОТАНО 0 BLD`, `ПОТРАЧЕНО 0 BLD`.
- Three panels:
  - `МОИ ЛОТЫ` 343 × 132.38 at 440.34; empty `Активных лотов нет. Выставить предмет` (link).
  - `МОИ ЗАЯВКИ НА ПОКУПКУ` 343 × 112.38 at 588.72; empty `Активных заявок нет.`
  - `ИСТОРИЯ СДЕЛОК` 343 × 112.38 at 717.09; empty `Сделок пока не было.`
- Page ends at 861.47 (below viewport by 49.47).

## 5. `/market/sell`

- Main y 80, **732** tall; page exactly 812.
- Title block y 112 h 116.5: h1 `ПРОДАТЬ ПРЕДМЕТ` 30/28.5, subtitle:
  `Выбери предмет из последнего снимка инвентаря и назначь цену в BLD.`
- Action row y 196.5: `МОИ ЛОТЫ (0)` 132.67×32, `← МАРКЕТ` 97.77×32.
- Empty inset x16, y 248.5, **343 × 168**, padding 32, centred 14/20 muted; text:
  `Инвентарь ещё не сохранялся. Зайди на сервер и выйди — мод пришлёт снимок, после этого можно будет выставить предмет.`
- No sell form/controls because there is no inventory snapshot for e2e_runner.

## 6. Exact visible text (main/detail)

Main:
```
МАРКЕТ
Покупка и продажа предметов между игроками за BLD. Комиссия маркета — 5%.
0 BLD
МОИ ЛОТЫ
ПРОДАТЬ ПРЕДМЕТ
ЛОТОВ 0
ЗАЯВОК 0
СДЕЛОК (ЛЕНТА) 13
СРЕДНЯЯ СДЕЛКА 112 BLD
ПО ЛОТАМ
ДЕШЁВЫЕ
ПО ИМЕНИ
На маркете пока нет лотов. Стань первым — выстави предмет из инвентаря.
ПОСЛЕДНИЕ СДЕЛКИ 13
```

Detail:
```
← Назад на маркет
JUNGLE GAME CHAIR
charta:jungle_game_chair
Комиссия 5% · выдача предмета модом при следующем заходе.
0 BLD
ПРОДАТЬ ТАКОЙ
МИНИМАЛЬНАЯ ЦЕНА —
ПОСЛЕДНЯЯ СДЕЛКА 99 BLD
СРЕДНЯЯ 114 BLD
МАКСИМУМ 550 BLD
ГРАФИК ЦЕНЫ 12 СДЕЛОК
ЛОТЫ 0
Активных лотов нет. Можно оставить заявку на покупку.
ИСТОРИЯ СДЕЛОК
ЗАЯВКИ НА ПОКУПКУ 0
Лучшая заявка: —
ЦЕНА ЗАЯВКИ, BLD
КУПИТЬ ПО ЦЕНЕ
КАК ЭТО РАБОТАЕТ
```

## 7. Dynamic values

- active listing/order counts, BLD balance, recent sales/avg/last/floor;
- item names/keys/icons, price history, sale timestamps/participants;
- my lots/orders/history and stats;
- sell inventory state (empty here);
- search query/sort state (the search UI is cramped/buggy at 375, see §8);
- status/error messages after a buy/order attempt (none were performed).

Static: page/panel/head metrics, labels, button geometry, empty messages.

## 8. Layout issue and data limitations

- **No active lots exist**, so there is no real active-lot detail page or buy button. The
  detail capture uses a historical item; its lots panel is correctly empty.
- At 375 the search form collapses to **56.13 px**: q input 26.38 wide, submit 71.61
  (overflowing), and sort chips begin at x 80.13, overlapping the input/button. This is a
  real web layout defect visible in `site.png`; do not silently redesign it. QA should decide
  whether Android reproduces the cramped layout or fixes it (document the deviation).
- `market/my` and `market/sell` are reachable but empty. No purchase/order was created.

## 9. Fixed / safe area / interaction

- Sticky header z 50; no bottom bar. Pages scroll.
- Buy/order controls are auth-gated; the sell page requires an inventory snapshot.
- On Android add status-bar/navigation-bar insets above/below the page content.
- Market links use `/market/<encoded itemKey>`; keep `charta:jungle_game_chair` encoding-safe.
