import { NextRequest, NextResponse } from "next/server";
import { auth } from "@/lib/auth";
import { parseFormData, readLimitedBody } from "@/lib/httpBody";
import { db } from "@/lib/db";
import { screenshots } from "@/lib/db/schema";
import { writeFile } from "fs/promises";
import { resolve, sep } from "path";
import { mkdirSync } from "fs";
import { randomUUID } from "crypto";
import sharp from "sharp";
import { uploadsRoot } from "@/lib/uploads";

const MAX_BYTES = 12 * 1024 * 1024;
const MAX_INPUT_PIXELS = 40_000_000;
const FORMAT_TO_EXT: Record<string, string> = {
  png: "png",
  jpeg: "jpg",
  webp: "webp",
};

export async function POST(request: NextRequest) {
  try {
    const session = await auth();

    if (!session?.user?.id) {
      return NextResponse.json({ error: "Необходима авторизация" }, { status: 401 });
    }

    const rawBody = await readLimitedBody(request, MAX_BYTES + 1024 * 1024);
    if (!rawBody) {
      return NextResponse.json({ error: "Тело запроса слишком большое" }, { status: 413 });
    }
    const formData = await parseFormData(rawBody, request.headers.get("content-type"));
    if (!formData) {
      return NextResponse.json({ error: "Некорректные данные формы" }, { status: 400 });
    }
    const file = formData.get("file");
    const seasonId = formData.get("seasonId") as string;
    const caption = formData.get("caption") as string;

    if (!(file instanceof File) || !seasonId) {
      return NextResponse.json(
        { error: "Файл и сезон обязательны" },
        { status: 400 }
      );
    }

    if (file.size > MAX_BYTES) {
      return NextResponse.json({ error: "Файл больше 12 МБ" }, { status: 400 });
    }

    // Формат определяем по содержимому, а не по имени/заявленному MIME:
    // file.name полностью игнорируется и в путь не попадает.
    let buffer: Buffer;
    let ext: string;
    try {
      const input = Buffer.from(await file.arrayBuffer());
      const meta = await sharp(input, { limitInputPixels: MAX_INPUT_PIXELS }).metadata();
      ext = meta.format ? FORMAT_TO_EXT[meta.format] ?? "" : "";
      if (!ext || !meta.width || !meta.height) {
        return NextResponse.json(
          { error: "Поддерживаются PNG, JPEG и WebP" },
          { status: 400 }
        );
      }
      // Перекодируем: отсекает встроенные скрипты, метаданные и
      // гарантирует, что на диске лежит именно картинка.
      buffer = await sharp(input, { limitInputPixels: MAX_INPUT_PIXELS })
        .webp({ quality: 88 })
        .toBuffer();
      ext = "webp";
    } catch {
      return NextResponse.json(
        { error: "Не удалось прочитать картинку" },
        { status: 400 }
      );
    }

    const filename = `${randomUUID()}.${ext}`;
    const uploadsDirPath = resolve(uploadsRoot());
    mkdirSync(uploadsDirPath, { recursive: true });
    const filepath = resolve(uploadsDirPath, filename);
    // Страховка: итоговый путь обязан остаться внутри data/uploads.
    if (!filepath.startsWith(uploadsDirPath + sep)) {
      return NextResponse.json({ error: "Некорректный путь файла" }, { status: 400 });
    }

    await writeFile(filepath, buffer);

    const imageUrl = `/uploads/${filename}`;

    const result = await db
      .insert(screenshots)
      .values({
        userId: parseInt(session.user.id),
        seasonId: parseInt(seasonId),
        imageUrl,
        caption: caption ? caption.slice(0, 500) : null,
      })
      .returning()
      .get();

    return NextResponse.json(
      { message: "Скриншот загружен", id: result.id },
      { status: 201 }
    );
  } catch (error) {
    console.error("Upload error:", error);
    return NextResponse.json(
      { error: "Ошибка загрузки" },
      { status: 500 }
    );
  }
}
