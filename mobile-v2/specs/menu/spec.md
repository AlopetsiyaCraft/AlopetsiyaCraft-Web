# Menu — right-side “Меню” drawer (logged-in with player card)

Source: `src/components/Header.tsx`, `<aside aria-label="Меню сайта">`.
Reference route: `/`, drawer opened from the header. Captured **2026-11-02 22:39 MSK**,
viewport **375 × 812**, DPR 2, dark, logged in as `e2e_runner`.

Screenshots:

| File | What |
|---|---|
| `site.png` | logged-in viewport, drawer open at scroll 0 |
| `site-full.png` | full document 750 × 6438 (page 3218.63 CSS tall); the fixed drawer appears only in the first 812 px |
| `site-scrolled.png` | viewport after scrolling the drawer’s inner panel to the bottom |
| `site-guest.png` | guest drawer, viewport |
| `site-guest-full.png` | guest drawer over the full guest Home |
| `metrics.json` | logged-in geometry / styles / text |
| `metrics-guest.json` | guest geometry / styles / text |

The drawer is a **full-height right side panel**, not a bottom sheet.

---

## 1. Open / closed states

| Property | Closed | Open |
|---|---|---|
| `aside` x | **375** (fully off-screen) | **52.5** |
| Width | 322.5 | 322.5 |
| Height | 812 | 812 |
| Transform | `translateX(100%)` | `translateX(0)` |
| `aria-hidden` | `true` | `false` |
| Overlay opacity | 0, `pointer-events:none` | 1 |
| Body overflow | — | `hidden` (page scroll locked) |

- Width: `86%` of the viewport, capped at **384** (`max-w-sm`); at 375 → **322.5**.
- `position: fixed; top:0; right:0; bottom:0; z-index:70`.
- Background `#1b1b1b`; **border-left: 4px solid #000**; no radius; no shadow.
- Transition: `transform 200ms` (Tailwind default easing `cubic-bezier(.4,0,.2,1)`).
- Overlay: `position: fixed; inset: 0; z-index: 60; background: rgba(0,0,0,.65);
  backdrop-filter: blur(1px)`. It sits above the sticky header (z 50) and below the drawer.
  Tapping it closes the menu; `Esc` also closes.
- The drawer is rendered in the DOM even when closed (off-screen) — do not animate layout,
  only translate.

## 2. Drawer head

- x **56.5** (52.5 + 4 px border), y 0, **318.5 × 53.19**; flex, `align-items:center`,
  gap 9.6, padding `9.6px 14.4px`; background `#363636`; border-bottom 2 px `#000`;
  shadow `inset 0 2px 0 rgba(255,255,255,.13)`; `flex-shrink:0`.
- Grass logo: **22 × 22** at x 70.89, y 14.59; border 2 px `#000`; gradient
  `#7dbb52 0 32% / #5d9c3c 32% 45% / #8b7355 45% 100%`; inset
  `-2px -2px 0 rgba(0,0,0,.35), 2px 2px 0 rgba(255,255,255,.25)`.
- Title `Меню`: x 102.48, y 16, **216.53 × 19.19**, font **12.8 px / 19.2 px, 700,
  letter-spacing 1.28 px, uppercase**, `#f4f4f4`; truncates, flex-grow.
- Close button: **32 × 32** at x **328.61**, y **9.59**; background `#2b2b2b`;
  border 2 px `#000`; colour `#c4c4c4`; icon 16 × 16, stroke-width 2.5 (X);
  `aria-label="Закрыть меню"`; hover background `#3a3a3a`.
- Head height is 53.19 because the 32 px button is taller than the 19.2 px title.

## 3. Scroll container — logged in

- x 56.5, y **53.19**, **318.5 × 758.81**, padding **12**, `overflow-y:auto`,
  `overscroll-behavior: contain`.
- Content width: 294.5, x **68.5**.
- Scroll height **848** → scroll range **89.19 px**. The head does not scroll; only this panel.
- The panel therefore cuts off the theme row and hides the logout button at scroll 0:
  - theme row top 782.75 (only 29.25 px of its 44 px height visible above 812);
  - logout top 844.75 (fully below the fold).
- `site-scrolled.png` shows the bottom: scrollTop 89, head still at 0–53.19, player card scrolled
  out, logout visible at 755.56–799.56.

## 4. Content order and exact geometry (logged in)

| # | Block | x | y | w | h |
|---|---|---|---|---|---|
| 1 | Player card | 68.5 | **65.19** | 294.5 | **60** |
| 2 | Section “Разделы” | 68.5 | **141.19** | 294.5 | 249.19 |
| 2a | label “РАЗДЕЛЫ” | 68.5 | 141.19 | 294.5 | 13.19 |
| 2b | panel | 68.5 | 158.38 | 294.5 | 232 |
| 3 | Section “Аккаунт” | 68.5 | **406.38** | 294.5 | 341.19 |
| 3a | label “АККАУНТ” | 68.5 | 406.38 | 294.5 | 13.19 |
| 3b | panel | 68.5 | 423.56 | 294.5 | 324 |
| 4 | Section “Оформление” | 68.5 | **763.56** | 294.5 | 65.19 |
| 4a | label “ОФОРМЛЕНИЕ” | 68.5 | 763.56 | 294.5 | 13.19 |
| 4b | panel with theme row | 68.5 | 780.75 | 294.5 | 48 |
| 5 | Logout wrap | 68.5 | **844.75** | 294.5 | 44 |

