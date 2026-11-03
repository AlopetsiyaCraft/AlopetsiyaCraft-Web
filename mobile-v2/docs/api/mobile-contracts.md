# Mobile API contracts

These are the shapes the Android app codes against. All responses are JSON.
Authenticated endpoints use the normal NextAuth cookie session; dates are ISO 8601
strings; private responses are `Cache-Control: private, no-store`, public ones are
`Cache-Control: no-store`. JSON samples may be trimmed for readability; the API
itself returns complete arrays (for example the full 8-block profile layout).

Errors are `{ "error": "Русский текст" }` with `401` (no session), `404` (not found),
`400` (bad input where applicable) or `500` (server error).

## Existing endpoints we keep

- `GET /api/mobile/summary` — public home summary.
- `GET /api/mobile/gallery?limit=48` — public gallery.
- `GET /api/mobile/market?limit=50` — active market lots.
- `GET /api/mobile/shop` — active shop products.
- `GET /api/mobile/me` — current account (extended below, old fields unchanged).
- `GET /api/players`, `GET /api/chat`, `POST /api/chat`, `GET /api/chat/stream`,
  `GET /api/chat/head?nickname=`.
- `GET /api/seasons`.
- `GET /api/friends`, `POST /api/friends/request`, `POST /api/friends/respond`.
- `GET /api/notifications`, `POST /api/notifications/read`.
- `GET /api/photos?userId=&seasonId=&limit=&offset=`, `GET/POST /api/photos/[id]/comments`,
  `POST /api/photos/[id]/comments/[commentId]/like`.
- `GET /api/audio`, `GET /api/audio?user=<nick>`, `POST /api/audio/upload`,
  `DELETE /api/audio/[id]`.
- `GET/POST /api/wall?userId=`, `GET/POST /api/wall/[id]/comments`,
  `POST /api/wall/[id]/comments/[commentId]/like`.
- `POST /api/shop/buy`, `POST /api/wallet/exchange`.
- `POST /api/user/profile`, `POST/DELETE /api/user/profile-bg`, `POST /api/profile/layout`.
- `POST /api/market/listings`, `POST /api/market/orders`.

Season screens: screenshots and chat are already covered by
`GET /api/photos?seasonId=<season.id>` and `GET /api/chat?seasonId=<season.id>`.
`GET /api/mobile/seasons/[number]` only adds the season header/results and links to
those endpoints; it deliberately does not duplicate their payloads.

## 1. `GET /api/mobile/me` (extended)

Auth required. Every field that existed before is still present with the same name
and type. New fields are added; `createdAt` is ISO, `profileBg` is a preset id, a
custom `#rrggbb` or `"default"`, `profileBgUrl` is a ready path/URL or `null`.
`profileFrame` is only returned when the frame is unlocked (same rule as the site),
otherwise `null`. `profileLayout` is always the normalized full layout.

```json
{
  "nickname": "e2e_runner",
  "skinUrl": null,
  "bld": 0,
  "chips": 0,
  "role": "user",
  "createdAt": "2026-11-02T06:32:21.000Z",
  "nickColor": "#7dbb52",
  "profileBg": "default",
  "profileBgUrl": "/uploads/profile-bg/xxx.webp",
  "profileFrame": "gold",
  "socials": { "telegram": "nick" },
  "profileLayout": [{ "id": "stats", "visible": true, "width": "full" }],
  "friends": [{ "nickname": "testik123", "skinUrl": null, "online": false }],
  "friendRequests": 0,
  "unreadNotifications": 0,
  "inventory": { "main": 0, "armor": 0, "offhand": 0, "enderChest": 0 },
  "wallet": [
    { "id": 1, "amount": 10, "reason": "Бонус", "createdAt": "2026-01-01T00:00:00.000Z", "currency": "bld" }
  ],
  "notifications": [
    { "id": 1, "text": "Заявка в друзья", "createdAt": "2026-01-01T00:00:00.000Z", "read": false, "type": "friend", "body": null, "link": "/profile/x" }
  ],
  "counts": { "friends": 1, "photos": 0, "audio": 0 },
  "online": false,
  "skinModel": "wide",
  "capeUrl": null,
  "nameChangeCredits": 0,
  "profileBgUnlocked": false,
  "unlockedFrames": ["none", "gold", "blue"],
  "discordId": null,
  "discordOauthConfigured": true,
  "achievements": [
    {
      "id": 1,
      "title": "Каменный век",
      "description": "Добудьте камень новой киркой",
      "icon": "minecraft:stone",
      "frame": "task",
      "createdAt": "2026-01-01T00:00:00.000Z"
    }
  ]
}
```

