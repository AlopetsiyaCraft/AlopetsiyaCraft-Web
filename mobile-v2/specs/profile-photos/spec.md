# Profile photos — `/profile/AlexMilash/foto` and `/profile/e2e_runner/foto`

Source: `src/app/profile/[nick]/foto/page.tsx` → `PhotoTab` + `PhotoUploader`.
Auth-gated. Captured **2026-11-02 23:04 MSK**, 375 × 812, DPR 2, dark, viewer `e2e_runner`.

Both profiles have **zero photos**, so there is no populated photo grid/album reference. Two
distinct states are captured:

1. **Other user** (`AlexMilash`): empty state only; no uploader, no album manager.
2. **Own profile** (`e2e_runner`): upload panel + album panel + empty state, plus a 6th
   “settings gear” tab in the bottom bar.

Screenshots:

| File | What |
|---|---|
| `site.png` | AlexMilash, viewport (empty) |
| `site-full.png` | AlexMilash full page — identical 750 × 1624 (exactly 812 CSS) |
| `site-self.png` | e2e_runner, viewport (upload form) |
| `site-self-full.png` | e2e_runner full page 750 × 2212 (1106.44 CSS) |
| `metrics.json` | AlexMilash metrics |
| `metrics-self.json` | e2e_runner metrics |

---

## 1. Shared frame — no profile header at 375

- Sticky site header **375 × 80** at y 0, z 50 (logged-in variant).
- Profile header card is `display:none` on this tab below 1024; the content starts directly at
  y 112.
- Main/content x 16, y **112**, width 343; flex column, gap **16**.
- Fixed bottom tabs: x 0, y **756.41**, **375 × 55.59**, z 40, `#1b1b1b`, border-top 2 px,
  shadow `0 -2px 0 rgba(0,0,0,.4)`.
  - Public profile: 5 tabs **71 × 43.59** at x 6/79/152/225/298; **Фото** active at x 225
    (green `#5d9c3c`, text `#0f1a08`).
  - Own profile: 6 items, five tabs **61.8** wide at x 6/69.8/133.61/197.41/261.2 + gear
    **44 × 43.59** at x **325**; **Фото** active at x 197.41.
  - Inactive labels `#a0a0a0`; icons 17.59 × 17.59; labels 8/12 700 uppercase.
- Desktop tab row is `display:none`.

## 2. Other user — empty state (primary)

- Page exactly **812** tall; no scroll.
- Content wrapper: x 16, y 112, **343 × 104**.
- Empty inset: x 16, y **112**, **343 × 104**, `mc-inset`:
  background `#1b1b1b`, 2 px black border, inset shadows, padding `40px 0`,
  text centred, font **14 px / 20 px**, colour `#a0a0a0`.
- Text: `У этого игрока пока нет фото.`
- No upload form, no albums panel, no photo filter chips, no grid.
- This is the complete screen; `site-full.png` equals the viewport.

## 3. Own profile — upload and album manager

Page height **1106.44**; content wrapper x 16, y 112, **343 × 882.44**, gap **16**.
There are no photos, so the only content is: upload panel, albums panel, empty inset.

### 3.1 Upload panel

- Panel: x 16, y **112**, **343 × 551.22**, `mc-panel`.
- Head: x 18, y 114, **339 × 40.38**, `mc-head`; title `ЗАГРУЗИТЬ ФОТО`
  (12.8/19.2 700, letter-spacing 1.28, uppercase).
- Body: x 18, y **154.38**, **339 × 506.84**, padding **16**, flex column gap **16**
  (the `md:flex-row` layout is not active at 375).
- Dropzone: x 34, y **170.38**, **307 × 128**, background `#121212`,
  **2 px dashed `#4a4a4a`**, flex centred, cursor pointer.
  - `📷` emoji 24/32 at y 208.38; `Выбрать файл` 12/16, `#a0a0a0`, centred;
    inner text block 112 × 52 at x 131.5.
  - Clicking opens the hidden file input (`display:none`): accept
    `.jpg,.jpeg,.png,.webp,.gif,image/*`; max 12 MB; errors `Только изображения: jpg, png, webp, gif`
    and `Файл больше 12 МБ`.
- Form column: x 34, y **314.38**, **307 × 330.84**, vertical gap 12 (`space-y-3`).

#### Season (required)

- Label `Сезон *`: x 34, y 314.38, **307 × 16**, font **12 px / 16 px**, `#a0a0a0`;
  the `*` is `#d64545` at x 82.
- Select: x 34, y **334.38**, **307 × 44**, `mc-input`:
  background `#1b1b1b`, 2 px black border, padding `8px 11.2px`, font **16 px**
  (mobile override), colour `#f4f4f4`.
  - First option placeholder `Выберите сезон…` (selected, empty value);
  - options `Сезон 4 — АлопецияКрафт Сезон 4`, `Сезон 3 — АлопецияКрафт Сезон 3`,
    `Сезон 2 — АлопецияКрафт Сезон 2`, `Сезон 1 — АлопецияКрафт Сезон 1`.
  - Season is mandatory: upload without it shows
    `Нужно выбрать сезон — фото попадёт в галерею сезона`.

#### Album (optional) and visibility

- Sub-grid x 34, y **390.38**, **307 × 148**, one column, gap 12 at 375.
- Album field:
  - label `Альбом (необязательно)` at y 390.38, **307 × 16**, 12/16 muted;
  - select x 34, y **410.38**, **307 × 44**, same input style; current value `Без альбома`.
