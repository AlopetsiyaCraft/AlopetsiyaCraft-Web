# Notifications — bell panel on Home (empty)

Source: `src/components/NotificationsBell.tsx`, home header.
Captured **2026-11-02 23:39 MSK**, 375 × 812, DPR 2, dark, logged in as `e2e_runner`
(0 notifications).

Screenshots:

| File | What |
|---|---|
| `site.png` | Home with the bell panel open (empty state) |
| `site-full.png` | full Home page 750 × 6438; the header/panel are only in the first 812 px |
| `metrics.json` | bell/panel/empty metrics |

---

## 1. Bell

- Header **375 × 80** at y 0, sticky z 50 (logged-in).
- Bell button: x **267**, y **26**, **36 × 36**, `mc-panel-flat` (bg `#363636`, 2 px black
  border, inset highlight/shadow), icon 16 × 16, `aria-label="Уведомления"`,
  `aria-expanded="true"`.
- No unread badge is rendered (`unread = 0`); the badge code would place a red count at
  top-right, 16 × min-16, 8.8 px mono white, border 1 px black, text `N` or `9+`.

## 2. Panel — measured state and layout bug

- Panel: `mc-panel` absolute, right-aligned to the bell wrapper;
  **x = −17, y = 70, w = 320, h = 113.5**, z 50.
  - Because the bell is at x 267 and the panel is `right:0` inside the 36 px wrapper, its right
    edge is at x 303 and its left edge falls **17 px off-screen** (`x = -17`). The screenshot
    shows the “УВЕДОМЛЕНИЯ” header clipped on the left.
  - Width is **320** (`w-80`), max `calc(100vw - 2rem)` = 343.
- Head: x **−15**, y **72**, **316 × 37.5**, `mc-head` with `text-[0.68rem]` →
  **10.88 px / 16.32 px, 700**, uppercase, letter-spacing 1.088 px, bg `#363636`,
  bottom border 2 px, padding 9.6/14.4. Text `УВЕДОМЛЕНИЯ`.
  - With unread > 0, a `Прочитать все` button appears at the right (9.28 px, normal-case,
    green); none here.
- Scroll area: x −15, y 109.5, **316 × 72**, `max-height:320`, `overflow-y:auto`,
  custom scrollbar.
- Empty state: x −15, y 109.5, **316 × 72**, padding **16**, text centred,
  font **14 px / 20 px**, `#a0a0a0`:
  `Пока пусто. Здесь появятся заявки, комментарии и заказы.`
- Panel bottom = 183.5; it overlays the hero chips/title behind it (see screenshot).
- **Recommendation:** the 17 px left clip is a web layout defect. Android should keep the
  320 px panel width but clamp its left edge to the screen’s 8/16 px safe margin (or align to
  the header’s right padding) instead of reproducing the off-screen clip. This is an explicit
  deviation to record in the QA review.

## 3. Item styling (no items present)

If notifications existed, the panel list would render `ul.divide-y-2` with rows:
- 14/20 title, optional 12/16 secondary body (2-line clamp), 12/16 timestamp;
- 8 × 8 type-colour dot (`friend` `#7dbb52`, `comment` `#4a90e2`, `shop` `#f2c94c`,
  `currency` `#f2c94c`, system muted, etc.);
- **unread** row background `rgba(93,156,60,.08)`; read row transparent; hover `#3a3a3a`;
- the whole row is a link when `item.link` exists.
- None of these rows are captured: the test account has no notifications. The unread/read
  styling is documented from source only.

## 4. Exact visible text

```
УВЕДОМЛЕНИЯ
Пока пусто. Здесь появятся заявки, комментарии и заказы.
```

The bell has no visible text.

## 5. Dynamic values

- notification items/unread count/badge, per-item type/title/body/time/link, read state;
- panel height and scroll content; loading state (`Загрузка…`);
- panel x-position depends on the bell; the measured clip is stable in this header.

Static: bell/panel metrics, head style, empty text, z-index/absolute placement.

## 6. Fixed / safe area / interaction

- Bell/panel live in the sticky header (z 50); panel is absolutely positioned below the bell,
  not a modal, no backdrop. Clicking outside the bell wrapper closes it; the bell toggles.
- On Android, the notification panel should be a proper popup anchored under the bell, not
  clipped by the screen edge; apply status-bar inset to the header and keep the panel within
  the safe area. Mark-all/read state changes are server-backed.
- On Home the panel overlays the hero; it does not shift the page layout and the page can
  still scroll under it (body is not locked).

## 7. Data limitation

- There are **zero notifications** and no unread badge for the test account. The read/unread
  row design is not visually captured. Do not fabricate items for the reference.
- The panel’s negative x position is a real web bug; see §2.
