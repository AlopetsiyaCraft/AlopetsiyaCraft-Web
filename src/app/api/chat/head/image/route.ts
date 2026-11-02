import { NextRequest, NextResponse } from "next/server";
import { eq } from "drizzle-orm";
import sharp from "sharp";
import { stat } from "fs/promises";
import { db } from "@/lib/db";
import { users } from "@/lib/db/schema";
import { resolveUploadPath } from "@/lib/uploads";

export const runtime = "nodejs";

// Скин — маленькая картинка (64×64/128×128). Лимиты защищают публичный
// рендер от decompression bomb: без них PNG 60000×60000 съедал гигабайты
// памяти на каждый запрос.
const MAX_SKIN_BYTES = 2 * 1024 * 1024;
const MAX_INPUT_PIXELS = 40_000_000;
const MAX_SKIN_SIDE = 512;
const RENDER_TIMEOUT_SECONDS = 5;

/**
 * PNG головы игрока (128x128): базовый слой (8,8) + оверлей (40,8)
 * со смешиванием по альфе — как голова в игре и на сайте.
 * Публичный, используется Discord-ботом для аватарки участников
 * (server avatar) и может использоваться где угодно ещё.
 *
 * GET /api/chat/head/image?nickname=AlexMilash
 */
export async function GET(request: NextRequest) {
  const nickname = (request.nextUrl.searchParams.get("nickname") ?? "").trim().slice(0, 32);
  if (!nickname) {
    return NextResponse.json({ error: "nickname обязателен" }, { status: 400 });
  }

  const user = await db
    .select({ skinUrl: users.skinUrl })
    .from(users)
    .where(eq(users.nickname, nickname))
    .limit(1)
    .get();
  if (!user?.skinUrl) {
    return NextResponse.json({ error: "Скин не найден" }, { status: 404 });
  }

  const path = resolveUploadPath(user.skinUrl);
  if (!path) {
    return NextResponse.json({ error: "Некорректный путь скина" }, { status: 404 });
  }

  // Проверяем файл до декодирования: размер на диске и реальные размеры
  // картинки. sharp с limitInputPixels не даст развернуть бомбу в память.
  const info = await stat(path).catch(() => null);
  if (!info || !info.isFile() || info.size > MAX_SKIN_BYTES) {
    return NextResponse.json({ error: "Файл скина слишком большой" }, { status: 413 });
  }

  let png: Buffer;
  try {
    const opts = { limitInputPixels: MAX_INPUT_PIXELS };
    const meta = await sharp(path, opts).metadata();
    if (
      !meta.width ||
      !meta.height ||
      meta.width > MAX_SKIN_SIDE ||
      meta.height > MAX_SKIN_SIDE ||
      meta.width < 48 ||
      meta.height < 16
    ) {
      return NextResponse.json({ error: "Некорректный размер скина" }, { status: 400 });
    }

    const base = sharp(path, opts)
      .timeout({ seconds: RENDER_TIMEOUT_SECONDS })
      .extract({ left: 8, top: 8, width: 8, height: 8 });
    const overlay = sharp(path, opts)
      .timeout({ seconds: RENDER_TIMEOUT_SECONDS })
      .extract({ left: 40, top: 8, width: 8, height: 8 });
    // Оверлей заранее масштабируем до размера базы, иначе composite положит его 8x8 в угол.
    const overlayBuf = await overlay.resize(128, 128, { kernel: "nearest" }).png().toBuffer();
    png = await base
      .resize(128, 128, { kernel: "nearest" })
      .composite([{ input: overlayBuf, blend: "over" }])
      .png()
      .toBuffer();
  } catch {
    return NextResponse.json({ error: "Не удалось отрендерить голову" }, { status: 500 });
  }

  return new NextResponse(new Uint8Array(png), {
    headers: {
      "Content-Type": "image/png",
      "Cache-Control": "public, max-age=3600",
    },
  });
}