# Profile overview — `/profile/AlexMilash` (rich header)

Services: `src/app/profile/[nick]/layout.tsx`, `page.tsx`, `ProfileHeaderGate`, `ProfileTabs`,
`ProfileOverview`. Auth-gated: guests are redirected to login.
Captured **2026-11-02 23:04 MSK**, 375 × 812, DPR 2, dark, viewer `e2e_runner`.

Primary target **AlexMilash** (admin) has a custom profile: background image, blue avatar frame,
purple nickname, previous-name badge, role and registration-date chips. The self variant
`/profile/e2e_runner` is captured separately (`site-self*.png`) and differs as documented in §6.

Screenshots:

| File | What |
|---|---|
| `site.png` | AlexMilash, viewport, scrollY = 0 |
| `site-full.png` | AlexMilash full page 750 × 5514 (2756.73 CSS) |
| `site-self.png` | e2e_runner viewport |
| `site-self-full.png` | e2e_runner full page 750 × 3780 (1889.72 CSS) |
| `metrics.json` | AlexMilash computed CSS / rects / text |
| `metrics-self.json` | e2e_runner metrics |

---

## 1. Page and fixed layers

- Body: `#121212`, 32 px grid, Monocraft 16/24, `#f4f4f4`.
- Sticky site header: **375 × 80** at y 0, z 50 (grass 10 + bar 70, same as logged-in Home).
- Main: x 0, y **80**, **375 × 2676.73**; padding `32px 16px 112px`, flex column, gap **20**.
  The `112px` bottom padding clears the fixed tab bar.
- Fixed bottom tab bar: x 0, y **756.41**, **375 × 55.59**, z 40, background `#1b1b1b`,
  border-top 2 px `#000`, `box-shadow: 0 -2px 0 rgba(0,0,0,.4)`, safe-area bottom padding.
  It overlays the scrolling content.
- Desktop profile tabs are present in the DOM but `display:none` below 640; only the bottom
  bar is visible at 375.
- Page scroll: **2756.73** (AlexMilash), **1889.72** (self).

## 2. Profile header card — AlexMilash

| Block | x | y | w | h |
|---|---|---|---|---|
| Wrapper | 16 | **112** | 343 | **327.17** |
| Card `mc-panel` | 16 | 112 | 343 | 327.17 |
| Banner | 18 | **114** | 339 | **184** |
| Body (px-4 pb-5) | 18 | **298** | 339 | 139.17 |
| Inner flex (gap 16) | 34 | 298 | 307 | 119.17 |
| Avatar wrap (`-mt-12`) | 34 | **250** | 307 | 96 |
| Avatar square | 34 | 250 | **96** | **96** |
| Name row | 34 | 362 | 307 | 28 |
| Role chip | 34 | **394** | 113.19 | 23.17 |
| Date chip | 155.19 | 394 | 106.03 | 23.17 |

- Card: `#2b2b2b`, 2 px black border, inset highlight/shadow, 4 px offset shadow, radius 0,
  overflow hidden.
- Banner: 339 × 184 (11.5rem), border-bottom 2 px `#000`, **custom background image**
  `url("/uploads/profile-bg/profile-bg-1-1793490154406.webp")`, `background-size: cover`,
  `background-position: center`. The image is user data; the default is the `mc-hero-bg` night
  scene. Do not ship the captured image as a built-in asset.
- Body: padding `0 16px 20px` (no top padding); inner flex column gap **16**.
- Avatar wrap: `margin-top: -48px`, full content width 307, height 96; the visible square is
  96 × 96 at x 34, y **250** (overlaps the banner bottom by 48).
  - 2 px black border, background `#121212`, overflow hidden.
  - Frame: `box-shadow: 0 0 0 4px #4a90e2, 4px 4px 0 rgba(0,0,0,.55)` (blue/алмазная frame).
- Skin head: `HeadViewer` canvas **92 × 92** at (36, 252), inside the 2 px border. The head is an
  interactive 3D/2D skin viewer on the site; a static 8×8 face + hat crop is acceptable for the
  Android list/header if it matches the crop rules in the brief.
- Name row: y 362, height 28, flex align centre, gap 8.
  - H1 `AlexMilash`: x 34, y **364.59**, **169.61 × 22.8**, font
    **24 px / 22.8 px, 700, letter-spacing 0.96 px, uppercase**, colour **`#a855f7`**
    (custom nickname colour), text-shadow `3px 3px 0 rgba(0,0,0,.55)`.
  - Previous-names badge: **28 × 28** at x **211.61**, y 362. Button with a 16 px “ID-card”
    icon, colour `#a0a0a0`, transparent 2 px border, `aria-label="Старые никнеймы"`.
    Tapping/hover opens an absolute tooltip “Ранее известен как …” (not captured; hidden until
    interaction). If there are no previous names the badge is not rendered.
