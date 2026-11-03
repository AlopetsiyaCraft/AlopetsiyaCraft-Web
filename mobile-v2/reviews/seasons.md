# Seasons review

**Verdict: match**

Fresh install of `mobile-v2/app/build/outputs/apk/debug/app-debug.apk` (built 2026-11-03
18:16), 375×812 dp, dark, logged in as `e2e_runner`.

The previous structural defects are fixed. The tab panel, map inset/icon, photo cards and
build spacing now match the reference. Only sub-2 dp line-box residuals and one
content-specific long-URL wrap remain; they do not change the required layout or
interaction.

## Evidence

- Site: `specs/seasons/site.png`, `site-map.png`, `site-results.png`,
  `site-screenshots.png`, `site-build.png`; `specs/chat/site-season-chat.png`;
  live season-4 capture `reviews/evidence/site-season4-chat-375.png`.
- App: `reviews/evidence/seasons-375.png`, `seasons-map-375.png`,
  `seasons-results-375.png`, `seasons-results-bottom-375.png`, `seasons-photos-375.png`,
  `seasons-build-375.png`, `seasons-build-bottom-375.png`,
  `seasons-lightbox-375.png`, `seasons-chat-empty-375.png`,
  `seasons-chat-filled-375.png`, `seasons-chat-filled-scrolled-375.png`.
- 1:1 comparisons: `seasons-compare-list-375.png`, `seasons-compare-map-375.png`,
  `seasons-compare-results-375.png`, `seasons-compare-photos-375.png`,
  `seasons-compare-build-375.png`, `seasons-compare-chat-empty-375.png`,
  `seasons-compare-chat-filled-375.png` — **1504×1489**; app crop removes only the 87 px
  status/inset and 48 px gesture area, site cropped to 1489 px from the top. No resizing.
- API: season 1 has **4** photos, `modpackUrl: null`, and **0** events/rewards/winners.
- Season 4 has **100** read-only chat rows; reviewed in [chat.md](chat.md).

## Seasons list — pass

- Header **80 dp**; `ВСЕ СЕЗОНЫ` at content y **120**; count chip **81.5×24.4** vs site
  **82.13×24.39**.
- Four cards **343×136** at x 16; tops **174.5 / 330.5 / 486.5 / 642.5** vs site
  **172.5 / 328.5 / 484.5 / 640.5** (the accepted ~2 dp line-box offset); 20 dp gaps;
  strips **339×8** at x 18.
- Active `#5d9c3c` / archive `#4a4a4a`, `АКТИВНЫЙ` / `АРХИВ`, card text: all match.

## Tabs and content start — pass

- Panel **343×87** on device (source **86.53**; 1 px rounding).
- Row 1 button top **248**; row 2 top **285.5** vs site **285.27**.
- Widths **79.02 / 79.02 / 70.42 / 61.81 / 87.63** (source; measured within 0.5 dp);
  two-row wrap and green active state correct.
- Map panel top **351** vs site **350.53**; results title **351** vs **350.72**. The +0.5 dp
  offset is the only tab residual and does not alter panel geometry.

## Map tab — pass

- Panel **343×244** at x 16, top **351**.
- Inset **315×216** at content x **30**, y **365** (site 364.53).
- Grey line-art `ic_map` in the 48×48 tile replaces the colour emoji.
- Exact unavailable copy; extra `ОТКРЫТЬ КАРТУ` button is the required Android action.
  Tapping it started `com.android.chrome/...FirstRunActivity` via `Intent.ACTION_VIEW`;
  source contains no WebView/`android.webkit`.

## Results tab — pass

- `ИТОГИ СЕЗОНА` + `АРХИВ`; all three empty messages match exactly.
- Timeline **343×136** vs site **135.89**; rewards **343×114** vs **115.89**; winners top
  **687** vs **685.48**. Only the existing **1.9 dp** rewards-body difference remains.
- Filled event/reward/winner structures are implemented from the API but not exercised
  because season 1 is empty.

## Photos tab — pass

- `GET /api/photos?seasonId=1&limit=24&offset=0` returns **4** real photos; first card opens
  the shared lightbox at **1 / 4** with prev/next, share and comments.
- Visible card **343×201.5** at x **16** (content y **383**), vs site **343×201.69** at
  **382.53**.
- Outer **6 dp** radius, **4 dp** offset shadow, **6 dp** mat, **2 dp** border, inner
  **327×185.69** mat with **3 dp** radius and **323×181.69** image all verified.
- Card pitch/gap is now 16 dp; no inset or square-corner artifact remains.

## Build tab — pass with accepted line-box residual

- Icon **60 dp**, title **20/19**, description **16/24**, missing link **16/24**, pre-block
  gap **32 dp**, inset gap **16 dp**; all fixed.
- Icon/title are at **417/493** vs site **416.53/492.53**.
- Description **521** vs **519.53**, missing link **601** vs **599.53**, inset **665** vs
  **663.53**, divider/instructions **777** vs **775.53** — a consistent **+1.47 dp**
  font-line-box residual, not a spacing error. The inset is 80 dp and instructions/list
  remain correct.
- Missing-modpack copy, admin inset and four installation steps are present.

## Season chat — pass

Empty and populated states are covered in [chat.md](chat.md). Empty panel is **294 dp**, the
title wraps to two lines and the populated log is newest-first with 14/12 sp rows and 16 dp
padding. Only a content-specific long-URL wrapping difference remains (accepted).

## Keep

- 343×136 list cards, 8 dp strips, 20 dp gaps, active/archive states.
- Exact tab widths, 33.27 dp buttons, two-row wrap and active state.
- 343×244 map panel, 315×216 inset, line-art icon, external launch, no WebView.
- Results copy and empty states; 4 photos; 343×201.69 cards; 1/4 lightbox.
- Build 60 dp icon, 16/24 link, 32/16 gaps and installation list.

## PASS criteria

1. Tab panel **343×86.53**, rows **248/285.27**, widths above, content start **350.53** —
   verified within 0.5 dp.
2. Map inset **315×216** at x 30 with grey line-art — verified.
3. Photo card **343×201.69** with 327×185.69 mat, 323×181.69 image, 6/3 dp radii and 4 dp
   shadow — verified.
4. Build **60 dp** icon, **16/24** link, **32/16** gaps, inset **663.53**, instructions
   **775.53** — verified with an accepted +1.47 dp line-box residual.
5. Season-chat empty/filled states pass in [chat.md](chat.md).

No app/spec/site code was edited; no commit.
