# Home — `/` (guest header state)

Reference route: `http://localhost:3001/` (dev server on port 3001; see
`mobile-v2/tools/README.md` for why the harness uses `localhost` instead of `127.0.0.1`).
Captured: **2026-11-02 22:39 MSK**, viewport **375 × 812 CSS px**, DPR **2**,
`isMobile`, `hasTouch`, locale `ru-RU`, dark colour scheme.

This spec describes the **guest** header. The logged-in header is 8 px taller and is documented
in §2.2 and §9; supplementary screenshots `site-user*.png` exist for it.

Screenshots (all 375 × 812 CSS → 750 × 1624 px PNG unless noted):

| File | What |
|---|---|
| `site.png` | guest viewport at scrollY = 0 |
| `site-full.png` | guest full page, 750 × 6414 px (3206.63 CSS px tall) |
| `site-user.png` | logged-in viewport (supplementary) |
| `site-user-full.png` | logged-in full page, 750 × 6438 px (3218.63 CSS px tall) |
| `metrics.json` | guest computed CSS / rects / text |
| `metrics-user.json` | logged-in computed CSS / rects / text |

All values below are **CSS px = dp**. Use the exact decimals for box heights; Android may round
the final pixel, but the measured heights must not differ by more than 0.5 dp.

---

## 1. Global page

| Property | Value |
|---|---|
| Body background | `#121212` |
| Body background image | two 1 px lines every 32 px: `linear-gradient(to right, rgba(255,255,255,0.024) 1px, transparent 1px)` and the vertical equivalent; `background-size: 32px 32px` |
| Body text | `#f4f4f4` |
| Font | Monocraft, weights 400 / 600 / 700; body 16 px / 24 px, `letter-spacing: 0`, `font-variant-ligatures: none` |
| Page scroll size | 375 × 3206.63 (guest), 375 × 3218.63 (logged-in) |
| Horizontal overflow | none (`scrollWidth = 375`) |
| Radii | **0 everywhere** |
| Selection | background `#5d9c3c`, text `#fff` |

Design tokens used on this screen:

| Token | Value | Token | Value |
|---|---|---|---|
| `--bg` | `#121212` | `--mc-green` | `#5d9c3c` |
| `--bg-alt` | `#1b1b1b` | `--mc-green-dark` | `#3f6d28` |
| `--card` | `#2b2b2b` | `--mc-green-light` | `#7dbb52` |
| `--card-alt` | `#363636` | `--mc-gold` | `#f2c94c` |
| `--bubble` | `#3a3a3a` | `--mc-red` | `#d64545` |
| `--input` | `#1b1b1b` | `--mc-blue` | `#4a90e2` |
| `--text` | `#f4f4f4` | `--pixel-hi` | `rgba(255,255,255,0.13)` |
| `--text-secondary` | `#c4c4c4` | `--pixel-sh` | `rgba(0,0,0,0.5)` |
| `--text-muted` | `#a0a0a0` | `--border` | `#000000` |

Reusable pixel surfaces (use these values verbatim):

```css
/* mc-panel */
background:#2b2b2b; border:2px solid #000; border-radius:0;
box-shadow: inset 2px 2px 0 rgba(255,255,255,.13),
            inset -2px -2px 0 rgba(0,0,0,.5),
            4px 4px 0 rgba(0,0,0,.55);

/* mc-panel-flat */
background:#363636; border:2px solid #000;
box-shadow: inset 2px 2px 0 rgba(255,255,255,.13),
            inset -2px -2px 0 rgba(0,0,0,.5);

/* mc-inset */
background:#1b1b1b; border:2px solid #000;
box-shadow: inset 2px 2px 0 rgba(0,0,0,.55),
            inset -2px -2px 0 rgba(255,255,255,.07);

/* mc-btn */
background:#363636; border:2px solid #000; padding:8px 15.2px;
font:600 14.4px/1.1 Monocraft; letter-spacing:.864px; text-transform:uppercase;
box-shadow: inset 2px 2px 0 rgba(255,255,255,.13),
            inset -2px -2px 0 rgba(0,0,0,.5),
            3px 3px 0 rgba(0,0,0,.55);

/* mc-btn-primary */
background:#5d9c3c; color:#0f1a08;
box-shadow: inset 2px 2px 0 rgba(255,255,255,.28),
            inset -2px -2px 0 rgba(0,0,0,.35),
            3px 3px 0 rgba(0,0,0,.55);

/* mc-chip */
background:#3a3a3a; border:2px solid #000; padding:2.4px 8px;
font-size:11.52px; text-transform:uppercase; letter-spacing:.9216px;
box-shadow: inset -1px -1px 0 rgba(0,0,0,.4);

/* mc-head */
background:#363636; border-bottom:2px solid #000; padding:9.6px 14.4px;
display:flex; align-items:center; gap:9.6px;
font:700 12.8px/19.2px Monocraft; text-transform:uppercase; letter-spacing:1.28px;
box-shadow: inset 0 2px 0 rgba(255,255,255,.13);
```

