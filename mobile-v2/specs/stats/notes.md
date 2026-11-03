# Statistics — app vs site

Reference: `spec.md`, `site.png` (logged in), `site-sorted.png` (`?sort=deaths`),
`site-scrolled.png` (default sort, table at max scroll), `site-guest.png`.
App: debug APK, emulator 750 × 1624 px @ 320 dpi (375 × 812 dp), base URL
`http://10.0.2.2:3001`; logged in as `e2e_runner` for the primary captures and signed out for
the guest capture.

## Evidence

| File | What |
|---|---|
| `app.png` | Logged in, page top, table scrollX 0, default `play_time`. |
| `app-sorted.png` | Logged in, `СМЕРТЕЙ` sort, table scrollX 0. |
| `app-scrolled.png` | Logged in, default sort, table at max scroll. |
| `app-guest.png` | Guest, page top, table scrollX 0. |
| `app-compare.png` | Page scrolled to the comparison panel (extra evidence). |
| `app-achievements.png` | Page scrolled to the achievements panel (extra evidence). |
| `compare.png` | Site vs app, logged-in default. |
| `compare-sorted.png` | Site vs app, deaths sort. |
| `compare-scrolled.png` | Site vs app, default sort at max scroll. |
| `compare-guest.png` | Site vs app, guest. |

Every comparison is a **1504 × 1489** true 1:1 crop: the app is cropped only by its 87 px status
bar and 48 px gesture area; the site is cropped to 1489 px from the top. Nothing is resized.
The stats page has no bottom navigation, so both halves end at the same content point.

## Geometry (measured at 2×)

| Element | Site | App (content px / dp) |
|---|---|---|
| Logged header | 80 | 160 raw = 80 |
| Guest header | 72 | 144 raw = 72 |
| Title | y 112 logged / 104 guest, 343 × 28.5 | glyph top raw 295 guest = **104**; line box forced to 28.5 |
| Table panel | 343 × 506.3 at y 160.5 / 152.5 | top border raw 408 logged = **160.5**, raw 392 guest = **152.5** |
| Panel head | 339 × 40.38 | 339 × 40.38 |
| Scroll region | 339 × 461.92 | 339 × 461.92 |
| Table | 900 × 449.92 | 900 dp content |
| Header row | 30.92 | 30.92 |
| Body rows | 11 × 38 | 11 × 38 |
| Scrollbar | 12 high; thumb 127.69 | custom 12 dp track/thumb; thumb 127.69 |
| Player column | 209.48 logged / 176.88 guest | same widths; pinned at scrollX > 40 |
| Comparison panel | 343 × 1108.45 at y 686.8 | follows the table panel at +20; fixed form/grid heights |
| Achievements panel | 343 × 642.75 at y 1815.25 | 8 rows × 73.92 + 7 × 1 gap |

At scrollX 0 the visible columns are `#`, `ИГРОК`, `СМЕРТЕЙ` and the leading edge of `МОБОВ`
(logged 11.23 dp visible; guest 39.91 dp). At max scroll the rank column is gone, the player
column is pinned at the scrollport's left edge, `ПРЫЖКОВ` is partial and `В ИГРЕ` is fully
visible. The app matches both states.

## Interactions verified

- **Sort:** tapping `СМЕРТЕЙ` issues `GET /api/mobile/stats?sort=deaths`, resets table scroll to
  0, reorders rows (Alex, pomya, testik1234, testik123, …), turns the header green and tints
  the body column. The default active `В ИГРЕ` header remains off-screen at scrollX 0, as on
  the site.
- **Scroll:** horizontal swipes move the 900 dp table inside the 339 dp scrollport; the custom
  scrollbar thumb moves from the left to the right end. The page itself never scrolls
  horizontally.
- **Sticky column:** the player column moves from x 40 dp to x 0 dp and pins; rank cells scroll
  away underneath.
- **Sort/compare APIs:** `/api/mobile/stats` supplies the sorted rows, categories, formats and
  viewer; `/api/achievements/latest?limit=8` supplies the achievements. No mobile sub-panel
  data is missing.
- **Comparison form:** selecting A = `AlexMilash`, B = `pomya` and pressing `СРАВНИТЬ` updates
  the legend, radar and the nine stat rows. Defaults are viewer + first other logged in, and
  first two rows as guest. The 88 dp selects clip names exactly like the web control.
- **Guest:** the header loses the bell/avatar and is 8 px shorter; the player column narrows to
  176.88 dp and the rank `ТЫ` chip disappears.

## Deltas / limitations

- The web selects are genuinely cramped at 375; the app keeps the same 88.61/88.63 dp widths
  and clips the selected nickname, so this is an intentional match rather than a defect.
- Pixel-font advance makes some labels/values 1–2 px wider; line breaks and column positions are
  unchanged.
- Empty (`rows.length == 0`) and fewer-than-two-player states are not in the capture; the app
  renders the documented inset and skips the comparison, but they have no screenshot reference.
