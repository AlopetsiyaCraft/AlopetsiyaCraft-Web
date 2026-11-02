# Profile friends — `/profile/AlexMilash/friends` and self

Source: `src/app/profile/[nick]/friends/page.tsx`, `src/components/FriendsTab.tsx`.
Auth-gated. Captured **2026-11-02 23:39 MSK**, 375 × 812, DPR 2, dark, viewer `e2e_runner`.

Screenshots:

| File | What |
|---|---|
| `site.png` | AlexMilash: read-only friend list (1 friend) |
| `site-full.png` | same page; identical 750 × 1624 (page is exactly 812 CSS tall) |
| `site-self.png` | e2e_runner: full friends tab with search and empty list |
| `site-self-full.png` | same; identical 750 × 1624 |
| `metrics.json` | AlexMilash metrics |
| `metrics-self.json` | e2e_runner metrics |

The profile header card is **hidden** on this tab at 375 (ProfileHeaderGate shows it only on
Overview/Wall). No banner/avatar/nick card here.

---

## 1. Shared frame

- Sticky site header **375 × 80** at y 0, z 50 (grass 10 + bar 70, logged-in).
- Main content starts at y **112** (32 px top padding on the profile main container).
- Fixed bottom tab bar: x 0, y **756.41**, **375 × 55.59**, z 40, `#1b1b1b`,
  border-top 2 px `#000`, shadow `0 -2px 0 rgba(0,0,0,.4)`.
  - **Алекс** (public profile): 5 tabs **71 × 43.59** at x 6/79/152/225/298; active
    **ДРУЗЬЯ** at x 298: bg `#5d9c3c`, text `#0f1a08`, border 2 px black.
  - **Self**: 5 tabs **61.8** wide at x 6/69.8/133.61/197.41/261.2 + gear **44 × 43.59** at
    x 325 (`aria-label="Настроить блоки"`). Active friends at x 261.2.
  - Inactive labels `#a0a0a0`, 8/12 700 uppercase; icons 17.59 × 17.59.

## 2. Public profile — read-only friends

- Content wrapper: x 16, y **112**, **343 × 99.39**, flex column gap **16**.
- H1: x 16, y 112, **343 × 25**, one line:
  `Друзья ` + `AlexMilash` + ` (1)`.
  - Base `Друзья` 24/22.8 700 uppercase `#f4f4f4`;
  - accent `AlexMilash` `#7dbb52` (mc-green-light), same 24/22.8 700;
  - count `(1)` 14/20 400 `#a0a0a0`, margin-left 8.
- Friend grid: x 16, y **153**, **343 × 58.39**, 2 columns, gap **12**.
- One card at x 16, y 153, **165.5 × 58.39**, `mc-panel`, padding **10**, flex row, gap 8.
  - Avatar **32 × 32** at x 28, y 166.19 (2 px black border, 28 × 28 skin).
  - Name `testik123` x 68, y 165, **84 × 20**, font **14 px / 20 px, 500**, `#f4f4f4`.
  - `с 01.11.2026` x 68, y 185, **84 × 14.39**, font **9.6 px / 14.4 px**, `#a0a0a0`
    (source `text-[0.6rem]`).
- Empty equivalent (if no accepted friends): `mc-inset` with
  `У этого игрока пока нет друзей.` (not shown here; AlexMilash has one).
- No search, requests, add/remove controls for a public profile.

## 3. Self — full friends tab

Content wrapper x 16, y **112**, **343 × 241.64**, flex column gap **24**.

### 3.1 Title

- H1 `Друзья` x 16, y 112, **343 × 22.8**, 24/22.8 700 uppercase `#f4f4f4`
  (no accent/count in the heading).

### 3.2 Add-friend panel

- Panel: x 16, y **158.8**, **343 × 110.84**, `mc-panel`, padding **16**.
- Title `Добавить в друзья`: x 34, y 176.8, **307 × 20**, 14/20 600, margin-bottom 12.
- Search row: x 34, y **208.8**, **307 × 42.84**, gap 8.
  - Input **213.75 × 42.84**, `mc-input`: bg `#1b1b1b`, border 2 px, padding `8px 11.2px`,
    font **16 px / 22.857 px**, placeholder `Ник или часть ника`.
  - `НАЙТИ` button **85.25 × 42.84**, `mc-btn-primary`, padding `8px 15.2px`,
    font 14/20 600, uppercase, bg `#5d9c3c`, disabled until the query has ≥ 2 characters
    (disabled opacity .55).
- Search results appear under the row as `mc-inset` chips with a 28 px avatar, nickname and
  `ДОБАВИТЬ`; incoming/outgoing request sections are conditional and absent in this capture.
- Messages (`Заявка отправлена`, `Вы друзья!`, errors) appear below the row in 14/20.

### 3.3 My friends section

- Section x 16, y **293.64**, **343 × 60**.
- Heading `Мои друзья (0)`: 18/28 600; count `(0)` 14/19 400 `#a0a0a0`, margin-left 8.
- Empty text x 16, y 333.64, **343 × 20**, 14/20 `#a0a0a0`:
  `У вас пока нет друзей.`
- When friends exist, the section renders accepted-friend cards identical to the public
  card grid (2 columns at 375), each in an `mc-panel` with `p-3`, 48 px avatar, 14/20 name,
  12/16 `в друзьях с …`, and a top-right `✕` remove button.
- Incoming requests (if any) render a `Входящие заявки` section with 48 px avatar cards and
  `Принять` / `Отклонить` buttons; outgoing requests render `Исходящие заявки` with `✕`.
  None exist for the test account.

## 4. Exact visible text (captured)

Public:

```
Друзья AlexMilash (1)
testik123
с 01.11.2026
```

Self:

```
Друзья
Добавить в друзья
Ник или часть ника
НАЙТИ
Мои друзья (0)
У вас пока нет друзей.
ОБЗОР
СТЕНА
АУДИО
ФОТО
ДРУЗЬЯ
```

The gear tab has no text. `testik123` and dates are dynamic.

## 5. Dynamic values

- friend list, count, avatar/skin, since-date, request status;
- search query/results and messages;
- own vs public profile (search/add/remove only for self);
- bottom-bar gear presence (self only).

Static: header/nav geometry, panel/card/input metrics, titles, empty labels.

## 6. Fixed / safe area / interaction

- Sticky header z 50; fixed bottom bar z 40. Content scrolls behind the bar; the profile main
  has 112 px bottom padding.
- Search submits on Enter/button when query ≥ 2 chars; requests are async.
- On Android add status-bar inset above the header and navigation-bar inset below the tab bar.
- Friends-only data is auth-gated; a guest is redirected to login with a callback.

## 7. Data limitation

- AlexMilash has exactly one accepted friend; e2e_runner has none. There are no incoming or
  outgoing requests, so those conditional card layouts are documented from source only and
  are not represented by screenshots.
