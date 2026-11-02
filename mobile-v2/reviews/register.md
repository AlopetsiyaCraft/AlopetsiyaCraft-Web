# Register review

**Verdict: match**

The previous blockers — typed text colour, oversized borders and grass-strip draw order — are
fixed on the current APK.

## Evidence

- Site: `specs/register/site.png`, `specs/register/site-full.png`,
  `specs/register/metrics.json`
- Current app: `reviews/evidence/register-375.png`, `register-filled-375.png`
- Shipped comparison: `specs/register/compare.png`
- APK installed cleanly; emulator restored to 1080×2400 / density 420.

## Previous findings — verified fixed

1. **Typed input text is `#f4f4f4`.** Filled nickname glyphs sample **244,244,244** on
   `#1b1b1b`; password bullets are light. The previous black text is gone.
2. **Borders are inset and outer sizes match the site:**
   - panel **343 dp wide**, visible height **472 dp** (site 472.13; y 351–1296 vs 352–1295 px:
     ±0.5 dp);
   - nickname/password/confirm inputs **44 dp** (e.g. nickname y 557–644 vs 558–645 px);
   - submit **40 dp** (site 39.84; y 1049–1128 vs 1048–1127).
   - Content column, 24 dp body padding and 16 dp gaps align; no overhang remains.
3. **Grass strip top is solid `#7dbb52` for 3 dp**, notches below.
4. `NEW PLAYER` chip, one-line footer and `← На главную` remain in the site’s text/positions.

## Remaining differences — accepted

- Footer line is ~1.6 % wider in Compose (434 vs 427 px at DPR 2) but remains one line;
  accepted as font rasterisation/advance. Title/labels/hint positions match.
- The form block is ~1 dp high due to font line-height rounding; within the 1–2 dp allowance.
- Glyph edges are slightly softer/bolder; accepted.

## States / safe area

- Filled state verified; password-mismatch/duplicate-nickname error styling and pending state
  were not re-captured in this pass (shared error/button components unchanged).
- Panel starts below the status bar; back link ends at y≈679 dp, above the navigation bar. No
  content under cutout or gesture area.
- No intro paragraph; the form starts directly at the body content box, as on the site.
