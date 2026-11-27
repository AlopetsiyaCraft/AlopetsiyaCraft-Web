import assert from "node:assert/strict";
import test from "node:test";
import { createClient } from "@libsql/client";
import { drizzle } from "drizzle-orm/libsql";
import { eq } from "drizzle-orm";
import * as schema from "../src/lib/db/schema";
import { purchaseDisc, type EconomyDb } from "../src/lib/economy";
import { completeSale, takeInventoryItem } from "../src/lib/market";
import { DISC_PRICE_BLD } from "../src/lib/currency";

/**
 * Экономика: идемпотентность покупки пластинки, атомарность баланса и
 * защита инвентаря от гонки. Каждый тест — отдельная in-memory база.
 */
async function makeDb(bld: number) {
  const client = createClient({ url: ":memory:" });
  await client.executeMultiple(`
    CREATE TABLE users (
      id INTEGER PRIMARY KEY AUTOINCREMENT,
      nickname TEXT NOT NULL UNIQUE,
      bld INTEGER NOT NULL DEFAULT 0
    );
    CREATE TABLE disc_requests (
      id INTEGER PRIMARY KEY AUTOINCREMENT,
      user_id INTEGER NOT NULL,
      track_id INTEGER NOT NULL,
      nickname TEXT NOT NULL,
      status TEXT NOT NULL DEFAULT 'pending',
      error TEXT,
      created_at INTEGER NOT NULL DEFAULT (unixepoch()),
      completed_at INTEGER
    );
    CREATE UNIQUE INDEX uq_disc_requests_pending_track
      ON disc_requests(track_id) WHERE status = 'pending';
    CREATE TABLE wallet_ledger (
      id INTEGER PRIMARY KEY AUTOINCREMENT,
      user_id INTEGER NOT NULL,
      currency TEXT NOT NULL,
      amount INTEGER NOT NULL,
      balance_after INTEGER NOT NULL,
      reason TEXT NOT NULL,
      ref_type TEXT,
      ref_id INTEGER,
      created_at INTEGER NOT NULL DEFAULT (unixepoch())
    );
    CREATE TABLE player_inventories (
      id INTEGER PRIMARY KEY AUTOINCREMENT,
      nickname TEXT NOT NULL UNIQUE,
      display_nickname TEXT NOT NULL DEFAULT '',
      data TEXT NOT NULL DEFAULT '{}',
      updated_at INTEGER NOT NULL DEFAULT (unixepoch())
    );
  `);
  await client.execute("INSERT INTO users (nickname, bld) VALUES ('buyer', ?)", [bld]);
  const db = drizzle(client, { schema });
  return { client, db };
}

async function getBld(db: EconomyDb, userId = 1) {
  const row = await db
    .select({ bld: schema.users.bld })
    .from(schema.users)
    .where(eq(schema.users.id, userId))
    .get();
  return row?.bld ?? 0;
}

/** Ожидаемые в тестах ошибки (гонка, сбой выдачи) не должны шуметь в выводе. */
async function withoutErrorLogs<T>(fn: () => Promise<T>): Promise<T> {
  const original = console.error;
  console.error = () => {};
  try {
    return await fn();
  } finally {
    console.error = original;
  }
}

test("покупка пластинки: пока заявка pending, повторный запрос не списывает второй раз", async () => {
  const { db } = await makeDb(100);

  const first = await purchaseDisc(db, { userId: 1, trackId: 7, nickname: "buyer" });
  assert.ok(first.ok);
  assert.equal(first.alreadyOwned, false);
  assert.equal(await getBld(db), 100 - DISC_PRICE_BLD);

  const second = await purchaseDisc(db, { userId: 1, trackId: 7, nickname: "buyer" });
  assert.ok(second.ok);
  assert.equal(second.alreadyOwned, true);
  assert.equal(second.requestId, first.requestId);
  assert.equal(await getBld(db), 100 - DISC_PRICE_BLD);

  const requests = await db.select().from(schema.discRequests).all();
  assert.equal(requests.length, 1);

  const ledger = await db.select().from(schema.walletLedger).all();
  assert.equal(
    ledger.reduce((sum, row) => sum + row.amount, 0),
    -DISC_PRICE_BLD
  );
});

test("покупка пластинки: после выдачи можно заказывать новые копии без ограничений", async () => {
  const { db } = await makeDb(100);
  const requestIds: number[] = [];

  for (let copy = 1; copy <= 3; copy++) {
    const result = await purchaseDisc(db, {
      userId: 1,
      trackId: 7,
      nickname: "buyer",
    });
    assert.ok(result.ok);
    assert.equal(result.alreadyOwned, false);
    assert.ok(!requestIds.includes(result.requestId));
    requestIds.push(result.requestId);
    assert.equal(await getBld(db), 100 - DISC_PRICE_BLD * copy);

    // Мод выдал пластинку — следующая покупка должна создать новую заявку.
    await db
      .update(schema.discRequests)
      .set({ status: "done", completedAt: new Date() })
      .where(eq(schema.discRequests.id, result.requestId))
      .run();
  }

  const requests = await db.select().from(schema.discRequests).all();
  assert.equal(requests.length, 3);
  assert.ok(requests.every((request) => request.status === "done"));

  const ledger = await db.select().from(schema.walletLedger).all();
  assert.equal(
    ledger.reduce((sum, row) => sum + row.amount, 0),
    -DISC_PRICE_BLD * 3
  );
});

