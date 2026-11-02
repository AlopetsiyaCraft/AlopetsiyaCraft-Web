# Seasons — `/seasons` and `/seasons/1/*`

Source: `src/app/seasons/page.tsx`, `src/app/seasons/[number]/layout.tsx` + tab pages.
Captured **2026-11-02 23:41 MSK**, 375 × 812, DPR 2, dark, logged in as `e2e_runner`.

Screenshots:

| File | What |
|---|---|
| `site.png` | `/seasons` list (4 seasons) |
| `site-full.png` | full list 750 × 1634 (816.5 CSS) |
| `site-map.png` | `/seasons/1/map` (also the final page of `/seasons/1`) |
| `site-map-full.png` | full map page (812 CSS) |
| `site-results.png` / `site-results-full.png` | `/seasons/1/results` (829.86 CSS) |
| `site-screenshots.png` / `site-screenshots-full.png` | `/seasons/1/screenshots` (1301.28 CSS) |
| `site-build.png` / `site-build-full.png` | `/seasons/1/build` (1103.53 CSS) |
| `metrics.json` + `metrics-map/results/screenshots/build.json` | per-route metrics |

`/seasons/1` itself is a **307 redirect** to `/seasons/1/map`; the map capture is the result.
The season chat is covered in `chat/spec.md`.

---

## 1. Seasons list — `/seasons`

- Sticky header **375 × 80** at y 0, z 50; no bottom navigation.
- Main x 0, y 80, **375 × 736.5**, padding **40px 16px**, max-width 1152.
- Page **816.5**, so it scrolls 4.5 px.
- Title row: x 16, y **120**, **343 × 28.5**.
  - H1 `ВСЕ СЕЗОНЫ` **212 × 28.5**, 30/28.5 700 uppercase, shadow 3 px.
  - Chip `ВСЕГО: 4` x **276.88**, y 124.11, **82.13 × 24.39**, 10.4/15.6 uppercase,
    `#c4c4c4`, `mc-chip`.
- Grid x 16, y **172.5**, **343 × 604**, 1 column, gap **20**.
- Four cards, each **343 × 136** at y **172.5, 328.5, 484.5, 640.5**:
  - link block `mc-panel`, border 2 black, offset shadow.
  - top strip **339 × 8** at x 18, y +2: active `#5d9c3c`; archive `#4a4a4a`.
  - inner content x 18, y +10, 339 × 124, padding **24** (so content x 42, y +26).
  - eyebrow `СЕЗОН N`: 12/16, uppercase, letter-spacing 2.4 px, `#7dbb52`.
  - title e.g. `АлопецияКрафт Сезон 4`: 20/28 700, width 201.64, wraps to 2 lines
    (56 high), y +54.
  - chip at right x **255.64**, y +34: `АКТИВНЫЙ` 77.36 × 23.17 for season 4;
    `АРХИВ` 55.84 × 23.17 for 3/2/1. 9.6/14.4 uppercase.
- No other content; page bottom is 816.5.

## 2. Season layout (all `/seasons/1/*`)

- Header y 0, h 80, sticky.
- Main `max-w-7xl`, padding **32px 16px**; content begins y 80.
- Season header: x 16, y **112**, **343 × 96**:
  - eyebrow `Сезон 1`: y 112, **343 × 20**, 14/20 `#5d9c3c` (mixed case);
  - H1 `АлопецияКрафт Сезон 1`: y **136**, **343 × 72**, 30/36 700, wraps to 2 lines.
- Tabs: x 16, y **240**, **343 × 86.53**, `mc-panel-flat` (`#363636`, 2 px black border,
  padding 6, gap 4), flex-wrap into 2 rows. Buttons **33.27** high, padding `6px 16px`,
  11.52/17.28 700 uppercase, letter-spacing 0.9216, 2 px border:
  | Tab | x | y | w | Active |
  |---|---|---|---|---|
  | `ИТОГИ` | 24 | 248 | 79.02 | results page |
  | `КАРТА` | 107.02 | 248 | 79.02 | map page |
  | `ФОТО` | 190.03 | 248 | 70.42 | screenshots page |
  | `ЧАТ` | 264.45 | 248 | 61.81 | chat page |
  | `СБОРКА` | 24 | 285.27 | 87.63 | build page |
  Active: bg `#5d9c3c`, text `#0f1a08`, border `#000`. Inactive: transparent border,
  text `#a0a0a0`.
- No bottom navigation; page scrolls.

## 3. Map tab — `/seasons/1/map` (redirect target)

- Main height **570.53**, page exactly **812**.
- Map panel: x 16, y **350.53**, **343 × 244**, `mc-panel`, overflow hidden.
  - No `mc-head` on this tab; content is the placeholder inset x 30, y **364.53**,
    **315 × 216**, padding `40px 24px`, gap 8, centred, `mc-inset`.
  - Map icon tile 48 × 48; `Карта недоступна` 14/20 600 `#c4c4c4`;
    `Запусти Minecraft-сервер — BlueMap поднимется на порту 8100 и карта появится здесь.`
    12/16 `#a0a0a0`.
- The site redirects `/seasons/1` → `/seasons/1/map` (307). A real BlueMap iframe would
  replace the placeholder if port 8100 were available.

## 4. Results tab — `/seasons/1/results`

