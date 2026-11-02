# Settings — `/profile/settings` + `/profile/settings/layout`

Source: `src/app/profile/settings/page.tsx`, `SettingsForm`, `ProfileCustomizationForm`,
`DiscordLinkCard`, `ProfileLayoutForm`. Auth-gated (own account only).
Captured **2026-11-02 23:39 MSK**, 375 × 812, DPR 2, dark, viewer `e2e_runner`.

Screenshots:

| File | What |
|---|---|
| `site.png` | settings, viewport at scrollY = 0 |
| `site-full.png` | full settings page 750 × 7502 (3751.25 CSS tall) |
| `site-layout.png` | `/profile/settings/layout`, viewport |
| `site-layout-full.png` | full layout page 750 × 2864 (1431.67 CSS tall) |
| `metrics.json` | settings metrics |
| `metrics-layout.json` | layout metrics |

The settings page is **inside the site header but outside the profile layout**: no profile
banner/avatar and **no bottom tab bar**. `/profile/settings/layout` is a separate page with its
own block-order editor.

---

## 1. Shared page shell

- Sticky site header **375 × 80** at y 0, z 50 (logged-in).
- Content starts at y **80**. No fixed bottom bar.
- Page background `#121212`; fonts/panels/buttons are the shared design system
  (`home/spec.md` §1).
- Settings root: x 0, y 80, **375 × 3671.25**, padding **48px 16px**.
- Layout root: x 0, y 80, **375 × 1351.67**, padding `48px 16px` (max-width 896 centered).

## 2. Settings page — block order

| # | Block | x | y | w | h |
|---|---|---|---|---|---|
| 1 | Back link | 16 | **131** | 158.67 | 19 |
| 2 | H1 | 16 | **176** | 343 | 22.8 |
| 3 | Settings form column | 16 | **230.8** | 343 | 1351.59 |
| 3a | Nickname card | 16 | **230.8** | 343 | **219.22** |
| 3b | Appearance card | 16 | **474.02** | 343 | **1108.38** |
| 4 | Profile customization card | 16 | **1606.39** | 343 | **1540.11** |
| 5 | Profile blocks card | 16 | **3170.5** | 343 | **220.38** |
| 6 | Discord card | 16 | **3414.88** | 343 | **288.38** |

- Back link `← Назад к профилю`: 158.67 × 19, 14/20, `#5d9c3c`, `href="/profile"`.
- H1 `НАСТРОЙКИ АККАУНТА`: x 16, y 176, **343 × 22.8**, 24 px / 22.8 px 700,
  letter-spacing 0.96 px, text-shadow 3 px.
- Settings form column gap: **24** between the two cards (`space-y-6`).
- Sections 4–6 have `margin-top: 24` from the previous block.
- No admin link for `e2e_runner` (role user); an admin would see a `🛡 Админка` button above
  the form.

## 3. Nickname card

- Card: x 16, y 230.8, **343 × 219.22**, `mc-panel`.
- Head: 339 × 40.38 at (18, 232.8), `mc-head`; title `НИКНЕЙМ`.
- Body: padding **24**.
  - Label `Ваш никнейм`: x 42, y 297.17, **163.23 × 20**, 14/20 `#c4c4c4`.
  - Input: x 42, y **325.17**, **163.23 × 42.84**, `mc-input`, value `e2e_runner`,
    font 16/22.857, padding 8/11.2.
  - `ИЗМЕНИТЬ` button: x **217.23**, y **328.02**, **115.77 × 40**, `mc-btn-primary`,
    padding `8px 15.2px`, 14/20 600; disabled (same nickname + 0 paid changes), opacity .55.
  - Hint: x 42, y **376.02**, **291 × 48**, 12/16 `#a0a0a0`; text
    `3-16 символов: буквы, цифры, подчёркивание. Оплаченных смен: 0 · купить в магазине`.
    The `0` is red (`#d64545`); the link is green `#7dbb52`, x 42, y 408.02, 136 × 16.

Nickname change requires a paid credit from the shop; the button is disabled otherwise.

## 4. Appearance card

