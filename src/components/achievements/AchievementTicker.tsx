"use client";

import { useMemo, useState } from "react";
import PlayerHead from "@/components/mc/PlayerHead";

export interface Achievement {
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

function AchievementCard({
  achievement,
  showIcon,
}: {
  achievement: Achievement;
  showIcon: boolean;
}) {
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
      {showIcon && (
        <span className="flex h-7 w-7 shrink-0 items-center justify-center border border-black bg-[var(--bg)]">
          <AchievementIcon icon={achievement.icon} />
        </span>
      )}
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
 * Одна дорожка карточек. direction задаёт сторону движения,
 * duration — скорость (секунды на полный круг).
 */
function Lane({
  items,
  direction,
  duration,
  showIcons,
}: {
  items: Achievement[];
  direction: "left" | "right";
  duration: number;
  showIcons: boolean;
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
                showIcon={showIcons}
              />
            ))}
          </div>
        ))}
      </div>
    </div>
  );
}

/**
 * Лента достижений как «атака» в Undertale: несколько дорожек карточек
 * едут навстречу друг другу. Наведение/фокус ставят прокрутку на паузу,
 * при prefers-reduced-motion лента прокручивается вручную.
 */
export default function AchievementTicker({
  achievements,
  lanes = 2,
  showIcons = true,
}: {
  achievements: Achievement[];
  /** Сколько дорожек: 2, 3 или 4. */
  lanes?: number;
  /** Показывать иконки предметов справа. */
  showIcons?: boolean;
}) {
  const laneCount = Math.min(Math.max(Math.round(lanes), 1), 4);

  const laneItems = useMemo(() => {
    const buckets: Achievement[][] = Array.from({ length: laneCount }, () => []);
    achievements.forEach((achievement, index) => {
      buckets[index % laneCount].push(achievement);
    });
    return buckets;
  }, [achievements, laneCount]);

  return (
    <div className="flex flex-col gap-1.5 py-2">
      {laneItems.map((items, index) => (
        <Lane
          key={index}
          items={items}
          direction={index % 2 === 0 ? "left" : "right"}
          duration={90 + index * 12}
          showIcons={showIcons}
        />
      ))}
    </div>
  );
}