Settings fields:

- `skinModel` — `"wide"` or `"slim"`.
- `capeUrl` — stored cape URL/path or `null`.
- `nameChangeCredits` — remaining nickname-change credits.
- `profileBgUnlocked` — whether custom profile backgrounds are unlocked.
- `unlockedFrames` — `"none"` first, then the user's `user_frames` ids in purchase
  order. This is the list the settings frame picker should show.
- `discordId` — the current user's own Discord id, or `null`.
- `discordOauthConfigured` — `DISCORD_CLIENT_ID` and `DISCORD_CLIENT_SECRET` are both
  present in the server env (same check as `/profile/settings`).
- `achievements` — achievements for the current nickname, newest first, capped at
  100. Titles/descriptions are localized with `localizeAdvancement` like the site's
  settings page. `advancementId` is intentionally not exposed.

## 2. `GET /api/mobile/profile/[nick]`

Auth required, same visibility as `/profile/[nick]`. `nick` is matched
case-insensitively; if no nickname matches and the segment is numeric, it is treated
as `users.id`. Unknown profile → `404`.

```json
{
  "id": 42,
  "nickname": "e2e_runner",
  "skinUrl": "/uploads/skins/skin.png",
  "bld": 1234,
  "chips": 100,
  "role": "user",
  "createdAt": "2026-01-01T00:00:00.000Z",
  "nickColor": "#7dbb52",
  "profileBg": "default",
  "profileBgUrl": null,
  "profileFrame": "gold",
  "socials": {},
  "previousNames": ["OldNick"],
  "online": true,
  "isOwn": false,
  "isFriend": false,
  "isIncomingRequest": false,
  "isOutgoingRequest": false,
  "counts": { "friends": 12, "photos": 34, "audio": 5 },
  "layout": [{ "id": "stats", "visible": true, "width": "full" }],
  "friendsPreview": [
    { "id": 9, "nickname": "testik123", "skinUrl": "/uploads/skins/skin-9.png", "since": "2026-11-01T01:32:51.000Z" }
  ],
  "photosPreview": [
    { "id": 18, "url": "/uploads/photos/photo.png", "thumbUrl": "/uploads/photos/photo.png", "caption": null, "createdAt": "2026-11-02T06:13:20.000Z" }
  ],
  "audioPreview": [
    { "id": 38, "title": "Track", "artist": null, "coverUrl": "/api/audio/38/cover", "coverThumbUrl": "/api/audio/38/cover/thumb", "url": "/api/audio/38/file", "createdAt": "2026-10-10T01:57:00.000Z" }
  ],
  "statsUpdatedAt": "2026-10-10T02:06:09.000Z",
  "featuredAchievements": [
    { "id": 241, "title": "Who Needs Rockets?", "description": "…", "icon": "minecraft:wind_charge", "frame": "task", "createdAt": "2026-10-01T22:13:59.000Z" }
  ],
  "topRanks": [
    { "category": "play_time", "value": 558601, "rank": 1 },
    { "category": "jumps", "value": 1108, "rank": 3 }
  ]
}
```

`isIncomingRequest` means the target sent the pending request to the viewer;
`isOutgoingRequest` means the viewer sent it. Both are `false` when already friends
or unrelated. `layout` is the normalized profile block layout (`profileLayout` is
not repeated in this response).

Overview blocks:

