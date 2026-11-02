# Screens and reference routes

Status legend: `todo` / `spec` / `wip` / `review` / `match`.

| # | Screen | Site route / component | Status |
|---|--------|------------------------|--------|
| 1 | Home | `/` — `src/app/page.tsx`, `Header`, `Hero`, `HomeCurrentSeason`, `HomeRecentPurchases`, `HomeScreenshots`, `HomeTopPlayers`, `BlueMapSection` | todo |
| 2 | Menu | `src/components/Header.tsx` mobile aside (right drawer) | todo |
| 3 | Login | `/auth/login` | todo |
| 4 | Register | `/auth/register` | todo |
| 5 | Gallery | `/gallery`, `GalleryFeed` | todo |
| 6 | Lightbox | `src/components/PhotoLightbox.tsx` | todo |
| 7 | Profile overview | `/profile/[nick]`, `ProfileHeaderGate`, `ProfileOverview`, `ProfileRadar` | todo |
| 8 | Profile wall | `/profile/[nick]/wall`, `WallFeed`, `CommentTree` | todo |
| 9 | Profile audio | `/profile/[nick]/music`, `ProfileAudioTracks` | todo |
| 10 | Profile photos | `/profile/[nick]/foto`, `PhotoTab` | todo |
| 11 | Profile friends | `/profile/[nick]/friends`, `FriendsTab` | todo |
| 12 | Profile settings | `/profile/settings`, `/profile/settings/layout`, `/profile/[nick]/appearance` | todo |
| 13 | My audio | `/music`, `MyAudio`, `ProfileAudioBlock` | todo |
| 14 | Market | `/market`, `/market/[key]`, `/market/my`, `/market/sell` | todo |
| 15 | Shop | `/shop`, `ShopCatalog` | todo |
| 16 | Seasons | `/seasons`, `/seasons/[number]` (+ map/build/chat/results/screenshots) | todo |
| 17 | Chat | `FloatingChat`, `LiveChat`, `DockedChat`, `/seasons/[number]/chat` | todo |
| 18 | Friends | `FriendsTab`, `/profile/[nick]/friends` | todo |
| 19 | Inventory | `/inventory`, `InventoryGrid` | todo |
| 20 | Wallet | `/wallet`, `WalletExchange` | todo |
| 21 | Notifications | `NotificationsBell` | todo |

Profile is auth-gated on the site. The app starts as a guest; opening a profile should invite the
user to log in, not block the whole app.