test("покупка пластинки: баланс не уходит в минус", async () => {
  const { db } = await makeDb(DISC_PRICE_BLD - 1);

  const result = await purchaseDisc(db, { userId: 1, trackId: 3, nickname: "buyer" });
  assert.equal(result.ok, false);
  if (result.ok) return;
  assert.equal(result.status, 402);
  assert.equal(await getBld(db), DISC_PRICE_BLD - 1);

  const requests = await db.select().from(schema.discRequests).all();
  assert.equal(requests.length, 0);
  const ledger = await db.select().from(schema.walletLedger).all();
  assert.equal(ledger.length, 0);
});

test("покупка пластинки: параллельные запросы списывают ровно один раз", async () => {
  const { db } = await makeDb(DISC_PRICE_BLD * 2);

  const results = await withoutErrorLogs(() =>
    Promise.all([
      purchaseDisc(db, { userId: 1, trackId: 11, nickname: "buyer" }),
      purchaseDisc(db, { userId: 1, trackId: 11, nickname: "buyer" }),
    ])
  );

  assert.ok(results.some((result) => result.ok));
  assert.equal(await getBld(db), DISC_PRICE_BLD);
  const requests = await db.select().from(schema.discRequests).all();
  assert.equal(requests.length, 1);
});

test("инвентарь: два параллельных лота не создают дубль предмета", async () => {
  const { client, db } = await makeDb(0);
  const inventory = {
    nickname: "player",
    containers: {
      main: Array.from({ length: 36 }, (_, index) =>
        index === 0 ? { id: "minecraft:diamond", count: 1, name: "Diamond" } : null
      ),
      armor: [],
      offhand: [],
      enderChest: [],
    },
  };
  await client.execute("INSERT INTO player_inventories (nickname, data) VALUES ('player', ?)", [
    JSON.stringify(inventory),
  ]);

  const results = await Promise.all([
    takeInventoryItem("player", "main", 0, db),
    takeInventoryItem("player", "main", 0, db),
  ]);

  assert.equal(results.filter((result) => "stack" in result).length, 1);

  const row = await db
    .select({ data: schema.playerInventories.data })
    .from(schema.playerInventories)
    .where(eq(schema.playerInventories.nickname, "player"))
    .get();
  const stored = JSON.parse(row?.data ?? "{}") as typeof inventory;
  assert.equal(stored.containers.main[0], null);
});

test("маркет: сбой после списания возвращает деньги и лот", async () => {
  const { client, db } = await makeDb(100);
  // Продавец и лот; таблицы shop_orders нет — выдача упадёт после движения денег.
  await client.execute(
    "INSERT INTO users (id, nickname, bld) VALUES (2, 'seller', 0)"
  );
  await client.execute(`
    CREATE TABLE market_listings (
      id INTEGER PRIMARY KEY AUTOINCREMENT,
      seller_id INTEGER NOT NULL,
      seller_nickname TEXT NOT NULL,
      item_key TEXT NOT NULL,
      title TEXT NOT NULL,
      material TEXT NOT NULL,
      icon TEXT NOT NULL DEFAULT '',
      item_data TEXT NOT NULL DEFAULT '{}',
      price_bld INTEGER NOT NULL,
      status TEXT NOT NULL DEFAULT 'active',
      buyer_id INTEGER,
      buyer_nickname TEXT,
      created_at INTEGER NOT NULL DEFAULT (unixepoch()),
      sold_at INTEGER
    );
  `);
  await client.execute(
    `INSERT INTO market_listings (id, seller_id, seller_nickname, item_key, title, material, price_bld)
     VALUES (1, 2, 'seller', 'minecraft:diamond', 'Diamond', 'minecraft:diamond', 40)`
  );

  const result = await withoutErrorLogs(() =>
    completeSale({
      listing: {
        id: 1,
        sellerId: 2,
        sellerNickname: "seller",
        itemKey: "minecraft:diamond",
        title: "Diamond",
        material: "minecraft:diamond",
        icon: "",
        itemData: JSON.stringify({ id: "minecraft:diamond", count: 1, name: "Diamond" }),
        priceBld: 40,
      },
      buyer: { id: 1, nickname: "buyer" },
      payment: "charge",
      database: db,
    })
  );

  assert.equal(result.ok, false);
  assert.equal(result.refundedBld, 40);
  assert.equal(await getBld(db, 1), 100);
  assert.equal(await getBld(db, 2), 0);

  const listing = await db
    .select({ status: schema.marketListings.status })
    .from(schema.marketListings)
    .where(eq(schema.marketListings.id, 1))
    .get();
  assert.equal(listing?.status, "active");
});
