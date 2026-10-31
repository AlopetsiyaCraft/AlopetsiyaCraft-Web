import { SkeletonPage, SkeletonTitle } from "@/components/skeletons/PageSkeleton";

/** Маркет: фильтры и список лотов. */
export default function MarketLoading() {
  return (
    <SkeletonPage>
      <SkeletonTitle />

      <div className="mc-panel-flat flex flex-wrap gap-2 p-2.5">
        <div className="mc-skeleton h-9 min-w-[180px] flex-1" />
        {Array.from({ length: 3 }).map((_, i) => (
          <div key={i} className="mc-skeleton h-9 w-28" />
        ))}
      </div>

      <div className="flex flex-col gap-2">
        {Array.from({ length: 6 }).map((_, i) => (
          <div key={i} className="mc-panel flex flex-wrap items-center gap-3 p-3">
            <div className="mc-skeleton h-10 w-10" />
            <div className="min-w-0 flex-1">
              <div className="mc-skeleton mb-2 h-4 w-1/3" />
              <div className="mc-skeleton h-3 w-1/2" />
            </div>
            <div className="mc-skeleton h-8 w-24" />
          </div>
        ))}
      </div>
    </SkeletonPage>
  );
}
