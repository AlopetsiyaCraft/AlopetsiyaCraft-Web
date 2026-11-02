import path from "node:path";

/**
 * Общие константы E2E.
 *
 * E2E-аккаунт один и тот же во всех прогонах: он создаётся через обычную
 * форму регистрации при первом запуске, дальше переиспользуется cookie-сессия
 * из AUTH_STATE_PATH. Это позволяет не плодить пользователей в живой БД.
 *
 * Свои учётные данные можно передать через E2E_USER / E2E_PASSWORD.
 */
export const E2E_NICK = process.env.E2E_USER ?? "e2e_runner";
export const E2E_PASSWORD = process.env.E2E_PASSWORD ?? "E2e-runner-pass-1";

/** Файл с cookie-сессией E2E-аккаунта (в .gitignore). */
export const AUTH_STATE_PATH = path.join(".auth", "e2e-user.json");

/** Путь, для которого точно нет пользователя. */
export const MISSING_PROFILE_NICK = "e2e_no_such_player_9f3c";