- Chips: y 394, height 23.17. Both use `mc-chip` (`#3a3a3a`, 2 px black border, padding
  `2.4px 8px`, font **9.6 px / 14.4 px, 400, letter-spacing 0.768 px, uppercase**, inset
  `-1px -1px rgba(0,0,0,.4)`), radius 0.
  - Role `АДМИНИСТРАТОР`: x 34, **113.19 × 23.17**, colour `#7dbb52`.
  - Date `С 22.09.2026`: x 155.19, **106.03 × 23.17**, colour `#c4c4c4`.
    Source `с {date}`; the date is `toLocaleDateString("ru-RU")`.
- No social chips are present for AlexMilash. If the profile has socials, they appear in a
  `mt-3` chip row below the role/date chips and increase the card height.
- Card bottom: **439.17**; the content grid starts at **459.17** (20 px gap).

### 2.1 Header visibility rules

- Mobile (<1024): the profile card is shown **only on Overview and Wall** (`ProfileHeaderGate`).
  On Audio and Photos it is `display:none` and the content starts at y 112 (see those specs).
- Desktop: the card is always shown; desktop tabs (`mc-panel-flat`) replace the bottom bar.

## 3. Bottom tab bar

- x 0, y **756.41**, **375 × 55.59**; inner 375 × 53.59 at y 758.41,
  padding `6px 6px 4px`, flex gap **2**.
- Each tab is a link, **71 × 43.59** for a non-own profile (5 tabs). Padding `4px 2px`,
  gap 2, border 2 px, flex column centred.
  - Icon **17.59 × 17.59**, label **8 px / 12 px, 700, uppercase, letter-spacing 0.32 px**.
  - Active: background `#5d9c3c`, text `#0f1a08`, border `#000`.
  - Inactive: transparent background, text `#a0a0a0`, border transparent.
- Positions for a public profile: x **6, 79, 152, 225, 298** (all y 764.41).
  Labels `ОБЗОР`, `СТЕНА`, `АУДИО`, `ФОТО`, `ДРУЗЬЯ`.
- Own profile adds a 6th item, a **settings gear** at x **325**, width **44**,
  height 43.59, `href="/profile/<nick>?edit=1"`, `aria-label="Настроить блоки"`; the five tabs
  shrink to **61.8** wide at x 6, 69.8, 133.61, 197.41, 261.2.
- The bar is fixed and always visible; content scrolls behind it.

## 4. Content blocks (AlexMilash)

The overview grid is **343 wide, x 16, y 459.17**, 1 column, gap **16**. Every block is a
`mc-panel` with an `mc-head` (height **40.38**, padding `9.6px 14.4px`, 12.8/19.2 700,
letter-spacing 1.28, uppercase) and a body with padding **12**. Each head has a right-side
normal-case link in **9.28 px / 13.92 px**, `#a0a0a0` (`→` suffix).

| # | Title | y | h | Body h | Body content (captured) |
|---|---|---|---|---|---|
| 1 | `ФОРМА ИГРОКА` | 459.17 | 344.88 | 300.5 | Radar SVG 315 × 276.5; labels Смерти/Мобы/PvP/Блоки/Ходьба/Урон−/Прыжки/Время |
| 2 | `ДОСТИЖЕНИЯ` | 820.05 | 374.5 | 330.13 | 6 achievement rows, 315 wide, gap 1 px; row `flex gap-2` with 28 × 28 icon, title 12/16 600, description 9.92/13.64 muted |
| 3 | `АУДИО` | 1210.55 | 336.38 | 292 | 5 track rows; cover 44 × 44, title 14/20, artist 12/16 muted; action `Все (7) →` |
| 4 | `СТАТИСТИКА` | 1562.92 | 346.31 | 301.94 | 8 stat cells in 2 columns, gap 8; cell 153.5 × 58.19, `mc-inset`, label 8.8/13.19 uppercase, value 20/25 mono; footer `обновлено …` 8.8/13.19 |
| 5 | `ФОТО` | 1925.23 | 112.38 | 68 | `Фото пока нет.` (14/20 muted) |
| 6 | `ТОПЫ СЕРВЕРА` | 2053.61 | 306.38 | 262 | 8 ranked rows `#1…#3` with medal colours #f2c94c/#c9c9c9/#c98b4b |
| 7 | `СЕЗОН` | 2375.98 | 144.38 | 100 | season number 24/32 mono green, name 14/20 600, button `ОТКРЫТЬ СЕЗОН` 141.38 × 32 |
| 8 | `ДРУЗЬЯ` | 2536.36 | 108.38 | 64 | 1 friend `testik123`, 36 × 36 head + 12/16 name in a 3-column grid |

