# Gallery review

**Verdict: match**

The default and “Сезон 3” filtered states match the site’s block order, header, title, tabs,
one-column grid, card geometry, colours and gaps. No visible layout error remains.

## Evidence

- Site: `specs/gallery/site.png`, `specs/gallery/site-full.png`,
  `specs/gallery/site-season-3.png`, `specs/gallery/metrics.json`,
  `specs/gallery/metrics-season-3.json`
- Current app: `reviews/evidence/gallery-375.png`, `gallery-season-3-375.png`,
  `gallery-bottom-375.png`
- Shipped comparison: `specs/gallery/compare.png`, `specs/gallery/compare-season-3.png`
- 375×812 dp, density 320; status bar 87 px is excluded from the content comparison; emulator
  restored to 1080×2400 / density 420.

## Verified geometry

- Header: logged-in sticky header **80 dp** (10 dp grass + 70 dp bar), brand at x 16, bell
  36×36 and avatar chip 48×44 in the site positions; header clear of the status bar.
- Title: `ГАЛЕРЕЯ` at x **16 dp**, y **112 dp**, 30/28.5 dp 700, letter-spacing 1.2 dp, with
  the 3 dp offset shadow. App glyph box 289×41 px vs site 292×41 px; font advance difference.
- Tabs panel: **343×86.53 dp** at x 16, y 160.5; 6 dp padding, 4 dp gaps, two-row wrap
  (`ВСЕ СЕЗОНЫ / СЕЗОН 4 / СЕЗОН 3`, then `СЕЗОН 2 / СЕЗОН 1`).
- Active tab: green `#5d9c3c` with black 2 dp border and green ink; inactive tabs keep a
  transparent 2 dp border and `#a0a0a0` text. Filtered state activates `СЕЗОН 3` and shows one
  card.
- Grid: **343 dp** wide, 1 column, **16 dp** gap; first card top **263.03 dp** (app measured
  263.5 dp; +0.5 dp), each card **343×201.69 dp**; next card starts 16 dp below the previous
  (32 px at DPR 2).
- Card: 6 dp outer radius, 2 dp black border, 4 dp hard shadow; 8 dp outer padding, 3 dp inner
  mat radius, 2 dp inner border, 16:9 image (323×181.69 dp). No caption/metadata in the grid.
- No upload control; read-only public feed.

## Remaining differences — accepted

- The text-driven tab buttons are 1–2 dp narrower and the third tab sits up to 3 px left of
  the CSS reference because Compose’s Monocraft advances differ from Chrome. The two-row wrap
  and active-state geometry are unchanged; accepted as font rasterisation/advance, not a
  layout error.
- Card/title glyph anti-aliasing is slightly softer; border/radius/shadow geometry matches.
- Dynamic photo count/URLs/captions are data, not compared literally.

## Actions / states / safe area

- Verified: drawer “Галерея” navigation; “Сезон 3” filter → 1 card; “Все сезоны” state;
  card tap opens the lightbox (first-card index verified; the tapped-index handoff was inspected
  in the code but not re-tested on a non-first card); full scroll to the last cards with 16 dp
  gaps and no clipping; header/menu remain functional.
- Infinite scroll was not exercised (only 7 demo photos; all fit the feed).
- Guest/loading/empty/error states were not independently re-captured; the data and header
  branch are implemented but are not claimed as verified here.
- Header starts below the 87 px status bar; the feed scrolls normally and there is no bottom
  navigation. No content under cutout or gesture bar.