- `friendsPreview` — up to 6 accepted friends, newest first, same as
  `loadFriendPreview(target.id, 6)`; `since` is ISO.
- `photosPreview` — up to 6 latest photos, same as `loadPhotoPreview(target.id, 6)`;
  `createdAt` is ISO.
- `audioPreview` — up to 5 latest tracks, same as `loadAudioPreview(target.id, 5)`;
  `createdAt` is ISO.
- `statsUpdatedAt` — max `player_stats.updated_at` for the profile, ISO or `null`.
- `featuredAchievements` — saved `featured_achievements` ids in saved order, or the
  latest 6 if none are saved; `createdAt` is ISO.
- `topRanks` — categories with `value > 0`; rank is `count(players with higher
  value) + 1`; sorted by rank, max 8 rows.

All six fields are always present. Empty accounts get `[]` / `null`, never a
missing property.

## 2a. `GET /api/mobile/profile/[nick]/friends`

Auth required. Profile lookup, `401` and `404` behaviour are the same as
`GET /api/mobile/profile/[nick]`. `nick` may be a nickname (case-insensitive) or a
numeric user id.

```json
{
  "accepted": [
    {
      "id": 9,
      "nickname": "testik123",
      "skinUrl": "/uploads/skins/skin-9.png",
      "since": "2026-11-01T01:32:51.000Z"
    }
  ],
  "incoming": [],
  "outgoing": [],
  "isOwn": false
}
```

- `accepted` — all accepted friends of the profile (both sides of the pair),
  first nickname/head, `since` = `friends.created_at` ISO.
- `incoming` / `outgoing` — only for the viewer's own profile (`isOwn: true`):
  pending relationships where `requesterId` belongs to the other side / to the
  profile owner. For other profiles both arrays are always empty.
- All three arrays are always present.
- Order is newest first by `friends.created_at`, then id. This differs from
  `GET /api/friends`, which returns oldest first; the classification rules are the
  same.

## 3. `GET /api/mobile/stats?sort=play_time`

Public (no session needed). `sort` must be one of the category keys; unknown or
missing values fall back to `play_time`, same as `/stats`. All `STAT_CATEGORIES`
values are present in every row, missing data is `0`. Rows are sorted by the chosen
category, then play time, then nickname.

```json
{
  "sort": "play_time",
  "categories": [
    { "key": "deaths", "label": "Смертей", "hint": "…", "format": "raw" },
    { "key": "play_time", "label": "Время в игре", "hint": "…", "format": "playtime" }
  ],
  "rows": [
    {
      "nickname": "e2e_runner",
      "skinUrl": null,
      "values": { "deaths": 0, "mob_kills": 0, "player_kills": 0, "blocks_mined": 42, "walk_one_cm": 0, "damage_dealt": 0, "damage_taken": 0, "jumps": 0, "play_time": 100000 }
    }
  ],
  "total": 1,
  "viewer": "e2e_runner"
}
```

`viewer` is the session nickname (site case) or `null` for guests.

## 4. `GET /api/mobile/inventory`

Auth required. Returns the last prepared inventory snapshot for the current account
nickname (`users.nickname` lowercased). Arrays keep the in-game slot order:
`main` 36, `armor` 4 (0 boots … 3 helmet), `offhand` 1, `enderChest` 27. Empty slots
are `null`. If no snapshot exists, all containers are null-filled, `hasSnapshot`
is `false`, `updatedAt` is `null` and the vital fields are `null`.

