import { NextRequest, NextResponse } from "next/server";
import { and, eq } from "drizzle-orm";
import { auth } from "@/lib/auth";
import { db } from "@/lib/db";
import { userCosmetics, users } from "@/lib/db/schema";
import {
  parseCosmeticPayload,
  sanitizeTitle,
  titleGameString,
} from "@/lib/cosmetics";

/** GET /api/user/cosmetics — купленные титулы и ник-эффекты игрока. */
export async function GET() {
  const session = await auth();
  if (!session?.user?.id) {
    return NextResponse.json({ error: "Необходима авторизация" }, { status: 401 });
  }
  const userId = parseInt(session.user.id, 10);

  const rows = await db
    .select()
    .from(userCosmetics)
    .where(eq(userCosmetics.userId, userId))
    .all();

  return NextResponse.json(
    rows.map((row) => {
      const payload = parseCosmeticPayload(row.payload);
      return {
        id: row.id,
        kind: row.kind,
        key: row.cosmeticKey,
        active: row.isActive,
        title: row.kind === "title" ? payload.title ?? "" : "",
        payload,
      };
    })
  );
}

/** POST /api/user/cosmetics { id } — сделать купленный предмет активным. */
export async function POST(request: NextRequest) {
  const session = await auth();
  if (!session?.user?.id) {
    return NextResponse.json({ error: "Необходима авторизация" }, { status: 401 });
  }
  const userId = parseInt(session.user.id, 10);
  const body = await request.json().catch(() => null);
  const id = Number(body?.id);
  if (!Number.isInteger(id) || id <= 0) {
    return NextResponse.json({ error: "id обязателен" }, { status: 400 });
  }

  const row = await db
    .select()
    .from(userCosmetics)
    .where(and(eq(userCosmetics.id, id), eq(userCosmetics.userId, userId)))
    .get();
  if (!row) {
    return NextResponse.json({ error: "Предмет не куплен" }, { status: 404 });
  }

  await db
    .update(userCosmetics)
    .set({ isActive: false })
    .where(
      and(
        eq(userCosmetics.userId, userId),
        eq(userCosmetics.kind, row.kind)
      )
    )
    .run();
  await db
    .update(userCosmetics)
    .set({ isActive: true })
    .where(eq(userCosmetics.id, id))
    .run();

  if (row.kind === "title") {
    const payload = parseCosmeticPayload(row.payload);
    const title = sanitizeTitle(payload.title ?? "");
    const titleGame = title ? titleGameString(title, payload) : "";
    await db
      .update(users)
      .set({
        title: title || null,
        titleGame: titleGame || null,
        titlePayload: row.payload,
      })
      .where(eq(users.id, userId))
      .run();
  } else if (row.kind === "nick_effect") {
    await db
      .update(users)
      .set({ nickStyle: row.payload, nickColor: null })
      .where(eq(users.id, userId))
      .run();
  }

  return NextResponse.json({ message: "OK" });
}
