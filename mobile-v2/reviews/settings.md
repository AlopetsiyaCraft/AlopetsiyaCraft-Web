# Profile Settings review

**Verdict: match**

Both previous blockers are fixed:

1. Skin viewer is now **300×400 at x 42–342**; placeholder text centre **191.5 dp** (the
   half-dp glyph bounds around the 192 dp box centre). The site’s 9 dp right overflow is
   reproduced.
2. Dirty customization save is now **239.5×40** with the full
   **`СОХРАНИТЬ ОФОРМЛЕНИЕ`** label; idle remains **168.27×40** with `НЕТ ИЗМЕНЕНИЙ`.

Fresh install of `mobile-v2/app/build/outputs/apk/debug/app-debug.apk` (built 2026-11-03
10:48), emulator 750×1624 px @ 320 dpi (375×812 dp), logged in as `e2e_runner`.

## Evidence

- Site: `specs/settings/site.png`, `site-full.png`, `site-layout.png`,
  `site-layout-full.png`, `metrics.json`, `metrics-layout.json`
- App: `reviews/evidence/settings-375.png`, `settings-appearance-375.png`,
  `settings-appearance-dropzone-375.png`, `settings-appearance-bottom-375.png`,
  `settings-customization-375.png`, `settings-socials-375.png`,
  `settings-customization-low-375.png`, `settings-save-dirty-375.png`,
  `settings-blocks-375.png`, `settings-discord-375.png`,
  `settings-layout-375.png`, `settings-layout-bottom-375.png`,
  `settings-layout-actions-375.png`, `settings-skin-2d-375.png`
- 1:1 comparisons: `settings-compare-375.png` (top), `settings-layout-compare-375.png`
  (layout) — **1504×1489**, site 750 px + 4 px divider + app 750 px; app removes only the
  87 px status bar and 48 px gesture area, site cropped to 1489 px from the top. No resize.
- Viewer: `settings-viewer-compare-1to1.png` — 1404×600 native crops of the viewer band,
  no resize.
- Dirty save: `settings-save-dirty-1to1.png`; the site dirty label was captured at
  `settings-save-dirty-site-375.png` (auto-width 239.47×40).

## Shell and card positions

Sticky header **80 dp**, 48 dp top/bottom page padding, 16 dp sides, no profile card and no
bottom tab bar. Back link starts at content y **131**, H1 at **176**.

| Card | Site | App |
|---|---|---|
| Nickname | (16,230.8) **343×219.22** | top **230.0**, height **219.5** |
| Appearance | (16,474.02) **343×1108.38** | top **473.5**, height **1108.5** |
| Customization | (16,1606.39) **343×1540.11** | top **1606.0**, height **1540.5** |
| Blocks | (16,3170.5) **343×220.38** | top **3170.5**, height **220.5** |
| Discord | (16,3414.88) **343×288.38** | top **3415.0**, height **288.5** |

The first card is 0.8 dp higher and the cumulative positions stay within 0.8 dp; no visible
section shift. Layout page: list starts **308.0** vs site **306.8** (+1.2 dp), actions
**1.2 dp** lower; the eight row heights themselves are **143.5 / 114.5 / 129** and the
100.22 dp rows (+0.1 dp), matching the site’s 143.39 / 114.61 / 129 / 100.22.

## Nickname

- Input **163×42.84 at x 42**; button **115.77×40 at x 217.23**; label “Ваш никнейм” and
  48 dp hint. The red `0` and green underlined shop link are visible.
- The button is disabled: same nickname, 0 paid changes (`credits = 0`); the name-change
  path cannot be exercised without a paid credit. No BLD/chips were changed.
- No clipping in the hint or link.

## Appearance

- Intro is four lines in the 291 dp column, with the same line breaks as the site.
- Viewer **300×400 at x 42–342** (site x 42–342; y 644.0 vs 644.39). Text
  `У вас нет скина и плаща` is centred at **191.5 dp** glyph bounds (192 dp box centre) and
  is not clipped. The 9 dp right overflow is present.
