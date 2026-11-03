# My Audio review

**Verdict: match**

The cover fix is present: selected-cover label **`ОБЛОЖКА ГОТОВА ✓`** is complete, the
button is auto-sized, the preview is **64×64**, the clear control is **32×32**, and the
selected modal is **341 dp** high. Idle modal height and the empty state are unchanged.

Fresh install of `mobile-v2/app/build/outputs/apk/debug/app-debug.apk` (built 2026-11-03
06:32), emulator 750×1624 px @ 320 dpi (375×812 dp), owner/viewer `e2e_runner`.

## Evidence

- Site: `specs/my-audio/site.png`, `site-upload.png`, `metrics.json`, `metrics-upload.json`;
  supplemental selected-cover capture `reviews/evidence/my-audio-cover-selected-site-375.png`
- App: `reviews/evidence/my-audio-375.png`, `my-audio-upload-375.png`,
  `my-audio-upload-selected-375.png`, `my-audio-upload-cleared-375.png`,
  `my-audio-upload-error-375.png`, `my-audio-populated-375.png`,
  `my-audio-playing-375.png`, `my-audio-search-375.png`, `my-audio-delete-375.png`,
  `my-audio-disc-error-375.png`, `my-audio-empty-after-delete-375.png`,
  `my-audio-guest-login-375.png`
- 1:1 comparisons: `my-audio-compare-375.png` (empty), `my-audio-compare-upload-375.png`
  (idle modal) — **1504×1489**; app removes only the 87 px status bar and 48 px gesture
  area, site cropped to 1489 px from the top. No resizing.
- Selected-cover evidence: `my-audio-cover-selected-1to1.png` and
  `my-audio-cover-selected-compare-1to1.png` (site above, app below; native crops, no
  resize).

## Empty state

| Item | Site | App |
|---|---|---|
| Header / content | 80 / y 112, no profile card | **80 / y 112**, no profile card |
| Title line | 343×25 at y 112; `МОИ АУДИО (0)` | line starts 112; count `(0)` muted |
| Intro | y 141, 343×120, 6 lines 14/20 | **y 141**, 6 lines, 120 dp box |
| Search row | y 277, 343×42.84; input 144.02, gap 12 | **y 277**; input 143.5, gap 12 |
| Upload button | x 172.02, 186.98×40 | starts x 172, 186.5×40 |
| Empty inset | (16,335.84) **343×124** | raw y 759–1006 = **(16,336) 343×124** |
| Empty text | `Пока пусто…` two lines | same two-line break |
| Bottom tabs | 5×61.8 + 44 dp gear, audio active | same; above gesture safe area |

The search placeholder is clipped to `Поиск по` in the app and `Поиск п` on the site — the
same 144 dp web constraint, not an app overflow. The 06:32 empty-state content is
pixel-identical to the previous 05:41 capture (0 differing pixels below the status bar).

## Upload modal

| Item | Site | App |
|---|---|---|
| Panel | (16,271.41) **343×269.19** | raw y 630–1168 = **(16,271.5) 343×269** |
| Head | 339×53.19; close 32×32 | 339×53.19; close 32×32 |
| Step 1 row | y 342.59, 307 wide | label/file row y 342.5; 307 wide |
| Step 2 row | y 406.59; idle button 156.47×40 | y 406.5; idle button **148×40 auto-sized** |
| Actions | y 478.59, 95.42/125.94×40 | y 478.5; same widths |
| Scrim | `rgba(0,0,0,.7)`, header above it | 70% black; header undimmed, content and tabs dimmed |

### Selected cover — fix verified

| Item | Site selected state | App 06:32 |
|---|---|---|
| Label | `ОБЛОЖКА ГОТОВА ✓` | **`ОБЛОЖКА ГОТОВА ✓` full, one line** |
| Button | auto-width | **188×40 auto-sized** |
| Preview | 64×64 | **64×64** (outer; 60×60 image inside 2 dp frame) |
| Clear | 32×32 | **32×32** touch box, centred `✕` |
| Modal height | selected state (source/expected 341) | raw 630–1312 = **341.0 dp** |
| Idle modal | 269.19 | raw 630–1168 = **269.0 dp** (−0.19 rounding) |

The selected label has no wrap or clipping; tapping the 32×32 `✕` clears the preview and
returns the modal to the 269 dp idle state (`my-audio-upload-cleared-375.png`). The idle
cover button is now auto-sized to **148×40** instead of the previous fixed 156.47×40; the
8.47 dp difference is the same Monocraft advance delta seen on the site’s 196 dp selected
button vs the app’s 188 dp. The label is intact and the modal height/layout are unchanged.
This is accepted as the requested auto-size behavior.

## Functional checks (05:41 build; unchanged paths)

The 06:32 fix changed only the cover controls. The empty state and idle modal were
re-captured on 06:32 (the empty content is pixel-identical; the idle panel remains 269 dp);
the upload/playback/search/delete/disc paths below were exercised on the 05:41 build and
are not touched by this fix.

- **`/music` resolution:** debug `start_route='music'` resolved through the session to
  `/profile/e2e_runner/music`; as a guest it redirected to the login screen
  (`my-audio-guest-login-375.png`).
- **File picker:** selected a real 13.7 MB `.mp3`; filename and size appeared.
- **Type error:** selecting a `.wav` produced the red `Только файлы .mp3` error; the modal
  expanded and the action stayed disabled.
- **Cover picker:** selected a real image; center-crop preview appeared and the upload button
  became enabled.
- **Progress:** a 14.4 MB upload showed `ЗАГРУЖАЕМ…` and the 6 dp progress bar advancing.
- **Populated state:** upload completed, modal closed, count became `(1)`, and the real row
  showed the cover, `13.7 МБ · недавно`, `ПЛАСТИНКА` and delete.
- **Playback:** row tap created an Android `MediaPlayer` (`USAGE_MEDIA`,
  `CONTENT_TYPE_MUSIC`, `state:started`), green/pause row and real duration appended.
- **Search:** `zzz` rendered the documented `Ничего не найдено по запросу «zzz».` inset.
- **Delete:** confirmation `Удалить трек?` removed the row, count returned to `(0)`,
  `Трек удалён`; `/api/audio` is empty again.
- **Disc error:** `Недостаточно болдов: пластинка стоит 10 BLD` surfaced in red with 0 BLD.
- **Mini-player:** none rendered at 375 in either empty or populated/playing states. The
  fixed bottom tab bar and safe area remain.

The temp upload was deleted; `/api/audio` is empty again and the emulator temp files were
removed. No app or spec code was edited and nothing was committed.
