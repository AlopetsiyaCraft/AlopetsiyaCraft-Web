# UI finish gate — all screens

Final integrated build re-reviewed on `alopetsiya` (`emulator-5554`) and a parallel pass on
`emulator-5556`. Captures at 750×1624 px / density 320 (375×812 dp), content below the status
bar; both emulators restored to 1080×2400 / density 420.

## Verdicts

| Screen | Verdict | Main reason |
|---|---|---|
| [Home](home.md) | **match** | Five foundation blockers fixed; no regression. |
| [Menu](menu.md) | **match** | Border sizing fixed; drawer structure/content correct. |
| [Login](login.md) | **match** | Typed text fixed; 343/44/40 dp geometry matches. |
| [Register](register.md) | **match** | Typed text fixed; 343×472 dp panel, 44 dp inputs. |
| [Gallery](gallery.md) | **match** | Header/title/tabs/grid/card geometry matches; font-only tab widths. |
| [Lightbox](lightbox.md) | **match** | All three previous layout errors fixed; no regression. |
| [Profile Overview](profile-overview.md) | **match** | Friends block now 108.5 dp; avatar/audio/tile and all adjacent blocks pass. |
| [Profile Wall](profile-wall.md) | **match** | Avatar, post heights and comments chip fixed; no regression. |
| [Profile Music](profile-music.md) | **match** | 343×486 panel, 7 rows, playing/pause and real audio; no mini-player. |
| [Profile Photos](profile-photos.md) | **match** | Empty/uploader/albums/empty exact; upload, album, grid and lightbox verified. |
| [Profile Friends](profile-friends.md) | **match** | Public 165.5×58.5 card; self 343×111 panel; full-width accepted cards match live source. |
| [Statistics](stats.md) | **match** | 900 dp table/339 dp port, sticky player, sort/scrollbar/compare/achievements verified. |
| [My Audio](my-audio.md) | **match** | Selected cover full label, auto button, 64×64 preview, 32×32 clear, 341 dp modal; idle 269 dp/empty unchanged. |
| [Profile Settings](settings.md) | **match** | Viewer 300×400 at x42–342; dirty save 239.5×40 full label; idle 168.27; `/me` values correct. |
| [Inventory](inventory.md) | **match** | Empty/populated 36/4/1/27, armor order, vitals, item details; Back now closes overlay and keeps scroll. |
| [Market](market.md) | **match** | Feed row/head/seller/dates fixed; active-lot seller heads + item counts verified. |
| [Shop](shop.md) | **match** | Balance auto-sizes 127.5/154/167.5; case prizes and JSON purchases/orders verified. |
| [Seasons](seasons.md) | **match** | Tabs/map/photos/build fixed; only +1.5 dp build line-box residual. |
| [Chat](chat.md) | **match** | Placeholder, season empty/filled and live pass; long-URL wrap accepted. |
| [Wallet](wallet.md) | **match** | Ё restored with unchanged H1/subtitle layout; focus scrolls converter fully above IME. |
| [Notifications](notifications.md) | **match** | Bell/badge/panel and all read states match; wallet/inventory links now navigate. |

## Part A — foundation blockers (verified)

Input text is **`#f4f4f4`**; borders are inset (panels 343 dp, inputs 44 dp, submit 40 dp,
Menu CTA 40 dp, switch 36×20 dp); common achievement cards have no green rail; players head
34 dp and status 331–340.5 dp; grass top 3 dp is solid **`#7dbb52`** (the site reference
colour; the brief’s `#7d9752` appears to be a typo). Remaining text-width differences are
1–2 dp font-advance differences with identical line breaks/anchors.

## Gallery

Default and “Сезон 3” states match: 80 dp header, `ГАЛЕРЕЯ` at y 112, 343×86.53 dp tabs,
343 dp one-column grid, 16 dp gaps, 343×201.69 dp cards, 6/3 dp radii, no captions/upload.
Card tap, season filter and full scroll verified. Tab widths differ 1–2 dp due Monocraft
advances; accepted as font rendering. Infinite scroll/guest/loading states were not exercised.

