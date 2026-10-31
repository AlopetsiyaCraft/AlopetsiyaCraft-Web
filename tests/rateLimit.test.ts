import assert from "node:assert/strict";
import test from "node:test";
import { rateLimit, resetRateLimit } from "../src/lib/rateLimit";

/**
 * Счётчики живут в globalThis и переживают тесты, поэтому каждому тесту даём
 * уникальный ключ — иначе соседние проверки будут видеть чужие вызовы.
 */
let seq = 0;
function uniqueKey(name: string): string {
  seq += 1;
  return `test:rateLimit:${process.pid}:${Date.now()}:${seq}:${name}`;
}

function sleep(ms: number): Promise<void> {
  return new Promise((resolve) => setTimeout(resolve, ms));
}

test("rateLimit пропускает limit вызовов, затем блокирует", () => {
  const key = uniqueKey("limit");
  const limit = 3;
  const windowMs = 5_000;

  for (let i = 0; i < limit; i += 1) {
    const result = rateLimit(key, limit, windowMs);
    assert.equal(result.ok, true, `вызов ${i + 1} должен проходить`);
    assert.equal(result.retryAfterMs, 0, "пока лимит не достигнут, ждать не нужно");
  }

  const blocked = rateLimit(key, limit, windowMs);
  assert.equal(blocked.ok, false);
  assert.ok(blocked.retryAfterMs > 0, "должно вернуться время до сброса");
  assert.ok(blocked.retryAfterMs <= windowMs, "ожидание не больше окна");
});

test("rateLimit сбрасывает окно после истечения windowMs", async () => {
  const key = uniqueKey("window");
  const limit = 2;
  const windowMs = 150;

  assert.equal(rateLimit(key, limit, windowMs).ok, true);
  assert.equal(rateLimit(key, limit, windowMs).ok, true);
  assert.equal(rateLimit(key, limit, windowMs).ok, false);

  await sleep(windowMs + 100);

  const afterWindow = rateLimit(key, limit, windowMs);
  assert.equal(afterWindow.ok, true, "после окна счётчик начинается заново");
  assert.equal(afterWindow.retryAfterMs, 0);
});

test("resetRateLimit очищает счётчик ключа", () => {
  const key = uniqueKey("reset");
  const limit = 1;
  const windowMs = 5_000;

  assert.equal(rateLimit(key, limit, windowMs).ok, true);
  assert.equal(rateLimit(key, limit, windowMs).ok, false);

  resetRateLimit(key);

  const afterReset = rateLimit(key, limit, windowMs);
  assert.equal(afterReset.ok, true);
  assert.equal(afterReset.retryAfterMs, 0);
});

test("rateLimit считает разные ключи независимо", () => {
  const keyA = uniqueKey("a");
  const keyB = uniqueKey("b");
  const limit = 1;
  const windowMs = 5_000;

  assert.equal(rateLimit(keyA, limit, windowMs).ok, true);
  assert.equal(rateLimit(keyA, limit, windowMs).ok, false);

  const firstB = rateLimit(keyB, limit, windowMs);
  assert.equal(firstB.ok, true, "лимит другого ключа не должен мешать");
  assert.equal(firstB.retryAfterMs, 0);
});
