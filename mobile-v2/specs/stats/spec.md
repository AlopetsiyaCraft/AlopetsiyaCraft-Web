# Statistics — `/stats` (leaderboard + comparison + achievements)

Source: `src/app/stats/page.tsx`, `src/components/stats/StatsCompare.tsx`,
`src/lib/stats.ts`, `src/lib/statsLeaderboard.ts`.
Public page. Captured **2026-11-03**, 375 × 812 CSS, DPR 2, dark, `localhost:3001`,
logged in as `e2e_runner` (primary) and as a guest.

Screenshots:

| File | What |
|---|---|
| `site.png` | logged in, page at `scrollY = 0`, table at `scrollLeft = 0`, 12 px table scrollbar visible |
| `site-full.png` | full logged-in page, 750 × 4980 physical (2490 CSS) |
| `site-scrolled.png` | logged in, table at `scrollLeft = 561` (maximum), page at `scrollY = 0` |
| `site-sorted.png` | logged in, `/stats?sort=deaths`, table at `scrollLeft = 0` (active header visible) |
| `site-sorted-full.png` | full sorted page, 750 × 4980 |
| `site-guest.png` | guest, page at `scrollY = 0`, table at `scrollLeft = 0` |
| `site-guest-full.png` | full guest page, 750 × 4964 physical (2482 CSS) |
| `metrics.json` | logged-in top state |
| `metrics-scrolled.json` | logged-in `scrollLeft = 561` state |
| `metrics-sorted.json` | logged-in `?sort=deaths` state |
| `metrics-guest.json` | guest top state |

All screenshots are 750 × 1624 physical for the viewport (375 × 812 CSS at DPR 2).
Coordinates below are CSS px in document space at `scrollY = 0`; the page has no horizontal
overflow (`document.scrollWidth = 375`), all table overflow is inside `.stats-scroll`.

The page is server-rendered. There is **no loading skeleton** and no client-side table fetch.
The empty state is documented in §11; it is not reachable with the current database (11 rows).

---

## 1. Page shell and header states

Both states use the shared sticky site header (`z-index: 50`, `position: sticky; top: 0`) with a
10 px grass strip:

| | Guest | Logged in |
|---|---|---|
| Header height | **72** | **80** |
| Grass strip | 0–10 | 0–10 |
| Header bar | y 10, h **62** | y 10, h **70** |
| Logo link | x 16, y 27, 194.64 × 26 | x 16, y 31, 194.64 × 26 |
| Right controls | burger **36 × 36** at x 323, y 22 | bell **36 × 36** at x 267, y 26; avatar/menu **48 × 44** at x 311, y 22 |
| Main starts | y **72** | y **80** |

- Header border-bottom is 2 px black; the bar background is the shared `--bg-alt` (`#1b1b1b`).
- The guest header has only the burger; the logged-in header adds the notification bell and the
  player avatar button. The bell/avatar panel is not opened in these captures.
- Main: x 0, y 80 (logged) / 72 (guest), **375 × 2410**, padding **32 px 16 px**, max-width 1024,
  flex column with **20 px** gap between the title and sections.
- Page height: **2490** logged / **2482** guest with the classic 12 px table scrollbar rendered.
  With overlay scrollbars (no layout reservation) the same pages are **2478** / **2470**; see §5.4.

## 2. Title

- Title block: x 16, y **112** logged / y **104** guest, **343 × 28.5**.
- H1 `СТАТИСТИКА`: x 16, y 112/104, **212 × 28.5**, font **30 px / 28.5 px**, weight 700,
  letter-spacing **1.2 px**, uppercase, `#f4f4f4`, text-shadow
  `rgba(0,0,0,0.55) 3px 3px 0`.
- No subtitle, tabs, filters or search on this page.

## 3. Leaderboard table

### 3.1 Panel and scroll region (logged in)

`/stats` does **not** stack the columns into cards. It renders one 900 px table inside a
339 px horizontal scrollport; the player column is sticky.

