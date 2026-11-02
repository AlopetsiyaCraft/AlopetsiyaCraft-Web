"use client";

import { useCallback, useEffect, useRef, useState, type ReactNode } from "react";

/**
 * Горизонтально прокручиваемая таблица рейтинга.
 * У краёв — градиент, снизу — подсказка «прокрути»: на macOS полоса прокрутки
 * overlay и её не видно, иначе таблица выглядит просто обрезанной.
 */
export default function StatsScroll({
  children,
  label,
}: {
  children: ReactNode;
  label: string;
}) {
  const scrollerRef = useRef<HTMLDivElement>(null);
  const [edges, setEdges] = useState({ left: false, right: false, scrollable: false });

  const update = useCallback(() => {
    const el = scrollerRef.current;
    if (!el) return;
    const max = el.scrollWidth - el.clientWidth;
    setEdges({
      left: el.scrollLeft > 2,
      right: max > 2 && el.scrollLeft < max - 2,
      scrollable: max > 2,
    });
  }, []);

  useEffect(() => {
    const el = scrollerRef.current;
    if (!el) return;
    update();
    const observer = new ResizeObserver(update);
    observer.observe(el);
    if (el.firstElementChild) observer.observe(el.firstElementChild);
    window.addEventListener("resize", update);
    return () => {
      observer.disconnect();
      window.removeEventListener("resize", update);
    };
  }, [update]);

  return (
    <div className="relative">
      <div
        ref={scrollerRef}
        onScroll={update}
        className="stats-scroll"
        tabIndex={0}
        role="region"
        aria-label={label}
      >
        {children}
      </div>

      {/* Градиенты у краёв — видно, что таблица продолжается */}
      <div
        aria-hidden
        className={`pointer-events-none absolute inset-y-0 left-0 w-8 bg-gradient-to-r from-[var(--card)] to-transparent transition-opacity duration-150 ${
          edges.left ? "opacity-100" : "opacity-0"
        }`}
      />
      <div
        aria-hidden
        className={`pointer-events-none absolute inset-y-0 right-0 w-10 bg-gradient-to-l from-[var(--card)] to-transparent transition-opacity duration-150 sm:w-14 ${
          edges.right ? "opacity-100" : "opacity-0"
        }`}
      />

      {edges.scrollable && (
        <div
          aria-hidden
          className="flex items-center justify-center gap-3 border-t-2 border-black bg-[var(--card-alt)] py-1 text-[0.62rem] uppercase tracking-[0.14em] text-[var(--text-muted)]"
        >
          <span className={edges.left ? "text-[var(--mc-green-light)]" : "opacity-30"}>
            ←
          </span>
          прокрути
          <span className={edges.right ? "text-[var(--mc-green-light)]" : "opacity-30"}>
            →
          </span>
        </div>
      )}
    </div>
  );
}
