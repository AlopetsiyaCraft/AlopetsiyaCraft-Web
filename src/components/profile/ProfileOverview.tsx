"use client";

import { useState, type DragEvent, type ReactNode } from "react";
import {
  PROFILE_BLOCKS,
  type ProfileBlock,
  type ProfileBlockId,
  type ProfileBlockWidth,
} from "@/lib/profileLayout";

const META = new Map(PROFILE_BLOCKS.map((block) => [block.id, block]));

/** Пресеты ширины блока: треть, половина и вся ширина сетки (6 колонок). */
const WIDTHS: Array<{
  value: ProfileBlockWidth;
  label: string;
  title: string;
  className: string;
}> = [
  { value: "third", label: "⅓", title: "Треть ширины", className: "lg:col-span-2" },
  { value: "half", label: "½", title: "Половина ширины", className: "lg:col-span-3" },
  { value: "full", label: "1", title: "Вся ширина", className: "lg:col-span-6" },
];

const WIDTH_CLASS: Record<ProfileBlockWidth, string> = {
  third: "lg:col-span-2",
  half: "lg:col-span-3",
  full: "lg:col-span-6",
};

/**
 * Обзор профиля с редактором как в osu!lazer: блоки можно таскать,
 * менять им ширину и убирать в боковую панель. Всё видно сразу.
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
  const [dragId, setDragId] = useState<ProfileBlockId | null>(null);
  const [overId, setOverId] = useState<ProfileBlockId | null>(null);

  const visible = layout.filter((block) => block.visible);
  const hidden = layout.filter((block) => !block.visible);

  /** Убирает ?edit из адреса, чтобы обновление страницы не открывало редактор. */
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
    setDragId(null);
    setOverId(null);
    setError(null);
    clearEditParam();
  }

  function setWidth(id: ProfileBlockId, width: ProfileBlockWidth) {
    setLayout((prev) =>
      prev.map((block) => (block.id === id ? { ...block, width } : block))
    );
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
    setLayout((prev) => {
      const target = prev.find((block) => block.id === id);
      if (!target) return prev;
      const rest = prev.filter((block) => block.id !== id);
      return [
        ...rest.filter((block) => block.visible),
        { ...target, visible: true },
        ...rest.filter((block) => !block.visible),
      ];
    });
  }

  /** Сдвиг блока на одну позицию — стрелки в toolbar на телефоне. */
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

  function reorder(fromId: ProfileBlockId, toId: ProfileBlockId) {
    setLayout((prev) => {
      const items = prev.filter((block) => block.visible);
      const from = items.findIndex((block) => block.id === fromId);
      const to = items.findIndex((block) => block.id === toId);
      if (from < 0 || to < 0 || from === to) return prev;
      const next = [...items];
      const [moved] = next.splice(from, 1);
      next.splice(to, 0, moved);
      return [...next, ...prev.filter((block) => !block.visible)];
    });
  }

  function onDragStart(event: DragEvent<HTMLDivElement>, id: ProfileBlockId) {
    setDragId(id);
    event.dataTransfer.effectAllowed = "move";
    event.dataTransfer.setData("text/plain", id);
  }

  function onDragOver(event: DragEvent<HTMLDivElement>, id: ProfileBlockId) {
    event.preventDefault();
    event.dataTransfer.dropEffect = "move";
    if (overId !== id) setOverId(id);
  }

  function onDrop(event: DragEvent<HTMLDivElement>, id: ProfileBlockId) {
    event.preventDefault();
    if (dragId && dragId !== id) reorder(dragId, id);
    setDragId(null);
    setOverId(null);
  }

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
      clearEditParam();
    } catch (e) {
      setError(e instanceof Error ? e.message : "Ошибка сети");
    } finally {
      setSaving(false);
      setDragId(null);
      setOverId(null);
    }
  }

  return (
    <div className="flex flex-col gap-4">
      {isOwn && !editing && (
        <div className="flex flex-wrap items-center justify-between gap-2">
          <p className="text-xs text-[var(--text-muted)]">
            Это твой обзор. Блоки можно таскать, растягивать и убирать.
          </p>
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

      {editing && (
        <div className="mc-panel overflow-hidden">
          <div className="mc-head">
            <span className="min-w-0 flex-1 truncate">Редактирование обзора</span>
            <span className="hidden text-[0.58rem] text-[var(--text-muted)] sm:inline">
              тащи за ⠿ · меняй ширину · убирай лишнее
            </span>
          </div>
          <div className="flex flex-wrap items-center gap-2 p-2">
            <button
              type="button"
              onClick={save}
              disabled={saving}
              className="mc-btn mc-btn-primary px-3 py-1.5 text-xs"
            >
              {saving ? "Сохраняем…" : "Готово"}
            </button>
            <button
              type="button"
              onClick={cancel}
              disabled={saving}
              className="mc-btn px-3 py-1.5 text-xs"
            >
              Отмена
            </button>
            {error && (
              <span className="text-xs text-[var(--mc-red)]">{error}</span>
            )}
          </div>
        </div>
      )}

      {editing ? (
        <div className="grid grid-cols-1 gap-4 lg:grid-cols-[260px_minmax(0,1fr)]">
          <aside className="mc-panel h-fit overflow-hidden lg:sticky lg:top-20">
            <div className="mc-head">
              <span className="min-w-0 flex-1 truncate">Доступные блоки</span>
              <span className="mc-chip text-[0.58rem] text-[var(--text-muted)]">
                {hidden.length}
              </span>
            </div>
            <div className="flex flex-col gap-2 p-2">
              {hidden.length === 0 ? (
                <p className="px-1 py-4 text-center text-xs text-[var(--text-muted)]">
                  Все блоки уже добавлены
                </p>
              ) : (
                hidden.map((block) => {
                  const meta = META.get(block.id);
                  return (
                    <button
                      key={block.id}
                      type="button"
                      onClick={() => add(block.id)}
                      className="mc-panel-flat group flex items-start gap-2 px-2 py-1.5 text-left transition-colors hover:bg-[var(--hover)]"
                    >
                      <div className="min-w-0 flex-1">
                        <div className="truncate text-[0.7rem] font-semibold">
                          {meta?.label ?? block.id}
                        </div>
                        <div className="truncate text-[0.55rem] text-[var(--text-muted)]">
                          {meta?.hint}
                        </div>
                      </div>
                      <span className="shrink-0 font-mono text-sm text-[var(--mc-green-light)]">
                        +
                      </span>
                    </button>
                  );
                })
              )}
            </div>
          </aside>

          <div className="min-w-0">
            {visible.length === 0 ? (
              <div className="mc-inset p-8 text-center text-sm text-[var(--text-muted)]">
                Все блоки убраны. Добавьте нужные из панели слева.
              </div>
            ) : (
              <BlockGrid
                blocks={visible}
                content={blocks}
                editing
                dragId={dragId}
                overId={overId}
                onDragStart={onDragStart}
                onDragOver={onDragOver}
                onDrop={onDrop}
                onDragEnd={() => {
                  setDragId(null);
                  setOverId(null);
                }}
                onWidth={setWidth}
                onRemove={remove}
                onMove={move}
              />
            )}
          </div>
        </div>
      ) : visible.length === 0 ? (
        <div className="mc-inset p-8 text-center text-sm text-[var(--text-muted)]">
          {isOwn ? (
            <>
              Все блоки убраны.{" "}
              <button
                type="button"
                onClick={startEdit}
                className="text-[var(--mc-green-light)] underline"
              >
                Вернуть блоки
              </button>
            </>
          ) : (
            "Пользователь убрал все блоки профиля."
          )}
        </div>
      ) : (
        <BlockGrid blocks={visible} content={blocks} />
      )}
    </div>
  );
}

/** Сетка блоков: 6 колонок на десктопе, одна на телефоне. */
function BlockGrid({
  blocks,
  content,
  editing = false,
  dragId,
  overId,
  onDragStart,
  onDragOver,
  onDrop,
  onDragEnd,
  onWidth,
  onRemove,
  onMove,
}: {
  blocks: ProfileBlock[];
  content: Record<string, ReactNode>;
  editing?: boolean;
  dragId?: ProfileBlockId | null;
  overId?: ProfileBlockId | null;
  onDragStart?: (event: DragEvent<HTMLDivElement>, id: ProfileBlockId) => void;
  onDragOver?: (event: DragEvent<HTMLDivElement>, id: ProfileBlockId) => void;
  onDrop?: (event: DragEvent<HTMLDivElement>, id: ProfileBlockId) => void;
  onDragEnd?: () => void;
  onWidth?: (id: ProfileBlockId, width: ProfileBlockWidth) => void;
  onRemove?: (id: ProfileBlockId) => void;
  onMove?: (id: ProfileBlockId, direction: -1 | 1) => void;
}) {
  return (
    <div className="grid grid-cols-1 gap-4 lg:grid-cols-6">
      {blocks.map((block) => {
        const meta = META.get(block.id);
        const isDragging = dragId === block.id;
        const isOver = overId === block.id && dragId !== block.id;

        return (
          <div
            key={block.id}
            draggable={editing}
            onDragStart={
              editing && onDragStart
                ? (event) => onDragStart(event, block.id)
                : undefined
            }
            onDragOver={
              editing && onDragOver
                ? (event) => onDragOver(event, block.id)
                : undefined
            }
            onDrop={
              editing && onDrop ? (event) => onDrop(event, block.id) : undefined
            }
            onDragEnd={editing ? onDragEnd : undefined}
            className={`min-w-0 ${WIDTH_CLASS[block.width]} ${
              editing
                ? `outline outline-2 outline-dashed outline-[var(--mc-green)]/60 ${
                    isDragging ? "opacity-40" : ""
                  } ${isOver ? "bg-[rgba(125,187,82,0.08)]" : ""}`
                : ""
            }`}
          >
            {editing && (
              <div className="mc-panel-flat mb-1 flex items-center gap-1 px-1.5 py-1">
                <span
                  className="cursor-grab select-none px-1 text-sm text-[var(--text-muted)]"
                  aria-hidden
                >
                  ⠿
                </span>
                <span className="min-w-0 flex-1 truncate text-[0.6rem] font-bold uppercase tracking-[0.08em]">
                  {meta?.label ?? block.id}
                </span>
                <div className="hidden shrink-0 gap-0.5 lg:flex">
                  {WIDTHS.map((width) => (
                    <button
                      key={width.value}
                      type="button"
                      title={width.title}
                      aria-label={width.title}
                      aria-pressed={block.width === width.value}
                      onClick={() => onWidth?.(block.id, width.value)}
                      className={`border-2 border-black px-1.5 py-0.5 font-mono text-[0.6rem] transition-colors ${
                        block.width === width.value
                          ? "bg-[var(--mc-green)] text-[#0f1a08]"
                          : "bg-[var(--bg-alt)] text-[var(--text-muted)] hover:bg-[var(--hover)] hover:text-[var(--text)]"
                      }`}
                    >
                      {width.label}
                    </button>
                  ))}
                </div>
                <div className="flex shrink-0 gap-0.5 lg:hidden">
                  <button
                    type="button"
                    title="Выше"
                    aria-label={`Выше: ${meta?.label ?? block.id}`}
                    onClick={() => onMove?.(block.id, -1)}
                    className="border-2 border-black bg-[var(--bg-alt)] px-1.5 py-0.5 font-mono text-[0.6rem] text-[var(--text-muted)] hover:bg-[var(--hover)] hover:text-[var(--text)]"
                  >
                    ↑
                  </button>
                  <button
                    type="button"
                    title="Ниже"
                    aria-label={`Ниже: ${meta?.label ?? block.id}`}
                    onClick={() => onMove?.(block.id, 1)}
                    className="border-2 border-black bg-[var(--bg-alt)] px-1.5 py-0.5 font-mono text-[0.6rem] text-[var(--text-muted)] hover:bg-[var(--hover)] hover:text-[var(--text)]"
                  >
                    ↓
                  </button>
                </div>
                <button
                  type="button"
                  title="Убрать блок"
                  aria-label={`Убрать блок ${meta?.label ?? block.id}`}
                  onClick={() => onRemove?.(block.id)}
                  className="shrink-0 border-2 border-black bg-[var(--bg-alt)] px-1.5 py-0.5 font-mono text-[0.65rem] text-[var(--mc-red)] hover:bg-[var(--hover)]"
                >
                  ×
                </button>
              </div>
            )}

            <div className={editing ? "pointer-events-none select-none" : ""}>
              {content[block.id]}
            </div>
          </div>
        );
      })}
    </div>
  );
}
