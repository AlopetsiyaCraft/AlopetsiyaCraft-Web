# Profile wall — app vs site

Reference: `specs/profile-wall/spec.md`, `site.png`, `site-post.png`, `site-comments.png`.
App build: debug APK, emulator 750×1624 px @ 320 dpi (375×812 dp), logged in as `e2e_runner`
against `http://10.0.2.2:3001`.

## Evidence

| File | What |
|---|---|
| `app.png` | `/profile/AlexMilash/wall`, scroll 0 (header + top of showcase). |
| `app-post.png` | post scrolled under the sticky header; comments collapsed. |
| `app-comments.png` | comments expanded, replies and composer row. |
| `app-empty.png` | `/profile/e2e_runner/wall` at scroll 0: own composer + empty inset. |
| `app-composer.png` | own-wall keyboard state; composer fully visible above the IME. |
| `compare.png`, `compare-post.png`, `compare-comments.png`, `compare-empty.png` | side-by-sides. |

**Comparison method:** true 1:1 crops, no resize. The app is cropped only by the Android
status bar (87 px) and gesture area (48 px); the site is cropped to the same **1489 px** height
from its top. Each half is 750 × 1489 and every comparison is **1504 × 1489**. Because only
system insets are removed, the app half still includes the fixed 55.59 dp tab bar at its
bottom; the web reference has no Android bar to crop. The full `app*.png` images are
750 × 1624 and still show the system bars and the fixed tab bar.

The site has no shipped empty-wall reference. `compare-empty.png` uses a one-off capture of
`/profile/e2e_runner/wall` made with the existing harness at 375×812/auth; it was not written
into `specs/`.

## Header and entry geometry

| Element | Site | App (measured) |
|---|---|---|
| Profile card | 343 × 327.17 at (16, 112) | **343 × 327.17**; top raw 311, bottom border raw 962–965 px |
| Header action | none | **none** (no friend/request buttons) |
| Wall content start | y 459.17 | showcase top raw 1006 px = content **459.5 dp** (0.3 dp pixel rounding) |
| Main gap | 20 dp | 20 dp |

The non-self header now has no extra action block. The friends/request UI belongs to the
Friends tab, not the profile header. Self profile still has the edit button only.

## Wall measurements

| Region | Site | App |
|---|---|---|
| Wall content x / width | 16 / 343 | 16 / 343 |
| Showcase | 343 × 317.64 | 317.64 (head 40.38 + 3 cards + 1 dp seams) |
| Post collapsed | 343 × 157.66 | 343 × **157.5** measured (157.65 computed) |
| Post expanded | 343 × 436.5 | 343 × **436.25** measured (436.49 computed) |
| Sidebar audio | 343 × 389.19 | 389.19 (head 41.19, body 344) |
| Sidebar friends | 343 × 127.19 | 127.19 (head 41.19, body 82) |
| Gaps | 24 between sections, 16 between composer/posts, 24 inside sidebar | same |
| Tab bar | 55.59 + safe inset | same; active “Стена” green |

`app-post.png` aligned the post at content **y ≈ 100.5 dp** (site reference 96 dp, a 4.5 dp
scroll-alignment difference), so the post/audio rows line up within a few pixels. The card
top occurs at raw 288 px; its chip sits at raw 521 px. The card geometry itself is the reference
157.66 dp collapsed / 436.5 dp expanded.

## Showcase and previews — no placeholders

- The showcase uses the target's first 3 `featuredAchievements` with raw DB titles, matching
  the site Wall: **Who Needs Rockets?**, **A Complete Catalogue**, **Blowback**, with the
  English descriptions and `02.10.2026`. The Overview deliberately localizes the same target
  set to Russian, matching the site Overview.
- The friends sidebar uses real `friendsPreview` data from the profile endpoint: Alex shows
  **testik123** with head and link. There is no “Список друзей недоступен” row.
- The audio sidebar uses real `audioPreview` data: 5 tracks with covers, “Без исполнителя”,
  matching the site panel. No separate `/api/audio` call is needed.
- `photosPreview` is empty for Alex, so the photo preview panel is legitimately hidden.
- The wall no longer contains placeholder friend rows or a guessed timestamp anywhere.

## QA fixes

- **Shared header avatar:** the 96 × 96 square (frame outer 104 × 104) is now placed by a
  custom overlay layout, so both the populated Alex header and the self “Нет скина” tile are
  full height; the card heights remain 327.17 / 369.97 and the empty-wall header no longer has
  the 48 dp blank strip.
- **Post height:** the footer now uses the site's effective 9.6 dp pre-chip spacing and the
  comment list→input gap is 14 dp. Measured collapsed **157.5 dp** (site 157.66) and expanded
  **436.25 dp** (site 436.5); before the fix they were 156.0 / 432.5.
- **Comments chip:** fixed width **172.56 dp**, height **26.05 dp**, and the `💬` emoji instead
  of the 14 dp outline vector. Measured border x68–413 px (172.5 dp), matching the site.

