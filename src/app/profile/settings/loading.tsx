import { SkeletonPage, SkeletonTitle } from "@/components/skeletons/PageSkeleton";

/** Настройки аккаунта: формы и превью. */
export default function SettingsLoading() {
  return (
    <SkeletonPage>
      <SkeletonTitle />
      {Array.from({ length: 3 }).map((_, i) => (
        <div key={i} className="mc-panel p-4">
          <div className="mc-skeleton mb-3 h-9 w-48 border-0" />
          <div className="mc-skeleton mb-2 h-10 w-full max-w-md" />
          <div className="mc-skeleton h-9 w-36" />
        </div>
      ))}
    </SkeletonPage>
  );
}
