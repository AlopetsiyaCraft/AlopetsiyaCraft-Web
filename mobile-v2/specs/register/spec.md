# Register — `/auth/register`

Source: `src/app/auth/register/RegisterForm.tsx`. Public page, no site header/menu.
Captured **2026-11-02 22:39 MSK**, viewport **375 × 812**, DPR 2, dark.

Screenshots:

| File | What |
|---|---|
| `site.png` | viewport, idle/empty form |
| `site-full.png` | full page (identical to the viewport), 750 × 1624 px; page is exactly 812 CSS tall |
| `metrics.json` | computed CSS / rects / text |

The content fits in 812 without scrolling and is vertically centred.

---

## 1. Page shell

Identical to Login:

| Property | Value |
|---|---|
| Root | 375 × 812, `min-height:100vh`, flex column, centred, padding **40px 16px** |
| Background | `mc-hero-bg` night scene (same exact CSS as Home §2.3) |
| Palette | forced dark |
| Content block | 375 wide, **556.13** high, from y **127.94** to **684.06**; free space above/below 127.94 |

Layout: logo (28) + 20 + panel (472.13) + 20 + back link (16) = 556.13.

## 2. Block order and geometry

| # | Block | x | y | w | h |
|---|---|---|---|---|---|
| 1 | Logo link | 83.47 | **127.94** | 208.05 | 28 |
| 1a | Grass mark | 83.47 | 127.94 | 28 | 28 |
| 1b | Wordmark | 121.47 | 127.94 | 170.05 | 28 |
| 2 | Panel | 16 | **175.94** | 343 | **472.13** |
| 2a | Grass strip | 18 | 177.94 | 339 | 10 |
| 2b | Panel head | 18 | 187.94 | 339 | **43.89** |
| 2c | Panel body | 18 | 231.83 | 339 | 414.23 |
| 3 | Back link | 139.5 | **668.06** | 96 | 16 |

### 2.1 Logo

- Same as Login (§2.1 there), shifted up 3.15 px because the panel is 6.32 px taller:
  x 83.47, y **127.94**, 208.05 × 28, margin-bottom 20; mark 28 × 28; wordmark 18 px / 28 px 700,
  letter-spacing 1.08 px, text-shadow `2px 2px 0 rgba(0,0,0,.6)`, visible `АЛОПЕЦИЯКРАФТ`.

### 2.2 Panel

- x 16, y 175.94, **343 × 472.13**, `mc-panel` (background `#2b2b2b`, 2 px black border,
  inset highlight/shadow, 4 px offset shadow).
- Grass strip x 18, y 177.94, **339 × 10**.
- Head x 18, y 187.94, **339 × 43.89**: height is 3.51 px more than Login because of the
  right-side chip (23.17 high + 2×9.6 padding + 2 border).
  - Title `РЕГИСТРАЦИЯ`: x 32.39, y 199.28, **107.95 × 19.19**, 12.8/19.2 700,
    letter-spacing 1.28 px, uppercase, `#f4f4f4`.
  - Chip `NEW PLAYER`: x **253.31**, y **197.53**, **89.3 × 22.7**, padding `2.4px 8px`,
    gap 5.6, background `#3a3a3a`, border 2 px `#000`, shadow
    `inset -1px -1px 0 rgba(0,0,0,.4)`, font **9.28 px / 13.92 px, 700,
    letter-spacing 0.7424 px, uppercase**, colour `#a0a0a0`. Source text `new player`.
- Body x 18, y 231.83, **339 × 414.23**, padding **24**. There is **no intro paragraph**;
  the form starts immediately at the body’s content box.

### 2.3 Form

- x 42, y **255.83**, **291 × 308.23**; 16 px gaps between groups and the submit.
- Hidden server-action inputs are present, not visible.

#### Field 1 — nickname + hint

- Group x 42, y **255.83**, **291 × 86.8**.
- Label `НИКНЕЙМ MINECRAFT`: **291 × 16.8**, font **11.2 px / 16.8 px, 700,
  letter-spacing 1.344 px, uppercase**, `#a0a0a0`, margin-bottom 6.
- Input `#register-nickname`, name `nickname`, type `text`, required,
  `autocomplete="username"`:
  - x 42, y **278.63**, **291 × 44**
  - padding `8px 11.2px`, 2 px `#000` border, background `#1b1b1b`, inset shadows
  - font **16 px / 24 px**, colour `#f4f4f4`
  - placeholder `Ник в игре`, colour `#a0a0a0` at 45 % opacity
- Hint `Тот же ник, что и в игре`: x 42, y **326.63**, **291 × 16**, margin-top 4,
  font **12 px / 16 px, 400**, `#a0a0a0`.

#### Field 2 — password

- Group x 42, y **358.63**, **291 × 66.8**.
- Label `ПАРОЛЬ`, same style as above.
- Input `#register-password`, name `password`, type `password`, required, `minlength=6`,
  `autocomplete="new-password"`:
  - x 42, y **381.42**, **291 × 44**, same box metrics as nickname.
  - placeholder `Минимум 6 символов`.

