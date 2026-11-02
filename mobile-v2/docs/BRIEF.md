# AlopetsiyaCraft Android — working brief for the build team

## Goal

Create a new native Android app in `mobile-v2/` that is a screen-for-screen visual copy of the
mobile website at 375 CSS px. New package: `ru.alopetsiyacraft.app`.

Everything is built from scratch. `mobile/` and `native-android/` are NOT a basis for UI.
Only non-visual contracts (NextAuth cookie login, 8x8 skin head + hat crop, API shapes) may be
consulted there.

## Workspace

- Site repo (this worktree): `/Users/dellrain/.local/share/opencode/worktree/6d9e56/shiny-orchid`
- Branch: `mobile-v2`
- Dev site: `http://127.0.0.1:3001` (already running, demo DB copied from production)
- Production site (do not edit during the build): `/Users/dellrain/AlopetsiyaCraft-Web`, port 3000
- Emulator: `alopetsiya`, app URL default during development: `http://10.0.2.2:3001`
- Final release URL: `http://192.168.0.187:3000` on a phone, `http://10.0.2.2:3000` on emulator
- Test account: `e2e_runner / E2e-runner-pass-1` (login limit 10 attempts / 10 minutes; reuse cookies)

Build:

```bash
cd mobile-v2
printf 'sdk.dir=%s\n' "$HOME/Library/Android/sdk" > local.properties
JAVA_HOME="$HOME/.local/jdk/Contents/Home" ./gradlew assembleDebug
# APK: app/build/outputs/apk/debug/app-debug.apk
```

## Non-negotiable rules

1. No UI code from the old projects and no "inspired by" screens.
2. For each screen: screenshot the website at 375x812, read computed DOM/CSS, rebuild in Compose,
   screenshot the app, compare side by side, fix, and only then move on.
3. Never say a screen is done before the side-by-side comparison passes.
4. Safe area is mandatory. Content must not sit under the status bar, cutout or gesture bar.
5. Menu is a right-side full-height screen with the title "Меню", an X, and a player card
   (head, nickname, BLD). Not a bottom sheet.
6. Login is only opened by a button. The app starts as a guest on Home.
7. Bottom tabs exist only inside the profile (Обзор / Стена / Аудио / Фото / Друзья).
8. App icon is the head of `System`, adaptive, no black bars.
9. Skin heads are an 8x8 face crop plus the 8x8 hat overlay, never clipped by a frame.
10. All actions must work: buying, market lots, likes, comments, replies, audio upload/delete,
    profile editing, friend requests, notifications, chat, wallet exchange.

## Visual source of truth

- `src/app/globals.css`: colors, pixel panels, buttons, inputs, fonts, shadows.
- `src/app/layout.tsx` and `src/app/fonts/`: Monocraft 400/600/700.
- Site routes are listed in `docs/SCREENS.md`.

Design tokens (dark theme):

```
bg #121212, bg-alt #1b1b1b, card #2b2b2b, card-alt #363636
text #f4f4f4, text-secondary #c4c4c4, text-muted #a0a0a0
border #000000, hover #3a3a3a
mc-green #5d9c3c, mc-green-dark #3f6d28, mc-green-light #7dbb52
mc-gold #f2c94c, mc-red #d64545, mc-blue #4a90e2, mc-purple #8b5cf6
```

Everything is square (radius 0), borders are 2px black, panels have inset highlights and a 4px
offset shadow, buttons have a 3px offset shadow. 1 CSS px == 1 dp.

## Division of work

- Backend architect owns `src/app/api/mobile/**`, `src/lib/mobileApi.ts`, contract notes in
  `mobile-v2/docs/api/`.
- Frontend/design-spec engineer owns `mobile-v2/specs/**` and `mobile-v2/tools/**` (reference
  screenshots, computed CSS notes, visual diff scripts).
- Mobile engineer owns `mobile-v2/app/**`, Gradle files, `mobile-v2/docs/ui-notes.md`.
- QA/reviewer owns `mobile-v2/reviews/**`, reads screenshots and rejects mismatches.

Nobody edits another owner's files without leaving a note in `mobile-v2/docs/STATUS.md`.
