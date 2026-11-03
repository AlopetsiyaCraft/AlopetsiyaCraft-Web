# Remaining screens — Inventory track

Branch: `mobile-v2-remaining` (one screen per agent split).

## Implemented

### `/inventory` (Android route `inventory`)

- Auth-gated: a guest is redirected to `login` and the inventory route is removed from the back stack.
- Empty own inventory for `e2e_runner`: exact title, owner line, transparent 2 dp-border empty panel,
  three 40 px emoji, both copy lines at 14/20 `#a0a0a0`, 32 dp padding / 16 dp gap, no bottom bar.
- Populated snapshot from `GET /api/mobile/inventory`:
  - owner line plus `· снимок от dd.MM.yyyy, HH:mm`;
  - vitals (health/max, food/20, XP level, optional saturation) as pixel panels;
  - main inventory 36 slots in 4×9 fluid slots, armor 4 slots shown helmet→boots, offhand 1,
    ender chest 27 slots in 3×9;
  - item icons (Coil, nearest-neighbour filtering), names/counts, empty-slot insets;
  - tap an item to open a site-tooltip-style details panel with count, durability colour,
    translated enchantments + Roman levels, lore and item id;
  - snapshot saved-at note; page scrolls with status/navigation-bar safe area.
- Navigation: menu drawer `Инвентарь` item and debug `start_route=inventory`.
- No profile-screen edits, no bottom tabs outside the profile.

### Files

Added:

- `app/src/main/java/ru/alopetsiyacraft/app/core/net/InventoryModels.kt`
- `app/src/main/java/ru/alopetsiyacraft/app/ui/inventory/InventoryViewModel.kt`
- `app/src/main/java/ru/alopetsiyacraft/app/ui/inventory/InventoryScreen.kt`

Modified (minimal wiring):

- `app/src/main/java/ru/alopetsiyacraft/app/core/net/ApiClient.kt` — typed `getMobileInventory()`.
- `app/src/main/java/ru/alopetsiyacraft/app/ui/nav/AppRoot.kt` — inventory route, auth gate,
  `start_route`, menu entry.

## Build

`JAVA_HOME="$HOME/.local/jdk/Contents/Home" ./gradlew assembleDebug` → **BUILD SUCCESSFUL**.

APK: `mobile-v2/app/build/outputs/apk/debug/app-debug.apk`.

## Still needs device/screenshot verification (emulator busy)

- Capture the empty state at 375×812 and compare with `specs/inventory/site.png`
  (panel height should be ~285 dp; emoji row should start at y ≈ 218.5 after the 80 dp header).
- Verify the redirect to Login as a guest and the inventory route after login.
- Tap an item on a populated snapshot, check the details panel, scrolling, safe area and insets.
- A populated inventory fixture for `e2e_runner` is required for the populated grid check;
  no DB fixtures were seeded in this phase.

## Spec deviations / limitations

- `spec.md` §1 calls the empty panel `mc-panel` with 60/60 emoji, but `site.png`,
  `metrics.json` and `src/app/inventory/page.tsx` show a transparent box with only a 2 dp
  border and 40 px emoji (line box 57.14 px). Implemented the screenshot/source values.
- `spec.md` §5 mentions 44×44 slots at 375; the actual `InventoryGrid` uses fluid 9-column
  slots (≈35.4 dp inside the 343 dp content width) and 44 dp only for armor/offhand.
  Implemented the source behaviour to avoid horizontal overflow.
- The populated state was never captured (spec §6). It is rebuilt from
  `src/app/inventory/page.tsx` / `InventoryGrid.tsx`; the desktop hover tooltip is mapped to
  a tap-open overlay for Android. It has not been visually compared yet.
- Admin `?nick=` viewing, snapshot history and rollback are not implemented; the mobile app
  shows only the signed-in account's snapshot.
- Auth callback: the guest redirect opens Login, but the existing Login flow returns Home after
  success instead of returning to `/inventory` (no callback parameter in the navigation graph).

## Not started in this track

- Wallet (`/wallet`) and Notifications panel: no files were created, nothing is wired.
  They should be implemented in their own tracks.
