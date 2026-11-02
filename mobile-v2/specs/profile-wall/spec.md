# Profile wall — `/profile/AlexMilash/wall`

Source: `src/app/profile/[nick]/wall/page.tsx`, `WallFeed`, `WallSidebar`, `CommentTree`.
Auth-gated. Captured **2026-11-02 23:03 MSK**, 375 × 812, DPR 2, dark, viewer `e2e_runner`.

The wall is **not empty**: one post with 3 comments and 2 nested replies. The profile header
card is visible on Overview and Wall at 375 (it is hidden on Audio/Photos).

Screenshots:

| File | What |
|---|---|
| `site.png` | scrollY = 0 (header card + top of showcase; the post is below the fold) |
| `site-full.png` | full page 750 × 3270 (1634.84 CSS) |
| `site-post.png` | scrolled to the post (post fully visible above the tab bar) |
| `site-comments.png` | comments expanded, post at top of viewport |
| `site-comments-full.png` | full expanded page 750 × 3828 (1914 CSS) |
| `metrics.json` | default state metrics |
| `metrics-comments.json` | expanded comments state metrics |

---

## 1. Shared frame

- Sticky header **375 × 80** at y 0 (grass 10 + bar 70), z 50. Same logged-in header as the
  rest of the site (brand 194.64 × 26 at (16,31), bell 36 × 36 at (267,26), avatar chip
  48 × 44 at (311,22), avatar head 28 × 28 at (321,30)).
- Main: x 0, y **80**, **375 × 1554.84**, padding `32px 16px 112px`, flex column gap **20**.
- Fixed bottom tabs: x 0, y **756.41**, **375 × 55.59**, z 40, `#1b1b1b`, border-top 2 px,
  shadow `0 -2px 0 rgba(0,0,0,.4)`. Five tabs **71 × 43.59** at x 6/79/152/225/298,
  y 764.41. Active tab here is **Стена**: green background, `#0f1a08` text, 2 px black border.
  Inactive text `#a0a0a0`.
- Profile header card: identical to `profile-overview/spec.md` §2 — x 16, y **112**,
  **343 × 327.17**; banner 339 × 184; avatar 96 × 96 at (34,250) with blue 4 px ring;
  name `ALEXMILASH` 24/22.8 700 purple `#a855f7` at (34,364.59); role chip x 34 y 394
  (`АДМИНИСТРАТОР`); date chip x 155.19 (`С 22.09.2026`). No edit button (not own).
- Wall content: x 16, y **459.17**, **343 × 1063.67**, flex column, gap **24**.
  - Left column: x 16, y 459.17, **343 × 499.3**, flex column gap 24.
  - Sidebar: x 16, y **982.47**, **343 × 540.38**, flex column gap 24.

## 2. Achievements showcase

- Section: x 16, y **459.17**, **343 × 317.64**, `mc-panel`, overflow hidden.
- Head: x 18, y 461.17, **339 × 40.38**; text `ВИТРИНА ДОСТИЖЕНИЙ` (12.8/19.2 700
  uppercase, letter-spacing 1.28) + right label `последние` at 9.28/13.92 normal-case muted.
- Grid: x 18, y **501.55**, **339 × 273.27**, 1 column, gap **1** px, seams
  `rgba(0,0,0,.5)`.
- Three cards, each 339 wide, padding **12**, flex column gap 6, background `#2b2b2b`:

| Card | y | h | Content |
|---|---|---|---|
| 1 | 501.55 | **95.92** | `★ Who Needs Rockets?` / `Use a Wind Charge to launch yourself upward 8 blocks` / `02.10.2026` |
| 2 | 598.47 | **79.42** | `★ A Complete Catalogue` / `Tame all Cat variants!` / `02.10.2026` |
| 3 | 678.89 | **95.92** | `★ Blowback` / `Kill a Breeze with a deflected Breeze-shot Wind Charge` / `02.10.2026` |

- Star tile 28 × 28, 2 px black border, colour from the achievement frame (`#7dbb52`,
  `#f2c94c`, or `#a855f7`), font 14.
- Title 14/17.5 600; description 12/16.5 muted, 2-line clamp; date
  **8.96 px / 13.42 px monospace** muted at the bottom.
- The head label is `закреплено` when the user pinned featured achievements, otherwise
  `последние`. Content is dynamic.

## 3. Wall post

- Post: x 16, y **800.81**, **343 × 157.66**, `mc-panel`, padding **16**.
- Header row: x 34, y 818.81, **307 × 40**, flex gap 12.
  - Avatar 36 × 36 at (34, 820.81), black 2 px border, 32 × 32 skin, author frame (blue ring
    for AlexMilash).
  - Author `AlexMilash`: x 82, y 821.81, **93.34 × 19**, font **14 px / 20 px, 500**,
    colour `#a855f7` (user nick colour).
  - Date `23 октября`: x 82, y 842.81, **259 × 16**, font **12 px / 16 px**, `#a0a0a0`.
- Text: x 34, y 870.81, **307 × 20**, font **14 px / 20 px**, `#f4f4f4`;
  captured text is literally `AlexMilash` (user-generated).
- Footer: x 34, y 902.81, **307 × 37.66**, margin-top 12, border-top 2 px `#000`,
  padding-top 8.
- Comments toggle: x 34, y **914.42**, **172.56 × 26.05**, `mc-chip` with bubble icon and
  text `💬 КОММЕНТАРИИ (3)`: font **11.52 px / 17.28 px**, padding `2.4px 8px`, gap 5.6,
  background `#3a3a3a`, border 2 px, colour `#c4c4c4`, uppercase.
