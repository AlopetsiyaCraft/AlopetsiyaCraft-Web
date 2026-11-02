# My audio — `/music` → `/profile/e2e_runner/music` (empty own library)

Source: `src/app/music/page.tsx` redirect, `MyAudio`, `UploadModal`.
Auth-gated: `/music` redirects to the logged-in user’s profile audio tab.
Captured **2026-11-02 23:39 MSK**, 375 × 812, DPR 2, dark, viewer/owner `e2e_runner`.

This is the **owner** state of the audio tab. The populated list/player reference is
`profile-music/spec.md` (AlexMilash, 7 tracks, non-owner). The test owner has **0 tracks**.

Screenshots:

| File | What |
|---|---|
| `site.png` | empty own library, scrollY = 0 |
| `site-full.png` | identical 750 × 1624 (page exactly 812 CSS tall) |
| `site-upload.png` | real “Загрузить песню” modal, no file selected |
| `metrics.json` | idle metrics |
| `metrics-upload.json` | upload-modal metrics |

---

## 1. Shared frame

- Sticky site header **375 × 80** at y 0, z 50 (logged-in).
- Profile header card is **not shown** on this tab at 375 (`ProfileHeaderGate`), so content
  starts at y 112. No banner/avatar.
- Fixed bottom tabs: x 0, y **756.41**, **375 × 55.59**, z 40, `#1b1b1b`, border-top 2 px,
  shadow `0 -2px 0 rgba(0,0,0,.4)`.
  - Own profile: 5 tabs **61.8** wide at x 6/69.8/133.61/197.41/261.2 + gear **44 × 43.59**
    at x 325.
  - **АУДИО** active at x 133.61: bg `#5d9c3c`, text `#0f1a08`, border 2 px black.
  - Inactive labels `#a0a0a0`, 8/12 700 uppercase; icons 17.59 × 17.59.

## 2. Content

- Content wrapper x 16, y **112**, **343 × 347.84**, flex column gap **16**.
- Title block x 16, y 112, **343 × 149**:
  - H1 `Мои аудио` + `(0)`: x 16, y 112, **343 × 25**, font **24 px / 22.8 px, 700,
    letter-spacing 0.96 px, uppercase**, `#f4f4f4`, text-shadow 3 px.
    Count `(0)` inside at x **176.64**, y 117, **30.89 × 19**, 14/20 400 `#a0a0a0`,
    margin-left 8.
  - Intro paragraph: x 16, y **141**, **343 × 120** (6 lines), 14/20 `#c4c4c4`:
    `Нажимай «Загрузить песню» — внутри выбери песню (.mp3) и фото обложки: обложка кадрируется в квадрате 1:1 (на сайте — обычная фотка), а на пластинке в игре станет пиксельной (16×16).`
- Search row: x 16, y **277**, **343 × 42.84**, flex gap 12.
  - Search input **144.02 × 42.84**, `mc-input`, font 16/22.857, padding `8px 11.2px
    8px 36px` (left icon inset), placeholder `Поиск по своим песням…` (visually truncated
    to `Поиск п…` at this width). Magnifier icon 16 × 16 at left 12.
  - `ЗАГРУЗИТЬ ПЕСНЮ` button x **172.02**, y 278.42, **186.98 × 40**, `mc-btn-primary`,
    padding `8px 15.2px`, 14/20 600, uppercase.
- Empty state: x 16, y **335.84**, **343 × 124**, `mc-inset`, padding `40px 0`, text
  centred 14/20 `#a0a0a0`:
  `Пока пусто. Нажми «Загрузить песню» и добавь первую!`
- No track rows, disc buttons (`💿 Пластинка`) or delete actions are visible because the
  library is empty. See §7.

## 3. Upload modal (`site-upload.png`)

- Trigger: `ЗАГРУЗИТЬ ПЕСНЮ`; modal is the real `UploadModal`, centered.
- Overlay: fixed inset 0, z **40**, bg `rgba(0,0,0,.7)`, padding 16, flex centred.
- Panel: x 16, y **271.41**, **343 × 269.19**, `mc-panel`, padding **16**, gap 12.
- Head: x 18, y 273.41, **339 × 53.19**, extends `-mx-4 -mt-4`; `mc-head` bg `#363636`,
  bottom border 2 px, padding 9.6/14.4. Title `ЗАГРУЗИТЬ ПЕСНЮ` x 32.39, y 287,
  268.63 × 24, **16 px / 24 px 700**. Close `✕` **32 × 32** at x **310.61**, y 283;
  `mc-panel-flat`.