---

## 2. Block order and exact geometry

| # | Block | x | y | w | h | Position |
|---|---|---|---|---|---|---|
| 1 | Header (sticky) | 0 | 0 | 375 | **72** | sticky, top 0, z 50 |
| 1a | Header grass strip | 0 | 0 | 375 | 10 | static |
| 1b | Header bar | 0 | 10 | 375 | 62 | static |
| 1c | Header row | 0 | 10 | 375 | 60 | flex, padding 12/16 |
| 2 | Hero | 0 | 72 | 375 | 766.89 | relative |
| 3 | “How to join” section | 0 | 838.89 | 375 | 497.92 | static, padding 40/16/48 |
| 4 | Map section (`#map`) | 0 | 1336.81 | 375 | 1745.81 | static, padding 0/16/56 |
| 4a | Main column | 16 | 1336.81 | 343 | 770.72 | block |
| 4b | Side column | 16 | 2131.53 | 343 | 895.09 | flex column, gap 24 |
| 5 | Footer | 0 | 3082.63 | 375 | 124 | static |

Vertical rhythm: hero → “how to” gap 0 (the how-to section owns 40 px top padding); how-to → map
gap 0 (the how-to section owns 48 px bottom padding); map → footer 0 (map owns 56 px bottom
padding). All section side padding is 16 px.

### 2.1 Header — guest

- Container: `position: sticky; top: 0; z-index: 50; height: 72; width: 375`.
- Grass strip: 375 × 10, background `#5d9c3c` with a 3 px `#7dbb52` top highlight and 4/8 px
  vertical notches `rgba(0,0,0,.18)`; bottom border 2 px `#000`.
- Bar: 375 × 62, background `rgba(27,27,27,0.95)`, `backdrop-filter: blur(2px)`,
  bottom border 2 px `#000`.
- Row: height 60, padding `12px 16px`, `display:flex; align-items:center; justify-content:space-between; gap:12px`;
  max-width 1280 but the viewport is narrower.
- Brand link: x 16, y 27, **194.64 × 26**, flex, gap 10, `href="/"`.
  - Grass logo: **26 × 26** at x 16, y 27, border 2 px `#000`, background
    `linear-gradient(to bottom, #7dbb52 0 32%, #5d9c3c 32% 45%, #8b7355 45% 100%)`,
    inset shadow `inset -2px -2px 0 rgba(0,0,0,.35), inset 2px 2px 0 rgba(255,255,255,.25)`.
  - Wordmark: x 52, y 31.59, **158.64 × 16.8**, font **16.8 px / 16.8 px, weight 700,
    letter-spacing 1.008 px, uppercase**, text-shadow `2px 2px 0 rgba(0,0,0,.6)`.
    Two spans: `Алопеция` in `#f4f4f4`, `Крафт` in `#7dbb52`; visible text `АЛОПЕЦИЯКРАФТ`.
- Header actions (guest): x 323, y 22, **36 × 36**.
  - Burger button: 36 × 36, background `#363636`, border 2 px `#000`,
    shadow `inset 2px 2px 0 rgba(255,255,255,.13), inset -2px -2px 0 rgba(0,0,0,.5)`,
    icon 20 × 20, stroke `#f4f4f4`, stroke-width 2.5, three horizontal lines.
    `aria-label="Открыть меню"`.
- Hidden at 375 (do not render): desktop nav (`lg`), theme toggle (`lg`), “Войти” button (`sm`),
  BLD chip (`md`), user name and chevron (`sm`).

