import { redirect } from "next/navigation";
import Link from "next/link";
import { auth } from "@/lib/auth";
import { db } from "@/lib/db";
import { achievements, userFrames, users } from "@/lib/db/schema";
import { desc, eq } from "drizzle-orm";
import Header from "@/components/Header";
import { db as dbAll } from "@/lib/db";
import { seasons } from "@/lib/db/schema";
import { parseFeaturedAchievements, parseSocials } from "@/lib/profileCustomization";
import { localizeAdvancement } from "@/lib/advancementLang";
import { loadPetCollection } from "@/lib/pets";
import PetCollection from "@/components/PetCollection";
import SettingsForm from "./SettingsForm";
import ProfileCustomizationForm from "./ProfileCustomizationForm";
import ProfileCosmeticsForm from "./ProfileCosmeticsForm";
import DiscordLinkCard from "./DiscordLinkCard";

export default async function SettingsPage({
  searchParams,
}: {
  searchParams: Promise<{ discord?: string }>;
}) {
  const params = await searchParams;
  const session = await auth();

  if (!session?.user?.id) {
    redirect("/auth/login");
  }

  const user = await db
    .select()
    .from(users)
    .where(eq(users.id, parseInt(session.user.id)))
    .get();

  if (!user) {
    redirect("/auth/login");
  }

  const allSeasons = await dbAll.select().from(seasons).all();
  const pets = await loadPetCollection(user.id);

  const myAchievements = await db
    .select({
      id: achievements.id,
      title: achievements.title,
      description: achievements.description,
      advancementId: achievements.advancementId,
      icon: achievements.icon,
      frame: achievements.frame,
      createdAt: achievements.createdAt,
    })
    .from(achievements)
    .where(eq(achievements.nickname, user.nickname))
    .orderBy(desc(achievements.createdAt))
    .limit(50)
    .all();

  const myFrames = await db
    .select({ frameId: userFrames.frameId })
    .from(userFrames)
    .where(eq(userFrames.userId, user.id))
    .all();
  const unlockedFrameIds = myFrames.map((f) => f.frameId);
  const activeFrame =
    user.profileFrame && unlockedFrameIds.includes(user.profileFrame)
      ? user.profileFrame
      : "";

  // OAuth-кнопка «Привязать Discord» доступна, если заданы
  // DISCORD_CLIENT_ID и DISCORD_CLIENT_SECRET в .env. Сама ссылка — на
  // роут /api/discord/oauth2: он строит полный URL авторизации Discord
  // (scope=identify guilds.join) и редиректит на него.
  const clientId = process.env.DISCORD_CLIENT_ID || "";
  const hasOAuth = !!clientId && !!process.env.DISCORD_CLIENT_SECRET;
  const oauthUrl = hasOAuth ? "/api/discord/oauth2" : null;

  return (
    <div className="min-h-screen bg-[var(--bg)]">
      <Header
        seasons={allSeasons}
        user={{ name: user.nickname, skinUrl: user.skinUrl, bld: user.bld }}
        isLoggedIn={true}
      />

      <div className="max-w-4xl mx-auto py-12 px-4">
        <div className="mb-6">
          <Link href="/profile" className="text-[var(--mc-green)] hover:underline text-sm">
            ← Назад к профилю
          </Link>
        </div>

        <h1 className="mc-title text-2xl mb-8">Настройки аккаунта</h1>

        {user.role !== "user" && (
          <div className="mb-6">
            <Link href="/admin" className="mc-btn mc-btn-primary px-3 py-1.5 text-xs">
              🛡 Админка
            </Link>
          </div>
        )}

        {params.discord === "linked" && (
          <div className="mc-inset mb-6 border-[var(--mc-green)] text-[var(--mc-green-light)] p-4 text-sm">
            Discord привязан! Бот обновит твой ник и аватарку на сервере и
            добавит тебя на сервер AlopetsiyaCraft, если тебя там ещё нет.
          </div>
        )}
        {params.discord === "error" && (
          <div className="mc-inset mb-6 border-[var(--mc-red)] text-[var(--mc-red)] p-4 text-sm">
            Не удалось подключить Discord. Проверь, что ты авторизовал
            приложение, и попробуй ещё раз.
          </div>
        )}

        <SettingsForm
          initialSkinUrl={user.skinUrl}
          initialCapeUrl={user.capeUrl}
          initialNickname={user.nickname}
          initialSkinModel={user.skinModel}
          initialNameChangeCredits={user.nameChangeCredits}
        />

        <div className="mt-6">
          <ProfileCosmeticsForm nickname={user.nickname} />
        </div>

        <div className="mt-6">
          <ProfileCustomizationForm
            initialProfileBg={user.profileBg ?? ""}
            initialProfileFrame={activeFrame}
            initialBgImage={user.profileBgImage ?? ""}
            bgUnlocked={user.profileBgUnlocked}
            unlockedFrames={unlockedFrameIds}
            initialSocials={parseSocials(user.socials)}
            initialFeatured={parseFeaturedAchievements(user.featuredAchievements)}
            achievements={myAchievements.map((a) => {
              const localized = localizeAdvancement(
                a.advancementId,
                a.title,
                a.description
              );
              return {
                id: a.id,
                title: localized.title,
                description: localized.description,
                icon: a.icon,
                frame: a.frame,
                createdAt: a.createdAt.getTime(),
              };
            })}
          />
        </div>

        <div className="mt-6" id="pets">
          <section className="mc-panel overflow-hidden">
            <div className="mc-head flex items-center justify-between gap-2">
              <span>Питомцы</span>
              <span className="text-[0.58rem] font-normal normal-case tracking-normal text-[var(--text-muted)]">
                {pets.length} в коллекции
              </span>
            </div>
            <div className="border-b-2 border-black/40 px-4 py-3 text-sm text-[var(--text-secondary)]">
              Активный питомец следует за тобой в игре. Одновременно можно
              держать только одного — остальные ждут в коллекции. Смена
              применяется в течение ~10 секунд.
            </div>
            {pets.length === 0 ? (
              <div className="flex flex-col items-start gap-3 p-5">
                <p className="text-sm text-[var(--text-muted)]">
                  У тебя пока нет питомцев.
                </p>
                <Link
                  href="/shop"
                  className="mc-btn mc-btn-primary px-3 py-1.5 text-xs"
                >
                  Перейти в магазин
                </Link>
              </div>
            ) : (
              <PetCollection key={user.id} pets={pets} isOwn />
            )}
          </section>
        </div>

        <div className="mt-6">
          <section className="mc-panel overflow-hidden">
            <div className="mc-head">Блоки профиля</div>
            <div className="flex flex-wrap items-center justify-between gap-3 p-4">
              <p className="max-w-lg text-sm text-[var(--text-secondary)]">
                Порядок, ширина и видимость блоков на вкладке «Обзор». Открывается
                прямо в профиле — блоки можно таскать и растягивать.
              </p>
              <Link
                href={`/profile/${encodeURIComponent(user.nickname)}?edit=1`}
                className="mc-btn mc-btn-primary px-3 py-1.5 text-xs"
              >
                Настроить блоки
              </Link>
            </div>
          </section>
        </div>

        <div className="mt-6">
          <DiscordLinkCard discordId={user.discordId} oauthUrl={oauthUrl} />
        </div>
      </div>
    </div>
  );
}