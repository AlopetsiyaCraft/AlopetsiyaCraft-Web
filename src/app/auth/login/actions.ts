"use server";

import { AuthError } from "next-auth";
import { headers } from "next/headers";
import { signIn } from "@/lib/auth";
import { rateLimit } from "@/lib/rateLimit";

export interface LoginState {
  error?: string;
}

/** IP клиента за туннелем/прокси. Для локальной сети подойдёт и x-real-ip. */
async function clientIp(): Promise<string> {
  const h = await headers();
  const forwarded = h.get("x-forwarded-for");
  if (forwarded) {
    const first = forwarded.split(",")[0]?.trim();
    if (first) return first;
  }
  return h.get("x-real-ip")?.trim() || "local";
}

/** Куда вернуть после входа: только относительный путь внутри сайта. */
function safeRedirect(value: FormDataEntryValue | null): string {
  const raw = typeof value === "string" ? value : "";
  if (raw.startsWith("/") && !raw.startsWith("//")) return raw;
  return "/";
}

/**
 * Вход по логину и паролю.
 *
 * Сделано серверным действием, а не вызовом `signIn()` в браузере: форма
 * работает сразу после загрузки страницы, ещё до гидратации React. Иначе на
 * медленном телефоне отправка формы уходила обычным GET-запросом (и пароль
 * оказывался в адресной строке), а вход не происходил.
 */
export async function loginAction(
  _prev: LoginState,
  formData: FormData
): Promise<LoginState> {
  const nickname =
    typeof formData.get("nickname") === "string"
      ? String(formData.get("nickname")).trim()
      : "";
  const password =
    typeof formData.get("password") === "string"
      ? String(formData.get("password"))
      : "";
  const redirectTo = safeRedirect(formData.get("callbackUrl"));

  if (!nickname || !password) {
    return { error: "Введите никнейм и пароль" };
  }

  // Защита от перебора пароля: 10 попыток с одного IP и 20 на ник за 10 минут.
  const ip = await clientIp();
  const byIp = rateLimit(`login:ip:${ip}`, 10, 10 * 60_000);
  const byNick = rateLimit(`login:nick:${nickname.toLowerCase()}`, 20, 10 * 60_000);
  const blocked = !byIp.ok ? byIp : !byNick.ok ? byNick : null;
  if (blocked) {
    const minutes = Math.max(1, Math.ceil(blocked.retryAfterMs / 60_000));
    return {
      error: `Слишком много попыток входа. Подождите ${minutes} мин. и попробуйте снова.`,
    };
  }

  try {
    await signIn("credentials", { nickname, password, redirectTo });
  } catch (error) {
    // Неверный никнейм/пароль — показываем сообщение.
    if (error instanceof AuthError) {
      return { error: "Неверный никнейм или пароль" };
    }
    // Редирект после успешного входа (NEXT_REDIRECT) должен пройти дальше.
    throw error;
  }

  return {};
}
