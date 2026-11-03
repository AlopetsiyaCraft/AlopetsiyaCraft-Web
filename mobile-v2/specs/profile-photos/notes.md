# Profile photos — app vs site

Reference: `spec.md`, `site.png` (AlexMilash empty), `site-self.png` (own uploader/albums/empty).
App: debug APK, emulator 750 × 1624 px @ 320 dpi (375 × 812 dp), logged in as `e2e_runner`,
base URL `http://10.0.2.2:3001`.

## Evidence

| File | What |
|---|---|
| `app.png` | AlexMilash, read-only empty inset. |
| `app-self.png` | e2e_runner, scroll 0: upload panel + album head. |
| `app-self-scroll.png` | e2e_runner, scrolled: albums panel and own empty inset. |
| `app-uploaded.png` | **Unreferenced** populated state: real uploaded photo + `TestAlbum` chip/grid. |
| `app-lightbox.png` | **Unreferenced** populated state: profile photo opened in the existing lightbox. |
| `compare.png` | Site vs app, AlexMilash. |
| `compare-self.png` | Site vs app, e2e_runner. |

Comparisons are true 1:1 crops and **1504 × 1489** (app 87 px status + 48 px gesture removed;
site cropped to 1489 from top; no resize). The app tab bar remains in its half, as in the
accepted profile comparisons.

## Result — empty / uploader states

The header is hidden on this tab. Measured from the app at 2×:

| Element | Site | App (content px / dp) |
|---|---|---|
| Alex empty inset | 343 × 104 at y 112 | raw 311–518 = **112–215.5**, 343 × 104 |
| Self upload panel | 343 × 551.22 at y 112 | raw 311–1413 = **112–663**, 343 × 551 |
| Upload head | y 114, h 40.38 | raw 392–395 bottom = **152.5**; site bottom 152.4 |
| Dropzone | 307 × 128 at y 170.38 | raw y 427–683 = **170–298**, 307 × 128 |
| Season input | 307 × 44 at y 334.38 | raw 756–843 = **334.5–378**, 307 × 44 |
| Album input | 307 × 44 at y 410.38 | raw 908–995 = **410.5–454**, 307 × 44 |
| Visibility buttons | 107.67 / 191.33 × 52 at y 486.38 | raw 1060–1163 = **486.5–538**, same widths |
| Caption | 307 × 42.84 at y 550.38 | raw 1188–1273 = **550.5–593**, 307 × 42.84 |
| Submit | 125.94 × 40 at y 605.22 | text raw 1318–1358; button ends **635.5**, 125.94 × 40 |
| Albums panel | 343 × 175.22 at y 679.22 | raw 1446–1449 top = **679.5** |
| Own empty inset | 343 × 124 at y 870.44 | 343 × 124 (scrolled evidence) |

Every border sits within 0.5–1 raw px (0.25–0.5 dp) of the site. The six-tab self bar uses
61.8 dp tabs plus the 44 × 43.59 dp gear; the public bar uses 71 dp tabs.

## Interactions verified

- File picker (`image/*`) copies the chosen content into cache, validates extension/size
  (≤ 12 MB), shows a local preview, and uploads real multipart data to `/api/photos` with
  `file`, `seasonId`, optional `albumId`, `visibility`, `caption`.
- The uploaded dev fixture produced photo id 19 (season 4, album 6, visibility public,
  caption `Test`) and the server generated full/thumb/post files. The success label
  `Фото загружено!` appeared; season is required.
- Albums use `GET/POST /api/albums`, `PATCH/DELETE /api/albums/{id}`. Creating `TestAlbum`
  returned id 6 and the chip/rename/delete controls appeared.
- With a photo present, the grid and filter chips rendered from live data and tapping the
  card opened the shared `PhotoLightbox` with prev/next, meta and comments.
- All temporary photo/album rows and generated files were removed; both profiles are empty
  again, matching the references. Viewfinder screenshots of the populated state remain above
  and are explicitly marked unreferenced.

## Data limitation / deltas

- The site captured **no populated photo grid, album chip row or upload success state**, so
  those app states are built from `PhotoTab`/`GalleryFeed` anatomy and are not measured
  against a site screenshot.
- The fixed 193.41 dp album-name input uses the pixel font; its placeholder clips after
  “Название нового”. The site's scrolled album input is covered by the fixed tab bar in the
  reference, so this state has no direct site comparison.
