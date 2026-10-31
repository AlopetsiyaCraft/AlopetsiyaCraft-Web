import { existsSync, mkdirSync, readdirSync, statSync, unlinkSync } from "node:fs";
import path from "node:path";
import { sql } from "drizzle-orm";
import { db } from "@/lib/db";

/**
 * Резервные копии SQLite-базы сайта (инвентари, пользователи, чат, магазин…).
 * Копия делается через `VACUUM INTO` — это консистентный снимок даже при
 * активных запросах, в отличие от простого копирования файла.
 */

const DB_PATH = (process.env.DATABASE_URL ?? "file:./data/database.db").replace(/^file:/, "");
export const BACKUP_DIR = path.resolve(process.env.BACKUP_DIR ?? "./data/backups");
const KEEP_BACKUPS = 14;

export interface BackupFile {
  name: string;
  size: number;
  createdAt: number;
}

/** Список резервных копий, новые сверху. */
export function listBackups(): BackupFile[] {
  if (!existsSync(BACKUP_DIR)) return [];
  return readdirSync(BACKUP_DIR)
    .filter((name) => /^database-.+\.db$/.test(name))
    .map((name) => {
      const stat = statSync(path.join(BACKUP_DIR, name));
      return { name, size: stat.size, createdAt: stat.mtimeMs };
    })
    .sort((a, b) => b.createdAt - a.createdAt);
}

/**
 * Создаёт новую резервную копию и удаляет самые старые, оставляя KEEP_BACKUPS.
 */
export async function createBackup(): Promise<BackupFile> {
  if (!DB_PATH || DB_PATH === ":memory:") {
    throw new Error("Резервное копирование доступно только для файловой базы");
  }
  mkdirSync(BACKUP_DIR, { recursive: true });

  const stamp = new Date().toISOString().replace(/[:.]/g, "-");
  const name = `database-${stamp}.db`;
  const destination = path.join(BACKUP_DIR, name);

  await db.run(sql.raw(`VACUUM INTO '${destination.replace(/'/g, "''")}'`));

  for (const old of listBackups().slice(KEEP_BACKUPS)) {
    try {
      unlinkSync(path.join(BACKUP_DIR, old.name));
    } catch {
      // не критично: старую копию можно удалить вручную
    }
  }

  const created = listBackups().find((file) => file.name === name);
  return created ?? { name, size: statSync(destination).size, createdAt: Date.now() };
}
