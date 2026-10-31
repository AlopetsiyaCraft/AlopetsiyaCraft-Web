import "dotenv/config";
import { spawn } from "node:child_process";
import { existsSync, readdirSync, statSync, unlinkSync } from "node:fs";
import path from "node:path";
import { createBackup } from "../src/lib/backups";

/**
 * Полная резервная копия сайта: база (консистентный снимок), загруженные
 * файлы (фото, скины, плащи), конфиги и код. Секреты (.env) попадают в
 * архив, поэтому он лежит в data/backups (папка в .gitignore).
 *
 * Запуск: npm run backup
 * Если архив получается больше 1 ГБ — он удаляется и скрипт завершается ошибкой.
 */
const MAX_BYTES = 1024 * 1024 * 1024; // 1 ГБ
const KEEP_FULL = 5;
const BACKUP_DIR = path.resolve(process.env.BACKUP_DIR ?? "./data/backups");
const PROJECT_ROOT = process.cwd();

function runTar(destination: string, entries: string[]): Promise<void> {
  return new Promise((resolve, reject) => {
    const child = spawn("tar", ["-czf", destination, "-C", PROJECT_ROOT, ...entries], {
      stdio: ["ignore", "ignore", "pipe"],
    });
    let stderr = "";
    child.stderr.on("data", (chunk) => {
      stderr += String(chunk);
    });
    child.on("error", reject);
    child.on("close", (code) => {
      if (code === 0) resolve();
      else reject(new Error(`tar завершился с кодом ${code}: ${stderr.trim()}`));
    });
  });
}

async function main() {
  const dbBackup = await createBackup();

  const dbRelative = path.relative(
    PROJECT_ROOT,
    path.join(BACKUP_DIR, dbBackup.name)
  );
  const candidates = [
    dbRelative,
    "data/uploads",
    ".env",
    ".env.local",
    "next.config.ts",
    "package.json",
    "package-lock.json",
    "tsconfig.json",
    "src",
    "scripts",
    "public",
  ];
  const entries = candidates.filter((entry) =>
    existsSync(path.join(PROJECT_ROOT, entry))
  );

  const stamp = new Date().toISOString().replace(/[:.]/g, "-");
  const name = `site-${stamp}.tar.gz`;
  const destination = path.join(BACKUP_DIR, name);

  await runTar(destination, entries);

  const size = statSync(destination).size;
  if (size > MAX_BYTES) {
    unlinkSync(destination);
    throw new Error(
      `Полный бэкап больше 1 ГБ (${(size / 1024 / 1024).toFixed(0)} МБ) — удалён, ничего не сохранено`
    );
  }

  // Ротация полных бэкапов: оставляем KEEP_FULL самых новых.
  const full = readdirSync(BACKUP_DIR)
    .filter((file) => /^site-.+\.tar\.gz$/.test(file))
    .map((file) => ({ file, time: statSync(path.join(BACKUP_DIR, file)).mtimeMs }))
    .sort((a, b) => b.time - a.time);
  for (const old of full.slice(KEEP_FULL)) {
    try {
      unlinkSync(path.join(BACKUP_DIR, old.file));
    } catch {
      // старый архив можно удалить вручную
    }
  }

  console.log(
    `site-backup: ok · ${name} · ${(size / 1024 / 1024).toFixed(1)} МБ · файлов в архиве: ${entries.length}`
  );
}

main().catch((error) => {
  console.error("site-backup: FAIL", error instanceof Error ? error.message : error);
  process.exit(1);
});
