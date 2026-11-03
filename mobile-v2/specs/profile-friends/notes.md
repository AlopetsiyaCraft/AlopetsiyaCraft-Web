# Profile friends — app vs site

Reference: `spec.md`, `site.png` (AlexMilash, 1 friend), `site-self.png` (e2e_runner, empty).
App: debug APK, emulator 750 × 1624 px @ 320 dpi (375 × 812 dp), logged in as `e2e_runner`,
base URL `http://10.0.2.2:3001`.

## Evidence

| File | What |
|---|---|
| `app.png` | AlexMilash, read-only 2-column accepted list (`Друзья AlexMilash (1)`). |
| `app-self.png` | e2e_runner, search panel + empty own list. |
| `app-search.png` | Unreferenced state: `/api/users/search?q=test` results with `ДОБАВИТЬ`. |
| `app-requests.png` | Unreferenced state: one incoming and one outgoing request. |
| `app-accepted.png` | Unreferenced state: incoming accepted, own friend card with remove. |
| `compare.png` | Site vs app, AlexMilash. |
| `compare-self.png` | Site vs app, e2e_runner. |

Comparisons are true 1:1 crops and **1504 × 1489** (app 87 px status + 48 px gesture removed;
site cropped to 1489 from top; no resize). The app tab bar remains in its half, as in the
accepted profile comparisons.

## Result — reference states

The profile header is hidden; content starts at y 112. Measured at 2×:

| Element | Site | App (content px / dp) |
|---|---|---|
| Public title | y 112, 343 × 25 | glyph raw 310–358 = **111.5–135.5** |
| Public friend card | 165.5 × 58.39 at y 153 | raw top 393 = **153**; 331 raw wide = 165.5 |
| Card avatar / name | 32 dp at x 28; name 14/20 at x 68 | 32 dp; name raw 136 = **68** |
| Self title | y 112, 343 × 22.8 | glyph raw 311–357 = **112–135** |
| Add panel | 343 × 110.84 at y 158.8 | raw 405–626 = **159–269.5**, 343 × 110.5 |
| Panel title | 14/20 at y 176.8 | glyph raw 441–481 = **177–197** |
| Search row | 307 × 42.84 at y 208.8 | input glyph raw 528–568 = **220.5–240.5** |
| My friends heading | 18/28 at y 293.64 | glyph raw 675–731 = **294–322** |
| Empty text | 14/20 at y 333.64 | glyph raw 755–795 = **334–354** |

Bottom bar: public uses five 71 dp tabs; self uses 61.8 dp tabs plus the 44 × 43.59 dp gear
(content desc `Настроить блоки`). Active tab is the site green tile in both variants.

## Interactions verified

- Public profile: `GET /api/mobile/profile/AlexMilash/friends` → read-only accepted list; no
  search, request or remove controls.
- Self: `GET /api/friends`; search via `GET /api/users/search?q=`; `POST /api/friends/request`
  sends a request; `POST /api/friends/respond` accepts/rejects; `DELETE /api/friends/{userId}`
  removes/cancels. `vm.syncFriends(...)` refreshes the Overview/Wall friend counts and previews.
- Verified end to end with temporary fixtures: search results, outgoing request +
  “Заявка отправлена”, incoming request with `ПРИНЯТЬ`/`ОТКЛОНИТЬ`, `Вы друзья!`, accepted
  card, remove, and cancel. The DB pair and generated notifications (`91`, `92`) were removed;
  the account is back to zero friends.

## Self accepted-card column count

The public grid is 2 columns at 375, as specified. For the **self** list the site source uses
`grid sm:grid-cols-2 lg:grid-cols-3`, i.e. **one column until 640 px**. The app follows that
behavior, so the accepted card is full-width and “в друзьях с 03.11.2026” is readable. The
spec's “2 columns at 375” sentence describes the public card grid; using two columns for the
self cards clipped the since-date, so it was corrected to match the actual site class list.

## Data limitation

- The site capture has no incoming/outgoing requests and no self accepted friend, so those
  states are documented from source and app fixtures; they have no site screenshot.
