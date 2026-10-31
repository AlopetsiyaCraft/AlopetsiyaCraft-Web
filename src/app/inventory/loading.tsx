import { SkeletonPage, SkeletonTitle } from "@/components/skeletons/PageSkeleton";

/** Инвентарь: заголовок, показатели и сетка 9×4 + броня/эндер-сундук. */
export default function InventoryLoading() {
  return (
    <SkeletonPage>
      <div className="flex flex-wrap items-end justify-between gap-3">
        <SkeletonTitle />
        <div className="mc-skeleton h-6 w-32" />
      </div>

      <div className="grid grid-cols-2 gap-3 lg:grid-cols-4">
        {Array.from({ length: 4 }).map((_, i) => (
          <div key={i} className="mc-skeleton h-12" />
        ))}
      </div>

      <section className="mc-panel p-4">
        <div className="mc-skeleton mb-2 h-4 w-40" />
        <div className="grid w-full max-w-[420px] grid-cols-9 gap-[3px]">
          {Array.from({ length: 36 }).map((_, i) => (
            <div key={i} className="mc-skeleton aspect-square w-full" />
          ))}
        </div>
      </section>

      <div className="flex flex-wrap items-start gap-8">
        <div className="flex flex-col gap-1.5">
          <div className="mc-skeleton mb-1 h-4 w-32" />
          <div className="flex gap-[3px]">
            {Array.from({ length: 5 }).map((_, i) => (
              <div key={i} className="mc-skeleton h-11 w-11" />
            ))}
          </div>
        </div>
        <div className="flex flex-col gap-[3px]">
          <div className="mc-skeleton mb-1 h-4 w-40" />
          <div className="grid w-full max-w-[420px] grid-cols-9 gap-[3px]">
            {Array.from({ length: 27 }).map((_, i) => (
              <div key={i} className="mc-skeleton aspect-square w-full" />
            ))}
          </div>
        </div>
      </div>
    </SkeletonPage>
  );
}