| Block | x | y | w | h |
|---|---|---|---|---|
| Panel `mc-panel` | 16 | **160.5** | 343 | **506.3** |
| Panel head `mc-head` | 18 | **162.5** | 339 | **40.38** |
| Scroll region `.stats-scroll` | 18 | **202.88** | 339 | **461.92** |
| Table | 18 | 202.88 | **900** | **449.92** |
| `<thead>` / header row | 18 | 202.88 | 900 | **30.92** |
| `<tbody>` | 18 | **233.8** | 900 | **418** |
| Scrollbar strip | 18 | **652.8** | 339 | **12** |

- Panel: `#2b2b2b`, 2 px black border, inset pixel highlight/shadow and
  `4px 4px 0 rgba(0,0,0,0.55)` offset; `overflow: hidden`.
- Head: title `РЕЙТИНГ ИГРОКОВ`, font **12.8 px / 19.2 px**, 700, uppercase,
  letter-spacing **1.28 px**, padding `9.6px 14.4px`, background `#363636`, border-bottom 2 px
  black.
- `.stats-scroll`: `overflow-x: auto; overflow-y: auto; overscroll-behavior-x: contain`,
  `tabindex="0"`, `role="region"`, `aria-label="Таблица рейтинга игроков"`.
- Table: `width: 900px`, `min-width: 900px`, `border-collapse: collapse`, text-align left.
- 11 body rows, all **38 px** high; 11 × 38 = 418. All rows fit; the region has no vertical
  overflow (`scrollHeight = clientHeight = 450`).
- Row tops: **233.8, 271.8, 309.8, 347.8, 385.8, 423.8, 461.8, 499.8, 537.8, 575.8, 613.8**.
  Row 6 (viewer) is at **423.8**; the last row ends at **651.8**; table bottom **652.8**.

### 3.2 Guest geometry

The guest header is 8 px shorter, so the whole page shifts up 8 px:

| Block | x | y | w | h |
|---|---|---|---|---|
| Panel | 16 | **152.5** | 343 | **506.3** |
| Panel head | 18 | 154.5 | 339 | 40.38 |
| Scroll region | 18 | **194.88** | 339 | 461.92 |
| Table | 18 | 194.88 | 900 | 449.92 |
| First row | 18 | 225.8 | 900 | 38 |
| Row 6 | 18 | 415.8 | 900 | 38 |
| Last row | 18 | 605.8 | 900 | 38 |

### 3.3 Columns (logged in, `scrollLeft = 0`)

Header row background `#363636`, border-bottom 2 px black. Category header cells have
`padding: 8px 4px`; the `#` and player headers have `padding: 8px`. Header labels are
**9.28 px / 13.92 px**, weight 700, uppercase; `#`/`ИГРОК` letter-spacing **0.7424 px**,
category links **0.5568 px**.

| # | Header | Document x | Width | Offset from table start | Sticky | Sort link |
|---|---|---|---|---|---|---|
| 0 | `#` | 18 | 40 | 0 | no | — |
| 1 | `ИГРОК` | 58 | **209.48** | 40 | **yes** | — |
| 2 | `СМЕРТЕЙ` | 267.48 | 78.28 | 249 | no | `/stats?sort=deaths` |
| 3 | `МОБОВ` | 345.77 | 61.56 | 328 | no | `/stats?sort=mob_kills` |
| 4 | `ИГРОКОВ` | 407.33 | 78.28 | 389 | no | `/stats?sort=player_kills` |
| 5 | `БЛОКОВ` | 485.61 | 69.92 | 468 | no | `/stats?sort=blocks_mined` |
| 6 | `ПЕШКОМ` | 555.53 | 74.3 | 538 | no | `/stats?sort=walk_one_cm` |
| 7 | `УРОН +` | 629.83 | 69.92 | 612 | no | `/stats?sort=damage_dealt` |
| 8 | `УРОН −` | 699.75 | 69.92 | 682 | no | `/stats?sort=damage_taken` |
| 9 | `ПРЫЖКОВ` | 769.67 | 78.28 | 752 | no | `/stats?sort=jumps` |
| 10 | `В ИГРЕ` | 847.95 | 70.05 | 830 | no | `/stats?sort=play_time` |

