import { auth } from "@/lib/auth";
import { desc, eq } from "drizzle-orm";
import { db } from "@/lib/db";
import { seasons, users } from "@/lib/db/schema";
import Header from "@/components/Header";
import AchievementsDemo from "./AchievementsDemo";

export const metadata = {
  title: "Варианты ленты достижений",
};

/** Тестовая страница: четыре варианта ленты достижений для выбора. */
export default async function AchievementsDemoPage() {
  const session = await auth();

  const [allSeasons, viewer] = await Promise.all([
    db.select().from(seasons).orderBy(desc(seasons.number)).all(),
    session?.user?.id
      ? db
          .select({ name: users.nickname, skinUrl: users.skinUrl, bld: users.bld })
          .from(users)
          .where(eq(users.id, parseInt(session.user.id, 10)))
          .get()
      : Promise.resolve(null),
  ]);

  return (
    <div className="flex min-h-screen flex-col bg-[var(--bg)]">
      <Header
        seasons={allSeasons}
        user={viewer ? { name: viewer.name, skinUrl: viewer.skinUrl, bld: viewer.bld } : undefined}
        isLoggedIn={!!session}
      />

      <main className="mx-auto w-full max-w-7xl flex-1 px-4 py-8">
        <h1 className="mc-title text-3xl">Варианты ленты достижений</h1>
        <p className="mt-1 max-w-2xl text-sm text-[var(--text-secondary)]">
          Тестовая страница. На главной сейчас широкая лента (две дорожки,
          с иконками) над картой и игроками. Посмотрите все четыре варианта
          и скажите, какой оставить.
        </p>

        <AchievementsDemo />
      </main>
    </div>
  );
}