- Visibility field:
  - label `Кто будет видеть` at y 466.38, **307 × 16**, 12/16 muted;
  - button row x 34, y **486.38**, **307 × 52**, gap 8.
  - `ВСЕМ` button **107.67 × 52**, active: `mc-btn-primary` (green `#5d9c3c`,
    `#0f1a08`, 2 px border, inset highlight/shadow, 3 px offset).
  - `ТОЛЬКО ЗАРЕГИСТРИРОВАННЫМ` **191.33 × 52**, inactive: `mc-btn` (`#363636`,
    `#f4f4f4`). Both: font **12 px / 16 px, 600**, padding `8px 15.2px`, uppercase.
  - Default is `public` (ВСЕМ).
- Caption input: x 34, y **550.38**, **307 × 42.84**, `mc-input`, font
  **16 px / 22.857 px**, padding `8px 11.2px`, placeholder `Подпись (необязательно)`,
  maxlength 200.
- Submit row: x 34, y **605.22**, height 40.
  - `ЗАГРУЗИТЬ` button **125.94 × 40**, `mc-btn-primary`, padding `8px 15.2px`,
    font 14/20 600; disabled (no file): opacity **0.55**, cursor not-allowed.
  - No error/success text is shown in the idle state. Success message `Фото загружено!`
    (green) appears after upload; uploading label `Загружаем…`.

### 3.2 Albums panel

- Panel: x 16, y **679.22**, **343 × 175.22**, `mc-panel`.
- Head: x 18, y 681.22, **339 × 40.38**, title `АЛЬБОМЫ`.
- Body: x 18, y 721.59, **339 × 130.84**, padding 16.
- Row x 34, y **737.59**, height 42.84, gap 8:
  - input **193.41 × 42.84**, placeholder `Название нового альбома`, maxlength 60;
  - `СОЗДАТЬ` button **105.59 × 42.84** at x **235.41**, `mc-btn-primary`, disabled while
    the input is empty.
- Hint: x 34, y **788.44**, **307 × 48** (3 lines), font **12 px / 16 px**, `#a0a0a0`:
  `Альбом не обязателен — главное, чтобы фото было привязано к сезону (тогда оно появится в галерее).`
- No albums exist, so no album chips or rename/delete controls are rendered. When albums exist,
  chips appear in a wrap flex row above the input with `✎`/`✕` buttons.

### 3.3 Own empty state

- Inset: x 16, y **870.44**, **343 × 124**, `mc-inset`, padding `40px 0`, text centred,
  font **14 px / 20 px**, `#a0a0a0`.
- Text: `Пока нет фото. Загрузи первое — не забудь выбрать сезон!`
- Own page bottom: 870.44 + 124 = 994.44 content end; + main padding/bottom = 1106.44.

## 4. Exact visible text

Other user:

```
АЛОПЕЦИЯКРАФТ
У этого игрока пока нет фото.
ОБЗОР
СТЕНА
АУДИО
ФОТО
ДРУЗЬЯ
```

Own profile:

```
АЛОПЕЦИЯКРАФТ
ЗАГРУЗИТЬ ФОТО
📷
Выбрать файл
Сезон *
Выберите сезон…
Сезон 4 — АлопецияКрафт Сезон 4
Сезон 3 — АлопецияКрафт Сезон 3
Сезон 2 — АлопецияКрафт Сезон 2
Сезон 1 — АлопецияКрафт Сезон 1
Альбом (необязательно)
Без альбома
Кто будет видеть
ВСЕМ
ТОЛЬКО ЗАРЕГИСТРИРОВАННЫМ
ЗАГРУЗИТЬ
АЛЬБОМЫ
СОЗДАТЬ
Альбом не обязателен — главное, чтобы фото было привязано к сезону (тогда оно появится в галерее).
Пока нет фото. Загрузи первое — не забудь выбрать сезон!
```

Plus the six bottom-bar labels/icons including the gear.

## 5. Dynamic values

- whether the profile has photos (both are empty here), photo count/chips/grid and album list;
- season options and names;
- nickname/avatar/role in the (hidden on mobile) profile header;
- upload state (file preview, season/album/visibility/caption, disabled/enabled, errors,
  `Фото загружено!`);
- album creation state;
- own vs other: uploader + album manager + gear tab only for the owner.

Static: panel/inset geometry, labels, typography, colours, empty-state heights, tab-bar geometry.

## 6. Fixed / safe area / interaction

- Sticky site header z 50; fixed bottom tab bar z 40. Photo content scrolls; main has 112 px
  bottom padding. On this tab there is no profile card at 375.
- No photo lightbox is reachable because both profiles are empty; see `lightbox/spec.md` for the
  gallery lightbox layout.
- On Android add status-bar inset above the header and navigation-bar inset below the tab bar.
  The upload form is long: keep it scrollable above the tab bar and the IME.
- Season is required; album and caption are optional. Visibility defaults to public. The file
  picker should accept the same formats and enforce 12 MB.

## 7. Data limitation — no populated photo reference

- **Both `/profile/AlexMilash/foto` and `/profile/e2e_runner/foto` are empty.** There is no real
  photo grid, album chip row, upload preview, success state or profile-photo lightbox to
  measure. Do not fabricate a grid: build it from the `GalleryFeed` card anatomy only when the
  API returns photos, and mark the populated state as unreferenced.
- The `e2e_runner` upload form is a real rendered state but its file picker was not exercised
  (that would require adding a photo to the demo DB). Submit stays disabled without a file.
- The site’s own page would show a filter chip row and photo grid once photos exist; its height
  is therefore data-dependent.
