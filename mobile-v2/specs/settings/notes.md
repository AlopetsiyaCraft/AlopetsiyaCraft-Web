# Profile settings — app vs site

Reference: `spec.md`, `site.png`, `site-full.png`, `site-layout.png`, `site-layout-full.png`.
App: debug APK, emulator 750 × 1624 px @ 320 dpi (375 × 812 dp), logged in as
`e2e_runner` against `http://10.0.2.2:3001`.

Settings is a standalone page: site header, **no profile banner and no bottom tab bar**.
It is long (3751.25 CSS px), so the evidence is split into section captures and section
comparisons. `/profile/settings/layout` has its own capture pair.

## Evidence

| File | What |
|---|---|
| `app.png` | Settings top: back link, title, nickname card, appearance top. |
| `app-appearance.png` | Appearance card: intro and empty 300 × 400 skin viewer. |
| `app-appearance-bottom.png` | Model inset, PNG dropzone, downloads help inset. |
| `app-customization.png` | Customization top: nick colours, background presets. |
| `app-customization-mid.png` | Custom background, frame, socials. |
| `app-customization-low.png` | Socials end, featured achievements, empty state and idle save. |
| `app-customization-dirty.png` | Dirty state: auto-sized **239.47 × 40** save button with full `СОХРАНИТЬ ОФОРМЛЕНИЕ`. |
| `app-blocks.png` | Profile blocks card + Discord card top. |
| `app-discord.png` | Full Discord card and OAuth button. |
| `app-layout.png` | Layout page top and first three rows. |
| `app-layout-bottom.png` | Layout rows 5–8, save/reset, hint. |
| `compare.png` | Top, **1504 × 1489** true 1:1 (app status 87 px/gesture 48 px removed). |
| `compare-appearance.png` | Section crop, site-full vs app, 1504 × 1000. |
| `compare-customization.png` | Section crop, site-full vs app, 1504 × 1200. |
| `compare-blocks.png` | Section crop, site-full vs app, 1504 × 900. |
| `compare-discord.png` | Section crop, site-full vs app, 1504 × 650. |
| `compare-layout.png` | Layout top, **1504 × 1489**. |
| `compare-layout-bottom.png` | Layout bottom, 1504 × 1000. |

All comparisons are direct 1:1 crops, no resizing. Section comparisons start at the same card
border in both halves; they omit the repeated sticky header by cropping from the section top.

## Geometry and layout

- Shared `SiteHeader`: 80 dp. Settings root gets 48 dp top/bottom padding, 16 dp sides.
- Back link at content y **131**, title at **176**, first card at **230.8**. App measurement
  after the final spacing pass: nickname card top border at content **230.0**.
- Nickname card **343 × 219.22**; input **163.23 × 42.84** at x42; button **115.77 × 40** at
  x217.23; 48 dp hint; credits red, shop link green/underlined.
- Appearance card **343 × 1108.38**: intro 291 × 80, viewer **300 × 400 at x42** (right edge
  342, the deliberate 9 dp overflow from the 291 dp body; placeholder centre **192**), model
  inset 291 × 196 with 125.94/121.06 × 60 buttons, dropzone 291 × 144, help inset 291 × 100.
- Customization card **343 × 1540.11**: 184 dp colour section, 379.77 dp background section,
  100 dp frame section, 455.97 dp socials, 168 dp featured section, 40 dp save; 24 dp section
  gaps and 24 dp body padding. Save button is **168.27 × 40** while idle
  (`НЕТ ИЗМЕНЕНИЙ`) and auto-sizes to **239.47 × 40** when dirty; both labels fit on one line.
- Blocks card **343 × 220.38**; link **158.81 × 32**. Discord card **343 × 288.38**; text
  291 × 140; button **235.33 × 40** with Discord icon.