All widths are content-driven (`table-layout: auto`). The **`ТЫ` chip widens the sticky player
column**: logged in it is **209.48** wide; for a guest without the chip all columns redistribute
slightly:

| Header | Guest x | Guest width | Guest offset |
|---|---|---|---|
| `#` | 18 | 40 | 0 |
| `ИГРОК` | 58 | **176.88** | 40 |
| `СМЕРТЕЙ` | 234.88 | 82.22 | 217 |
| `МОБОВ` | 317.09 | 64.66 | 299 |
| `ИГРОКОВ` | 381.75 | 82.22 | 364 |
| `БЛОКОВ` | 463.97 | 73.44 | 446 |
| `ПЕШКОМ` | 537.41 | 78.03 | 519 |
| `УРОН +` | 615.44 | 73.44 | 597 |
| `УРОН −` | 688.88 | 73.44 | 671 |
| `ПРЫЖКОВ` | 762.31 | 82.22 | 744 |
| `В ИГРЕ` | 844.53 | 73.47 | 827 |

The table is exactly **900 px** wide in both states; only the distribution of the auto-width
columns differs.

### 3.4 Horizontal scroll range and sticky column

- Scrollport `clientWidth`: **339**.
- Table `scrollWidth`: **900**.
- `scrollLeft` range: **0 … 561**.
- The first row of the scrollport is x 18; the viewport right edge is x 357.

Sticky behavior (measured):

- Only the **player column** is sticky (`position: sticky; left: 0`).
- Header player cell: `z-index: 20`, background `#363636`.
- Body player cell: `z-index: 10`, background `#2b2b2b`; it also switches to `#3a3a3a` on row
  hover (`.group-hover`).
- At `scrollLeft = 0`, the player column sits at its natural place **x 58** (after the 40 px
  rank column), width **209.48**, so it covers x 58–267.48.
- Once `scrollLeft > 40`, the player column pins to the scrollport's left edge **x 18** and
  covers the rank column. At `scrollLeft = 561` its measured rect is **x 18, width 209.48**
  (x 18–227.48). Earlier notes that it stays at x 58 were incorrect; `site-scrolled.png` and
  `metrics-scrolled.json` show the corrected behavior.
- `#` is **not sticky**. At `scrollLeft = 561` it is at x = −543 and is completely hidden.
  There is no 40 px rank strip left of the sticky player at max scroll.
- No table header row is sticky vertically; `.stats-scroll` has no vertical overflow, and the
  page header is the only sticky element.

### 3.5 What is visible without horizontal scroll

At `scrollLeft = 0` the table viewport is x 18–357:

**Logged in:**

| Column | Visible px | State |
|---|---|---|
| `#` | 40 | fully visible |
| `ИГРОК` | 209.48 | fully visible |
| `СМЕРТЕЙ` | 78.28 | fully visible |
| `МОБОВ` | **11.23** | only the first 11.23 px (starts at x 345.77) |

**Guest:**

| Column | Visible px | State |
|---|---|---|
| `#` | 40 | fully visible |
| `ИГРОК` | 176.88 | fully visible |
| `СМЕРТЕЙ` | 82.22 | fully visible |
| `МОБОВ` | **39.91** | partial (starts at x 317.09) |

At `scrollLeft = 561` (logged in):

| Column | Visible px | Position |
|---|---|---|
| `ИГРОК` (sticky) | 209.48 | x 18–227.48 |
| `ПРЫЖКОВ` | **59.47** partial | x 227.48–286.95 (left part is under the sticky player) |
| `В ИГРЕ` | **70.05** fully visible | x 286.95–357 |

The page itself never scrolls horizontally; `document.scrollWidth` stays 375.

### 3.6 Scroll affordance

- `.stats-scroll::-webkit-scrollbar` declares **height: 12 px**.
- Track: `#1b1b1b` (`--input`) with a 2 px black top border.
- Thumb: `#6b6b6b` (`--mc-stone`) with a 2 px black border; hover becomes `#5d9c3c`.
- Thumb width at `scrollLeft = 0`: `339 × 339 / 900 = 127.69 px`; it reaches the right end at
  `scrollLeft = 561`.