### 2.2 Header — logged in (supplementary, `site-user.png`)

- Header height **80** (grass 10 + bar 70). Row height 68, brand y **31** (centred in the taller row).
- Right cluster: x **267**, y **22**, **92 × 44**, gap 8.
  - Notifications bell: **36 × 36** at x 267, y **26** (vertically centred), `mc-panel-flat`,
    icon 16, `aria-label="Уведомления"`.
  - User button: **48 × 44** at x **311**, y 22, `mc-panel-flat`, padding `6px 8px`, gap 8,
    `aria-haspopup="menu"`, `title="<nickname> — меню и аккаунт"`.
    Player head **28 × 28** at x **321**, y **30**; the nickname text and chevron are hidden at
    375 px. On tap (≤1023 px) it opens the right drawer, not a dropdown.
- Everything below the header shifts **+8 px**; the page grows to 3218.63 because the logged-in
  chat composer is 4 px taller (§4.3), so the total delta is +12.

### 2.3 Hero

- Section: x 0, y 72, **375 × 766.89**, `border-bottom: 2px solid #000`, `position: relative`,
  `overflow: hidden`; content is forced to the dark theme.
- Background (`mc-hero-bg`, exact):

```css
background-color:#0d1410;
background-image:
  radial-gradient(circle at 12% 24%, rgba(255,255,255,.90) 1px, transparent 1.6px),
  radial-gradient(circle at 32% 68%, rgba(255,255,255,.55) 1px, transparent 1.6px),
  radial-gradient(circle at 54% 16%, rgba(255,255,255,.70) 1px, transparent 1.6px),
  radial-gradient(circle at 72% 52%, rgba(255,255,255,.50) 1px, transparent 1.6px),
  radial-gradient(circle at 88% 30%, rgba(255,255,255,.80) 1px, transparent 1.6px),
  radial-gradient(circle at 44% 88%, rgba(255,255,255,.40) 1px, transparent 1.6px),
  radial-gradient(ellipse at 50% 120%, rgba(93,156,60,.35) 0%, transparent 62%),
  linear-gradient(to bottom, #0b1410 0%, #101b13 55%, #17251a 100%);
background-size:220px 220px,180px 180px,260px 260px,200px 200px,
                240px 240px,300px 300px,100% 100%,100% 100%;
```

- Inner wrapper: padding **48px 16px**, height 764.89 (plus 2 px border = 766.89).
- Grid: 1 column, `gap: 40px`; left block y 120, **343 × 334.44**; stats panel y **494.44**.
- Chips row: x 16, y 120, **343 × 24.39**, `display:flex; flex-wrap:wrap; gap:8px; margin-bottom:16px`.
  All three chips: height **24.39**, padding `2.4px 8px`, gap 5.6, border 2 px `#000`,
  background `#3a3a3a`, font **10.4 px / 15.6 px, weight 400, letter-spacing 0.832 px,
  uppercase**, shadow `inset -1px -1px 0 rgba(0,0,0,.4)`.
  | Chip | x | w | Text colour | Visible text |
  |---|---|---|---|---|
  | online | 16 | 134.55 | `#7dbb52` | `СЕРВЕР ОНЛАЙН` (when online = 0) / `В СЕТИ: N` |
  | season | 158.55 | 74.36 | `#f2c94c` | `СЕЗОН 4` |
  | java | 240.91 | 105.42 | `#c4c4c4` | `JAVA 1.21.1` |
  The online chip starts with an 8 × 8 square `#7dbb52` (pulsing on the site; static in screenshots).
- H1: x 16, y **160.39**, **343 × 28.88**.
  Font **30.4 px / 28.88 px, weight 700, letter-spacing 1.216 px (0.04em), uppercase**,
  text-shadow `3px 3px 0 rgba(0,0,0,.55)`. Text `АЛОПЕЦИЯ` colour `#f4f4f4` +
  `КРАФТ` colour `#7dbb52`. Note the line box is 28.88 but glyphs rise above it (the inline
  accent span reports y 153.39, h 41) — do not add extra top padding.
