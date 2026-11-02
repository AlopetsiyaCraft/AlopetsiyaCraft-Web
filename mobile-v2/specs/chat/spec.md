# Chat — Home docked chat + `/seasons/1/chat`

Source: `src/components/LiveChat.tsx`, `DockedChat.tsx`, `FloatingChat.tsx`,
`src/app/seasons/[number]/chat/page.tsx`.
Captured **2026-11-02 23:41 MSK**, 375 × 812, DPR 2, dark; logged-in and guest.

Screenshots:

| File | What |
|---|---|
| `site.png` | Home docked chat, logged in, scrolled to the chat panel |
| `site-guest.png` | Home docked chat, guest (login CTA) |
| `metrics.json` | logged-in metrics |
| `metrics-guest.json` | guest metrics |
| `site-season-chat.png` / `site-season-chat-full.png` | `/seasons/1/chat` empty state (812 CSS) |
| `metrics-season-chat.json` | season-chat metrics |

**At 375 px there is no floating chat window.** `FloatingChat` explicitly returns `null` when
`useIsMobile()` is true (≤639 px); the mobile site always renders the chat **docked inside the
Home feed**. The floating draggable window only exists on ≥640 px and is not part of the phone
reference. The `chat-wrap` capture is that docked panel.

---

## 1. Home docked chat — logged in

The Home page is scrolled to the chat; document y positions are given, plus the visible
viewport position at scrollY 1561 (header stays sticky).

| Block | document x | document y | w | h | viewport y |
|---|---|---|---|---|---|
| Chat wrapper | 16 | **1657.17** | 343 | 438.36 | 96.17 |
| Chat panel | 16 | 1657.17 | 343 | 438.36 | 96.17 |
| Head | 18 | 1659.17 | 339 | 44.36 | 98.17 |
| Body | 18 | 1703.53 | 339 | **320** | 142.53 |
| Composer | 18 | 2023.53 | 339 | **70** | 462.53 |
| Send/button | 216.44 | 2037.53 | 128.56 | 44 | 476.53 |

- Panel `mc-panel`, `#2b2b2b`, 2 px black border, inset highlight/shadow, 4 px offset.
- Head: `mc-head` bg `#363636`, bottom border 2 px, padding 9.6/14.4; title `ЧАТ СЕРВЕРА`
  12.8/19.2 700 uppercase letter-spacing 1.28; chip `LIVE` 60.69 × 23.17 at x 281.92,
  y 1668.77 (9.6/14.4, green `#7dbb52`, 6 × 6 pulsing square).
- Body: 339 × 320, padding **12**, overflow-y auto, custom scrollbar hidden by the harness.
  Content scroll height **3606** (many messages); the site auto-scrolls to the newest message,
  so the visible rows are the tail of the conversation. Last visible row `ALEXMILASH 12:00
  test` at document y 1955.78. Message rows are 315 wide, **55.25** high in the captured SYSTEM rows, flex gap 10.
  - 30 × 30 avatar (2 px black border, skin face), author 12/16 700 uppercase (SYSTEM gold
    `#f2c94c`, players green/muted), time 10/15 mono muted, bubble 14/19.25 with 2 px border
    and colored translucent background.
- Composer: 339 × 70, padding 12, bg `#363636`, border-top 2 px black.
  - Input **178.44 × 44** at x 30, y 2037.53, `mc-input`, font 16/24, padding 8/11.2,
    placeholder `Написать сообщение…`.
  - `ОТПРАВИТЬ` **128.56 × 44** at x 216.44, `mc-btn-primary`, padding 8/15.2,
    14.4/15.84 600, uppercase, 3 px offset shadow.
- The chat is in normal flow (docked), not fixed. Home’s sticky header remains above it.
- No reply/quote control exists in `LiveChat`; the only input is the composer. See §5.

## 2. Guest docked chat

- Same position in the feed, but the guest header is **72** high (page height 3207).
  At scrollY 1553: chat wrapper document y **1649.17**, 343 × **434.36**; head 44.36;
  body 320; composer **66** (4 px shorter).
- Composer is replaced by a 2-line CTA (padding 12, bg `#363636`, border-top 2):
  `Чтобы писать сообщения, войдите или зарегистрируйтесь`
  (14/20 `#c4c4c4`), with links `войдите` (x 254.02, 65.34 × 19) and
  `зарегистрируйтесь` in `#7dbb52`, 600.
- Messages are still visible; the LIVE chip/head are identical.
- No composer input/send button for a guest.

## 3. Season chat — `/seasons/1/chat` (empty)

- Sticky header 80; main y 80, **660.53** tall; page 812 (min-height).
- Season header y 112, **343 × 96** (eyebrow `Сезон 1` 14/20 green; H1
  `АлопецияКрафт Сезон 1` 30/36, two lines).
- Season tabs y **240**, **343 × 86.53** (2 rows; `ЧАТ` active at x 264.45, y 248,
  **61.81 × 33.27**). Tab positions identical to `seasons/spec.md` §2.
- Empty content: x 16, y **350.53**, **343 × 358** (`py-8`); panel x 16, y **382.53**,
  **343 × 294**, `mc-panel`, padding **48**, centred.
  - `💬` 60 px icon at y 432.53;
  - `ПОКА НЕТ СООБЩЕНИЙ` 20/19 700 uppercase at y 508.53;
  - `Сообщения из чата Minecraft будут отображаться здесь.` 16/24 secondary at y 554.53.
- No message list/composer on this page: it is a read-only season chat log, empty here.
  No bottom navigation.

## 4. Exact visible text

Logged-in Home chat:
```
ЧАТ СЕРВЕРА
LIVE
SYSTEM
18:19
AlexMilash зашёл на сервер
…
ALEXMILASH
12:00
test
ОТПРАВИТЬ
```

Guest composer:
```
Чтобы писать сообщения, войдите или зарегистрируйтесь
```

Season chat:
```
Сезон 1
АлопецияКрафт Сезон 1
ИТОГИ КАРТА ФОТО ЧАТ СБОРКА
💬
ПОКА НЕТ СООБЩЕНИЙ
Сообщения из чата Minecraft будут отображаться здесь.
```

Message content is dynamic; the site header uses `АЛОПЕЦИЯКРАФТ`.

## 5. Missing UI / data limitations

- **Floating chat is unreachable at 375**: the component returns `null` on phones. The
  docked panel is the correct mobile reference. Do not render both.
- **No reply/quote state exists** in `LiveChat` — there is no reply button, reply banner or
  parent message UI. The task’s “reply state” cannot be captured; the composer is the only
  interaction. Do not invent a reply feature for parity.
- Home chat messages are live/SSE-driven; the capture shows a moving tail. The season chat
  page has no messages for season 1. No message was sent by the harness.
- The Home chat appears far below the fold; `site.png` is scrolled to the panel (document
  positions above). The full Home page is in `home/site-full.png`.

## 6. Dynamic values

- every message/author/time, LIVE state, scroll position (auto-scrolled to newest), online
  message stream;
- season chat log (empty here);
- guest/logged header height and composer variant.

Static: panel/head/body/composer metrics, labels, colors, empty season-chat text.

## 7. Fixed / safe area / interaction

- Home header sticky z 50; docked chat is in flow, no fixed chat at 375. Season chat has no
  bottom bar.
- On Android add status-bar inset above the sticky header and navigation-bar inset below
  the docked/season content. The web composer uses standard input; add IME resize handling.
- Enter without Shift sends; Shift+Enter would insert a newline (input is single-line in the
  current UI). Sending is auth-gated.
