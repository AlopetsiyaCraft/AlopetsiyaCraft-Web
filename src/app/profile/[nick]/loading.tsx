/**
 * Скелетон содержимого профиля. Шапка профиля (баннер, аватар, вкладки)
 * уже отрисована layout-ом — здесь только блоки страницы.
 */
export default function ProfileLoading() {
  return (
    <div className="flex flex-col gap-4" aria-busy="true" aria-label="Загрузка профиля">
      <div className="grid grid-cols-1 gap-4 lg:grid-cols-3">
        <div className="mc-panel p-4 lg:col-span-2">
          <div className="mc-skeleton mb-3 h-5 w-40" />
          <div className="grid grid-cols-2 gap-3">
            {Array.from({ length: 4 }).map((_, i) => (
              <div key={i} className="mc-skeleton h-20" />
            ))}
          </div>
        </div>
        <div className="mc-panel p-4">
          <div className="mc-skeleton mb-3 h-5 w-32" />
          {Array.from({ length: 5 }).map((_, i) => (
            <div key={i} className="mc-skeleton mb-2 h-8 w-full" />
          ))}
        </div>
      </div>
      <div className="mc-panel p-4">
        <div className="mc-skeleton mb-3 h-5 w-48" />
        <div className="mc-skeleton mb-2 h-16 w-full" />
        <div className="mc-skeleton h-16 w-full" />
      </div>
    </div>
  );
}