- With a classic 12 px scrollbar the scroll region becomes 461.92 high (table 449.92 + 12) and
  the panel 506.3. With overlay scrollbars the region is 449.92 and the panel 494.3; see §5.4.
- The region is focusable (`tabindex=0`) and is labelled for assistive tech. There are no
  arrow buttons, fades or “scroll” hints; the scrollbar is the only visual affordance.

### 3.7 Sort controls

There is **no separate row of sort tabs**. The category headers themselves are links:

- `#` and `ИГРОК` are plain headers.
- Every category header is a link to `/stats?sort=<key>`; hrefs are in §3.3.
- Header `title` attributes carry the full hint, e.g. `Смертей`, `Убито мобов`,
  `Пройдено пешком`, `Время в игре`.
- Default sort is `play_time` (`В ИГРЕ`), descending. The active header cell has
  `aria-sort="descending"`, background `#5d9c3c`; its link color is `#0f1a08`.
- The active **body** column gets `background: rgba(125,187,82,0.12)`, weight 600 and text
  `#f4f4f4`; other body values are weight 400, `#c4c4c4`.
- With the default sort, the active `В ИГРЕ` header is **off-screen** at `scrollLeft = 0`
  (x 847.95). The user cannot see which sort is active until scrolling right. `site-sorted.png`
  shows the real `?sort=deaths` state, where `СМЕРТЕЙ` is the green active header at x 267.48
  and the body column is tinted.
- Sorting reorders rows and resets the table scroll position to 0 on navigation.

## 4. Rows, ranks, heads and formatted values

### 4.1 Rank cells

- Cell **40 × 38**, centered, font **12 px / 16 px** monospace, padding `6px 8px`.
- Rank 1: `#f2c94c` (gold), weight **700**.
- Rank 2: `#c9c9c9` (silver), weight **700**.
- Rank 3: `#c98b4b` (bronze), weight **700**.
- Ranks 4–11: `#a0a0a0`, weight **400**.
- Row background is transparent; alternating rows are **not** striped. Rows are separated by a
  2 px `rgba(0,0,0,0.4)` bottom border; the last row keeps its 2 px border.

### 4.2 Player cell

- Sticky cell as in §3.4; padding `6px 8px`; inner flex row x 66, gap **8**.
- Head **24 × 24** at x 66, with a 2 px black frame/black background; the visible skin/initial
  face is 20 × 20 inset 2 px.
  - Rows 1, 2, 3 and 7 (`AlexMilash`, `testik123`, `pomya`, `System`) render skin images.
  - Other rows render an initial tile: background `#363636`, initial **8.4 px / 12.6 px**,
    weight 700, `#c4c4c4`.
- Nickname link: x 98, font **12 px / 16 px**, weight 600, `#f4f4f4`, max-width 150 px,
  truncated with ellipsis. Rows with long names (`e2e_runner`) fit at 80 px; `TestUser` is 64 px.
- Viewer row (`e2e_runner`, rank 6, y 423.8) adds a `ТЫ` chip:
  **33.16 × 21.97** at x 186, y 431.81; padding `2.4px 8px`, font **8.8 px / 13.2 px**,
  text `#7dbb52`, background `#3a3a3a`, 2 px black border, no radius.
- The **row itself is not tinted** for the viewer: row background is transparent and the player
  cell is the normal `#2b2b2b`. The chip is the only viewer highlight. Hover on the row changes
  the player cell to `#3a3a3a`.

### 4.3 Values

- Value cells: height 38, padding `6px 6px` (`px-1.5 py-1.5`), centered,
  font **12 px / 16 px** monospace, `#c4c4c4`; active sort column 600 `#f4f4f4`.
- Formatting:
  - raw counts use `toLocaleString("ru-RU")`: **`1 198`**, **`1 108`**, **`345`**, **`0`**;
  - distance (`walk_one_cm`) becomes km/m with a dot decimal: **`1.6 км`**, **`804 м`**,
    **`14 м`**;
  - play time (ticks) becomes hours with a comma decimal: **`7,8 ч`**, **`1,4 ч`**,
    **`0 ч`**.
