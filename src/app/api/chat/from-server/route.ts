import { NextRequest, NextResponse } from "next/server";
import { asc, and, eq, gt, ne } from "drizzle-orm";
import { db } from "@/lib/db";
import { chatLogs, users } from "@/lib/db/schema";
import { checkBridgeKey, getActiveSeasonId } from "@/lib/bridge";
import { notifyDiscord } from "@/lib/discord";
import { publishChatEvent } from "@/lib/chatEvents";
import { cosmeticStrings } from "@/lib/cosmetics";

const MAX_NICKNAME = 32;
const MAX_MESSAGE = 500;

/** Источники, которые умеет принимать мост. */
const BRIDGE_SOURCES = ["minecraft", "website", "discord"] as const;

/**
 * Мост чата Minecraft-сервера (мод chatbridge) ↔ сайт ↔ Discord.
 *
 * POST /api/chat/from-server  — внешние системы шлют { nickname, message, [source] }:
 *   - мод: игровой чат и join/leave (source по умолчанию "minecraft");
 *   - Discord-бот: сообщения из канала (source = "discord").
 *   Сообщения не из Discord дополнительно пушатся в вебхук Discord
 *   (см. src/lib/discord.ts).
 * GET  /api/chat/from-server?sinceId=<id> или ?since=<мс> — мод поллит новые
 *   сообщения.
 *   Возвращает сообщения с source = "website" | "discord" | "system"
 *   (свои же сообщения с сервера исключаются, чтобы мод не выводил их
 *   в игру повторно — эхо). У служебных сообщений (source = "system")
 *   мод выводит их как "<ник> текст" без префикса [Сайт], а если задан
 *   target — отдаёт строку только этому игроку, а не всем.
 *   createdAt отдаётся в МИЛЛИСЕКУНДАХ, как ожидает мод (System.currentTimeMillis()).
 *
 *   Дедупликация — по id сообщения (sinceId): id строго растёт с порядком
 *   вставки, поэтому повторно ничего не выдаётся и ничего не теряется даже
 *   внутри одной секунды. Параметр since=<мс> используется только на первом
 *   опросе мода после его старта (sinceId = 0), чтобы не реиграть историю:
 *   с ним возвращаются сообщения, созданные позже этой отметки.
 *
 * Оба запроса требуют заголовок `x-api-key`, совпадающий с CHAT_API_KEY в .env.
 */
export async function POST(request: NextRequest) {
  if (!checkBridgeKey(request.headers.get("x-api-key"))) {
    return NextResponse.json({ error: "Неверный ключ API" }, { status: 401 });
  }

  const body = await request.json().catch(() => null);
  const nickname = typeof body?.nickname === "string" ? body.nickname.trim().slice(0, MAX_NICKNAME) : "";
  const message = typeof body?.message === "string" ? body.message.trim().slice(0, MAX_MESSAGE) : "";
  const source = BRIDGE_SOURCES.includes(body?.source) ? body.source : "minecraft";

  if (!nickname || !message) {
    return NextResponse.json({ error: "nickname и message обязательны" }, { status: 400 });
  }

  // Discord-сообщения: если Discord-аккаунт привязан к профилю сайта —
  // пишем в чат НИК САЙТА (а не ник Discord), чтобы в MC и на сайте был
  // единый игровой ник с правильной головой и скином.
  let storedNickname = nickname;
  if (source === "discord" && typeof body?.discordUserId === "string" && body.discordUserId.trim()) {
    const linked = await db
      .select({ nickname: users.nickname })
      .from(users)
      .where(eq(users.discordId, body.discordUserId.trim()))
      .limit(1)
      .get();
    if (linked) storedNickname = linked.nickname;
  }

  const seasonId = await getActiveSeasonId();
  if (seasonId === null) {
    return NextResponse.json(
      { error: "Сезон не настроен на сервере — сообщение не сохранено" },
      { status: 503 }
    );
  }

  const inserted = await db
    .insert(chatLogs)
    .values({
      seasonId,
      nickname: storedNickname,
      message,
      source,
    })
    .returning()
    .get();

  // Сразу отдаём сообщение в живой поток сайта (SSE, /api/chat/stream).
  // Публикация не критична: её ошибка не должна ломать ответ моду/боту.
  try {
    const profile = await db
      .select({
        skinUrl: users.skinUrl,
        nickColor: users.nickColor,
        nickStyle: users.nickStyle,
        title: users.title,
        titlePayload: users.titlePayload,
        frame: users.profileFrame,
      })
      .from(users)
      .where(eq(users.nickname, storedNickname))
      .get();

    publishChatEvent({
      id: inserted.id,
      nickname: inserted.nickname,
      message: inserted.message,
      createdAt: inserted.createdAt.toISOString(),
      skinUrl: profile?.skinUrl ?? null,
      nickColor: profile?.nickColor ?? null,
      nickStyle: profile?.nickStyle ?? null,
      title: profile?.title ?? null,
      titlePayload: profile?.titlePayload ?? null,
      frame: profile?.frame ?? null,
    });
  } catch (error) {
    console.error("Chat event publish error:", error);
  }

  // Уведомляем Discord (только не для сообщений, пришедших из Discord — иначе эхо).
  if (source !== "discord") {
    await notifyDiscord({ source, nickname, message });
  }

  return NextResponse.json({ message: "OK" });
}

