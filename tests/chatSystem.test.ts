import assert from "node:assert/strict";
import test from "node:test";
import { SYSTEM_NICKNAME, SYSTEM_SKIN } from "../src/lib/chatSystem";

test("служебный ник System не меняется", () => {
  assert.equal(SYSTEM_NICKNAME, "System");
});

test("служебный скин System указывает на аватар из public", () => {
  assert.equal(SYSTEM_SKIN, "/avatars/system.png");
  assert.ok(SYSTEM_SKIN.startsWith("/avatars/"));
  assert.ok(SYSTEM_SKIN.endsWith(".png"));
});