```json
{
  "nickname": "e2e_runner",
  "displayNickname": "E2E_Test",
  "updatedAt": "2026-11-02T06:13:20.000Z",
  "hasSnapshot": true,
  "containers": {
    "main": [
      null,
      {
        "slot": 1,
        "key": "minecraft:stone",
        "name": "Камень",
        "count": 64,
        "icon": "/api/mc-icon/minecraft/stone?name=Stone",
        "lore": []
      }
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

Items may also contain `damage`, `maxDamage` and
`enchantments: [{ "id": "minecraft:sharpness", "lvl": 3, "name": "Острота" }]`.
`icon` is a ready URL or `null`.

## 5. `GET /api/mobile/wallet?limit=50&offset=0`

Auth required. `limit` 1..100 (default 50), `offset` >= 0 (default 0). Newest first.
`total` is the total number of ledger entries, not the page size.

```json
{
  "bld": 1234,
  "chips": 100,
  "entries": [
    {
      "id": 1,
      "currency": "bld",
      "amount": 10,
      "balanceAfter": 1234,
      "reason": "Ежедневный бонус",
      "createdAt": "2026-01-01T00:00:00.000Z"
    }
  ],
  "total": 123
}
```

## 6. `GET /api/mobile/notifications?limit=50&offset=0`

Auth required. `limit` 1..100 (default 50), `offset` >= 0 (default 0). Newest first.
`unread` counts all unread notifications, `total` counts all notifications.
`readAt` is ISO or `null`. Marking read stays on `POST /api/notifications/read`
(`{ "ids": [1,2] }` or `{ "all": true }`); that endpoint is unchanged.

```json
{
  "unread": 3,
  "items": [
    {
      "id": 1,
      "type": "friend",
      "title": "Заявка в друзья",
      "body": "…",
      "link": "/profile/x",
      "createdAt": "2026-01-01T00:00:00.000Z",
      "readAt": null
    }
  ],
  "total": 42
}
```

## 7. `GET /api/mobile/seasons/[number]`

Public, matching `/seasons/[number]`. `number` is the season number, not the DB id.
Unknown number → `404`. The response aggregates the season header, the
results page (timeline, rewards, winners) and the build link. Screenshots and chat
are not copied: use the returned `resources.photos` / `resources.chat`, which point
at the existing site APIs with the correct DB `season.id`.

```json
{
  "id": 1,
  "number": 1,
  "name": "АлопецияКрафт Сезон 1",
  "description": null,
  "isActive": false,
  "modpackUrl": null,
  "createdAt": "2026-09-22T08:02:00.000Z",
  "mapUrl": "http://127.0.0.1:8100",
  "results": {
    "events": [
      {
        "id": 1,
        "title": "Старт сезона",
        "description": "…",
        "startsAt": "2026-01-01T00:00:00.000Z",
        "endsAt": null,
        "icon": "🚀"
      }
    ],
    "rewards": [
      {
        "id": 1,
        "place": 1,
        "title": "Первое место",
        "description": "…",
        "rewardBld": 100,
        "rewardChips": 10
      }
    ],
    "winners": [
      {
        "id": 1,
        "place": 1,
        "nickname": "AlexMilash",
        "note": null,
        "rewardBld": 100,
        "rewardChips": 10
      }
    ],
    "totalRewardBld": 100,
    "totalRewardChips": 10
  },
  "counts": { "photos": 4, "chatMessages": 0 },
  "resources": {
    "photos": "/api/photos?seasonId=1&limit=24&offset=0",
    "chat": "/api/chat?seasonId=1&limit=50"
  }
}
```

`mapUrl` is the server-side `BLUEMAP_URL` (default `http://127.0.0.1:8100`). On the
Android emulator/phone, the client must use a host reachable from the device (the
same host as the site API, usually with port `8100`). Photo counts respect photo
visibility: guests see the public count, authenticated users see all.

## 8. `GET /api/mobile/market/[key]`

Auth required. `key` is decoded and lowercased. Same data as `/market/[key]`:
active listings (cheapest first), active buy orders (highest first), last 40 sales.
Unknown item (not in listings/sales/orders) → `404`.

`category` and `description` are always `null`: the market tables do not store
them. `bld` is the current viewer's balance. `canBuy` is `true` only when the lot
is not the viewer's and the viewer has enough BLD; `canCancel` marks own lots/orders.
`floorPrice` is the cheapest active listing, `lastSalePrice` is the newest sale in
the returned history, `averagePrice` is rounded over the returned sales, and
`bestOrderPrice` is the highest active buy order.

