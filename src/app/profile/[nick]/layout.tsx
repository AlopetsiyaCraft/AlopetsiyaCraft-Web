import type { Metadata } from "next";
import { redirect, notFound } from "next/navigation";
import Link from "next/link";
import { auth } from "@/lib/auth";
import { db } from "@/lib/db";
import { nameHistory, seasons, userFrames, users } from "@/lib/db/schema";
import { desc, eq } from "drizzle-orm";
import Header from "@/components/Header";
import HeadViewer from "@/components/HeadViewer";
import NameHistoryBadge from "@/components/NameHistoryBadge";
import ProfileTabs from "@/components/ProfileTabs";
import ProfileHeaderGate from "@/components/ProfileHeaderGate";
import {
  SOCIAL_KEYS,
  SOCIAL_LABELS,
  parseSocials,
  profileBackgroundStyle,
  profileFrameStyle,
  socialHref,
} from "@/lib/profileCustomization";
import { nickStyleCss, titleStyleCss } from "@/lib/cosmetics";

/** Безопасно декодирует ник из URL (например, %D0%90 → А). */
function safeDecodeNick(value: string): string {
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
  params: Promise<{ nick: string }>;
}): Promise<Metadata> {
  const { nick } = await params;
  const decoded = safeDecodeNick(nick);
  const title = `Профиль ${decoded}`;
  const description = `Профиль игрока ${decoded} на Minecraft-сервере АлопецияКрафт`;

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

/**
 * Профиль игрока (VK-стиль, osu-адреса): /profile/<ник> или /profile/<id>.
 * Вкладки: Обзор (/), Стена (/wall), Аудио (/music), Фото (/foto), Друзья (/friends), Внешний вид (/appearance).
 * Профиль видят только зарегистрированные.
 */
export default async function ProfileLayout({
  children,
  params,
}: {
  children: React.ReactNode;
  params: Promise<{ nick: string }>;
}) {
  const { nick } = await params;
  const session = await auth();
  if (!session?.user?.id) {
    redirect(`/auth/login?callbackUrl=${encodeURIComponent(`/profile/${encodeURIComponent(nick)}`)}`);
  }

  const me = await db
    .select({ id: users.id, name: users.nickname, skinUrl: users.skinUrl, bld: users.bld })
    .from(users)
    .where(eq(users.id, parseInt(session.user.id, 10)))
    .get();
  if (!me) redirect("/auth/login");

  // /profile/friends из шапки → своя вкладка «Друзья»
  if (nick === "friends") redirect(`/profile/${encodeURIComponent(me.name)}/friends`);

  let target = await db.select().from(users).where(eq(users.nickname, nick)).get();
  if (!target && /^\d+$/.test(nick)) {
    target = await db.select().from(users).where(eq(users.id, parseInt(nick, 10))).get();
    if (target) redirect(`/profile/${encodeURIComponent(target.nickname)}`);
  }
  if (!target) notFound();

  const [allSeasons, names, frames] = await Promise.all([
    db.select().from(seasons).orderBy(desc(seasons.number)).all(),
    db
      .select()
      .from(nameHistory)
      .where(eq(nameHistory.userId, target.id))
      .orderBy(desc(nameHistory.createdAt))
      .all(),
    db
      .select({ frameId: userFrames.frameId })
      .from(userFrames)
      .where(eq(userFrames.userId, target.id))
      .all(),
  ]);

  const seenNames = new Set<string>();
  const previousNames = names.filter((n) => {
    const key = n.nickname.toLowerCase();
    if (key === target.nickname.toLowerCase() || seenNames.has(key)) return false;
    seenNames.add(key);
    return true;
  });
  const isOwn = target.id === me.id;
  const socials = parseSocials(target.socials);
  const nickStyle = nickStyleCss(target.nickStyle, target.nickColor);
  const unlockedFrameIds = new Set(frames.map((f) => f.frameId));
  const activeFrame =
    target.profileFrame && unlockedFrameIds.has(target.profileFrame)
      ? target.profileFrame
      : null;
  const backgroundStyle = target.profileBgImage
    ? {
        backgroundImage: `url("${target.profileBgImage}")`,
        backgroundSize: "cover",
        backgroundPosition: "center",
      }
    : profileBackgroundStyle(target.profileBg);
  const hasCustomBackground =
    !!target.profileBgImage || Object.keys(backgroundStyle).length > 0;
  const frameStyle = profileFrameStyle(activeFrame);

  return (
    <div className="flex min-h-screen flex-col bg-[var(--bg)]">
      <Header
        seasons={allSeasons}
        user={{ name: me.name, skinUrl: me.skinUrl, bld: me.bld }}
        isLoggedIn={!!session}
      />

      <main className="mx-auto flex w-full max-w-5xl flex-1 flex-col gap-5 px-4 pt-8 pb-[calc(7rem+var(--tg-safe-bottom,0px))] sm:p-8">
        <ProfileHeaderGate baseHref={`/profile/${encodeURIComponent(target.nickname)}`}>
        <div className="mc-panel overflow-hidden">
          {/* Пиксельный баннер */}
          <div
            className={`h-[11.5rem] border-b-2 border-black sm:h-[17rem] ${
              hasCustomBackground ? "" : "mc-hero-bg"
            }`}
            style={backgroundStyle}
          />

          <div className="px-4 pb-5 sm:px-6">
            <div className="flex flex-col gap-4 sm:flex-row sm:items-start">
              <div className="relative -mt-12 shrink-0 sm:-mt-14">
                {target.skinUrl ? (
                  <div
                    className="h-24 w-24 overflow-hidden border-2 border-black bg-[var(--bg)] shadow-[3px_3px_0_rgba(0,0,0,.55)] sm:h-28 sm:w-28"
                    style={frameStyle}
                  >
                    <HeadViewer skinUrl={target.skinUrl} size={112} />
                  </div>
                ) : (
                  <div
                    className="flex h-24 w-24 items-center justify-center border-2 border-black bg-[var(--bg-alt)] px-1 text-center text-[0.65rem] text-[var(--text-muted)] shadow-[3px_3px_0_rgba(0,0,0,.55)] sm:h-28 sm:w-28"
                    style={frameStyle}
                  >
                    Нет скина
                  </div>
                )}
              </div>

              <div className="min-w-0 flex-1 sm:pt-2">
                <div className="mb-1 flex flex-wrap items-center gap-2">
                  {target.title && (
                    <span
                      className="mc-chip text-[0.65rem] text-[var(--mc-gold)]"
                      style={titleStyleCss(target.titlePayload)}
                    >
                      [{target.title}]
                    </span>
                  )}
                  <h1 className="mc-title text-2xl sm:text-3xl" style={nickStyle}>
                    {target.nickname}
                  </h1>
                  <NameHistoryBadge names={previousNames} />
                </div>
                <div className="flex flex-wrap items-center gap-2">
                  <span className="mc-chip text-[0.6rem] text-[var(--mc-green-light)]">
                    {target.role === "admin" ? "Администратор" : "Игрок"}
                  </span>
                  <span className="mc-chip text-[0.6rem] text-[var(--text-secondary)]">
                    с {new Date(target.createdAt).toLocaleDateString("ru-RU")}
                  </span>
                </div>
                {Object.keys(socials).length > 0 && (
                  <div className="mt-3 flex flex-wrap gap-1.5">
                    {SOCIAL_KEYS.map((key) => {
                      const value = socials[key];
                      if (!value) return null;
                      const href = socialHref(key, value);
                      const label = SOCIAL_LABELS[key];
                      return href ? (
                        <a
                          key={key}
                          href={href}
                          target="_blank"
                          rel="noopener noreferrer"
                          className="mc-chip text-[0.6rem] text-[var(--mc-green-light)] hover:bg-[var(--hover)]"
                        >
                          {label}
                        </a>
                      ) : (
                        <span
                          key={key}
                          className="mc-chip text-[0.6rem] text-[var(--text-secondary)]"
                        >
                          {label}: {value}
                        </span>
                      );
                    })}
                  </div>
                )}
              </div>

              {isOwn && (
                <Link href="/profile/settings" className="mc-btn mc-btn-primary self-start py-1.5 text-xs sm:mt-2">
                  <svg className="h-3.5 w-3.5" fill="none" stroke="currentColor" strokeWidth={2.4} viewBox="0 0 24 24">
                    <path strokeLinecap="square" d="M12 20h9M16.5 3.5a2.1 2.1 0 013 3L7 19l-4 1 1-4z" />
                  </svg>
                  Изменить профиль
                </Link>
              )}
            </div>
          </div>
        </div>
        </ProfileHeaderGate>

        <ProfileTabs
          baseHref={`/profile/${encodeURIComponent(target.nickname)}`}
          settingsHref={
            isOwn ? `/profile/${encodeURIComponent(target.nickname)}?edit=1` : undefined
          }
        />

        {children}
      </main>
    </div>
  );
}