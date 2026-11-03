import { NextResponse } from "next/server";
import { eq } from "drizzle-orm";
import { auth } from "@/lib/auth";
import { db } from "@/lib/db";
import { users } from "@/lib/db/schema";
import {
  DAILY_PRIZES,
  dailyPrizeLabel,
  isDailySpinAvailable,
  nextDailyBonusReset,
} from "@/lib/dailyBonus";
import type { MobileShopState } from "@/lib/mobileApi";

/**
 * GET /api/mobile/shop/state — балансы и ежедневное колесо для Android.
 *
 * Auth required. available/nextAt повторяют правила /shop и
 * POST /api/daily-bonus/spin: сброс в полночь Europe/Moscow, прокрут раз в
 * календарный день. Стрик сайт не считает, поэтому streak всегда null.
 * prizes — те же секторы DAILY_PRIZES, что рисует DailyWheel.
 */
export async function GET() {
  try {
    const session = await auth();
    if (!session?.user?.id) {
      return NextResponse.json({ error: "Необходима авторизация" }, { status: 401 });
    }
    const userId = Number.parseInt(session.user.id, 10);
    if (!Number.isFinite(userId) || userId <= 0) {
      return NextResponse.json({ error: "Некорректная сессия" }, { status: 401 });
    }

    const me = await db
      .select({
        bld: users.bld,
        chips: users.chips,
        dailyBonusAt: users.dailyBonusAt,
      })
      .from(users)
      .where(eq(users.id, userId))
      .get();
    if (!me) {
      return NextResponse.json({ error: "Аккаунт не найден" }, { status: 404 });
    }

    const now = new Date();
    const available = isDailySpinAvailable(me.dailyBonusAt ?? null, now);

    const payload: MobileShopState = {
      bld: me.bld ?? 0,
      chips: me.chips ?? 0,
      dailySpin: {
        available,
        nextAt: available
          ? null
          : nextDailyBonusReset(now).toISOString(),
        streak: null,
        prizes: DAILY_PRIZES.map((prize, index) => ({
          index,
          kind: prize.kind,
          amount: prize.amount,
          label: dailyPrizeLabel(prize),
          weight: prize.weight,
        })),
      },
    };

    return NextResponse.json(payload, {
      headers: { "cache-control": "private, no-store", vary: "Cookie" },
    });
  } catch (error) {
    console.error("Mobile shop state error:", error);
    return NextResponse.json({ error: "Ошибка сервера" }, { status: 500 });
  }
}
