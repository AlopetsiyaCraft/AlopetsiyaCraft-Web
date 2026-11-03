# Mobile API status

Tested against the dev server `http://127.0.0.1:3001` from this worktree
(`mobile-v2` branch) with the `e2e_runner` account and a cookie jar.
All private endpoints were also checked without cookies and returned `401`.
Dates below are ISO 8601 from the actual responses.

## Setup (cookie jar)

```bash
export E2E_NICK=e2e_runner
# export E2E_PASSWORD=... (from the private build brief; never commit it)
curl -s -c /tmp/ac.cookies http://127.0.0.1:3001/api/auth/csrf -o /tmp/ac-csrf.json
CSRF=$(python3 -c 'import json;print(json.load(open("/tmp/ac-csrf.json"))["csrfToken"])')
curl -s -b /tmp/ac.cookies -c /tmp/ac.cookies -X POST \
  http://127.0.0.1:3001/api/auth/callback/credentials \
  -H 'Content-Type: application/x-www-form-urlencoded' \
  --data-urlencode "csrfToken=$CSRF" \
  --data-urlencode "nickname=$E2E_NICK" \
  --data-urlencode "password=$E2E_PASSWORD" \
  --data-urlencode 'callbackUrl=http://127.0.0.1:3001/'
```

## 1. `GET /api/mobile/me`

Status: **works**, extended without removing old fields.

```bash
curl -s -b /tmp/ac.cookies http://127.0.0.1:3001/api/mobile/me | python3 -m json.tool
```

Sample (trimmed, actual `e2e_runner` account):

```json
{
  "nickname": "e2e_runner",
  "skinUrl": null,
  "bld": 0,
  "chips": 0,
  "role": "user",
  "createdAt": "2026-11-02T06:32:21.000Z",
  "nickColor": null,
  "profileBg": "default",
  "profileBgUrl": null,
  "profileFrame": null,
  "socials": {},
  "profileLayout": [
    { "id": "stats", "visible": true, "width": "full" },
    { "id": "radar", "visible": true, "width": "half" }
  ],
  "friends": [],
  "friendRequests": 0,
  "unreadNotifications": 0,
  "inventory": { "main": 0, "armor": 0, "offhand": 0, "enderChest": 0 },
  "wallet": [],
  "notifications": [],
  "counts": { "friends": 0, "photos": 0, "audio": 0 },
  "online": false,
  "skinModel": "wide",
  "capeUrl": null,
  "nameChangeCredits": 0,
  "profileBgUnlocked": false,
  "unlockedFrames": ["none"],
  "discordId": null,
  "discordOauthConfigured": true,
  "achievements": []
}
```

Settings fields on `e2e_runner`: `skinModel: "wide"`, `capeUrl: null`,
`nameChangeCredits: 0`, `profileBgUnlocked: false`, `unlockedFrames: ["none"]`,
`discordId: null`, `discordOauthConfigured: true` (both Discord OAuth env keys are
set in this dev env), `achievements: []`. All existing `/me` fields stayed intact.

Verified separately with temporary fixtures (then removed): unlocked frames
`gold`/`blue` → `unlockedFrames: ["none","gold","blue"]`; achievements returned
newest first, with `minecraft:story/mine_stone` localized to
`Каменный век` / `Добудьте камень новой киркой`, ISO `createdAt`, and unknown
advancement ids falling back to stored title/description. Unlocked frame →
`profileFrame: "gold"`, `nickColor: "#f2c94c"`, `profileBg: "grass"`,
`profileBgUrl` and parsed `socials`/`profileLayout`; friend fixture → `counts.friends: 1`;
`players_online` fixture → `online: true`; wallet/notification fixtures → the old
`wallet`/`notifications` arrays and `unreadNotifications` still map correctly while
the new `counts` are present. Guest: `401 {"error":"Необходима авторизация"}`.
Headers: `cache-control: private, no-store`, `vary: Cookie`.

## 2. `GET /api/mobile/profile/[nick]`

Status: **works**. Requires auth; nickname lookup is case-insensitive; numeric
fallback to user id; unknown → `404`.

```bash
curl -s -b /tmp/ac.cookies http://127.0.0.1:3001/api/mobile/profile/AlexMilash | python3 -m json.tool
curl -s -b /tmp/ac.cookies http://127.0.0.1:3001/api/mobile/profile/e2e_runner | python3 -m json.tool
curl -s -b /tmp/ac.cookies http://127.0.0.1:3001/api/mobile/profile/1 | python3 -m json.tool
curl -s -b /tmp/ac.cookies http://127.0.0.1:3001/api/mobile/profile/e2e_no_such_player_9f3c
```

Sample (`AlexMilash`, trimmed):

