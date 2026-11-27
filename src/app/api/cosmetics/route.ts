import { NextRequest, NextResponse } from "next/server";
import { db } from "@/lib/db";
import { users } from "@/lib/db/schema";
import { checkBridgeKey } from "@/lib/bridge";
import { cosmeticStrings } from "@/lib/cosmetics";

/**
 * GET /api/cosmetics — активные титулы и ник-эффекты для игрового мода.
 *
 * Возвращаем всех пользователей, а не только «с косметикой»: мод должен
 * уметь снять старый титул/ник, если игрок сменил его на сайте. Ответ
 * небольшой (ник + несколько строк), опрос идёт раз в несколько секунд.
 */
export async function GET(request: NextRequest) {
  if (!checkBridgeKey(request.headers.get("x-api-key"))) {
    return NextResponse.json({ error: "Неверный ключ API" }, { status: 401 });
  }

  const rows = await db
    .select({
      nickname: users.nickname,
      title: users.title,
      titlePayload: users.titlePayload,
      nickStyle: users.nickStyle,
      nickColor: users.nickColor,
    })
    .from(users)
    .all();

  return NextResponse.json(
    rows.map((row) => ({
      nickname: row.nickname,
      ...cosmeticStrings(
        row.nickname,
        row.title,
        row.titlePayload,
        row.nickStyle,
        row.nickColor
      ),
    }))
  );
}