## Lightbox — fixes verified

1. **Bar/meta divider present:** app full-width black line at raw y **620–623 px** = content
   **266.5–268 dp**, site **267–268.5 dp**; meta/comments border **340.5–344 dp** vs site
   **341–344.5 dp** (≤0.5 dp). The previous 2.5 dp meta/title shift is gone.
2. **Composer panel fixed:** panel bottom border content **444–447 px**, exactly site; outer
   height **224 dp** vs site 224.19. Textarea/buttons unchanged and aligned. Verified in
   default and reply modes.
3. **Close/arrows fixed:** close outer x **329–364.5 dp** vs site 329–365; prev starts
   **14 dp**; next ends **360.5 dp**; sizes 36/44 dp. No inset remains.

No regression in photo (371×208.69 dp), bottom bar (56 dp), meta, comments (62 dp rows,
12 dp gaps), reply banner (331×40 dp), composer, or safe area. The app’s **67.5 dp shorter
comment viewport** remains the expected safe-area consequence; photo/bar/meta/title/row
geometry is unchanged within 1 dp and controls stay above the gesture bar. No arbitrary
compression was found.

Verified actions this pass: open, next (1/7→2/7), close, reply state, composer open in default
and reply modes. Share/like/send and 7→1 wrap were not re-run; no code path changed for them.

## Profile shell — Overview + Wall

- Header card geometry passes: non-self **343×327.17 at (16,112)** with grid start **459.5**;
  self **343×369.97**, edit button **32 dp at y 427.97**, grid start **502.5**. No
  friend/request buttons; only self has “Изменить профиль”.
- **Avatar fixed:** 96×96 dp with 104×104 frame, content (34,250), for both Alex and the self
  “Нет скина” tile; no squash/blank gap. See current `profile-avatar-compare.png`.
- **Audio fixed:** Overview covers 44×44, title 14/20, artist 12/16; panel 336.38 dp.
- **Friends fixed:** 3-column 36×36 heads, 12/16 names below, **56 dp tile**, **64 dp body**;
  outer panel measured **108.5 dp** (raw y 1135–1351) vs site 108.38 dp. Adjacent 16 dp gaps
  and season/photo/top blocks are unchanged.
- Tabs: five **71 dp** tabs (self **61.8 + 44 dp gear**), fixed, safe-area padded, active
  green.
- **Wall fixed:** collapsed/expanded posts **157.66 / 436.5 dp**, comments chip
  **172.56×26.05 dp** with `💬`; avatar and all Wall states pass.
- Wall showcase **343×317.64** (app ≈317.5), audio sidebar 389.19, friends sidebar 127.19,
  3 comments/2 replies with 42 dp indent, input 173.06 + send 125.94, empty self composer and
  keyboard-safe composer, active “Стена” tab, safe-area header/tabs.

## Profile tabs — Music, Photos, Friends

All three hide the profile header; content starts at 112 dp, the tabs are 5×71 dp (self
5×61.8 + 44 dp gear), active states are correct, and the bars sit above the gesture safe area.

- **Music:** panel **343×486 at y 153**; first row 155; six 1 dp dividers; last row 68;
  36 dp play/cover; 187 dp text column. All seven real tracks render. Playing row turns
  **`#5d9c3c`** with a pause icon and appends the duration (`3:22` vs site `3:21`, dynamic).
  `dumpsys audio` confirms `MediaPlayer` / `USAGE_MEDIA` / `CONTENT_TYPE_MUSIC` /
  `state:started`. No mini-player at 375.
- **Photos:** Alex empty inset **343×104 at (16,112)**. Self upload panel
  **343×551.5 at 112** (site 551.22); albums **343×175.5 at y 679.5** (site 175.22); own
  empty **343×124 at y 871** (site 870.44). Dropzone 307×128 at 170.38; season 334.38;
  album 410.38; visibility 486.38; caption 550.38; submit 125.94×40 at 605.22. Real upload,
  album create, filter chips, grid and lightbox were exercised on this APK and then removed;
  public profile remains read-only.