## Post and comments geometry

- Post panel: 2 dp border + 16 dp padding; header 40 dp with 36 dp head (2 dp frame ring),
  author 14/20 500 in the profile nick colour, date 12/16 muted.
- Text 14/20, footer 12 dp top margin + 2 dp black rule + 8 dp top padding.
- Comments chip: **172.56 × 26.05 dp**, `#3a3a3a` + 2 dp border, **`💬` emoji** plus
  11.52/17.28 uppercase text and the count. The previous 14 dp outline vector was removed; the
  measured outer border is raw x68–413 px (172.5 dp).
- Comments: root 62 dp, replies indented 42 dp, 12 dp gaps, 32 dp framed avatar, 14/20 text,
  12/16 date/“Ответить”, heart only when `likeCount > 0` (site mobile hides zero-count hearts).
- Reply opens the top composer with “Ответ @nick” and the quoted first 40 chars.
- Composer row: 42.84 dp high; 173.06 dp inset trigger + 125.94 dp `ОТПРАВИТЬ` (8 dp gap).
  The site truncates the placeholder at this width; the app's 14/20 placeholder truncates in
  the same way. The send button is drawn in the site's disabled style while the field is empty,
  but the app opens the mobile composer when either the field or the button is tapped.
- Expanded post height is ~434–436 dp depending on the comment lines; screenshot dates are
  dynamic (`1 нояб` here vs `вчера` in the reference captured on Nov 2).
- Demo comments have 0 likes, so no heart is visible in `app-comments.png`. Like toggling was
  verified separately with a temporary 1-like fixture, then the fixture was removed.

## Composer and keyboard

- Own wall composer: `mc-panel` with 16 dp padding, 80 dp inset textarea, `0/6` counter and
  32 dp `ОПУБЛИКОВАТЬ` button. Photo picker appears only when `/api/photos?userId=` returns own
  photos (the demo account has none).
- Focusing the textarea scrolls the wall to the composer after the IME settles (900 ms). The
  textarea and publish button are fully above the keyboard (`app-composer.png`); the fixed tab
  bar is behind the IME and reappears when it closes.
- Publishing was verified with `POST /api/wall` (text `probe_post` appeared at the top of the
  feed); the test row was removed from the dev DB afterwards. Empty text/photo is rejected with
  the site's message.

## Safe area and scrolling

- Sticky site header at the top of the safe area; fixed 55.59 dp tab bar above the navigation
  inset; LazyColumn bottom padding 112 dp + navigation inset. Tabs only exist on profile
  routes.
- The wall is a single LazyColumn; posts and comments use stable IDs, Coil caches cover
  thumbnails (44 dp cover requests) and post/photo images. The showcase uses a 1 dp seam grid.
- The comments/photo lightbox opens on top of the wall; the existing safe-area lightbox is
  reused.

## Data mapping

- `GET /api/wall?userId={id}` for posts/attachments/comment counts.
- `GET/POST /api/wall/[id]/comments`; `POST /api/wall/[id]/comments/[commentId]/like`.
- `POST /api/wall` for own text + own photo IDs (max 6).
- Profile payload: `featuredAchievements` (raw), `friendsPreview`, `audioPreview` and
  `photosPreview` are used directly; `statsUpdatedAt` drives the Overview footer. The latest
  achievements endpoint is kept only for the Overview's Russian localization lookup.
- `friendsPreview` provides the friend panel for all profiles, not only self.

## Known limitations / data gaps

- The demo has exactly one post and no photos, so multi-post pagination, photo attachments,
  delete-post and the photo preview block were not exercised. Delete-post is not in the brief
  and is not implemented.
- Comments are one-level flattened replies (site behavior); no edit/delete.
- Zero-count comment likes are hidden, matching the site at 375; only comments with a like can
  be toggled. The “Оценили” hover tooltip is web-only.
- Dates are relative and will differ from the capture (`1 нояб` vs `вчера`).
- The empty-wall reference was captured on demand; `compare-empty.png` still uses the same
  system-bar-only 1:1 crop convention.

## Interactions verified

- Wall route and tab navigation from Overview; switching tabs changes the active tile.
- Header card is 343 × 327.17 with no friend action; wall content starts at 459.17 dp.
- Friends sidebar shows real `testik123` from `friendsPreview`; audio sidebar shows the 5
  `audioPreview` tracks; no placeholder rows.
- Showcase shows the target’s raw featured achievements, matching the site titles.
- Comments expand/collapse, count updates via `commentCount`/loaded list.
- Reply composer opens with the reply banner and correct title/placeholder; sending a reply
  appends it, increments the count and keeps the one-level thread.
- Comment like toggle (temporary fixture, then removed); heart state/count updates.
- Own wall publish (`probe_post`), error state for empty submission, keyboard-safe composer.
- Guest/404 states on the profile route; Home player and drawer navigation.
