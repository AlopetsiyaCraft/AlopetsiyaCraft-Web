# Seasons — Android implementation evidence

Captured 2026-11-03 at 375×812 dp (750×1624 px, density 320), dark, logged in as
`e2e_runner`, dev site `http://10.0.2.2:3001`. Reference: `spec.md`, `site*.png`.

## Files

| File | State |
|---|---|
| `app.png` | `/seasons`: four cards, active/archive strips and chips |
| `app-map.png` | `/seasons/1/map`: header, tabs, BlueMap placeholder + external launch |
| `app-results.png` | `/seasons/1/results`: empty timeline/rewards/winners |
| `app-screenshots.png` | `/seasons/1/screenshots`: four photos, lightbox enabled |
| `app-build.png` | `/seasons/1/build`: missing modpack URL + instructions |
| `app-lightbox.png` | season screenshot opened in the shared gallery lightbox |
| `app-chat.png` | `/seasons/1/chat` empty state |
| `compare*.png` | 1:1 site/app; app removes 87 px status + 48 px gesture, site cropped to 1489 px, no resize |

## Measurements / implementation

- List: title 30/28.5 at content top 40; count chip; one-column 343-wide cards,
  **136 dp** high, 8 dp strip, 20 dp gap. Active strip `#5d9c3c`, archive `#4a4a4a`;
  active/archive chip text.
- Season route `/seasons/{number}` renders the map tab; the tab panel is
  **343×86.53 dp** with 8 dp vertical / 6 dp horizontal padding, row tops
  **248 / 285.27**, and widths **79.02 / 79.02 / 70.42 / 61.81 / 87.63 dp**.
  Tab-page content therefore begins at the site's **350.53 dp**.
- Map: **343×244** panel; the placeholder inset is **315×216 at x30** and uses the grey
  `ic_map` line-art glyph (not an emoji). The unavailable copy is exact; `ОТКРЫТЬ КАРТУ`
  launches the rewritten `mapUrl` in an external browser. No WebView.
- Results: title + `АРХИВ` chip, timeline/rewards/winners panels with exact empty copy.
  Filled event/reward/winner rendering is wired from `MobileSeasonDetail.results`.
- Screenshots: `GET /api/photos?seasonId=1&limit=24&offset=0`; each card is
  **343×201.69 at x16**, with the **6 dp mat inside** the border, **327×185.69** mat,
  **323×181.69** image, **6 dp outer radius**, **3 dp inner radius** and a **4 dp offset
  shadow**. Cards open the shared `PhotoLightbox`.
- Build: the box emoji is constrained to a **60 dp line box**; missing-link text is
  **16/24**, the gap before it is **32 dp**, and the gap to the admin inset is **16 dp**.
  The inset starts at the site's **663.53 dp** and instructions at **775.53 dp**. If a URL
  appears, the green download button opens externally.
- APIs: `GET /api/seasons`, `GET /api/mobile/seasons/{number}`, `GET /api/photos`,
  `GET /api/chat?seasonId=`; no SSR/HTML parsing was added.

## Verification

- List and all five tabs opened via start routes; tab buttons are clickable and preserve the
  active green state.
- Map placeholder and external `ОТКРЫТЬ КАРТУ` intent are present (BlueMap port 8100 is down).
- Screenshot card opens the shared lightbox (`1 / 4`, season 1, comments).
- Season chat empty state matches the reference; season 4 chat renders the read-only API log
  in a capped **600 dp** internal scrolling column.
- No DB/source changes; only the read-only season/chat captures were used.

## Blockers / limitations

- BlueMap iframe is unavailable at port 8100; only the placeholder and external launch are
  shown.
- Season 1 has no events/rewards/winners and no modpack URL, so only empty states are captured;
  filled structures are implemented from the API shape.
- Season 1 chat is empty; season 4 demonstrates the read-only populated log.
