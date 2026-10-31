import { SkeletonPage, SkeletonTitle } from "@/components/skeletons/PageSkeleton";

/** Магазин: категории и карточки товаров. */
export default function ShopLoading() {
  return (
    <SkeletonPage>
      <SkeletonTitle />
      <div className="mc-panel-flat flex flex-wrap gap-1 p-1.5">
        {Array.from({ length: 4 }).map((_, i) => (
          <div key={i} className="mc-skeleton h-8 w-28" />
        ))}
      </div>
      <div className="grid grid-cols-1 gap-4 sm:grid-cols-2 lg:grid-cols-3">
        {Array.from({ length: 6 }).map((_, i) => (
          <div key={i} className="mc-panel p-4">
            <div className="mb-3 flex items-start gap-3">
              <div className="mc-skeleton h-12 w-12" />
              <div className="flex-1">
                <div className="mc-skeleton mb-2 h-4 w-3/4" />
                <div className="mc-skeleton h-3 w-1/2" />
              </div>
            </div>
            <div className="mc-skeleton mb-3 h-10 w-full" />
            <div className="mc-skeleton h-8 w-28" />
          </div>
        ))}
      </div>
    </SkeletonPage>
  );
}