- Card x 16, y **474.02**, **343 × 1108.38**, `mc-panel`.
- Head 339 × 40.38 at (18, 476.02), title `ВНЕШНИЙ ВИД`.
- Body padding **24**:
  - Intro paragraph: x 42, y 540.39, **291 × 80**, 14/20 `#c4c4c4`, margin-bottom 24:
    `Загрузите PNG файл скина (64x64) или плаща (64x32, 22x17, 46x22). Сайт определит тип автоматически.`
- Skin viewer placeholder: x 42, y **644.39**, **300 × 400**, `mc-inset`, flex centred,
  text `У вас нет скина и плаща` (14/20 muted). It is 300 wide inside a 291 content column
  (9 px overflow to the right of the body content box; within the page).
- Model inset: x 42, y **1084.39**, **291 × 196**, `mc-inset`, padding 16.
  - Label `Модель персонажа` x 60, y 1102.39, 14/20, medium.
  - Two buttons at y 1130.39, height **60**:
    `СТИВ (ШИРОКАЯ)` x 60, **125.94**; `АЛЕКС (ТОНКАЯ)` x 193.94, **121.06**.
    Both `mc-btn`; the selected model gets `mc-btn-primary` (default STIV).
  - Hint x 60, y 1198.39, **255 × 64**, 12/16 muted.
- Dropzone: x 42, y **1296.39**, **291 × 144**, dashed 2 px `#4a4a4a`, padding 32,
  text `Перетащите файл сюда или нажмите для выбора` (14/20) and
  `Только .png (скин или плащ Minecraft)` (12/16 muted); hidden file input
  (`accept=".png"`) is not visible.
- Help inset: x 42, y **1456.39**, **291 × 100**, `mc-inset`, padding 16:
  `Где скачать:` (14/20 medium), `Скины: namemc.com`, `Плащи: laby.net` (12/16 links).
- There is no visible Save/Remove button in the idle state because no file is selected and
  there is no skin/cape. After choosing a file, a save row appears and an upload error/status
  line can appear at the bottom of the right column.

## 5. Profile customization card

- Card x 16, y **1606.39**, **343 × 1540.11**, `mc-panel`, overflow hidden.
- Head 339 × 40.38 at (18, 1608.39), title `ОФОРМЛЕНИЕ ПРОФИЛЯ`.
- Form x 18, y 1648.77, **339 × 1495.73**, padding **24**, gap **24**.

| Section | x | y | w | h | Contents |
|---|---|---|---|---|---|
| Цвет ника | 42 | 1672.77 | 291 | 184 | 7 colour buttons + custom colour |
| Фон профиля | 42 | 1880.77 | 291 | 379.77 | 7 preset tiles + custom background card |
| Рамка аватара | 42 | 2284.53 | 291 | 100 | `Без рамки` only |
| Соцсети | 42 | 2408.53 | 291 | 455.97 | 6 labelled inputs |
| Витрина достижений | 42 | 2888.5 | 291 | 168 | empty achievements |
| Save | 42 | 3080.5 | 168.27 × 40 | — | `НЕТ ИЗМЕНЕНИЙ`, disabled |

- Section headings are 14/20 700 uppercase, letter-spacing 1.4 px.
- **Nick colour** buttons are 32 high, padding `6px 10px`, border 2 px;
  active is green (`bg #5d9c3c`, text `#0f1a08`); each has a 12 × 12 colour square.
  Positions in a 2-column wrap:
  `Обычный` (42,1700.77,100×32), `Зелёный` (150,1700.77,100×32),
  `Золотой` (42,1740.77,100×32), `Синий` (150,1740.77,84×32),
  `Фиолетовый` (42,1780.77,124×32), `Красный` (174,1780.77,100×32),
  `Белый` (42,1822.77,84×32), custom label `Свой` (134,1820.77,92×36) with a
  32 × 24 `<input type=color>` at (184,1826.77).
- **Background tiles**: 3 columns, gap **8**; each **91.66 × 65.92**, 2 px border. Labels:
  `Пиксельный` (42,1908.77), `Трава` (141.66), `Нижний мир` (241.33),
  `Энд` (42,1982.69), `Океан` (141.66), `Закат` (241.33), `Ночь` (42,2056.61).
  Active tile border `#7dbb52`; inactive `#000`.
