import assert from "node:assert/strict";
import test from "node:test";
import {
  bldToChips,
  CHIPS_PER_BLD,
  chipsSpentForBld,
  chipsToBld,
  DISC_PRICE_BLD,
  formatCurrency,
  SELL_CHIPS_PER_BLD,
} from "../src/lib/currency";

test("курсы обмена валют согласованы", () => {
  assert.equal(CHIPS_PER_BLD, 25);
  assert.equal(SELL_CHIPS_PER_BLD, CHIPS_PER_BLD);
  assert.equal(DISC_PRICE_BLD, 10);
});

test("bldToChips переводит болды в фишки один к одному по курсу", () => {
  assert.equal(bldToChips(0), 0);
  assert.equal(bldToChips(1), 25);
  assert.equal(bldToChips(4), 100);
  assert.equal(bldToChips(1.5), 37.5);
});

test("chipsToBld округляет вниз до целых пачек", () => {
  assert.equal(chipsToBld(0), 0);
  assert.equal(chipsToBld(24), 0);
  assert.equal(chipsToBld(25), 1);
  assert.equal(chipsToBld(49), 1);
  assert.equal(chipsToBld(50), 2);
});

test("chipsSpentForBld возвращает только потраченные фишки", () => {
  assert.equal(chipsSpentForBld(0), 0);
  assert.equal(chipsSpentForBld(24), 0);
  assert.equal(chipsSpentForBld(49), 25);
  assert.equal(chipsSpentForBld(120), 100);
});

test("formatCurrency разделяет тысячи", () => {
  // ru-RU использует неразрывные пробелы, поэтому нормализуем их перед сравнением.
  const normalize = (value: number) => formatCurrency(value).replace(/\s/g, " ");
  assert.equal(normalize(0), "0");
  assert.equal(normalize(999), "999");
  assert.equal(normalize(12_345), "12 345");
  assert.equal(normalize(1_234_567), "1 234 567");
});
