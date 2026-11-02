import { NextRequest, NextResponse } from "next/server";
import { and, count, desc, eq, isNull } from "drizzle-orm";
import { auth } from "@/lib/auth";
import { db } from "@/lib/db";
import { notifications } from "@/lib/db/schema";
import {
  parseLimit,
  parseOffset,
  type MobileNotificationItem,
  type MobileNotifications,
} from "@/lib/mobileApi";

/**
 * GET /api/mobile/notifications?limit=50&offset=0 — лента уведомлений.
 *
 * Требует авторизацию. Отдаёт общее число, число непрочитанных и страницу
 * уведомлений (новые сверху). Отметка прочтения остаётся на существующем
 * POST /api/notifications/read — здесь только чтение.
 */

const DEFAULT_LIMIT = 50;
const MAX_LIMIT = 100;

export async function GET(request: NextRequest) {
  try {
    const session = await auth();
    if (!session?.user?.id) {
      return NextResponse.json({ error: "Необходима авторизация" }, { status: 401 });
    }
    const userId = Number.parseInt(session.user.id, 10);
    if (!Number.isFinite(userId) || userId <= 0) {
      return NextResponse.json({ error: "Некорректная сессия" }, { status: 401 });
    }

    const limit = parseLimit(
      request.nextUrl.searchParams.get("limit"),
      DEFAULT_LIMIT,
      MAX_LIMIT
    );
    const offset = parseOffset(request.nextUrl.searchParams.get("offset"));

    const [items, unreadRow, totalRow] = await Promise.all([
      db
        .select({
          id: notifications.id,
          type: notifications.type,
          title: notifications.title,
          body: notifications.body,
          link: notifications.link,
          readAt: notifications.readAt,
          createdAt: notifications.createdAt,
        })
        .from(notifications)
        .where(eq(notifications.userId, userId))
        .orderBy(desc(notifications.createdAt), desc(notifications.id))
        .limit(limit)
        .offset(offset)
        .all(),
      db
        .select({ total: count() })
        .from(notifications)
        .where(and(eq(notifications.userId, userId), isNull(notifications.readAt)))
        .get(),
      db
        .select({ total: count() })
        .from(notifications)
        .where(eq(notifications.userId, userId))
        .get(),
    ]);

    const mobileItems: MobileNotificationItem[] = items.map((item) => ({
      id: item.id,
      type: item.type,
      title: item.title,
      body: item.body ?? null,
      link: item.link ?? null,
      createdAt: item.createdAt.toISOString(),
      readAt: item.readAt ? item.readAt.toISOString() : null,
    }));

    const payload: MobileNotifications = {
      unread: unreadRow?.total ?? 0,
      items: mobileItems,
      total: totalRow?.total ?? 0,
    };

    return NextResponse.json(payload, {
      headers: { "cache-control": "private, no-store", vary: "Cookie" },
    });
  } catch (error) {
    console.error("Mobile notifications error:", error);
    return NextResponse.json({ error: "Ошибка сервера" }, { status: 500 });
  }
}