- Description: x 16, y **205.27**, **343 × 130**; margin-top 16; font **16 px / 26 px, weight 400**;
  colour `#c4c4c4`. Exact text:
  `Уютный Minecraft-сервер для своих: выживание, сезоны, ивенты, музыка из пластинок и живая карта мира. Заходи — место найдётся.`
  (5 rendered lines at 375 px).
- Actions: x 16, y **359.27**, **343 × 95.17**, margin-top 24, flex column, gap **12**.
  - Server IP button: **343 × 47.17**, padding `10px 12px`, gap 12, background `#363636`,
    border 2 px `#000`, flat-panel inset shadows, `title="Скопировать IP сервера"`.
    Inside: chip `IP` (34.34 × 23.17, padding 2.4/8, font **9.6 px / 14.4 px, 400,
    letter-spacing 0.768 px, uppercase**, `#7dbb52`, with an 8 × 8 green dot), address
    `192.168.0.187:25565` in **14 px / 20 px monospace** `#f4f4f4`, copy icon 16 × 16 at the
    right (`#f4f4f4`). “Копировать” label is hidden below 640.
  - “Карта мира” link: **343 × 36**, `mc-btn`, padding `8px 15.2px`, gap 8, font
    **14.4 px / 15.84 px, 600, letter-spacing 0.864 px, uppercase**, icon 16 × 16.
- Stats panel: x 16, y **494.44**, **343 × 294.45**, `mc-panel`, padding 16.
  - Header: **307 × 26.8** at x 34, y 512.44; padding-bottom 8, margin-bottom 12,
    border-bottom 2 px `rgba(0,0,0,.5)`. Label `СВОДКА СЕРВЕРА`: **11.2 px / 16.8 px, 700,
    letter-spacing 2.016 px, uppercase**, `#a0a0a0`. Three 8 × 8 squares at x 309/321/333,
    y 516.83: `#d64545`, `#f2c94c`, `#5d9c3c`.
  - Stats grid: **307 × 140.78** at x 34, y 551.23; 2 columns, gap **12**.
    Cells **147.5 × 64.39**, padding `8px 12px`, `mc-inset`.
    Positions: (34,551.23), (193.5,551.23), (34,627.63), (193.5,627.63).
    Label: **9.6 px / 14.4 px, 400, letter-spacing 1.344 px, uppercase**, `#a0a0a0`,
    at inner x 48 / 207.5, y 561.23 / 637.63.
    Value: **24 px / 30 px monospace**, at y 575.63 / 652.02. Values and colours:
    `9` `#7dbb52`; `0` `#f2c94c`; `240` `#4a90e2`; `4` `#f4f4f4`.
  - Status inset: **307 × 62.88** at x 34, y **708.02**, margin-top 16, padding `10px 12px`,
    `mc-inset`.
    Label `СТАТУС`: **9.92 px / 14.88 px, letter-spacing 1.5872 px, uppercase**, `#a0a0a0`,
    y 720.02.
    Value row y 738.89, gap 8, font **14 px / 20 px**, colour `#7dbb52`, text
    `Сервер принимает игроков`, preceded by an 8 × 8 `#7dbb52` square.

The hero ends at 838.89, i.e. 26.89 px below the 812 viewport. At scrollY = 0 the status inset
(bottom 770.9) is fully visible; the section’s bottom border is not.

### 2.4 “How to join” section

- Section: x 0, y 838.89, **375 × 497.92**, padding `40px 16px 48px`.
- Panel: x 16, y **878.89**, **343 × 409.92**, `mc-panel`, no child padding.
- Panel head: x 18, y 880.89, **339 × 40.38**, `mc-head`; text `КАК ЗАЙТИ НА СЕРВЕР`,
  12.8/19.2 700, letter-spacing 1.28, colour `#f4f4f4`. Green sparkle icon 16 × 16 at x 32.39,
  y 892.69 (fixed 16 px box).