- Model inset **291×196 at x42**, buttons **125.94 / 121.06×60**, default STIV selected,
  four-line hint; matches.
- Dropzone **291×144 at x42**, dashed 2 dp, both text lines wrap as on site.
- Help inset **291×100 at x42**; links fit.
- **Populated skin:** uploaded a real 64×64 PNG, saw `Скин обновлён!`, the avatar update and
  the remove dialog; `/api/user/skin` returned the new URL. The populated viewer is a flat
  2D PNG (`ContentScale.Fit`) rather than the site’s 3D SkinViewer. This is the documented
  platform construction difference, flagged but outside the empty reference.
- Upload/delete restored `skinUrl=null`; model switched wide→slim→wide and is `wide` again.
  Cape uses the same upload/delete path but was not re-run in this pass.

## Customization

- Card **343×1540.5**, head + sections; section heights match 184 / 379.77 / 100 / 455.97 /
  168 and 40 dp save, 24 dp gaps.
- Seven nick-colour presets + custom `Свой` row (32×24 swatch); seven 91.66×65.92 background
  tiles; custom background **291×126** with 100 BLD purchase copy and disabled-by-unlock
  uploader; frame `Без рамки` 120×32; six 291 dp social inputs; featured empty inset 291×88
  with `0/3`.
- Dirty save is now **239.5×40** with the full **`СОХРАНИТЬ ОФОРМЛЕНИЕ`** label; idle stays
  **168.27×40** with `НЕТ ИЗМЕНЕНИЙ`. No clipping. The site dirty auto-width is 239.47×40.
- Real API effect verified on the previous build: selected background `Трава`, saved,
  `/api/mobile/profile` returned `profileBg=grass`; then restored defaults. The current
  build shows the default selection from `/me`; the dirty label was re-captured here.
- Save state now changes from `НЕТ ИЗМЕНЕНИЙ` to the full dirty label; no BLD was spent.

## Blocks and Layout

- Blocks card **343×220.5**; body copy 5 lines; button **158.81×32**; opens the layout page.
- Layout page has no bottom bar, back link/title/intro, eight rows:
  select **164.38×36**, checkbox target **58.28×16.31** with 16×16 box, arrows
  **27.56×23.44**, save **193.69×32**, reset **97.77×32**, final hint 48 dp.
- The app deliberately reproduces the site’s narrow 48.34 dp title/hint column and the real
  select/hint overlap; no silent repair.
- Real API effect verified: set Audio `visible=false`, saved; `/api/mobile/profile` showed
  audio hidden. Pressed `СБРОСИТЬ`, saved again; API returned all eight blocks visible with
  the default widths. No BLD/chips changed.

## Discord and data source

- Discord card **343×288.5**; 7-line explanation, unlinked state, **235.33×40** button with
  icon. OAuth is configured; tapping opens the external browser. The link flow was not
  completed, so the linked branch is source-only.
- **Data source fix verified:** `SettingsViewModel` now reads credits, skin/cape/model,
  unlocked frames, background unlock, Discord ID and OAuth configuration from
  `/api/mobile/me`. The only remaining secondary call is the featured-achievement ID list
  from the mobile profile API; no rendered settings HTML is parsed.
- Visible values match `/me`: nickname `e2e_runner`, credits **0**, only `Без рамки`,
  custom background locked, no socials, featured **0/3**, Discord unlinked, skin/cape null,
  model `wide`, default layout. No silent scrape defaults remain.

## Safe area / limits

No bottom tab bar on Settings or Layout; header is sticky and the page bottom respects the
gesture inset. Name change is blocked by 0 credits; cape upload/delete and Discord completion
were not re-run; the populated skin preview is 2D. Profile/customization/layout/skin/model
data are back at baseline (`default` background, empty nick colour/frame/socials/featured,
layout default, skin/cape null, model wide); temp files were removed.

No app or spec code was edited and nothing was committed.
