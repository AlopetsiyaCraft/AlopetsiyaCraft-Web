import { NextRequest, NextResponse } from "next/server";
import { auth } from "@/lib/auth";
import { db } from "@/lib/db";
import { users, nameHistory, playerStats, playerInventories, mcSessions, achievements, chatLogs, shopOrders, discRequests, seasonResults, marketListings, marketOrders, marketSales, playersOnline, inventorySnapshots, pendingInventoryRestores } from "@/lib/db/schema";
import { eq, sql, and, gte } from "drizzle-orm";

type RenameOutcome =
  | { ok: true }
  | { ok: false; status: number; error: string };

/** SQLite/libsql сообщает о нарушении UNIQUE через код и текст ошибки. */
function isUniqueConstraintError(error: unknown): boolean {
  if (!error || typeof error !== "object") return false;
  const code = (error as { code?: unknown }).code;
  const message = (error as { message?: unknown }).message;
  return (
    code === "SQLITE_CONSTRAINT" ||
    (typeof message === "string" &&
      /UNIQUE constraint failed|SQLITE_CONSTRAINT/i.test(message))
  );
}

export async function POST(request: NextRequest) {
  try {
    const session = await auth();

    if (!session?.user?.id) {
      return NextResponse.json({ error: "Необходима авторизация" }, { status: 401 });
    }

    const body = await request.json();
    const { nickname } = body;

    if (!nickname || !nickname.trim()) {
      return NextResponse.json({ error: "Никнейм обязателен" }, { status: 400 });
    }

    const trimmed = nickname.trim();

    if (trimmed.length < 3 || trimmed.length > 16) {
      return NextResponse.json(
        { error: "Никнейм должен быть от 3 до 16 символов" },
        { status: 400 }
      );
    }

    if (!/^[a-zA-Z0-9_]+$/.test(trimmed)) {
      return NextResponse.json(
        { error: "Никнейм может содержать только буквы, цифры и подчёркивание" },
        { status: 400 }
      );
    }

    const userId = parseInt(session.user.id);
    const newKey = trimmed.toLowerCase();

    // Вся смена ника — одна транзакция: ник в users, списание кредита,
    // история и переносы по всем ник-таблицам. Ошибка в середине (например,
    // конфликт UNIQUE в игровых данных) откатит всё, а не оставит аккаунт
    // с новым ником и старыми записями.
    const outcome = await db.transaction(async (tx): Promise<RenameOutcome> => {
      const currentUser = await tx
        .select()
        .from(users)
        .where(eq(users.id, userId))
        .get();

      if (!currentUser) {
        return { ok: false, status: 404, error: "Пользователь не найден" };
      }

      if (currentUser.nickname.toLowerCase() === newKey) {
        return { ok: false, status: 400, error: "Это уже ваш никнейм" };
      }

      // Проверка занятости без учёта регистра и списание кредита — одним
      // условным UPDATE. Так между проверкой и записью нельзя вклиниться:
      // ник в игре регистронезависим, а в SQLite UNIQUE учитывает регистр.
      const renamed = await tx
        .update(users)
        .set({
          nickname: trimmed,
          nameChangeCredits: sql`name_change_credits - 1`,
        })
        .where(
          and(
            eq(users.id, userId),
            gte(users.nameChangeCredits, 1),
            sql`not exists (
              select 1 from ${users} as u2
              where u2.id <> ${userId} and lower(u2.nickname) = ${newKey}
            )`
          )
        )
        .run();

      if (renamed.rowsAffected === 0) {
        const taken = await tx
          .select({ id: users.id })
          .from(users)
          .where(
            and(
              sql`${users.id} <> ${userId}`,
              sql`lower(${users.nickname}) = ${newKey}`
            )
          )
          .get();

        if (taken) {
          return { ok: false, status: 400, error: "Этот никнейм уже занят" };
        }

        return {
          ok: false,
          status: 402,
          error: "Нет оплаченной смены ника. Купи её в магазине.",
        };
      }

      const oldNickname = currentUser.nickname;

      await tx
        .insert(nameHistory)
        .values({
          userId,
          nickname: trimmed,
        })
        .run();

      // Переносим весь прогресс аккаунта на новый ник:
      // - статистику с сервера (лидерборд, профиль);
      // - активную сессию входа на MC-сервер НЕ переносим: смена ника для нас —
      //   «новое лицо», игрок должен заново ввести пароль /login под новым ником.
      const oldKey = oldNickname.toLowerCase();

      await tx
        .update(playerStats)
        .set({ nickname: trimmed })
        .where(sql`lower(${playerStats.nickname}) = ${oldKey}`)
        .run();

      // Снимок инвентаря тоже ключуется по нику — переносим его на новый ник,
      // чтобы новая страница /inventory не оказалась пустой.
      await tx
        .update(playerInventories)
        .set({ nickname: trimmed.toLowerCase(), displayNickname: trimmed })
        .where(sql`lower(${playerInventories.nickname}) = ${oldKey}`)
        .run();

      // Достижения тоже ключуются по нику — иначе витрина профиля опустеет.
      await tx
        .update(achievements)
        .set({ nickname: trimmed })
        .where(sql`lower(${achievements.nickname}) = ${oldKey}`)
        .run();

      // Ниже — остальные таблицы, где ник хранится строкой. Если их не
      // перенести, после смены ника остаются «висячие» записи на игрока,
      // которого больше нет: мод не найдёт его по нику, заказ/заявка
      // зависнут, а отложенный откат инвентаря не применится.
      await tx
        .update(shopOrders)
        .set({ nickname: trimmed })
        .where(sql`lower(${shopOrders.nickname}) = ${oldKey}`)
        .run();

      await tx
        .update(discRequests)
        .set({ nickname: trimmed })
        .where(sql`lower(${discRequests.nickname}) = ${oldKey}`)
        .run();

      await tx
        .update(marketOrders)
        .set({ nickname: trimmed })
        .where(sql`lower(${marketOrders.nickname}) = ${oldKey}`)
        .run();

      await tx
        .update(marketListings)
        .set({ sellerNickname: trimmed })
        .where(sql`lower(${marketListings.sellerNickname}) = ${oldKey}`)
        .run();
      await tx
        .update(marketListings)
        .set({ buyerNickname: trimmed })
        .where(sql`lower(${marketListings.buyerNickname}) = ${oldKey}`)
        .run();

      // История продаж — снимки ников в момент сделки, но оставлять в ней
      // несуществующий ник тоже нельзя: ссылки на профиль будут битыми.
      await tx
        .update(marketSales)
        .set({ sellerNickname: trimmed })
        .where(sql`lower(${marketSales.sellerNickname}) = ${oldKey}`)
        .run();
      await tx
        .update(marketSales)
        .set({ buyerNickname: trimmed })
        .where(sql`lower(${marketSales.buyerNickname}) = ${oldKey}`)
        .run();

      await tx
        .update(seasonResults)
        .set({ nickname: trimmed })
        .where(sql`lower(${seasonResults.nickname}) = ${oldKey}`)
        .run();

      await tx
        .update(playersOnline)
        .set({ nickname: trimmed })
        .where(sql`lower(${playersOnline.nickname}) = ${oldKey}`)
        .run();

      await tx
        .update(inventorySnapshots)
        .set({ nickname: trimmed.toLowerCase(), displayNickname: trimmed })
        .where(sql`lower(${inventorySnapshots.nickname}) = ${oldKey}`)
        .run();

      await tx
        .update(pendingInventoryRestores)
        .set({ nickname: trimmed.toLowerCase() })
        .where(sql`lower(${pendingInventoryRestores.nickname}) = ${oldKey}`)
        .run();

      // Чат: и автор сообщений, и адресат ответа. Историю переписываем, чтобы
      // сообщения не ссылались на несуществующий ник (name_history и
      // admin_audit намеренно остаются историческими — это журналы).
      await tx
        .update(chatLogs)
        .set({ nickname: trimmed })
        .where(sql`lower(${chatLogs.nickname}) = ${oldKey}`)
        .run();
      await tx
        .update(chatLogs)
        .set({ target: trimmed })
        .where(sql`lower(${chatLogs.target}) = ${oldKey}`)
        .run();

      await tx.delete(mcSessions).where(eq(mcSessions.userId, userId)).run();

      return { ok: true };
    });

    if (!outcome.ok) {
      return NextResponse.json(
        { error: outcome.error },
        { status: outcome.status }
      );
    }

    return NextResponse.json({ message: "Никнейм обновлён", nickname: trimmed });
  } catch (error) {
    // Конфликт UNIQUE в игровых таблицах: транзакция уже откатилась, ник и
    // кредит остались прежними. Просим выбрать другой ник, а не отдаём 500.
    if (isUniqueConstraintError(error)) {
      return NextResponse.json(
        { error: "Этот никнейм уже используется в игровых данных. Выбери другой." },
        { status: 409 }
      );
    }
    console.error("Name change error:", error);
    return NextResponse.json({ error: "Ошибка сервера" }, { status: 500 });
  }
}