```json
{
  "id": 1,
  "nickname": "AlexMilash",
  "skinUrl": "/uploads/skins/skin-1-1791597233825-44756525.png",
  "bld": 8660,
  "chips": 320,
  "role": "admin",
  "createdAt": "2026-09-22T08:16:06.000Z",
  "nickColor": "#a855f7",
  "profileBg": "default",
  "profileBgUrl": "/uploads/profile-bg/profile-bg-1-1793490154406.webp",
  "profileFrame": "blue",
  "socials": {},
  "previousNames": ["testik1234", "AlexMilash1"],
  "online": false,
  "isOwn": false,
  "isFriend": false,
  "isIncomingRequest": false,
  "isOutgoingRequest": false,
  "counts": { "friends": 1, "photos": 0, "audio": 7 },
  "layout": [
    { "id": "radar", "visible": true, "width": "third" },
    { "id": "stats", "visible": true, "width": "half" }
  ],
  "friendsPreview": [
    { "id": 9, "nickname": "testik123", "skinUrl": "/uploads/skins/skin-9-1790093457506-9203cec2.png", "since": "2026-11-01T01:32:51.000Z" }
  ],
  "photosPreview": [],
  "audioPreview": [
    { "id": 38, "title": "Pixel-Peeker-Polka-faster(chosic.com)", "artist": null, "coverUrl": "/api/audio/38/cover", "coverThumbUrl": "/api/audio/38/cover/thumb", "url": "/api/audio/38/file", "createdAt": "2026-10-10T01:57:00.000Z" }
  ],
  "statsUpdatedAt": "2026-10-10T02:06:09.000Z",
  "featuredAchievements": [
    { "id": 241, "title": "Who Needs Rockets?", "description": "Use a Wind Charge to launch yourself upward 8 blocks", "icon": "minecraft:wind_charge", "frame": "task", "createdAt": "2026-10-01T22:13:59.000Z" }
  ],
  "topRanks": [
    { "category": "deaths", "value": 3, "rank": 1 },
    { "category": "play_time", "value": 558601, "rank": 1 },
    { "category": "jumps", "value": 1108, "rank": 3 }
  ]
}
```

Results: `AlexMilash`, `alexmilash`, `ALEXMILASH`, `1` all `200` and the same
profile; self `200` with `isOwn: true`; unknown nickname/numeric →
`404 {"error":"Профиль не найден"}`; guest → `401`.

Overview fields on `AlexMilash`: `friendsPreview` 1 item, `photosPreview` 0,
`audioPreview` 5 items, `featuredAchievements` 6 (latest fallback — saved list is
empty), `topRanks` 8, `statsUpdatedAt` `2026-10-10T02:06:09.000Z` (the exact max
`updated_at` in `player_stats`). `topRanks` matched a direct SQL rank query
(deaths/mob_kills/damage_dealt/play_time rank 1, blocks/walk/damage_taken rank 2,
jumps rank 3).

`e2e_runner` returns all six fields present: `friendsPreview: []`,
`photosPreview: []`, `audioPreview: []`, `featuredAchievements: []`, `topRanks: []`,
`statsUpdatedAt: null`. All emitted dates parsed as valid ISO 8601.

Temporary fixtures (then deleted) verified the non-empty photo preview mapping and
the saved featured order: a photo produced
`{"url":"/uploads/photos/...","thumbUrl":"...","caption":"TEST caption","createdAt":"2026-11-02T06:13:20.000Z"}`,
and `featured_achievements=[second,first]` returned achievements in that exact order.

Friend state was verified with temporary fixtures: pending requester=viewer →
`isOutgoingRequest: true`; requester=target → `isIncomingRequest: true`; accepted →
`isFriend: true`; fixture deleted afterwards.

## 2a. `GET /api/mobile/profile/[nick]/friends`

Status: **works**. Auth required; same nickname/numeric-id lookup and `401`/`404`
rules as the profile endpoint. `incoming`/`outgoing` are populated only for the
viewer's own profile. All arrays are present; order is newest first
(`friends.created_at DESC, id DESC`).

```bash
curl -s -b /tmp/ac.cookies http://127.0.0.1:3001/api/mobile/profile/AlexMilash/friends | python3 -m json.tool
curl -s -b /tmp/ac.cookies http://127.0.0.1:3001/api/mobile/profile/e2e_runner/friends | python3 -m json.tool
curl -s -b /tmp/ac.cookies http://127.0.0.1:3001/api/mobile/profile/1/friends | python3 -m json.tool
```

Sample (`AlexMilash`):

```json
{
  "accepted": [
    {
      "id": 9,
      "nickname": "testik123",
      "skinUrl": "/uploads/skins/skin-9-1790093457506-9203cec2.png",
      "since": "2026-11-01T01:32:51.000Z"
    }
  ],
  "incoming": [],
  "outgoing": [],
  "isOwn": false
}
```

