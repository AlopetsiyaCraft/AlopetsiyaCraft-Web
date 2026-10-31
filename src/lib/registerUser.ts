import bcrypt from "bcryptjs";
import { sql } from "drizzle-orm";
import { db } from "@/lib/db";
import { nameHistory, users } from "@/lib/db/schema";

export type RegisterUserResult =
  | { ok: true; userId: number; nickname: string }
  | { ok: false; error: string };

/**
 * Регистрация игрока. Общая логика для `/api/auth/register` и серверного
 * действия на странице регистрации (чтобы форма работала и без гидратации).
 *
 * Ник уникален без учёта регистра: вход на сайт и на Minecraft-сервер ищет
 * пользователя через `lower(nickname)`, так что «Alex» и «alex» — один аккаунт.
 */
export async function registerUser(
  rawNickname: unknown,
  rawPassword: unknown
): Promise<RegisterUserResult> {
  const nickname = typeof rawNickname === "string" ? rawNickname.trim() : "";
  const password = typeof rawPassword === "string" ? rawPassword : "";

  if (!nickname || !password) {
    return { ok: false, error: "Никнейм и пароль обязательны" };
  }
  if (password.length < 6) {
    return { ok: false, error: "Пароль должен быть минимум 6 символов" };
  }

  const existingUser = await db
    .select({ id: users.id })
    .from(users)
    .where(sql`lower(${users.nickname}) = ${nickname.toLowerCase()}`)
    .get();
  if (existingUser) {
    return { ok: false, error: "Этот никнейм уже занят" };
  }

  const passwordHash = await bcrypt.hash(password, 10);
  const created = await db
    .insert(users)
    .values({ nickname, passwordHash })
    .returning()
    .get();

  await db.insert(nameHistory).values({ userId: created.id, nickname }).run();

  return { ok: true, userId: created.id, nickname: created.nickname };
}
