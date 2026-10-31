"use client";

import { useState } from "react";

/**
 * iframe карты с собственным скелетоном: пока BlueMap грузится, на месте
 * карты виден блок-заглушка, а не пустое чёрное поле.
 */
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

  return (
    <div className="relative bg-black" style={{ height }}>
      {!loaded && (
        <div className="absolute inset-0 z-10 p-3" aria-hidden>
          <div className="mc-skeleton h-full w-full" />
        </div>
      )}
      <iframe
        src={src}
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
