# UI finish gate — phase 1 screens + profile shell

Re-reviewed the latest APK (`mobile-v2/app/build/outputs/apk/debug/app-debug.apk`, built
2026-11-03) on `alopetsiya` (`emulator-5554`). Captures at 750×1624 px / density 320
(375×812 dp), content below the status bar; emulator restored to 1080×2400 / density 420.

## Verdicts

| Screen | Verdict | Main reason |
|---|---|---|
| [Home](home.md) | **match** | Five foundation blockers fixed; no regression. |
| [Menu](menu.md) | **match** | Border sizing fixed; drawer structure/content correct. |
| [Login](login.md) | **match** | Typed text fixed; 343/44/40 dp geometry matches. |
| [Register](register.md) | **match** | Typed text fixed; 343×472 dp panel, 44 dp inputs. |
| [Gallery](gallery.md) | **match** | Header/title/tabs/grid/card geometry matches; font-only tab widths. |
| [Lightbox](lightbox.md) | **match** | All three previous layout errors fixed; no regression. |
| [Profile Overview](profile-overview.md) | **match** | Friends block now 108.5 dp; avatar/audio/tile and all adjacent blocks pass. |
| [Profile Wall](profile-wall.md) | **match** | Avatar, post heights and comments chip fixed; no regression. |

## Part A — foundation blockers (verified)

Input text is **`#f4f4f4`**; borders are inset (panels 343 dp, inputs 44 dp, submit 40 dp,
Menu CTA 40 dp, switch 36×20 dp); common achievement cards have no green rail; players head
34 dp and status 331–340.5 dp; grass top 3 dp is solid **`#7dbb52`** (the site reference
colour; the brief’s `#7d9752` appears to be a typo). Remaining text-width differences are
1–2 dp font-advance differences with identical line breaks/anchors.

## Gallery

Default and “Сезон 3” states match: 80 dp header, `ГАЛЕРЕЯ` at y 112, 343×86.53 dp tabs,
343 dp one-column grid, 16 dp gaps, 343×201.69 dp cards, 6/3 dp radii, no captions/upload.
Card tap, season filter and full scroll verified. Tab widths differ 1–2 dp due Monocraft
advances; accepted as font rendering. Infinite scroll/guest/loading states were not exercised.

## Lightbox — fixes verified

1. **Bar/meta divider present:** app full-width black line at raw y **620–623 px** = content
   **266.5–268 dp**, site **267–268.5 dp**; meta/comments border **340.5–344 dp** vs site
   **341–344.5 dp** (≤0.5 dp). The previous 2.5 dp meta/title shift is gone.
2. **Composer panel fixed:** panel bottom border content **444–447 px**, exactly site; outer
   height **224 dp** vs site 224.19. Textarea/buttons unchanged and aligned. Verified in
   default and reply modes.
3. **Close/arrows fixed:** close outer x **329–364.5 dp** vs site 329–365; prev starts
   **14 dp**; next ends **360.5 dp**; sizes 36/44 dp. No inset remains.

No regression in photo (371×208.69 dp), bottom bar (56 dp), meta, comments (62 dp rows,
12 dp gaps), reply banner (331×40 dp), composer, or safe area. The app’s **67.5 dp shorter
comment viewport** remains the expected safe-area consequence; photo/bar/meta/title/row
geometry is unchanged within 1 dp and controls stay above the gesture bar. No arbitrary
compression was found.

Verified actions this pass: open, next (1/7→2/7), close, reply state, composer open in default
and reply modes. Share/like/send and 7→1 wrap were not re-run; no code path changed for them.

## Profile shell — Overview + Wall

- Header card geometry passes: non-self **343×327.17 at (16,112)** with grid start **459.5**;
  self **343×369.97**, edit button **32 dp at y 427.97**, grid start **502.5**. No
  friend/request buttons; only self has “Изменить профиль”.
- **Avatar fixed:** 96×96 dp with 104×104 frame, content (34,250), for both Alex and the self
  “Нет скина” tile; no squash/blank gap. See current `profile-avatar-compare.png`.
- **Audio fixed:** Overview covers 44×44, title 14/20, artist 12/16; panel 336.38 dp.
- **Friends fixed:** 3-column 36×36 heads, 12/16 names below, **56 dp tile**, **64 dp body**;
  outer panel measured **108.5 dp** (raw y 1135–1351) vs site 108.38 dp. Adjacent 16 dp gaps
  and season/photo/top blocks are unchanged.
- Tabs: five **71 dp** tabs (self **61.8 + 44 dp gear**), fixed, safe-area padded, active
  green.
- **Wall fixed:** collapsed/expanded posts **157.66 / 436.5 dp**, comments chip
  **172.56×26.05 dp** with `💬`; avatar and all Wall states pass.
- Wall showcase **343×317.64** (app ≈317.5), audio sidebar 389.19, friends sidebar 127.19,
  3 comments/2 replies with 42 dp indent, input 173.06 + send 125.94, empty self composer and
  keyboard-safe composer, active “Стена” tab, safe-area header/tabs.

## Evidence index

`reviews/evidence/`: `home-375.png`, `home-logged-in-375.png`, `home-players-375.png`,
`home-achievements-375.png`, `home-grass-compare.png`, `menu-user-375.png`,
`menu-guest-375.png`, `menu-user-scrolled-375.png`, `login-375.png`, `login-filled-375.png`,
`register-375.png`, `register-filled-375.png`, `gallery-375.png`,
`gallery-season-3-375.png`, `gallery-bottom-375.png`, `lightbox-375.png`,
`lightbox-reply-375.png`, `lightbox-composer-375.png`, `lightbox-composer-reply-375.png`,
`lightbox-divider-compare.png`, `lightbox-composer-compare.png`,
`profile-overview-alex-375.png`, `profile-overview-self-375.png`,
`profile-overview-stats-375.png`, `profile-overview-friends-375.png`,
`profile-overview-audio-rows-375.png`, `profile-avatar-compare.png`,
`profile-wall-post-375.png`,
`profile-wall-comments-375.png`, `profile-wall-empty-375.png`, `profile-wall-composer-375.png`,
`app-icon-launcher-1080.png`.

No app code, specs or site code were edited; nothing was committed.
