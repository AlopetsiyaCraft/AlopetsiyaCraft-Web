# Lightbox review

**Verdict: match**

Re-reviewed the latest APK. All three previous mismatches are fixed; no regression was found
in the photo area, meta block, comments, reply state, composer, or safe area.

## Evidence

- Site: `specs/lightbox/site.png`, `specs/lightbox/site-reply.png`,
  `specs/lightbox/site-composer.png`, `specs/lightbox/site-comments-scrolled.png`,
  `specs/lightbox/metrics*.json`
- Current app: `reviews/evidence/lightbox-375.png`, `lightbox-reply-375.png`,
  `lightbox-composer-375.png`, `lightbox-composer-reply-375.png`,
  `lightbox-divider-compare.png`, `lightbox-composer-compare.png`
- Shipped comparison: `specs/lightbox/compare.png`, `compare-reply.png`,
  `compare-composer.png`
- 375×812 dp, density 320; status bar 87 px excluded from content comparison; emulator
  restored to 1080×2400 / density 420.

## Previous mismatches — verified fixed

1. **2 dp bar/meta divider is present.** App has a full-width black line at raw y **620–623**
   = content **266.5–268 dp**; site is **267–268.5 dp** (534–537 px). Difference ≤0.5 dp.
   The meta/comments divider is at app **768–775 px** = content **340.5–344 dp**, site
   **341–344.5 dp**; the previous 2.5 dp meta/title shift is gone.
   `lightbox-divider-compare.png`.
2. **Composer panel is the correct height.** App panel bottom border is at raw **531–534 px**
   = content **444–447 px**, exactly the site (444–447 px); outer panel height is **224 dp**
   (site 224.19). Textarea 65–155 dp and buttons 340–419 px match. Verified in both the default
   “Новый комментарий” dialog and reply mode `ОТВЕТ ALEXMILASH`.
   `lightbox-composer-compare.png`.
3. **Close and arrows are at the site positions.** Close outer x **658–729 px = 329–364.5 dp**
   (site 329–365); prev arrow outer starts x **28 px = 14 dp** and next ends at x **721 px =
   360.5 dp**, matching site 14–58 / 317–361 dp. Sizes remain 36/44 dp.

## No regression / remaining differences

- Photo area: photo **371×208.69 dp**, bottom bar **56 dp**, share button 160.11×40 dp,
  counter 68×28 dp; photo bottom and bar boundaries are within 0.5 dp of the site.
- Meta: author `testik123` green, season muted; author glyph is ~1.5 dp high, within the
  1–2 dp line-height/rounding allowance. Comments title/count and divider positions match.
- Comments: 62 dp rows, 12 dp gaps, 32 dp framed heads, purple author, `→ @nick` markers,
  dates, reply controls and outline hearts with counts match. Replies are flat with 42 dp
  indent. Comment text/avatars are dynamic and were not compared literally.
- Reply state: banner **331×40 dp**, text `Ответ @AlexMilash: «еуые»`, list shrink, composer
  label `Ответить AlexMilash…`; banner/composer sit exactly at the site positions shifted by
  the safe-area loss. `lightbox-reply-375.png`.
- Composer: `ОТВЕТ ALEXMILASH` / `0/500`, 92 dp textarea, green focus ring, disabled send,
  `ОТМЕНА` / `ОТПРАВИТЬ`; top head clear of status/cutout.
- Safe area: the app’s **67.5 dp shorter comment viewport** is the expected consequence of
  the status/gesture insets. Photo, bar, meta, title and row geometry are unchanged within
  1 dp; controls remain reachable above the gesture bar. No arbitrary vertical compression.
- Verified actions this pass: open, next (1/7 → 2/7), close; reply state; composer open in
  default and reply modes. Share/like/send were not re-run in this pass; their code paths are
  unchanged from the prior APK.