- Custom background card: x 42, y **2134.53**, **291 × 126**, border 2 px; text
  `Свой фон`, `Разовая покупка в магазине — 100 BLD.`, button `КУПИТЬ В МАГАЗИНЕ`
  x 56, y 2214.53, **176.25 × 32**.
- **Frame**: only `Без рамки` button x 42, y 2312.53, **120 × 32**; hint x 42, y 2352.53,
  **291 × 32** 12/16 muted. Other frames unlock in the shop.
- **Socials**: 6 fields, each label 291 × 61.33 (label text + 4 px gap) and input
  **291 × 41.33**, `mc-input`, font 16. Labels/placeholders:
  `Discord` / `username или ссылка` (y 2456.53),
  `Telegram` / `@telegram` (2529.86),
  `YouTube` / `@youtube` (2603.19),
  `Twitch` / `@twitch` (2676.52),
  `GitHub` / `@github` (2749.84),
  `Сайт` / `https://example.com` (2823.17).
- **Featured achievements**: heading, hint `Выбери до 3 достижений, которые будут видны в
  профиле. Сейчас выбрано: 0/3.` (291 × 48, 12/16), empty inset x 42, y 2968.5,
  **291 × 88**, 14/20 muted:
  `У тебя пока нет достижений — они появятся, когда сервер их пришлёт.`
  (No achievement list exists for the test account.)
- Save button x 42, y **3080.5**, **168.27 × 40**, `mc-btn-primary`, text `НЕТ ИЗМЕНЕНИЙ`,
  disabled; saving state `Сохраняем…` / messages appear above it.

## 6. Profile blocks card

- Card x 16, y **3170.5**, **343 × 220.38**, `mc-panel`.
- Head 339 × 40.38 at (18, 3172.5), title `БЛОКИ ПРОФИЛЯ`.
- Body padding 16, text (14/20 secondary):
  `Порядок, ширина и видимость блоков на вкладке «Обзор». Открывается прямо в профиле — блоки можно таскать и растягивать.`
- Link/button `НАСТРОИТЬ БЛОКИ` x 34, y **3340.88**, **158.81 × 32**,
  `href="/profile/e2e_runner?edit=1"`, `mc-btn-primary`, padding 6/12, 12/16 600.

## 7. Discord card

- Card x 16, y **3414.88**, **343 × 288.38**, `mc-panel`.
- Head 339 × 40.38 at (18, 3416.88), title `ИНТЕГРАЦИЯ DISCORD`.
- Text x 42, y 3481.25, **291 × 140**, 14/20 secondary:
  `Нажми «Привязать Discord» — откроется страница авторизации Discord, где нужно нажать «Авторизовать». Сайт привяжет аккаунт, а бот добавит тебя на сервер и поставит ник и аватарку с сайта.`
- Button `ПРИВЯЗАТЬ DISCORD` x 42, y **3637.25**, **235.33 × 40**, `mc-btn-primary`,
  padding 8/15.2, 14/20 600, with Discord icon.
- OAuth is configured in this environment. If Discord is already linked, the card instead
  shows `Привязан Discord: <id>` + `Отвязать`; if OAuth is not configured, it shows the
  `.env` explanatory text.

## 8. Layout page — `/profile/settings/layout`

This is a distinct page for the profile block order/width/visibility editor.

| Block | x | y | w | h |
|---|---|---|---|---|
| Back link `← Назад к настройкам` | 16 | 131 | 186.67 | 19 |
| H1 `БЛОКИ ПРОФИЛЯ` | 16 | 176 | 343 | 22.8 |
| Intro | 16 | 202.8 | 343 | 80 |
| Block list | 16 | **306.8** | 343 | 972.88 |
| Actions row | 16 | **1291.67** | 343 | 32 |
| Hint | 16 | 1335.67 | 343 | 48 |

- Intro 14/20 secondary: `Порядок, ширина и видимость блоков на вкладке «Обзор». Настройка применяется сразу для всех, кто открывает твой профиль.`
- List gap **8**, rows are bordered `#000`, bg `#2b2b2b`, padding `8px 12px`.
  Eight rows (title / hint, height):
  1 `Статистика` — 143.39
  2 `Радар` — 114.61
  3 `Топы` — 129
  4 `Достижения` — 114.61
  5 `Сезон` — 114.61
  6 `Друзья` — 100.22
  7 `Фото` — 100.22
  8 `Аудио` — 100.22