- Captured rows:

| Rank | Player | Смертей | Мобов | Игроков | Блоков | Пешком | Урон + | Урон − | Прыжков | В игре |
|---|---|---|---|---|---|---|---|---|---|---|
| 1 | AlexMilash | 3 | 31 | 0 | 4 | 1.6 км | 1 198 | 345 | 1 108 | 7,8 ч |
| 2 | testik123 | 1 | 3 | 0 | 0 | 804 м | 48 | 260 | 1 398 | 6,6 ч |
| 3 | pomya | 3 | 11 | 0 | 5 | 1.9 км | 241 | 510 | 1 208 | 3,1 ч |
| 4 | testik1234 | 2 | 0 | 0 | 3 | 678 м | 0 | 270 | 573 | 1,4 ч |
| 5 | alexmilash1 | 0 | 0 | 0 | 1 | 14 м | 0 | 0 | 14 | 0 ч |
| 6 | **e2e_runner** | 0 | 0 | 0 | 0 | 0 м | 0 | 0 | 0 | 0 ч |
| 7 | System | 0 | 0 | 0 | 0 | 0 м | 0 | 0 | 0 | 0 ч |
| 8 | test1 | 0 | 0 | 0 | 0 | 0 м | 0 | 0 | 0 | 0 ч |
| 9 | test2 | 0 | 0 | 0 | 0 | 0 м | 0 | 0 | 0 | 0 ч |
| 10 | test3 | 0 | 0 | 0 | 0 | 0 м | 0 | 0 | 0 | 0 ч |
| 11 | TestUser | 0 | 0 | 0 | 0 | 0 м | 0 | 0 | 0 | 0 ч |

The values are server data and must not be compared literally. Row 6 has the viewer chip; the
same `e2e_runner` row is rank 6 under the default `play_time` sort.

## 5. Comparison panel

### 5.1 Geometry (logged in)

| Block | x | y | w | h |
|---|---|---|---|---|
| Panel `mc-panel` | 16 | **686.8** | 343 | **1108.45** |
| Head | 18 | 688.8 | 339 | 40.38 |
| Form | 18 | **729.17** | 339 | **79.92** |
| Grid | 18 | **809.09** | 339 | **984.16** |
| Legend | 34 | **825.09** | 307 | 20 |
| Radar SVG | 34 | **853.09** | 307 | **286.53** |
| Stat list | 34 | **1159.63** | 307 | 617.63 |
| Stat row 1 | 34 | 1159.63 | 307 | 62.63 |
| Stat row 9 | 34 | 1724.63 | 307 | 52.63 |

Guest: all y positions are **−8 px** (panel y 678.8, form 721.17, grid 801.09, legend 817.09,
radar 845.09, stat list 1151.63). Panel and inner heights are identical.

- Panel head: `СРАВНЕНИЕ ИГРОКОВ`, same `mc-head` style as the table head (12.8/19.2, 700,
  uppercase, `#363636`, 40.38 high).
- Form: padding 12, gap 8, `border-bottom: 2px rgba(0,0,0,0.4)`.
- Grid: padding 16, gap 20, one column at 375 (`lg:grid-cols-[22rem_1fr]` does not apply).
- Panel background `#2b2b2b`, 2 px black border, shared pixel inset/offset shadow.

### 5.2 Form

- `ИГРОК A` and `ИГРОК B` labels: 9.28 px uppercase, letter-spacing 1.11 px, muted.
- Selects: **88.61 × 36** (`name="a"`, x 30) and **88.63 × 36** (`name="b"`, x 150.61),
  `mc-input`, padding `4px 11.2px`, font **16 px / normal**, background `#1b1b1b`,
  2 px black border.
- Logged-in defaults: **A = `e2e_runner`**, **B = `AlexMilash`**.
- Guest defaults: **A = `AlexMilash`**, **B = `testik123`**.
- At 375 the selected text is visibly clipped to about five characters
  (`e2e_` / `Alex` / `test` in the screenshots). The controls still fit in one row; this is a
  real web layout constraint, not a missing state.
