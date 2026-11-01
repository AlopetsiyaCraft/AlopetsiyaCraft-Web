"use client";

import {
  useEffect,
  useRef,
  useState,
  type DragEvent,
  type PointerEvent as ReactPointerEvent,
  type ReactNode,
} from "react";
import {
  PROFILE_BLOCKS,
  type ProfileBlock,
  type ProfileBlockId,
  type ProfileBlockWidth,
} from "@/lib/profileLayout";

const META = new Map(PROFILE_BLOCKS.map((block) => [block.id, block]));

/** Сколько колонок занимает блок в сетке из шести. */
const SPANS: Record<ProfileBlockWidth, number> = {
  third: 2,
  half: 3,
  two_thirds: 4,
  five_sixths: 5,
  full: 6,
};

const WIDTH_CLASS: Record<ProfileBlockWidth, string> = {
  third: "lg:col-span-2",
  half: "lg:col-span-3",
  two_thirds: "lg:col-span-4",
  five_sixths: "lg:col-span-5",
  full: "lg:col-span-6",
};

const SPAN_TO_WIDTH: Record<number, ProfileBlockWidth> = {
  2: "third",
  3: "half",
  4: "two_thirds",
  5: "five_sixths",
  6: "full",
};

/** Ближайший допустимый размер (шаг — 1/6 ширины сетки). */
function widthFromSpan(value: number): ProfileBlockWidth {
  const span = Math.max(2, Math.min(6, Math.round(value)));
  return SPAN_TO_WIDTH[span] ?? "half";
}

interface DragInfo {
  id: ProfileBlockId;
  from: "grid" | "sidebar";
}

interface DropTarget {
  id: ProfileBlockId | "end";
  after: boolean;
}

/**
 * Обзор профиля с редактором как в osu!lazer: слева у края экрана панель
 * с живыми превью блоков, блоки перетаскиваются прямо на страницу, а ширина
 * меняется перетаскиванием правой границы.
 */
