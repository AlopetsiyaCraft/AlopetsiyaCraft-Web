# Menu review

**Verdict: match**

The previous mismatch was limited to the shared centred-border defect. It is fixed on the
current APK; the drawer structure and content were already correct.

## Evidence

- Site: `specs/menu/site.png`, `specs/menu/site-guest.png`,
  `specs/menu/site-scrolled.png`, `specs/menu/metrics.json`,
  `specs/menu/metrics-guest.json`
- Current app: `reviews/evidence/menu-user-375.png`, `menu-guest-375.png`,
  `menu-user-scrolled-375.png`
- Shipped comparison: `specs/menu/compare.png`, `specs/menu/compare-guest.png`
- APK installed cleanly; emulator restored to 1080×2400 / density 420.

## Previous finding — verified fixed

- Drawer player card outer width is now **294.5 dp** (site 294.5); guest CTA green interior is
  **64 px high**, i.e. the site’s 40 dp outer height; theme switch green interior is **64×32 px**
  = the site’s 36×20 dp outer switch. Bordered row/panel edges no longer overhang; inner text
  positions are unchanged.

## Verified structure

- Right-side full-height drawer, **322.5 dp** wide, 4 dp black left border, `#1b1b1b` panel,
  no radius; drawer background extends under the status/navigation bars.
- Fixed head: 22 dp grass mark, title **“МЕНЮ”** 12.8/19.2 dp 700 with 1.28 dp tracking, 32 dp
  X at the site x position.
- Player card: 36 dp head/frame, nickname 14/20 600, gold `0 BLD`, chevron; no-skin fallback
  shows **E** and is not clipped.
- Sections: “Разделы” 5 rows, “Аккаунт” 7 rows (including both “Мой профиль” and
  “Мой аккаунт”), 46/44 dp row heights; “Оформление” theme row; red “Выйти” row. Logout is
  reachable by scrolling and clears the page above the gesture bar.
- Guest drawer: no player card/account section; green “Войти” CTA at the site section position.
- Safe area: X/title are below the status bar and tappable; head stays fixed; no control under
  the cutout or gesture bar.

## Remaining differences — accepted

- The site’s 1 px `backdrop-filter` on the 65 % scrim is still not reproduced in Compose. It is
  visually negligible behind the dimmed page and is not a finish-gate blocker.
- Hand-built 16 dp icons show minor vector/anti-alias differences. Labels, geometry and hit
  targets match.
- At scroll 0 the theme section is fully below the fold on Android because the drawer body is
  inset by the status bar and clipped above the gesture bar; the site shows a 29 dp sliver.
  Scrolling reveals the theme row and logout, as required by the Android safe-area contract.
  This is an expected safe-area consequence, not arbitrary compression.
