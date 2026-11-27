import { NextRequest, NextResponse } from "next/server";
import { and, eq, gte, sql } from "drizzle-orm";
import { checkBridgeKey } from "@/lib/bridge";
import { db } from "@/lib/db";
import { casinoSessions, users, walletLedger } from "@/lib/db/schema";
import {
  CasinoError,
  gameLabel,
  isCasinoGame,
  normalizeNickname,
  parsePositiveInt,
  recoverStaleSessions,
} from "@/lib/casino";

const MAX_PLAYERS = 8;
const MAX_BUY_IN = 1_000_000;

interface StartPlayer {
  nickname: string;
  tablePos: string | null;
}

interface StartResult {
  sessions: Array<{
    nickname: string;
    sessionId: number;
    buyIn: number;
    chips: number;
  }>;
  reused: boolean;
}

/**
 * POST /api/casino/session/start
 * Мост казино: атомарно списывает бай-ин с фишек игроков и открывает
 * сессии-кассы. Вызывается серверным модом перед стартом стола.
 *
 * Тело: { serverId, requestId?, game, buyIn, players:[{nickname, tablePos?}] }
 * Ответ: { ok:true, sessions:[{nickname, sessionId, buyIn, chips}], reused }
 *        | { ok:false, error }
 *
 * requestId делает повтор запроса идемпотентным: если ответ потерялся,
 * мод повторит его и получит уже созданные сессии без второго списания.
 */
