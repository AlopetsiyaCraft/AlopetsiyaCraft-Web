/**
 * Пиксельные иконки интерфейса (12×12, без скруглений).
 * Заменяют эмодзи там, где нужен предметный значок в пиксельной сетке.
 */
export type PixelIconName =
  | "box"
  | "heart"
  | "food"
  | "xp"
  | "drop"
  | "disc"
  | "chips"
  | "bag"
  | "sword"
  | "shield";

export default function PixelIcon({
  name,
  className = "h-5 w-5",
}: {
  name: PixelIconName;
  className?: string;
}) {
  return (
    <svg
      viewBox="0 0 12 12"
      className={className}
      shapeRendering="crispEdges"
      aria-hidden
    >
      {name === "box" && (
        <>
          <rect x="1" y="3" width="10" height="8" fill="#8a5a2b" />
          <rect x="1" y="3" width="10" height="2" fill="#a87338" />
          <rect x="1" y="9" width="10" height="2" fill="#6b4423" />
          <rect x="4" y="4" width="4" height="5" fill="#d9a441" />
          <rect x="5" y="5" width="2" height="2" fill="#2b2b2b" />
        </>
      )}

      {name === "heart" && (
        <>
          <rect x="2" y="2" width="3" height="2" fill="#f06a6a" />
          <rect x="7" y="2" width="3" height="2" fill="#f06a6a" />
          <rect x="1" y="4" width="10" height="4" fill="#d64545" />
          <rect x="2" y="8" width="8" height="1" fill="#d64545" />
          <rect x="3" y="9" width="6" height="1" fill="#d64545" />
          <rect x="4" y="10" width="4" height="1" fill="#d64545" />
          <rect x="2" y="4" width="2" height="1" fill="#ff9c9c" />
        </>
      )}

      {name === "food" && (
        <>
          <rect x="3" y="3" width="6" height="1" fill="#e0a961" />
          <rect x="2" y="4" width="8" height="5" fill="#c98b4b" />
          <rect x="2" y="9" width="8" height="1" fill="#8a5a2b" />
          <rect x="4" y="5" width="1" height="2" fill="#8a5a2b" />
          <rect x="7" y="6" width="1" height="2" fill="#8a5a2b" />
        </>
      )}

      {name === "xp" && (
        <>
          <rect x="5" y="1" width="2" height="3" fill="#b6f08a" />
          <rect x="4" y="3" width="4" height="1" fill="#7dbb52" />
          <rect x="1" y="5" width="10" height="2" fill="#7dbb52" />
          <rect x="4" y="7" width="4" height="1" fill="#7dbb52" />
          <rect x="5" y="8" width="2" height="3" fill="#4f7a34" />
        </>
      )}

      {name === "drop" && (
        <>
          <rect x="5" y="1" width="2" height="1" fill="#5ea8e8" />
          <rect x="4" y="2" width="4" height="2" fill="#5ea8e8" />
          <rect x="3" y="4" width="6" height="3" fill="#5ea8e8" />
          <rect x="3" y="7" width="6" height="2" fill="#3f7fd1" />
          <rect x="4" y="9" width="4" height="1" fill="#3f7fd1" />
          <rect x="4" y="4" width="1" height="2" fill="#b9dcff" />
        </>
      )}

      {name === "disc" && (
        <>
          <rect x="1" y="1" width="10" height="10" fill="#0d0d0d" />
          <rect x="2" y="2" width="8" height="8" fill="#3a3a3a" />
          <rect x="3" y="3" width="6" height="6" fill="#141414" />
          <rect x="5" y="5" width="2" height="2" fill="#7dbb52" />
        </>
      )}

      {name === "chips" && (
        <>
          <rect x="1" y="8" width="10" height="1" fill="#0d1b30" />
          <rect x="1" y="5" width="10" height="3" fill="#3f7fd1" />
          <rect x="2" y="4" width="8" height="1" fill="#4a90e2" />
          <rect x="2" y="6" width="1" height="1" fill="#dcecff" />
          <rect x="9" y="6" width="1" height="1" fill="#dcecff" />
          <rect x="1" y="1" width="10" height="3" fill="#8b5cf6" />
          <rect x="3" y="1" width="1" height="3" fill="#e9d5ff" />
          <rect x="7" y="1" width="1" height="3" fill="#e9d5ff" />
        </>
      )}

      {name === "bag" && (
        <>
          <rect x="4" y="1" width="4" height="2" fill="#a87338" />
          <rect x="3" y="3" width="6" height="8" fill="#8a5a2b" />
          <rect x="3" y="3" width="6" height="1" fill="#c98b4b" />
          <rect x="5" y="6" width="2" height="2" fill="#d9a441" />
        </>
      )}

      {name === "sword" && (
        <>
          <rect x="9" y="1" width="2" height="2" fill="#d8d8d8" />
          <rect x="8" y="2" width="2" height="2" fill="#d8d8d8" />
          <rect x="7" y="3" width="2" height="2" fill="#c4c4c4" />
          <rect x="6" y="4" width="2" height="2" fill="#c4c4c4" />
          <rect x="5" y="5" width="2" height="2" fill="#a0a0a0" />
          <rect x="3" y="6" width="3" height="1" fill="#8a5a2b" />
          <rect x="3" y="7" width="1" height="3" fill="#8a5a2b" />
          <rect x="2" y="8" width="3" height="2" fill="#6b4f0e" />
        </>
      )}

      {name === "shield" && (
        <>
          <rect x="2" y="1" width="8" height="2" fill="#9aa3ad" />
          <rect x="1" y="3" width="10" height="5" fill="#6d7680" />
          <rect x="2" y="8" width="8" height="1" fill="#6d7680" />
          <rect x="3" y="9" width="6" height="1" fill="#5a626b" />
          <rect x="4" y="10" width="4" height="1" fill="#5a626b" />
          <rect x="5" y="4" width="2" height="4" fill="#c9d1d9" />
        </>
      )}
    </svg>
  );
}