Active listing rows include `sellerSkinUrl` for a seller head and `itemCount`
parsed from the listing's `item_data.count` (default 1), using the same
`listingItemCount` helper as `/api/mobile/market`. Sales-history and buy-order rows
on `/market/[key]` show nicknames only (no player heads on the site), so they
intentionally do not include seller/buyer skin URLs.

```json
{
  "itemKey": "charta:jungle_game_chair",
  "name": "Jungle Game Chair",
  "icon": "/api/mc-icon/charta/jungle_game_chair?name=Jungle%20Game%20Chair",
  "material": "charta:jungle_game_chair",
  "category": null,
  "description": null,
  "activeListingCount": 1,
  "floorPrice": 50,
  "lastSalePrice": 30,
  "averagePrice": 43,
  "maxPrice": 55,
  "bestOrderPrice": 60,
  "feePercent": 5,
  "bld": 100,
  "listings": [
    {
      "id": 22,
      "itemKey": "charta:jungle_game_chair",
      "sellerId": 9,
      "sellerNickname": "testik123",
      "sellerSkinUrl": "/uploads/skins/skin-9-1790093457506-9203cec2.png",
      "title": "Jungle Game Chair",
      "icon": null,
      "itemCount": 64,
      "priceBld": 50,
      "createdAt": "2026-11-02T09:00:01.000Z",
      "isOwn": false,
      "canBuy": true,
      "canCancel": false
    }
  ],
  "sales": [
    {
      "id": 18,
      "itemKey": "charta:jungle_game_chair",
      "title": "Jungle Game Chair",
      "icon": null,
      "sellerId": 9,
      "sellerNickname": "testik123",
      "buyerId": 1,
      "buyerNickname": "AlexMilash",
      "priceBld": 55,
      "feeBld": 3,
      "createdAt": "2026-11-02T09:00:05.000Z"
    }
  ],
  "orders": [
    {
      "id": 5,
      "itemKey": "charta:jungle_game_chair",
      "userId": 271,
      "nickname": "e2e_runner",
      "title": "Jungle Game Chair",
      "icon": null,
      "priceBld": 60,
      "status": "active",
      "createdAt": "2026-11-02T09:00:03.000Z",
      "isOwn": true,
      "canCancel": true
    }
  ]
}
```

## 9. `GET /api/mobile/market/my`

Auth required. Mirrors `/market/my`: active listings, active and cancelled buy
orders, and the last 30 sales where the viewer is seller or buyer.
`totalEarned`/`totalSpent` are computed over those 30 returned sales, exactly like
the page stats. `counts.sold`/`counts.bought` are all-time, `counts.active*` reflect
the returned active rows, and `cancelledOrders` counts all cancelled orders.
`canCancel` is a UI hint for active rows; the cancel endpoints still validate owner,
status and inventory space.

```json
{
  "bld": 100,
  "listings": [
    {
      "id": 23,
      "itemKey": "charta:jungle_game_chair",
      "sellerId": 271,
      "sellerNickname": "e2e_runner",
      "sellerSkinUrl": null,
      "title": "Jungle Game Chair",
      "icon": null,
      "itemCount": 1,
      "priceBld": 70,
      "createdAt": "2026-11-02T09:00:02.000Z",
      "isOwn": true,
      "canBuy": false,
      "canCancel": true
    }
  ],
  "orders": {
    "active": [
      {
        "id": 5,
        "itemKey": "charta:jungle_game_chair",
        "userId": 271,
        "nickname": "e2e_runner",
        "title": "Jungle Game Chair",
        "icon": null,
        "priceBld": 60,
        "status": "active",
        "createdAt": "2026-11-02T09:00:03.000Z",
        "isOwn": true,
        "canCancel": true
      }
    ],
    "cancelled": [
      {
        "id": 6,
        "itemKey": "charta:jungle_game_chair",
        "userId": 271,
        "nickname": "e2e_runner",
        "title": "Jungle Game Chair",
        "icon": null,
        "priceBld": 40,
        "status": "cancelled",
        "createdAt": "2026-11-02T09:00:04.000Z",
        "isOwn": true,
        "canCancel": false
      }
    ]
  },
  "sales": [
    {
      "id": 19,
      "itemKey": "charta:jungle_game_chair",
      "title": "Jungle Game Chair",
      "icon": null,
      "sellerId": 271,
      "sellerNickname": "e2e_runner",
      "buyerId": 9,
      "buyerNickname": "testik123",
      "priceBld": 30,
      "feeBld": 2,
      "createdAt": "2026-11-02T09:00:06.000Z",
      "role": "sold",
      "counterparty": "testik123",
      "amountBld": 28
    }
  ],
  "totalEarned": 28,
  "totalSpent": 55,
  "counts": {
    "activeListings": 1,
    "activeOrders": 1,
    "cancelledOrders": 1,
    "sold": 1,
    "bought": 1
  }
}
```

