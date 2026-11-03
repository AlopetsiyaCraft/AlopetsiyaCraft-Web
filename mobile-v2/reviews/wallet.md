# Wallet review

**Verdict: match**

Both previous blockers are fixed on the latest APK: the H1 shows **`КОШЕЛЁК`** with the Ё
dots, and focusing the amount field from scrollY=0 auto-scrolls the whole converter above
the IME. Error and success growth stay visible with the keyboard open. No regression found.

Fresh install of `mobile-v2/app/build/outputs/apk/debug/app-debug.apk` (built 2026-11-03
19:23), 375×812 dp, logged in as `e2e_runner`.

## Evidence

- Site: `specs/wallet/site.png`, `site-full.png`, `metrics.json`
- App: `reviews/evidence/wallet-375.png`, `wallet-history-empty-375.png`,
  `wallet-balances-100-375.png`, `wallet-success-bld-375.png`,
  `wallet-error-bld-375.png`, `wallet-error-chips-375.png`,
  `wallet-guest-375.png`, `wallet-history-page1-375.png`,
  `wallet-history-page2-375.png`, `wallet-history-page3-375.png`
- Dynamic states: `wallet-preview-bld-375.png`, `wallet-preview-chips-375.png`,
  `wallet-preview-chips-min-375.png`, `wallet-balances-after-bld-375.png`
- IME: `wallet-ime-375.png` (focus from scrollY=0), `wallet-ime-error-375.png`,
  `wallet-ime-success-375.png` (panel growth with keyboard open)
- 1:1 idle comparison: `wallet-compare-375.png` — **1504×1489**, app status bar (87 px) and
  gesture area (48 px) removed, site cropped to 1489 px. No resizing.
- 1:1 title comparison (native px, content aligned): `wallet-title-compare-375.png` — app
  top, site bottom.
- Entry points: `wallet-drawer-375.png`, `wallet-from-shop-375.png`

## H1 fix verified

- Visible text is **`КОШЕЛЁК`** at both the logged-in and guest screens; the Ё diaeresis is
  present.
- H1 text bounds are unchanged: content x16, **y112–140.5**, 28.5 dp high; subtitle
  **y144.5–184.5**, 40 dp. The body block still starts at **y204.5**, so no downstream
  layout moved.
- In the 1:1 crop the cap height aligns exactly (content y114.5) and the dot ink is within
  ~1 physical px (0.5 dp) of the site; this is font rasterisation, not a layout shift.
- The guest screen uses the same title block and inherits the fix.

## IME fix verified

Reproduced from a cold start at scrollY=0, tapping the amount field, no manual swipe:

| Measurement | Value (full-screen dp) |
|---|---|
| Keyboard top | **y557** (raw 1114 px) |
| Converter panel | **y236–521**, height 285 dp (source 284.48) |
| Amount field outline | **y405–453.5** (expected 405–454) |
| `ОБМЕНЯТЬ` outer button | **y463–498.5**, 36 dp high (expected 463–499) |
| Gap, panel bottom → IME | **36 dp** |
| Gap, submit bottom → IME | **58 dp** |
| Automatic scroll offset | **≈348 dp** from scrollY 0 |

- Error growth: with `10` entered, the server error `Недостаточно болдов` is fully visible
  above the keyboard; the panel bottom stays at **521** and the IME at **557**.
- Success growth: `4 BLD → 100 фишек` returns `Обменяно 4 BLD → 100 фишек`; the message is
  fully visible above the keyboard. The panel grows upward to **y204–521** (error grows to
  **y172–521**) and its bottom stays at 521; the expanded message ends at y499, 58 dp above
  the IME.
- Chips preview/error also rechecked with the keyboard open: `Болдов получишь: 3 BLD` and
  `Недостаточно фишек` remain fully visible.

## No regression

- Idle geometry is unchanged: header 80; title at 112; BLD **343×156 at y204.5**; chips
  **343×140 at y376.5**; converter **343×284.5 at y540.5**; history empty
  **343×152.5 at y~845**; converter input **~235×43 at x102**, submit **104.14×36 at x38**,
  disabled opacity 0.55. Panel boundaries measured from the fresh build match pass 1.
- BLD→chips was re-run on this build: 100/100 → `4 BLD` → **96/200**, success and two
  history rows (`+100 фишек` balance 200, `−4 BLD` balance 96). Cards and ledger refresh.
- `0` input keeps the submit disabled; error copy, amount/preview retention and button
  re-enable unchanged.
- History empty and the 44-row pagination fixture were rechecked on this build:
  1–20 / 21–40 / 41–44, disabled ends, 58.5 dp rows. Page 2 still retains the previous
  scroll offset (opens on rows 31–40); this is the same minor quirk noted in pass 1.
- Guest invitation, drawer → wallet and Shop **КАЗИНО-ФИШКИ → В КОШЕЛЁК** both work; no
  bottom tab bar. The guest H1 now also shows Ё.

## Actions and cleanup

- Real API success exercised on this build; error and chips paths exercised without
  changing balances.
- Temporary balances **100/100**, the two ledger rows created by the success (`id 189–190`)
  and the 44-row pagination fixture (`id 191–234`) were removed. Final `e2e_runner` state is
  **0 BLD / 0 chips**, **0 ledger rows**.
- Emulator **5554** restored to **1080×2400 / density 420**; `5556` untouched. No app,
  spec or backend code edited; nothing committed.