- **Friends:** public card **165.5×58.5 at y 153** (site 58.39), 2 columns, 32 dp head,
  14/20 name, 9.6/14.4 date. Self add panel **343×111 at y 159** (site 110.84 at 158.8);
  search row 42.84; live search returns five accounts; outgoing add/cancel verified. Self
  accepted cards are **correctly full width**: live `FriendsTab.tsx` uses
  `grid sm:grid-cols-2 lg:grid-cols-3`, so below 640 px it is one column. The spec’s self
  “2 columns at 375” sentence is stale; public cards remain 2 columns.
- **Shared truncation:** the album input reads `Название нового` on both site and app (the
  full source placeholder is longer); the selected season also truncates on both. No
  app-only text clipping was found.

## Statistics

- Logged header **80**, guest **72**; title y 112/104. Table panel **343×506.5 at y
  160.5/152.5** (site 506.3); head 40.38, scroll region 461.92, table **900×449.92** inside
  **339 dp**, 11×38 body rows, custom **12 dp** scrollbar.
- Sticky player: natural x 58 at scroll 0 (rank visible); pinned to x 18 at mid (~283 dp)
  and max (561 dp); rank scrolls completely away. Visible columns at 0 are `#`, `ИГРОК`,
  `СМЕРТЕЙ`, plus 11.23 dp of `МОБОВ` (guest 39.91 dp). Thumb travels 20→231.5 dp.
- Sort `СМЕРТЕЙ` reorders and resets scroll; active header `#5d9c3c`, body column tinted;
  gold/silver/bronze ranks and row-6 `ТЫ` chip present; guest loses the chip.
- Comparison **343×1108.46 at y 687.0** (site 1108.45 at 686.8); achievements **343×643.5
  at y 1815.46** (site 642.75 at 1815.25), 8 real rows. The +0.75 dp achievement height is
  per-row pixel snapping (8×73.92 dp → 148 px each), not a layout error.
- Empty/zero-player states are unreferenced; `/stats` has no bottom bar.

## My Audio

- `/music` resolves to `/profile/e2e_runner/music` when logged in and redirects to login
  for a guest. Content starts 112; empty inset **343×124 at y 336** (site 335.84); search
  row 277; self tabs 5×61.8 + 44 dp gear, audio active.
- Upload modal **343×269 at y 271.5** (site 269.19 at 271.41), 70% scrim below the header,
  file/cover pickers, progress bar, type error, real 13.7 MB upload, populated row,
  playback (`MediaPlayer` started), search empty state, delete and disc error all verified.
  No mini-player at 375.
- **Cover fix verified:** selected label **`ОБЛОЖКА ГОТОВА ✓`** full on one line in an
  auto-sized **188×40** button; preview **64×64**; clear target **32×32**; selected modal
  **343×341.0 at y 271.5**. The 32×32 clear returns the modal to **269.0 dp**; the empty
  state is pixel-identical to the previous build. The idle cover button auto-sizes to
  **148×40** (was 156.47); this is the same ~8 dp Monocraft auto-size delta as the site
  selected button (196 vs 188) and is accepted.

## Profile Settings and layout

- Shell: header 80, 48 dp top/16 dp sides, no profile card and no bottom tab bar; back link
  y131, H1 y176.
- Cards: nickname **343×219.5 at 230.0** (site 219.22 at 230.8); appearance **343×1108.5
  at 473.5** (1108.38 at 474.02); customization **343×1540.5 at 1606.0** (1540.11 at
  1606.39); blocks **343×220.5 at 3170.5** (220.38); Discord **343×288.5 at 3415.0**
  (288.38). Layout list starts **308.0** vs 306.8 (+1.2 dp); row heights match.
