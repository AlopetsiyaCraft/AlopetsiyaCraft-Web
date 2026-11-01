import assert from "node:assert/strict";
import test from "node:test";
import { splitLinks } from "../src/lib/linkify";

test("splitLinks оставляет обычный текст одним куском", () => {
  assert.deepEqual(splitLinks("привет, как дела?"), [
    { text: "привет, как дела?" },
  ]);
});

test("splitLinks находит http-ссылку в тексте", () => {
  const parts = splitLinks("смотри http://127.0.0.1:3000/profile/testik123 и всё");
  assert.deepEqual(parts, [
    { text: "смотри " },
    {
      text: "http://127.0.0.1:3000/profile/testik123",
      href: "http://127.0.0.1:3000/profile/testik123",
    },
    { text: " и всё" },
  ]);
});

test("splitLinks не съедает точку в конце предложения", () => {
  const parts = splitLinks("сайт https://example.com.");
  assert.equal(parts[0].text, "сайт ");
  assert.equal(parts[1].href, "https://example.com");
  assert.equal(parts[1].text, "https://example.com");
  assert.deepEqual(parts[2], { text: "." });
});

test("splitLinks добавляет https к www и понимает верхний регистр", () => {
  const parts = splitLinks("WWW.Example.com и HTTPS://ya.ru");
  assert.equal(parts[1].href, "https://WWW.Example.com");
  assert.equal(parts[2].text, " и ");
  assert.equal(parts[3].href, "HTTPS://ya.ru");
});

test("splitLinks находит несколько ссылок", () => {
  const parts = splitLinks("a http://a.ru b https://b.ru c");
  assert.deepEqual(
    parts.filter((part) => part.href).map((part) => part.href),
    ["http://a.ru", "https://b.ru"]
  );
});