#### Field 3 — confirm password

- Group x 42, y **441.42**, **291 × 66.8**.
- Label `ПОДТВЕРДИТЕ ПАРОЛЬ`, same style.
- Input `#register-password-confirm`, name `confirmPassword`, type `password`, required,
  `autocomplete="new-password"`:
  - x 42, y **464.22**, **291 × 44**, same box metrics.
  - placeholder `Повторите пароль`.

#### Submit

- x 42, y **524.22**, **291 × 39.84**, `mc-btn mc-btn-primary`, type submit.
- Same metrics as Login submit: padding 10/15.2, font **14.4 px / 15.84 px, 600,
  letter-spacing 0.864 px, uppercase**, background `#5d9c3c`, text `#0f1a08`,
  inset highlights + `3px 3px 0 rgba(0,0,0,.55)`.
- Visible label `ЗАРЕГИСТРИРОВАТЬСЯ`; pending label `Регистрация…` (visible
  `РЕГИСТРАЦИЯ…`), disabled opacity 0.55.

### 2.4 Footer note

- x 42, y **584.06**, **291 × 38**, margin-top 20, padding-top 16,
  border-top 2 px `rgba(0,0,0,.4)`, font **14 px / 20 px**, `#a0a0a0`, centred.
- One line: `Уже есть аккаунт?` + link `Войти` at x **248.17**, y **602.06**,
  **46.67 × 19**, font **14 px / 20 px, 600**, `#7dbb52`, `href="/auth/login"`.
- The shorter text keeps both parts on one line, hence 38 px height vs Login’s 58.
- Hover: underline.

### 2.5 Back link

- x 139.5, y **668.06**, **96 × 16**, margin-top 20, font **12 px / 16 px, 400**,
  `#a0a0a0`, text `← На главную`, `href="/"`.

## 3. Interaction states (not in the idle screenshot)

| State | Result |
|---|---|
| Focused input | `box-shadow: inset 2px 2px 0 rgba(0,0,0,.55), 0 0 0 2px #7dbb52` |
| Pending | button disabled, opacity 0.55, label `РЕГИСТРАЦИЯ…` |
| Password mismatch | error block: 2 px black border, `rgba(214,69,69,.18)` background,
  padding 8/12, 14/20 text `#d64545`; message `Пароли не совпадают` |
| Nickname taken | same block, `Этот никнейм уже занят` |
| Password too short | same block, `Пароль должен быть минимум 6 символов` |
| Empty fields | native `required`; if it reaches the action: `Введите никнейм и пароль` / server
  `Никнейм и пароль обязательны` |
| Registration rate limit | same block, `Слишком много попыток регистрации. Подождите N мин. и попробуйте снова.` (5 attempts / 10 min) |
| Success | auto sign-in → redirect to `/profile` |

Error block sits after the confirm field, before the submit; one line is 40 high
(20 line + 16 padding + 4 border) and adds 16 px gap → submit moves down 56.
Not captured here; use it when testing error states.

## 4. Exact visible text

```
АЛОПЕЦИЯКРАФТ
РЕГИСТРАЦИЯ
NEW PLAYER
НИКНЕЙМ MINECRAFT
Ник в игре
Тот же ник, что и в игре
ПАРОЛЬ
Минимум 6 символов
ПОДТВЕРДИТЕ ПАРОЛЬ
Повторите пароль
ЗАРЕГИСТРИРОВАТЬСЯ
Уже есть аккаунт? Войти
← На главную
```

`РЕГИСТРАЦИЯ`, `NEW PLAYER`, labels and the submit are uppercased by CSS; source strings are
mixed case. Placeholders and the hint keep their case.

## 5. Fixed / sticky / safe area

- No sticky header, no fixed elements. Full-page flex column with `min-height:100vh`,
  padding 40/16; content centred while it fits.
- On Android, centre inside the safe area (status bar + navigation bar) and add insets as extra
  padding. The recorded 472.13 panel height is content height, not “remaining screen”.
- On short screens/with the IME, allow the page to scroll; do not compress fields below their
  measured heights (inputs are 44 dp, button 39.84 dp).

## 6. Dynamic values

Only error messages, pending label, and the eventual redirect are dynamic. No API data is
rendered. All layout above is static.

## 7. Accessibility

- Every input has a visible `<label>`; nickname has an additional hint tied visually below the
  input (site does not use `aria-describedby`; Android should).
- `required`, `minlength=6`, correct autocomplete values, password type for both secret fields.
- Submit is a real button and disables while pending.
- Contrast: labels `#a0a0a0` on `#2b2b2b`, hint `#a0a0a0`, button `#0f1a08` on `#5d9c3c`.
- Chip `NEW PLAYER` is decorative context; keep it as text for parity.