- Nickname fields/hint/credits-0 disabled state match; no name change exercised.
- Appearance: model inset **291×196**, buttons **125.94/121.06×60**, dropzone **291×144**,
  help **291×100**. Viewer fixed to **300×400 at x 42–342**; placeholder glyph centre
  **191.5 dp** (192 dp box centre). The app’s 9 dp right overflow matches. Populated skin is
  still a flat 2D PNG, not the site 3D viewer (accepted construction difference).
- Customization: seven colours/seven backgrounds/custom locked/frame/socials/empty featured
  all match. Dirty save is now **239.5×40** with full **`СОХРАНИТЬ ОФОРМЛЕНИЕ`**; idle stays
  **168.27×40** with `НЕТ ИЗМЕНЕНИЙ`. No clipping.
- Blocks/layout: eight rows 143.39/114.61/129/114.61/114.61/100.22×3; select 164.38,
  checkbox 58.28, arrows 27.56×23.44, save/reset 193.69/97.77×32. Defaults render.
- Discord unlinked card and 235.33×40 OAuth button match; OAuth not completed.
- **Data source fixed:** settings values now come from `/api/mobile/me`; visible values match
  credits 0, only `Без рамки`, locked background, empty socials/featured 0/3, Discord
  unlinked, skin/cape null, model `wide`, default layout. Only featured IDs come from the
  mobile profile API; no HTML scraping remains.
- Layout list +1.2 dp vs site and actions +1.2 dp remain an accepted line-box rounding; row
  heights and controls match.

## Market

- Shell/header, title at 112, action row, 2×2 stats (`0/0/13/112 BLD`), empty inset
  **343×128**, and the documented search/sort overlap are preserved (26.38 dp field,
  71.61 dp button at x50.38, sort at x80.13).
- **Fixed:** sales feed rows are now **67.25 dp** with 32 icon, **12 px/58.19 dp**
  ellipsized title, **9.6 px seller→buyer inline**, 12 px price and **9.28 px date** on the
  second line; feed head **43.89**. The search/sort overlap remains as documented.
- Detail: chart **550/279/7** and dates, stats, lots, 12-row compact history and
  **156.91×33.33 / 150.09×32** order form match. Active detail lot shows the real seller
  head and **`3 шт.`**; My active shows the real e2e head and **`3 шт.`**.
  Main feed icons are slightly softer than site `pixelated`; detail icons use
  `FilterQuality.None`.
- Real actions verified with fixtures: sell diamond lot 100 BLD, my active/cancel (stock
  returned), sold history `+9 BLD`, active jungle lot buy at 10 BLD (buyer 100→90, seller
  +9, sale/delivery created). Fixtures cleaned; baseline counts restored.

## Shop

- Shell, title/subtitle, wheel panel **343×615.14** (app top 230.5 vs site 228.5, +2 dp),
  303 dp wheel, **72 dp hub**, eight 45° sectors/labels and spin states/countdown match.
  The Canvas token glyphs (`B`/`≡`) are a documented simplification of the site's stacked
  chips.
- **Fixed:** balance panel auto-sizes **127.5 / 154.0 / 167.5 dp** at 0/100/1000 BLD
  (source 127.38 / 154.03 / 167.36); label/value/`BLD` stay on one line. Site at 100 is
  154.03×42.92. Case cards show both 8-row prize lists.
- Categories **52.38/101.13/76.75/76.75**, 14 products, case prize rows, `до 1 шт.`
  limits and disabled `НЕ ХВАТАЕТ N BLD` controls match. Purchases/orders/state come from
  `/api/mobile/shop/*` JSON; no SSR/RSC parser. Services match.
- Real purchase (100→75 BLD, order row `#67`) and daily spin (+3 BLD, `ЖДИ`, countdown,
  result) verified. Temporary BLD/chips/orders/spins restored; no fake states. Only the
  accepted +2 dp H1 line-box offset at wheel/catalog top remains.

## Seasons

- Fixes verified on the 18:16 APK: tab panel **343×86.5** (source 86.53), rows
  **248/285.5** vs **248/285.27**, widths **79.02/79.02/70.42/61.81/87.63**, content
  start **351** vs **350.53**.
