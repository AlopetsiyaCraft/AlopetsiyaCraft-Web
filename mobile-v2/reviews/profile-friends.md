# Profile Friends review

**Verdict: match**

Fresh install of `mobile-v2/app/build/outputs/apk/debug/app-debug.apk` (built 2026-11-03
04:17), emulator 750×1624 px @ 320 dpi (375×812 dp), logged in as `e2e_runner`. The profile
header card is hidden on both variants; content starts at 112 dp.

## Evidence

- Site: `specs/profile-friends/site.png`, `site-self.png`, `metrics.json`,
  `metrics-self.json`
- App: `reviews/evidence/profile-friends-alex-375.png`,
  `profile-friends-self-375.png`, `profile-friends-search-375.png`,
  `profile-friends-outgoing-375.png`
- 1:1 comparisons: `profile-friends-compare-alex-375.png`,
  `profile-friends-compare-self-375.png` — **1504×1489**, site 750 px + 4 px divider + app
  750 px; app removes only the 87 px status bar and 48 px gesture area; site is cropped to
  1489 px from the top. No resizing.

## Public profile — read-only list

| Item | Site | App |
|---|---|---|
| H1 line | (16,112) 343×25; `ДРУЗЬЯ ALEXMILASH` + `(1)` | ink x 15.5–337, y 113.5–135.5; accent `#7dbb52`; count `(1)` muted |
| Grid | (16,153) 343×58.39, 2 columns, gap 12 | same start; card 165.5 dp wide |
| Card 1 | 165.5×58.39 at (16,153) | raw y 393–509 = **165.5×58.5** (+0.11 dp) |
| Avatar | 32×32 (28 skin + 2 px border) at x 28 | 32 dp at x 28; 28 dp skin |
| Name | `testik123`, x 68, 14/20, 500 | x 68, ink 68.5–151.5, same size |
| Date | `с 01.11.2026`, x 68, 9.6/14.4 | x 68, ink 188.5–195.5, same size |

No search, requests or add/remove controls are shown on the public profile.

## Self — search, requests, own list

| Item | Site | App |
|---|---|---|
| H1 `ДРУЗЬЯ` | (16,112) 343×22.8 | line starts y 112; ink 114–134.5 |
| Add panel | (16,158.8) **343×110.84** | raw y 405–626 = **343×111 at y 159** |
| Panel title | 307×20 at y 176.8, 14/20 600 | same position; `Добавить в друзья` |
| Search row | 307×42.84 at y 208.8 | y 209–251.5; input 213.75 / button 85.25, gap 8 |
| `НАЙТИ` | 85.25×42.84, disabled under 2 chars | same; disabled opacity when empty |
| My friends section | (16,293.64); heading 18/28, empty 14/20 at y 333.64 | heading ink 300.5–317.5; empty ink 337–351; same anchors |
| Empty | `У вас пока нет друзей.` | identical |

The self list is empty in the reference and in the current APK; the heading and empty line
match. Search with `test` returned the five live accounts `TestUser`, `testik123`, `test1`,
`test2`, `test3`, each as a 28 dp-avatar inset chip with `ДОБАВИТЬ` on the same APK.

Outgoing actions were exercised on this APK: adding `TestUser` produced
`Заявка отправлена`, an `Исходящие заявки (1)` section and a `TestUser` card with `✕`; tapping
`✕` removed the request and showed `Готово`. A subsequent `/api/friends` read returned empty
accepted/incoming/outgoing lists. Incoming accept/decline is source- and prior-evidence-only:
no incoming request fixture exists in the site reference or current test account.

## Accepted-card column count — source verification

The app renders self accepted cards as one **343 dp full-width (one-column)** card. This is
correct, not a deviation.

- `src/components/FriendsTab.tsx` uses the same class for accepted friends and requests:
  `grid sm:grid-cols-2 lg:grid-cols-3 gap-3` (lines 177, 200, 236). Tailwind’s `sm` breakpoint
  is 640 px, so at **375 px** the grid is one column. The public friends grid is separate and
  remains 2 columns at 375, as captured.
- The current app source has the same explicit decision:
  `PublicFriendGrid` chunks public cards into rows of 2; `AcceptedFriendCard` is called with
  `Modifier.fillMaxWidth()` under the comment that the site keeps the self list one column at
  375 (`ProfileFriendsTab.kt`). The accepted card keeps the site’s `p-3` structure, 48 dp head,
  14/20 name, 12/16 `в друзьях с …` and a top-right remove `✕`.

The sentence in `specs/profile-friends/spec.md` claiming self accepted cards are “identical to
the public card grid (2 columns at 375)” is therefore stale for self accepted cards; the app
correctly follows the live `FriendsTab.tsx`.

## Frame

- Header card hidden; content starts at 112 dp.
- Public: five **71 dp** tabs, active **ДРУЗЬЯ** green.
- Self: five **61.8 dp** tabs + **44 dp** gear at x 325, active **ДРУЗЬЯ** green.
- Fixed bottom bar above the safe area; desktop tab row absent.

No app or spec code was edited and nothing was committed.
