import test from "node:test";
import assert from "node:assert/strict";
import { clientIpFromHeaders } from "@/lib/loginRateLimit";

function headers(init: Record<string, string>): Headers {
  const h = new Headers();
  for (const [k, v] of Object.entries(init)) h.set(k, v);
  return h;
}

test("CF-Connecting-IP имеет приоритет над X-Forwarded-For", () => {
  const ip = clientIpFromHeaders(
    headers({ "cf-connecting-ip": "203.0.113.7", "x-forwarded-for": "1.1.1.1" })
  );
  assert.equal(ip, "203.0.113.7");
});

test("за локальным туннелем берётся первый хоп XFF", () => {
  const ip = clientIpFromHeaders(
    headers({ "x-forwarded-for": "203.0.113.7, 127.0.0.1" })
  );
  assert.equal(ip, "203.0.113.7");
});

test("без туннеля берётся последний публичный хоп", () => {
  const ip = clientIpFromHeaders(
    headers({ "x-forwarded-for": "10.0.0.2, 203.0.113.7" })
  );
  assert.equal(ip, "203.0.113.7");
});

test("X-Real-IP используется, если нет CF и XFF", () => {
  const ip = clientIpFromHeaders(headers({ "x-real-ip": "198.51.100.9" }));
  assert.equal(ip, "198.51.100.9");
});

test("без заголовков возвращается unknown", () => {
  assert.equal(clientIpFromHeaders(headers({})), "unknown");
  assert.equal(clientIpFromHeaders(null), "unknown");
});
