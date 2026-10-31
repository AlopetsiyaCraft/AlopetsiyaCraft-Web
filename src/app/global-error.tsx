"use client";

/**
 * Ошибка самого корневого layout (когда обычный error.tsx не может
 * отрендериться). Стили — инлайн, потому что глобальный CSS может быть
 * недоступен.
 */
export default function GlobalError({
  error,
  reset,
}: {
  error: Error & { digest?: string };
  reset: () => void;
}) {
  return (
    <html lang="ru">
      <body
        style={{
          margin: 0,
          padding: 16,
          minHeight: "100vh",
          display: "flex",
          alignItems: "center",
          justifyContent: "center",
          background: "#121212",
          color: "#f4f4f4",
          fontFamily: "ui-monospace, Menlo, Consolas, monospace",
        }}
      >
        <div
          style={{
            width: "100%",
            maxWidth: 420,
            padding: 24,
            background: "#2b2b2b",
            border: "2px solid #000",
            boxShadow: "4px 4px 0 rgba(0,0,0,0.55)",
          }}
        >
          <h1 style={{ margin: 0, fontSize: 20 }}>Сайт временно недоступен</h1>
          <p style={{ margin: "8px 0 0", color: "#c4c4c4", fontSize: 14, lineHeight: 1.5 }}>
            Произошла ошибка при загрузке страницы. Попробуйте обновить.
          </p>
          {error.digest && (
            <p style={{ margin: "6px 0 0", color: "#a0a0a0", fontSize: 10 }}>
              Код: {error.digest}
            </p>
          )}
          <button
            type="button"
            onClick={reset}
            style={{
              marginTop: 16,
              padding: "8px 14px",
              background: "#5d9c3c",
              border: "2px solid #000",
              color: "#0f1a08",
              fontFamily: "inherit",
              fontWeight: 700,
              cursor: "pointer",
            }}
          >
            Обновить
          </button>
        </div>
      </body>
    </html>
  );
}
