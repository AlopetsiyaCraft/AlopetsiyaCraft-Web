"use client";

import { useActionState } from "react";
import Link from "next/link";
import { loginAction, type LoginState } from "./actions";

const INITIAL_STATE: LoginState = {};

/**
 * Форма входа. Отправляется серверным действием: работает даже до гидратации
 * React (на телефоне страница может быть ещё не «живой», а вход уже нужен).
 */
export default function LoginForm({ callbackUrl }: { callbackUrl: string }) {
  const [state, formAction, pending] = useActionState(loginAction, INITIAL_STATE);

  return (
    <div className="mc-hero-bg force-dark flex min-h-screen flex-col items-center justify-center px-4 py-10">
      <Link href="/" className="mb-5 flex items-center gap-2.5">
        <span
          className="inline-block h-7 w-7 border-2 border-black"
          style={{ background: "linear-gradient(to bottom, #7dbb52 0 34%, #5d9c3c 34% 46%, #8b7355 46% 100%)" }}
          aria-hidden
        />
        <span className="mc-text-shadow text-lg font-bold uppercase tracking-[0.06em]">
          <span className="text-[var(--text)]">Алопеция</span>
          <span className="text-[var(--mc-green-light)]">Крафт</span>
        </span>
      </Link>

      <div className="mc-panel w-full max-w-md overflow-hidden">
        <div className="mc-grass-line" />
        <div className="mc-head justify-between">
          <span>Вход в аккаунт</span>
          <span className="mc-chip text-[0.58rem] text-[var(--text-muted)]">auth</span>
        </div>

        <div className="p-6 sm:p-7">
          <p className="mb-5 text-sm text-[var(--text-secondary)]">
            Войди, чтобы писать в чат, смотреть профиль и загружать скриншоты.
          </p>

          <form action={formAction} className="space-y-4">
            <input type="hidden" name="callbackUrl" value={callbackUrl} />
            <div>
              <label
                htmlFor="login-nickname"
                className="mb-1.5 block text-[0.7rem] font-bold uppercase tracking-[0.12em] text-[var(--text-muted)]"
              >
                Никнейм Minecraft
              </label>
              <input
                id="login-nickname"
                type="text"
                name="nickname"
                required
                className="mc-input"
                placeholder="AlexMilash"
                autoComplete="username"
              />
            </div>

            <div>
              <label
                htmlFor="login-password"
                className="mb-1.5 block text-[0.7rem] font-bold uppercase tracking-[0.12em] text-[var(--text-muted)]"
              >
                Пароль
              </label>
              <input
                id="login-password"
                type="password"
                name="password"
                required
                className="mc-input"
                placeholder="••••••••"
                autoComplete="current-password"
              />
            </div>

            {state.error && (
              <p className="border-2 border-black bg-[rgba(214,69,69,0.18)] px-3 py-2 text-sm text-[var(--mc-red)]">
                {state.error}
              </p>
            )}

            <button type="submit" disabled={pending} className="mc-btn mc-btn-primary w-full py-2.5">
              {pending ? "Вход…" : "Войти"}
            </button>
          </form>

          <p className="mt-5 border-t-2 border-black/40 pt-4 text-center text-sm text-[var(--text-muted)]">
            Нет аккаунта?{" "}
            <Link href="/auth/register" className="font-semibold text-[var(--mc-green-light)] hover:underline">
              Зарегистрироваться
            </Link>
          </p>
        </div>
      </div>

      <Link href="/" className="mt-5 text-xs text-[var(--text-muted)] hover:text-[var(--text)]">
        ← На главную
      </Link>
    </div>
  );
}
