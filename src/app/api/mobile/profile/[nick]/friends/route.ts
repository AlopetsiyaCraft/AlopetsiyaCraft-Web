import { NextRequest, NextResponse } from "next/server";
import { desc, eq, inArray, or } from "drizzle-orm";
import { auth } from "@/lib/auth";
import { db } from "@/lib/db";
import { friends as friendsTable, users } from "@/lib/db/schema";
import { findMobileProfile } from "@/lib/mobileProfileLookup";
import type {
  MobileFriendEntry,
  MobileProfileFriends,
} from "@/lib/mobileApi";

/**
 * GET /api/mobile/profile/[nick]/friends — вкладка «Друзья» для Android.
 *
 * Авторизация и поиск профиля те же, что у /api/mobile/profile/[nick].
 * `accepted` — принятые друзья цели независимо от зрителя. `incoming` и
 * `outgoing` отдаются только для своего профиля (viewer == target), по тем же
 * правилам, что /api/friends: pending + requesterId. Для чужого профиля они
 * всегда пустые. Порядок — новые связи сверху (createdAt DESC, id DESC).
 */
export async function GET(
  _request: NextRequest,
  { params }: { params: Promise<{ nick: string }> }
) {
  try {
    const session = await auth();
    if (!session?.user?.id) {
      return NextResponse.json({ error: "Необходима авторизация" }, { status: 401 });
    }
    const viewerId = Number.parseInt(session.user.id, 10);
    if (!Number.isFinite(viewerId) || viewerId <= 0) {
      return NextResponse.json({ error: "Некорректная сессия" }, { status: 401 });
    }

    const { nick } = await params;
    const target = await findMobileProfile(nick);
    if (!target) {
      return NextResponse.json({ error: "Профиль не найден" }, { status: 404 });
    }

    const isOwn = target.id === viewerId;

    // Одна выборка всех связей цели; pending раскладываем только для себя.
    const rows = await db
      .select({
        userId: friendsTable.userId,
        friendId: friendsTable.friendId,
        status: friendsTable.status,
        requesterId: friendsTable.requesterId,
        createdAt: friendsTable.createdAt,
        id: friendsTable.id,
      })
      .from(friendsTable)
      .where(
        or(
          eq(friendsTable.userId, target.id),
          eq(friendsTable.friendId, target.id)
        )
      )
      .orderBy(desc(friendsTable.createdAt), desc(friendsTable.id))
      .all();

    const otherIds = [
      ...new Set(
        rows.map((row) => (row.userId === target.id ? row.friendId : row.userId))
      ),
    ];
    const people = otherIds.length
      ? await db
          .select({ id: users.id, nickname: users.nickname, skinUrl: users.skinUrl })
          .from(users)
          .where(inArray(users.id, otherIds))
          .all()
      : [];
    const byId = new Map(people.map((person) => [person.id, person]));

    const accepted: MobileFriendEntry[] = [];
    const incoming: MobileFriendEntry[] = [];
    const outgoing: MobileFriendEntry[] = [];

    for (const row of rows) {
      const otherId = row.userId === target.id ? row.friendId : row.userId;
      const other = byId.get(otherId);
      if (!other) continue;
      const entry: MobileFriendEntry = {
        id: other.id,
        nickname: other.nickname,
        skinUrl: other.skinUrl ?? null,
        since: row.createdAt.toISOString(),
      };
      if (row.status === "accepted") {
        accepted.push(entry);
      } else if (isOwn) {
        // Как /api/friends: requesterId === target — исходящая, иначе входящая.
        if (row.requesterId === target.id) outgoing.push(entry);
        else incoming.push(entry);
      }
    }

    const payload: MobileProfileFriends = {
      accepted,
      incoming,
      outgoing,
      isOwn,
    };

    return NextResponse.json(payload, {
      headers: { "cache-control": "private, no-store", vary: "Cookie" },
    });
  } catch (error) {
    console.error("Mobile profile friends error:", error);
    return NextResponse.json({ error: "Ошибка сервера" }, { status: 500 });
  }
}