- Steps grid: x 18, y 921.27, **339 × 285.5**, 1 column, `gap: 1px`, background
  `rgba(0,0,0,.5)` (the 1 px seams are black).
  Each step is **339 × 94.5**, padding 16, flex row, gap 12, background `#2b2b2b`.
  Rows at y **921.27**, **1016.77**, **1112.27**.
  - Number badge: **32 × 32** at x 34, y +16; border 2 px `#000`, background `#5d9c3c`,
    font **16 px / 24 px, 700**, colour `#0f1a08`, text `1` / `2` / `3`.
  - Text column: x 78, width 263. Title **14 px / 20 px, 700, letter-spacing 1.12 px,
    uppercase**, `#f4f4f4`. Body **14 px / 19.25 px, 400**, `#c4c4c4`, margin-top 4.
  - Exact text:
    1. `ОТКРОЙ MINECRAFT` — `Java Edition 1.21.1, любой лаунчер.`
    2. `ДОБАВЬ СЕРВЕР` — `«Сетевая игра» → «Добавить сервер» и вставь IP.`
       (wraps to 2 lines, text block 38.5 high)
    3. `ЗАХОДИ В ИГРУ` — `Ник — как на сайте, чтобы видеть статистику и профиль.`
       (2 lines)
- IP row: x 18, y **1206.77**, **339 × 80.05**, padding 12, flex column, gap 12,
  background `#363636`, border-top 2 px `#000`. No bottom radius.
  - Label `АДРЕС СЕРВЕРА`: x 30, y 1220.77, **315 × 16**, font **12 px / 16 px, 400,
    letter-spacing 0.6 px, uppercase**, `#a0a0a0`.
  - IP chip: x 30, y 1248.77, **315 × 26.05**, padding `2.4px 8px`, gap 5.6,
    background `#3a3a3a`, border 2 px `#000`, font **11.52 px / 17.28 px, letter-spacing
    0.9216 px, uppercase**, colour `#f4f4f4`, green 8 × 8 square, text
    `192.168.0.187:25565`.
- Section ends at 1336.81.

### 2.5 Map / community section (`#map`)

- Section: x 0, y 1336.81, **375 × 1745.81**, padding `0 16px 56px`.
- Grid: x 16, y 1336.81, **343 × 1689.81**, 1 column, **gap 24**.
- Main column: x 16, y 1336.81, **343 × 770.72** (BlueMap + chat).
- Side column: x 16, y **2131.53**, **343 × 895.09**, flex column, gap 24.

#### 2.5.1 BlueMap panel (map unavailable state)

- Panel: x 16, y 1336.81, **343 × 288.36**, `mc-panel`.
- Head: x 18, y 1338.81, **339 × 44.36**, `mc-head`; map icon 16 × 16 at x 32.39,
  title `КАРТА МИРА` at x 57.98, **204.84 × 18.72** (12.48 px / 18.72 px, 700,
  letter-spacing 1.4976 px), chip `BLUEMAP` at x **272.42**, y **1348.41**,
  **70.19 × 23.17**, font **9.6 px / 14.4 px, 700, letter-spacing 0.768 px, uppercase**,
  `#c4c4c4`.
- Placeholder inset: x 30, y **1395.17**, **315 × 216**, margin 12, padding `40px 24px`,
  flex column centred, gap 8, `mc-inset`.
  - Flat icon tile 48 × 48, `mc-panel-flat`, 24 × 24 muted map icon.
  - Title `Карта недоступна`: **14 px / 20 px, 600**, `#c4c4c4`, y 1493.17.
  - Description `Запусти Minecraft-сервер — BlueMap поднимется на порту 8100 и карта появится здесь.`:
    **12 px / 16 px, 400**, `#a0a0a0`, centred, width 263, y 1521.17, 48 high (3 lines).
- If BlueMap is reachable, the panel renders an iframe + status bar instead of the placeholder.
  Treat the placeholder as the recorded state; the app should show the same “unavailable” panel
  when it cannot connect.

#### 2.5.2 Chat panel

- Wrapper: x 16, y 1649.17, **343 × 434.36** (guest), margin-bottom 24.
- Panel `mc-panel`, flex column, padding 0.
- Head: x 18, y 1651.17, **339 × 44.36**; icon 16; title `ЧАТ СЕРВЕРА` 12.8/19.2 700;
  chip `LIVE` **60.69 × 23.17** at right, 9.6 px, `#7dbb52`, with a 6 × 6 pulsing green dot.
