"use server";

import { AuthError } from "next-auth";
import { headers } from "next/headers";
import { signIn } from "@/lib/auth";
import { clientIpFromHeaders, peekLoginRateLimit } from "@/lib/loginRateLimit";

export interface LoginState {
  error?: string;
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
  // Здесь только проверяем состояние, чтобы показать сообщение; счётчики
  // увеличивает authorize() в lib/auth.ts — иначе прямой POST на
  // /api/auth/callback/credentials обходил бы лимит.
  const ip = clientIpFromHeaders(await headers());
  const blocked = peekLoginRateLimit(nickname, ip);
  if (!blocked.ok) {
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
