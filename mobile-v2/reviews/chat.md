# Chat review

**Verdict: match**

Fresh install of `mobile-v2/app/build/outputs/apk/debug/app-debug.apk` (built 2026-11-03
18:16), 375×812 dp, dark; logged in as `e2e_runner` and guest.

The composer hint, season-chat empty state, season-chat order/typography and live path now
match. Only a content-specific long-URL wrapping difference remains; it does not alter the
required row typography, padding or scroll contract.

## Evidence

- Site: `specs/chat/site.png`, `site-guest.png`, `site-season-chat.png`; live season-4
  capture `reviews/evidence/site-season4-chat-375.png`.
- App: `reviews/evidence/chat-logged-375.png`, `chat-guest-375.png`,
  `chat-keyboard-375.png`, `chat-live-send-375.png`, `chat-live-sse-375.png`,
  `seasons-chat-empty-375.png`, `seasons-chat-filled-375.png`,
  `seasons-chat-filled-scrolled-375.png`.
- 1:1 comparisons: `chat-compare-logged-375.png`, `chat-compare-guest-375.png`,
  `seasons-compare-chat-empty-375.png`, `seasons-compare-chat-filled-375.png` —
  **1504×1489**; app crop removes only the 87 px status/inset and 48 px gesture area, site
  cropped to 1489 px from the top. No resizing.
- Site season-4 metrics: panel **343×644.375** at y **382.531**, head **339×40.375**, body
  **339×600**, body padding **16**, rows **14 px**, time **12 px**, gap **8**.

## Home docked — logged in — pass

- Panel top content ~**95.4** vs site **96.17**; head **44.5** vs **44.36**; body **320**;
  composer **70**. Input **178.5×44**; send **128.56×44**; LIVE.
- Placeholder now renders **`Написать сообщ`** on one line and clips at the input edge,
  matching the site. The full `Написать сообщение…` remains in semantics.
- Message rows: **30 dp** heads, green/purple/gold nick colours, SYSTEM gold rows,
  10/15 timestamps, 14/19.25 bubbles and the site’s 55.25 dp system rhythm.
- Auto-follow starts at the newest row; scrolling up disables it until the reader returns
  near the bottom. Keyboard-safe: with the IME open the composer stays above the keyboard
  and both input and send remain tappable.
- URL message text wraps at different characters than the site in one long-URL row (site
  clips at the right edge). This pre-existing content-wrap difference is accepted; no
  geometry or interaction change.

## Guest docked — pass

- Head **44.5** vs **44.36**, body **320**, composer **66**; panel top **96** vs **96.17**.
- Two-line CTA with green links; no input or send button.
- No reply/quote UI and no floating chat window at 375.

## Live path — pass

- App send `e2e_fix_1815` inserted exactly one row (id **600**), cleared the composer and
  appeared once at the bottom above the composer.
- SSE injection `e2e_fix_sse_1815` returned id **601** and appeared in the open panel within
  **4 s**, once, without reload.
- After the 15 s polling interval and a further wait, each message was still present exactly
  once; no duplicate rows/rendered messages.
- Auto-scroll followed both the local send and the SSE message. Keyboard screenshot confirms
  the composer remains above the IME.
- Both `e2e_*` rows were deleted; baseline is **567** rows, max id **593**, **0** test rows.
- No WebView/`android.webkit` source usage.

## Season chat — empty — pass

- Panel **343×294** at content y **383** (site 382.53); head is absent as on site.
- Icon line box **60**; title `ПОКА НЕТ СООБЩЕНИЙ` wraps to **two lines**, block width
  **243 dp**, style **20/19 + 0.8 sp letter spacing + 3 dp shadow**; title top **509** vs
  site **508.53**.
- Description is **16/24**, 3 lines; description top **556** vs site **554.53** (+1.47 dp
  line-box residual only).
- Panel bottom **677** vs **676.53**; no copy or structural mismatch.

## Season chat — populated — pass

- `GET /api/chat?seasonId=4&limit=100` returns ascending; the app reverses it for display.
  First visible row is now `12:00 AlexMilash test`, matching the site’s newest-first page.
- Rows: time **12/16**, nickname/message **14/20**, body padding **16**, gap **8**, body
  **600 dp**. Head **40.5** vs site **40.375**; body top **847** vs **846**.
- 600 dp internal scroll verified: swiping inside the body moves from `12:00…` to
  `19:41…`/older rows while the page chrome stays put.
- Read-only: no composer/reply UI.
- Long URLs wrap onto extra lines in the app (`04:37` and `04:36`), while the site clips
  those spans at the panel edge; consequently the rows below start lower. This is a
  content-specific divergence, accepted because it preserves the full message and all
  required row metrics match.

## Keep

- Home head **44.36**, body **320**, logged composer **70**, guest composer **66**, send
  **128.56×44**, input **178.44×44**.
- Guest CTA, LIVE, 30 dp heads, nick colours, system rows, timestamps.
- SSE + polling merge/dedupe, auto-scroll, keyboard-safe composer, no reply UI, no floating
  chat at 375, no WebView and safe-area placement.

## PASS criteria

1. Placeholder shows the character-clipped single-line hint — verified.
2. Season-chat empty panel is **294 dp**, icon **60**, title two **243 dp** lines, description
   **16/24** — verified (description +1.47 dp line-box only).
3. Season-chat populated is newest-first, 14/12 sp, 16 dp padding, 40.375 head, 600 dp
   internal scroll — verified.
4. Send/SSE produce one row each, no duplicate after the 15 s poll, auto-scroll and
   keyboard-safe composer — verified.

No app/spec/site code was edited; no commit.