- Body: x 18, y 1695.53, **339 × 320** (fixed `h-80`), padding 12, overflow-y auto,
  custom thin scrollbar on desktop; auto-scrolled to the bottom (newest messages visible).
  Message row: flex, gap 10, margin-bottom 12; the captured SYSTEM rows are 55.25 high
  (height depends on message/author content).
  - 30 × 30 head (`PlayerHead size=30`, 2 px black padding, 26 × 26 sprite).
  - Header line 16 high: author **12 px / 16 px, 700, letter-spacing 0.6 px, uppercase**
    (SYSTEM colour `#f2c94c`; players green/muted variants), time
    **10 px / 15 px monospace** `#a0a0a0`, margin-left 8.
  - Bubble: inline-block, max-width 100%, border 2 px `#000`, padding `6px 10px`,
    font **14 px / 19.25 px**, background `rgba(242,201,76,.12)`, text `#f2c94c` for SYSTEM.
  - Content is dynamic; do not compare messages or timestamps.
- Composer (guest): x 18, y 2015.53, **339 × 66**, padding 12, background `#363636`,
  border-top 2 px `#000`; text **14 px / 20 px**, `#c4c4c4`, 2 lines:
  `Чтобы писать сообщения, войдите или зарегистрируйтесь`
  with `войдите` and `зарегистрируйтесь` links in **600** `#7dbb52`, 291 px wide content.
- Composer (logged in): **70** high (4 px taller), contains the message input and the red/green
  “ОТПРАВИТЬ” button; total chat panel becomes **438.36**.
- Total: 44.36 head + 320 body + 66/70 composer + 4 border = 434.36 / 438.36.

#### 2.5.3 Current season panel

- Panel: x 16, y 2131.53, **343 × 264.83**, `mc-panel`, overflow hidden.
- Head: x 18, y 2133.53, **339 × 40.38**; title `ТЕКУЩИЙ СЕЗОН` 12.8/19.2 700;
  link `ПОДРОБНЕЕ →` at right, **92.75 × 21** (visible 19.19 text), 9.6 px uppercase
  `#a0a0a0`, padding `2px 6px`, transparent border 2 (border appears on hover).
- Body: x 18, y 2173.91, **339 × 220.45**, padding 12, overflow hidden.
- Watermark `4`: absolute right -8, top -28, **64 × 96**, font **96 px / 96 px, 700**,
  colour `#7dbb52` at **8 % opacity**, `aria-hidden`.
- Content: x 30, width 315.
  - Chip row y 2185.91, height 23.17: `СЕЗОН 4` chip **70.19 × 23.17**, 9.6 px green;
    `ИДЁТ` label at x 108.19, **40.69 × 14.39**, 9.6 px uppercase `#a0a0a0`, with an 8 × 8
    green pulsing square.
  - Season name `АлопецияКрафт Сезон 4`: **18 px / 22.5 px, 700, letter-spacing 0.36 px**,
    `#f4f4f4`, y 2213.08, 315 × 22.5.
  - 2-column grid: y **2247.58**, **315 × 64.39**, gap **8**, margin-top 12.
    Cells **153.5 × 64.39**, padding `6px 8px`, `mc-inset`.
    Label **9.6 px / 14.4 px, letter-spacing 0.768 px, uppercase** `#a0a0a0`;
    value **12 px / 16 px, 600** `#f4f4f4` (start date wraps to 2 lines → 32 high).
    Cell 1: `СТАРТ` / `22 сентября 2026 г.`; cell 2: `ДЛИТСЯ` / `41 дн`.
  - Total play inset: x 30, y **2319.97**, **315 × 62.39**, margin-top 8, padding 8,
    `mc-inset`. Label `НАИГРАНО ВСЕГО` 9.6/14.4 0.768em `#a0a0a0`;
    value `18,9 ч` **24 px / 24 px monospace** `#f4f4f4`, margin-top 4.

#### 2.5.4 Players panel

- Panel: x 16, y **2420.36**, **343 × 368.36**, `mc-panel`, overflow hidden.
- Head: x 18, y 2422.36, **339 × 44.36**; icon 16; title `ИГРОКИ 8` 12.8/19.2 700 with the
  count `8` in `#7dbb52`; right chip **63.02 × 23.17** at x 279.59, `НИКОГО` (or `N В СЕТИ`),
  9.6 px, `#7dbb52`.
- List viewport: x 18, y 2466.72, **339 × 320** (max-height 320), padding 8, overflow-y auto.
- List `ul`: x 26, y 2474.72, **323 × 398** (content taller than viewport), row gap **2**
  (`space-y-0.5`).
