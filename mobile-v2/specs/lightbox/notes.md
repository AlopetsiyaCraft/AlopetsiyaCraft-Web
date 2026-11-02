# Lightbox — app vs site

Reference: `mobile-v2/specs/lightbox/spec.md`, `site.png`, `site-reply.png`,
`site-composer.png`. App build: `assembleDebug`, emulator 750×1624 @ 320 dpi (375×812 dp).

## Evidence

| File | What |
|---|---|
| `app.png` | open photo 1 / 7, comments loaded (27) |
| `app-reply.png` | reply banner + shortened comment list + “Ответить AlexMilash…” |
| `app-composer.png` | top composer dialog, reply mode, keyboard hidden for a fair comparison |
| `compare.png` | site vs app, open state |
| `compare-reply.png` | reply state |
| `compare-composer.png` | composer state |

Comparisons crop the 87 px status bar and 48 px gesture area from the app (1489 px content)
and use the same height from the site reference. The app panel is inside Android's safe area;
the reference panel spans the full 812 dp browser viewport.

## Result

Match for the visible structure:
- 375 dp panel with 2 px border, photo area 371×208.7 dp (16:9), close 36 dp, prev/next 44 dp,
  counter 68×28, bottom bar 56 dp with `Сезон 3` + share.
- Meta block 74 dp, author green + season muted, comments title “Комментарии (27)”.
- Comment rows: 32 dp head with profile frame ring, author nick colour (purple for
  AlexMilash), `→ @nick` reply marker, text, date, “Ответить”, outline heart + count.
  Replies are flattened one level under the root, indented 42 dp.
- Reply banner 40 dp (`Ответ @AlexMilash: «еуые»`), list shrinks, composer trigger changes.
- Composer is a top dialog: head `ОТВЕТ ALEXMILASH` / `0/500`, 92 dp textarea with the green
  focus ring, Отмена/Отправить buttons. Keyboard never covers it; it is anchored above the IME.

## Safe area difference

The app lightbox panel is 744.5 dp tall (812 minus status/gesture insets), so the scrollable
comment viewport is ~66 dp shorter than the site's 367.3 dp. The photo, bar, meta, title and
first rows align; the composer sits higher. All controls clear the status bar, cutout and
gesture bar, and the dark backdrop is drawn behind the system bar areas.

## Interactions verified

- Prev/next wrap and update the counter (`1 / 7` → `3 / 7`).
- Share opens the Android chooser (`com.android.intentresolver/.ChooserActivityLauncher`) with
  the configured-origin `/gallery?photo=<id>` URL. The site copies to clipboard; Android uses
  `Intent.ACTION_SEND` as required.
- Comment like toggled on `testik123` (1 → 2, filled red heart) and restored (2 → 1) with the
  same UI state; the API result is applied in place.
- Reply selected on the root comment; banner and shortened list verified; cancel restores the
  default composer label.
- Composer focused automatically, keyboard opened without covering the textarea; send was
  verified with a real comment (text `test`) on photo id 12 (third card in the all-seasons
  feed). That photo now has `Комментарии (1)`; this is dev-DB test data from verification, not
  a static fixture.
- Guest branch: after clearing the session, opening a photo showed no comments title, list or
  composer, matching the site's `isLoggedIn && <CommentTree>` behavior.
- Empty comments state is implemented (`Комментарии` then “Комментариев пока нет” after load).

## Known limitations

- Zero-count comment hearts are hidden, matching the site's mobile behavior (the web control is
  opacity 0 until hover). Comments with a count can be liked/unliked.
- The “Оценили: N” hover tooltip with mini heads is web-only and not rendered on Android.
- Comment list does not auto-scroll, matching the site; it starts at the top.
- No comment edit/delete (the site has none in this lightbox).
- The app lightbox opens from the current gallery list, so the counter reflects that list (7 for
  logged-in all seasons, 1 in a season filter, 6 for guests).
