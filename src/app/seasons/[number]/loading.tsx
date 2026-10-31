/**
 * Скелетон вкладки сезона. Шапка и табы сезона уже отрисованы layout-ом.
 */
export default function SeasonLoading() {
  return (
    <div className="flex flex-col gap-4" aria-busy="true" aria-label="Загрузка сезона">
      <div className="mc-panel p-4">
        <div className="mc-skeleton mb-3 h-6 w-48" />
        <div className="mc-skeleton mb-2 h-4 w-full" />
        <div className="mc-skeleton h-4 w-2/3" />
      </div>
      <div className="grid grid-cols-1 gap-4 sm:grid-cols-2">
        {Array.from({ length: 4 }).map((_, i) => (
          <div key={i} className="mc-skeleton h-28" />
        ))}
      </div>
      <div className="mc-panel p-4">
        <div className="mc-skeleton mb-3 h-5 w-40" />
        <div className="mc-skeleton h-48 w-full" />
      </div>
    </div>
  );
}