Results:

- `AlexMilash` → **200**, `accepted` 1, `incoming` 0, `outgoing` 0,
  `isOwn: false`.
- `1` and `alexmilash` → same as `AlexMilash` (numeric-id and case-insensitive
  lookup).
- `e2e_runner` → **200**, `accepted: []`, `incoming: []`, `outgoing: []`,
  `isOwn: true`.
- Guest → **401** `{"error":"Необходима авторизация"}`.
- Unknown nickname → **404** `{"error":"Профиль не найден"}`.
- Headers: `cache-control: private, no-store`, `content-type: application/json`.
- Temporary fixtures (then deleted) verified semantics: own profile returned one
  accepted, one incoming and one outgoing entry; a pending relationship on another
  profile still produced empty `incoming`/`outgoing`. All `since` values parsed as
  ISO 8601.

## 3. `GET /api/mobile/stats?sort=play_time`

Status: **works**, public.

```bash
curl -s http://127.0.0.1:3001/api/mobile/stats?sort=play_time | python3 -m json.tool
curl -s http://127.0.0.1:3001/api/mobile/stats?sort=blocks_mined | python3 -m json.tool
curl -s http://127.0.0.1:3001/api/mobile/stats?sort=bogus | python3 -m json.tool
```

Sample (trimmed):

```json
{
  "sort": "play_time",
  "categories": [
    { "key": "deaths", "label": "Смертей", "hint": "…", "format": "raw" },
    { "key": "play_time", "label": "Время в игре", "hint": "…", "format": "playtime" }
  ],
  "rows": [
    {
      "nickname": "AlexMilash",
      "skinUrl": "/uploads/skins/skin-1-1791597233825-44756525.png",
      "values": {
        "deaths": 3, "mob_kills": 31, "player_kills": 0, "blocks_mined": 4,
        "walk_one_cm": 161046, "damage_dealt": 1198, "damage_taken": 345,
        "jumps": 1108, "play_time": 558601
      }
    }
  ],
  "total": 11,
  "viewer": null
}
```

Guest: `200`, `viewer: null`; authenticated: `viewer: "e2e_runner"`; invalid
`sort` falls back to `play_time`; all 9 category keys are present in every row.

## 4. `GET /api/mobile/inventory`

Status: **works**. Empty snapshot and populated snapshot both verified.

```bash
curl -s -b /tmp/ac.cookies http://127.0.0.1:3001/api/mobile/inventory | python3 -m json.tool
```

Sample with a temporary fixture (then removed):

```json
{
  "nickname": "e2e_runner",
  "displayNickname": "E2E_Test",
  "updatedAt": "2026-11-02T06:13:20.000Z",
  "hasSnapshot": true,
  "containers": {
    "main": [
      null,
      { "slot": 1, "key": "minecraft:stone", "name": "Камень", "count": 64,
        "icon": "/api/mc-icon/minecraft/stone?name=Stone", "lore": [] }
    ],
    "armor": [null, null, null, null],
    "offhand": [null],
    "enderChest": [null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null]
  },
  "xpLevel": 12,
  "health": 19,
  "healthMax": 20,
  "food": 17,
  "saturation": 3.5
}
```

Container lengths are always `main 36`, `armor 4`, `offhand 1`, `enderChest 27`;
empty slots are `null`; localized names/icons and enchantment names matched the
`/inventory` page. No snapshot: same shape with `hasSnapshot: false`,
`updatedAt: null`, all-null containers. Guest → `401`.

## 5. `GET /api/mobile/wallet?limit=50&offset=0`

Status: **works**.

```bash
curl -s -b /tmp/ac.cookies 'http://127.0.0.1:3001/api/mobile/wallet?limit=50&offset=0' | python3 -m json.tool
curl -s -b /tmp/ac.cookies 'http://127.0.0.1:3001/api/mobile/wallet?limit=2&offset=1' | python3 -m json.tool
```

Sample (temporary fixture, then removed):

```json
{
  "bld": 0,
  "chips": 0,
  "entries": [
    { "id": 116, "currency": "bld", "amount": -3, "balanceAfter": 7,
      "reason": "TEST mobile wallet purchase", "createdAt": "2026-11-02T06:13:23.000Z" },
    { "id": 115, "currency": "chips", "amount": 5, "balanceAfter": 5,
      "reason": "TEST mobile wallet exchange", "createdAt": "2026-11-02T06:13:22.000Z" }
  ],
  "total": 3
}
```

`limit=2&offset=1` returned exactly the second and third newest entries with
`total: 3`. `limit=999` clamped to 100, `limit=0` fell back to 50, negative offset
became 0. Guest → `401`.

## 6. `GET /api/mobile/notifications?limit=50&offset=0`

