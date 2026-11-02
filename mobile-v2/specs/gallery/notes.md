# Gallery — app vs site

Reference: `mobile-v2/specs/gallery/spec.md`, `site.png` (logged in, all seasons),
`site-season-3.png`. App build: `assembleDebug`, emulator 750×1624 @ 320 dpi (375×812 dp).

## Evidence

| File | What |
|---|---|
| `app.png` | logged-in Gallery, “Все сезоны”, 7 photos, scroll 0 |
| `app-season-3.png` | “Сезон 3” filter, one photo |
| `compare.png` | site vs app, 1489 px content height after cropping the Android status/gesture bars |
| `compare-season-3.png` | filtered state |

## Result

Match. Header (80 dp logged in), title at +32 dp, 20 dp gap, 343×86.53 dp tabs panel with the
same two-row wrap, 16 dp gaps, and 343×201.69 dp cards with 6 px outer / 3 px inner radius,
2 px black borders and the 4 px hard shadow. Cards are one-column, 16:9 thumbnails with no
caption or metadata, exactly like the site.

Tabs: `ВСЕ СЕЗОНЫ`, `СЕЗОН 4`, `СЕЗОН 3`, `СЕЗОН 2`, `СЕЗОН 1`. Active tab is green with black
border and green ink; inactive tabs keep a transparent 2 px border.

Data:
- Logged-in site feed has 7 photos; the app uses `/api/photos` for logged-in users to include
  the registered-only photo that the public `/api/mobile/gallery` endpoint omits.
- Guests use `/api/mobile/gallery` (public-only, 6 photos). This mirrors the site's visibility.
- `Сезон 3` filtering uses `/api/photos?seasonId=3`; verified with 1 photo.

Pagination: first page 24; further pages through `/api/photos?limit=24&offset=...` with
deduplication. There are only 7 photos in the demo so infinite scrolling was not exercised.

## Interactions verified

- Season 3 filter → 1 card; back to `ВСЕ СЕЗОНЫ` → 7 cards.
- Card tap opens the lightbox at the tapped index.
- Card images load from `thumbUrl` (request size 700×394), fall back to the original URL on
  error, and are cached by Coil.
- Header bell/avatar and drawer still work; drawer “Галерея” navigates here.

## Notes

- Widths of some tab buttons differ by 1–3 px from the CSS reference because Compose's
  Monocraft advances differ slightly from Chrome's; the two-row wrap is unchanged.
- No upload control is rendered (the site's Gallery is read-only).
- The QA finish-gate review arrived while this screen was being built. Its shared foundation
  findings (input text colour, 2 dp border sizing, grass highlight, achievement rail, player
  row inset) were fixed and re-checked before the final captures; see `docs/ui-notes.md`.
  There were no Gallery-specific review findings.
