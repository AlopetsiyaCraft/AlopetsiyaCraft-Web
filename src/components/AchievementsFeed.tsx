"use client";

import { useEffect, useMemo, useState } from "react";
import PlayerHead from "@/components/mc/PlayerHead";
import { Panel, PanelHead } from "@/components/mc/Panel";

interface Achievement {
  id: number;
  nickname: string;
  advancementId: string;
  title: string;
  description: string | null;
  frame: "task" | "goal" | "challenge";
  icon: string;
  createdAt: number;
  skinUrl: string | null;
}

/** Цвет рамки достижения: task — зелёная, goal — жёлтая, challenge — фиолетовая. */
const FRAME_COLORS: Record<Achievement["frame"], string> = {
  task: "var(--mc-green-light)",
  goal: "var(--mc-gold)",
  challenge: "#a855f7",
};

/** Минимум карточек в одной половине ленты: чтобы она всегда была шире блока. */
const MIN_LANE_CARDS = 7;

/** Иконка предмета-достижения через рендерер ванильных ассетов. */
function AchievementIcon({ icon }: { icon: string }) {
  const [failed, setFailed] = useState(false);
  const [namespace, ...rest] = icon.split(":");
  const path = rest.join("/");
  const url =
    namespace && path
      ? `/api/mc-icon/${encodeURIComponent(namespace)}/${path
          .split("/")
          .filter(Boolean)
          .map(encodeURIComponent)
          .join("/")}`
      : null;

  if (!url || failed) {
    return (
      <svg className="h-4 w-4 text-[var(--mc-gold)]" fill="none" stroke="currentColor" strokeWidth={2} viewBox="0 0 24 24" aria-hidden>
        <path strokeLinecap="square" d="M8 21h8m-4-4v4M12 3l2.5 5.5L20 9l-4 4 1 6-5-3-5 3 1-6-4-4 5.5-.5z" />
      </svg>
    );
  }

  return (
    // eslint-disable-next-line @next/next/no-img-element
    <img
      src={url}
      alt=""
      className="h-5 w-5 object-contain"
      style={{ imageRendering: "pixelated" }}
      loading="lazy"
      onError={() => setFailed(true)}
    />
  );
}

function AchievementCard({ achievement }: { achievement: Achievement }) {
  const color = FRAME_COLORS[achievement.frame];
  return (
    <div
      title={achievement.description ?? achievement.title}
      className="mc-panel-flat flex w-[224px] shrink-0 items-center gap-2 border-l-4 px-2 py-1.5"
      style={{ borderLeftColor: color }}
    >
      <PlayerHead
        skinUrl={achievement.skinUrl}
        nickname={achievement.nickname}
        size={26}
      />
      <div className="min-w-0 flex-1">
        <div className="truncate text-[0.68rem] font-semibold leading-tight" style={{ color }}>
          {achievement.nickname}
        </div>
        <div className="truncate text-xs leading-tight text-[var(--text-secondary)]">
          {achievement.title}
        </div>
      </div>
      <span className="flex h-7 w-7 shrink-0 items-center justify-center border border-black bg-[var(--bg)]">
        <AchievementIcon icon={achievement.icon} />
      </span>
    </div>
  );
}

/** Одна половина ленты повторяется, чтобы прокрутка была бесшовной. */
function fillLane(items: Achievement[]): Achievement[] {
  if (items.length === 0) return [];
  const repeats = Math.max(1, Math.ceil(MIN_LANE_CARDS / items.length));
  const lane: Achievement[] = [];
  for (let i = 0; i < repeats; i++) lane.push(...items);
  return lane;
}

/**
 * Лента достижений как «атака» в Undertale: две дорожки карточек едут
 * навстречу друг другу. Наведение/фокус ставят прокрутку на паузу,
 * при prefers-reduced-motion лента просто прокручивается вручную.
 */
function Lane({
  items,
  direction,
  duration,
}: {
  items: Achievement[];
  direction: "left" | "right";
  duration: number;
}) {
  if (items.length === 0) return null;
  const half = fillLane(items);

  return (
    <div className="mc-marquee relative">
      <div
        className={`mc-marquee-track ${
          direction === "left" ? "mc-marquee-left" : "mc-marquee-right"
        }`}
        style={{ animationDuration: `${duration}s` }}
      >
        {[0, 1].map((copy) => (
          <div key={copy} className="mc-marquee-group" aria-hidden={copy === 1}>
            {half.map((achievement, index) => (
              <AchievementCard
                key={`${copy}-${achievement.id}-${index}`}
                achievement={achievement}
              />
            ))}
          </div>
        ))}
      </div>
    </div>
  );
}

export default function AchievementsFeed() {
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

  // Дорожки чередуют достижения, чтобы в обеих были свежие и разные.
  const [laneA, laneB] = useMemo(() => {
    const a: Achievement[] = [];
    const b: Achievement[] = [];
    achievements.forEach((achievement, index) => {
      (index % 2 === 0 ? a : b).push(achievement);
    });
    return [a, b];
  }, [achievements]);

  return (
    <Panel className="overflow-hidden">
      <PanelHead
        title="Достижения"
        icon={
          <svg className="h-4 w-4" fill="none" stroke="currentColor" strokeWidth={2.2} viewBox="0 0 24 24">
            <path strokeLinecap="square" d="M8 21h8m-4-4v4M12 3l2.5 5.5L20 9l-4 4 1 6-5-3-5 3 1-6-4-4 5.5-.5z" />
          </svg>
        }
        right={<span className="mc-chip text-[0.6rem]">live</span>}
      />

      <div className="min-h-[128px]">
        {loading ? (
          showSkeleton ? (
            <div className="flex flex-col gap-1.5 py-2" aria-busy="true" aria-label="Загрузка достижений">
              {[0, 1].map((lane) => (
                <div key={lane} className="overflow-hidden px-2">
                  <div className="flex gap-2">
                    {Array.from({ length: 5 }).map((_, i) => (
                      <div key={i} className="mc-skeleton h-[46px] w-[252px] shrink-0" />
                    ))}
                  </div>
                </div>
              ))}
            </div>
          ) : (
            <div className="min-h-[128px]" />
          )
        ) : achievements.length === 0 ? (
          <div className="py-8 text-center text-sm text-[var(--text-muted)]">
            Пока нет достижений
          </div>
        ) : (
          <div className="flex flex-col gap-1.5 py-2">
            <Lane items={laneA} direction="left" duration={58} />
            <Lane items={laneB} direction="right" duration={66} />
          </div>
        )}
      </div>
    </Panel>
  );
}
