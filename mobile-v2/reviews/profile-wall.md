# Profile Wall review

**Verdict: match**

All previous Wall issues are fixed on the current APK, and no regression was found in the
header, tabs, comments, composer or safe area.

## Evidence

- Site: `specs/profile-wall/site.png`, `site-post.png`, `site-comments.png`,
  `site-comments-full.png`, `site-full.png`, `metrics.json`, `metrics-comments.json`
- Current app: `reviews/evidence/profile-wall-post-375.png`,
  `profile-wall-comments-375.png`, `profile-wall-empty-375.png`,
  `profile-wall-composer-375.png`, `profile-avatar-compare.png`
- Shipped comparison: `specs/profile-wall/compare.png`, `compare-post.png`,
  `compare-comments.png`, `compare-empty.png`
- 375×812 dp, density 320; status bar excluded from content comparison; emulator restored to
  1080×2400 / density 420.

## Fixed / verified

1. **Header avatar is 96×96 dp** with a **104×104** frame at content (34,250), on both the
   AlexMilash wall and the self empty wall; no squashed skin and no blank 48 dp gap.
2. **Post heights are exact:** collapsed **157.66 dp**, expanded **436.5 dp** (app raw post
   top/bottom measured 157.5 / 436.5 dp; the 0.16 dp is panel-border pixel rounding).
3. **Comments chip is 172.56×26.05 dp** with the `💬` glyph; chip width and the post footer
   rhythm match.
4. Header card **343×327.17 at (16,112)**; wall content starts **459.5 dp**; no friend/request
   action.
5. Showcase **343×317.64 dp** (app ≈317.5), three real featured achievements with the site
   titles/dates/frame colours and 1 dp seams.
6. Sidebar audio **343×389.19 dp** (5×64 rows, 44 dp covers, 14/20 + 12/16), friends
   **343×127.19 dp** (real `testik123`, 36 dp head/name grid); both match.
7. Comments/replies/likes: root 62 dp rows, 42 dp reply indent, 12 dp gaps, 3 comments/2
   replies, dates and reply controls; input **173.06 dp** + send **125.94 dp** at 42.84 dp;
   no placeholder rows.
8. Empty self wall: composer with `Что у вас нового?`, `0/6`, `ОПУБЛИКОВАТЬ`, empty message
   `На вашей стене пока пусто.`; the composer remains visible above the IME.
9. Bottom tabs **55.59 dp + safe inset**, five 71 dp tabs (self 61.8 + 44 dp gear), fixed,
   active “Стена” green; tabs only on profile.
10. Safe area: header below status bar, tabs above gesture area, composer above IME; no
    arbitrary vertical stretching. The app-only fixed tab bar in the comparison crop is
    accounted for.

## Remaining differences — accepted

- Comment dates are dynamic (`1 нояб` vs the reference’s `вчера`), as expected.
- Monocraft advance/antialias differences and the deterministic star pattern are rendering
  differences, not layout errors.

## Actions checked

Wall tab navigation, comments expand/collapse, self empty state, composer focus with IME, and
the current layout of replies/likes were exercised. Publishing and new comment submission were
not re-run to avoid mutating the dev DB; their composer/input states are present.
