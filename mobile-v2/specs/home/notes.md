# Home — app vs site

Reference: `mobile-v2/specs/home/spec.md`, `site.png` (guest), `site-user.png` (logged in).
App build: `mobile-v2/app/build/outputs/apk/debug/app-debug.apk`.

## Evidence

| File | What |
|---|---|
| `app.png` | guest Home at scroll 0, 750×1624 device screenshot |
| `app-user.png` | logged-in Home at scroll 0 |
| `compare.png` | site (left) vs app (right); app has the 87 px status bar and 48 px gesture area cropped, both sides cut to 1489 px |

The reference is 375×812 CSS at DPR 2. The emulator was set to 750×1624 at density 320
(375×812 dp) for these shots, then restored.

## Result

Guest header, hero, chips, H1/copy, IP row, map button and stats panel are a visual match at
375 dp. Logged-in header is 80 dp (grass 10 + bar 70), bell 36 and avatar chip 48×44;
avatar tap opens the drawer. The remaining blocks (How to join, BlueMap placeholder, chat,
season, players, achievements, footer) were checked against `site-full.png` section by section
and match the measured geometry.

Dynamic content differs by design/API state: online count, players list, chat messages,
achievements, season day count and total play time are live.

## Known deviations / notes

- Starfield is a deterministic cached bitmap generated from the CSS gradients; star positions
  are close but not identical to Chrome's radial-gradient rasterisation.
- Achievements marquee is static. The reference harness also disables animation, so the
  untransformed first cards match the screenshot.
- Body font advances are ~2–3 % wider in Compose than Chrome at some sizes. To reproduce the
  reference two-line wrap in “How to join” step 3, that one paragraph uses −0.22 sp tracking.
  Body paragraph line breaks (5 lines) match the reference.
- Page content height is within a few dp of 3206.6 dp; the exact target cannot be compared
  while the nav/status insets are present, so the stitched check used the section boundaries.
- “Карта мира” opens the host-rewritten BlueMap URL in an external browser, per the integration
  note. The BlueMap panel keeps the “Карта недоступна” state recorded in the spec.

## Interaction checks

- Guest → login → back to Home via the drawer CTA; session cookie survives process restart.
- IP copy toggles to “СКОПИРОВАНО” for 1.8 s.
- Logout clears the session and restores the guest header.
- Map button launches Chrome (`com.android.chrome`) rather than an in-app WebView.
- Long-press on the wordmark opens the base-URL dialog (debug/phone switching).
