import assert from "node:assert/strict";
import test from "node:test";
import {
  nickColorValue,
  parseFeaturedAchievements,
  parseSocials,
  profileBackgroundStyle,
  profileFrameStyle,
  socialHref,
} from "../src/lib/profileCustomization";

test("profileFrameStyle без рамки возвращает пустой стиль", () => {
  assert.deepEqual(profileFrameStyle(undefined), {});
  assert.deepEqual(profileFrameStyle(null), {});
  assert.deepEqual(profileFrameStyle("none"), {});
  assert.deepEqual(profileFrameStyle(""), {});
});

test("profileFrameStyle игнорирует неизвестный id", () => {
  assert.deepEqual(profileFrameStyle("diamond-unknown"), {});
});

test("profileFrameStyle по умолчанию рисует рамку 4px", () => {
  assert.deepEqual(profileFrameStyle("gold"), {
    boxShadow: "0 0 0 4px #f2c94c, 4px 4px 0 rgba(0,0,0,0.55)",
  });
  assert.deepEqual(profileFrameStyle("purple"), {
    boxShadow: "0 0 0 4px #a855f7, 4px 4px 0 rgba(0,0,0,0.55)",
  });
});

test("profileFrameStyle учитывает толщину", () => {
  assert.deepEqual(profileFrameStyle("green", 2), {
    boxShadow: "0 0 0 2px #7dbb52, 2px 2px 0 rgba(0,0,0,0.55)",
  });
  assert.deepEqual(profileFrameStyle("blue", 0), {
    boxShadow: "0 0 0 1px #4a90e2, 1px 1px 0 rgba(0,0,0,0.55)",
  });
  assert.deepEqual(profileFrameStyle("red", 2.6), {
    boxShadow: "0 0 0 3px #d64545, 3px 3px 0 rgba(0,0,0,0.55)",
  });
});

test("nickColorValue понимает пресеты и кастомный hex", () => {
  assert.equal(nickColorValue(null), null);
  assert.equal(nickColorValue("default"), null);
  assert.equal(nickColorValue("gold"), "#f2c94c");
  assert.equal(nickColorValue("#AABBCC"), "#AABBCC");
  assert.equal(nickColorValue("#abc"), null);
  assert.equal(nickColorValue("unknown"), null);
});

test("profileBackgroundStyle отдаёт градиент для пресета и hex", () => {
  assert.deepEqual(profileBackgroundStyle(null), {});
  assert.deepEqual(profileBackgroundStyle("unknown"), {});
  assert.ok(profileBackgroundStyle("grass")?.background?.startsWith("linear-gradient"));
  assert.deepEqual(profileBackgroundStyle("#112233"), {
    background: "linear-gradient(135deg, #0d0d0d 0%, #112233 100%)",
  });
});

test("parseSocials фильтрует мусор и обрезает значения", () => {
  assert.deepEqual(parseSocials(null), {});
  assert.deepEqual(parseSocials("{not json"), {});
  assert.deepEqual(parseSocials(JSON.stringify({ unknown: "x", github: "  ", telegram: "  @user  " })), {
    telegram: "@user",
  });
});

test("socialHref собирает безопасные ссылки", () => {
  assert.equal(socialHref("website", "example.com"), "https://example.com");
  assert.equal(socialHref("website", "https://example.com"), "https://example.com");
  assert.equal(socialHref("discord", "user#1234"), null);
  assert.equal(socialHref("discord", "https://discord.gg/abc"), "https://discord.gg/abc");
  assert.equal(socialHref("telegram", "@durov"), "https://t.me/durov");
  assert.equal(socialHref("github", "https://github.com/torvalds/"), "https://github.com/torvalds");
  assert.equal(socialHref("twitch", ""), null);
});

test("parseFeaturedAchievements оставляет только положительные id", () => {
  assert.deepEqual(parseFeaturedAchievements(null), []);
  assert.deepEqual(parseFeaturedAchievements("not json"), []);
  assert.deepEqual(parseFeaturedAchievements(JSON.stringify({ id: 1 })), []);
  assert.deepEqual(parseFeaturedAchievements(JSON.stringify([3, -1, 0, "7", 2.5, 4, 5, 6])), [3, 7, 4]);
});
