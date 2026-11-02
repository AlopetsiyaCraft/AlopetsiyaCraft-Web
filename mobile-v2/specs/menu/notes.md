# Menu — app vs site

Reference: `mobile-v2/specs/menu/spec.md`, `site.png` (logged in), `site-guest.png`.

## Evidence

| File | What |
|---|---|
| `app.png` | logged-in drawer, scroll 0 |
| `app-guest.png` | guest drawer, scroll 0 |
| `compare.png` | site vs app, logged in |
| `compare-guest.png` | site vs app, guest |

App screenshots are 750×1624; the comparison crops the 87 px status bar and 48 px gesture area from the app and
uses the same 1489 px height from the site reference.

## Result

- Right-side full-height panel, width 86 % (322.5 dp at 375), 4 dp left border, head 53.2 dp
  with grass mark / “МЕНЮ” / X.
- Logged-in: player card 60 dp (head, nickname, gold BLD), “Разделы” 5 rows, “Аккаунт” 7 rows
  (including both “Мой профиль” and “Мой аккаунт”), “Оформление”, scrollable logout.
- Guest: no player card or account section; theme section + full-width green “ВОЙТИ”.
- Row heights (46/44), labels, icons, switch state and bottom CTA match the measurements.
- The theme row is intentionally dark-only and emits a note when tapped.

## Known deviations

- The overlay uses 65 % black without the site's 1 px backdrop blur; Compose has no cheap
  backdrop-filter, and the dimmed Home is already unreadable behind the scrim.
- The drawer's scroll range differs by a few dp because the logout wrapper and section margins
  are rounded to whole dp. Logout is reachable; `site-scrolled.png` is the reference.
- Icons are hand-built 24×24 vectors that follow the site's path data closely; a few small
  anti-aliasing differences remain at 16 dp.
