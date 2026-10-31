"use server";

import { AuthError } from "next-auth";
import { signIn } from "@/lib/auth";
import { registerUser } from "@/lib/registerUser";

export interface RegisterState {
  error?: string;
}

/**
 * Регистрация + сразу вход. Серверное действие, поэтому форма работает
 * даже до гидратации React (на телефоне это важно: иначе отправка уходила
 * обычным GET-запросом и пароль попадал в адресную строку).
 */
export async function registerAction(
  _prev: RegisterState,
  formData: FormData
): Promise<RegisterState> {
  const password = String(formData.get("password") ?? "");
  const confirmPassword = String(formData.get("confirmPassword") ?? "");

  if (password !== confirmPassword) {
    return { error: "Пароли не совпадают" };
  }

  const result = await registerUser(formData.get("nickname"), password);
  if (!result.ok) {
    return { error: result.error };
  }

  try {
    await signIn("credentials", {
      nickname: result.nickname,
      password,
      redirectTo: "/profile",
    });
  } catch (error) {
    if (error instanceof AuthError) {
      return { error: "Регистрация прошла, но вход не удался. Попробуйте войти." };
    }
    throw error; // редирект после успешного входа
  }

  return {};
}
