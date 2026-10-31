import "dotenv/config";
import { createBackup } from "../src/lib/backups";

/**
 * Резервная копия базы сайта (SQLite) в data/backups.
 * Можно запускать вручную (`npm run db:backup`) или по расписанию (launchd/cron).
 */
async function main() {
  const backup = await createBackup();
  const size = (backup.size / 1024 / 1024).toFixed(1);
  console.log(`db-backup: ok · ${backup.name} · ${size} МБ`);
}

main().catch((error) => {
  console.error("db-backup: FAIL", error instanceof Error ? error.message : error);
  process.exit(1);
});