- Layout page: list starts at y **306.8**, 8 rows with heights
  **143.39 / 114.61 / 129 / 114.61 / 114.61 / 100.22 ×3** and 8 dp gaps; actions
  **193.69 / 97.77 × 32** at y1291.67; final hint 343 × 48. The app uses fixed row heights and
  the same narrow 48.34 dp title/hint column, including the web's real overflow/clipping
  behaviour instead of silently repairing it.

## Actions verified

- **Nickname:** input enforces 3–16 characters and `[A-Za-z0-9_]`; the submit button is disabled
  when unchanged/invalid/no credit. `nameChangeCredits` comes from `/api/mobile/me` (0); the
  hint shows the red `0` and opens `/shop` externally. Success/reload path is coded, but cannot
  be exercised without a paid name-change credit.
- **Skin:** selected a temporary 64×64 PNG through the system picker; previewed it, uploaded via
  `/api/user/skin`, saw `Скин обновлён!`, then used the delete confirmation and
  `/api/user/skin` DELETE. Skin URL is back to null.
- **Cape:** selected a temporary 64×32 PNG, uploaded via `/api/user/cape`, saw
  `Плащ обновлён!`, then deleted it. Cape URL is back to null.
- **Model:** switched wide → slim via `/api/user/skin-model`; saw the success message; switched
  back to wide. DB is `wide`.
- **Customization:** the idle button was **168.27 × 40** (`НЕТ ИЗМЕНЕНИЙ`); after changing the
  colour the button auto-sized to **239.47 × 40** and showed the full
  `СОХРАНИТЬ ОФОРМЛЕНИЕ` label. Changed nick colour to green and background to grass, saved via
  `/api/user/profile`, saw `Профиль сохранён`; then set default colour/background and saved
  again. DB is back to `profile_bg=null`, `nick_color=null`, `profile_frame=null`, empty socials
  and featured list. The Save button state changed from `НЕТ ИЗМЕНЕНИЙ` to
  `СОХРАНИТЬ ОФОРМЛЕНИЕ` while dirty.
- **Layout:** toggled visibility, moved a block, saved via `/api/profile/layout`, and later
  changed the width to `third` and saved. Pressed `СБРОСИТЬ`, saved again; DB layout is back to
  the default order/width/visibility.
- **Discord:** account is unlinked. Tapping `ПРИВЯЗАТЬ DISCORD` launches the external browser at
  `/api/discord/oauth2` (Chrome opened on the emulator). No in-app link is fabricated.
- **Background unlock:** `profileBgUnlocked=false`; the custom background card shows the 100 BLD
  purchase copy and `КУПИТЬ В МАГАЗИНЕ`, no hidden uploader. Corresponding upload/remove code is
  present for an unlocked account but was not exercised.
- Avatar frame state: only `Без рамки` is unlocked; the app renders only the available frames
  and the site hint/link, rather than showing fake locked chips.

## Data access / limitations

- Settings data now comes from `/api/mobile/me`: `nameChangeCredits`, `profileBgUnlocked`,
  `unlockedFrames`, `discordId`, `discordOauthConfigured`, `achievements`, `skinModel`,
  `capeUrl`, plus the existing socials/nick/frame/bg fields. No HTML is fetched or scraped.
  Featured achievement IDs are the only extra read and come from the mobile profile API.
  Editable actions use the real `/api/user/*` and `/api/profile/layout` endpoints. No backend
  file was changed.
- The site's 3D `SkinViewer` is replaced by a 2D PNG preview in the same 300 × 400 inset. The
  empty state (the captured reference) is exact; the populated preview is an acknowledged
  platform simplification.
- Name-change success requires a paid credit; custom background upload requires the 100 BLD
  unlock. Both remain blocked by the demo account (0 credits, locked background). No BLD/chips
  were changed.
- Discord OAuth completes on the website, not in the app; when returning, the settings data is
  re-read on a fresh page entry. No native callback is claimed.
- The temporary skin/cape files and history rows were removed; name, balance, layout and
  customization are back at the baseline. Emulator was restored to 1080×2400 / density 420.
