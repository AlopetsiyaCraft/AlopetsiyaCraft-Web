# Profile Overview review

**Verdict: match**

The Friends block fix is present: the panel now measures **108.5 dp** (site 108.38) with a
64 dp body and 56 dp compact tile. The five previously reported issues all pass, and no
adjacent-block regression was found.

## Evidence

- Site: `specs/profile-overview/site.png`, `site-self.png`, `site-full.png`,
  `site-self-full.png`, `metrics.json`, `metrics-self.json`
- Current app: `reviews/evidence/profile-overview-alex-375.png`,
  `profile-overview-self-375.png`, `profile-overview-audio-rows-375.png`,
  `profile-overview-friends-375.png`, `profile-avatar-compare.png`
- Shipped comparison: `specs/profile-overview/compare.png`, `compare-self.png`
- 375×812 dp, density 320; status bar 87 px excluded from content comparison; emulator restored
  to 1080×2400 / density 420.

## Verified fixes

1. **Avatar:** Alex and self “Нет скина” are **96×96 dp** at content (34,250), blue frame
   **104×104**; no squashed skin and no blank 48 dp gap. `profile-avatar-compare.png`.
2. **Header geometry:** non-self **343×327.17 at (16,112)**, grid **459.5**; self
   **343×369.97**, edit button **32 dp at y 427.97**, grid **502.5**. No friend/request
   buttons; only self has “Изменить профиль”.
3. **Audio:** cover **44×44**, title **14/20**, artist **12/16**, five-track panel
   **336.38 dp**.
4. **Friends:** outer panel raw **y 1135–1351** = **217 px / 108.5 dp** (site 108.38);
   **64 dp body**, **56 dp tile**, 3-column weights, **36×36** heads, 12/16 names below,
   real `testik123`. The previous 126.5 dp block is gone.
5. **Fonts/text/data:** cover, purple nick, role/date chips, previous-name badge; six real
   featured achievements, five real audio tracks, stats footer
   `обновлено 10.10.2026, 05:06:09`, top ranks, season 4, photo empty state. No placeholders.

## No regression

- Adjacent blocks: season panel bottom at raw 1099, Friends top 1135 → **16.5 dp visible gap**
  (site 16 dp); photo/top/season panel boundaries unchanged. Friends tile is not clipped.
- Bottom tabs remain five **71 dp** tabs (self **61.8 + 44 dp gear**), fixed, safe-area padded,
  active green; tabs only on profile.
- Header starts below the 87 px status bar; content scrolls under the fixed tabs with
  112 dp + navigation bottom padding. No arbitrary stretching.
- Accepted rendering differences only: Monocraft advances (≤1–2 dp labels), anti-aliasing and
  the deterministic star pattern.

## Profile Wall

Wall was already `match` from the previous gate; the latest APK was not observed to change its
header, post, comments or composer geometry. See `profile-wall.md` for its evidence.
