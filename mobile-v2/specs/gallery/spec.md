# Gallery — `/gallery` (logged in)

Source: `src/app/gallery/page.tsx`, `src/components/GalleryFeed.tsx`.
Captured **2026-11-02 23:00 MSK**, viewport **375 × 812**, DPR 2, dark, logged in as
`e2e_runner`. The gallery is public; logged-in state only changes the header.

Screenshots:

| File | What |
|---|---|
| `site.png` | default filter “Все сезоны”, 7 photos, scrollY = 0 |
| `site-full.png` | full page 750 × 3606 (1802.84 CSS tall) |
| `site-season-3.png` | supplementary: “Сезон 3” filter active, 1 photo |
| `site-season-3-full.png` | full page of the filtered state (812 CSS tall, same as viewport) |
| `metrics.json` | default-state computed CSS / rects / text |
| `metrics-season-3.json` | filtered-state metrics |

All numbers are CSS px = dp.

---

## 1. Global page

- Body: `#121212`, 32 px pixel grid `rgba(255,255,255,0.024)`, Monocraft 16/24, `#f4f4f4`.
- Page height: **1802.84** default, **812** with “Сезон 3”.
- No horizontal overflow (`scrollWidth = 375`).
- Same shared panels/buttons/chips as Home (`home/spec.md` §1).

## 2. Block order and geometry

| # | Block | x | y | w | h |
|---|---|---|---|---|---|
| 1 | Header (sticky) | 0 | 0 | 375 | **80** |
| 1a | Grass strip | 0 | 0 | 375 | 10 |
| 1b | Header bar | 0 | 10 | 375 | 70 |
| 2 | Main | 0 | 80 | 375 | 1722.84 |
| 2a | Title row | 16 | **112** | 343 | 28.5 |
| 2b | Feed column | 16 | **160.5** | 343 | 1610.34 |
| 2c | Season tabs panel | 16 | **160.5** | 343 | **86.53** |
| 2d | Photo grid | 16 | **263.03** | 343 | 1507.81 |
| 3 | First card | 16 | 263.03 | 343 | 201.69 |
| 4 | Last (7th) card | 16 | 1569.16 | 343 | 201.69 |

Main padding: `32px 16px`, flex column, gap **20** between the title row and the feed.
Feed gap is **16** between the tabs panel and the grid, and **16** between all cards.

### 2.1 Header (logged in)

- Sticky top 0, z 50, height **80** (grass 10 + bar 70 + 2 px bottom border), background
  `rgba(27,27,27,0.95)` with `backdrop-filter: blur(2px)`.
- Brand: x 16, y 31, 194.64 × 26 (logo 26 × 26 + wordmark 158.64 × 16.8, 16.8/16.8 700).
- Right cluster x 267, y 22, 92 × 44, gap 8:
  - bell 36 × 36 at (267, 26), `mc-panel-flat`;
  - avatar chip 48 × 44 at (311, 22), head 28 × 28 at (321, 30), name/chevron hidden at 375.

The guest variant differs only as documented in `home/spec.md` §2.1/§2.2 (burger instead of
bell + avatar; header 72). The gallery is normally viewed logged in because the capture state is
logged in.

### 2.2 Title

- H1 `Галерея` at x 16, y **112**, **148.41 × 28.5**.
- Font **30 px / 28.5 px, 700, letter-spacing 1.2 px, uppercase**, colour `#f4f4f4`,
  `text-shadow: 3px 3px 0 rgba(0,0,0,.55)`.
- Source text `Галерея`, rendered `ГАЛЕРЕЯ`.
- No subtitle, no upload button, no extra actions.

### 2.3 Season tabs

- Panel `mc-panel-flat`: x 16, y **160.5**, **343 × 86.53**, padding **6**, gap **4**,
  flex-wrap, background `#363636`, border 2 px `#000`, inset highlight/shadow.
- Buttons: height **33.27**, padding `6px 12px`, border 2 px, font
  **11.52 px / 17.28 px, 700, letter-spacing 0.9216 px, uppercase**, text-align centre.
  Radius 0. Active: background `#5d9c3c`, text `#0f1a08`, border `#000`.
  Inactive: transparent background, border `rgba(0,0,0,0)` (2 px space kept), text `#a0a0a0`.
