import { auth } from "@/lib/auth";
import { db } from "@/lib/db";
import { friends as friendsTable, users } from "@/lib/db/schema";
import { and, eq, inArray, or } from "drizzle-orm";
import { redirect, notFound } from "next/navigation";
import Link from "next/link";
import PlayerHead from "@/components/mc/PlayerHead";
import FriendsTab from "@/components/FriendsTab";

/**
 * Вкладка «Друзья»: у себя — список, заявки, поиск и приглашения;
 * у другого игрока — только его принятые друзья, без поиска и заявок.
 */
export default async function ProfileFriendsPage({
  params,
}: {
  params: Promise<{ nick: string }>;
}) {
  const { nick } = await params;
  const session = await auth();
  if (!session?.user?.id) {
    redirect(`/auth/login?callbackUrl=${encodeURIComponent(`/profile/${encodeURIComponent(nick)}/friends`)}`);
  }
  const me = await db
    .select({ id: users.id, name: users.nickname })
    .from(users)
    .where(eq(users.id, parseInt(session.user.id, 10)))
    .get();
  if (!me) redirect("/auth/login");

  const target = await db
    .select({ id: users.id, nickname: users.nickname })
    .from(users)
    .where(eq(users.nickname, nick))
    .get();
  if (!target) notFound();

  // Свой профиль — полная вкладка с заявками и поиском.
  if (target.id === me.id) {
    return <FriendsTab viewerNickname={me.name} />;
  }

  // Чужой профиль — только принятые друзья этого игрока.
  const rows = await db
    .select({
      userId: friendsTable.userId,
      friendId: friendsTable.friendId,
      createdAt: friendsTable.createdAt,
    })
    .from(friendsTable)
    .where(
      and(
        eq(friendsTable.status, "accepted"),
        or(eq(friendsTable.userId, target.id), eq(friendsTable.friendId, target.id))
      )
    )
    .all();

  const otherIds = [
    ...new Set(rows.map((row) => (row.userId === target.id ? row.friendId : row.userId))),
  ];
  const people = otherIds.length
    ? await db
        .select({ id: users.id, nickname: users.nickname, skinUrl: users.skinUrl })
        .from(users)
        .where(inArray(users.id, otherIds))
        .all()
    : [];

  const sinceById = new Map(
    rows.map((row) => [
      row.userId === target.id ? row.friendId : row.userId,
      row.createdAt,
    ])
  );
  const list = people
    .map((person) => ({ ...person, since: sinceById.get(person.id) }))
    .sort((a, b) => a.nickname.localeCompare(b.nickname, "ru"));

  return (
    <div className="flex flex-col gap-4">
      <h1 className="mc-title text-2xl">
        Друзья{" "}
        <span className="text-[var(--mc-green-light)]">{target.nickname}</span>
        <span className="ml-2 text-sm font-normal text-[var(--text-muted)]">
          ({list.length})
        </span>
      </h1>

      {list.length === 0 ? (
        <div className="mc-inset px-4 py-10 text-center text-sm text-[var(--text-muted)]">
          У этого игрока пока нет друзей.
        </div>
      ) : (
        <div className="grid grid-cols-2 gap-3 sm:grid-cols-3 lg:grid-cols-4">
          {list.map((friend) => (
            <Link
              key={friend.id}
              href={`/profile/${encodeURIComponent(friend.nickname)}`}
              className="mc-panel flex items-center gap-2 p-2.5 transition-colors hover:bg-[var(--hover)]"
            >
              <PlayerHead
                skinUrl={friend.skinUrl}
                nickname={friend.nickname}
                size={32}
              />
              <span className="min-w-0">
                <span className="block truncate text-sm font-medium">
                  {friend.nickname}
                </span>
                {friend.since && (
                  <span className="block text-[0.6rem] text-[var(--text-muted)]">
                    с {friend.since.toLocaleDateString("ru-RU")}
                  </span>
                )}
              </span>
            </Link>
          ))}
        </div>
      )}
    </div>
  );
}