Block grid bottom: **2644.73**; main ends at 2644.73 + 112 bottom padding = 2756.73.

Inside each head the right link x positions vary with label width (e.g. `Сравнить →` starts at
280.73; `Все (7) →` is right-aligned at 314.77 for the sidebar variants). Use flex + `ml-auto`.

### 4.1 Customisation caveat

The block order, visibility and widths are **per-user** (`profileLayout`). The captured order is
AlexMilash’s saved layout, not a global constant. The Android implementation should use the
layout from the API; when it is absent, use the captured default order. Blocks are one column at
375 (all `lg:*` spans collapse). Hidden blocks do not reserve space.

## 5. Exact visible text — header

```
АЛОПЕЦИЯКРАФТ
ALEXMILASH
АДМИНИСТРАТОР
С 22.09.2026
```

Rendered uppercase by CSS except the date chip (`С` + date is already uppercase due chip).
The previous-names badge has no visible text until expanded.
Block titles are listed in §4; their contents are dynamic (see §7).

## 6. Self variant — `/profile/e2e_runner`

Screenshots `site-self.png`, `site-self-full.png`; metrics `metrics-self.json`.

| Element | Self value |
|---|---|
| Profile card | 343 × **369.97** at (16, 112) |
| Banner | 339 × 184, default `mc-hero-bg` (no custom image) |
| Body | 339 × **181.97**; inner 307 × **161.97** |
| Avatar | 96 × 96 at (34, 250), **“Нет скина”** tile: bg `#1b1b1b`, 10.4/15.6 `#a0a0a0`, centred, 2 px border, only `3px 3px 0 rgba(0,0,0,.55)` shadow (no frame ring) |
| H1 | `E2E_RUNNER`, y 362, **169.61 × 22.8**, 24/22.8 700, colour `#f4f4f4` (default) |
| Badge | **absent** (no previous names) |
| Role chip | `ИГРОК`, x 34, **55.84 × 23.17**, green |
| Date chip | `С 02.11.2026`, x 97.84, **106.03 × 23.17**, secondary |
| Edit button | **195.91 × 32** at (34, **427.97**), `mc-btn mc-btn-primary`, padding `6px 15.2px`, gap 8, font **12 px / 16 px, 600, letter-spacing 0.72 px, uppercase**, pencil icon 14 × 14, text `ИЗМЕНИТЬ ПРОФИЛЬ`, `href="/profile/settings"` |
| Card bottom | 481.97 |
| Content grid start | **501.97** (20 gap) |
| Page height | **1889.72** |
| Bottom bar | 6 items; five tabs 61.8 wide + gear 44 at x 325 |

The edit button replaces any friend actions. There are no friend/request buttons on the site
for either profile; the only header action is the self edit link.

## 7. Dynamic values

- nickname, role, registration date, custom nick colour, banner image/preset, avatar frame,
  previous names;
- stats, ranks, achievements, audio preview, photo count, friend preview, season;
- profile block layout/order/visibility/widths (per-user);
- BLD in the site header (hidden at 375 in the header, visible in the drawer);
- whether “Изменить профиль” and the gear tab are present (own profile only).

Static: card/banner/avatar geometry, all chip/heading styles, bottom-bar geometry, block
panel/head/body metrics, labels.

## 8. Fixed / safe area / interaction

- Site header sticky top 0, z 50; bottom bar fixed z 40, 55.59 high. Main has 112 px bottom
  padding so the last block can clear the bar.
- Profile card scrolls with content (not sticky). The avatar overlaps the banner by 48 px.
- On Android: add status-bar inset above the sticky header and navigation-bar inset below the
  fixed tab bar; the 55.59 bar height excludes system insets. Keep the 112 px bottom scroll
  padding plus the navigation inset.
- Tabs navigate; active tab has `aria-current="page"` on the site. The gear opens the block
  editor (`?edit=1`), which is a separate screen not covered here.
- Profile is auth-gated; unauthenticated users must be sent to Login with a callback to the
  profile route (per brief).

## 9. Known data limitations

- The custom banner is a user-uploaded image; it is not a design asset and must not be committed.
- The previous-names tooltip was not expanded (non-essential; hidden state documented).
- No social links exist for AlexMilash, so the social chip layout is documented from source but
  not captured.
- The captured block layout is AlexMilash’s personal layout; the API may return a different
  order for other users.