- This is **not the viewer’s wall**, so there is no post composer, no delete button, and no
  photo picker. Viewing own wall would add a 4 px-padded `mc-panel` composer above the feed
  (not captured).

### 3.1 Comments expanded (`site-comments.png`)

- Tapping the comments chip loads `GET /api/wall/<id>/comments` and expands the post:
  height **436.5** (was 157.66).
- Comments block: x 34, y **952.47**, **307 × 266.84** (inside the post footer).
- Root comment: **307 × 62** at (34, 952.47); avatar 32 × 32 at x 34; content x 76,
  width 265.
  - Author `testik123` 14/20 500, `#f4f4f4`; text `test` 14/20; meta
    `вчера в 4:31` + `Ответить` 12/16 muted. Like control hidden because count is 0
    (opacity 0 until hover).
- Replies: indented by **36 px** (`ml-9`) plus 6 px padding-left; 2 replies
  `tsest` and `testse`, flat at the same level with `→ @testik123`.
- Input row: x 34, y **1176.47**, height **42.84**:
  - text input **173.06 × 42.84**, `mc-input` (16 px on mobile, padding 8/11.2,
    placeholder `Написать комментарий…`);
  - `ОТПРАВИТЬ` button **125.94 × 42.84** at x **215.06**, `mc-btn-primary`, padding
    `8px 15.2px`, font 14/20 600, uppercase.
- When the list is loading the site briefly shows `Комментариев пока нет`; this is not an empty
  state for this post. Wait for real rows. The captured data has 3 comments; no comment was
  created by the harness.
- Page height with comments expanded: **1914** (vs 1634.84 collapsed).

## 4. Sidebar previews

Sidebar x 16, y 982.47, width 343, gap 24. Preview blocks hide when the user has no content;
both are present here.

### 4.1 Audio preview

- Panel: x 16, y **982.47**, **343 × 389.19**, `mc-panel`.
- Head: x 18, y 984.47, **339 × 41.19**; title `АУДИО 7` (14/20 600, count `7` muted 14/20),
  right link `ВСЕ` 12/16 green `#7dbb52`, href to the music tab.
- Body: x 18, y 1025.66, **339 × 344**, padding 12.
- 5 track rows, **315 × 64**, at y **1037.66, 1101.66, 1165.66, 1229.66, 1293.66**;
  padding `8px 4px`, flex gap 12.
  - Cover 44 × 44 (2 px black border, 40 × 40 image).
  - Title 14/20 500, artist `Без исполнителя` 12/16 muted.
  - Tapping plays through the global player (same limitation as `profile-music`).

### 4.2 Friends preview

- Panel x 16, y **1395.66**, **343 × 127.19**.
- Head 339 × 41.19: `ДРУЗЬЯ 1`, link `ВСЕ` to the friends tab.
- Body x 18, y 1438.84, **339 × 82**, 3-column grid, gap-x 8.
  One friend `testik123`: avatar 36 × 36 at (61.83, 1450.84) + name 12/16 muted below;
  link width 99.66 × 58.

## 5. Exact visible text (captured)

```
АЛОПЕЦИЯКРАФТ
ALEXMILASH
АДМИНИСТРАТОР
С 22.09.2026
ВИТРИНА ДОСТИЖЕНИЙ
последние
Who Needs Rockets?
Use a Wind Charge to launch yourself upward 8 blocks
02.10.2026
A Complete Catalogue
Tame all Cat variants!
02.10.2026
Blowback
Kill a Breeze with a deflected Breeze-shot Wind Charge
02.10.2026
AlexMilash
23 октября
AlexMilash
💬 КОММЕНТАРИИ (3)
testik123
test
вчера в 4:31
Ответить
testik123 → @testik123
tsest
вчера в 4:31
Ответить
testik123 → @testik123
testse
вчера в 4:31
Ответить
Написать комментарий…
ОТПРАВИТЬ
АУДИО 7
ВСЕ
Pixel-Peeker-Polka-faster(chosic.com)
Без исполнителя
…
ДРУЗЬЯ 1
ВСЕ
testik123
```

All user content (post text, comments, names, dates, achievements) is dynamic; do not compare
it literally.

## 6. Dynamic values

- showcased achievements and whether they are pinned (`закреплено`/`последние`);
- post text/date, number of posts, comment count and comment rows/replies/likes;
- audio preview tracks/artists, audio total, friend preview and total;
- profile header customisation and role/date;
- “вчера”/dates are relative to the current day;
- comments load asynchronously; collapsed post height and expanded page height depend on the
  comment count.

Static: header card geometry, showcase panel/head/grid metrics, post panel metrics, sidebar
panel metrics, tab-bar geometry, labels.

## 7. Fixed / safe area / interaction

- Sticky site header z 50; fixed bottom tab bar z 40. The wall content scrolls behind the tab
  bar; main has 112 px bottom padding.
- `site.png` is the true screen entry (scroll 0). `site-post.png` / `site-comments.png` are
  scrolled states for reviewing the feed; the fixed header and tab bar remain visible.
- Comments are loaded on demand; expanding twice toggles them closed. The user can write a
  comment and reply; not captured because the harness only read.
- On Android add status-bar inset above the header and navigation-bar inset below the tab bar,
  and keep the comments input above the IME.

## 8. Data limitation

- The demo DB has exactly one post (3 comments, 2 replies) on this wall. There is no long feed
  or image post to use as a reference; the layout above is the complete real state.
- No comment/photo creation was performed. User text is third-party content.
