import type { Metadata, Viewport } from "next";
import localFont from "next/font/local";
import AnalyticsTracker from "@/components/AnalyticsTracker";
import InGameMode from "@/components/InGameMode";
import Providers from "@/components/Providers";
import TelegramWebApp from "@/components/TelegramWebApp";
import "./globals.css";

/**
 * Monocraft — пиксельный моноширинный шрифт в духе Minecraft.
 * Содержит полную кириллицу (в отличие от VT323) и настоящие веса,
 * поэтому используется и для интерфейса, и для цифр/IP.
 */
const monocraft = localFont({
  src: [
    { path: "./fonts/Monocraft-Regular.ttf", weight: "400", style: "normal" },
    { path: "./fonts/Monocraft-SemiBold.ttf", weight: "600", style: "normal" },
    { path: "./fonts/Monocraft-Bold.ttf", weight: "700", style: "normal" },
  ],
  variable: "--font-pixel",
  display: "swap",
  fallback: ["Courier New", "monospace"],
});

const SITE_TITLE = "АлопецияКрафт — Minecraft-сервер";
const SITE_DESCRIPTION =
  "Официальный сайт Minecraft-сервера АлопецияКрафт: карта мира, статистика, галерея, достижения и чат.";
const OG_IMAGE = {
  url: "/og.png",
  width: 1200,
  height: 630,
  alt: "АлопецияКрафт",
};

export const metadata: Metadata = {
  metadataBase: new URL(process.env.WEBSITE_URL || "http://localhost:3000"),
  title: {
    default: SITE_TITLE,
    template: "%s · АлопецияКрафт",
  },
  description: SITE_DESCRIPTION,
  // Приватный сайт: не индексируем, но OG-превью для мессенджеров оставляем.
  robots: { index: false, follow: false },
  openGraph: {
    type: "website",
    locale: "ru_RU",
    siteName: "АлопецияКрафт",
    title: SITE_TITLE,
    description: SITE_DESCRIPTION,
    images: [OG_IMAGE],
  },
  twitter: {
    card: "summary_large_image",
    title: SITE_TITLE,
    description: SITE_DESCRIPTION,
    images: ["/og.png"],
  },
};

export const viewport: Viewport = {
  width: "device-width",
  initialScale: 1,
  viewportFit: "cover",
  themeColor: "#121212",
};

export default function RootLayout({
  children,
}: Readonly<{
  children: React.ReactNode;
}>) {
  return (
    <html
      lang="ru"
      className={`${monocraft.variable} h-full`}
      suppressHydrationWarning
    >
      <head>
        {/* Синхронный скрипт темы намеренный: класс ставится до отрисовки (анти-FOUC). Вынесен в файл, т.к. инлайн-скрипты в дереве React дают warning в консоли. */}
        {/* eslint-disable-next-line @next/next/no-sync-scripts */}
        <script src="/theme-init.js" />
        {/* Диагностика: показывает причину, если JS не загрузился и кнопки мертвы. */}
        {/* eslint-disable-next-line @next/next/no-sync-scripts */}
        <script src="/diag.js" />
        {/* SDK Telegram Mini App грузится только внутри Telegram — см.
            components/TelegramWebApp.tsx. На обычных страницах внешний
            скрипт не запрашивается и не тормозит загрузку. */}
      </head>
      <body className="min-h-full flex flex-col">
        <InGameMode />
        <TelegramWebApp />
        <AnalyticsTracker />
        <Providers>{children}</Providers>
      </body>
    </html>
  );
}
