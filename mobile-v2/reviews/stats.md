# Statistics review

**Verdict: match**

Fresh install of `mobile-v2/app/build/outputs/apk/debug/app-debug.apk` (built 2026-11-03
05:41), emulator 750×1624 px @ 320 dpi (375×812 dp). Captured logged in as `e2e_runner`
and as a guest. The page has no bottom navigation, as on the site.

## Evidence

- Site: `specs/stats/site.png`, `site-sorted.png`, `site-scrolled.png`, `site-guest.png`,
  `metrics*.json`
- App: `reviews/evidence/stats-375.png`, `stats-sorted-375.png`,
  `stats-scrolled-375.png`, `stats-guest-375.png`, `stats-mid-375.png`
  (mid-scroll check), `stats-compare-panel-375.png`, `stats-achievements-375.png`
- 1:1 comparisons: `stats-compare-375.png`, `stats-compare-sorted-375.png`,
  `stats-compare-scrolled-375.png`, `stats-compare-guest-375.png` — **1504×1489**, site
  750 px + 4 px divider + app 750 px; the app removes only the 87 px status bar and 48 px
  gesture area, site cropped to 1489 px from the top. No resize.

## Shell

| Item | Site | App |
|---|---|---|
| Logged header | 80 | **80** (raw header bar ends at content 80) |
| Guest header | 72 | **72** (8 dp shorter; bell/avatar replaced by burger) |
| Title line | y 112 logged / 104 guest, 343×28.5 | line starts y 112 / 104; box 28.5 |
| Table panel | (16,160.5) 343×506.3 | raw y 408–1420 = **343×506.5 at 160.5** (+0.2 dp) |
| Guest table panel | (16,152.5) 343×506.3 | raw y 392–1404 = **343×506.5 at 152.5** |
| Panel head | 339×40.38 | 339×40.38 |
| Scroll region | 339×461.92 | 339×461.92 |
| Table | 900×449.92 | 900 dp content; 11 body rows |
| Scrollbar | 12 dp strip | custom 12 dp track/thumb |
| Comparison panel | (16,686.8) 343×1108.45 | top **687.0**; inner heights sum **1108.46** |
| Achievements panel | (16,1815.25) 343×642.75 | top **1815.46**; outer **643.5** (8 rows, +0.75 dp rounding) |

The 0.2–0.75 dp differences are pixel rounding of the fixed dp values; no layout anchor moves
by a visible amount.

## Table and horizontal scroll

- The table is **900 dp** inside the **339 dp** scrollport; the page never scrolls
  horizontally. `#` is 40 dp and non-sticky; `ИГРОК` is **209.48 dp** logged in and
  **176.88 dp** guest.
- **Scroll 0:** player column at its natural x 58 (14 px right of the scrollport start);
  rank is visible; visible columns are `#`, `ИГРОК`, `СМЕРТЕЙ`, with only the leading
  **11.23 dp** of `МОБОВ` logged in (guest **39.91 dp**, showing the 31/3/11 values).
- **Mid (~283 dp):** the player column is pinned to the scrollport’s left edge (x 18);
  the rank column has scrolled completely away; `БЛОКОВ`/`ПЕШКОМ` are visible. See
  `stats-mid-375.png`.
- **Max (561 dp):** player remains pinned at x 18; rank is gone; `ПРЫЖКОВ` is partly
  covered at its left edge and `В ИГРЕ` is fully visible. The custom thumb moves from its
  left position to the right end (interior 231.5–354.5 dp), matching the site’s 339/900
  thumb range.
- The sticky cell is an overlay with its own horizontal drag handler; category-cell swipes
  scroll the table. No page-level horizontal displacement was observed.

## Sort, medals and viewer

- Header links are the only sort control. Tapping `СМЕРТЕЙ` reorders to Alex, pomya,
  testik1234, testik123, … and resets the table to scroll 0.
- Active header is **`#5d9c3c` ↔ `#0f1a08`**; its body column is tinted
  `rgba(125,187,82,.12)` and text becomes **`#f4f4f4`/600**. The default `play_time`
  header is off-screen at scroll 0 and only becomes visible at max scroll, matching the
  site.
- Rank 1 **`#f2c94c`**, rank 2 **`#c9c9c9`**, rank 3 **`#c98b4b`**; other ranks muted.
  `ТЫ` chip is present on row 6, 21.97 dp high with the muted-green text; the row itself is
  not tinted. Guest has no chip.

## Comparison and achievements

- Comparison form: `ИГРОК A` / `ИГРОК B`, 88.61/88.63 dp selects that clip the selected
  nicknames exactly like the site, `vs`, and the 97.77×32 `СРАВНИТЬ` button. Defaults are
  `e2e_runner` + `AlexMilash` logged in and `AlexMilash` + `testik123` guest.
- Legend, radar and nine stat rows render; the 1:1 comparison shows the legend, radar and
  stat rows on the same anchors as the site. The radar's zero-value polygon is a point at
  the centre and Alex's gold polygon extends to the edge, as the data requires.
- Achievements: **8 rows** (`Верхом на ветре` … `Замёдленное падение`), 73.92 dp each with
  1 dp separators, 30 dp heads, 32 dp icon tiles, one-line title/description truncation.
  The panel is **643.5 dp** rendered vs 642.75 dp site because eight 73.92 dp rows snap to
  148 px each at 2×; that is <1 dp cumulative and accepted.

## Guest

- Header **72**, panel at **152.5**, title at **104**; player column **176.88**, mobs
  leading edge **39.91**; no viewer chip. Comparison defaults and legend switch to
  `AlexMilash` / `testik123`. Everything else uses the same table/panel geometry.

Not covered by the reference: the empty (`rows.length == 0`) and fewer-than-two-player
states. The app source renders the documented inset and skips comparison/achievements, but
there is no fixture to screenshot. No bottom bar is present on `/stats`.

No app or spec code was edited and nothing was committed.