export async function POST(request: NextRequest) {
  if (!checkBridgeKey(request.headers.get("x-api-key"))) {
    return NextResponse.json({ error: "Неверный ключ API" }, { status: 401 });
  }

  try {
    const body = await request.json().catch(() => null);

    const serverId = normalizeNickname(body?.serverId, 64);
    const requestId = normalizeNickname(body?.requestId, 64) || null;
    const game = body?.game;
    const buyIn = parsePositiveInt(body?.buyIn, MAX_BUY_IN);

    if (!serverId) {
      return NextResponse.json({ ok: false, error: "serverId обязателен" }, { status: 400 });
    }
    if (!isCasinoGame(game)) {
      return NextResponse.json({ ok: false, error: "Неизвестная игра" }, { status: 400 });
    }
    if (buyIn === null) {
      return NextResponse.json(
        { ok: false, error: "buyIn должен быть целым числом от 1 до 1 000 000" },
        { status: 400 }
      );
    }

    const rawPlayers = Array.isArray(body?.players) ? body.players : [];
    if (rawPlayers.length < 1 || rawPlayers.length > MAX_PLAYERS) {
      return NextResponse.json(
        { ok: false, error: `Нужно от 1 до ${MAX_PLAYERS} игроков` },
        { status: 400 }
      );
    }

    const players: StartPlayer[] = [];
    const seen = new Set<string>();
    for (const raw of rawPlayers) {
      const nickname = normalizeNickname(raw?.nickname);
      if (!nickname) {
        return NextResponse.json({ ok: false, error: "У игрока нет ника" }, { status: 400 });
      }
      const key = nickname.toLowerCase();
      if (seen.has(key)) {
        return NextResponse.json(
          { ok: false, error: `Игрок ${nickname} указан дважды` },
          { status: 400 }
        );
      }
      seen.add(key);
      players.push({
        nickname,
        tablePos:
          typeof raw?.tablePos === "string" ? raw.tablePos.slice(0, 160) : null,
      });
    }

    // Не даём «зависшим» сессиям блокировать новых игроков. Ошибку самой
    // уборки не показываем игрокам: старт всё равно проверит активные сессии.
    await recoverStaleSessions().catch((error) => {
      console.error("Casino stale recovery error:", error);
    });

    const result = await db.transaction(async (tx): Promise<StartResult> => {
      const resolved: Array<{
        player: StartPlayer;
        user: { id: number; nickname: string; chips: number };
      }> = [];

      for (const player of players) {
        const user = await tx
          .select({ id: users.id, nickname: users.nickname, chips: users.chips })
          .from(users)
          .where(sql`lower(${users.nickname}) = ${player.nickname.toLowerCase()}`)
          .get();

        if (!user) {
          throw new CasinoError(404, `Игрок ${player.nickname} не найден на сайте`);
        }
        resolved.push({ player, user });
      }

      // Идемпотентный повтор: все игроки уже получили сессии этого запроса.
      if (requestId) {
        const existing = [];
        for (const item of resolved) {
          const session = await tx
            .select()
            .from(casinoSessions)
            .where(
              and(
                eq(casinoSessions.userId, item.user.id),
                eq(casinoSessions.status, "active"),
                eq(casinoSessions.requestId, requestId)
              )
            )
            .get();
          existing.push({ item, session });
        }

        if (existing.every((entry) => entry.session)) {
          const mismatch = existing.some(
            (entry) =>
              entry.session!.game !== game || entry.session!.buyIn !== buyIn
          );
          if (mismatch) {
            throw new CasinoError(
              409,
              "Повтор запроса казино не совпадает с уже открытой кассой"
            );
          }
          return {
            reused: true,
            sessions: existing.map((entry) => ({
              nickname: entry.item.user.nickname,
              sessionId: entry.session!.id,
              buyIn: entry.session!.buyIn,
              chips: entry.item.user.chips ?? 0,
            })),
          };
        }
        if (existing.some((entry) => entry.session)) {
          throw new CasinoError(
            409,
            "Повтор запроса казино пришёл в несогласованном состоянии"
          );
        }
      }

      for (const item of resolved) {
        const active = await tx
          .select({ id: casinoSessions.id })
          .from(casinoSessions)
          .where(
            and(
              eq(casinoSessions.userId, item.user.id),
              eq(casinoSessions.status, "active")
            )
          )
          .get();

        if (active) {
          throw new CasinoError(
            409,
            `У игрока ${item.user.nickname} уже есть активная игра`
          );
        }

        const chips = item.user.chips ?? 0;
        if (chips < buyIn) {
          throw new CasinoError(
            402,
            `У игрока ${item.user.nickname} недостаточно фишек: ${chips.toLocaleString("ru-RU")}, нужно ${buyIn.toLocaleString("ru-RU")}`
          );
        }
      }

      const sessions: StartResult["sessions"] = [];
      for (const item of resolved) {
        // Условный UPDATE не даст уйти в минус, даже если баланс изменился
        // между проверкой и списанием (обмен в соседней вкладке).
        const debited = await tx
          .update(users)
          .set({ chips: sql`${users.chips} - ${buyIn}` })
          .where(and(eq(users.id, item.user.id), gte(users.chips, buyIn)))
          .returning({ chips: users.chips })
          .get();

        if (!debited) {
          throw new CasinoError(
            402,
            `У игрока ${item.user.nickname} уже недостаточно фишек`
          );
        }

        const session = await tx
          .insert(casinoSessions)
          .values({
            userId: item.user.id,
            nickname: item.user.nickname,
            game,
            buyIn,
            currentChips: buyIn,
            status: "active",
            serverId,
            requestId,
            tablePos: item.player.tablePos,
            startedAt: new Date(),
            updatedAt: new Date(),
          })
          .returning({ id: casinoSessions.id })
          .get();

        await tx
          .insert(walletLedger)
          .values({
            userId: item.user.id,
            currency: "chips",
            amount: -buyIn,
            balanceAfter: debited.chips,
            reason: `Казино: бай-ин (${gameLabel(game)})`,
            refType: "casino_session",
            refId: session.id,
          })
          .run();

        sessions.push({
          nickname: item.user.nickname,
          sessionId: session.id,
          buyIn,
          chips: debited.chips,
        });
      }

      return { sessions, reused: false };
    });

    return NextResponse.json({ ok: true, ...result });
  } catch (error) {
    if (error instanceof CasinoError) {
      return NextResponse.json(
        { ok: false, error: error.message },
        { status: error.status }
      );
    }
    console.error("Casino session start error:", error);
    return NextResponse.json(
      { ok: false, error: "Ошибка сервера казино" },
      { status: 500 }
    );
  }
}
