# Home review

**Verdict: match**

Re-reviewed the latest APK (`app/build/outputs/apk/debug/app-debug.apk`, 2026-11-03) at
375×812 dp, density 320. The five previous blockers are fixed and no visual regression was
found.

## Evidence

- Site: `specs/home/site.png`, `specs/home/site-full.png`, `specs/home/site-user.png`,
  `specs/home/metrics.json`
- Current app: `reviews/evidence/home-375.png`, `home-logged-in-375.png`,
  `home-players-375.png`, `home-achievements-375.png`, `home-grass-compare.png`
- Shipped comparison: `specs/home/compare.png`
- APK installed cleanly; emulator restored to 1080×2400 / density 420.

## Previous findings — verified fixed

1. **Input text colour:** `McInput` now renders typed text at `#f4f4f4` (verified on Login and
   Register; the same shared input is used by the Home chat composer). The previous
   `#000000`-on-`#1b1b1b` failure is gone.
2. **2 dp borders:** Home’s bordered boxes now match the site’s outer bounds. Stats panel
   **x 32–717 px = 343 dp**, IP row **94 px = 47 dp**, map button **72 px = 36 dp**; borders
   sit inside the boxes. Login/Register outer sizes also pass (343 dp panel, 44 dp inputs,
   39.84 dp buttons).
3. **Achievement rail:** the common card “Верхом на ветре” now has only its 2 dp black left
   border; the 4 dp green rail is gone. Framed purple cards keep their rail. Author text still
   starts at x **62 dp** (124 px), matching the site.
4. **Players list inset:** head left edge **34 dp** (68 px), status square **331–340.5 dp**
   (662–681 px), matching the site exactly.
5. **Grass strip:** top 3 dp is solid **`#7dbb52`** (site reference colour; the brief’s
   `#7d9752` appears to be a typo), with notches starting below at y=6 px. Verified in
   `home-grass-compare.png`.

## Remaining differences — accepted

- Monocraft advance differences remain in text-driven widths: hero chips are about 1–1.5 dp
  narrower than the site (e.g. 133.5 vs 134.55 dp), and tab-like labels shift by ≤1.5 dp. Line
  breaks, anchors, font family/weights/sizes and letter-spacing are correct; these are font
  rasterisation/advance differences, not layout errors.
- The decorative starfield remains a deterministic approximation of Chrome’s radial-gradient
  rasterisation. It does not affect layout, text or controls.
- Header translucency/blur is unchanged; no visible mismatch at the reviewed states.

## States / safe area

- Guest header 72 dp, logged-in header 80 dp, hero, stats, how-to, BlueMap placeholder, chat,
  season, players, achievements and footer all remain in the site order.
- Header starts below the 87 px status bar; footer legal text ends above the 1596 px navigation
  bar; no content under cutout or gesture bar.
- Logged-in chat composer, IP copy, map launch, menu, login/logout and filter/navigation paths
  were exercised during the pass; no regression was observed.
- Loading/error states were not re-captured this pass. Player/chat/achievement content is
  dynamic and was not compared literally.
