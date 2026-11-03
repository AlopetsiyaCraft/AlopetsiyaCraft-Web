# Profile overview — app vs site

Reference: `specs/profile-overview/spec.md`, `site.png` (AlexMilash), `site-self.png`
(e2e_runner). App build: debug APK, emulator 750×1624 px @ 320 dpi (375×812 dp), logged in as
`e2e_runner` against `http://10.0.2.2:3001`.

## Evidence

| File | What |
|---|---|
| `app.png` | AlexMilash, scroll 0. No header action (the site has none for other profiles). |
| `app-self.png` | e2e_runner, scroll 0, own edit button and gear tab. |
| `app-audio.png` | scrolled state showing the rebuilt 44 dp audio rows. |
| `app-friends.png` | scrolled state showing the 64 dp body / 108.38 dp outer friend grid. |
| `compare.png` | site vs app, AlexMilash. |
| `compare-self.png` | site vs app, e2e_runner. |

The app screenshots include the Android status bar (87 px) and the gesture area (48 px).
The comparisons are **true 1:1 crops**: the app is cropped only by the 87 px status bar and
48 px gesture area, the site is cropped to the same 1489 px height from its top, and neither
side is resized. Every comparison is **1504 × 1489** (two 750 × 1489 halves). Because only
system insets are removed, the app half still contains the fixed 55.59 dp tab bar at its
bottom; the web half has no Android system bar to crop. Content above the tab bar stays at the
same pixel scale and aligns row-for-row.

## Result

Both variants now match the reference header geometry:

| Element | Site | App (measured) |
|---|---|---|
| Alex card | 343 × 327.17 at (16, 112) | 343 × 327.17; bottom border raw 962–965 px = content 439.0 dp |
| Alex content grid start | y 459.17 | raw 1006 px = content 459.5 dp (0.3 dp pixel rounding) |
| Self card | 343 × 369.97 at (16, 112) | 343 × 369.97; bottom raw 1048–1051 = content 482.0 dp |
| Self edit button | 195.91 × 32 at y 427.97 | 32 high at y ~428 (text top raw 960 = content 436.5 + button padding) |
| Self grid start | y 501.97 | raw 1092 = content 502.5 dp (0.5 dp pixel rounding) |
| Banner | 339 × 184 at (18, 114) | same |
| Avatar | 96 × 96 at (34, 250) | 96 × 96; frame outer 104 × 104 at (30, 246)–(134, 350); head bottom y346 |
| Name row | y 362, 22.8 high (28 with badge) | forced to 22.8 / 28 dp; no extra line-box growth |
| Role/date chips | 23.17 high; y 394 Alex / 388.8 self | same |

**There are no friend/request buttons in the header.** Friend actions are deferred to the
Friends tab. The previous +48 dp action row has been removed.

## QA fixes

- **Avatar:** the avatar is no longer constrained by the 48 dp overlap reservation. A custom
  layout measures the full 96 × 96 head, places it at content (34, 250), and consumes only the
  lower 48 dp of layout space. The blue frame outer is **104 × 104** at raw x60–267 / y579–786
  (content (30,246)–(134,350)); the head bottom is content **346** and the name row stays at
  **362**, leaving the site's 16 dp gap rather than a blank 48 dp strip. The self no-skin tile
  is **96 × 96**; card heights remain **327.17 / 369.97**.
- **Audio:** rows are **52 dp** high with **44 × 44** covers (40 dp image inside the 2 dp
  border), title **14/20** and artist **12/16**. Five rows + four 2 dp dividers + 24 dp body
  padding keep the panel at **336.38 dp**.
- **Friends:** the block is a **3-column grid** of compact tiles: **36 × 36** head with the
  **12/16** name centred below, 4 dp gap, 56 dp tile. With **4 dp** vertical body padding the
  body is **64 dp** and the outer block is **108.38 dp** by construction; after the final
  rebuild the panel measures **216.5 raw px = 108.25 dp** at 2× (0.13 dp pixel rounding). This
  replaces the earlier 126.5 dp / 12 dp-padding build. The three columns are 99.67 dp wide with
  8 dp gaps; self's “Друзей пока нет.” state keeps its **112.38 dp** outer block.

## Blocks

`profile.layout` order and `visible` are honoured. At 375 dp the site grid is `grid-cols-1`
(all `lg:col-span-*` collapse), so every visible block is **343 dp** wide with a **16 dp**
gap; hidden blocks reserve no space. The block heights remain the reference heights:

