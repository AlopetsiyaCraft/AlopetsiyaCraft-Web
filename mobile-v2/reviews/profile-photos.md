# Profile Photos review

**Verdict: match**

Fresh install of `mobile-v2/app/build/outputs/apk/debug/app-debug.apk` (built 2026-11-03
04:17), emulator 750×1624 px @ 320 dpi (375×812 dp), logged in as `e2e_runner`. The profile
header card is absent on both the public and own tabs; content starts at 112 dp.

## Evidence

- Site: `specs/profile-photos/site.png`, `site-self.png`, `site-self-full.png`,
  `metrics.json`, `metrics-self.json`; supplemental 375×812 site capture scrolled 150 px for
  the album input (below).
- App: `reviews/evidence/profile-photos-alex-375.png`,
  `profile-photos-self-375.png`, `profile-photos-self-scroll-375.png`
- Functional states on this APK: `profile-photos-uploaded-grid-375.png`,
  `profile-photos-lightbox-375.png`
- 1:1 comparisons: `profile-photos-compare-alex-375.png`,
  `profile-photos-compare-self-375.png` — **1504×1489**. The app half removes only the 87 px
  status bar and 48 px gesture area; the site half is cropped to 1489 px from the top. No
  resizing.
- Placeholder check: `profile-photos-album-placeholder-1to1.png` — two native 388×86 px
  crops (site above, app below), no resize.

## Other user — read-only empty

- Inset: raw x 32–717, y 311–518 = **343×104 at (16,112)**, exactly the site.
- Text `У этого игрока пока нет фото.` centred; no uploader, albums panel, filter chips or
  gear tab. The only difference is font rasterisation (ink 158.5–170.5 dp vs site 160–170 dp).

## Own profile — upload, albums, empty

| Item | Site | App |
|---|---|---|
| Upload panel | (16,112) **343×551.22** | (16,112) **343×551.5** (+0.28 dp) |
| Upload head | 339×40.38 | 339×40.38; body starts 154 |
| Dropzone | 307×128 at (34,170.38) | 307×128 layout; visible dashed stroke 169.5–299.0 (stroke extends 1 dp outside each layout edge) |
| Season select | 307×44 at y 334.38 | 307×44 at y 334.5 |
| Album select | 307×44 at y 410.38 | 307×44 at y 410.5 |
| Visibility buttons | 107.67 / 191.33 × 52 at y 486.38 | same widths, 52 dp, y 486.5; `ВСЕМ` active green |
| Caption input | 307×42.84 at y 550.38 | 307×43 at y 550.5 |
| Submit | 125.94×40 at y 605.22 | 125.94×40 at y 605.25 |
| Albums panel | (16,679.22) **343×175.22** | (16,679.5) **343×175.5** (+0.28 dp) |
| New-album input / button | 193.41×42.84 / 105.59×42.84 at y 737.59 | same widths/heights at y 737.5 |
| Own empty inset | (16,870.44) **343×124** | (16,871.0) **343×124** (+0.56 dp cumulative) |

The form is one column at 375; labels, star, help text and tab bar all sit at the referenced
positions. Differences above are sub-pixel/rounding except the cumulative 0.56 dp empty-state
offset, which is not visible.

## Text clipping

- **Album-name placeholder:** the source string is `Название нового альбома`; the field is
  193.41 dp wide. Both the site and the app show only **`Название нового`** — the remaining
  word does not fit and is dropped at the word boundary. The supplemental site capture
  scrolled 150 px (the reference viewport has the fixed tab bar over the input) shows the same
  visible text. The 1:1 crop above proves this is not an app-only clipping bug.
- **Selected season:** both truncate the long option. The app shows
  `Сезон 4 — АлопецияКрафт ...`; the site shows `Сезон 4 — АлопецияКрафт (` cut by the native
  select edge. Same field width and same truncated meaning; the app’s ellipsis is accepted.
- The album hint remains 3 lines, the visibility button remains 2 lines, and no other text
  overflows its control or is clipped mid-row.

## Functional checks (current APK)

Using the real self profile:

1. Opened the system photo picker from the dropzone and selected a real PNG; preview appeared
   in the 307×128 dropzone.
2. Created album **`QA Gate`** through the album panel; chip with `✎`/`✕`, success text
   `Альбом создан`, and filter chips `ВСЕ ФОТО (0)` / `QA GATE (0)` appeared.
3. Selected **Сезон 4** and the new album, then uploaded. Success `Фото загружено!` appeared;
   chips became `ВСЕ ФОТО (1)` / `QA GATE (1)` and the real photo appeared in the grid with
   season/date metadata.
4. Tapped the card; the existing full-width photo lightbox opened with the uploaded image,
   season/share row, author, comments and composer.
5. Created/uploaded state was then removed through the photo and album APIs and the screen was
   re-checked empty; no test data remains.

The populated grid/card/lightbox have **no site reference** because both site profiles are
empty. They were checked for function and consistency with the existing gallery/lightbox, not
used as site-matching geometry evidence.

Public profile remains read-only; only the own profile has the uploader, album manager and
6th gear tab. Bottom bar is five 71 dp tabs on the public screen and 61.8 dp tabs + 44 dp gear
on self, fixed above the safe area, with **ФОТО** active.

No app or spec code was edited and nothing was committed.