Status: **works**. Existing `POST /api/notifications/read` was checked unchanged.

```bash
curl -s -b /tmp/ac.cookies 'http://127.0.0.1:3001/api/mobile/notifications?limit=50&offset=0' | python3 -m json.tool
curl -s -b /tmp/ac.cookies 'http://127.0.0.1:3001/api/mobile/notifications?limit=1&offset=1' | python3 -m json.tool
curl -s -b /tmp/ac.cookies -X POST http://127.0.0.1:3001/api/notifications/read \
  -H 'Content-Type: application/json' -d '{"ids":[82]}'
```

Sample (temporary fixture, then removed):

```json
{
  "unread": 2,
  "items": [
    { "id": 82, "type": "comment", "title": "TEST mobile notif two",
      "body": "body two", "link": "/gallery",
      "createdAt": "2026-11-02T06:13:22.000Z", "readAt": null }
  ],
  "total": 3
}
```

`limit=1&offset=1` returned only the second item. After `POST /api/notifications/read`
with one id, `unread` changed from 2 to 1 and `total` remained 3. Guest → `401`.

## 7. `GET /api/mobile/seasons/[number]`

Status: **works**, public. The existing `/seasons/[number]` sub-pages were
investigated first; screenshots/chat are reused from `/api/photos` and `/api/chat`
instead of being duplicated.

```bash
curl -s http://127.0.0.1:3001/api/mobile/seasons/1 | python3 -m json.tool
curl -s http://127.0.0.1:3001/api/mobile/seasons/99
curl -s http://127.0.0.1:3001/api/mobile/seasons/abc
```

Sample (season 1, trimmed; result rows added temporarily for verification):

```json
{
  "id": 1,
  "number": 1,
  "name": "АлопецияКрафт Сезон 1",
  "description": null,
  "isActive": false,
  "modpackUrl": "https://example.com/test-pack.zip",
  "createdAt": "2026-09-22T08:02:00.000Z",
  "mapUrl": "http://127.0.0.1:8100",
  "results": {
    "events": [
      { "id": 4, "title": "TEST season event start", "description": "desc",
        "startsAt": "2026-11-01T02:26:40.000Z",
        "endsAt": "2026-11-02T06:13:20.000Z", "icon": "🚀" }
    ],
    "rewards": [
      { "id": 5, "place": 1, "title": "TEST season reward first",
        "description": "desc", "rewardBld": 100, "rewardChips": 10 }
    ],
    "winners": [
      { "id": 4, "place": 1, "nickname": "TEST_winner", "note": "note",
        "rewardBld": 100, "rewardChips": 10 }
    ],
    "totalRewardBld": 100,
    "totalRewardChips": 15
  },
  "counts": { "photos": 4, "chatMessages": 0 },
  "resources": {
    "photos": "/api/photos?seasonId=1&limit=24&offset=0",
    "chat": "/api/chat?seasonId=1&limit=50"
  }
}
```

`/api/photos?seasonId=1&limit=3` returned `3` photos and
`/api/chat?seasonId=4&limit=3` returned `3` messages, so the linked resources work.
Seasons `1..4` return `200`; unknown/invalid number returns
`404 {"error":"Сезон не найден"}`.

## Regression checks

```bash
for e in summary gallery market shop; do
  curl -s -o /dev/null -w "$e %{http_code}\n" http://127.0.0.1:3001/api/mobile/$e
done
curl -s -o /dev/null -w 'stats page %{http_code}\n' http://127.0.0.1:3001/stats
curl -s -b /tmp/ac.cookies -o /dev/null -w 'inventory page %{http_code}\n' http://127.0.0.1:3001/inventory
curl -s -b /tmp/ac.cookies -o /dev/null -w 'profile page %{http_code}\n' http://127.0.0.1:3001/profile/AlexMilash
```

Results: existing mobile endpoints `200`; `/stats` `200`; `/inventory` `200`;
`/profile/AlexMilash` `200`. `npm run typecheck` passes. `npm run lint` has only
pre-existing errors in `scripts/patch-skinview3d.js`; no findings in changed files.

## Notes / blockers

- No schema changes were needed.
- `profileBgUrl` returns the stored `/uploads/...` path as-is; the mobile client
  prefixes the site origin like it does for `skinUrl`.
- `mapUrl` uses `BLUEMAP_URL` (default `http://127.0.0.1:8100`). On an emulator or
  phone that address is not reachable as-is; the client must swap in the site host.
- Temporary DB fixtures used for non-empty wallet/notification/inventory/friend/
  season checks were deleted after testing.
- Existing site endpoint reuse: season screenshots → `GET /api/photos?seasonId=`;
  season chat → `GET /api/chat?seasonId=`; no duplicate endpoints were added.