- Wrapped into two rows at 375 (the tab row overflows horizontally otherwise):

| Row | Button | x | y | w | h | Visible text |
|---|---|---|---|---|---|---|
| 1 | all | 24 | 168.5 | **114.03** | 33.27 | `ВСЕ СЕЗОНЫ` |
| 1 | season 4 | 142.03 | 168.5 | 88.22 | 33.27 | `СЕЗОН 4` |
| 1 | season 3 | 234.25 | 168.5 | 88.22 | 33.27 | `СЕЗОН 3` |
| 2 | season 2 | 24 | 205.77 | 88.22 | 33.27 | `СЕЗОН 2` |
| 2 | season 1 | 116.22 | 205.77 | 88.22 | 33.27 | `СЕЗОН 1` |

Default active: **all**. Filtering is client-side; the active button turns green and the grid is
replaced. `site-season-3.png` shows `СЕЗОН 3` active at (234.25, 168.5); its green rect is
88.22 × 33.27.

### 2.4 Photo grid

- x 16, y **263.03**, **343 × 1507.81**, 1 column, gap **16**.
- 7 cards; each **343 × 201.69**, positions y:
  **263.03, 480.72, 698.41, 916.09, 1133.78, 1351.47, 1569.16**.
- Filtered “Сезон 3”: 1 card at (16, 263.03); page ends at 812.

#### Card anatomy

| Part | x | y | w | h | Notes |
|---|---|---|---|---|---|
| Button | 16 | card y | 343 | 201.69 | padding 6, border 2 `#000`, **radius 6**, bg `#363636`, offset shadow `4px 4px 0 rgba(0,0,0,.55)` |
| Inner mat | 24 | card y + 8 | 327 | 185.69 | border 2 `#000`, bg `#000`, **radius 3**, overflow hidden |
| Image | 26 | card y + 10 | 323 | 181.69 | 16:9 (`aspect-video`), object-cover; natural 480 × 270 in the capture |
| Card caption | — | — | — | — | **not rendered** in the grid |
| Metadata | — | — | — | — | **not rendered** in the grid |

The 6 px outer padding + 2 px border produce the “passport” around the 3 px inner mat. This is
the only place on the captured screens where radius is non-zero.

Cards are `<button>` elements with `aria-label` = caption or `Открыть фото`; the visible grid
does not show captions, author, season, date or comment counts. Tapping a card opens the
lightbox (`lightbox/spec.md`) with the clicked index.

Dynamic data: photo count and images (7 in capture), captions/aria-labels
(`Открыть фото`, `тесмт`, `лол` in this set), preview URLs, season list and counts. The layout
of each card is fixed.

## 3. No upload controls

`/gallery` is a read-only public feed. Uploading is only available on the owner’s profile photo
tab (`/profile/<nick>/foto`). Do not add an upload button to Gallery for parity.

## 4. Exact visible text

```
АЛОПЕЦИЯКРАФТ
ГАЛЕРЕЯ
ВСЕ СЕЗОНЫ
СЕЗОН 4
СЕЗОН 3
СЕЗОН 2
СЕЗОН 1
```

No other visible text in the default state (cards show only images). The filtered state keeps
the same labels with `СЕЗОН 3` active.

## 5. Sticky / fixed / safe area

- Header sticky top 0 z 50; no bottom navigation on Gallery.
- Main starts below the 80 px header and scrolls normally.
- No `fixed` element in the page body (drawer/overlay are off-screen header components, see
  `menu/spec.md`).
- Safe area: `body` left/right `env(safe-area-inset-*)`; header has no status-bar inset outside
  Telegram. On Android add the status-bar inset above the header and the navigation-bar inset
  below the page content.

## 6. Dynamic values

- number of photos and their images/captions/aria-labels;
- season list and per-season counts;
- active filter and resulting grid height (page may become shorter than the viewport);
- image natural sizes (cards are all 16:9 and object-cover, so rendered boxes stay 323 × 181.69).

Everything else (header, title, tab labels, card geometry, colours) is static.
