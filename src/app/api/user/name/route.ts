import { NextRequest, NextResponse } from "next/server";
import { auth } from "@/lib/auth";
import { db } from "@/lib/db";
import { users, nameHistory, playerStats, playerInventories, mcSessions, achievements, chatLogs, shopOrders, discRequests, seasonResults, marketListings, marketOrders, marketSales, playersOnline, inventorySnapshots, pendingInventoryRestores } from "@/lib/db/schema";
import { eq, sql, and, gte } from "drizzle-orm";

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

    const currentUser = await db
      .select()
      .from(users)
      .where(eq(users.id, userId))
      .get();

    if (!currentUser) {
      return NextResponse.json({ error: "Пользователь не найден" }, { status: 404 });
    }

    if (currentUser.nickname.toLowerCase() === trimmed.toLowerCase()) {
      return NextResponse.json({ error: "Это уже ваш никнейм" }, { status: 400 });
    }

    // Проверяем занятость без учёта регистра — в игре ники регистронезависимы.
    const existing = await db
      .select({ id: users.id })
      .from(users)
      .where(sql`lower(${users.nickname}) = ${trimmed.toLowerCase()}`)
      .get();

    if (existing && existing.id !== userId) {
      return NextResponse.json(
        { error: "Этот никнейм уже занят" },
        { status: 400 }
      );
    }

    const oldNickname = currentUser.nickname;

    // Смена ника — платная услуга: тратим купленный кредит.
    if ((currentUser.nameChangeCredits ?? 0) < 1) {
      return NextResponse.json(
        { error: "Нет оплаченной смены ника. Купи её в магазине." },
        { status: 402 }
      );
    }

    const renamed = await db
      .update(users)
      .set({
        nickname: trimmed,
        nameChangeCredits: sql`name_change_credits - 1`,
      })
      .where(and(eq(users.id, userId), gte(users.nameChangeCredits, 1)))
      .run();

    if (renamed.rowsAffected === 0) {
      return NextResponse.json(
        { error: "Нет оплаченной смены ника. Купи её в магазине." },
        { status: 402 }
      );
    }

    await db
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

    await db
      .update(playerStats)
      .set({ nickname: trimmed })
      .where(sql`lower(${playerStats.nickname}) = ${oldKey}`)
      .run();

    // Снимок инвентаря тоже ключуется по нику — переносим его на новый ник,
    // чтобы новая страница /inventory не оказалась пустой.
    await db
      .update(playerInventories)
      .set({ nickname: trimmed.toLowerCase(), displayNickname: trimmed })
      .where(sql`lower(${playerInventories.nickname}) = ${oldKey}`)
      .run();

    // Достижения тоже ключуются по нику — иначе витрина профиля опустеет.
    await db
      .update(achievements)
      .set({ nickname: trimmed })
      .where(sql`lower(${achievements.nickname}) = ${oldKey}`)
      .run();

    // Ниже — остальные таблицы, где ник хранится строкой. Если их не
    // перенести, после смены ника остаются «висячие» записи на игрока,
    // которого больше нет: мод не найдёт его по нику, заказ/заявка
    // зависнут, а отложенный откат инвентаря не применится.
    await db
      .update(shopOrders)
      .set({ nickname: trimmed })
      .where(sql`lower(${shopOrders.nickname}) = ${oldKey}`)
      .run();

    await db
      .update(discRequests)
      .set({ nickname: trimmed })
      .where(sql`lower(${discRequests.nickname}) = ${oldKey}`)
      .run();

    await db
      .update(marketOrders)
      .set({ nickname: trimmed })
      .where(sql`lower(${marketOrders.nickname}) = ${oldKey}`)
      .run();

    await db
      .update(marketListings)
      .set({ sellerNickname: trimmed })
      .where(sql`lower(${marketListings.sellerNickname}) = ${oldKey}`)
      .run();
    await db
      .update(marketListings)
      .set({ buyerNickname: trimmed })
      .where(sql`lower(${marketListings.buyerNickname}) = ${oldKey}`)
      .run();

    // История продаж — снимки ников в момент сделки, но оставлять в ней
    // несуществующий ник тоже нельзя: ссылки на профиль будут битыми.
    await db
      .update(marketSales)
      .set({ sellerNickname: trimmed })
      .where(sql`lower(${marketSales.sellerNickname}) = ${oldKey}`)
      .run();
    await db
      .update(marketSales)
      .set({ buyerNickname: trimmed })
      .where(sql`lower(${marketSales.buyerNickname}) = ${oldKey}`)
      .run();

    await db
      .update(seasonResults)
      .set({ nickname: trimmed })
      .where(sql`lower(${seasonResults.nickname}) = ${oldKey}`)
      .run();

    await db
      .update(playersOnline)
      .set({ nickname: trimmed })
      .where(sql`lower(${playersOnline.nickname}) = ${oldKey}`)
      .run();

    await db
      .update(inventorySnapshots)
      .set({ nickname: trimmed.toLowerCase(), displayNickname: trimmed })
      .where(sql`lower(${inventorySnapshots.nickname}) = ${oldKey}`)
      .run();

    await db
      .update(pendingInventoryRestores)
      .set({ nickname: trimmed.toLowerCase() })
      .where(sql`lower(${pendingInventoryRestores.nickname}) = ${oldKey}`)
      .run();

    // Чат: и автор сообщений, и адресат ответа. Историю переписываем, чтобы
    // сообщения не ссылались на несуществующий ник (name_history и
    // admin_audit намеренно остаются историческими — это журналы).
    await db
      .update(chatLogs)
      .set({ nickname: trimmed })
      .where(sql`lower(${chatLogs.nickname}) = ${oldKey}`)
      .run();
    await db
      .update(chatLogs)
      .set({ target: trimmed })
      .where(sql`lower(${chatLogs.target}) = ${oldKey}`)
      .run();

    await db.delete(mcSessions).where(eq(mcSessions.userId, userId)).run();

    return NextResponse.json({ message: "Никнейм обновлён", nickname: trimmed });
  } catch (error) {
    console.error("Name change error:", error);
    return NextResponse.json({ error: "Ошибка сервера" }, { status: 500 });
  }
}
