/**
 * Скелетон страницы: пока серверный компонент грузит данные, пользователь
 * видит структуру (шапка, панель, сетка), а не пустой белый экран.
 */
export default function Loading() {
  return (
    <div className="flex min-h-screen flex-col bg-[var(--bg)]" aria-busy="true" aria-label="Загрузка страницы">
      <div className="h-[72px] border-b-2 border-black bg-[var(--bg-alt)]" />
      <main className="mx-auto w-full max-w-7xl flex-1 px-4 py-8">
        <div className="mc-panel p-5">
          <div className="mc-skeleton mb-3 h-8 w-48" />
          <div className="mc-skeleton mb-2 h-4 w-full max-w-xl" />
          <div className="mc-skeleton h-4 w-2/3" />
        </div>
        <div className="mt-4 grid grid-cols-1 gap-4 sm:grid-cols-2 lg:grid-cols-3">
          {Array.from({ length: 6 }).map((_, i) => (
            <div key={i} className="mc-skeleton h-40" />
          ))}
        </div>
      </main>
    </div>
  );
}
