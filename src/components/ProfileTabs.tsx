"use client";

import Link from "next/link";
import { usePathname } from "next/navigation";
import { useEffect } from "react";

const ICONS: Record<string, string> = {
  "": "M4 4h6v6H4zM14 4h6v6h-6zM4 14h6v6H4zM14 14h6v6h-6z",
  "/wall": "M4 5h16v10H8l-4 4z",
  "/music": "M9 18V5l10-2v12M9 18a3 3 0 11-3-3M19 15a3 3 0 11-3-3",
  "/foto": "M4 5h16v14H4zM4 15l4-4 3 3 4-5 5 6M9 9h.01",
  "/friends": "M16 20v-2a4 4 0 00-4-4H6a4 4 0 00-4 4v2M9 10a4 4 0 100-8 4 4 0 000 8zM22 20v-2a4 4 0 00-3-3.87M16 2.13a4 4 0 010 7.75",
  "/pets": "M12 11c-2.5 0-4.5 1.8-4.5 4 0 1.6 1.2 2.8 2.8 2.8.7 0 1.2-.3 1.7-.6.6-.3 1.1-.6 1.7-.6s1.1.3 1.7.6c.5.3 1 .6 1.7.6 1.6 0 2.8-1.2 2.8-2.8 0-2.2-2-4-4.5-4zM5.5 10.5a2 2 0 100-4 2 2 0 000 4zM18.5 10.5a2 2 0 100-4 2 2 0 000 4zM2.5 15a2 2 0 100-4 2 2 0 000 4zM21.5 15a2 2 0 100-4 2 2 0 000 4z",
};

const TABS = [
  { name: "Обзор", suffix: "" },
  { name: "Стена", suffix: "/wall" },
  { name: "Аудио", suffix: "/music" },
  { name: "Фото", suffix: "/foto" },
  { name: "Друзья", suffix: "/friends" },
  { name: "Питомцы", suffix: "/pets" },
];

/**
 * Навигация по вкладкам профиля.
 * На телефоне — нижний навбар, прижатый к низу экрана (как в мобильных
 * приложениях). Меню сайта открывается кнопкой с головой в шапке.
 * На десктопе — панель вкладок в контенте.
 */