## 9a. `GET /api/mobile/market/main?q=&sort=supply|price|name`

Auth optional. The same data as `/market`: global stats, catalog grouped by
`itemKey`, and up to 60 recent sales. `q` is matched against title, material and
itemKey; `sort` accepts `supply` (default), `price`, `name` and `new` (preserves
the DB order). Invalid sort falls back to `supply`.

`stats` are global, not filtered by `q`: active listings/orders totals and
`averageSale`/`volume` over the recent-sales feed. Each catalog row contains its
own `supply`, cheapest `floor`, latest `lastSale` from that feed, and active
`demand`. `viewer` is `null` for guests, otherwise `{ "bld": number }`.

```json
{
  "q": "e2e",
  "sort": "price",
  "stats": {
    "listingTotal": 5,
    "orderTotal": 1,
    "recentSalesCount": 16,
    "averageSale": 99,
    "volume": 1583
  },
  "catalog": [
    {
      "itemKey": "e2e:zulu",
      "title": "E2E MOBILE MAIN Aardvark Gem",
      "icon": null,
      "material": "e2e:zulu",
      "supply": 1,
      "floor": 5,
      "lastSale": 7,
      "demand": 0
    },
    {
      "itemKey": "e2e:alpha",
      "title": "E2E MOBILE MAIN Alpha Ore",
      "icon": null,
      "material": "e2e:alpha",
      "supply": 3,
      "floor": 10,
      "lastSale": 30,
      "demand": 1
    }
  ],
  "recentSales": [
    {
      "id": 27,
      "itemKey": "e2e:beta",
      "title": "E2E MOBILE MAIN Beta Wood",
      "icon": null,
      "sellerNickname": "testik123",
      "buyerNickname": "e2e_runner",
      "priceBld": 90,
      "createdAt": "2026-11-02T09:01:47.000Z"
    }
  ],
  "viewer": { "bld": 50 }
}
```

## 10. `GET /api/mobile/shop/orders?limit=50&offset=0`

Auth required. Paginated shop orders, newest first. `limit` 1..100 (default 50),
`offset` >= 0. `total` is all orders; `totalSpent` is the sum of `price_bld` for
`pending` and `delivered` orders (`refunded`/`failed` are not counted as spent).
Statuses are raw: `pending`, `delivered`, `failed`, `refunded`.

The paginated list also supplies max-per-user counts: count `pending` + `delivered`
orders per `productId` while paging through all `total` rows.

```json
{
  "orders": [
    {
      "id": 53,
      "productId": 11,
      "title": "Алмазная рамка",
      "kind": "frame",
      "priceBld": 80,
      "status": "delivered",
      "createdAt": "2026-10-25T18:24:43.000Z",
      "error": null
    }
  ],
  "total": 3,
  "totalSpent": 80,
  "limit": 50,
  "offset": 0
}
```

## 11. `GET /api/mobile/shop/state`

