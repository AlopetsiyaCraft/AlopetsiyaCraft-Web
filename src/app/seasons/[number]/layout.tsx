import type { Metadata } from "next";
import { db } from "@/lib/db";
import { seasons, users } from "@/lib/db/schema";
import { eq, desc } from "drizzle-orm";
import { notFound } from "next/navigation";
import { auth } from "@/lib/auth";
import Header from "@/components/Header";
import SeasonTabs from "@/components/SeasonTabs";

/** Безопасно декодирует сегмент URL, не падая на битых %-последовательностях. */
function safeDecode(value: string): string {
  try {
    return decodeURIComponent(value);
  } catch {
    return value;
  }
}

/** Метаданные для превью ссылки в Telegram/Discord. */
export async function generateMetadata({
  params,
}: {
  params: Promise<{ number: string }>;
}): Promise<Metadata> {
  const { number } = await params;
  const seasonNumber = safeDecode(number);
  const title = `Сезон ${seasonNumber}`;
  const description = `Сезон ${seasonNumber} Minecraft-сервера АлопецияКрафт: итоги, скриншоты, карта и чат.`;

  return {
    title,
    description,
    openGraph: {
      title,
      description,
      images: [{ url: "/og.png", width: 1200, height: 630, alt: "АлопецияКрафт" }],
    },
  };
}

export default async function SeasonLayout({
  children,
  params,
}: {
  children: React.ReactNode;
  params: Promise<{ number: string }>;
}) {
  const { number } = await params;
  const seasonNumber = parseInt(number);

  if (isNaN(seasonNumber)) {
    notFound();
  }

  const season = await db
    .select()
    .from(seasons)
    .where(eq(seasons.number, seasonNumber))
    .get();

  if (!season) {
    notFound();
  }

  const allSeasons = await db.select().from(seasons).orderBy(desc(seasons.number)).all();

  const session = await auth();
  let user = null;
  if (session?.user?.id) {
    user = await db
      .select({ name: users.nickname, skinUrl: users.skinUrl, bld: users.bld })
      .from(users)
      .where(eq(users.id, parseInt(session.user.id)))
      .get();
  }

  const tabs = [
    { name: "Итоги", href: `/seasons/${seasonNumber}/results` },
    { name: "Карта", href: `/seasons/${seasonNumber}/map` },
    { name: "Фото", href: `/seasons/${seasonNumber}/screenshots` },
    { name: "Чат", href: `/seasons/${seasonNumber}/chat` },
    { name: "Сборка", href: `/seasons/${seasonNumber}/build` },
  ];

  return (
    <div className="min-h-screen bg-[var(--bg)]">
      <Header
        seasons={allSeasons}
        user={user ? { name: user.name, skinUrl: user.skinUrl, bld: user.bld } : undefined}
        isLoggedIn={!!session}
      />

      <main className="max-w-7xl mx-auto px-4 py-8">
        <div className="mb-8">
          <div className="text-sm text-[var(--mc-green)] mb-1">Сезон {season.number}</div>
          <h1 className="mc-title text-3xl sm:text-4xl">{season.name}</h1>
        </div>

        <SeasonTabs tabs={tabs} />

        {children}
      </main>
    </div>
  );
}
