import { readFile } from "node:fs/promises";
import path from "node:path";
import { NextResponse } from "next/server";
import { getAdminUser } from "@/lib/admin";
import { BACKUP_DIR, listBackups } from "@/lib/backups";

export const dynamic = "force-dynamic";

/** Скачивание резервной копии (только админ). */
export async function GET(
  _request: Request,
  { params }: { params: Promise<{ name: string }> }
) {
  if (!(await getAdminUser())) {
    return NextResponse.json({ error: "Недостаточно прав" }, { status: 403 });
  }

  const { name } = await params;
  const safe =
    /^database-[A-Za-z0-9._-]+\.db$/.test(name) &&
    listBackups().some((backup) => backup.name === name);
  if (!safe) {
    return NextResponse.json({ error: "Файл не найден" }, { status: 404 });
  }

  try {
    const bytes = await readFile(path.join(BACKUP_DIR, name));
    return new Response(new Uint8Array(bytes), {
      headers: {
        "Content-Type": "application/octet-stream",
        "Content-Disposition": `attachment; filename="${name}"`,
        "Cache-Control": "no-store",
      },
    });
  } catch {
    return NextResponse.json({ error: "Не удалось прочитать файл" }, { status: 500 });
  }
}
