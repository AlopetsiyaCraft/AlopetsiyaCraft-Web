"use client";

import { useCallback, useEffect, useRef, useState } from "react";
import Link from "next/link";
import CommentTree from "./CommentTree";
import type { PhotoCommentItem, PhotoItem } from "@/lib/profile";

/** Состояние комментариев конкретного фото в лайтбоксе.
 *  data считается достоверной только при status "loaded" — пустой список
 *  «Комментариев пока нет» не должен мелькать до завершения загрузки. */
interface CommentsState {
  status: "loading" | "loaded" | "error";
  data: PhotoCommentItem[];
}

function ruDate(ts: number): string {
  return new Date(ts).toLocaleDateString("ru-RU", { day: "numeric", month: "long", year: "numeric" });
}

function visibilityLabel(v: PhotoItem["visibility"]): string {
  return v === "public" ? "Видно всем" : "Только зарегистрированным";
}

function Chevron({ className, dir }: { className?: string; dir: "left" | "right" }) {
  return (
    <svg
      className={className}
      fill="none"
      stroke="currentColor"
      strokeWidth={2}
      viewBox="0 0 24 24"
    >
      {dir === "left" ? (
        <path strokeLinecap="round" strokeLinejoin="round" d="M15 19l-7-7 7-7" />
      ) : (
        <path strokeLinecap="round" strokeLinejoin="round" d="M9 5l7 7-7 7" />
      )}
    </svg>
  );
}

/**
 * Полноэкранный просмотр фото (VK-стиль): чуть затемнённый фон галереи, чистая картинка
 * по центру, стрелки и счётчик прямо на фото. Справа панель высотой ровно как фото:
 * мета сверху, комментарии скроллятся отдельно (без видимого скроллбара).
 * Под фото — нижний блок с сезоном и кнопкой «Поделиться» (копирует ссылку на фото).
 * Клик вне фото — закрыть, ← → / клавиши — переключение.
 */
