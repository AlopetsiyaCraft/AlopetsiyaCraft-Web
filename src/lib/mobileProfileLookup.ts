import { eq, sql } from "drizzle-orm";
import { db } from "./db";
import { users } from "./db/schema";

/**
 * Общий поиск профиля для мобильных API: ник без учёта регистра, затем
 * числовой id — ровно те же правила, что у /profile/[nick] и
 * /api/mobile/profile/[nick]. Используется профилем и вкладкой «Друзья».
 */

export type MobileProfileTarget = typeof users.$inferSelect;

/** Безопасно декодирует ник из URL (например, %D0%90 → А). */
export function safeDecodeNick(value: string): string {
  try {
    return decodeURIComponent(value);
  } catch {
    return value;
  }
}

export async function findMobileProfile(
  rawNick: string
): Promise<MobileProfileTarget | null> {
  const lookup = safeDecodeNick(rawNick).trim();
  if (!lookup) return null;

  // Сначала ник (без учёта регистра), затем числовой id — как на сайте.
  const byNickname = await db
    .select()
    .from(users)
    .where(sql`lower(${users.nickname}) = ${lookup.toLowerCase()}`)
    .get();
  if (byNickname) return byNickname;

  if (!/^\d+$/.test(lookup)) return null;

  return (
    (await db
      .select()
      .from(users)
      .where(eq(users.id, Number.parseInt(lookup, 10)))
      .get()) ?? null
  );
}
