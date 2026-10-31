import { auth } from "@/lib/auth";
import { desc, eq } from "drizzle-orm";
import { db } from "@/lib/db";
import { seasons, users } from "@/lib/db/schema";
import Header from "@/components/Header";
import HomeScreenshots from "@/components/HomeScreenshots";
import HomeTopPlayers from "@/components/HomeTopPlayers";
import HomeRecentPurchases from "@/components/HomeRecentPurchases";
import HomeCurrentSeason from "@/components/HomeCurrentSeason";

export const metadata = {
  title: "Варианты блоков для главной",
};

const BLOCKS = [
  {
    n: 1,
    title: "Свежие скриншоты",
    note: "Мини-галерея 2×2: последние фото, клик открывает в галерее.",
    current: false,
  },
  {
    n: 2,
    title: "Больше всех в игре",
    note: "Пять игроков с наибольшим временем в игре — головы, места, часы.",
    current: false,
  },
  {
    n: 3,
    title: "Последние покупки",
    note: "Кто что купил в магазине: ник, товар, цена и когда.",
    current: false,
  },
  {
    n: 4,
    title: "Текущий сезон",
    note: "Карточка активного сезона: номер, название, старт, сколько идёт и суммарный наигрыш всех игроков. Стоит на главной.",
    current: true,
  },
] as const;

/** Тестовая страница: четыре кандидата в правую колонку главной. */
export default async function HomeBlocksDemoPage() {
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

      <main className="mx-auto w-full max-w-5xl flex-1 px-4 py-8">
        <h1 className="mc-title text-3xl">Чем заполнить правую колонку</h1>
        <p className="mt-1 max-w-2xl text-sm text-[var(--text-secondary)]">
          Четыре варианта блока под «Игроками» и «Достижениями». Все панели показаны
          в той же ширине, что и на главной (400 px). Посмотрите и скажите номер.
        </p>

        <div className="mt-6 grid grid-cols-1 gap-8 md:grid-cols-2">
          {BLOCKS.map((block) => (
            <section key={block.n} className="min-w-0">
              <div className="mb-2 flex items-baseline gap-2">
                <h2 className="mc-title text-lg">
                  {block.n}. {block.title}
                </h2>
                {block.current && (
                  <span className="mc-chip text-[0.55rem] text-[var(--mc-green-light)]">
                    сейчас на главной
                  </span>
                )}
              </div>
              <p className="mb-3 min-h-[2.5rem] text-xs text-[var(--text-muted)]">{block.note}</p>

              <div className="w-full max-w-[400px]">
                {block.n === 1 && <HomeScreenshots />}
                {block.n === 2 && <HomeTopPlayers />}
                {block.n === 3 && <HomeRecentPurchases />}
                {block.n === 4 && <HomeCurrentSeason />}
              </div>
            </section>
          ))}
        </div>
      </main>
    </div>
  );
}
