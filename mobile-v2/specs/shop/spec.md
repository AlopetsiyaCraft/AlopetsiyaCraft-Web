# Shop — `/shop` (catalog cards and buy controls)

Source: `src/app/shop/page.tsx`, `ShopCatalog`, `DailyWheel`.
Captured **2026-11-02 23:41 MSK**, 375 × 812, DPR 2, dark, logged in as `e2e_runner`
(BLD balance = 0).

Screenshots:

| File | What |
|---|---|
| `site.png` | scrollY = 0: title + daily wheel |
| `site-full.png` | full page 750 × 10150 (5075 CSS) |
| `site-catalog.png` | catalog top (balance/categories/first cards) |
| `site-services.png` | services section |
| `metrics.json` | computed metrics for the page (grid + cards) |

All numbers are CSS px = dp.

---

## 1. Page shell

- Sticky header **375 × 80** at y 0, z 50 (logged-in).
- Main: x 0, y 80, **375 × 4995**, padding `32px 16px`, max-width 1152.
- Page height **5075**; no bottom navigation.
- Body `#121212`; shared panel/head/chip/button tokens (`home/spec.md` §1).

## 2. Block order

| # | Block | x | y | w | h |
|---|---|---|---|---|---|
| 1 | Title block | 16 | **112** | 343 | 92.5 |
| 1a | H1 `МАГАЗИН` | 16 | 112 | 343 | 28.5 |
| 1b | Subtitle | 16 | 144.5 | 343 | 60 |
| 2 | Daily wheel | 16 | **228.5** | 343 | **615.14** |
| 3 | Catalog section | 16 | **867.64** | 343 | 3723.86 |
| 3a | Balance/categories row | 16 | 867.64 | 343 | 87.23 |
| 3b | Product grid | 16 | **978.88** | 343 | 3456.25 |
| 3c | My purchases | 16 | **4459.13** | 343 | 132.38 |
| 4 | Services | 16 | **4623.5** | 343 | 419.5 |

- H1 30/28.5 700, shadow 3 px. Subtitle 14/20 `#c4c4c4`:
  `Покупки за болды (BLD). После оплаты заказ ждёт выдачи в игре — мод заберёт его при следующем заходе.`

## 3. Daily wheel

- Panel x 16, y 228.5, **343 × 615.14**, `mc-panel`, overflow hidden.
- Head x 18, y 230.5, **339 × 41.19**, `mc-head`: `★ ЕЖЕДНЕВНЫЙ БОНУС` + chip
  `РАЗ В ДЕНЬ` (9.6 px).
- Wheel body includes prize labels `1 BLD / 25 фишек`, `3 BLD / 50 фишек`,
  `5 BLD / 100 фишек`, `10 BLD`, `25 BLD`, a green centre spin button
  **72 × 72** at (151.5, **405.19**), text `КРУТИТЬ` / `1 ПРОКРУТ` (14.4/14.4 600,
  border-radius fully round, shadow `0 5px 0 rgba(0,0,0,.55)`).
- Lower copy: `КРУТИ И ЗАБИРАЙ` (24/22.8 700 title), `Один бесплатный прокрут в сутки. Внутри — болды на покупки на сайте и фишки для казино в Minecraft.`,
  `КРУТИТЬ КОЛЕСО` button, `На балансе: 0 BLD`, `0 фишек`.
- The wheel is a decorative major block; all labels are dynamic prize names/amounts.
  The spin was not activated (would mutate the bonus state).

## 4. Catalog

### 4.1 Balance and categories

- Balance panel x 16, y **867.64**, **127.38 × 42.92**, `mc-panel-flat`, padding 8/12.
  Label `БАЛАНС` 9.28/13.92 uppercase muted; value **0** 20/20 mono gold; unit `BLD`
  12/16 muted.
- Category row x 16, y **922.56**, **343 × 32.31**, flex gap 4:
  `ВСЕ` (52.38 × 32.31, active green), `КОСМЕТИКА` (101.13), `КАСТОМ` (76.75),
  `УСЛУГИ` (76.75). Buttons 10.88/16.32 700 uppercase, padding 6/12, border 2 px.
  Active bg `#5d9c3c`, text `#0f1a08`; inactive bg `#121212`, text `#a0a0a0`.
- Filtering is client-side; no filter state was changed for the reference.

### 4.2 Product grid

- Grid x 16, y **978.88**, **343 × 3456.25**, one column, gap 16.
- **14 products**; each `mc-panel`, padding 20, flex column gap 12.
  Card header: 48 × 48 `mc-inset` icon + text (title 14/700 uppercase, description
  14/19.25 secondary).
  Footer `border-top 2 rgba(0,0,0,.4)`, padding-top 12: price 16/24 mono gold,
  32 px buy button, full width, margin-top 8.
  All buy buttons are **disabled** because BLD is 0: text `НЕ ХВАТАЕТ N BLD`, opacity .55.

