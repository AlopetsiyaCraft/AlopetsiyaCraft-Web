# Login review

**Verdict: match**

The previous blockers — unreadable typed text, oversized borders and the grass-strip draw
order — are fixed on the current APK.

## Evidence

- Site: `specs/login/site.png`, `specs/login/site-full.png`, `specs/login/metrics.json`
- Current app: `reviews/evidence/login-375.png`, `login-filled-375.png`
- Shipped comparison: `specs/login/compare.png`
- APK installed cleanly; emulator restored to 1080×2400 / density 420.

## Previous findings — verified fixed

1. **Typed input text is `#f4f4f4`.** Filled nickname glyphs sample **244,244,244** on
   `#1b1b1b`; password bullets and cursor are light. The previous `#000000` text is gone.
2. **Borders are inset and outer sizes match the site:**
   - panel **343 dp wide** (x 32–717 px), visible height **466 dp** (site 465.81);
   - nickname input **44 dp** (y 717–804 px vs site 716–803 px: +0.5 dp offset);
   - password input **44 dp**; submit **40 dp** (site 39.84; y 1003–1082 vs 1002–1081).
   - The panel/input/submit content positions and 16 dp gaps match; no border overhang remains.
3. **Grass strip top is solid `#7dbb52` for 3 dp**, with notches only below, matching the site.
4. Intro copy remains 3 lines; labels, placeholders, title, footer note and “← На главную” keep
   the site’s text/case/positions.

## Remaining differences — accepted

- Compose Monocraft advances are ~1.7 % wider on the intro line (485 vs 477 px at DPR 2) but
  line breaks and anchor positions are identical. Accepted as font rasterisation/advance.
- Glyph edges are slightly softer/bolder in Compose; accepted.
- The form block is 1 dp higher than the site because of line-height rounding; within the
  1–2 dp allowance.

## States / safe area

- Filled state verified; focus ring, error block and pending styling remain the site’s design.
  Error/pending states were not re-captured in this pass (shared components unchanged).
- Logo/panel start below the 43.5 dp status bar; back link ends at y≈679 dp, above the
  797.5 dp navigation bar. No content under cutout or gesture area.
- Login is reachable only via the menu CTA; cold start remains guest Home.
