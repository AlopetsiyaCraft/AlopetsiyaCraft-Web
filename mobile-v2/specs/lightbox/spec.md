# Lightbox — opened gallery photo (1 / 7)

Source: `src/components/PhotoLightbox.tsx`, `src/components/CommentTree.tsx`.
Opened from `/gallery` by tapping the first card; the underlying gallery remains mounted and
dimmed. Captured **2026-11-02 23:02 MSK**, 375 × 812, DPR 2, dark, logged in as `e2e_runner`.

The captured photo is the richest real sample in the demo DB: **27 comments**, multiple nested
replies and comments with 1–2 likes. No comments or likes were created or changed by the
harness.

Screenshots:

| File | What |
|---|---|
| `site.png` | open lightbox, default state, scrollY = 0 |
| `site-full.png` | full underlying gallery page 750 × 3606; the fixed lightbox is in the first 812 px |
| `site-comments-scrolled.png` | comment list scrolled to the bottom (scrollTop 1475) |
| `site-reply.png` | “Ответить” selected: reply banner + changed composer label |
| `site-composer.png` | mobile “Новый комментарий” dialog (reply mode, empty, not submitted) |
| `metrics.json` | open-state rects/styles/text |
| `metrics-comments-scrolled.json` | same layout + `commentScroll {scrollTop,scrollHeight,clientHeight}` |
| `metrics-reply.json` | reply state (banner, button, shortened list) |
| `metrics-composer.json` | composer dialog |

---

## 1. Root layer

- Overlay root: `position: fixed; inset: 0; z-index: 70; background: rgba(0,0,0,.7)`;
  `display:flex; align-items:stretch; justify-content:center; overflow:hidden`.
- Inner panel: x 0, y 0, **375 × 812**, `mc-panel` (`#2b2b2b`, 2 px black border, inset
  highlight/shadow, 4 px offset shadow), flex column. On mobile it fills the whole viewport.
- The page behind is the gallery, dimmed by the 70 % black overlay; it does not scroll while the
  lightbox is open? The site does not lock body scroll, but the fixed overlay covers it. The
  captured document scroll is 0.
- Clicking the root (outside the panel) closes the lightbox; the panel stops propagation.
  `←`/`→` change photo; `Esc` closes (desktop keyboard).

## 2. Photo area (mobile)

The panel is a vertical stack: photo + 56 px bar, then the comment panel.

| Block | x | y | w | h |
|---|---|---|---|---|
| Photo column | 2 | 2 | 371 | **264.69** |
| Photo viewport | 2 | 2 | 371 | **208.69** |
| Image | 2 | 2 | 371 | 208.69 |
| Bottom bar | 2 | **210.69** | 371 | **56** |
| Comments panel | 2 | **266.69** | 371 | **543.31** |

- Image: `object-fit: contain`, `max-height: 55dvh` (**446.6** px) and `max-width: 100%`.
  The captured photo is 16:9, so at 371 px wide it renders **371 × 208.69**. Portrait or
  taller photos grow up to 446.6 high and reduce the comments panel height by the same amount;
  the layout is dynamic by aspect ratio.
- The image area background is `#000`.
- Close button: **36 × 36** at x **329**, y **10**, `mc-btn`, padding 0, icon 20 × 20,
  `aria-label="Закрыть"`, z 10.
- Previous / next: **44 × 44**, `mc-panel-flat`, at x **14** and x **317**, y **84.34**
  (vertically centred in the 208.69 photo: 2 + 208.69/2 − 22). Icons 28 × 28 white;
  opacity .9. They wrap around at the ends.
- Counter: **68 × 28** at x **153.5**, y **174.69** (bottom 8), padding `4px 12px`,
  background `rgba(0,0,0,.7)`, border 2 px `#000`, font **12 px / 16 px**, white,
  text `1 / 7`, no pointer events.

### 2.1 Photo bottom bar

- x 2, y **210.69**, **371 × 56**, background `#2b2b2b`, border-top 2 px `#000`,
  padding `0 20px`, flex space-between, gap 12.
- Season link: x 22, y 229.69, **65.34 × 19**, text `Сезон 3`, font **14 px / 20 px**,
  colour `#c4c4c4`, `href="/gallery?season=3"`; hover `#5d9c3c`.
