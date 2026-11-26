"use client";

import { useEffect, useState } from "react";

/**
 * Ссылка «Открыть отдельно» с тем же правилом, что и MapFrame:
 * localhost/127.0.0.1 заменяется на хост, с которого открыт сайт.
 */
export default function BlueMapLink({
  href,
  className,
  children,
}: {
  href: string;
  className?: string;
  children: React.ReactNode;
}) {
  const [resolved, setResolved] = useState(href);

  useEffect(() => {
    try {
      const url = new URL(href);
      if (["127.0.0.1", "localhost", "0.0.0.0", "[::1]"].includes(url.hostname)) {
        url.hostname = window.location.hostname;
      }
    // синхронизация с window.location — только после монтирования
    // eslint-disable-next-line react-hooks/set-state-in-effect
      setResolved(url.toString());
    } catch {
      setResolved(href);
    }
  }, [href]);

  return (
    <a href={resolved} target="_blank" rel="noreferrer" className={className}>
      {children}
    </a>
  );
}