Section spacing: every section has `margin-bottom: 16`; label `margin-bottom: 4`;
player card `margin-bottom: 16`; logout wrap `margin-top: 8`.

### 4.1 Player card

- Link `href="/profile/<nickname>"`, **294.5 × 60**, padding `10px 12px`, flex, gap 12,
  `mc-panel-flat` (`#363636`, 2 px black border, inset highlight/shadow), radius 0.
- Head **36 × 36** at x 82.5, y 77.19: outer black square, 2 px padding, 32 × 32 sprite;
  skin face + hat crop (8×8 + hat layer). If no skin: `#363636` tile with the first letter of the
  nickname, font size **13.44 px** (32 × 0.42), weight 700, `#c4c4c4` (`E` for `e2e_runner`
  in the capture).
- Text block x 130.5, y 77.19, **190.5 × 36**:
  - nickname **14 px / 20 px, 600**, `#f4f4f4`, one line, truncated.
  - BLD **12 px / 16 px, 400**, `#f2c94c`, `0 BLD` (`toLocaleString("ru-RU")`; e.g. `1 234 BLD`).
- Chevron **16 × 16** at x 333, y 87.19, `#a0a0a0`, stroke-width 3.

### 4.2 “Разделы” section

- Label: `РАЗДЕЛЫ`, **8.8 px / 13.2 px, 700, letter-spacing 1.584 px, uppercase**, `#a0a0a0`,
  padding `0 8px`, height 13.19.
- Panel `mc-panel-flat`, **294.5 × 232**, overflow hidden.
- Rows: height **46** (last row **44** because no bottom border), padding `12px 8px`, flex row,
  gap 12, `font 14px / 20px`, colour `#c4c4c4`, bottom border 2 px `rgba(0,0,0,.3)` except
  the last row. Hover: background `#3a3a3a`, text `#f4f4f4`.
  - Leading icon **16 × 16**, `#7dbb52`, stroke-width 2, square line caps.
  - Label fills; trailing chevron **12 × 12**, `#a0a0a0`, stroke-width 3.
- Exact rows (x 70.5, width 290.5):

| y | h | Visible text | href |
|---|---|---|---|
| 160.38 | 46 | `Статистика` | `/stats` |
| 206.38 | 46 | `Галерея` | `/gallery` |
| 252.38 | 46 | `Маркет` | `/market` |
| 298.38 | 46 | `Магазин` | `/shop` |
| 344.38 | 44 | `Сезоны` | `/seasons` |

Icons (24×24 viewBox, square caps): stats bar chart; gallery picture; market bag; shop bag/check;
seasons calendar.

### 4.3 “Аккаунт” section (only when logged in)

- Label `АККАУНТ` same style, y 406.38.
- Panel **294.5 × 324**, same row styling.
- Exact rows:

| y | h | Visible text | href |
|---|---|---|---|
| 425.56 | 46 | `Мой профиль` | `/profile/<nickname>` |
| 471.56 | 46 | `Мой аккаунт` | `/profile` |
| 517.56 | 46 | `Инвентарь` | `/inventory` |
| 563.56 | 46 | `Кошелёк` | `/wallet` |
| 609.56 | 46 | `Мои аудио` | `/music` |
| 655.56 | 46 | `Друзья` | `/profile/<nickname>/friends` |
| 701.56 | 44 | `Настройки` | `/profile/settings` |

Both `Мой профиль` and `Мой аккаунт` are present on the real site. Keep both; they point to
different routes and this is a deliberate parity requirement, not a duplicate to clean up.

- Conditional row: `Внешний вид` → `/profile/<nickname>/appearance` is rendered **only when the
  current page is the user’s own profile** (`isOwnProfile`). It is not present in this Home
  capture. When present it adds one 46 px row before the last row, so the panel becomes 370
  high and everything below shifts by 46.

### 4.4 “Оформление” section

- Label `ОФОРМЛЕНИЕ` at y 763.56.
- Panel **294.5 × 48** (`mc-panel-flat`), one row.
- Theme row: `role="switch"`, `aria-checked="true"` for dark, **290.5 × 44**, x 70.5,
  y **782.75**, padding `12px 8px`, gap 12, background transparent, font **14 px / 20 px**,
  colour `#c4c4c4`, text-align left.
  - Icon `☾` at x 78.5, **8.44 × 20**, `#f2c94c`.
  - Label `Тёмная тема`, x fill, `#c4c4c4`.
  - Track: **36 × 20** at x **317**, y 794.75, background `#5d9c3c`, border 2 px `#000`.
  - Thumb: **14 × 14** at x **337**, y 797.75, background `#f4f4f4`, border 1 px `#000`,
    translated 16 px to the right (`translate-x-4`).
