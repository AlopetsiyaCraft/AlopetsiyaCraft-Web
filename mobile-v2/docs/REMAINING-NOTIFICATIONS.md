# Notifications — remaining work

Status: **implemented, build only.** No emulator install or screenshot capture was done in this
phase (another agent was using the emulator), no DB fixtures were added, no commit was made.

## Entry point

- Header bell (logged-in only) in `ui/components/SiteHeader.kt` → `ui/notifications/NotificationsBell.kt`.
- Tapping the bell opens `NotificationsPanel` in a focusable Compose `Popup` anchored to the
  36 dp bell wrapper. Tapping outside / back closes it; there is no backdrop or modal.
- Shared state is an activity-scoped `NotificationsViewModel`, created once in `AppRoot` and
  exposed through `LocalNotifications`; notification `link` values are opened through
  `LocalNotificationLink` (provided by `AppRoot`).

## Files

| File | Change |
|---|---|
| `app/.../core/net/NotificationModels.kt` | new `NotificationsDto`, `NotificationDto`, `NotificationsReadRequest` |
| `app/.../core/net/ApiClient.kt` | `getMobileNotifications(limit, offset)`, `markNotificationsRead(ids, all)` |
| `app/.../ui/notifications/NotificationsViewModel.kt` | new: load / optimistic mark-read / mark-all / clear |
| `app/.../ui/notifications/NotificationsBell.kt` | new: bell + unread badge + anchored panel + rows/states |
| `app/.../ui/components/SiteHeader.kt` | bell box replaced with `NotificationsBell` |
| `app/.../ui/nav/AppRoot.kt` | one shared VM, session/base-URL load trigger, locals, link routing |

No changes to the backend, `mobile-v2/specs/**`, `mobile-v2/reviews/**`, `docs/STATUS.md` or
`docs/ui-notes.md`.

## Routes used

- `GET /api/mobile/notifications?limit=20&offset=0` — first page + `unread` + `total`.
- `POST /api/notifications/read` with `{ "all": true }` or `{ "ids": [id] }`.

The panel deliberately requests one page (20) like the site's `fetch("/api/notifications?limit=20")`;
`offset` is supported by the client but no pagination UI was added (the site has none).

## Build

```bash
cd mobile-v2
JAVA_HOME="$HOME/.local/jdk/Contents/Home" ./gradlew assembleDebug
```

Result: **BUILD SUCCESSFUL** (2026-11-03), `app/build/outputs/apk/debug/app-debug.apk`.
`compileDebugKotlin` also passes; only pre-existing deprecation warnings remain.

## Layout decisions and deviations

- Panel width **320 dp** at 375, right-aligned to the bell, then clamped to an **8 dp** left
  margin. The site panel starts at **x = −17** and clips “УВЕДОМЛЕНИЯ”; per spec §2 this web
  defect is intentionally not reproduced. At 375 the app panel is x = 8 … 328.
- Panel top is **bell bottom + 8 dp** (site y = 70 relative to the 80 dp header). Header itself
  stays inside the system safe area.
- Head: `mc-head`, 10.88/16.32 sp bold, 1.088 sp tracking, uppercase, `#363636`, 2 dp black
  bottom border, 9.6/14.4 dp padding.
- Empty/loading text: 14/20 sp, `#a0a0a0`, 16 dp padding, centered. Empty text is the exact
  site string: `Пока пусто. Здесь появятся заявки, комментарии и заказы.`
- Mark-all: the site's `Прочитать все` wording was used (the task wording “Отметить все” is a
  paraphrase). It appears only while `unread > 0`, 9.28 sp, green, normal case.
- Rows: 8×8 type-colour dot, 14/19.25 sp title, optional 12/16 sp body (2-line clamp),
  9.28 sp timestamp (`dd.MM, HH:mm`), 6×6 green unread marker, unread background
  `rgba(93,156,60,.08)`, 2 dp black/40% dividers.
- The panel scroll area is capped at 320 dp; the popup position provider also clamps the panel
  above the window bottom on short screens. Compose's `verticalScroll` has no persistent custom
  scrollbar, so the site's `custom-scrollbar` styling is not reproduced (the reference capture
  has no scrolling rows).
- The panel reserves 4 dp on the right/bottom inside the popup so `mc-panel`'s hard shadow is
  not clipped by the popup window.
- No global bottom tab bar was added.

## Spec gaps / what is not visually captured

- `site.png` / `metrics.json` contain **zero notifications**; no badge, no mark-all, no rows,
  no read/unread sample. Item styling, badge and both read actions are reconstructed from
  `NotificationsBell.tsx` only, not from a reference screenshot.
- The site silently swallows load errors and falls back to the empty copy. The app adds a
  compact error + `Повторить` state because the task requires loading/error; this state has no
  site reference.
- The site polls every 30 s. The app refreshes on login, base-URL change and each panel open;
  it does not poll in the background. The badge can therefore lag up to the next open/refresh.
- Site `link` values include `/wallet` and `/inventory`, which have no app routes yet. Those
  fall back to the existing “Раздел в разработке” toast. `/profile/...`, `/shop`, `/market/...`,
  `/seasons/...`, `/gallery`, `/stats`, `/music`, `/profile/settings` are mapped.
- The app does not seed notifications or change any data. The read/unread rows and both read
  actions need a fixture/account with real notifications before they can be visually reviewed.
- `MeDto.unreadNotifications` is not used for the badge; the badge comes from
  `GET /api/mobile/notifications` so it stays consistent after mark-all/read.

## Needs visual / interaction verification later

1. Empty panel at 375×812 on Home: x/width/top, head typography, empty-copy wrapping, shadow,
   and the deliberate 8 dp left clamp (site's −17 is not reproduced).
2. Unread badge with 1, 9, 10+ (clipping, `9+`, top-right offset, red square, 1 dp black edge).
3. Non-empty rows: dot colours for `friend*`, `comment`, `shop*`, `currency`, `system`;
   unread vs read backgrounds; 2-line body clamp; timestamps; dividers.
4. Mark-all updates the rows, badge and server; per-item row tap marks read; verify with a
   temporary fixture later and remove it.
5. Link rows close the panel and navigate: `/profile/<nick>`, `/profile/<nick>/friends`,
   `/shop`, `/market/...`, `/seasons/<n>/...`; confirm `/wallet` and `/inventory` fall back.
6. Scroll with 20+ rows, outside-click/back dismissal, and that the page behind can still
   scroll after closing.
7. The bell/panel on every header that shows a logged-in bell (Home, Market, Shop, Seasons,
   Gallery, Profile, Settings, Layout editor), not only Home.
8. Loading and error states, including retry after a failed first load.