- Map: panel **343×244**, inset **315×216** at x30, grey line-art icon, external Chrome
  launch via `Intent.ACTION_VIEW`; no WebView.
- Photos: card **343×201.5** at x16, mat **327×185.69**, image **323×181.69**, 6/3 dp
  radii, 4 dp shadow; 4 real photos and 1/4 lightbox work.
- Build: icon **60 dp**, link **16/24**, gaps **32/16**; inset/instructions are **+1.47 dp**
  (665 vs 663.53; 777 vs 775.53) from the accepted font line box.
- List is unchanged and correct; results copy/panels match (reward body remains 1.9 dp
  shorter); no structural regression.

## Chat

- Placeholder now shows single-line `Написать сообщ`; Home logged/guest dimensions are
  unchanged: head **44.5** vs **44.36**, body **320**, composer **70/66**, input
  **178.5×44**, send **128.56×44**.
- Season empty: panel **294**, icon **60**, title two **243 dp** lines with **0.8 sp**
  spacing/shadow, description **16/24**; only a +1.47 dp description line-box residual.
- Season filled: newest-first, rows **14/12 sp**, padding **16**, head **40.5** vs
  **40.375**, body **600** with verified internal scroll. Long URLs wrap in the app while
  the site clips them; accepted content-specific divergence.
- Live: app send and SSE each produced one row; no duplicate after the 15 s poll;
  auto-scroll and keyboard-safe composer verified. Test rows deleted; 567 rows/max 593.
- No reply/floating UI, no WebView; safe-area placement unchanged.
## Wallet — fixes verified

- **Ё fixed:** H1 now renders **`КОШЕЛЁК`** with the diaeresis; bounds stay **y112–140.5**
  and subtitle **y144.5–184.5** (site crop comparison). Guest uses the same block.
- **IME fixed:** from scrollY=0, focus auto-scrolls the converter to **y236–521**; the
  amount field outline is **y405–453.5**, `ОБМЕНЯТЬ` **y463–498.5**, IME top **y557** —
  36 dp panel clearance, no manual swipe. Error and success messages remain fully visible
  when the panel grows (`wallet-ime-error-375.png`, `wallet-ime-success-375.png`).
- Idle geometry unchanged: balances **343×156 / 343×140**, converter **343×284.5** (source
  284.48), history empty **343×152.5**; input/submit/disabled states unchanged. BLD→chips
  success re-run **100/100→96/200**; errors and chips preview rechecked. Temporary balance
  and 2 ledger rows removed; final **0 BLD / 0 chips / 0 rows**.
- Guest, drawer and Shop entry points still work; no bottom bar. Pagination rechecked on
  this build with a 44-row fixture (1–20 / 21–40 / 41–44, disabled ends, 58.5 dp rows).

## Notifications — match

- Header 80 dp logged/72 guest, bell **36×36 at x267, y26** (relative), icon 16; bell is
  absent for guests and present on Home/Profile/Shop/Market/Seasons.
- Panel **320 dp wide at x8** (the documented 8 dp clamp; site starts at −17), top
  **bell bottom +8** (header-relative y70), 2 dp border + 4 dp hard shadow; empty
  **113.5 dp**, list max **320 dp**. Head 37.5 dp, 10.88/16.32 700, exact
  `УВЕДОМЛЕНИЯ`; empty copy exact.
- Badge **16×16**, #d64545, 8.8 sp white, 4 dp offset; 1/9/`9+` verified at 1/9/10
  unread. Unread tint is exactly `rgba(93,156,60,.08)`; read rows transparent;
  8 dp type dot, 6 dp unread dot, 2 dp divider, 2-line body clamp.
- 20-row page and scroll, per-item read (inline and link), mark-all (8→0, server-backed),
  loading `Загрузка…`, error + `ПОВТОРИТЬ`/retry, outside/Back dismissal, and link
  navigation to profile/shop/market/seasons verified. `/wallet` and `/inventory` links now
  navigate to the merged screens; the earlier toast gap was fixed in integration.
