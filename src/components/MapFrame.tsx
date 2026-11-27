"use client";

import { useEffect, useState } from "react";

/**
 * Карта встраивается с того же хоста, с которого открыт сайт.
 *
 * В BLUEMAP_URL по умолчанию стоит 127.0.0.1 — это адрес сервера, а не клиента.
 * Если отдать его в iframe как есть, у любого другого компьютера карта будет
 * искаться на его собственном localhost. Поэтому localhost/127.0.0.1/0.0.0.0
 * заменяем на текущий hostname, сохраняя порт и протокол.
 */
function resolveOnClient(raw: string): string {
  try {
    const url = new URL(raw);
    if (["127.0.0.1", "localhost", "0.0.0.0", "[::1]"].includes(url.hostname)) {
      url.hostname = window.location.hostname;
    }
    return url.toString();
  } catch {
    return raw;
  }
}

/** In-game Rinku/CEF window: the map is a WebGL scene and tanks its FPS. */
const INGAME_KEY = "alopetsiya-ingame";

function isInGameWindow(): boolean {
  try {
    if (new URLSearchParams(window.location.search).get("ingame") === "1") {
      return true;
    }
    return localStorage.getItem(INGAME_KEY) === "1";
  } catch {
    return false;
  }
}

export default function MapFrame({
  src,
  title,
  height = "47.6vh",
}: {
  src: string;
  title: string;
  height?: string;
}) {
  const [loaded, setLoaded] = useState(false);
  const [resolved, setResolved] = useState(src);
  const [ingame, setIngame] = useState<boolean | null>(null);

  useEffect(() => {
    // синхронизация с window.location — только после монтирования
    // eslint-disable-next-line react-hooks/set-state-in-effect
    setResolved(resolveOnClient(src));
    setIngame(isInGameWindow());
  }, [src]);

  if (ingame === null) {
    return (
      <div className="relative bg-black" style={{ height }}>
        <div className="absolute inset-0 p-3" aria-hidden>
          <div className="mc-skeleton h-full w-full" />
        </div>
      </div>
    );
  }

  if (ingame) {
    return (
      <div
        className="flex flex-col items-center justify-center gap-2 bg-[var(--bg-alt)] px-6 text-center"
        style={{ height }}
      >
        <p className="text-sm font-semibold text-[var(--text-secondary)]">
          Карта отключена в игровом окне
        </p>
        <p className="max-w-sm text-xs text-[var(--text-muted)]">
          3D-карта сильно нагружает встроенный браузер. Откройте её в обычном
          браузере на компьютере.
        </p>
      </div>
    );
  }

  return (
    <div className="relative bg-black" style={{ height }}>
      {!loaded && (
        <div className="absolute inset-0 z-10 p-3" aria-hidden>
          <div className="mc-skeleton h-full w-full" />
        </div>
      )}
      <iframe
        src={resolved}
        title={title}
        className={`block h-full w-full transition-opacity duration-300 ${
          loaded ? "opacity-100" : "opacity-0"
        }`}
        style={{ pointerEvents: loaded ? "auto" : "none" }}
        scrolling="no"
        tabIndex={-1}
        allowFullScreen
        onLoad={() => setLoaded(true)}
      />
    </div>
  );
}