- Step 1: x 34, y **342.59**, **307 × 52**:
  - label `1. Песня (.mp3)` 12/16 medium `#a0a0a0`;
  - native `<input type=file accept=".mp3,audio/mpeg">` x 34, y 362.59, **307 × 32**.
    In the capture Chromium renders the native control as `Choose File / No file chosen`
    (English browser UI, green file button); this is browser chrome, not site-designed UI.
    On Android use the app’s own file-picker button.
- Step 2: x 34, y **406.59**, **307 × 60**:
  - label `2. Фото обложки (любой формат)` 12/16 medium muted;
  - button `ВЫБРАТЬ ФОТО` x 34, y 426.59, **156.47 × 40**, `mc-btn`, padding 8/15.2,
    14/20 600; hidden `input type=file accept="image/*"` inside.
- Error line (none idle) appears between steps and actions in 14/20 `#d64545`.
- Actions row: x 34, y **478.59**, **307 × 44**, padding-top 4, right-aligned gap 8.
  - `ОТМЕНА` **95.42 × 40** at x 111.64, `mc-btn`, padding 8/15.2, 14/20 600.
  - `ЗАГРУЗИТЬ` **125.94 × 40** at x 215.06, `mc-btn-primary`; disabled while no audio/
    cover (opacity .55), label `Загружаем…` while uploading.
- Upload requires both `.mp3` (≤15 MB) and a cover cropped to 1:1. Errors:
  `Только файлы .mp3`, `Файл больше 15 МБ`, `Фото должно быть картинкой`,
  `Сначала выбери файл песни (.mp3)`,
  `Выбери фото и кадрируй его в квадрате 1:1 — обложка обязательна`.
- No file was selected, nothing was uploaded; modal closed by the harness after capture.

## 4. Exact visible text — idle

```
МОИ АУДИО (0)
Нажимай «Загрузить песню» — внутри выбери песню (.mp3) и фото обложки: обложка кадрируется в квадрате 1:1 (на сайте — обычная фотка), а на пластинке в игре станет пиксельной (16×16).
Поиск по своим песням…
ЗАГРУЗИТЬ ПЕСНЮ
Пока пусто. Нажми «Загрузить песню» и добавь первую!
ОБЗОР СТЕНА АУДИО ФОТО ДРУЗЬЯ
```

Modal text:

```
ЗАГРУЗИТЬ ПЕСНЮ
1. Песня (.mp3)
2. Фото обложки (любой формат)
ВЫБРАТЬ ФОТО
ОТМЕНА
ЗАГРУЗИТЬ
```

## 5. Dynamic values

- library count/tracks, search results, own tracks;
- upload modal state, selected files, crop/preview, progress/errors;
- disc issue state (`Пластинка выдана!`, `Выдаём…`), delete confirmation;
- own profile header hidden on mobile; gear tab.
- No server data is shown in the empty state beyond the current BLD not being shown on this
  page.

Static: page geometry, title/intro/search/empty metrics, modal geometry, labels.

## 6. Fixed / safe area / interaction

- Sticky header z 50; fixed bottom bar z 40. Content scrolls behind the bar; main has
  112 px bottom padding.
- Modal overlay is z **40**, below the header (z 50) and the drawer (z 70). On Android render
  it above the bottom tab bar and apply safe insets.
- On Android add status-bar inset above header and navigation-bar inset below tabs; keep
  the upload modal centered above the IME.
- The page is owner-only; a guest is redirected to login with callback `/music`.

## 7. Data limitation — own track/disc actions are not visible

- The library is empty, so **no track rows, play/pause, `💿 Пластинка`, or delete buttons**
  exist in this capture. Those controls are documented from `MyAudio.tsx` but have no
  visual reference for the owner layout.
- `profile-music/spec.md` shows a populated list for another user; that state has no owner
  disc/delete actions and hides the mini-player at 375.
- No audio was uploaded; the modal is idle with no file selected.
