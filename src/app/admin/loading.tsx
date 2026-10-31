import { SkeletonCards, SkeletonPage, SkeletonTitle } from "@/components/skeletons/PageSkeleton";

/** Админка: сводка и панели. */
export default function AdminLoading() {
  return (
    <SkeletonPage>
      <SkeletonTitle />
      <SkeletonCards count={4} className="h-20" />
      <div className="grid grid-cols-1 gap-4 lg:grid-cols-2">
        {Array.from({ length: 4 }).map((_, i) => (
          <div key={i} className="mc-panel p-4">
            <div className="mc-skeleton mb-3 h-5 w-40" />
            <div className="mc-skeleton mb-2 h-4 w-full" />
            <div className="mc-skeleton mb-2 h-4 w-5/6" />
            <div className="mc-skeleton h-4 w-2/3" />
          </div>
        ))}
      </div>
    </SkeletonPage>
  );
}
