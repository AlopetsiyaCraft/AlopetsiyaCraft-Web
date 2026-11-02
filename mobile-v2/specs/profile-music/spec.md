# Profile audio — `/profile/AlexMilash/music` (7 tracks)

Source: `src/app/profile/[nick]/music/page.tsx` → `MyAudio`.
Auth-gated. Captured **2026-11-02 23:04 MSK**, 375 × 812, DPR 2, dark, viewer `e2e_runner`
(not the owner).

Screenshots:

| File | What |
|---|---|
| `site.png` | default idle state |
| `site-full.png` | full page; identical 750 × 1624 (page is exactly 812 CSS tall) |
| `site-playing.png` | after tapping track 1 (active row / pause icon) |
| `metrics.json` | idle metrics |
| `metrics-playing.json` | playing-state metrics |

---

## 1. Shared frame — no profile header at 375

- Sticky site header **375 × 80** at y 0, z 50 (logged-in variant, same as other screens).
- The profile header card exists in the DOM but is **`display:none`** on this tab below 1024:
  wrapper rect 0 × 0, `display:none`. Do not show the banner/avatar/name here on mobile.
- Main: x 0, y **80**, **375 × 732**; padding `32px 16px 112px`, flex column gap **20**.
- Fixed bottom tabs: x 0, y **756.41**, **375 × 55.59**, z 40, `#1b1b1b`, border-top 2 px,
  shadow `0 -2px 0 rgba(0,0,0,.4)`. Five tabs **71 × 43.59** at x 6/79/152/225/298;
  **Аудио** is active at x 152: green `#5d9c3c`, text `#0f1a08`, border 2 px black.
  Other labels `#a0a0a0`.
- Desktop tab row (`mc-panel-flat`) is in the DOM but `display:none` at 375.

## 2. Title

- H1: x 16, y **112**, **343 × 25** (line box), one line.
- Font **24 px / 22.8 px, 700, letter-spacing 0.96 px, uppercase**, `#f4f4f4`,
  text-shadow `3px 3px 0 rgba(0,0,0,.55)`.
- Content:
  - `АУДИО: ` in `#f4f4f4`;
  - `ALEXMILASH` in **`#5d9c3c`** (24/22.8 700; note this is the darker green, unlike the
    header accent `#7dbb52`), x 134.73;
  - `(7)` in **14 px / 20 px, 400**, `#a0a0a0`, margin-left 8, x 312.34, y 117.
- The count is the number of tracks and is dynamic.

## 3. Track list

- Panel: x 16, y **153**, **343 × 486**, `mc-panel` (`#2b2b2b`, 2 px black border, inset
  highlight/shadow, 4 px offset shadow), divided by 1 px `#000` lines (`divide-y`).
- 7 rows, width **339** (panel inner), x 18, first at y **155**:

| Row | y | h | Visible text (title / meta) |
|---|---|---|---|
| 1 | **155** | 69 | `Pixel-Peeker-Polka-faster(chosic.com)` / `7.7 МБ · недавно` |
| 2 | **224** | 69 | `Lil_Peep_Lil_Tracy_-_witchblades_76310184` / `5.7 МБ` |
| 3 | **293** | 69 | `Electro-Light_NCS_Release_-_Symbolism_61426415` / `11.4 МБ` |
| 4 | **362** | 69 | `Pixel-Peeker-Polka-faster(chosic.com)` / `7.7 МБ` |
| 5 | **431** | 69 | `Lil_Peep_Lil_Tracy_-_witchblades_76310184` / `5.7 МБ` |
| 6 | **500** | 69 | `everything is fine - Be Alive_(vagant-music.com)` / `6.4 МБ` |
| 7 | **569** | **68** | `everything is fine - Be Alive_(vagant-music.com)` / `6.4 МБ` |

Panel inner ends at 637 + 2 px border = 639; the page has empty space from 639 to the fixed
tab bar at 756.41.

### 3.1 Row anatomy

- Row: **339 × 69**, padding **12**, flex-wrap, `column-gap:12`, `row-gap:8`.
  The empty actions container on the second line is what makes the row 69 high instead of 60:
  36 px content + 24 px vertical padding + 8 px wrapped-row gap = 68, plus the 1 px divider.
  Last row has no bottom divider → 68.
