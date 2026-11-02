# QA acceptance checklist

A screen can be marked `match` only when every item below passes. The reviewer must look at the
actual `site.png` and `app.png` side by side, not at a written claim.

## Per-screen

- [ ] Captured at the same width: site 375 CSS px, app 375 dp.
- [ ] Same block order and visibility.
- [ ] Same section heights (allow only unavoidable 1-2 dp rounding).
- [ ] Same horizontal and vertical padding/margins.
- [ ] Same font family, size, weight, line-height and letter-spacing.
- [ ] Same text, case and wording.
- [ ] Same colors (compare hex), border widths, shadows and square corners.
- [ ] Same fixed/sticky elements and their offsets.
- [ ] Same empty, loading, error and guest/logged-in states that apply.
- [ ] No content under the status bar, cutout or gesture bar.
- [ ] At least one full scroll pass with no clipped or overlapping content.
- [ ] All actions on the screen work against the dev site.
- [ ] `specs/<screen>/site.png`, `app.png`, `diff.png`, `spec.md` exist.

## Global

- [ ] Cold start is the guest Home; no login form on launch.
- [ ] Header: logo, `АЛОПЕЦИЯКРАФТ`, call button, avatar; guest shows `ВОЙТИ`.
- [ ] Menu opens from the right, full height, title `Меню`, X, player card with head/nick/BLD.
- [ ] Profile has bottom tabs only inside profile.
- [ ] Profile header: cover, large head, colored nick, role/date chips, `Изменить профиль`, tabs.
- [ ] Lightbox: counter, arrows, share, comments, replies, comment likes.
- [ ] My audio: search, upload, size, `Пластинки`, delete, playback.
- [ ] Shop buying works and balances update.
- [ ] Market lot creation/purchase works.
- [ ] Chat sends and receives replies.
- [ ] Audio upload/delete works; photo comments/replies/likes work.
- [ ] App icon is the System head, adaptive, no black bars.
- [ ] Player heads are crisp 8x8 face + hat, not clipped.
- [ ] Scrolling, typing and navigation are smooth; no repeated heavy drawing.
- [ ] APK installs cleanly on the emulator.

## Review output

Write `mobile-v2/reviews/<screen>.md`:

```md
# <screen> review
Verdict: match | mismatch
Evidence: site.png, app.png, diff.png
Mismatches:
1. ...
Required fixes:
1. ...
```

Do not use the word "готово" for a screen that is not `match`.