- Content x 16, y **350.53**, **343 × 447.33**, gap 20.
- Title row: `ИТОГИ СЕЗОНА` 24/22.8 at (16,350.72), chip `АРХИВ` at right
  (season 1 is archived).
- Timeline panel: x 16, y **393.7**, **343 × 135.89**; head **43.89** (`ТАЙМЛАЙН` + `0`);
  empty body `События сезона ещё не добавлены.` (14/20 muted, padding 24).
- Rewards panel: x 16, y **549.59**, **343 × 115.89**; head **43.89** (`НАГРАДЫ` + `—`);
  empty `Награды ещё не объявлены.` (14/20 muted).
- Winners panel: x 16, y **685.48**, **343 × 112.38**; head **40.38** (`ПОБЕДИТЕЛИ`);
  empty `Итоги сезона ещё не внесены.` (14/20 muted).
- Page **829.86**; no events/rewards/results exist for season 1.
- If present, events render a timeline with 32 × 32 icon tiles; rewards render a 1/2/3-column
  card grid; winners render a divided list with place medals. Not captured.

## 5. Screenshots tab — `/seasons/1/screenshots`

- This tab is a **fixed-season gallery** (`GalleryFeed fixedSeasonId`), so there are no
  season filter chips.
- Content `py-8`: x 16, y **350.53**, **343 × 918.75**.
- Feed/grid: x 16, y **382.53**, **343 × 854.75**, one column, gap 16.
- **4 photos**, each card **343 × 201.69** at y **382.53, 600.22, 817.91, 1035.59**:
  same anatomy as `gallery/spec.md` cards — 6 px padding, 2 px black border, radius 6,
  327 × 185.69 inner mat with radius 3, 323 × 181.69 16:9 image, 4 px offset shadow.
  No captions/metadata visible.
- Page **1301.28**. Tapping a photo opens the same lightbox as the main gallery
  (`lightbox/spec.md`).

## 6. Build tab — `/seasons/1/build`

- Content `py-8`: x 16, y **350.53**, **343 × 721**.
- Panel: x 16, y **382.53**, **343 × 657**, `mc-panel`, padding **32**.
- Icon 📦: x 50, y **416.53**, **275 × 60**, font **60 px / 60 px**.
- Title `СБОРКА ДЛЯ СЕЗОНА 1`: x 50, y **492.53**, **275 × 19**, 20/19 700 uppercase.
- Description `Скачайте сборку модов для подключения к серверу`: x 50, y 519.53,
  **275 × 48**, 16/24 `#c4c4c4`.
- Since no modpack URL exists:
  - `Ссылка на сборку пока не добавлена.` (14/20 muted, x 50, y 591.53, 275 × 40);
  - inset x 50, y **663.53**, **275 × 80**, padding 8/16, 14/20 muted:
    `Администратор может добавить ссылку в настройках сезона`.
- Divider block at x 50, y **775.53**, **275 × 230**, border-top 2 px, padding-top 24,
  margin-top 32; `Инструкция по установке:` 16/24, weight 500, letter-spacing 0.32 at
  y 801.53, then a numbered list (x 50, y 841.53, 275 × 164, 14/20 secondary): download,
  unpack, launch Fabric/Forge, connect.
- Page **1103.53**. If `season.modpackUrl` exists, a green `Скачать сборку` button replaces
  the missing-link text.

## 7. Exact visible text

List:
```
ВСЕ СЕЗОНЫ
ВСЕГО: 4
СЕЗОН 4 / АлопецияКрафт Сезон 4 / АКТИВНЫЙ
СЕЗОН 3 / АлопецияКрафт Сезон 3 / АРХИВ
СЕЗОН 2 / АлопецияКрафт Сезон 2 / АРХИВ
СЕЗОН 1 / АлопецияКрафт Сезон 1 / АРХИВ
```

Season header/tabs:
```
Сезон 1
АлопецияКрафт Сезон 1
ИТОГИ КАРТА ФОТО ЧАТ СБОРКА
```

Map/results/build text is in §3/§4/§6. Chat tab is empty (see `chat/spec.md`).

## 8. Dynamic values

- season count/list/names/numbers/active state, card strip/chip state;
- current season number/name in the header;
- map availability (placeholder vs iframe);
- events, rewards, winners, places and amounts;
- season photos (4 here) and their images/captions;
- modpack URL/download button vs missing state;
- active tab.

Static: page/header/tabs/card/panel geometry, labels, empty messages, build instructions.

## 9. Fixed / safe area / interaction

- Sticky header z 50; no bottom navigation. All season tabs scroll normally.
- `/seasons/N` redirects to `/seasons/N/map`; preserve the redirect if deep links are kept.
  Tab links use the `/seasons/<n>/{results,map,screenshots,chat,build}` routes.
- On Android add status-bar inset above the header and navigation-bar inset below content.
- The screenshots tab opens the gallery lightbox; no separate lightbox layout for seasons.

## 10. Data limitations

- Season 1 is an archive: results (timeline/rewards/winners) are empty, and the build has no
  modpack URL. Those filled layouts are documented from source only.
- BlueMap is unavailable (port 8100), so only the “Карта недоступна” placeholder is captured;
  no iframe map reference.
- Season 1 has 4 photos, which are real; the other season counts are not individually captured.
