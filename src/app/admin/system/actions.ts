"use server";

import { revalidatePath } from "next/cache";
import { getAdminUser } from "@/lib/admin";
import { createBackup } from "@/lib/backups";

/** Кнопка «Создать бэкап» в админке. */
export async function createBackupAction() {
  const admin = await getAdminUser();
  if (!admin) return;
  await createBackup();
  revalidatePath("/admin/system");
}
