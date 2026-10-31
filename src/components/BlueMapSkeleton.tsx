/**
 * Скелетон только для блока карты: шапка панели настоящая (подписи не
 * грузятся), а на месте iframe — заглушка. Используется как Suspense-fallback,
 * пока сервер проверяет доступность BlueMap.
 */
export default function BlueMapSkeleton() {
  return (
    <section className="mb-6">
      <div className="mc-panel overflow-hidden">
        <div className="mc-head">
          <span className="flex shrink-0 items-center text-[var(--mc-green-light)]">
            <svg className="h-4 w-4" fill="none" stroke="currentColor" strokeWidth={2.2} viewBox="0 0 24 24">
              <path strokeLinecap="square" d="M9 20l-5 1V4l5-1m0 17l6-2m-6 2V3m6 15l5 1V4l-5 1m0 15V5m0 0L9 3" />
            </svg>
          </span>
          <h2 className="min-w-0 flex-1 truncate text-[0.78rem] font-bold uppercase tracking-[0.12em]">
            Карта мира
          </h2>
          <span className="mc-chip text-[0.6rem] text-[var(--text-secondary)]">BlueMap</span>
        </div>

        <div className="mc-skeleton w-full" style={{ height: "47.6vh" }} />

        <div className="flex items-center justify-between gap-2 border-t-2 border-black bg-[var(--card-alt)] px-3 py-1.5">
          <div className="mc-skeleton h-3 w-24" />
          <div className="mc-skeleton h-3 w-28" />
        </div>
      </div>
    </section>
  );
}
