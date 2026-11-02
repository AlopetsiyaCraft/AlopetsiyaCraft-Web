import { NextRequest, NextResponse } from "next/server";
import { parseFormData, readLimitedBody } from "@/lib/httpBody";
import { auth } from "@/lib/auth";
import { db } from "@/lib/db";
import { users, capeHistory } from "@/lib/db/schema";
import { eq } from "drizzle-orm";
import { writeFile } from "fs/promises";
import { resolve, sep } from "path";
import { mkdirSync } from "fs";
import { createHash } from "crypto";
import sharp from "sharp";
import { uploadsDir } from "@/lib/uploads";

const MAX_BYTES = 2 * 1024 * 1024;
const MAX_BODY_BYTES = 3 * 1024 * 1024;
const MAX_INPUT_PIXELS = 40_000_000;
const MAX_SIDE = 512;
const ALLOWED_FORMATS = new Set(["png", "jpeg", "webp"]);

export async function POST(request: NextRequest) {
  try {
    const session = await auth();

    if (!session?.user?.id) {
      return NextResponse.json({ error: "Необходима авторизация" }, { status: 401 });
    }

    const rawBody = await readLimitedBody(request, MAX_BODY_BYTES);
    if (!rawBody) {
      return NextResponse.json(
        { error: "Тело запроса больше 3 МБ" },
        { status: 413 }
      );
    }

    const formData = await parseFormData(rawBody, request.headers.get("content-type"));
    if (!formData) {
      return NextResponse.json({ error: "Некорректные данные формы" }, { status: 400 });
    }

    const file = formData.get("cape");

    if (!(file instanceof File)) {
      return NextResponse.json({ error: "Файл обязателен" }, { status: 400 });
    }

    if (file.size > MAX_BYTES) {
      return NextResponse.json({ error: "Файл больше 2 МБ" }, { status: 400 });
    }

    // Ни SVG, ни HTML: формат определяем по содержимому через sharp.
    // Имя файла из запроса не используется вообще — только для проверки
    // формата, расширение назначаем сами после перекодирования.
    let buffer: Buffer;
    try {
      const input = Buffer.from(await file.arrayBuffer());
      const meta = await sharp(input, { limitInputPixels: MAX_INPUT_PIXELS }).metadata();
      if (
        !meta.format ||
        !ALLOWED_FORMATS.has(meta.format) ||
        !meta.width ||
        !meta.height
      ) {
        return NextResponse.json(
          { error: "Поддерживаются PNG, JPEG и WebP" },
          { status: 400 }
        );
      }
      if (meta.width > MAX_SIDE || meta.height > MAX_SIDE) {
        return NextResponse.json(
          { error: `Слишком большая картинка (максимум ${MAX_SIDE}×${MAX_SIDE})` },
          { status: 400 }
        );
      }
      // Перекодируем в PNG: убирает встроенные скрипты/метаданные и
      // гарантирует, что на диске лежит картинка, а не SVG под видом PNG.
      buffer = await sharp(input, { limitInputPixels: MAX_INPUT_PIXELS })
        .png()
        .toBuffer();
    } catch {
      return NextResponse.json(
        { error: "Не удалось прочитать картинку" },
        { status: 400 }
      );
    }

    const hash = createHash("md5").update(buffer).digest("hex").slice(0, 8);
    const filename = `cape-${session.user.id}-${Date.now()}-${hash}.png`;
    const capesDir = uploadsDir("capes");
    mkdirSync(capesDir, { recursive: true });
    const capesRoot = resolve(capesDir);
    const filepath = resolve(capesRoot, filename);
    if (!filepath.startsWith(capesRoot + sep)) {
      return NextResponse.json({ error: "Некорректный путь файла" }, { status: 400 });
    }

    await writeFile(filepath, buffer);

    const capeUrl = `/uploads/capes/${filename}`;

    await db
      .update(users)
      .set({ capeUrl })
      .where(eq(users.id, parseInt(session.user.id)))
      .run();

    const lastCape = await db
      .select({ capeUrl: capeHistory.capeUrl })
      .from(capeHistory)
      .where(eq(capeHistory.userId, parseInt(session.user.id)))
      .orderBy(capeHistory.id)
      .limit(1)
      .get();

    // Пропускаем запись, если загрузили ровно тот же файл (имя файла не
    // поменялось). Старые файлы не удаляем: каждая запись истории плащей
    // обязана показывать свою картинку, а не битую ссылку.
    if (!lastCape || lastCape.capeUrl !== capeUrl) {
      await db
        .insert(capeHistory)
        .values({
          userId: parseInt(session.user.id),
          capeUrl,
        })
        .run();
    }

    return NextResponse.json({ message: "Плащ обновлён", capeUrl });
  } catch (error) {
    console.error("Cape upload error:", error);
    return NextResponse.json({ error: "Ошибка загрузки" }, { status: 500 });
  }
}

export async function DELETE() {
  try {
    const session = await auth();

    if (!session?.user?.id) {
      return NextResponse.json({ error: "Необходима авторизация" }, { status: 401 });
    }

    await db
      .update(users)
      .set({ capeUrl: null })
      .where(eq(users.id, parseInt(session.user.id)))
      .run();

    return NextResponse.json({ message: "Плащ удалён" });
  } catch (error) {
    console.error("Cape delete error:", error);
    return NextResponse.json({ error: "Ошибка удаления" }, { status: 500 });
  }
}
