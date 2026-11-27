import assert from "node:assert/strict";
import test from "node:test";
import {
  buildNickPayload,
  buildTitlePayload,
  cosmeticStrings,
  legacyColor,
  nickString,
  sanitizeTitle,
  titleGameString,
} from "../src/lib/cosmetics";

test("sanitizeTitle убирает теги и лишние пробелы", () => {
  assert.equal(sanitizeTitle("  <gradient>Легенда</gradient>  "), "Легенда");
  assert.equal(sanitizeTitle("A  B"), "A B");
});

test("title payload хранит legacy-цвет для Fen's", () => {
  const payload = buildTitlePayload("Легенда", "solid", ["#f2c94c"]);
  assert.equal(payload.title, "Легенда");
  assert.equal(payload.style, "solid");
  assert.equal(payload.titleGame, "&eЛегенда");
  assert.equal(legacyColor("#000000"), "&0");
});

test("nickname: solid и gradient", () => {
  assert.equal(
    nickString("Alex", buildNickPayload("solid", ["#5d9c3c"])),
    "&#5d9c3cAlex"
  );
  assert.equal(
    nickString("Alex", buildNickPayload("gradient", ["#5d9c3c", "#f2c94c"])),
    "<gradient:#5d9c3c:#f2c94c>Alex</gradient>"
  );
});

test("cosmeticStrings отдаёт titleGame/titleChat/nickString", () => {
  const title = JSON.stringify(buildTitlePayload("Легенда", "gradient", ["#f2c94c", "#5d9c3c"]));
  const nick = JSON.stringify(buildNickPayload("gradient", ["#5d9c3c", "#f2c94c"]));
  const strings = cosmeticStrings("Alex", "Легенда", title, nick, null);
  assert.equal(strings.titleGame, "&eЛегенда");
  assert.equal(
    strings.titleChat,
    "<gradient:#f2c94c:#5d9c3c>Легенда</gradient>"
  );
  assert.ok(!strings.titleChat.includes("["));
  assert.equal(strings.nickString, "<gradient:#5d9c3c:#f2c94c>Alex</gradient>");
});

test("старый nickColor остаётся запасным вариантом", () => {
  const strings = cosmeticStrings("Alex", null, null, null, "purple");
  assert.equal(strings.nickString, "&#a855f7Alex");
});

test("titleGameString не теряет предвычисленный legacy-титул", () => {
  assert.equal(
    titleGameString("Новое имя", { title: "Старое", titleGame: "&6Старое" }),
    "&6Старое"
  );
});