- Row `li`: **323 × 48**, margin-bottom 2. Link **323 × 48**, padding `6px`, gap 10,
  transparent 2 px border (becomes visible on hover), `href="/profile/<nick>"`.
  - Head **32 × 32** at x 34, y 2482.72 (2 px black border, 28 × 28 sprite).
  - Nickname **14 px / 20 px, 400** `#f4f4f4`, x 76, width 245, truncated.
  - Status square **10 × 10** at x 331, y 2493.72: `#7dbb52` for server, `#5d9c3c` for site,
    `#555` for offline.
- Row order in the capture: AlexMilash, e2e_runner, pomya, test1, test2, test3, testik123, TestUser.
  Names, count and statuses are dynamic. With ≥10 players the 320 px list scrolls; with fewer,
  the panel height shrinks (the list container is not forced to 320).
- Because the list is dynamic, the y of the achievements panel below can change; the recorded
  2812.72 assumes the 368.36-high list shown above.

#### 2.5.5 Achievements panel

- Panel: x 16, y **2812.72**, **343 × 213.91**, `mc-panel`, overflow hidden, margin-top 0
  (the side column gap provides 24).
- Head: x 18, y 2814.72, **339 × 39.91**; icon 16; title `ДОСТИЖЕНИЯ` 12.8/19.2 700.
- Body: x 18, y 2854.63, **339 × 170**, padding 8 vertical
  (`flex flex-col gap-1.5` → 6 px gap).
- Three marquee lanes, each **339 × 44.59**, at y **2862.63**, **2913.22**, **2963.81**.
  Lane 1 and 3 move left, lane 2 moves right (58 s / 66 s linear, pauses on hover/focus).
  Since the harness disables animation, the screenshot shows the untransformed start.
  Each card: `mc-panel-flat`, width **224**, padding `6px 8px`, flex row, gap **8**,
  align-items centre, height 44.59; head 26 × 26 (2 px black padding, 22 × 22 sprite), author
  **10.88 px / 13.59 px, 600**, `#f4f4f4`, achievement title **12 px / 15 px, 400**,
  `#c4c4c4`; reward icon 28 × 28 with a 20 × 20 image.
- Content is dynamic. Do not compare names, achievements or lane offsets.

### 2.6 Footer

- Footer: x 0, y **3082.63**, **375 × 124**, background `#1b1b1b`, border-top 2 px `#000`.
- Grass strip: y 3084.63, **375 × 10** (same as header grass).
- Inner: y 3094.63, **375 × 112**, padding `24px 16px`, flex column centred, gap 12.
  - `© 2026 АлопецияКрафт`: **14 px / 20 px**, `#a0a0a0`, 186.69 × 20 at x 94.16.
  - Legal: **12 px / 16 px**, `#a0a0a0`, text centred, 343 × 32 (2 lines):
    `Не является официальным продуктом Minecraft. Не одобрено Mojang AB.`
- The year is current (`new Date().getFullYear()`), so `2026` is dynamic.

---

## 3. Sticky / fixed and safe area

- Header: `position: sticky; top: 0; z-index: 50`. It stays pinned while the page scrolls.
  There is no fixed bottom bar on Home.
- Chat: **docked in the flow**, not floating. At ≤639 px the floating chat component returns
  `null`; do not overlay it.
- No element on Home uses `position: fixed` (the hidden drawer/overlay do, see the Menu spec).
- Safe area: `body` has `padding-left/right: env(safe-area-inset-left/right)` (0 at 375).
  The header has **no** status-bar padding in a normal browser; only inside Telegram it gets
  `padding-top: var(--tg-safe-top)`. In the Android app reserve the status-bar inset above the
  header and the navigation-bar inset below the footer. The measured header heights (72/80)
  exclude system bars. Do not shift content under the cutout.
- On Android, keep the page scroll behaviour: header sticky, content scrolls under it with the
  translucent `rgba(27,27,27,.95)` + 2 px blur.

## 4. Dynamic values (never compare literally)

