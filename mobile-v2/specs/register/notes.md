# Register — app vs site

Reference: `mobile-v2/specs/register/spec.md`, `site.png`.

## Evidence

| File | What |
|---|---|
| `app.png` | idle register screen, 750×1624 |
| `compare.png` | site (left) vs app (right) |

The app centres a 556.1 dp block. The 343×472.13 dp panel, 43.89 dp head with the
`NEW PLAYER` chip, three 291 dp fields with the nickname hint and the one-line footer were
checked against the spec.

## Result

Match. Inputs are 44 dp (rendered outer border is within 1 px of the reference), the submit is
39.84 dp, helper/footer text wraps identically.

## Interaction checks

- Password mismatch: `Пароли не совпадают`; short password: `Пароль должен быть минимум 6 символов`.
- Submitting an existing nickname reaches `POST /api/auth/register` and shows the server message
  `Этот никнейм уже занят` in the red block (verified on the dev DB).
- Successful registration immediately performs the NextAuth credentials login and returns Home
  in this phase (the site redirects to `/profile`; profiles are the next milestone).
- `Уже есть аккаунт? Войти` opens Login; `← На главную` returns Home.
