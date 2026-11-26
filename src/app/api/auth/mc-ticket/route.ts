import { NextRequest, NextResponse } from "next/server";
import { sql } from "drizzle-orm";
import { db } from "@/lib/db";
import { users } from "@/lib/db/schema";
import { checkBridgeKey } from "@/lib/bridge";
import { issueTicket } from "@/lib/mcTickets";

/**
 * POST /api/auth/mc-ticket — тикет для входа в сайт из игры.
 *
 * Тело: { "nickname": "AlexMilash", "ip": "10.13.91.71" }
 * Ответ: { "ticket": "<uuid>" }
 *
 * Требует заголовок `x-api-key` = CHAT_API_KEY: без него любой мог бы
 * получить сессию чужого аккаунта.
 */
export async function POST(request: NextRequest) {
    if (!checkBridgeKey(request.headers.get("x-api-key"))) {
        return NextResponse.json({ error: "Неверный ключ API" }, { status: 401 });
    }

    const body = await request.json().catch(() => null);
    const nickname =
        typeof body?.nickname === "string" ? body.nickname.trim().slice(0, 32) : "";
    const ip = typeof body?.ip === "string" ? body.ip.trim().slice(0, 64) : "";

    if (!nickname) {
        return NextResponse.json({ error: "Поле nickname обязательно" }, { status: 400 });
    }

    const user = await db
        .select({ id: users.id, nickname: users.nickname })
        .from(users)
        .where(sql`lower(${users.nickname}) = ${nickname.toLowerCase()}`)
        .get();

    if (!user) {
        return NextResponse.json({ error: "Пользователь не найден" }, { status: 404 });
    }

    return NextResponse.json({
        ticket: issueTicket({ userId: user.id, nickname: user.nickname, ip }),
    });
}
