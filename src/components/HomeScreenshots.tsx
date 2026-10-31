"use client";

import { useEffect, useState } from "react";
import Link from "next/link";
import { Panel, PanelHead } from "@/components/mc/Panel";
import type { PhotoItem } from "@/lib/profile";

/**
 * «Свежие скриншоты» — мини-галерея 2×2 под достижениями на главной.
 * Клик открывает это фото в полноэкранной галерее (/gallery?photo=id).
 */
export default function HomeScreenshots() {
  const [photos, setPhotos] = useState<PhotoItem[]>([]);
  const [loading, setLoading] = useState(true);
  /** Скелетон только если загрузка затянулась — на localhost без мигания. */
  const [showSkeleton, setShowSkeleton] = useState(false);

  useEffect(() => {
    let cancelled = false;

    (async () => {
      try {
        const res = await fetch("/api/photos?limit=4");
        if (res.ok && !cancelled) {
          setPhotos((await res.json()) as PhotoItem[]);
        }
      } catch (error) {
        console.error("Failed to fetch recent photos:", error);
      } finally {
        if (!cancelled) setLoading(false);
      }
    })();

    return () => {
      cancelled = true;
    };
  }, []);

  useEffect(() => {
    if (!loading) {
      const reset = window.setTimeout(() => setShowSkeleton(false), 0);
      return () => window.clearTimeout(reset);
    }
    const timer = window.setTimeout(() => setShowSkeleton(true), 200);
    return () => window.clearTimeout(timer);
  }, [loading]);

  return (
    <Panel className="overflow-hidden">
      <PanelHead
        title="Свежие скриншоты"
        icon={
          <svg className="h-4 w-4" fill="none" stroke="currentColor" strokeWidth={2.2} viewBox="0 0 24 24">
            <path strokeLinecap="square" d="M4 5h16v14H4zM4 15l4-4 3 3 4-5 5 6M9 9h.01" />
          </svg>
        }
        right={
          <Link
            href="/gallery"
            className="border-2 border-transparent px-1.5 py-0.5 text-[0.6rem] uppercase tracking-[0.06em] text-[var(--text-muted)] transition-colors hover:border-black hover:bg-[var(--hover)] hover:text-[var(--text)]"
          >
            Все →
          </Link>
        }
      />

      <div className="min-h-[120px] p-2">
        {loading ? (
          showSkeleton ? (
            <div className="grid grid-cols-2 gap-2" aria-busy="true" aria-label="Загрузка скриншотов">
              {Array.from({ length: 4 }).map((_, i) => (
                <div key={i} className="mc-skeleton aspect-video w-full rounded-[3px]" />
              ))}
            </div>
          ) : (
            <div className="min-h-[120px]" />
          )
        ) : photos.length === 0 ? (
          <p className="py-6 text-center text-sm text-[var(--text-muted)]">Пока нет скриншотов</p>
        ) : (
          <div className="grid grid-cols-2 gap-2">
            {photos.map((photo) => (
              <Link
                key={photo.id}
                href={`/gallery?photo=${photo.id}`}
                title={photo.caption || photo.originalName}
                className="block overflow-hidden rounded-[4px] border-2 border-black bg-black shadow-[2px_2px_0_rgba(0,0,0,.55)]"
              >
                {/* eslint-disable-next-line @next/next/no-img-element */}
                <img
                  src={photo.thumbUrl || photo.url}
                  alt={photo.caption || "Скриншот"}
                  loading="lazy"
                  decoding="async"
                  className="block aspect-video w-full object-cover"
                  onError={(e) => {
                    const img = e.currentTarget;
                    if (img.dataset.fallback === "1") return;
                    img.dataset.fallback = "1";
                    if (photo.url) img.src = photo.url;
                  }}
                />
              </Link>
            ))}
          </div>
        )}
      </div>
    </Panel>
  );
}