| Location | Dynamic part |
|---|---|
| Hero online chip | online count; text switches between `Сервер онлайн` and `В сети: N` |
| Hero season chip | active season number |
| Stats panel | total players, online, achievements, seasons |
| Server IP | `NEXT_PUBLIC_MC_ADDRESS` (`192.168.0.187:25565` in this capture) |
| BlueMap | availability; placeholder vs iframe |
| Chat | all messages, authors, times, scroll position |
| Season panel | number, name, start date, duration days, total play time |
| Players panel | names, count, online status, panel height |
| Achievements | names, achievement titles, icons, marquee offset |
| Footer | copyright year |

The following are **static** and must match exactly: brand, hero title/copy, chips labels,
stats labels, “Как зайти” texts, status text, BlueMap placeholder, section headings, footer legal
text.

## 5. Reference text inventory

Visible text, in block order (rendered case):

```
АЛОПЕЦИЯКРАФТ
СЕРВЕР ОНЛАЙН
СЕЗОН 4
JAVA 1.21.1
АЛОПЕЦИЯКРАФТ
Уютный Minecraft-сервер для своих: выживание, сезоны, ивенты, музыка из пластинок и живая карта мира. Заходи — место найдётся.
IP
192.168.0.187:25565
КАРТА МИРА
СВОДКА СЕРВЕРА
ИГРОКОВ
9
СЕЙЧАС В СЕТИ
0
ДОСТИЖЕНИЙ
240
СЕЗОНОВ
4
СТАТУС
Сервер принимает игроков
КАК ЗАЙТИ НА СЕРВЕР
1
ОТКРОЙ MINECRAFT
Java Edition 1.21.1, любой лаунчер.
2
ДОБАВЬ СЕРВЕР
«Сетевая игра» → «Добавить сервер» и вставь IP.
3
ЗАХОДИ В ИГРУ
Ник — как на сайте, чтобы видеть статистику и профиль.
АДРЕС СЕРВЕРА
192.168.0.187:25565
КАРТА МИРА
BLUEMAP
Карта недоступна
Запусти Minecraft-сервер — BlueMap поднимется на порту 8100 и карта появится здесь.
ЧАТ СЕРВЕРА
LIVE
Чтобы писать сообщения, войдите или зарегистрируйтесь
ТЕКУЩИЙ СЕЗОН
ПОДРОБНЕЕ →
СЕЗОН 4
ИДЁТ
АлопецияКрафт Сезон 4
СТАРТ
22 сентября 2026 г.
ДЛИТСЯ
41 дн
НАИГРАНО ВСЕГО
18,9 ч
ИГРОКИ 8
НИКОГО
AlexMilash
e2e_runner
pomya
test1
test2
test3
testik123
TestUser
ДОСТИЖЕНИЯ
© 2026 АлопецияКрафт
Не является официальным продуктом Minecraft. Не одобрено Mojang AB.
```

## 6. Accessibility / interaction contract

- Burger `aria-label="Открыть меню"`, `aria-expanded` reflects the drawer state.
- Header is a landmark `<header>`, main content `<main>`, footer `<footer>`.
- The stats use `<dl><dt><dd>`; panel headings are `<h2>` (except the hero `<h1>`).
- Server IP is a button that copies to the clipboard and temporarily replaces the label with
  `СКОПИРОВАНО` (1.8 s); provide the same action in the app.
- “Карта мира” scrolls to the map section (`#map`) on the site; in the app it should scroll the
  Home list to the BlueMap panel.
- Chat links to login/register when the guest taps the composer.
- All images are pixel art (`image-rendering: pixelated`); render skin heads with nearest-neighbour
  filtering, never anti-aliased.

## 7. Guest vs logged-in differences (Home)

| Element | Guest | Logged in |
|---|---|---|
| Header height | 72 | **80** |
| Header right side | burger 36 × 36 | bell 36 × 36 + avatar chip 48 × 44 |
| Desktop-only “Войти”/theme | hidden at 375 | hidden at 375 |
| Hero/stats y | 72 / 494.44 | 80 / 502.44 (+8) |
| Chat composer height | 66 | 70 (+4) |
| Page height | 3206.63 | 3218.63 (+12) |
| Menu source | burger | avatar chip |
| Chat | guest CTA | input + “ОТПРАВИТЬ” |

`site-user*.png` documents the logged-in state; `metrics-user.json` has the exact values.