- Share button: x **192.89**, y **219.69**, **160.11 × 40**, `mc-btn`, padding `8px 15.2px`,
  gap 8, font **14 px / 20 px, 600, letter-spacing 0.84 px, uppercase**, text `ПОДЕЛИТЬСЯ`,
  share icon 16 × 16, 3 px offset shadow.
  On tap it copies `<origin>/gallery?photo=<id>` and the label becomes `ССЫЛКА СКОПИРОВАНА`
  for 2 s; failure shows `Не удалось скопировать ссылку` (not captured).

## 3. Information / comments panel

- x 2, y **266.69**, **371 × 543.31**, flex column; background `#2b2b2b`;
  border-top 2 px `#000` (no side borders on mobile).
- Meta block: x 2, y **268.69**, **371 × 74**, padding `16px 20px`, border-bottom 2 px `#000`.
  - Author link `testik123`: x 22, y 285.69, **96 × 22**, font **16 px / 24 px, 600**,
    colour `#5d9c3c`.
  - Season line `Сезон 3`: x 22, y 308.69, **331 × 16**, font **12 px / 16 px**, `#a0a0a0`.
- Comments wrapper: x 2, y **342.69**, **371 × 467.31**; inside it the border-t container and
  the input bar.
- Title `Комментарии (27)`: x 2, y **344.69**, **371 × 32**, padding `12px 20px 0`,
  margin-bottom 8, font **14 px / 20 px, 600, letter-spacing 0.28 px**, `#f4f4f4`.
- Comment list: x 2, y **384.69**, **371 × 367.31**, padding `8px 20px`, overflow-y auto,
  scrollbar hidden (`.no-scrollbar`). Content height **1842**; the site does **not** auto-scroll
  comments, so the primary capture shows the top of the list. `site-comments-scrolled.png` is
  after scrolling to the bottom (`scrollTop = 1475 = 1842 − 367`).
- Composer bar: x 2, y **752**, **371 × 58**, border-top 2 px `#000`, padding `8px 20px`,
  background `#2b2b2b`; bottom-safe-area padding is applied by the site
  (`calc(.5rem + max(env(safe-area-inset-bottom), var(--tg-safe-bottom)))`).
- Composer trigger: x 22, y 762, **331 × 40**, `mc-input` look (background `#1b1b1b`,
  border 2 px `#000`, inset shadows, padding `8px 11.2px`), font **14 px / 20 px**,
  colour `#a0a0a0`, text `Написать комментарий…`, left aligned, full width.

### 3.1 Comment rows

- Root row: **331 × 62** at x 22, y 392.69; flex, gap 10.
  - Avatar 32 × 32 at x 22; 2 px black frame, 28 × 28 skin face; frame ring uses the author's
    profile frame (max 2 px here).
  - Content column x 64, width 289.
  - Author 14 px / 20 px, weight 500, `#f4f4f4` (or the author’s nick colour).
  - Reply marker `→ @nickname` 12 px / 16 px, `#a0a0a0` (only on replies).
  - Text 14 px / 20 px, `#f4f4f4`, wraps, `white-space: pre-wrap`.
  - Meta line 12 px / 16 px, `#a0a0a0`: date (`23 сент в 2:31`), `Ответить` (12/16 muted,
    turns green when selected), and the heart on the far right.
- Replies: first reply wrapper x **58**, width **295**, padding-left 6, height 62; the inner row
  is x **64**, width 289, avatar at x 64, and the content column starts at x **106**,
  width **247**. All replies sit in one flat level under the root, prefixed with
  `→ @nick` (replies to replies do not deepen further). Vertical gap between comments **12**.
- Like control: 16 × 16 outline heart + optional 12 px count, colour `#a0a0a0`.
  `likedByMe` → colour `#d64545`, heart `fill=currentColor`, title `Убрать оценку`; otherwise
  outline and title `Оценить`. Comments with count > 0 keep the heart visible; zero-count hearts
  are opacity 0 until hover (web-only hover behavior).
- Hovering a counted heart opens the “Оценили: N” tooltip with up to five mini heads
  (24 × 24 panel, absolute above the heart); mobile has no hover, so this is optional.
- In the captured data, no comment is liked by `e2e_runner` (`likedByMe=false` for all).
  Comments with 1 and 2 likes show outline hearts + counts. The filled red state is defined by
  the source above but is **not present in the reference screenshot** — do not invent a
  filled-heart sample. This is a data limitation, not a UI difference.

### 3.2 Reply state (`site-reply.png`)

