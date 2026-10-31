import { SkeletonCards, SkeletonPage, SkeletonTitle } from "@/components/skeletons/PageSkeleton";

/** Кошелёк: балансы и история. */
export default function WalletLoading() {
  return (
    <SkeletonPage>
      <SkeletonTitle />
      <SkeletonCards count={2} className="h-24" />
      <div className="grid grid-cols-1 gap-4 lg:grid-cols-2">
        <div className="mc-panel p-4">
          <div className="mc-skeleton mb-3 h-5 w-40" />
          <div className="mc-skeleton mb-2 h-10 w-full" />
          <div className="mc-skeleton h-9 w-32" />
        </div>
        <div className="mc-panel p-4">
          <div className="mc-skeleton mb-3 h-5 w-40" />
          {Array.from({ length: 5 }).map((_, i) => (
            <div key={i} className="mc-skeleton mb-2 h-8 w-full" />
          ))}
        </div>
      </div>
    </SkeletonPage>
  );
}