export default function ProfileTabs({
  baseHref,
  settingsHref,
}: {
  baseHref: string;
  /** Шестерёнка «Настроить блоки» (только для своего профиля). */
  settingsHref?: string;
}) {
  const pathname = usePathname();

  // Плавающие окна (плеер, чат) поднимаются над нижним навбаром на телефоне.
  useEffect(() => {
    document.body.classList.add("mc-has-tabbar");
    return () => document.body.classList.remove("mc-has-tabbar");
  }, []);

  return (
    <>
      {/* Телефон: фиксированный нижний навбар */}
      <nav
        aria-label="Разделы профиля"
        className="fixed inset-x-0 bottom-0 z-40 border-t-2 border-black bg-[var(--bg-alt)] shadow-[0_-2px_0_rgba(0,0,0,0.4)] sm:hidden"
        style={{ paddingBottom: "var(--tg-safe-bottom, 0px)" }}
      >
        <div className="flex items-stretch gap-0.5 px-1.5 pt-1.5 pb-1">
          {TABS.map((tab) => {
            const href = baseHref + tab.suffix;
            const active = pathname === href;
            return (
              <Link
                key={tab.suffix || "/"}
                href={href}
                aria-current={active ? "page" : undefined}
                title={tab.name}
                className={`flex min-w-0 flex-1 flex-col items-center justify-center gap-0.5 border-2 px-0.5 py-1 transition-colors ${
                  active
                    ? "border-black bg-[var(--mc-green)] text-[#0f1a08]"
                    : "border-transparent text-[var(--text-muted)] active:bg-[var(--hover)]"
                }`}
              >
                <svg
                  className="h-[1.1rem] w-[1.1rem]"
                  fill="none"
                  stroke="currentColor"
                  strokeWidth={2}
                  viewBox="0 0 24 24"
                  aria-hidden
                >
                  <path strokeLinecap="square" strokeLinejoin="miter" d={ICONS[tab.suffix] ?? ""} />
                </svg>
                <span className="max-w-full truncate text-[0.5rem] font-bold uppercase tracking-[0.04em]">
                  {tab.name}
                </span>
              </Link>
            );
          })}

          {/* Обычная ссылка: смена только query через Link не перерисовывает
              серверный компонент обзора, поэтому нужен полный переход. */}
          {settingsHref && (
            <a
              href={settingsHref}
              title="Настроить блоки"
              aria-label="Настроить блоки"
              className="flex w-11 shrink-0 items-center justify-center border-2 border-transparent text-[var(--text-muted)] transition-colors active:bg-[var(--hover)]"
            >
              <svg className="h-[1.1rem] w-[1.1rem]" fill="none" stroke="currentColor" strokeWidth={2} viewBox="0 0 24 24" aria-hidden>
                <circle cx="12" cy="12" r="3" />
                <path strokeLinecap="square" d="M19.4 15a1.7 1.7 0 00.34 1.87l.06.06a2 2 0 11-2.83 2.83l-.06-.06a1.7 1.7 0 00-1.87-.34 1.7 1.7 0 00-1 1.55V21a2 2 0 11-4 0v-.09a1.7 1.7 0 00-1.11-1.55 1.7 1.7 0 00-1.87.34l-.06.06a2 2 0 11-2.83-2.83l.06-.06a1.7 1.7 0 00.34-1.87 1.7 1.7 0 00-1.55-1H3a2 2 0 110-4h.09a1.7 1.7 0 001.55-1.11 1.7 1.7 0 00-.34-1.87l-.06-.06a2 2 0 112.83-2.83l.06.06a1.7 1.7 0 001.87.34H9a1.7 1.7 0 001-1.55V3a2 2 0 114 0v.09a1.7 1.7 0 001 1.55 1.7 1.7 0 001.87-.34l.06-.06a2 2 0 112.83 2.83l-.06.06a1.7 1.7 0 00-.34 1.87V9a1.7 1.7 0 001.55 1H21a2 2 0 110 4h-.09a1.7 1.7 0 00-1.55 1z" />
              </svg>
            </a>
          )}
        </div>
      </nav>

      {/* Десктоп: панель вкладок в контенте */}
      <nav className="mc-panel-flat no-scrollbar hidden gap-1 overflow-x-auto p-1.5 sm:flex">
        {TABS.map((tab) => {
          const href = baseHref + tab.suffix;
          const active = pathname === href;
          return (
            <Link
              key={tab.suffix || "/"}
              href={href}
              aria-current={active ? "page" : undefined}
              title={tab.name}
              className={`flex shrink-0 items-center justify-start gap-1.5 border-2 px-3 py-1.5 text-[0.72rem] font-bold uppercase tracking-[0.08em] transition-colors ${
                active
                  ? "border-black bg-[var(--mc-green)] text-[#0f1a08]"
                  : "border-transparent text-[var(--text-muted)] hover:border-black hover:bg-[var(--hover)] hover:text-[var(--text)]"
              }`}
            >
              <svg
                className="h-4 w-4"
                fill="none"
                stroke="currentColor"
                strokeWidth={2}
                viewBox="0 0 24 24"
                aria-hidden
              >
                <path strokeLinecap="square" strokeLinejoin="miter" d={ICONS[tab.suffix] ?? ""} />
              </svg>
              <span>{tab.name}</span>
            </Link>
          );
        })}

        {settingsHref && (
          <a
            href={settingsHref}
            title="Настроить блоки"
            aria-label="Настроить блоки"
            className="ml-auto flex shrink-0 items-center border-2 border-transparent px-2 text-[var(--text-muted)] transition-colors hover:border-black hover:bg-[var(--hover)] hover:text-[var(--text)]"
          >
            <svg className="h-4 w-4" fill="none" stroke="currentColor" strokeWidth={2} viewBox="0 0 24 24" aria-hidden>
              <circle cx="12" cy="12" r="3" />
              <path strokeLinecap="square" d="M19.4 15a1.7 1.7 0 00.34 1.87l.06.06a2 2 0 11-2.83 2.83l-.06-.06a1.7 1.7 0 00-1.87-.34 1.7 1.7 0 00-1 1.55V21a2 2 0 11-4 0v-.09a1.7 1.7 0 00-1.11-1.55 1.7 1.7 0 00-1.87.34l-.06.06a2 2 0 11-2.83-2.83l.06-.06a1.7 1.7 0 00.34-1.87 1.7 1.7 0 00-1.55-1H3a2 2 0 110-4h.09a1.7 1.7 0 001.55-1.11 1.7 1.7 0 00-.34-1.87l-.06-.06a2 2 0 112.83-2.83l.06.06a1.7 1.7 0 001.87.34H9a1.7 1.7 0 001-1.55V3a2 2 0 114 0v.09a1.7 1.7 0 001 1.55 1.7 1.7 0 001.87-.34l.06-.06a2 2 0 112.83 2.83l-.06.06a1.7 1.7 0 00-.34 1.87V9a1.7 1.7 0 001.55 1H21a2 2 0 110 4h-.09a1.7 1.7 0 00-1.55 1z" />
            </svg>
          </a>
        )}
      </nav>
    </>
  );
}