- `vs` separator: 16 × 20, monospace 12 px muted, at x 126.61 / y 763.09 (baseline tucked under
  the selects).
- `СРАВНИТЬ` button: x 247.23, y 751.09, **97.77 × 32**, `mc-btn-primary`, padding `6px 12px`,
  font 12/16 600, uppercase; green `#5d9c3c` with `#0f1a08` text.

### 5.3 Legend, radar and stat rows

- Legend at x 34, y 825.09, 307 × 20, centered, gap 12:
  - player A: a 10 × 10 green square (`#7dbb52`) with 1 px black border, 20 × 20 head,
    name 12/16 600;
  - player B: a 10 × 10 gold square (`#f2c94c`), 20 × 20 head, name 12/16 600.
- Radar SVG: 307 × 286.53 (viewBox 360 × 336), green polygon
  `fill rgba(125,187,82,.22)`, stroke `#7dbb52` 2 px; gold polygon
  `fill rgba(242,201,76,.18)`, stroke `#f2c94c` 2 px; four rings and nine spokes at
  1 px `rgba(255,255,255,0.18/0.14)`; 9 px pixel-font labels in `#c4c4c4`:
  `Смерти`, `Мобы`, `PvP`, `Блоки`, `Ходьба`, `Урон+`, `Урон−`, `Прыжки`, `Время`.
- Stat list: 9 rows, each `border-bottom: 2px rgba(0,0,0,0.3)`, padding-bottom 8, gap 8;
  row height 62.63 (last row 52.63). Each row:
  - label: 9.92 px / 14.88 px, uppercase, letter-spacing 0.7936 px, `#a0a0a0`;
  - delta `Δ …`: 9.28 px / 13.92 px, monospace, muted, right-aligned;
  - two 10 px-high bar tracks (`h-2.5`), 1 px black border, background `#121212`;
    A bar green `#7dbb52`, B bar gold `#f2c94c`;
  - value: 9.92 px monospace, 64 px wide, right-aligned, `#c4c4c4`.
- Captured comparison (A = e2e_runner, B = AlexMilash):
  `СМЕРТЕЙ Δ 3 → 0 / 3`, `УБИТО МОБОВ Δ 31 → 0 / 31`, `УБИТО ИГРОКОВ Δ 0 → 0 / 0`,
  `БЛОКОВ ДОБЫТО Δ 4 → 0 / 4`, `ПРОЙДЕНО ПЕШКОМ Δ 1.6 км → 0 м / 1.6 км`,
  `УРОНА НАНЕСЕНО Δ 1 198 → 0 / 1 198`, `УРОНА ПОЛУЧЕНО Δ 345 → 0 / 345`,
  `ПРЫЖКОВ Δ 1 108 → 0 / 1 108`, `ВРЕМЯ В ИГРЕ Δ 7,8 ч → 0 ч / 7,8 ч`.

## 6. Latest achievements panel

| Block | x | y | w | h |
|---|---|---|---|---|
| Panel | 16 | **1815.25** | 343 | **642.75** |
| Head `ПОСЛЕДНИЕ ДОСТИЖЕНИЯ` | 18 | 1817.25 | 339 | 40.38 |
| Grid | 18 | **1857.63** | 339 | **598.38** |
| Row 1 | 18 | 1857.63 | 339 | **73.92** |
| Row 8 | 18 | 2382.08 | 339 | 73.92 |

- Guest: y is −8 px (panel 1807.25, head 1809.25, grid 1849.63); heights are identical.
- Grid is one column at 375 with a 1 px gap; the parent background `rgba(0,0,0,0.4)` forms the
  separators. Rows are `#2b2b2b`, padding 10, flex gap 8.
- Each row: 30 × 30 head at x 28; text column x 66 (241 wide); 32 × 32 icon tile at x 315,
  background `#121212`, 2 px black border, centered 20 × 20 icon.
- Typography: title **12 px / 16 px** 600 `#f4f4f4`, single-line truncate; nickname
  **9.6 px / 14.4 px** `#7dbb52`; description **9.28 px / 13.92 px** `#a0a0a0`, one-line clamp.
