"use client";

import {
  AchievementsPanelView,
  useAchievements,
} from "@/components/achievements/AchievementsPanel";

/**
 * Четыре варианта ленты на одной странице. Данные загружаются один раз,
 * чтобы все панели показывали одно и то же.
 */
export default function AchievementsDemo() {
  const data = useAchievements();
  const panel = {
    achievements: data.achievements,
    loading: data.loading,
    showSkeleton: data.showSkeleton,
  };

  return (
    <div className="mt-6 flex flex-col gap-10">
      <section>
        <h2 className="mc-title text-xl">1. Широкая лента</h2>
        <p className="mb-3 mt-1 text-sm text-[var(--text-muted)]">
          Две дорожки, с иконками предметов, на всю ширину страницы — как атака Flowey.
        </p>
        <AchievementsPanelView {...panel} lanes={2} showIcons />
      </section>

      <div className="grid grid-cols-1 gap-8 lg:grid-cols-3">
        <section>
          <h2 className="mc-title text-xl">2. Три дорожки</h2>
          <p className="mb-3 mt-1 text-sm text-[var(--text-muted)]">
            В ширину правой колонки главной, с иконками.
          </p>
          <AchievementsPanelView {...panel} lanes={3} showIcons />
        </section>

        <section>
          <h2 className="mc-title text-xl">3. Без иконок</h2>
          <p className="mb-3 mt-1 text-sm text-[var(--text-muted)]">
            Только голова, ник и название достижения.
          </p>
          <AchievementsPanelView {...panel} lanes={2} showIcons={false} />
        </section>

        <section>
          <h2 className="mc-title text-xl">4. Четыре дорожки</h2>
          <p className="mb-3 mt-1 text-sm text-[var(--text-muted)]">
            В ширину правой колонки главной, с иконками.
          </p>
          <AchievementsPanelView {...panel} lanes={4} showIcons />
        </section>
      </div>
    </div>
  );
}