export default function ProfileOverview({
  initialLayout,
  blocks,
  isOwn,
  startEditing = false,
}: {
  initialLayout: ProfileBlock[];
  /** Готовые (серверные) панели блоков по id. */
  blocks: Record<string, ReactNode>;
  isOwn: boolean;
  /** Открыть редактор сразу (переход из настроек). */
  startEditing?: boolean;
}) {
  const [layout, setLayout] = useState<ProfileBlock[]>(initialLayout);
  const [saved, setSaved] = useState<ProfileBlock[]>(initialLayout);
  const [editing, setEditing] = useState(isOwn && startEditing);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [message, setMessage] = useState<string | null>(null);
  const [drag, setDrag] = useState<DragInfo | null>(null);
  const dragRef = useRef<DragInfo | null>(null);
  const [drop, setDrop] = useState<DropTarget | null>(null);
  const [sidebarOpen, setSidebarOpen] = useState(true);
  const gridRef = useRef<HTMLDivElement>(null);

  const visible = layout.filter((block) => block.visible);
  const hidden = layout.filter((block) => !block.visible);

  function clearEditParam() {
    if (typeof window === "undefined") return;
    const url = new URL(window.location.href);
    if (!url.searchParams.has("edit")) return;
    url.searchParams.delete("edit");
    window.history.replaceState(null, "", url.pathname + url.search);
  }

  function startEdit() {
    setSaved(layout);
    setEditing(true);
    setMessage(null);
    setError(null);
  }

  function cancel() {
    setLayout(saved);
    setEditing(false);
    setDrag(null);
    setDrop(null);
    setError(null);
    clearEditParam();
  }

  /** Ставит блок в видимую часть — на место target или в конец. */
  function place(
    id: ProfileBlockId,
    targetId: ProfileBlockId | null,
    after: boolean
  ) {
    setLayout((prev) => {
      const block = prev.find((item) => item.id === id);
      if (!block) return prev;
      const rest = prev.filter((item) => item.id !== id);
      const items = rest.filter((item) => item.visible);
      const hiddenItems = rest.filter((item) => !item.visible);

      let index = items.length;
      if (targetId) {
        const target = items.findIndex((item) => item.id === targetId);
        if (target >= 0) index = target + (after ? 1 : 0);
      }
      items.splice(index, 0, { ...block, visible: true });
      return [...items, ...hiddenItems];
    });
  }

  function remove(id: ProfileBlockId) {
    setLayout((prev) => {
      const target = prev.find((block) => block.id === id);
      if (!target) return prev;
      return [
        ...prev.filter((block) => block.id !== id),
        { ...target, visible: false },
      ];
    });
  }

  function add(id: ProfileBlockId) {
    place(id, null, true);
  }

  function move(id: ProfileBlockId, direction: -1 | 1) {
    setLayout((prev) => {
      const items = prev.filter((block) => block.visible);
      const index = items.findIndex((block) => block.id === id);
      const target = index + direction;
      if (index < 0 || target < 0 || target >= items.length) return prev;
      const next = [...items];
      [next[index], next[target]] = [next[target], next[index]];
      return [...next, ...prev.filter((block) => !block.visible)];
    });
  }

  function setWidth(id: ProfileBlockId, width: ProfileBlockWidth) {
    setLayout((prev) =>
      prev.map((block) => (block.id === id ? { ...block, width } : block))
    );
  }

  function setHeight(id: ProfileBlockId, height: number) {
    setLayout((prev) =>
      prev.map((block) => (block.id === id ? { ...block, height } : block))
    );
  }

  /**
   * Ресайз перетаскиванием границы: right — только ширина,
   * both — ширина и высота (диагональ за угол).
   */
  function startResize(
    event: ReactPointerEvent<HTMLDivElement>,
    id: ProfileBlockId,
    mode: "width" | "both" = "width"
  ) {
    event.preventDefault();
    event.stopPropagation();
    const grid = gridRef.current;
    const block = layout.find((item) => item.id === id);
    const content = event.currentTarget.parentElement;
    if (!grid || !block || !content) return;

    const unit = grid.getBoundingClientRect().width / 6;
    const startX = event.clientX;
    const startY = event.clientY;
    const startSpan = SPANS[block.width];
    const startHeight = content.getBoundingClientRect().height;

    const onMove = (moveEvent: PointerEvent) => {
      const width = widthFromSpan(
        startSpan + Math.round((moveEvent.clientX - startX) / unit)
      );
      setWidth(id, width);
      if (mode === "both") {
        const height = Math.max(
          80,
          Math.min(2000, Math.round(startHeight + moveEvent.clientY - startY))
        );
        setHeight(id, height);
      }
    };
    const onUp = () => {
      window.removeEventListener("pointermove", onMove);
      window.removeEventListener("pointerup", onUp);
      document.body.classList.remove("select-none");
    };

    document.body.classList.add("select-none");
    window.addEventListener("pointermove", onMove);
    window.addEventListener("pointerup", onUp);
  }

  function targetFor(
    event: DragEvent<HTMLDivElement>,
    id: ProfileBlockId
  ): DropTarget {
    const rect = event.currentTarget.getBoundingClientRect();
    return { id, after: event.clientX > rect.left + rect.width / 2 };
  }

  function onBlockDragStart(event: DragEvent<HTMLDivElement>, id: ProfileBlockId) {
    dragRef.current = { id, from: "grid" };
    setDrag({ id, from: "grid" });
    event.dataTransfer.effectAllowed = "move";
    event.dataTransfer.setData("text/plain", id);
  }

  function onSidebarDragStart(
    event: DragEvent<HTMLDivElement>,
    id: ProfileBlockId
  ) {
    dragRef.current = { id, from: "sidebar" };
    setDrag({ id, from: "sidebar" });
    // copyMove: браузер разрешает dropEffect=copy при добавлении из панели.
    event.dataTransfer.effectAllowed = "copyMove";
    event.dataTransfer.setData("text/plain", id);
  }

  function onDropOnBlock(
    event: DragEvent<HTMLDivElement>,
    id: ProfileBlockId
  ) {
    event.preventDefault();
    event.stopPropagation();
    const current = dragRef.current;
    if (current && current.id !== id) {
      const after = targetFor(event, id).after;
      place(current.id, id, after);
    }
    dragRef.current = null;
    setDrag(null);
    setDrop(null);
  }

  function onDropAtEnd(event: DragEvent<HTMLDivElement>) {
    event.preventDefault();
    event.stopPropagation();
    const current = dragRef.current;
    if (current) place(current.id, null, true);
    dragRef.current = null;
    setDrag(null);
    setDrop(null);
  }

  // Запасной приём: бросить блок можно в любое место страницы, даже мимо
  // сетки. Обработанные сеткой/блоком броски сюда не доходят (stopPropagation).
  useEffect(() => {
    if (!editing) return;

    const inSidebar = (target: EventTarget | null) =>
      target instanceof Element &&
      !!target.closest('aside[aria-label="Блоки профиля"]');

    const onDragOver = (event: globalThis.DragEvent) => {
      if (!dragRef.current || inSidebar(event.target)) return;
      event.preventDefault();
      if (event.dataTransfer) {
        event.dataTransfer.dropEffect =
          dragRef.current.from === "sidebar" ? "copy" : "move";
      }
    };

    const onDrop = (event: globalThis.DragEvent) => {
      const current = dragRef.current;
      if (!current || inSidebar(event.target)) return;
      event.preventDefault();
      place(current.id, null, true);
      dragRef.current = null;
      setDrag(null);
      setDrop(null);
    };

    window.addEventListener("dragover", onDragOver);
    window.addEventListener("drop", onDrop);
    return () => {
      window.removeEventListener("dragover", onDragOver);
      window.removeEventListener("drop", onDrop);
    };
  }, [editing]);

  async function save() {
    setSaving(true);
    setError(null);
    setMessage(null);
    try {
      const res = await fetch("/api/profile/layout", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ layout }),
      });
      const data = (await res.json()) as { error?: string };
      if (!res.ok) throw new Error(data.error || "Не удалось сохранить");
      setSaved(layout);
      setEditing(false);
      setMessage("Раскладка сохранена");
      dragRef.current = null;
      setDrag(null);
      setDrop(null);
      clearEditParam();
    } catch (e) {
      setError(e instanceof Error ? e.message : "Ошибка сети");
    } finally {
      setSaving(false);
    }
  }

  return (
    <div className="flex flex-col gap-4">
      {isOwn && !editing && (
        <div className="flex justify-end">
          <button
            type="button"
            onClick={startEdit}
            className="mc-btn mc-btn-primary px-3 py-1.5 text-xs"
          >
            ⚙ Настроить блоки
          </button>
        </div>
      )}

      {message && !editing && (
        <p className="border-2 border-black bg-[rgba(93,156,60,0.16)] px-3 py-2 text-sm text-[var(--mc-green-light)]">
          {message}
        </p>
      )}

      {editing && !sidebarOpen && (
        <button
          type="button"
          onClick={() => setSidebarOpen(true)}
          className="mc-btn mc-btn-primary fixed bottom-20 left-4 z-30 px-3 py-1.5 text-xs min-[1440px]:hidden"
        >
          Блоки
        </button>
      )}

      {editing && (
        <>
          <aside
            className={`fixed bottom-0 left-0 top-[72px] z-40 flex w-[86vw] max-w-[320px] flex-col border-r-2 border-black bg-[var(--bg-alt)] transition-transform duration-200 lg:w-[clamp(200px,calc((100vw_-_1024px)/2_-_8px),300px)] lg:max-w-none min-[1440px]:translate-x-0 ${
              sidebarOpen ? "translate-x-0" : "-translate-x-full"
            }`}
            aria-label="Блоки профиля"
          >
            <div className="mc-head shrink-0">
              <span className="min-w-0 flex-1 truncate">Блоки</span>
              <span className="mc-chip text-[0.55rem] text-[var(--text-muted)]">
                {hidden.length}
              </span>
              <button
                type="button"
                onClick={() => setSidebarOpen(false)}
                className="ml-1 border-2 border-black bg-[var(--bg)] px-1.5 py-0.5 font-mono text-[0.65rem] text-[var(--text-muted)] hover:bg-[var(--hover)] min-[1440px]:hidden"
                aria-label="Скрыть панель блоков"
              >
                ×
              </button>
            </div>

            <div className="flex-1 overflow-y-auto p-2">
              {hidden.length === 0 ? (
                <p className="px-1 py-6 text-center text-xs text-[var(--text-muted)]">
                  Все блоки уже добавлены
                </p>
              ) : (
                <div className="flex flex-col gap-3">
                  {hidden.map((block) => {
                    return (
                      <div
                        key={block.id}
                        data-block-id={block.id}
                        draggable
                        role="button"
                        aria-label={`Перетащить блок ${block.id}`}
                        onDragStart={(event) =>
                          onSidebarDragStart(event, block.id)
                        }
                        onDragEnd={() => {
                          dragRef.current = null;
                          setDrag(null);
                          setDrop(null);
                        }}
                        className={`cursor-grab active:cursor-grabbing ${
                          drag?.id === block.id ? "opacity-40" : ""
                        }`}
                      >
                        <BlockPreview>{blocks[block.id]}</BlockPreview>

                        <button
                          type="button"
                          onClick={() => add(block.id)}
                          className="mt-1 w-full border-2 border-black bg-[var(--bg)] py-1 text-[0.6rem] font-bold uppercase tracking-[0.08em] text-[var(--text-secondary)] hover:bg-[var(--hover)] hover:text-[var(--text)] lg:hidden"
                        >
                          + Добавить
                        </button>
                      </div>
                    );
                  })}
                </div>
              )}
            </div>

            <div className="shrink-0 border-t-2 border-black bg-[var(--bg-alt)] p-2">
              {error && (
                <p className="mb-2 text-[0.6rem] text-[var(--mc-red)]">{error}</p>
              )}
              <div className="flex gap-1.5">
                <button
                  type="button"
                  onClick={save}
                  disabled={saving}
                  className="mc-btn mc-btn-primary flex-1 px-2 py-1.5 text-[0.65rem]"
                >
                  {saving ? "Сохраняем…" : "Готово"}
                </button>
                <button
                  type="button"
                  onClick={cancel}
                  disabled={saving}
                  className="mc-btn flex-1 px-2 py-1.5 text-[0.65rem]"
                >
                  Отмена
                </button>
              </div>
            </div>
          </aside>
        </>
      )}

      {visible.length === 0 && !editing ? (
        <div className="mc-inset p-8 text-center text-sm text-[var(--text-muted)]">
          {isOwn ? (
            <>
              Все блоки скрыты.{" "}
              <button
                type="button"
                onClick={startEdit}
                className="text-[var(--mc-green-light)] underline"
              >
                Настроить отображение
              </button>
            </>
          ) : (
            "Пользователь убрал все блоки профиля."
          )}
        </div>
      ) : (
        <div
          ref={gridRef}
          data-profile-grid
          className={`grid grid-cols-1 gap-4 lg:grid-cols-6 ${
            editing ? "min-h-[280px]" : ""
          }`}
          onDragOver={(event) => {
            if (!editing) return;
            event.preventDefault();
            event.dataTransfer.dropEffect = dragRef.current?.from === "sidebar" ? "copy" : "move";
            setDrop({ id: "end", after: true });
          }}
          onDrop={(event) => {
            if (!editing) return;
            event.preventDefault();
            if (drag) place(drag.id, null, true);
            setDrag(null);
            setDrop(null);
          }}
        >
          {visible.map((block) => {
            const meta = META.get(block.id);
            const isDragging = drag?.id === block.id;
            const isDropTarget = drop?.id === block.id;

            return (
              <div
                key={block.id}
                data-block-id={block.id}
                role="group"
                aria-label={`Блок ${meta?.label ?? block.id}`}
                draggable={editing}
                onDragStart={
                  editing ? (event) => onBlockDragStart(event, block.id) : undefined
                }
                onDragEnd={
                  editing
                    ? () => {
                        dragRef.current = null;
                        setDrag(null);
                        setDrop(null);
                      }
                    : undefined
                }
                onDragOver={
                  editing
                    ? (event) => {
                        event.preventDefault();
                        event.stopPropagation();
                        event.dataTransfer.dropEffect = dragRef.current?.from === "sidebar" ? "copy" : "move";
                        setDrop(targetFor(event, block.id));
                      }
                    : undefined
                }
                onDrop={
                  editing
                    ? (event) => onDropOnBlock(event, block.id)
                    : undefined
                }
                className={`relative min-w-0 ${WIDTH_CLASS[block.width]} ${
                  isDragging ? "opacity-40" : ""
                }`}
              >
                {editing && (
                  <div className="mb-1 flex items-center gap-1 border-2 border-black bg-[var(--card-alt)] px-1.5 py-1">
                    <span
                      className="cursor-grab select-none px-1 text-sm text-[var(--text-muted)]"
                      aria-hidden
                    >
                      ⠿
                    </span>
                    <span className="min-w-0 flex-1 truncate text-[0.6rem] font-bold uppercase tracking-[0.08em]">
                      {meta?.label ?? block.id}
                    </span>
                    <div className="flex shrink-0 gap-0.5 lg:hidden">
                      <button
                        type="button"
                        title="Выше"
                        aria-label={`Выше: ${meta?.label ?? block.id}`}
                        onClick={() => move(block.id, -1)}
                        className="border-2 border-black bg-[var(--bg)] px-1.5 py-0.5 font-mono text-[0.6rem] text-[var(--text-muted)] hover:bg-[var(--hover)] hover:text-[var(--text)]"
                      >
                        ↑
                      </button>
                      <button
                        type="button"
                        title="Ниже"
                        aria-label={`Ниже: ${meta?.label ?? block.id}`}
                        onClick={() => move(block.id, 1)}
                        className="border-2 border-black bg-[var(--bg)] px-1.5 py-0.5 font-mono text-[0.6rem] text-[var(--text-muted)] hover:bg-[var(--hover)] hover:text-[var(--text)]"
                      >
                        ↓
                      </button>
                    </div>
                    <button
                      type="button"
                      title="Убрать блок"
                      aria-label={`Убрать блок ${meta?.label ?? block.id}`}
                      onClick={() => remove(block.id)}
                      className="shrink-0 border-2 border-black bg-[var(--bg)] px-1.5 py-0.5 font-mono text-[0.65rem] text-[var(--mc-red)] hover:bg-[var(--hover)]"
                    >
                      ×
                    </button>
                  </div>
                )}

                <div
                  style={block.height ? { height: block.height } : undefined}
                  className={`relative ${
                    block.height ? "overflow-hidden" : ""
                  } ${
                    editing
                      ? "select-none outline outline-2 outline-offset-2 outline-[var(--mc-gold)]"
                      : ""
                  }`}
                >
                  <div className={editing ? "pointer-events-none" : ""}>
                    {blocks[block.id]}
                  </div>

                  {editing && (
                    <>
                      {/* Уголки выделения как в osu!lazer */}
                      <span className="pointer-events-none absolute -left-1 -top-1 hidden h-2.5 w-2.5 border-2 border-black bg-[var(--mc-gold)] lg:block" />
                      <span className="pointer-events-none absolute -right-1 -top-1 hidden h-2.5 w-2.5 border-2 border-black bg-[var(--mc-gold)] lg:block" />
                      <span className="pointer-events-none absolute -bottom-1 -left-1 hidden h-2.5 w-2.5 border-2 border-black bg-[var(--mc-gold)] lg:block" />
                      {/* Ручка ресайза: тянем правую границу блока */}
                      <div
                        onPointerDown={(event) => startResize(event, block.id)}
                        title="Потяните, чтобы изменить ширину"
                        className="absolute -right-1.5 top-0 hidden h-full w-3 cursor-col-resize lg:block"
                        aria-label={`Ширина блока ${meta?.label ?? block.id}`}
                      >
                        <span className="absolute left-1/2 top-1/2 h-10 w-1.5 -translate-x-1/2 -translate-y-1/2 border-2 border-black bg-[var(--mc-gold)]" />
                      </div>

                      {/* Угол: тянем по диагонали — ширина и высота */}
                      <div
                        onPointerDown={(event) =>
                          startResize(event, block.id, "both")
                        }
                        title="Потяните по диагонали"
                        aria-label={`Ширина и высота блока ${meta?.label ?? block.id}`}
                        className="absolute -bottom-1.5 -right-1.5 hidden h-4 w-4 cursor-nwse-resize border-2 border-black bg-[var(--mc-gold)] lg:block"
                      />
                    </>
                  )}
                </div>

                {editing && isDropTarget && (
                  <span
                    className={`pointer-events-none absolute bottom-0 top-0 z-20 w-1 bg-[var(--mc-green-light)] ${
                      drop?.after ? "-right-1" : "-left-1"
                    }`}
                  />
                )}
              </div>
            );
          })}

          {editing && (drag || visible.length === 0) && (
            <div
              onDragOver={(event) => {
                event.preventDefault();
                event.dataTransfer.dropEffect = dragRef.current?.from === "sidebar" ? "copy" : "move";
                setDrop({ id: "end", after: true });
              }}
              onDrop={onDropAtEnd}
              className={`mc-inset flex min-h-[64px] items-center justify-center border-2 border-dashed border-[var(--mc-green)]/50 px-4 py-4 text-center text-[0.65rem] text-[var(--text-muted)] lg:col-span-6 ${
                drop?.id === "end"
                  ? "bg-[rgba(125,187,82,0.12)] text-[var(--text)]"
                  : ""
              }`}
            >
              {drag ? "Отпустите здесь" : " "}
            </div>
          )}
        </div>
      )}
    </div>
  );
}

