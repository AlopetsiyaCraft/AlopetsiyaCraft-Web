import { SkeletonCards, SkeletonPage, SkeletonTitle } from "@/components/skeletons/PageSkeleton";

/** Статистика: заголовок, сводка и графики. */
export default function StatsLoading() {
  return (
    <SkeletonPage>
      <SkeletonTitle />
      <SkeletonCards count={4} className="h-24" />
      <div className="grid grid-cols-1 gap-4 lg:grid-cols-2">
        <div className="mc-panel p-4">
          <div className="mc-skeleton mb-3 h-5 w-40" />
          <div className="mc-skeleton h-56 w-full" />
        </div>
        <div className="mc-panel p-4">
          <div className="mc-skeleton mb-3 h-5 w-40" />
          <div className="flex flex-col gap-2">
            {Array.from({ length: 6 }).map((_, i) => (
              <div key={i} className="mc-skeleton h-8 w-full" />
            ))}
          </div>
        </div>
      </div>
    </SkeletonPage>
  );
}
