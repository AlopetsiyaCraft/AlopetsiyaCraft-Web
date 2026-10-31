/**
 * Общий скелетон для маршрутов без собственного loading.tsx.
 * Не имитирует раскладку (её не знает) — просто аккуратный индикатор
 * по центру, чтобы не показывать «блоки сверху» на всех страницах.
 */
export default function Loading() {
  return (
    <div
      className="flex min-h-screen items-center justify-center bg-[var(--bg)]"
      aria-busy="true"
      aria-label="Загрузка страницы"
    >
      <div className="mc-panel flex items-center gap-3 px-5 py-4 text-sm text-[var(--text-muted)]">
        <span className="mc-skeleton h-4 w-4" />
        Загрузка…
      </div>
    </div>
  );
}
