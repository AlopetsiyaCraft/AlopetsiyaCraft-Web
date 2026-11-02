/** Скелетон /gallery: шапка, табы сезонов и сетка кадров. */
export default function GalleryLoading() {
  return (
    <div className="flex min-h-screen flex-col bg-[var(--bg)]">
      <div className="mc-grass-line" />
      <div className="border-b-2 border-black bg-[var(--bg-alt)]">
        <div className="mx-auto flex max-w-7xl items-center justify-between gap-3 px-4 py-3">
          <div className="mc-skeleton h-8 w-36" />
          <div className="mc-skeleton hidden h-7 w-64 lg:block" />
        </div>
      </div>

      <main className="mx-auto flex w-full max-w-7xl flex-1 flex-col gap-5 px-4 py-8">
        <div className="mc-skeleton h-9 w-44" />

        <div className="flex gap-1" aria-hidden>
          <div className="mc-skeleton h-8 w-24" />
          <div className="mc-skeleton h-8 w-20" />
          <div className="mc-skeleton h-8 w-20" />
        </div>

        <div
          className="grid grid-cols-1 gap-4 sm:grid-cols-2 lg:grid-cols-3"
          aria-busy="true"
          aria-label="Загрузка фотографий"
        >
          {Array.from({ length: 6 }).map((_, i) => (
            <div key={i} className="mc-panel-flat p-1.5 shadow-[4px_4px_0_rgba(0,0,0,.55)]">
              <div className="mc-skeleton aspect-video w-full" />
            </div>
          ))}
        </div>
      </main>
    </div>
  );
}