- Row 1 structure: number `1` x 30, y 355.58, 20 × 14.39 (10/12 mono muted); title/hint
  column x 58, width 48.34 (title 14/20 600, hint 10/12 muted); width `<select>`
  x **114.34**, y 344.77, **164.38 × 36** (`mc-input`, font **16 px / 24 px** (mobile select override), options
  `Треть / Половина / Две трети / Пять шестых / Вся ширина`); visible checkbox label
  x **286.72**, y 354.61, **58.28 × 16.31** with a 16 × 16 checkbox; arrows `↑` `↓`
  x 30/61.56, y 416.75, 27.56 × 23.44. Rows with shorter heights wrap the arrows onto a
  new line, which is why heights differ.
- **375 px layout issue:** the title/hint column is only **48.34 px** wide, so hints wrap into
  many lines and the select/checkbox can visually overlap the hint text (see
  `site-layout.png`). This is the real web layout; do not “fix” it silently in the app
  without a design decision.
- Actions at y 1291.67: `СОХРАНИТЬ РАСКЛАДКУ` x 16, **193.69 × 32**, primary;
  `СБРОСИТЬ` x 217.69, **97.77 × 32**, secondary.
- Hint 12/16 muted: `Порядок блоков общий для всех, кто смотрит профиль. Скрытые блоки не показываются никому.`
- Saving/reset/error messages appear above the list (bordered full-width); not present in
  the idle capture.

## 9. Exact visible text (abridged)

```
← Назад к профилю
НАСТРОЙКИ АККАУНТА
НИКНЕЙМ
Ваш никнейм
ИЗМЕНИТЬ
3-16 символов: буквы, цифры, подчёркивание. Оплаченных смен: 0 · купить в магазине
ВНЕШНИЙ ВИД
Загрузите PNG файл скина (64x64) или плаща (64x32, 22x17, 46x22). Сайт определит тип автоматически.
У вас нет скина и плаща
Модель персонажа
СТИВ (ШИРОКАЯ)
АЛЕКС (ТОНКАЯ)
Перетащите файл сюда или нажмите для выбора
Только .png (скин или плащ Minecraft)
Где скачать:
Скины: namemc.com
Плащи: laby.net
ОФОРМЛЕНИЕ ПРОФИЛЯ
ЦВЕТ НИКА / ФОН ПРОФИЛЯ / РАМКА АВАТАРА / СОЦСЕТИ / ВИТРИНА ДОСТИЖЕНИЙ
НЕТ ИЗМЕНЕНИЙ
БЛОКИ ПРОФИЛЯ
НАСТРОИТЬ БЛОКИ
ИНТЕГРАЦИЯ DISCORD
ПРИВЯЗАТЬ DISCORD
```

Full control labels/placeholders are in §3–§7. Dynamic values are in §10.

## 10. Dynamic values

- nickname, paid name-change credits (0), skin/cape URLs, selected skin model;
- profile colours, background preset/image, unlocked frames, socials, featured achievements;
- Discord link state/ID (and whether OAuth is configured);
- block layout order/width/visibility;
- validation/status messages, save enabled state, upload progress/errors;
- admin link and admin-only content.

Static: card/head/metrics, section positions in the current layout (unless the user changes
content), labels, empty-state text, layout row structure.

## 11. Fixed / safe area / interaction

- Sticky site header z 50; **no bottom navigation** on Settings or Layout.
- No fixed elements besides the header; pages scroll normally. Settings is 3751.25 tall,
  Layout 1431.67.
- On Android apply the status-bar inset above the header and the navigation-bar inset at the
  bottom; keep the 48 px page padding.
- File inputs are hidden; drag/drop and click both open the PNG picker. Only 64×64 skin and
  64×32/22×17/46×22 cape PNGs are accepted.
- All forms are auth-gated to the current session; no way to edit another user here.

## 12. Data limitations

- The test account has no skin/cape, 0 name-change credits, no achievements, no socials,
  and only the default frame unlocked. Those filled states are not captured.
- The profile layout editor is captured in its default 8-block state; a saved custom order
  would change row values/heights only, not the row anatomy.
- `/profile/settings` contains an unconfigured/configured Discord branch; here OAuth is
  configured and the button is visible.
