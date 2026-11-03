# Profile music — app vs site

Reference: `spec.md`, `site.png` (idle), `site-playing.png` (first track playing).
App: debug APK, emulator 750 × 1624 px @ 320 dpi (375 × 812 dp), logged in as `e2e_runner`,
viewer not the owner, base URL `http://10.0.2.2:3001`.

## Evidence

| File | What |
|---|---|
| `app.png` | AlexMilash, idle, 7 real tracks. |
| `app-playing.png` | First track playing: green/pause row and duration. |
| `compare.png` | Site vs app, idle. |
| `compare-playing.png` | Site vs app, first track playing. |

Both comparisons are true 1:1 crops and **1504 × 1489**: the app is cropped only by the 87 px
status bar and 48 px gesture area, the site is cropped to 1489 px from its top. Nothing is
resized. The app's fixed tab bar remains in its half (site tab bar sits at y 1512, below the
site crop), as in the accepted Overview/Wall comparisons.

## Result

The profile header card is absent; the title is the first content. Measured at 2×:

| Element | Site | App (content px / dp) |
|---|---|---|
| Title line | y 112, 343 × 25 | glyph top raw 310 = **111.5**; line box 112–137 |
| Track panel | x 16, y 153, 343 × 486 | raw 393–1364 = **153–638.5**, 343 × 485.5 |
| Row dividers | y 224, 293, 362, 431, 500, 569 | raw 533/671/809/947/1085/1223 = **223, 292, 361, 430, 499, 568** |
| Row height | 69 dp (last 68) | 69 dp between dividers; last row 68 |
| Active button | 36 × 36, green `#5d9c3c`, pause | raw 124–196 / y 429–501 = 36 × 36; pause icon |
| Duration meta | `7.7 МБ · 3:21 · недавно` | `7.7 МБ · 3:22 · недавно` (real MP3 duration) |

Titles, covers, sizes, the `(7)` count and the first-row `недавно` are the live API values.
The idle play glyph uses the site's circled-play shape; the playing state uses the same
two-bar pause glyph inside the green button. No transport/mini-player is rendered at 375.

## Interactions

- One `MediaPlayer` at a time. Tapping another row releases the previous player; tapping the
  active row pauses/resumes it.
- `dumpsys audio` showed one started `android.media.MediaPlayer` with
  `USAGE_MEDIA/CONTENT_TYPE_MUSIC` after tapping track 1; switching to the Photos tab removed
  the player from the dump (released in `DisposableEffect`).
- The list loads through `/api/audio?user=AlexMilash`; audio files are public and played from
  the configured origin.

## Deltas

- Real MP3 duration rounds to 3:22 where the capture happened to read 3:21; it is live data.
- Pixel-font advance makes some long titles truncate 1–2 characters earlier than the web.