| Block | Height |
|---|---|
| Форма игрока | 344.88 |
| Достижения | 374.5 |
| Аудио | 336.38 |
| Статистика | 346.31 (Alex; self 325.1 without footer) |
| Фото | 112.38 |
| Топы сервера | 306.38 |
| Сезон | 144.38 |
| Друзья | 108.38 (one row: 4 + 56 + 4 body) |

The stats footer is now the real `statsUpdatedAt` and reads exactly
**“обновлено 10.10.2026, 05:06:09”** (same `dd.MM.yyyy, HH:mm:ss` formatting as the site).
It is omitted when `statsUpdatedAt` is null (self), not guessed. The footer text and the
footer row were verified in `app.png`’s lower state and via the accessibility tree.

## New profile payload fields — all wired

- `friendsPreview` → Overview friends rows (real `testik123` for Alex, head/nick/link) and the
  Wall sidebar. No placeholder friend row is rendered anywhere; a count with an unexpectedly
  empty preview hides the preview instead of inventing a row.
- `photosPreview` → Overview photo grid. Alex has no photos, so the legitimate site empty state
  “Фото пока нет.” is shown.
- `audioPreview` → first 5 rows of the Overview audio block and the Wall sidebar audio panel.
- `statsUpdatedAt` → real stats footer as above.
- `featuredAchievements` → the target's pinned/latest 6 achievements (not the global feed).
  The payload has raw DB titles, so the app keeps `/api/achievements/latest?limit=100` only as
  an id-keyed Russian localization lookup; the target set/order comes from `featuredAchievements`.
  Alex shows “Верхом на ветре”, “Полный котолог”, etc., matching the site Overview. The Wall
  showcase deliberately uses the raw titles (Who Needs Rockets? / A Complete Catalogue /
  Blowback), matching the site Wall.
- `topRanks` → real categories/values/ranks from the profile endpoint, rendered with the
  category labels/format from `/api/mobile/stats`.

No “Список друзей недоступен” and no “обновлено недавно” strings remain in the app source.

## Header details

- Cover: `profileBgUrl` cover image, otherwise preset/hex gradient or the cached starfield
  with a top-weighted scrim matching Chrome's compositing.
- Frame: 4 dp ring + 4,4 hard shadow; no-skin tile `#1b1b1b` with 3,3 shadow and “Нет скина”.
- Nick: uppercase 24/22.8, 0.96 tracking, custom colour, 3,3 shadow.
- Previous names: 28 × 28 ID-card badge, dropdown listing all previous names.
- Role/date/online chips and social chips (none on the captured profiles).
- Self edit button: 32 dp high, primary green, pencil icon; opens the settings placeholder.
- Non-self profiles have no action area.

## Safe area / navigation

- Bottom bar: 2 dp top border + 55.59 dp row + navigation-bar inset. Tabs 71 × 43.59 dp
  (61.8 + 44 dp gear when self); active tile `#5d9c3c` with black border.
- The list has 112 dp + navigation inset bottom padding and scrolls under the fixed bar.
- Profile card is hidden on the temporary Audio/Photos/Friends tab placeholders, matching
  `ProfileHeaderGate`.

## Known limitations

- The demo has no profile photos; the photo block/grid is implemented but the captured Alex
  state is the legitimate empty state.
- Social chips and the previous-names dropdown are implemented but not shown in the captures
  (no socials on the demo profiles; the dropdown is hidden until tapped).
- The 375 dp layout is single-column; per-block `half`/`third` widths are retained for a future
  wide layout.
- The new payload supplies raw achievement titles; the app uses the latest-achievements endpoint
  only to restore the Russian copy for matching ids. If an older achievement is outside that
  feed, its raw title is shown instead.
- A count with an empty friends preview is hidden rather than filled with a fake row; this
  should not occur with the current endpoint.

## Interactions verified

- `profile/AlexMilash` and `profile/e2e_runner` load the new payload fields.
- Friends block shows the real `testik123`; stats footer shows the real timestamp; top ranks
  match the API; achievements are target featured items.
- Tabs navigate; self edit/gear placeholders; Home player row and drawer “Мой профиль”.
- Guest invitation (401) and not-found (404) states.
- No header friend buttons remain.
