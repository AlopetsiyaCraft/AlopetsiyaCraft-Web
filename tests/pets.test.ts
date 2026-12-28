import assert from "node:assert/strict";
import test from "node:test";
import {
  buildPetCollection,
  DEFAULT_PET_MOB,
  DEFAULT_PET_NAME,
  formatPetPurchaseDate,
  parseActivePetOrderInput,
  parsePetPayload,
  petMobIcon,
  petMobLabel,
  type PetOrderRow,
} from "../src/lib/pets";

function petOrder(overrides: Partial<PetOrderRow> & { mob?: string } = {}): PetOrderRow {
  const { mob = "minecraft:cat", ...rest } = overrides;
  return {
    id: 1,
    title: "Кот-компаньон",
    payload: JSON.stringify({ mob, name: "Мурзик" }),
    kind: "pet",
    status: "delivered",
    createdAt: new Date("2026-12-10T12:00:00Z"),
    ...rest,
  };
}

test("parsePetPayload разбирает mob и name", () => {
  assert.deepEqual(
    parsePetPayload(JSON.stringify({ mob: "minecraft:fox", name: "Рыжик" })),
    { mob: "minecraft:fox", name: "Рыжик" }
  );
});

test("parsePetPayload безопасно падает в fallback", () => {
  const fallback = { mob: DEFAULT_PET_MOB, name: DEFAULT_PET_NAME };
  assert.deepEqual(parsePetPayload("{not json"), fallback);
  assert.deepEqual(parsePetPayload(""), fallback);
  assert.deepEqual(parsePetPayload("null"), fallback);
  assert.deepEqual(parsePetPayload("[]"), fallback);
  assert.deepEqual(parsePetPayload(JSON.stringify({ mob: 42, name: null })), fallback);
  assert.deepEqual(parsePetPayload(JSON.stringify({ mob: "  ", name: "   " })), fallback);
});

test("parsePetPayload обрезает имя до 32 символов", () => {
  const name = "ОченьДлинноеИмяПитомцаКотороеНеПомещаетсяВЛимит";
  const parsed = parsePetPayload(JSON.stringify({ mob: "minecraft:wolf", name }));
  assert.equal(parsed.name, name.slice(0, 32));
});

test("метки и иконки мобов берутся из общего словаря", () => {
  assert.equal(petMobLabel("minecraft:cat"), "Кот");
  assert.equal(petMobIcon("minecraft:cat"), "🐱");
  assert.equal(petMobLabel("minecraft:allay"), "Оллэй");
  assert.equal(petMobLabel("minecraft:unknown"), "minecraft:unknown");
  assert.equal(petMobIcon("minecraft:unknown"), "🐾");
});

test("buildPetCollection оставляет только выданные pet-заказы", () => {
  const pets = buildPetCollection(
    [
      petOrder({ id: 1 }),
      petOrder({ id: 2, kind: "cosmetic" }),
      petOrder({ id: 3, kind: "title" }),
      petOrder({ id: 4, status: "pending" }),
      petOrder({ id: 5, status: "refunded" }),
      petOrder({ id: 6, status: "failed" }),
    ],
    null
  );
  assert.deepEqual(pets.map((pet) => pet.id), [1]);
});

test("buildPetCollection сортирует по дате покупки и не переставляет активного", () => {
  const pets = buildPetCollection(
    [
      petOrder({ id: 1, mob: "minecraft:cat", createdAt: new Date("2026-12-01T00:00:00Z") }),
      petOrder({ id: 2, mob: "minecraft:fox", createdAt: new Date("2026-12-03T00:00:00Z") }),
      petOrder({ id: 3, mob: "minecraft:wolf", createdAt: new Date("2026-12-02T00:00:00Z") }),
    ],
    1
  );
  assert.deepEqual(pets.map((pet) => pet.id), [2, 3, 1]);
  assert.deepEqual(pets.map((pet) => pet.status), ["hidden", "hidden", "active"]);
  assert.deepEqual(pets.map((pet) => pet.statusLabel), ["Убран", "Убран", "Активен"]);
});

test("buildPetCollection без активного сортирует по дате покупки", () => {
  const pets = buildPetCollection(
    [
      petOrder({ id: 1, mob: "minecraft:cat", createdAt: new Date("2026-12-01T00:00:00Z") }),
      petOrder({ id: 2, mob: "minecraft:fox", createdAt: new Date("2026-12-03T00:00:00Z") }),
      petOrder({ id: 3, mob: "minecraft:wolf", createdAt: new Date("2026-12-02T00:00:00Z") }),
    ],
    null
  );
  assert.deepEqual(pets.map((pet) => pet.id), [2, 3, 1]);
});

test("buildPetCollection оставляет по одному питомцу каждого вида", () => {
  const pets = buildPetCollection(
    [
      petOrder({ id: 1, mob: "minecraft:cat", createdAt: new Date("2026-12-01T00:00:00Z") }),
      petOrder({ id: 2, mob: "minecraft:cat", createdAt: new Date("2026-12-03T00:00:00Z") }),
      petOrder({ id: 3, mob: "minecraft:fox", createdAt: new Date("2026-12-02T00:00:00Z") }),
    ],
    1
  );
  assert.deepEqual(pets.map((pet) => pet.id), [3, 1]);
  assert.equal(pets.find((pet) => pet.id === 1)?.status, "active");
});

test("buildPetCollection игнорирует устаревший или чужой active_pet_order_id", () => {
  const rows = [petOrder({ id: 10 }), petOrder({ id: 11, kind: "cosmetic" })];
  const stale = buildPetCollection(rows, 999);
  assert.ok(stale.every((pet) => pet.status === "hidden"));
  const notDeliveredPet = buildPetCollection(rows, 11);
  assert.ok(notDeliveredPet.every((pet) => pet.status === "hidden"));
  const nonInteger = buildPetCollection(rows, 10.5);
  assert.ok(nonInteger.every((pet) => pet.status === "hidden"));
});

test("buildPetCollection добавляет метку, иконку и дату покупки", () => {
  const [pet] = buildPetCollection(
    [petOrder({ id: 7, createdAt: new Date("2026-12-14T09:00:00Z") })],
    null
  );
  assert.equal(pet.name, "Мурзик");
  assert.equal(pet.mob, "minecraft:cat");
  assert.equal(pet.mobLabel, "Кот");
  assert.equal(pet.mobIcon, "🐱");
  assert.equal(pet.createdAtLabel, "14.12.2026");
});

test("formatPetPurchaseDate возвращает прочерк для некорректной даты", () => {
  assert.equal(formatPetPurchaseDate(0), "—");
  assert.equal(formatPetPurchaseDate("not a date"), "—");
});

test("parseActivePetOrderInput: null/0 снимают активного, мусор отклоняется", () => {
  assert.deepEqual(parseActivePetOrderInput(null), { ok: true, orderId: null });
  assert.deepEqual(parseActivePetOrderInput(undefined), { ok: true, orderId: null });
  assert.deepEqual(parseActivePetOrderInput(0), { ok: true, orderId: null });
  assert.deepEqual(parseActivePetOrderInput("0"), { ok: true, orderId: null });
  assert.deepEqual(parseActivePetOrderInput(5), { ok: true, orderId: 5 });
  assert.deepEqual(parseActivePetOrderInput("5"), { ok: true, orderId: 5 });

  for (const invalid of [-1, 1.5, "abc", "", " 0 ", false]) {
    const result = parseActivePetOrderInput(invalid);
    assert.equal(result.ok, false);
  }
});
