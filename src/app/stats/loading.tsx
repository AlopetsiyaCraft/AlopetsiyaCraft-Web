/** Скелетон /stats: шапка, строка фильтров-заголовков и строки рейтинга. */
export default function StatsLoading() {
  return (
    <div className="flex min-h-screen flex-col bg-[var(--bg)]">
      <div className="mc-grass-line" />
      <div className="border-b-2 border-black bg-[var(--bg-alt)]">
        <div className="mx-auto flex max-w-7xl items-center justify-between gap-3 px-4 py-3">
          <div className="mc-skeleton h-8 w-36" />
          <div className="mc-skeleton hidden h-7 w-64 lg:block" />
        </div>
      </div>

      <main
        className="mx-auto flex w-full max-w-5xl flex-1 flex-col gap-5 px-4 py-8"
        aria-busy="true"
        aria-label="Загрузка статистики"
      >
        <div className="mc-skeleton h-9 w-52" />

        <section className="mc-panel overflow-hidden">
          <div className="mc-head">
            <span className="min-w-0 flex-1 truncate">Рейтинг игроков</span>
          </div>
          <div className="flex flex-col gap-1 p-2">
            <div className="mc-skeleton h-8 w-full" />
            {Array.from({ length: 10 }).map((_, i) => (
              <div key={i} className="mc-skeleton h-9 w-full" />
            ))}
          </div>
        </section>
      </main>
    </div>
  );
}
