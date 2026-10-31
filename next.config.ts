import path from "path";
import type { NextConfig } from "next";

const nextConfig: NextConfig = {
  // На машине пользователя лежит лишний C:\Users\123\package-lock.json,
  // из-за которого Next неверно определяет корень проекта. Указываем явно.
  outputFileTracingRoot: path.resolve(process.cwd()),
  // Dev-сервер доступен и по локальной сети (Radmin/телефон) — без этого
  // Next блокирует клиентские запросы и HMR с не-Localhost origin: страница
  // отрисовывается, но React не гидрируется и кнопки не нажимаются.
  allowedDevOrigins: [
    "192.168.*.*", // любая домашняя сеть 192.168.x.x (телефон, планшет)
    "10.*.*.*", // другие локальные подсети
    "172.*.*.*",
    "**.local", // имя компьютера в локальной сети (Bonjour)
    "192.168.0.187", // старые адреса (Windows-машина / Radmin)
    "192.168.0.88",
    "26.80.76.48",
    "**.trycloudflare.com", // туннель для Telegram Mini App
    "**.ngrok-free.app",
    "**.ngrok-free.dev",
    "**.ngrok.io",
    "**.lhr.life",
    "**.serveousercontent.com",
    "**.pinggy.link",
    "**.pinggy.io",
    "**.loca.lt",
    "**.tunnelmole.net",
    "**.tuna.am",
    "**.cloudpub.ru",
    "**.fortunnels.ru",
    "**.probross.ru",
  ],
  experimental: {
    // Серверные действия (вход, регистрация) должны приниматься и с HTTPS-туннеля:
    // без этого Next отклоняет их из-за несовпадения Origin (Telegram Mini App).
    serverActions: {
      allowedOrigins: [
        "**.trycloudflare.com",
        "**.ngrok-free.app",
        "**.ngrok-free.dev",
        "**.ngrok.io",
        "**.lhr.life",
        "**.serveousercontent.com",
        "**.pinggy.link",
        "**.pinggy.io",
        "**.loca.lt",
        "**.tunnelmole.net",
        "**.tuna.am",
        "**.cloudpub.ru",
        "**.fortunnels.ru",
        "**.probross.ru",
      ],
    },
  },
  async headers() {
    // Базовые заголовки безопасности. CSP мягкий к инлайн-скриптам Next
    // и SDK Telegram, но запрещает внешние скрипты и объекты.
    const csp = [
      "default-src 'self'",
      "base-uri 'self'",
      "object-src 'none'",
      "form-action 'self'",
      "frame-ancestors 'self'",
      "script-src 'self' 'unsafe-inline' https://telegram.org",
      "style-src 'self' 'unsafe-inline'",
      "img-src 'self' data: blob:",
      "font-src 'self' data:",
      "media-src 'self' blob:",
      "connect-src 'self'",
      "worker-src 'self' blob:",
      // Карта BlueMap открывается в iframe с локального/внешнего адреса.
      "frame-src 'self' http: https:",
    ].join("; ");

    return [
      {
        source: "/(.*)",
        headers: [
          { key: "Content-Security-Policy", value: csp },
          { key: "X-Content-Type-Options", value: "nosniff" },
          { key: "X-Frame-Options", value: "SAMEORIGIN" },
          { key: "Referrer-Policy", value: "strict-origin-when-cross-origin" },
          { key: "Permissions-Policy", value: "camera=(), microphone=(), geolocation=()" },
          {
            key: "Strict-Transport-Security",
            value: "max-age=31536000; includeSubDomains",
          },
        ],
      },
    ];
  },
};

export default nextConfig;