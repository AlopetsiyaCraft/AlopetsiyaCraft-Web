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

  useEffect(() => {
    // синхронизация с window.location — только после монтирования
    // eslint-disable-next-line react-hooks/set-state-in-effect
    setResolved(resolveOnClient(src));
  }, [src]);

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