- No persistent custom scrollbar (Android scroll); title/time line boxes follow the live
  source (`leading-snug`, `text-[0.58rem]`) rather than the spec's rounded sizes.
  Fixtures cleaned; unread restored to 0.

## Evidence index

`reviews/evidence/`: `home-375.png`, `home-logged-in-375.png`, `home-players-375.png`,
`home-achievements-375.png`, `home-grass-compare.png`, `menu-user-375.png`,
`menu-guest-375.png`, `menu-user-scrolled-375.png`, `login-375.png`, `login-filled-375.png`,
`register-375.png`, `register-filled-375.png`, `gallery-375.png`,
`gallery-season-3-375.png`, `gallery-bottom-375.png`, `lightbox-375.png`,
`lightbox-reply-375.png`, `lightbox-composer-375.png`, `lightbox-composer-reply-375.png`,
`lightbox-divider-compare.png`, `lightbox-composer-compare.png`,
`profile-overview-alex-375.png`, `profile-overview-self-375.png`,
`profile-overview-stats-375.png`, `profile-overview-friends-375.png`,
`profile-overview-audio-rows-375.png`, `profile-avatar-compare.png`,
`profile-wall-post-375.png`,
`profile-wall-comments-375.png`, `profile-wall-empty-375.png`, `profile-wall-composer-375.png`,
`profile-music-alex-375.png`, `profile-music-playing-375.png`,
`profile-music-compare-375.png`, `profile-music-compare-playing-375.png`,
`profile-photos-alex-375.png`, `profile-photos-self-375.png`,
`profile-photos-self-scroll-375.png`, `profile-photos-uploaded-grid-375.png`,
`profile-photos-lightbox-375.png`, `profile-photos-compare-alex-375.png`,
`profile-photos-compare-self-375.png`, `profile-photos-album-placeholder-1to1.png`,
`profile-friends-alex-375.png`, `profile-friends-self-375.png`,
`profile-friends-search-375.png`, `profile-friends-outgoing-375.png`,
`profile-friends-compare-alex-375.png`, `profile-friends-compare-self-375.png`,
`stats-375.png`, `stats-mid-375.png`, `stats-scrolled-375.png`, `stats-sorted-375.png`,
`stats-guest-375.png`, `stats-compare-panel-375.png`, `stats-achievements-375.png`,
`stats-compare-375.png`, `stats-compare-sorted-375.png`,
`stats-compare-scrolled-375.png`, `stats-compare-guest-375.png`,
`my-audio-375.png`, `my-audio-upload-375.png`, `my-audio-upload-selected-375.png`,
`my-audio-upload-cleared-375.png`, `my-audio-upload-error-375.png`,
`my-audio-populated-375.png`,
`my-audio-playing-375.png`, `my-audio-search-375.png`, `my-audio-delete-375.png`,
`my-audio-disc-error-375.png`, `my-audio-empty-after-delete-375.png`,
`my-audio-guest-login-375.png`, `my-audio-compare-375.png`,
`my-audio-compare-upload-375.png`, `my-audio-cover-selected-1to1.png`,
`my-audio-cover-selected-compare-1to1.png`, `my-audio-cover-selected-site-375.png`,
`settings-375.png`, `settings-appearance-375.png`,
`settings-appearance-dropzone-375.png`, `settings-appearance-bottom-375.png`,
`settings-customization-375.png`, `settings-socials-375.png`,
`settings-customization-low-375.png`, `settings-save-dirty-375.png`,
`settings-save-dirty-1to1.png`, `settings-save-dirty-site-375.png`,
`settings-blocks-375.png`, `settings-discord-375.png`, `settings-layout-375.png`,
`settings-layout-bottom-375.png`, `settings-layout-actions-375.png`,
`settings-skin-2d-375.png`, `settings-compare-375.png`,
`settings-layout-compare-375.png`, `settings-viewer-compare-1to1.png`,
`market-375.png`, `market-feed-375.png`, `market-detail-375.png`,
`market-detail-history-375.png`, `market-detail-lot-375.png`, `market-my-375.png`, `market-my-active-375.png`,
`market-my-cancelled-375.png`, `market-my-sold-375.png`, `market-sell-375.png`,
`market-sell-form-375.png`, `market-buy-dialog-375.png`, `market-buy-result-375.png`,
`market-compare-main-375.png`, `market-compare-detail-375.png`,
`market-compare-my-375.png`, `market-compare-sell-375.png`,
`shop-wheel-375.png`, `shop-wheel-bottom-375.png`, `shop-catalog-375.png`,
`shop-balance-100-375.png`, `shop-balance-1000-375.png`, `shop-balance-site-100-375.png`,
`shop-cases-375.png`, `shop-services-375.png`,
`shop-purchases-375.png`, `shop-buy-dialog-375.png`, `shop-buy-success-375.png`,
`shop-spin-result-375.png`, `shop-spin-bottom-375.png`,
`shop-compare-wheel-375.png`, `shop-compare-services-375.png`,
`seasons-375.png`, `seasons-map-375.png`, `seasons-results-375.png`,
`seasons-results-bottom-375.png`, `seasons-photos-375.png`, `seasons-build-375.png`,
`seasons-build-bottom-375.png`,
`seasons-lightbox-375.png`, `seasons-chat-empty-375.png`,
`seasons-chat-filled-375.png`, `seasons-chat-filled-scrolled-375.png`,
`seasons-compare-list-375.png`, `seasons-compare-map-375.png`,
`seasons-compare-results-375.png`, `seasons-compare-photos-375.png`,
`seasons-compare-build-375.png`, `seasons-compare-chat-empty-375.png`,
`seasons-compare-chat-filled-375.png`, `site-season4-chat-375.png`,
`chat-logged-375.png`, `chat-guest-375.png`, `chat-keyboard-375.png`,
`chat-live-send-375.png`, `chat-live-sse-375.png`,
`chat-compare-logged-375.png`, `chat-compare-guest-375.png`,
`wallet-375.png`, `wallet-history-empty-375.png`, `wallet-balances-100-375.png`,
`wallet-balances-after-bld-375.png`, `wallet-preview-bld-375.png`,
`wallet-preview-chips-375.png`, `wallet-preview-chips-min-375.png`,
`wallet-success-bld-375.png`, `wallet-success-chips-375.png`,
`wallet-error-bld-375.png`, `wallet-error-chips-375.png`,
`wallet-history-page1-375.png`, `wallet-history-page2-375.png`,
`wallet-history-page3-375.png`, `wallet-guest-375.png`, `wallet-drawer-375.png`,
`wallet-from-shop-375.png`, `wallet-ime-375.png`, `wallet-ime-error-375.png`, `wallet-ime-success-375.png`,
`wallet-compare-375.png`, `wallet-title-compare-375.png`,
`notif-01-empty.png`, `notif-02-badge1.png`, `notif-03-badge1-closed.png`,
`notif-05-read-both.png`, `notif-06-badge0-closed.png`, `notif-07-badge9.png`,
`notif-08-list-scrolled.png`, `notif-09-item-read-inline.png`, `notif-10-mark-all.png`,
`notif-11-badge9plus-closed.png`, `notif-12-badge9plus-panel.png`,
`notif-13-long-body.png`, `notif-14-link-shop.png`, `notif-15-link-market.png`,
`notif-16-link-seasons.png`, `notif-17-link-wallet-toast.png`,
`notif-18-link-profile-pomya.png`, `notif-19-link-inventory-toast.png`,
`notif-20-empty-after-cleanup.png`, `notif-22-loading.png`, `notif-23-error.png`,
`notif-24-retry-ok.png`, `notif-26-guest-header.png`, `notif-28-final-empty-home.png`,
`app-icon-launcher-1080.png`.

No app code, specs or site code were edited; nothing was committed.