- Captured 8 rows, all `AlexMilash`, newest first:
  `Верхом на ветре`, `Полный котолог`, `Не дуйся`, `Романтический ужин`, `Конец?`,
  `Ладные доспехи`, `Самострел`, `Замёдленное падение`.
- If there are no achievements, the section is not rendered at all (conditional on
  `recentAchievements.length > 0`).

## 7. Sort state (`?sort=deaths`) — captured

- Active header: `СМЕРТЕЙ`, x 267.48, y 202.88, **78.28 × 30.92**, background `#5d9c3c`,
  link `#0f1a08`, `aria-sort="descending"` (see `site-sorted.png`).
- The `СМЕРТЕЙ` body column gets `rgba(125,187,82,0.12)` and weight 600 on every row.
- Row order changes to:
  1 AlexMilash (3), 2 pomya (3), 3 testik1234 (2), 4 testik123 (1), 5 alexmilash1 (0),
  6 e2e_runner (0), then System/test1/test2/test3/TestUser.
- The table scroll position is 0 after navigation.
- The table/scroll/panel geometry is unchanged; only content and the active header/column tint
  change.

## 8. Exact visible text (logged-in top)

```text
АЛОПЕЦИЯКРАФТ
E
СТАТИСТИКА
РЕЙТИНГ ИГРОКОВ
#  ИГРОК  СМЕРТЕЙ  МОБОВ  ИГРОКОВ  БЛОКОВ  ПЕШКОМ  УРОН +  УРОН −  ПРЫЖКОВ  В ИГРЕ
1  AlexMilash  3  31  0  4  1.6 км  1 198  345  1 108  7,8 ч
2  testik123  1  3  0  0  804 м  48  260  1 398  6,6 ч
3  pomya  3  11  0  5  1.9 км  241  510  1 208  3,1 ч
4  testik1234  2  0  0  3  678 м  0  270  573  1,4 ч
5  alexmilash1  0  0  0  1  14 м  0  0  14  0 ч
6  e2e_runner  ТЫ  0  0  0  0  0 м  0  0  0  0 ч
7  System  0  0  0  0  0 м  0  0  0  0 ч
8  test1  0  0  0  0  0 м  0  0  0  0 ч
9  test2  0  0  0  0  0 м  0  0  0  0 ч
10  test3  0  0  0  0  0 м  0  0  0  0 ч
11  TestUser  0  0  0  0  0 м  0  0  0  0 ч
СРАВНЕНИЕ ИГРОКОВ
ИГРОК A
ИГРОК B
vs
СРАВНИТЬ
e2e_runner  AlexMilash
СМЕРТИ / МОБЫ / PvP / БЛОКИ / ХОДЬБА / УРОН+ / УРОН− / ПРЫЖКИ / ВРЕМЯ
СМЕРТЕЙ  Δ 3
УБИТО МОБОВ  Δ 31
УБИТО ИГРОКОВ  Δ 0
БЛОКОВ ДОБЫТО  Δ 4
ПРОЙДЕНО ПЕШКОМ  Δ 1.6 км
УРОНА НАНЕСЕНО  Δ 1 198
УРОНА ПОЛУЧЕНО  Δ 345
ПРЫЖКОВ  Δ 1 108
ВРЕМЯ В ИГРЕ  Δ 7,8 ч
ПОСЛЕДНИЕ ДОСТИЖЕНИЯ
Верхом на ветре  AlexMilash
Полный котолог  AlexMilash
Не дуйся  AlexMilash
Романтический ужин  AlexMilash
Конец?  AlexMilash
Ладные доспехи  AlexMilash
Самострел  AlexMilash
Замёдленное падение  AlexMilash
```

The guest header replaces `E`/bell/avatar with the burger; the guest comparison legend is
`AlexMilash / testik123`. Full control labels and values are in §3–§7.

## 9. Dynamic values

- Leaderboard rows, nicknames, skins/initials, ranks, all stat values, viewer identity and the
  `ТЫ` chip; the player column width changes with the longest player cell.