export async function GET(request: NextRequest) {
  if (!checkBridgeKey(request.headers.get("x-api-key"))) {
    return NextResponse.json({ error: "Неверный ключ API" }, { status: 401 });
  }

  const rawSince = request.nextUrl.searchParams.get("since");
  const rawSinceId = request.nextUrl.searchParams.get("sinceId");
  const sinceMs = rawSince ? parseInt(rawSince, 10) : 0;
  const sinceSec = Number.isFinite(sinceMs) ? Math.floor(sinceMs / 1000) : 0;
  const sinceId = rawSinceId ? parseInt(rawSinceId, 10) : 0;

  // Дедупликация — по id сообщения: id строго растёт с порядком вставки,
  // поэтому строка «откуда забирать» не зависит от секундной точности
  // created_at и не может ни отдать сообщение дважды, ни потерять его
  // в пределах одной секунды. sinceId = 0 — первый опрос мода после
  // старта: граница по времени, чтобы не реиграть историю чата.
  const conditions = [ne(chatLogs.source, "minecraft")];
  if (sinceId > 0) {
    conditions.push(gt(chatLogs.id, sinceId));
  } else {
    conditions.push(gt(chatLogs.createdAt, new Date(sinceSec * 1000)));
  }

  const rows = await db
    .select({
      id: chatLogs.id,
      source: chatLogs.source,
      nickname: chatLogs.nickname,
      message: chatLogs.message,
      target: chatLogs.target,
      createdAt: chatLogs.createdAt,
      skinUrl: users.skinUrl,
      nickColor: users.nickColor,
      nickStyle: users.nickStyle,
      title: users.title,
      titlePayload: users.titlePayload,
    })
    .from(chatLogs)
    .leftJoin(users, eq(chatLogs.nickname, users.nickname))
    .where(and(...conditions))
    .orderBy(asc(chatLogs.id))
    .limit(200)
    .all();

  return NextResponse.json(
    rows.map((r) => ({
      id: r.id,
      source: r.source,
      nickname: r.nickname,
      message: r.message,
      // Адресат: мод отдаёт такую строку только этому игроку, а не всем.
      target: r.target ?? null,
      createdAt: r.createdAt.getTime(),
      skinUrl: r.skinUrl,
      ...cosmeticStrings(
        r.nickname,
        r.title,
        r.titlePayload,
        r.nickStyle,
        r.nickColor
      ),
    }))
  );
}