Auth required. Current balances and the daily bonus wheel state.
`dailySpin.available` uses the same `isDailySpinAvailable` rule as `/shop` and
`POST /api/daily-bonus/spin` (reset at midnight `Europe/Moscow`).
`nextAt` is ISO or `null` when available. `streak` is always `null` — the site does
not track a streak. `prizes` mirrors `DAILY_PRIZES`: index, kind, amount, label and
weight (weights sum to 100). Per-product max-per-user counts are intentionally not
here; page through `GET /api/mobile/shop/orders` and count `pending`/`delivered`
rows per `productId`.

```json
{
  "bld": 12,
  "chips": 34,
  "dailySpin": {
    "available": false,
    "nextAt": "2026-11-03T21:00:00.000Z",
    "streak": null,
    "prizes": [
      { "index": 0, "kind": "bld", "amount": 1, "label": "1 BLD", "weight": 23 },
      { "index": 1, "kind": "chips", "amount": 25, "label": "25 фишек", "weight": 20 }
    ]
  }
}
```

## 11a. `GET /api/mobile/shop` (extended)

Public catalog. Existing fields are unchanged; each product now also returns:

- `category` — `cosmetic`, `service`, `currency` or `custom`.
- `maxPerUser` — number or `null`.
- `casePrizes` — only for `kind: "case"`: `[{ label, chance }]` where `chance` is a
  percentage with one decimal, computed by the same `casePrizeChances` helper as
  the `/shop` page.

```json
{
  "id": 79,
  "name": "Кейс «Рудный»",
  "description": "…",
  "priceChips": null,
  "priceBld": 50,
  "imageUrl": null,
  "kind": "case",
  "icon": "🎁",
  "category": "custom",
  "maxPerUser": null,
  "casePrizes": [
    { "label": "40 BLD", "chance": 34 },
    { "label": "100 BLD", "chance": 20 }
  ]
}
```

## 11b. `POST /api/shop/buy` (response extension)

The successful response keeps `bld`, `order` and `reward`. The `order` object now
also contains `createdAt` as an ISO string, so the client does not need to stamp
local time. The value is the server/DB timestamp truncated to seconds, matching
subsequent `GET /api/mobile/shop/orders` rows.

```json
{
  "bld": 75,
  "order": {
    "id": 65,
    "title": "Титул в чате",
    "kind": "title",
    "priceBld": 25,
    "status": "pending",
    "createdAt": "2026-11-03T11:58:03.000Z"
  },
  "reward": null
}
```

## Market sell data

`/market/sell` does not need another inventory endpoint. It can use:

- `GET /api/mobile/inventory` — each item has `key`, `name`, `icon`, `count`, and
  its `slot`; the container is the object key (`main`, `armor`, `offhand`,
  `enderChest`). These are exactly the `container` + `slot` fields accepted by
  `POST /api/market/listings`.
- `GET /api/mobile/market/my` — `counts.activeListings` for the “Мои лоты (N)”
  chip.
- `GET /api/mobile/me` — `bld` for the header, if needed.

`POST /api/market/listings` remains the listing action; no mobile duplicate is
added.

## Testing

Use a cookie jar and the test account against `http://127.0.0.1:3001`:

```bash
export E2E_NICK=e2e_runner
# export E2E_PASSWORD=... (from the private build brief)
curl -s -c /tmp/ac.cookies http://127.0.0.1:3001/api/auth/csrf -o /tmp/ac-csrf.json
CSRF=$(python3 -c 'import json;print(json.load(open("/tmp/ac-csrf.json"))["csrfToken"])')
curl -s -b /tmp/ac.cookies -c /tmp/ac.cookies -X POST \
  http://127.0.0.1:3001/api/auth/callback/credentials \
  -H 'Content-Type: application/x-www-form-urlencoded' \
  --data-urlencode "csrfToken=$CSRF" \
  --data-urlencode "nickname=$E2E_NICK" \
  --data-urlencode "password=$E2E_PASSWORD" \
  --data-urlencode 'callbackUrl=http://127.0.0.1:3001/'
curl -s -b /tmp/ac.cookies http://127.0.0.1:3001/api/mobile/me
```

Verify `401` for guests on private endpoints, `404` for unknown profiles/seasons.
