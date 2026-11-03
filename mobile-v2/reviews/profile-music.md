# Profile Music review

**Verdict: match**

Fresh install of `mobile-v2/app/build/outputs/apk/debug/app-debug.apk` (built 2026-11-03
04:17), emulator 750×1624 px @ 320 dpi (375×812 dp), logged in as `e2e_runner`, viewing
`AlexMilash`. The profile header card is absent; the title is the first content at y 112.

## Evidence

- Site: `specs/profile-music/site.png`, `site-playing.png`, `metrics.json`,
  `metrics-playing.json`
- App: `reviews/evidence/profile-music-alex-375.png`,
  `profile-music-playing-375.png`
- 1:1 comparisons: `reviews/evidence/profile-music-compare-375.png`,
  `profile-music-compare-playing-375.png` — **1504×1489**, site 750 px + 4 px divider + app
  750 px. The app half removes only the 87 px status bar and 48 px gesture area; the site half
  is cropped to 1489 px from the top. Nothing is resized.

## Geometry (content dp)

| Item | Site | App |
|---|---|---|
| H1 line | (16,112) 343×25 | line starts y 112; ink x 15.5–337 |
| Track panel | (16,153) 343×486 | outer raw y 393–1364 = **343×486 at y 153** |
| Rows | 7 rows, first at 155, pitch 69 | first at 155; dividers at 223/292/361/430/499/568; last row 68 |
| Play button | 36×36 at (62,167) | 36×36 at (62,167) |
| Cover | 36×36 at (110,167) | 36×36 at (110,167) |
| Text column | x 158, width 187 | x 158, width 187; titles cap with ellipsis |
| Panel bottom | 639 | **639**; no mini-player or transport between 639 and the tabs |

The seven rows and data are real:

1. `Pixel-Peeker-Polka-faster(chosic.com)` — 7.7 МБ · недавно
2. `Lil_Peep_Lil_Tracy_-_witchblades_76310184` — 5.7 МБ
3. `Electro-Light_NCS_Release_-_Symbolism_61426415` — 11.4 МБ
4. `Pixel-Peeker-Polka-faster(chosic.com)` — 7.7 МБ
5. `Lil_Peep_Lil_Tracy_-_witchblades_76310184` — 5.7 МБ
6. `everything is fine - Be Alive_(vagant-music.com)` — 6.4 МБ
7. `everything is fine - Be Alive_(vagant-music.com)` — 6.4 МБ

Track titles truncate at the same 187 dp column as the site (the exact ellipsis point can move
by one glyph because of Monocraft advances); no horizontal overflow or row clipping.

## Playing state and audio

- Tapping row 1 turns the play button into **`#5d9c3c`** with the pause icon, and appends the
  duration to the meta line: **`7.7 МБ · 3:22 · недавно`**. The site reference is `3:21`; the
  duration is read from the media player, so the one-second difference is dynamic and accepted.
- Audio actually starts: `dumpsys audio` shows the app's `MediaPlayer` with
  `usage=USAGE_MEDIA`, `content=CONTENT_TYPE_MUSIC`, `state:started`.
- No mini-player is rendered at 375, matching the site’s `display:none` mini-player. The row is
  the only visible player control.

## Frame

- Header card hidden; content starts at 112 dp.
- Bottom bar: five **71 dp** public tabs at x 6/79/152/225/298, active **АУДИО** green with
  black border; fixed above the 24 dp gesture safe area.
- Desktop tab row absent.
- Only accepted rendering differences remain: Monocraft advance widths (≤2 dp on the title),
  anti-aliasing, and the dynamic duration.

No app or spec code was edited and nothing was committed.
