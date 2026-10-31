"use client";

import { useEffect } from "react";
import Link from "next/link";

/** Ошибка на странице: вместо технического стека — понятный экран. */
export default function ErrorPage({
  error,
  reset,
}: {
  error: Error & { digest?: string };
  reset: () => void;
}) {
  useEffect(() => {
    console.error("Page error:", error);
  }, [error]);

  return (
    <div className="mc-hero-bg force-dark flex min-h-screen flex-col items-center justify-center px-4 py-10">
      <div className="mc-panel w-full max-w-md overflow-hidden">
        <div className="mc-grass-line" />
        <div className="mc-head justify-between">
          <span>Ошибка</span>
          <span className="mc-chip text-[0.58rem] text-[var(--mc-red)]">500</span>
        </div>
        <div className="p-6 sm:p-7">
          <h1 className="mc-title text-2xl">Что-то сломалось</h1>
          <p className="mt-2 text-sm text-[var(--text-secondary)]">
            Страница не смогла загрузиться. Попробуйте ещё раз — если не поможет,
            зайдите чуть позже.
          </p>
          {error.digest && (
            <p className="mt-2 font-mono text-[0.6rem] text-[var(--text-muted)]">
              Код: {error.digest}
            </p>
          )}
          <div className="mt-5 flex flex-wrap gap-2">
            <button type="button" onClick={reset} className="mc-btn mc-btn-primary">
              Повторить
            </button>
            <Link href="/" className="mc-btn">
              На главную
            </Link>
          </div>
        </div>
      </div>
    </div>
  );
}
