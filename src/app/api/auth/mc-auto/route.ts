import { NextRequest, NextResponse } from "next/server";
import { eq } from "drizzle-orm";
import { encode } from "next-auth/jwt";
import { db } from "@/lib/db";
import { users } from "@/lib/db/schema";
import { consumeTicket } from "@/lib/mcTickets";

/**
 * GET /api/auth/mc-auto?ticket=… — вход в сайт по тикету из игры.
 *
 * Мод открывает этот URL во встроенном браузере, мы проверяем одноразовый
 * тикет, ставим обычную cookie-сессию NextAuth и уходим на главную.
 */
export async function GET(request: NextRequest) {
    // request.url у Next за `next start -H 0.0.0.0` может быть 0.0.0.0,
    // поэтому адрес для редиректа собираем из Host, по которому пришёл игрок.
    const host = request.headers.get("host") ?? request.nextUrl.host;
    const proto = request.headers.get("x-forwarded-proto") ?? request.nextUrl.protocol.replace(":", "");
    const origin = `${proto}://${host}`;

    const ticket = request.nextUrl.searchParams.get("ticket") ?? "";
    const data = ticket ? consumeTicket(ticket) : null;

    if (!data) {
        return NextResponse.redirect(new URL("/auth/login?error=ticket", origin));
    }

    const user = await db
        .select({ id: users.id, nickname: users.nickname })
        .from(users)
        .where(eq(users.id, data.userId))
        .get();

    if (!user) {
        return NextResponse.redirect(new URL("/auth/login?error=ticket", origin));
    }

    const secure = request.nextUrl.protocol === "https:";
    const cookieName = secure
        ? "__Secure-authjs.session-token"
        : "authjs.session-token";

    const token = await encode({
        token: { sub: String(user.id), id: String(user.id), name: user.nickname },
        secret: process.env.AUTH_SECRET!,
        salt: cookieName,
        maxAge: 30 * 24 * 60 * 60,
    });

    const response = NextResponse.redirect(new URL("/", origin));
    response.cookies.set(cookieName, token, {
        httpOnly: true,
        sameSite: "lax",
        path: "/",
        secure,
        maxAge: 30 * 24 * 60 * 60,
    });
    return response;
}