- Sort key/order, `aria-sort`, active header/body tint.
- Comparison A/B defaults, select options and option order, legend names, radar polygons,
  deltas and bar widths.
- Latest achievements list, titles, descriptions, icons, authors and count.
- Header user name/avatar/bell state; guest vs logged header height.
- Scroll position of `.stats-scroll` (starts at 0, max 561) and page scroll.

Static: page/header/section/table geometry, column labels, rank colors, panel/head styles,
scrollbar CSS, empty-state copy.

## 10. Mobile layout strategy implied by the DOM

The site’s strategy is **one horizontally scrollable table**, not stacked cards:

- Keep the table at **min-width 900 px** inside a 339 px scrollport; do not reflow the 9
  category columns into per-player cards at 375.
- Keep the **player column sticky** at the scrollport’s left edge (`left: 0`, header z 20, body
  z 10) with its background; it must cover scrolled cells. Keep the `#` column **non-sticky** —
  the site lets it scroll away and does not preserve a rank gutter.
- Keep the **12 px scrollbar affordance** (or an equivalent always-visible indicator). On
  Android overlay scrollbars may not reserve 12 px; if so, the table/panel will be 12 px shorter
  than the classic-scrollbar capture. Do not remove the affordance just because the platform
  hides it.
- Keep column-width auto-layout behavior: the logged-in `ТЫ` chip widens the player column
  (209.48 vs 176.88); a fixed-width player column must be at least wide enough for the chip.
- Keep header links as the only sort control; no tab bar. Consider surfacing the active sort
  outside the scrollport, because the default active `В ИГРЕ` header is off-screen at
  `scrollLeft = 0`.
- The compare form is genuinely cramped at 375 (88 px selects, clipped names). Copy its
  one-row layout only if that is acceptable; otherwise treat a wider/stacked form as a deliberate
  deviation.

## 11. Empty and loading states

- There is **no loading skeleton**. The page is server-rendered; the table appears with the
  server response.
- If `rows.length === 0`, the page renders a single `mc-inset p-8` centered message:
  `Пока нет данных — статистика появится, когда сервер начнёт присылать её на сайт.`
  The table, comparison and achievements sections are **not rendered**.
- With 11 rows and 8 achievements in the current database, the empty state is not reachable in
  this capture. Do not fabricate an empty fixture.
- If there are fewer than two players, the comparison panel is skipped (`compareA && compareB`).
  If there are no achievements, the achievements panel is skipped. These conditional states are
  documented from source only.

## 12. Fixed / safe area / interaction

- Sticky site header z 50 at y 0; no bottom navigation on `/stats`.
- The table scrollport is in normal flow; only the page header is sticky. The horizontal
  scrollbar sits at the bottom of the table panel.
- The page scrolls vertically to 2490 (logged) / 2482 (guest) with classic scrollbars; the
  header stays fixed. Do not add a fixed footer for this screen.
- On Android add the status-bar inset above the header and the navigation-bar inset at the page
  bottom. Keep the 16 px horizontal padding and the 32 px page top/bottom padding.
- The table region is keyboard-focusable; arrow keys can scroll it when focused. Preserve
  `aria-label="Таблица рейтинга игроков"` and `role="region"`.
- `overscroll-behavior-x: contain` prevents the horizontal gesture from chaining to page
  back/forward at the table edges.
- Horizontal scrolling is local to the table; the page must never gain a horizontal scrollbar.

## 13. Data and capture limitations

- Rows, values, skins, achievements and compare defaults are live DB data; the spec records
  their values at capture time but they are dynamic.
- The empty-state and fewer-than-two-players states are not captured.
- The classic 12 px scrollbar was forced for these screenshots (`showScrollbars` harness mode).
  Headless Chromium otherwise hides all scrollbars (`--hide-scrollbars`) and the table would
  show no visual affordance. The 12 px is therefore a deliberate capture state; mobile overlay
  scrollbars produce the shorter geometry listed in §1/§3.6.
- There are no medal icons: “medals” are rank numbers colored gold/silver/bronze.
- No hover/focus states were captured; hover colors are documented from CSS/source.
