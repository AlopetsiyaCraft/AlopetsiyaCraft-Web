# Login — app vs site

Reference: `mobile-v2/specs/login/spec.md`, `site.png`.

## Evidence

| File | What |
|---|---|
| `app.png` | idle login screen, 750×1624 |
| `compare.png` | site (left) vs app (right), full 1624 px; app shows the Android status bar |

The app centres the same 549.8 dp block in the 812 dp viewport. Logo, 343×465.81 dp panel,
grass strip, 40.38 dp head, 24 dp body padding, 291 dp form column and 44 dp inputs were checked
against the spec metrics.

## Result

Match. Panel top/bottom within ~1 dp; description 3 lines; labels, placeholders and button
positions match. Pending label is `ВХОД…`; the error block matches the site's red bordered style.

## Interaction checks

- Tested with `e2e_runner`: CSRF GET → form POST to `/api/auth/callback/credentials` →
  `/api/auth/session`; cookies persisted across app restart.
- Failed login/rate-limit paths produce the site-style error block (message text from the app's
  HTTP layer / server).
- Keyboard opens over the form; after hiding it the submit button is still reachable.
- Link `Зарегистрироваться` opens Register; `← На главную` returns Home.
