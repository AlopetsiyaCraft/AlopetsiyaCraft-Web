# Chat — Android implementation evidence

Captured 2026-11-03 at 375×812 dp (750×1624 px, density 320), dark, logged in / guest,
dev site `http://10.0.2.2:3001`. Reference: `spec.md`, `site*.png`.

## Files

| File | State |
|---|---|
| `app.png` | Home docked chat, logged in, scrolled to the chat panel |
| `app-guest.png` | Home docked chat guest CTA |
| `app-season-chat.png` | `/seasons/1/chat` empty reference state |
| `app-season-chat-filled.png` | `/seasons/4/chat` read-only populated log |
| `compare-chat.png`, `compare-guest.png`, `compare-season-chat.png`, `compare-season-chat-filled.png` | 1:1 site/app comparisons (87 px status + 48 px gesture cropped from app; site 1489 px; no resize) |

## Docked Home chat

- Panel remains in the Home feed, not floating at 375; panel head is **44.36 dp**, body
  **320 dp**, logged-in composer **70 dp**, guest composer **66 dp**. Input height 44,
  send button **128.56×44**.
- Head shows `ЧАТ СЕРВЕРА` + `LIVE` chip; message rows have 30 dp `PlayerHead`, nick color,
  timestamp in `HH:mm`, system rows in gold and the site bubble colors.
- The hint is a non-wrapping, character-clipped single line (`softWrap=false`); at the
  **178.44 dp** input it renders `Написать сообщ`, matching the site's clip.
- Message list is chronological with auto-follow at the bottom; scrolling up disables
  auto-follow until the reader returns near the newest message.
- Guest footer is the two-line `Чтобы писать сообщения, войдите или зарегистрируйтесь` CTA
  with green links.
- No reply/quote UI is rendered, matching the 375 site.

## Live updates / send

- Initial history: `GET /api/chat?limit=50`.
- Live: `GET /api/chat/stream` (OkHttp SSE, read timeout disabled) merged by message id;
  a 15 s polling fallback calls `GET /api/chat` and merges/deduplicates.
- Composer sends `POST /api/chat`; successful send clears the field and refreshes history.
- The final retest sent `e2e_fix_chat` through the app (row 598) and
  `e2e_fix_sse` through `POST /api/chat` (row 599); both appeared once, the SSE message
  without reload. Both rows were deleted afterwards (`message LIKE 'e2e_%'` → 0).
- Keyboard handling uses the Home `imePadding()` and the existing single-line input.

## Season chat

- `/seasons/{number}/chat` calls `GET /api/chat?seasonId=<season.id>&limit=100`; no composer
  or reply UI (read-only log).
- Season 1 has zero messages and renders the exact empty panel: outer **294 dp**,
  **60 dp** icon line box, 20/19 title with **0.8 sp letter-spacing + 3 dp shadow** wrapping
  to two lines, **16 dp** gap, and **16/24** description.
- Season 4 populated log is **newest-first** (`12:00 AlexMilash test` first), head
  **40.375 dp**, body **600 dp**, padding **16 dp**, message/nickname **14 sp**, time **12 sp**,
  8 dp row gaps, internal scrolling, no composer.

## Blockers / limitations

- Home chat is mounted inside the long Home feed; the exact SSE reconnection behavior after
  Android process death is delegated to the retry loop (3 s) plus polling fallback.
- The site has no reply/quote or attachment UI at 375, so none was invented.
- Live message content changes continuously; the logged-in capture is a moving tail.
- BlueMap/chat test fixtures were not left behind; no backend/spec/review files were edited.
