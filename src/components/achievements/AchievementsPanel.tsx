"use client";

import { useEffect, useState } from "react";
import { Panel, PanelHead } from "@/components/mc/Panel";
import AchievementTicker, { type Achievement } from "./AchievementTicker";

/** Загружает последние достижения (с русскими названиями из API). */
export function useAchievements() {
  const [achievements, setAchievements] = useState<Achievement[]>([]);
  const [loading, setLoading] = useState(true);
  /** Скелетон только если загрузка затянулась — на быстром localhost не мигает. */
  const [showSkeleton, setShowSkeleton] = useState(false);

  useEffect(() => {
    let cancelled = false;

    async function load() {
      try {
        const res = await fetch("/api/achievements/latest?limit=24");
        if (res.ok && !cancelled) {
          setAchievements((await res.json()) as Achievement[]);
        }
      } catch (error) {
        console.error("Failed to fetch achievements:", error);
      } finally {
        if (!cancelled) setLoading(false);
      }
    }

    void load();
    const interval = window.setInterval(() => void load(), 60_000);
    return () => {
      cancelled = true;
      window.clearInterval(interval);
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

  return { achievements, loading, showSkeleton };
}

const HEAD_ICON = (
  <svg className="h-4 w-4" fill="none" stroke="currentColor" strokeWidth={2.2} viewBox="0 0 24 24">
    <path strokeLinecap="square" d="M8 21h8m-4-4v4M12 3l2.5 5.5L20 9l-4 4 1 6-5-3-5 3 1-6-4-4 5.5-.5z" />
  </svg>
);

/** Панель «Достижения» без загрузки данных — удобно для тестовых страниц. */
export function AchievementsPanelView({
  achievements,
  loading,
  showSkeleton,
  lanes = 2,
  showIcons = true,
  className = "",
}: {
  achievements: Achievement[];
  loading: boolean;
  showSkeleton: boolean;
  lanes?: number;
  showIcons?: boolean;
  className?: string;
}) {
  const laneCount = Math.min(Math.max(Math.round(lanes), 1), 4);
  const bodyMinHeight = laneCount * 54 + 8;

  return (
    <Panel className={`overflow-hidden ${className}`}>
      <PanelHead title="Достижения" icon={HEAD_ICON} />

      <div style={{ minHeight: bodyMinHeight }}>
        {loading ? (
          showSkeleton ? (
            <div className="flex flex-col gap-1.5 py-2" aria-busy="true" aria-label="Загрузка достижений">
              {Array.from({ length: laneCount }).map((_, lane) => (
                <div key={lane} className="overflow-hidden px-2">
                  <div className="flex gap-2">
                    {Array.from({ length: 5 }).map((_, i) => (
                      <div key={i} className="mc-skeleton h-[46px] w-[224px] shrink-0" />
                    ))}
                  </div>
                </div>
              ))}
            </div>
          ) : (
            <div style={{ minHeight: bodyMinHeight }} />
          )
        ) : achievements.length === 0 ? (
          <div className="py-8 text-center text-sm text-[var(--text-muted)]">
            Пока нет достижений
          </div>
        ) : (
          <AchievementTicker achievements={achievements} lanes={laneCount} showIcons={showIcons} />
        )}
      </div>
    </Panel>
  );
}

/** Готовая панель для главной: сама загружает достижения. */
export default function AchievementsPanel({
  lanes = 2,
  showIcons = true,
  className = "",
}: {
  lanes?: number;
  showIcons?: boolean;
  className?: string;
}) {
  const data = useAchievements();
  return (
    <AchievementsPanelView
      achievements={data.achievements}
      loading={data.loading}
      showSkeleton={data.showSkeleton}
      lanes={lanes}
      showIcons={showIcons}
      className={className}
    />
  );
}
