/**
 * Общие блоки профиля для overview / wall.
 * Все селекторы рассчитаны на 375px и структуру `src/app/profile/[nick]/layout.tsx`.
 */

export const PROFILE_HEADER_BLOCKS = [
  { key: "profile-header-wrap", selector: "main > div:first-child" },
  { key: "profile-card", selector: "main > div:first-child > .mc-panel", children: true },
  { key: "profile-banner", selector: "main > div:first-child > .mc-panel > div:first-child" },
  { key: "profile-body", selector: "main > div:first-child > .mc-panel > div:nth-child(2)" },
  { key: "profile-inner", selector: "main > div:first-child > .mc-panel > div:nth-child(2) > div" },
  { key: "profile-avatar-wrap", selector: "main > div:first-child .mc-panel [class*='-mt-12']" },
  {
    key: "profile-avatar",
    selector: "main > div:first-child .mc-panel [class*='-mt-12'] > div",
    children: true,
    images: true,
  },
  { key: "profile-name-row", selector: "main > div:first-child .mc-panel h1" },
  { key: "profile-name", selector: "main > div:first-child .mc-panel h1" },
  {
    key: "profile-name-badge",
    selector: "main > div:first-child .mc-panel button[aria-label='Старые никнеймы']",
  },
  {
    key: "profile-chip-role",
    selector: "main > div:first-child .mc-panel .mc-chip:nth-of-type(1)",
  },
  {
    key: "profile-chip-date",
    selector: "main > div:first-child .mc-panel .mc-chip:nth-of-type(2)",
  },
  {
    key: "profile-edit",
    selector: "main > div:first-child .mc-panel a[href='/profile/settings']",
  },
];

export const BOTTOM_NAV_BLOCKS = [
  {
    key: "bottom-nav",
    selector: 'nav[aria-label="Разделы профиля"]',
    children: true,
  },
  {
    key: "bottom-nav-inner",
    selector: 'nav[aria-label="Разделы профиля"] > div',
  },
  { key: "tab-overview", selector: 'nav[aria-label="Разделы профиля"] a[title="Обзор"]' },
  { key: "tab-wall", selector: 'nav[aria-label="Разделы профиля"] a[title="Стена"]' },
  { key: "tab-music", selector: 'nav[aria-label="Разделы профиля"] a[title="Аудио"]' },
  { key: "tab-photos", selector: 'nav[aria-label="Разделы профиля"] a[title="Фото"]' },
  { key: "tab-friends", selector: 'nav[aria-label="Разделы профиля"] a[title="Друзья"]' },
  {
    key: "tab-settings",
    selector: 'nav[aria-label="Разделы профиля"] a[aria-label="Настроить блоки"]',
  },
];
