import type { MetadataRoute } from "next";

/**
 * Приватный сайт для друзей — поисковикам индексировать нечего.
 * Красивые превью ссылок в Telegram/Discord при этом работают через OG-теги.
 */
export default function robots(): MetadataRoute.Robots {
  return {
    rules: [{ userAgent: "*", disallow: "/" }],
  };
}
