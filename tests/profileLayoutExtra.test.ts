import assert from "node:assert/strict";
import test from "node:test";
import {
  DEFAULT_PROFILE_LAYOUT,
  normalizeProfileLayout,
  parseProfileLayout,
  PROFILE_BLOCK_IDS,
  PROFILE_BLOCKS,
} from "../src/lib/profileLayout";

test("PROFILE_BLOCK_IDS совпадает с блоками и не содержит дублей", () => {
  assert.deepEqual(
    PROFILE_BLOCK_IDS,
    PROFILE_BLOCKS.map((block) => block.id)
  );
  assert.equal(new Set(PROFILE_BLOCK_IDS).size, PROFILE_BLOCK_IDS.length);
});

test("DEFAULT_PROFILE_LAYOUT покрывает все блоки ровно по одному разу", () => {
  const ids = DEFAULT_PROFILE_LAYOUT.map((block) => block.id);
  assert.equal(ids.length, PROFILE_BLOCKS.length);
  assert.deepEqual(new Set(ids), new Set(PROFILE_BLOCK_IDS));
});

test("parseProfileLayout для пустого значения возвращает копию дефолта", () => {
  for (const raw of [null, undefined, "", "[]", "{}"]) {
    const layout = parseProfileLayout(raw);
    assert.deepEqual(layout, DEFAULT_PROFILE_LAYOUT);
    assert.notEqual(layout, DEFAULT_PROFILE_LAYOUT, "возвращается новый массив");
    assert.notEqual(layout[0], DEFAULT_PROFILE_LAYOUT[0], "блоки не должны быть общими");
  }
});

test("parseProfileLayout сохраняет порядок и добавляет недостающие блоки", () => {
  const layout = parseProfileLayout(
    JSON.stringify([
      { id: "photos", visible: false, width: "half" },
      { id: "stats", visible: true, width: "full" },
    ])
  );

  assert.equal(layout[0].id, "photos");
  assert.equal(layout[0].visible, false);
  assert.equal(layout[1].id, "stats");
  assert.equal(layout.length, DEFAULT_PROFILE_LAYOUT.length);
  const ids = layout.map((block) => block.id);
  assert.equal(new Set(ids).size, ids.length);
});

test("parseProfileLayout пропускает не-объекты и чинит ширину с видимостью", () => {
  const layout = parseProfileLayout(
    JSON.stringify([null, 42, "stats", { id: "radar", width: "wide" }, { id: "top", visible: 0 }])
  );

  const radar = layout.find((block) => block.id === "radar");
  const top = layout.find((block) => block.id === "top");
  assert.deepEqual(radar, { id: "radar", visible: true, width: "half" });
  assert.deepEqual(top, { id: "top", visible: true, width: "half" });
});

test("normalizeProfileLayout возвращает дефолт для пустого массива", () => {
  const layout = normalizeProfileLayout([]);
  assert.deepEqual(layout, DEFAULT_PROFILE_LAYOUT);
  assert.notEqual(layout, null);
});

test("normalizeProfileLayout схлопывает дубликаты и добавляет остальные блоки", () => {
  const layout = normalizeProfileLayout([
    { id: "audio", visible: false, width: "full" },
    { id: "audio", visible: true, width: "half" },
    { id: "nope", visible: true, width: "full" },
  ]);
  assert.ok(layout);
  assert.equal(layout.length, DEFAULT_PROFILE_LAYOUT.length);
  assert.deepEqual(layout[0], { id: "audio", visible: false, width: "full" });
});

test("ширины 1/6-сетки сохраняются, а неизвестная сводится к половине", () => {
  const layout = normalizeProfileLayout([
    { id: "photos", width: "third" },
    { id: "audio", width: "two_thirds" },
    { id: "friends", width: "five_sixths" },
    { id: "top", width: "giant" },
  ]);
  assert.ok(layout);
  assert.equal(layout[0].width, "third");
  assert.equal(layout[1].width, "two_thirds");
  assert.equal(layout[2].width, "five_sixths");
  assert.equal(layout[3].width, "half");

  const parsed = parseProfileLayout(JSON.stringify([{ id: "friends", width: "third" }]));
  assert.equal(parsed[0].width, "third");
});

test("высота блока сохраняется и ограничивается разумными пределами", () => {
  const layout = normalizeProfileLayout([
    { id: "photos", width: "half", height: 420 },
    { id: "audio", height: 5 },
    { id: "top", height: 99999 },
    { id: "friends" },
  ]);
  assert.ok(layout);
  assert.equal(layout[0].height, 420);
  assert.equal(layout[1].height, 80);
  assert.equal(layout[2].height, 2000);
  assert.equal(layout[3].height, undefined);

  const parsed = parseProfileLayout(
    JSON.stringify([{ id: "friends", height: 360 }])
  );
  assert.equal(parsed[0].height, 360);
  assert.ok(!("height" in parseProfileLayout("[]")[1]));
});
