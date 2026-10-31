import type { ReactNode } from "react";

/**
 * Общие элементы скелетонов. Скелетон повторяет реальную раскладку страницы:
 * шапка, заголовок, карточки, сетки — чтобы при загрузке не «прыгало».
 */

/** Шапка сайта: логотип, меню, кнопки справа. */
export function SkeletonHeader() {
  return (
    <div className="border-b-2 border-black bg-[var(--bg-alt)]">
      <div className="mx-auto flex max-w-7xl items-center justify-between gap-3 px-4 py-3">
        <div className="flex min-w-0 items-center gap-2.5">
          <div className="mc-skeleton h-[26px] w-[26px]" />
          <div className="mc-skeleton h-5 w-36 sm:w-48" />
        </div>
        <div className="hidden items-center gap-3 lg:flex">
          {[72, 64, 60, 76, 60].map((width, index) => (
            <div key={index} className="mc-skeleton h-4" style={{ width }} />
          ))}
        </div>
        <div className="flex items-center gap-2">
          <div className="mc-skeleton h-9 w-9" />
          <div className="mc-skeleton h-9 w-20" />
        </div>
      </div>
    </div>
  );
}

/** Страница целиком: шапка + контент. */
export function SkeletonPage({ children }: { children: ReactNode }) {
  return (
    <div
      className="flex min-h-screen flex-col bg-[var(--bg)]"
      aria-busy="true"
      aria-label="Загрузка страницы"
    >
      <SkeletonHeader />
      <main className="mx-auto flex w-full max-w-7xl flex-1 flex-col gap-5 px-4 py-8">
        {children}
      </main>
    </div>
  );
}

/** Заголовок страницы с подписью. */
export function SkeletonTitle({ className = "" }: { className?: string }) {
  return (
    <div className={`flex flex-col gap-2 ${className}`}>
      <div className="mc-skeleton h-9 w-56 max-w-full" />
      <div className="mc-skeleton h-4 w-full max-w-xl" />
    </div>
  );
}

/** Ряд карточек (статистика/баланс). */
export function SkeletonCards({
  count = 4,
  className = "h-20",
}: {
  count?: number;
  className?: string;
}) {
  return (
    <div className="grid grid-cols-2 gap-3 lg:grid-cols-4">
      {Array.from({ length: count }).map((_, index) => (
        <div key={index} className={`mc-skeleton ${className}`} />
      ))}
    </div>
  );
}

/** Панель с шапкой-полоской и содержимым. */
export function SkeletonPanel({
  children,
  className = "",
}: {
  children: ReactNode;
  className?: string;
}) {
  return (
    <div className={`mc-panel overflow-hidden ${className}`}>
      <div className="mc-skeleton h-10 border-0" />
      <div className="p-4">{children}</div>
    </div>
  );
}