| # | y | h | Title | Price | Control |
|---|---|---|---|---|---|
| 1 | 978.88 | 196.5 | `ТИТУЛ В ЧАТЕ` | 25 BLD | `НЕ ХВАТАЕТ 25 BLD` |
| 2 | 1191.38 | 196.5 | `НИК-ЭФФЕКТ` | 40 BLD | `НЕ ХВАТАЕТ 40 BLD` |
| 3 | 1403.88 | 405.92 | `КЕЙС «РУДНЫЙ»` | 50 BLD | `НЕ ХВАТАЕТ 50 BLD` (8 prize rows) |
| 4 | 1825.8 | 388.08 | `КЕЙС «ЛЕГЕНДАРНЫЙ»` | 250 BLD | `НЕ ХВАТАЕТ 250 BLD` (prize rows) |
| 5 | 2229.88 | 215.75 | `КАСТОМНЫЙ ПРЕДМЕТ` | 60 BLD | disabled |
| 6 | 2461.63 | 215.75 | `СМЕНА НИКА` | 100 BLD | disabled |
| 7 | 2693.38 | 215.75 | `КАСТОМНЫЙ ПЛАЩ` | 90 BLD | `НЕ ХВАТАЕТ 90 BLD` |
| 8 | 2925.13 | 215.75 | `ПИТОМЕЦ` | 120 BLD | disabled |
| 9 | 3156.88 | 196.5 | `ЗОЛОТАЯ РАМКА` | 50 BLD | disabled, `до 1 шт.` |
| 10 | 3369.38 | 196.5 | `ИЗУМРУДНАЯ РАМКА` | 50 BLD | disabled, `до 1 шт.` |
| 11 | 3581.88 | 196.5 | `РЕДСТОУН-РАМКА` | 60 BLD | disabled, `до 1 шт.` |
| 12 | 3794.38 | 196.5 | `АМЕТИСТОВАЯ РАМКА` | 80 BLD | disabled, `до 1 шт.` |
| 13 | 4006.88 | 196.5 | `АЛМАЗНАЯ РАМКА` | 80 BLD | disabled, `до 1 шт.` |
| 14 | 4219.38 | 215.75 | `СВОЙ ФОН ПРОФИЛЯ` | 100 BLD | disabled, `до 1 шт.` |

- Case cards (3/4) add a `ВОЗМОЖНЫЕ ПРИЗЫ` block: border 2 black/40, bg `#121212`,
  padding 2, prize label **10.56 px / 15.84 px** and chance 9.6 mono muted. Example card 3:
  `40 BLD 34%`, `100 BLD 20%`, `200 BLD 8%`, `10 фишек 12%`, `Изумрудная рамка 9%`,
  `Аметистовая рамка 7%`, `Титул «Счастливчик кейса» 7%`, `Питомец: кот 3%`.
- Buy buttons are disabled and do not open a dialog while BLD is insufficient. No purchase
  was attempted.

### 4.3 My purchases

- Panel x 16, y **4459.13**, **343 × 132.38**; head 339 × 40.38 `МОИ ПОКУПКИ`
  + `последние 0`; body 339 × 88 padding 24, 14/20 muted:
  `Покупок пока нет. Выбери товар выше — заказ появится здесь.`

## 5. Services

- Section x 16, y **4623.5**, **343 × 419.5**.
- Heading `СЕРВИСЫ` 14/20 700 at y 4623.5.
- Grid y 4655.5, gap 16; first card **343 × 169.75**, padding 20:
  `💿 КАСТОМНАЯ ПЛАСТИНКА`, `Закажи свою песню в игру: пластинку выдадут в инвентарь …`
  (custom order service; no direct buy button in the captured card).
- Other service card(s) exist below; see `site-services.png`/full page.

## 6. Exact visible text (representative)

```
МАГАЗИН
Покупки за болды (BLD). После оплаты заказ ждёт выдачи в игре — мод заберёт его при следующем заходе.
★ ЕЖЕДНЕВНЫЙ БОНУС
РАЗ В ДЕНЬ
КРУТИТЬ
1 ПРОКРУТ
КРУТИ И ЗАБИРАЙ
Один бесплатный прокрут в сутки. Внутри — болды на покупки на сайте и фишки для казино в Minecraft.
КРУТИТЬ КОЛЕСО
На балансе: 0 BLD
0 фишек
БАЛАНС 0 BLD
ВСЕ / КОСМЕТИКА / КАСТОМ / УСЛУГИ
ТИТУЛ В ЧАТЕ / 25 BLD / НЕ ХВАТАЕТ 25 BLD
НИК-ЭФФЕКТ / 40 BLD / НЕ ХВАТАЕТ 40 BLD
…
МОИ ПОКУПКИ / последние 0
Покупок пока нет. Выбери товар выше — заказ появится здесь.
СЕРВИСЫ
💿 КАСТОМНАЯ ПЛАСТИНКА
```

## 7. Dynamic values

- BLD balance, product list/prices/categories/case prizes/limits, purchased counts;
- buy button state (`Купить`, `Не хватает N BLD`, `Уже куплено`, `Покупаем…`);
- orders and rewards dialog (not present);
- daily bonus availability, wheel labels, balance chips, spin result;
- services content.

Static: page/title/wheel/catalog/card geometry, category labels, section headings, empty
purchases text.

## 8. Fixed / safe area / interaction

- Sticky header z 50; no bottom navigation. Page scrolls; title is not sticky.
- Buy buttons call `/api/shop/buy`; success updates balance/orders, may open a reward dialog
  (`role=dialog`, z 70). No purchase was made; all buttons are disabled due 0 BLD.
- On Android add status/navigation-bar insets around the scrolling page. Keep the 20 px
  card padding and 32 px buy-button height.

## 9. Data limitation

- The test account has **0 BLD**, so every buy control is disabled and the successful
  purchase/reward states are not captured. Do not invent a purchase fixture.
- The daily wheel was not spun (daily bonus state would change).
- `/shop` is public; the guest variant adds a “войди в аккаунт” notice and login button, not
  captured here.