- Tapping `Ответить` under the root comment:
  - a reply banner appears above the composer: **331 × 40** at x 22, y **700**,
    `mc-inset`, padding `6px 12px`, flex gap 8, font **12 px / 16 px**, `#c4c4c4`;
    24 × 24 avatar; text `Ответ @AlexMilash: «еуые»`; a small `✕` cancel at the right.
  - the comment list shrinks from 367.31 to **303.31** (same y 384.69); the composer bar stays
    at y 752.
  - the composer trigger becomes **331 × 40** with text `Ответить AlexMilash…`.
  - the tapped `Ответить` label has both muted and green classes in the DOM; computed colour
    stays `#a0a0a0` (class-order collision). The banner and composer label are the reliable
    state signal. Do not rely on a green reply label.
- `✕` cancels the reply; the banner disappears and the button returns to
  `Написать комментарий…`.

### 3.3 Mobile composer (`site-composer.png`)

- Fixed overlay `role="dialog" aria-modal="true" aria-label="Новый комментарий"`,
  `z-index: 90`, inset 0.
- Backdrop `rgba(0,0,0,.85)`; tapping it closes the dialog.
- Panel at top: x 0, y 0, **375 × 224.19**, `#1b1b1b`, border-bottom 2 px `#000`,
  `box-shadow: 0 4px 0 rgba(0,0,0,.5)`, top padding `max(env(safe-area-inset-top), var(--tg-safe-top))`.
- Head: **375 × 53.19**, `mc-head`; title `ОТВЕТ ALEXMILASH` (reply mode) at x 14.39,
  y 16, 261.94 × 19.19, 12.8/19.2 700 uppercase; counter `0/500` at x 285.92, y 18.16,
  9.92 px / 14.88 px muted; close 32 × 32 at the far right, `aria-label="Закрыть"`.
- Body padding 12. Textarea: x 12, y 65.19, **351 × 92**, rows 3, `mc-input` look, font
  **16 px / 24 px** (mobile override; the source class is text-sm), placeholder
  `Ответить AlexMilash…`, resize-none.
- Buttons row at y **170.19**, height 40, right-aligned, gap 8:
  `ОТМЕНА` 95.42 × 40 (secondary), `ОТПРАВИТЬ` 125.94 × 40 (primary, disabled while empty).
- The dialog is only for mobile; desktop uses the inline form at the bottom of the panel.

## 4. Exact visible text — open state (static labels)

```
1 / 7
Сезон 3
ПОДЕЛИТЬСЯ
testik123
Сезон 3
Комментарии (27)
Написать комментарий…
```

Comment user content is dynamic. The first captured root/replies are:

```
AlexMilash
еуые
23 сент в 2:31
Ответить

testik123 → @AlexMilash
fsdf
23 сент в 2:43
Ответить

testik123 → @testik123
esfs
23 сент в 2:43
Ответить
```

Do not use the remaining user-generated text as a fixture; it includes arbitrary and sensitive
third-party content.

## 5. Dynamic values

- selected photo, its aspect ratio/height, URL, author, season and album;
- `index / total` counter (1 / 7 here);
- comment count and every comment row/reply/date/like count/liker;
- share state (`ССЫЛКА СКОПИРОВАНА` for 2 s);
- composer state (reply target, character count, disabled buttons);
- presence of the `Фотографии`/`Сезон N` season link.
- The comments list scroll position is not preserved in the primary capture; use
  `site-comments-scrolled.png` for the bottom.

## 6. Fixed / safe area

- Root fixed inset 0 z **70**; composer dialog z **90**; both cover the system bars on the web.
- The comment composer bar applies `env(safe-area-inset-bottom)`; the dialog applies
  `env(safe-area-inset-top)`.
- On Android: draw the dark backdrop behind the status/navigation bars, apply the status-bar
  inset to the dialog head and the navigation-bar inset to the bottom composer/comment area, and
  keep the photo/comment panel inside the safe area. Do not let the close button or send button
  sit under a cutout/gesture bar.
- The underlying page must not receive taps while the lightbox is open.

## 7. Accessibility

- Close and arrow buttons have `aria-label`s (`Закрыть`, `Предыдущее фото`, `Следующее фото`).
- Counter is text, not an input; share button has `title="Скопировать ссылку на фото"`.
- Comments are read in DOM order; reply indentation is visual, not a nested list element.
- Like control is clickable but not a button on the site (span with click handler); Android
  should use a proper toggle button with state.
- Composer dialog is `role=dialog aria-modal=true`; focus the textarea on open.