/**
 * Мини-превью блока: рендерим его в ширине десктопного виджета (480 px)
 * и масштабируем так, чтобы в панель поместился весь периметр.
 */
function BlockPreview({ children }: { children: ReactNode }) {
  const boxRef = useRef<HTMLDivElement>(null);
  const innerRef = useRef<HTMLDivElement>(null);
  const [size, setSize] = useState({ scale: 0.5, height: 120 });

  useEffect(() => {
    const box = boxRef.current;
    const inner = innerRef.current;
    if (!box || !inner) return;

    const update = () => {
      const naturalWidth = Math.max(420, inner.scrollWidth || 420);
      const naturalHeight = inner.scrollHeight || 1;
      const available = box.clientWidth || 1;
      const scale = Math.min(
        1,
        available / naturalWidth,
        168 / naturalHeight
      );
      const next = scale > 0 ? scale : 0.4;
      setSize({ scale: next, height: Math.round(naturalHeight * next) });
    };

    update();
    const observer = new ResizeObserver(update);
    observer.observe(box);
    observer.observe(inner);
    return () => observer.disconnect();
  }, []);

  return (
    <div ref={boxRef} className="flex w-full justify-center">
      <div
        className="overflow-hidden border-2 border-black bg-[var(--card)]"
        style={{
          width: Math.round(420 * size.scale),
          height: size.height,
        }}
      >
        <div
          ref={innerRef}
          className="pointer-events-none select-none"
          style={{
            width: 420,
            transform: `scale(${size.scale})`,
            transformOrigin: "top left",
          }}
        >
          {children}
        </div>
      </div>
    </div>
  );
}
