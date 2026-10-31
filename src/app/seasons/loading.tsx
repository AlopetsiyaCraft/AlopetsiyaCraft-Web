import { SkeletonPage, SkeletonTitle } from "@/components/skeletons/PageSkeleton";

/** Все сезоны: таймлайн карточек. */
export default function SeasonsLoading() {
  return (
    <SkeletonPage>
      <SkeletonTitle />
      <div className="flex flex-col gap-4">
        {Array.from({ length: 3 }).map((_, i) => (
          <div key={i} className="mc-panel overflow-hidden">
            <div className="mc-skeleton h-10 border-0" />
            <div className="flex flex-wrap items-center gap-4 p-4">
              <div className="mc-skeleton h-16 w-16" />
              <div className="min-w-0 flex-1">
                <div className="mc-skeleton mb-2 h-5 w-48" />
                <div className="mc-skeleton h-3 w-full max-w-md" />
              </div>
              <div className="mc-skeleton h-8 w-28" />
            </div>
          </div>
        ))}
      </div>
    </SkeletonPage>
  );
}
