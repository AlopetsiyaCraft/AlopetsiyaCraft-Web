# Inventory — `/inventory` (empty own inventory)

Source: `src/app/inventory/page.tsx`, `InventoryGrid`.
Auth-gated. Captured **2026-11-02 23:39 MSK**, 375 × 812, DPR 2, dark, logged in as
`e2e_runner`.

Screenshots:

| File | What |
|---|---|
| `site.png` | `/inventory` |
| `site-full.png` | identical 750 × 1624 (page is exactly 812 CSS) |
| `site-nick.png` | `/inventory?nick=AlexMilash` — visually identical |
| `site-nick-full.png` | identical full page |
| `metrics.json` / `metrics-nick.json` | metrics |

---

## 1. Page shell

- Sticky site header **375 × 80** at y 0, z 50 (logged-in).
- Main x 0, y 80, **375 × 732**, padding `32px 16px`, flex column gap 20. No bottom bar.
- Body `#121212`; shared panel/inset tokens (`home/spec.md` §1).
- Title block x 16, y **112**, **343 × 52.5**:
  - H1 `ИНВЕНТАРЬ` **190.81 × 28.5**, 30/28.5 700 uppercase, shadow 3 px.
  - Owner line `e2e_runner`: x 16, y **144.5**, **190.81 × 20**, 14/20 `#c4c4c4`,
    margin-top 4.
- Empty panel x 16, y **184.5**, **343 × 285.14**, `mc-panel` (`#2b2b2b`, 2 px black
  border, inset highlight/shadow, 4 px offset), display flex column, align centre,
  padding **32**, gap **16**, text centred.
  - Icon row x 103.5, y **218.5**, **168 × 57.14**: `🎒` `🗡️` `🛡️` at font 60/60
    (emoji rendered).
  - Copy x 50, y **291.64**, **275 × 144**, 14/20 `#a0a0a0`:
    `Инвентарь ещё не сохранялся. Зайдите на сервер и выйдите из игры — мод AlopetsiyaInventory снимет инвентарь и пришлёт сюда (кнопка «Инвентарь» в профиле).`
- No inventory grid, vitals (health/food/xp), container tabs, snapshot history or admin
  player selector — the demo account has no snapshot.

## 2. `?nick=AlexMilash`

- The query is accepted by the route, but **only an admin** may view another player’s
  inventory (`isAdmin`). `e2e_runner` has role `user`, so the parameter is ignored and the
  page shows the same own empty inventory. `site-nick.png` and `metrics-nick.json` prove the
  identity (title/owner unchanged).
- No populated grid could be captured without an admin session or a real snapshot. This is
  the main data limitation for this screen.

## 3. Exact visible text

```
ИНВЕНТАРЬ
e2e_runner
🎒
🗡️
🛡️
Инвентарь ещё не сохранялся.
Зайдите на сервер и выйдите из игры — мод AlopetsiyaInventory снимет инвентарь и пришлёт сюда (кнопка «Инвентарь» в профиле).
```

## 4. Dynamic values

- owner nickname and avatar/skin (owner line only; no avatar shown in this empty state);
- inventory snapshot data, updated-at time, vitals, item grid and tooltips — all absent here;
- admin-only player selector/history.

Static: header, title block, empty panel/icon/copy metrics, labels.

## 5. Fixed / safe area / interaction

- Sticky header z 50; no bottom navigation. Page scrolls only if content grows; this state
  is exactly 812.
- Auth-gated; a guest is redirected to login with callback `/inventory`.
- On Android apply status/navigation-bar insets around the page content.
- Item grid (when present) uses `mc-inset` 44 × 44 slots at 375 with a 1 px/2 px inner image;
  the tooltip is desktop-hover-only. Not captured.

## 6. Data limitation

- No player inventory snapshot exists for `e2e_runner`, and `?nick=AlexMilash` is ignored for
  non-admin users. There is **no populated inventory grid reference**. Do not fabricate one.