- Toggling switches the whole site to the light palette and the row becomes `☀ Светлая тема`,
  track `#1b1b1b`, thumb back at x 321. The Android build is dark-only per the brief; at minimum
  render the dark state and keep the row non-dead (it can be a no-op with a note, or implement
  the light palette later).

### 4.5 Logout

- Wrap x 68.5, y **844.75**, **294.5 × 44**, margin-top 8.
- Button full width, height 44, padding `10px 12px`, gap 12, border 2 px `#000`,
  background `#2b2b2b`; text `Выйти` **14 px / 20 px**, `#d64545`, left-aligned;
  icon (logout arrow) 16 × 16, `#d64545`. This is **not** an `mc-btn` (no 3 px offset shadow).
- Logout ends at 888.75, i.e. 76.75 px below the 812 viewport. Users must scroll the drawer.

## 5. Guest drawer

Screenshots `site-guest*.png`; metrics `metrics-guest.json`.

| Element | Guest geometry |
|---|---|
| Player card | **absent** |
| “Разделы” section | x 68.5, y **65.19**, w 294.5, h 249.19; rows start y 84.38 |
| “Аккаунт” section | **absent** |
| “Оформление” section | y **330.38**; theme row y 349.56 |
| CTA wrap | y **411.56**, **294.5 × 40** (margin-top 8) |
| CTA | `mc-btn mc-btn-primary` link, full width, 40 high, padding `8px 15.2px`,
  font **14 px / 20 px**, 600, letter-spacing 0.84 px, text `ВОЙТИ`, colour `#0f1a08`,
  background `#5d9c3c`, 3 px offset shadow |
| Drawer scroll | not needed — content ends at 451.56 |

Guest row y positions: 84.38, 130.38, 176.38, 222.38, 268.38 (last 44 high).

## 6. Exact visible text (logged-in)

```
МЕНЮ

E
e2e_runner
0 BLD

РАЗДЕЛЫ
Статистика
Галерея
Маркет
Магазин
Сезоны

АККАУНТ
Мой профиль
Мой аккаунт
Инвентарь
Кошелёк
Мои аудио
Друзья
Настройки

ОФОРМЛЕНИЕ
☾
Тёмная тема

Выйти
```

Guest replaces the player card / account section / logout with the green `ВОЙТИ` button.
The player nickname is not uppercased; section labels and the title are uppercased by CSS.
`E` above is the fallback head initial, not part of the text layout.

## 7. Dynamic values

| Location | Dynamic part |
|---|---|
| Player card | nickname, BLD amount/format, skin URL, fallback initial |
| Header (behind drawer) | notification badge, user head |
| Row `Внешний вид` | present only on own profile page |
| Theme row | dark/light label, icon, switch state |
| Scroll position | content can start at 0 or at bottom; head stays fixed |
| Home content behind | online counts, chat messages, etc. — dimmed by the overlay |

Static: all section labels, row labels, title `Меню`, `Выйти`, route hrefs.

## 8. Fixed / safe area

- Drawer `position: fixed; inset-y:0; right:0`, z 70; overlay z 60; header z 50.
- No safe-area padding in the normal browser. On Android:
  - keep the drawer background under the status bar and gesture bar;
  - inset the **head** content by the status-bar height so the X button is tappable;
  - add the navigation-bar inset to the bottom of the scroll container so `Выйти` is fully
    reachable above the gesture bar.
- Do not shrink the measured widths/heights by the insets; apply insets as extra padding.
- Lock page scroll while the drawer is open (body overflow hidden), and keep the underlying page
  visually dimmed and non-interactive.

## 9. Interaction contract

- Open: guest burger (`aria-label="Открыть меню"`) or logged-in avatar chip (≤1023 px).
- Close: X button, overlay tap, `Esc`.
- Row tap navigates and closes the drawer.
- Theme switch is `role="switch"`, `aria-checked=true` in dark mode.
- Focus should be trapped inside the drawer on Android; the site does not trap it, but that is a
  web limitation, not a visual requirement.
- Drawer links are real links; maintain hrefs for deep links.

## 10. Guest vs logged-in summary

| Difference | Guest | Logged in |
|---|---|---|
| Drawer top content | none | 60 px player card + 16 gap |
| Sections start | 65.19 | 141.19 |
| Account section | absent | 341.19 high, 7 rows |
| Theme section y | 330.38 | 763.56 |
| Bottom CTA | green “ВОЙТИ”, 40 high | red “Выйти”, 44 high |
| Content height | 451.56 | 888.75 (needs 89.19 px scroll) |
| Drawer head / width | identical | identical |
