"use client";

import { useState } from "react";
import { achievementIconUrl } from "@/lib/achievementIcon";

/** Иконка предмета достижения; если её нет — звезда. */
export default function AchievementIcon({
  icon,
  className = "h-5 w-5",
}: {
  icon: string | null | undefined;
  className?: string;
}) {
  const [failed, setFailed] = useState(false);
  const url = achievementIconUrl(icon);
  if (!url || failed) {
    return (
      <svg
        className={className}
        fill="none"
        stroke="currentColor"
        strokeWidth={2}
        viewBox="0 0 24 24"
        aria-hidden
      >
        <path
          strokeLinecap="square"
          d="M8 21h8m-4-4v4M12 3l2.5 5.5L20 9l-4 4 1 6-5-3-5 3 1-6-4-4 5.5-.5z"
        />
      </svg>
    );
  }
  return (
    // eslint-disable-next-line @next/next/no-img-element
    <img
      src={url}
      alt=""
      className={`${className} object-contain`}
      style={{ imageRendering: "pixelated" }}
      loading="eager"
      onError={() => setFailed(true)}
    />
  );
}