- Number: **20 × 16** at x 30, y +22 from row top; font **12 px / 16 px**, text-align right,
  `#a0a0a0`.
- Play button: **36 × 36** at x 62, y +12; `mc-btn` (bg `#363636`, 2 px border, inset shadows,
  3 px offset), icon 16 × 16. `title="Слушать"` when idle.
- Cover: **36 × 36** at x 110, y +12, 2 px black border, 32 × 32 image, `object-cover`,
  background `#3a3a3a` while loading.
- Text: x 158, width **187**, height 36.
  - Title **14 px / 20 px, 500**, `#f4f4f4`, one line truncated.
  - Meta **12 px / 16 px, 400**, `#a0a0a0`:
    `{formatSize} · недавно` for the first row only; other rows just `{size}`.
    When the track is active and the player knows duration, ` · m:ss` is appended before the
    `недавно` suffix.
- Non-owner rows have no disc/delete buttons; the actions container is empty. Owner rows would
  add `💿 Пластинка` / delete buttons and the row height would grow.

## 4. Playing state (`site-playing.png`)

- Tapping the play button starts the global player:
  - the row’s play button becomes `mc-btn-primary`: background `#5d9c3c`, text `#0f1a08`,
    and the icon switches to pause (two 4 px bars);
  - the meta may append the duration when known;
  - the title stays `#f4f4f4`; no row background change.
- **No transport bar is visible at 375.** `MiniPlayer` is rendered after a track starts but its
  wrapper is `hidden ... sm:block`; at 375 it exists with `display:none`, zero rect. There is no
  seek/volume/next control on the phone web reference.
- On Android, reproduce this honestly: the track row is the only visible player control at
  phone width. If the app adds a background audio session, keep the transport out of the phone
  layout unless the design is explicitly extended. The captured `site-playing.png` must be
  matched with the green/pause row, not a player panel.
- Audio output itself cannot be verified by a screenshot; the tap was applied and the row state
  changed. The site keeps the player state in localStorage (`mc-player-state-v1`), so it
  survives navigation/refresh.

## 5. Exact visible text

```
АУДИО: ALEXMILASH(7)
1
Pixel-Peeker-Polka-faster(chosic.com)
7.7 МБ · недавно
2
Lil_Peep_Lil_Tracy_-_witchblades_76310184
5.7 МБ
3
Electro-Light_NCS_Release_-_Symbolism_61426415
11.4 МБ
4
Pixel-Peeker-Polka-faster(chosic.com)
7.7 МБ
5
Lil_Peep_Lil_Tracy_-_witchblades_76310184
5.7 МБ
6
everything is fine - Be Alive_(vagant-music.com)
6.4 МБ
7
everything is fine - Be Alive_(vagant-music.com)
6.4 МБ
ОБЗОР
СТЕНА
АУДИО
ФОТО
ДРУЗЬЯ
```

The title/count, track titles, artists, sizes, `недавно` and cover images are dynamic. Labels
`АУДИО:` and the number column are static.

## 6. Dynamic values

- number of tracks (`(7)`), order, titles, artists, file sizes, covers, first-row “недавно”;
- active track, playing/paused icon, optional duration;
- player queue state (localStorage), volume/repeat/shuffle (only used by the hidden desktop
  mini-player);
- bottom-tab active state (Аудио);
- owner-only actions if viewing own music (not captured).

Static: panel/row geometry, typography, colours, bottom bar, empty-space layout.

## 7. Fixed / safe area / interaction

- Site header sticky top 0 z 50; bottom tab bar fixed z 40. The track list scrolls behind the
  bar; main has 112 px bottom padding.
- No profile header card on this tab at 375; the page starts with the title at y 112.
- On Android add status-bar inset above the header and navigation-bar inset below the tab bar.
  If a media session/notification is used, it is outside this visual reference.
- Rows are buttons; the title attribute/aria-label should describe play/pause. The site’s
  mini-player is draggable on desktop only and irrelevant to the phone layout.

## 8. Data limitation

- The 7-track list is real, but there is **no phone player bar** to reference: the site hides
  the mini-player below 640 px. Only the active-row state and audio playback exist. Do not
  invent seek/volume controls for the phone screen without a design decision.
- One row (6/7) uses the same title but different cover art; covers are user-uploaded assets.
- Audio files were not audibly verified in headless capture.
