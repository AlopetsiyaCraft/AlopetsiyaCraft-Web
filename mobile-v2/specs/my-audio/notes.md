# My audio — app vs site

Reference: `spec.md`, `site.png` (empty own library), `site-upload.png` (idle upload modal).
Owner/viewer `e2e_runner`, whose library is empty in the demo. App: debug APK, emulator
750 × 1624 px @ 320 dpi (375 × 812 dp), base URL `http://10.0.2.2:3001`.

`/music` is a redirect in the site and in the app: a logged-in user lands on
`/profile/<own nickname>/music`; a guest goes to login. The screen therefore keeps the normal
profile header and bottom tab bar (self: five 61.8 dp tabs + 44 dp gear).

## Evidence

| File | What |
|---|---|
| `app.png` | Empty own library, scroll 0. |
| `app-upload.png` | Idle “Загрузить песню” modal (real overlay over content/tabs; header stays above). |
| `app-upload-selected.png` | Selected-cover state: full auto-sized `ОБЛОЖКА ГОТОВА ✓`, 64 × 64 preview and `✕` clear action. |
| `app-populated.png` | Temporary fixture after upload: real cover, size, duration, `💿 Пластинка`, delete. |
| `app-playing.png` | Temporary fixture playing: green/pause row, duration. |
| `compare.png` | Site vs app, empty library. |
| `compare-upload.png` | Site vs app, idle modal. |

Comparisons are **1504 × 1489** true 1:1 crops: app 87 px status + 48 px gesture removed; site
cropped to 1489 px from the top. No resize. The app half keeps its fixed 55.59 dp tab bar, as in
the accepted profile comparisons.

## Geometry (measured at 2×)

| Element | Site | App (content px / dp) |
|---|---|---|
| Title | y 112, 343 × 25 | glyph top raw 310 = **111.5** |
| Intro | y 141, 343 × 120, 14/20 | y **141**, six lines, 120 dp box |
| Search row | y 277, 343 × 42.84 | y **277**; input 144.02 dp, gap 12, button 186.98 × 40 |
| Empty inset | 343 × 124 at y 335.84 | raw top 759 = **336**; 343 × 124 |
| Modal panel | 343 × 269.19 at y 271.41 | raw 630–1168 = **271.5–540.5**, 343 × 269 |
| Modal head | 339 × 53.19 | 339 × 53.19; close 32 × 32 |
| Actions | 95.42 / 125.94 × 40 | same widths, 40 high, right-aligned |
| Selected cover button | auto-sized label, 40 high | **187.5 × 40**; full `ОБЛОЖКА ГОТОВА ✓` on one line |
| Selected modal height | data-dependent | **341 dp** (idle 269.19 + 8 gap + 64 preview) |
| Cover preview | 64 × 64 | **64 × 64** at content x34; image 60 × 60 inside 2 dp border |
| Clear cover | plain `✕` (12/16) | **32 × 32** click target, `✕` 12/20 muted |

The empty-state line breaks are `Пока пусто. Нажми «Загрузить песню»` /
`и добавь первую!`, matching the site. The modal overlay dims the content and fixed tab bar but
not the header; the app places the scrim inside the content area below the header and above the
tabs, with the panel top at content y 191.41 relative to the content area (271.5 from page top).

## Interactions verified

- **Playback:** row tap creates one Android `MediaPlayer` (`USAGE_MEDIA` / `CONTENT_TYPE_MUSIC`);
  the row turns green with the pause glyph and appends the real duration. `dumpsys audio` showed
  the player started; deleting the track released it.
- **Search:** local filtering by title/artist. `zzz` renders the documented
  `Ничего не найдено по запросу «zzz».` inset; clearing restores the row.
- **Upload:** real `GetContent` pickers for `.mp3` and image; the app validates the 15 MB/type
  limits, center-crops the cover to a 512 × 512 PNG, then posts multipart `file` + `cover` to
  `/api/audio/upload`. The selected-cover button is measured at **187.5 × 40 dp** and the full
  uppercase label fits on one line; the preview is **64 × 64 dp** with a **32 × 32 dp** `✕`
  target. Clearing the cover deletes the temp PNG, hides the preview and restores
  `ВЫБРАТЬ ФОТО`; the selected modal grows to **341 dp** below the idle 269.19 dp panel to fit
  the preview. Re-tested on the final APK: the full label renders on one line, the preview is
  64 × 64 dp and the `✕` clears it back to the idle state. Progress is reported by a counting request body and shown as a bar while
  uploading. The temp upload produced track id 42 (`Test Song`, 12 KB, cover thumb) and files
  under `data/audio/271/`. The success path closed the modal and refreshed the list.
- **Delete:** the delete button opens the confirmation dialog (`Удалить трек?`); confirming
  called `DELETE /api/audio/42`, removed the DB row and all audio/cover files, and released the
  player. `data/audio/271` is empty again.
- **Пластинка:** posts `POST /api/audio/{id}/disc` and polls
  `GET /api/audio/request/{requestId}`. The demo owner has **0 BLD**, so the real endpoint
  returned `Недостаточно болдов: пластинка стоит 10 BLD`; the app surfaces that message. A
  successful issued-disc state could not be exercised without changing the account balance.
- **Redirect:** debug `start_route='music'` resolved through `AppViewModel.me` to
  `/profile/e2e_runner/music`; a guest would be sent to login.

## Deltas / limitations

- The site's native `<input type=file>` is browser chrome (`Choose File / No file chosen`). The
  app uses its own pixel-styled picker buttons with the selected filename, as required for
  Android.
- The site opens an interactive 1:1 crop modal; the app center-crops the chosen image to a
  512 × 512 PNG automatically. The crop UI itself is not part of the captured idle reference.
- There is no site screenshot of the selected-cover state; the full label/preview/clear layout is
  matched from `UploadModal.tsx` and the selected button auto-sizes like the web `mc-btn`.
  `compare-upload.png` therefore compares the idle modal; `app-upload-selected.png` is the
  selected-state evidence.
- The owner populated row (disc/delete action row) and the disc success state have no site
  screenshot: the library is empty in the capture. The populated app evidence is therefore
  marked temporary/unreferenced; it uses the accepted profile-music row anatomy plus the owner
  action row.
- The 12 KB test upload completed before the progress frame could be captured; the progress bar
  is implemented and updates from the multipart byte counter.