export default function PhotoLightbox({
  photos,
  initialIndex,
  isLoggedIn,
  viewerNickname,
  onClose,
}: {
  photos: PhotoItem[];
  initialIndex: number;
  isLoggedIn: boolean;
  viewerId: number | null;
  viewerNickname: string | null;
  onClose: () => void;
  onChanged?: (p: PhotoItem) => void;
  onDeleted?: (photoId: number) => void;
}) {
  const [index, setIndex] = useState(Math.min(Math.max(initialIndex, 0), photos.length - 1));
  const [commentsByPhoto, setCommentsByPhoto] = useState<Record<number, CommentsState>>({});
  const [message, setMessage] = useState<string | null>(null);
  const [panelH, setPanelH] = useState<number | null>(null);
  const [copied, setCopied] = useState(false);
  const colRef = useRef<HTMLDivElement | null>(null);

  const photo = photos[index];
  /** Комментарии текущего фото. data показываем только после успешной загрузки
   *  (status "loaded"), иначе — «Загрузка…» или ошибка, но не пустое состояние. */
  const cs = photo ? commentsByPhoto[photo.id] : undefined;
  const comments = cs?.status === "loaded" ? cs.data : undefined;

  const go = useCallback(
    (delta: number) => {
      setIndex((i) => {
        if (photos.length === 0) return i;
        return (i + delta + photos.length) % photos.length;
      });
    },
    [photos.length]
  );

  const refreshComments = useCallback(async () => {
    if (!isLoggedIn || !photo) return;
    const id = photo.id;
    try {
      const res = await fetch(`/api/photos/${id}/comments`);
      if (!res.ok) throw new Error(`comments ${res.status}`);
      const list = (await res.json()) as PhotoCommentItem[];
      setCommentsByPhoto((prev) => ({ ...prev, [id]: { status: "loaded", data: list } }));
    } catch {
      // Ошибка сети/сервера: в кэш ничего не пишем (иначе «Комментариев пока нет»
      // мелькнуло бы раньше данных). Показываем ошибку, можно нажать «Повторить».
      setCommentsByPhoto((prev) => {
        if (prev[id]?.status === "loaded") return prev; // уже есть данные — не ломаем
        return { ...prev, [id]: { status: "error", data: [] } };
      });
    }
  }, [photo?.id, isLoggedIn]); // eslint-disable-line react-hooks/exhaustive-deps

  // сбрасываем состояние на новом фото (комментарии не трогаем — они в кэше по id)
  useEffect(() => {
    setMessage(null);
    setCopied(false);
    refreshComments();
  }, [photo?.id]); // eslint-disable-line react-hooks/exhaustive-deps

  // клавиатура: ← → переключение, Esc — закрыть
  useEffect(() => {
    function onKey(e: KeyboardEvent) {
      if (e.key === "ArrowLeft") go(-1);
      else if (e.key === "ArrowRight") go(1);
      else if (e.key === "Escape") onClose();
    }
    window.addEventListener("keydown", onKey);
    return () => window.removeEventListener("keydown", onKey);
  }, [go, onClose]);

  // блокируем прокрутку страницы под лайтбоксом
  useEffect(() => {
    const prev = document.body.style.overflow;
    document.body.style.overflow = "hidden";
    return () => {
      document.body.style.overflow = prev;
    };
  }, []);

  // панель справа — строго по высоте левой колонки (фото + нижний блок), но не выше экрана
  useEffect(() => {
    const col = colRef.current;
    if (!col) return;
    const update = () => {
      const h = col.offsetHeight;
      if (h > 0) setPanelH(Math.min(h, window.innerHeight - 24));
    };
    update();
    const ro = new ResizeObserver(update);
    ro.observe(col);
    window.addEventListener("resize", update);
    return () => {
      ro.disconnect();
      window.removeEventListener("resize", update);
    };
  }, [photo?.id]);

  async function addComment(text: string, parentId: number | null): Promise<boolean> {
    if (!photo) return false;
    try {
      const res = await fetch(`/api/photos/${photo.id}/comments`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ text, parentId }),
      });
      if (res.ok) {
        const item = (await res.json()) as PhotoCommentItem;
        setCommentsByPhoto((prev) => {
          const cur = prev[photo.id];
          return { ...prev, [photo.id]: { status: "loaded", data: [...(cur?.data ?? []), item] } };
        });
        return true;
      }
      const j = await res.json().catch(() => null);
      setMessage(j?.error ?? "Не удалось отправить комментарий");
      return false;
    } catch {
      return false;
    }
  }

  async function toggleLike(commentId: number) {
    if (!photo) return;
    try {
      const res = await fetch(`/api/photos/${photo.id}/comments/${commentId}/like`, { method: "POST" });
      if (res.ok) {
        const r = (await res.json()) as {
          liked: boolean;
          likeCount: number;
          likedByMe: boolean;
          likers: { nickname: string; skinUrl: string | null }[];
        };
        setCommentsByPhoto((prev) => {
          const cur = prev[photo.id];
          return {
            ...prev,
            [photo.id]: {
              status: cur?.status ?? "loaded",
              data: (cur?.data ?? []).map((c) =>
                c.id === commentId
                  ? { ...c, likedByMe: r.likedByMe, likeCount: r.likeCount, likers: r.likers }
                  : c
              ),
            },
          };
        });
      }
    } catch {
      // молча: лайк не критичен
    }
  }

  /** «Поделиться»: копирует ссылку на просмотр этого фото в галерее. */
  async function share() {
    if (!photo) return;
    const url = `${window.location.origin}/gallery?photo=${photo.id}`;
    try {
      if (navigator.clipboard?.writeText) {
        await navigator.clipboard.writeText(url);
      } else {
        const ta = document.createElement("textarea");
        ta.value = url;
        ta.style.position = "fixed";
        ta.style.opacity = "0";
        document.body.appendChild(ta);
        ta.select();
        document.execCommand("copy");
        document.body.removeChild(ta);
      }
      setCopied(true);
      setMessage(null);
      window.setTimeout(() => setCopied(false), 2000);
    } catch {
      setMessage("Не удалось скопировать ссылку");
    }
  }

  if (!photo) return null;

  /** Клик по фото: левая половина — назад, правая — вперёд. */
  function handleImageClick(e: React.MouseEvent) {
    const rect = (e.currentTarget as HTMLElement).getBoundingClientRect();
    const x = e.clientX - rect.left;
    if (x < rect.width / 2) go(-1);
    else go(1);
  }

  return (
    <div
      className="fixed inset-0 z-[70] bg-black/70 flex flex-col items-stretch justify-center overflow-hidden cursor-default md:flex-row md:items-center md:justify-center"
      onClick={onClose}
    >
      <div
        className="mc-panel relative flex min-h-0 w-full flex-1 flex-col md:w-auto md:flex-none md:flex-row md:shrink-0"
        onClick={(e) => e.stopPropagation()}
      >
        {/* ---- Левая колонка: фото + нижний блок под ним ---- */}
        <div ref={colRef} className="flex min-h-0 flex-col md:flex-none">
          {/* Фото: чистая картинка, стрелки и счётчик прямо на ней */}
          <div
            className="group relative flex min-h-0 cursor-pointer items-center justify-center bg-black md:block"
            onClick={handleImageClick}
          >
            <img
              key={photo.id}
              src={photo.url}
              alt={photo.caption || "Фото"}
              className="block max-h-[55dvh] max-w-full object-contain select-none md:max-h-[calc(100vh-64px)] md:max-w-[calc(100vw-412px)]"
              draggable={false}
            />

            {/* Закрыть: на телефоне кнопка поверх фото, на десктопе — в панели справа */}
            <button
              onClick={(e) => {
                e.stopPropagation();
                onClose();
              }}
              aria-label="Закрыть"
              className="mc-btn absolute right-2 top-2 z-10 h-9 w-9 p-0 md:hidden"
            >
              <svg className="h-5 w-5" fill="none" stroke="currentColor" strokeWidth={2.5} viewBox="0 0 24 24" aria-hidden>
                <path strokeLinecap="square" d="M7 7l10 10M17 7L7 17" />
              </svg>
            </button>

            {photos.length > 1 && (
              <>
                {/* Навигация-стрелки (появляются на фото при наведении) */}
                <button
                  onClick={(e) => {
                    e.stopPropagation();
                    go(-1);
                  }}
                  aria-label="Предыдущее фото"
                  className="mc-panel-flat absolute left-3 top-1/2 -translate-y-1/2 h-11 w-11 text-white flex items-center justify-center opacity-90 transition-opacity cursor-pointer md:opacity-0 md:group-hover:opacity-90"
                >
                  <Chevron dir="left" className="w-7 h-7" />
                </button>
                <button
                  onClick={(e) => {
                    e.stopPropagation();
                    go(1);
                  }}
                  aria-label="Следующее фото"
                  className="mc-panel-flat absolute right-3 top-1/2 -translate-y-1/2 h-11 w-11 text-white flex items-center justify-center opacity-90 transition-opacity cursor-pointer md:opacity-0 md:group-hover:opacity-90"
                >
                  <Chevron dir="right" className="w-7 h-7" />
                </button>

                {/* Счётчик на полупрозрачном фоне прямо на фото */}
                <div className="absolute bottom-2 left-1/2 -translate-x-1/2 text-xs text-white bg-black/70 border-2 border-black px-3 py-1 pointer-events-none">
                  {index + 1} / {photos.length}
                </div>
              </>
            )}
          </div>

          {/* ---- Нижний блок под фото (VK-стиль): сезон слева, «Поделиться» справа ---- */}
          <div className="h-14 shrink-0 bg-[var(--card)] border-t-2 border-black flex items-center justify-between gap-3 px-5">
            <span className="text-sm text-[var(--text-secondary)]">
              {photo.seasonNumber ? (
                <Link
                  href={`/gallery?season=${photo.seasonId}`}
                  className="hover:text-[var(--mc-green)] transition-colors"
                >
                  <span className="md:hidden">Сезон {photo.seasonNumber}</span>
                  <span className="hidden md:inline">Фотографии сезона {photo.seasonNumber}</span>
                </Link>
              ) : (
                "Фотографии"
              )}
            </span>
            <button
              onClick={share}
              title="Скопировать ссылку на фото"
              className="mc-btn text-sm"
            >
              <svg
                className="w-4 h-4"
                fill="none"
                stroke="currentColor"
                strokeWidth={2}
                viewBox="0 0 24 24"
              >
                <path strokeLinecap="round" strokeLinejoin="round" d="M5 15l7-7 7 7M12 8v12" />
              </svg>
              {copied ? "Ссылка скопирована" : "Поделиться"}
            </button>
          </div>
        </div>

        {/* ---- Панель информации: высота = фото + нижний блок, комментарии скроллятся отдельно ---- */}
        <aside
          className="w-full shrink-0 bg-[var(--card)] border-t-2 md:border-t-0 md:border-l-2 border-black flex min-h-0 flex-1 flex-col overflow-hidden md:flex-none md:h-[var(--panel-h)] md:w-[400px] md:max-w-[46vw]"
          style={{ "--panel-h": panelH ? `${panelH}px` : "auto" } as React.CSSProperties}
        >
          <div className="px-5 py-4 border-b-2 border-black shrink-0">
            <div className="flex items-center gap-3">
              <div className="flex-1 min-w-0">
                <Link
                  href={`/profile/${encodeURIComponent(photo.authorNickname)}`}
                  className="text-[var(--mc-green)] hover:underline font-semibold"
                >
                  {photo.authorNickname}
                </Link>
                <div className="text-xs text-[var(--text-muted)]">
                  {photo.seasonNumber ? `Сезон ${photo.seasonNumber}` : "Без сезона"}
                  {photo.albumName ? ` · из альбома «${photo.albumName}»` : ""}
                </div>
              </div>
              <button
                onClick={onClose}
                className="mc-btn h-9 w-9 p-0 text-[var(--text-muted)] hover:text-[var(--text)] hidden md:inline-flex"
                title="Закрыть"
                aria-label="Закрыть"
              >
                <svg className="h-5 w-5" fill="none" stroke="currentColor" strokeWidth={2.5} viewBox="0 0 24 24" aria-hidden>
                  <path strokeLinecap="square" d="M7 7l10 10M17 7L7 17" />
                </svg>
              </button>
            </div>
          </div>

          <div className="flex-1 flex flex-col min-h-0 overflow-hidden">
            {/* Основной блок (мета, подпись) — не участвует в скролле комментариев */}
            <div
              className={`shrink overflow-y-auto no-scrollbar min-h-0 px-5 pt-4 pb-4 space-y-4 ${
                photo.caption ? "" : "hidden md:block"
              }`}
            >
              <div className="hidden text-sm space-y-1.5 md:block">
                <div className="flex gap-2">
                  <span className="text-[var(--text-muted)] shrink-0 w-32">Автор</span>
                  <Link
                    href={`/profile/${encodeURIComponent(photo.authorNickname)}`}
                    className="text-[var(--mc-green)] hover:underline"
                  >
                    {photo.authorNickname}
                  </Link>
                </div>
                <div className="flex gap-2">
                  <span className="text-[var(--text-muted)] shrink-0 w-32">Сезон</span>
                  <span>{photo.seasonNumber ? `Сезон ${photo.seasonNumber}` : "—"}</span>
                </div>
                <div className="flex gap-2">
                  <span className="text-[var(--text-muted)] shrink-0 w-32">Загружено</span>
                  <span>{ruDate(photo.createdAt)}</span>
                </div>
                <div className="flex gap-2">
                  <span className="text-[var(--text-muted)] shrink-0 w-32">Название</span>
                  <span className="break-words">{photo.originalName}</span>
                </div>
                <div className="flex gap-2">
                  <span className="text-[var(--text-muted)] shrink-0 w-32">Размер</span>
                  <span>{(photo.size / 1024).toFixed(0)} КБ</span>
                </div>
                <div className="flex gap-2">
                  <span className="text-[var(--text-muted)] shrink-0 w-32">Доступ</span>
                  <span>{visibilityLabel(photo.visibility)}</span>
                </div>
              </div>

              {photo.caption && <p className="text-sm whitespace-pre-wrap break-words">{photo.caption}</p>}
            </div>

            {/* Комментарии: линия сверху, поле ввода наверху, список скроллится без видимого скроллбара */}
            <div className="border-t-2 border-black min-h-0 flex-1 flex flex-col overflow-hidden">
              {message && <p className="text-xs text-[var(--mc-red)] shrink-0 px-5 pt-2">{message}</p>}
              {isLoggedIn ? (
                <CommentTree
                  key={photo.id}
                  panel
                  listTitle={cs?.status === "loaded" ? `Комментарии (${cs.data.length})` : "Комментарии"}
                  comments={comments ?? []}
                  status={cs?.status ?? "loading"}
                  onRetry={refreshComments}
                  viewerNickname={viewerNickname}
                  onAddComment={addComment}
                  onToggleLike={(commentId) => toggleLike(commentId)}
                />
              ) : (
                <h3 className="text-sm font-semibold text-[var(--text-muted)] px-5 pt-3 pb-3">
                  Комментарии видны только зарегистрированным.
                </h3>
              )}
            </div>
          </div>
        </aside>
      </div>
    </div>
  );
}