import { NextRequest, NextResponse } from "next/server";
import { parseFormData, readLimitedBody } from "@/lib/httpBody";
import { auth } from "@/lib/auth";
import { db } from "@/lib/db";
import { users, skinHistory } from "@/lib/db/schema";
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

    const file = formData.get("skin");

    if (!(file instanceof File)) {
      return NextResponse.json({ error: "Файл обязателен" }, { status: 400 });
    }

    if (file.size > MAX_BYTES) {
      return NextResponse.json({ error: "Файл больше 2 МБ" }, { status: 400 });
    }

    // Формат проверяем по содержимому через sharp, а не по имени файла:
    // перекодирование в PNG заодно убирает метаданные и встроенные скрипты.
    let buffer: Buffer;
    try {
      const input = Buffer.from(await file.arrayBuffer());
      const meta = await sharp(input, { limitInputPixels: MAX_INPUT_PIXELS }).metadata();
      if (meta.format !== "png" || !meta.width || !meta.height) {
        return NextResponse.json(
          { error: "Только PNG файлы (стандартный формат скина Minecraft)" },
          { status: 400 }
        );
      }
      if (meta.width > MAX_SIDE || meta.height > MAX_SIDE) {
        return NextResponse.json(
          { error: `Слишком большая картинка (максимум ${MAX_SIDE}×${MAX_SIDE})` },
          { status: 400 }
        );
      }
      buffer = await sharp(input, { limitInputPixels: MAX_INPUT_PIXELS })
        .png()
        .toBuffer();
    } catch {
      return NextResponse.json(
        { error: "Не удалось прочитать картинку" },
        { status: 400 }
      );
    }

    // Уникальное имя файла: история скинов хранит URL каждой загрузки, и у
    // каждой миниатюры должна быть своя неизменная картинка. Раньше файл
    // перезаписывался одним и тем же именем, и все записи истории смотрели
    // на текущий скин.
    const hash = createHash("md5").update(buffer).digest("hex").slice(0, 8);
    const filename = `skin-${session.user.id}-${Date.now()}-${hash}.png`;
    const skinsDir = uploadsDir("skins");
    mkdirSync(skinsDir, { recursive: true });
    const skinsRoot = resolve(skinsDir);
    const filepath = resolve(skinsRoot, filename);
    if (!filepath.startsWith(skinsRoot + sep)) {
      return NextResponse.json({ error: "Некорректный путь файла" }, { status: 400 });
    }

    await writeFile(filepath, buffer);

    const skinUrl = `/uploads/skins/${filename}`;

    await db
      .update(users)
      .set({ skinUrl })
      .where(eq(users.id, parseInt(session.user.id)))
      .run();

    await db
      .insert(skinHistory)
      .values({
        userId: parseInt(session.user.id),
        skinUrl,
      })
      .run();

    return NextResponse.json({ message: "Скин обновлён", skinUrl });
  } catch (error) {
    console.error("Skin upload error:", error);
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
      .set({ skinUrl: null })
      .where(eq(users.id, parseInt(session.user.id)))
      .run();

    return NextResponse.json({ message: "Скин удалён" });
  } catch (error) {
    console.error("Skin delete error:", error);
    return NextResponse.json({ error: "Ошибка удаления" }, { status: 500 });
  }
}
