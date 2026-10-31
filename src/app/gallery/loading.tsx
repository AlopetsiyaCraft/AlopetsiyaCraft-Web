import { SkeletonPage, SkeletonTitle } from "@/components/skeletons/PageSkeleton";

/** Галерея: заголовок, табы сезонов и сетка «отпечатков». */
export default function GalleryLoading() {
  return (
    <SkeletonPage>
      <SkeletonTitle />
      <div className="mc-panel-flat flex flex-wrap gap-1 p-1.5">
        {Array.from({ length: 5 }).map((_, i) => (
          <div key={i} className="mc-skeleton h-8 w-24" />
        ))}
      </div>
      <div className="grid grid-cols-1 gap-4 sm:grid-cols-2 lg:grid-cols-3">
        {Array.from({ length: 6 }).map((_, i) => (
          <div
            key={i}
            className="rounded-[6px] border-2 border-black bg-[var(--card-alt)] p-1.5 shadow-[4px_4px_0_rgba(0,0,0,.55)]"
          >
            <div className="mc-skeleton aspect-video w-full rounded-[3px]" />
          </div>
        ))}
      </div>
    </SkeletonPage>
  );
}
