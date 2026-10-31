import { NextResponse } from "next/server";
import { getAdminUser } from "@/lib/admin";
import { createBackup, listBackups } from "@/lib/backups";

export const dynamic = "force-dynamic";

export async function GET() {
  if (!(await getAdminUser())) {
    return NextResponse.json({ error: "Недостаточно прав" }, { status: 403 });
  }
  return NextResponse.json({ backups: listBackups() });
}

export async function POST() {
  if (!(await getAdminUser())) {
    return NextResponse.json({ error: "Недостаточно прав" }, { status: 403 });
  }
  try {
    const backup = await createBackup();
    return NextResponse.json({ backup }, { status: 201 });
  } catch (error) {
    return NextResponse.json(
      { error: error instanceof Error ? error.message : "Не удалось создать бэкап" },
      { status: 500 }
    );
  }
}
