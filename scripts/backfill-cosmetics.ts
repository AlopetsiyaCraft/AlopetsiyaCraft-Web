import "dotenv/config";
import { and, eq, inArray } from "drizzle-orm";
import { db } from "../src/lib/db";
import { shopOrders, userCosmetics, users } from "../src/lib/db/schema";
import {
  parseCosmeticPayload,
  sanitizeTitle,
  titleGameString,
} from "../src/lib/cosmetics";

type Kind = "title" | "nick_effect";
const KINDS: Kind[] = ["title", "nick_effect"];

async function main() {
const pending = await db
  .select()
  .from(shopOrders)
  .where(
    and(
      eq(shopOrders.status, "pending"),
      inArray(shopOrders.kind, KINDS)
    )
  )
  .all();

const latest = new Map<string, (typeof pending)[number]>();
let applied = 0;
let skipped = 0;

for (const order of pending) {
  const kind = order.kind as Kind;
  const payload = parseCosmeticPayload(order.payload);
  if (kind === "title") {
    const title = sanitizeTitle(payload.title ?? "");
    if (!title) {
      skipped++;
      continue;
    }
    const key = `title:${title.toLowerCase()}`;
    const existing = await db
      .select({ id: userCosmetics.id })
      .from(userCosmetics)
      .where(
        and(
          eq(userCosmetics.userId, order.userId),
          eq(userCosmetics.kind, "title"),
          eq(userCosmetics.cosmeticKey, key)
        )
      )
      .get();
    if (!existing) {
      await db
        .insert(userCosmetics)
        .values({
          userId: order.userId,
          kind: "title",
          cosmeticKey: key,
          productId: order.productId,
          payload: JSON.stringify({
            ...payload,
            title,
            titleGame: titleGameString(title, payload),
          }),
          isActive: false,
        })
        .run();
    }
    applied++;
  } else {
    if (!payload.colors?.length) {
      skipped++;
      continue;
    }
    const key = `nick:${JSON.stringify(payload)}`;
    const existing = await db
      .select({ id: userCosmetics.id })
      .from(userCosmetics)
      .where(
        and(
          eq(userCosmetics.userId, order.userId),
          eq(userCosmetics.kind, "nick_effect"),
          eq(userCosmetics.cosmeticKey, key)
        )
      )
      .get();
    if (!existing) {
      await db
        .insert(userCosmetics)
        .values({
          userId: order.userId,
          kind: "nick_effect",
          cosmeticKey: key,
          productId: order.productId,
          payload: JSON.stringify(payload),
          isActive: false,
        })
        .run();
    }
    applied++;
  }

  await db
    .update(shopOrders)
    .set({ status: "delivered", error: null, completedAt: new Date() })
    .where(eq(shopOrders.id, order.id))
    .run();

  latest.set(`${order.userId}:${kind}`, order);
}

// Choose the most recent delivered title/nick effect per user and make it active.
for (const [key, order] of latest) {
  const [userIdRaw, kindRaw] = key.split(":");
  const userId = Number(userIdRaw);
  const kind = kindRaw as Kind;
  const payload = parseCosmeticPayload(order.payload);

  const rows = await db
    .select()
    .from(userCosmetics)
    .where(
      and(
        eq(userCosmetics.userId, userId),
        eq(userCosmetics.kind, kind)
      )
    )
    .all();
  if (rows.length === 0) continue;

  const wantedKey =
    kind === "title"
      ? `title:${sanitizeTitle(payload.title ?? "").toLowerCase()}`
      : `nick:${JSON.stringify(payload)}`;
  const chosen = rows.find((row) => row.cosmeticKey === wantedKey) ?? rows[rows.length - 1];

  await db
    .update(userCosmetics)
    .set({ isActive: false })
    .where(
      and(eq(userCosmetics.userId, userId), eq(userCosmetics.kind, kind))
    )
    .run();
  await db
    .update(userCosmetics)
    .set({ isActive: true })
    .where(eq(userCosmetics.id, chosen.id))
    .run();

  if (kind === "title") {
    const chosenPayload = parseCosmeticPayload(chosen.payload);
    const title = sanitizeTitle(chosenPayload.title ?? "");
    await db
      .update(users)
      .set({
        title: title || null,
        titleGame: title ? titleGameString(title, chosenPayload) : null,
        titlePayload: chosen.payload,
      })
      .where(eq(users.id, userId))
      .run();
  } else {
    await db
      .update(users)
      .set({ nickStyle: chosen.payload, nickColor: null })
      .where(eq(users.id, userId))
      .run();
  }
}

console.log(
  `Cosmetics backfill: orders=${pending.length}, applied=${applied}, skipped=${skipped}, activeUsers=${latest.size}`
);

}

main().catch((error) => {
  console.error(error);
  process.exit(1);
});
