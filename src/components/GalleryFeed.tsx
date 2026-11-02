"use client";

import { useCallback, useEffect, useRef, useState } from "react";
import PhotoLightbox from "./PhotoLightbox";
import type { SeasonOption } from "./PhotoUploader";
import type { PhotoItem } from "@/lib/profile";

/** Размер страницы ленты — столько же по умолчанию отдаёт GET /api/photos. */
const PAGE_SIZE = 24;
/**
 * Если открываем фото из ссылки (/gallery?photo=ID), догружаем страницы,
 * пока не найдём его. Потолок — прежние 200 фото за один «проход».
 */
const OPEN_PHOTO_SCAN_LIMIT = 200;
/** Крупная страница для поиска фото из ссылки — меньше лишних запросов. */
const OPEN_PHOTO_PAGE_SIZE = 48;

type SeasonParam = number | "all";

/** URL страницы фото: фильтр сезона + limit/offset. */
function photosUrl(season: SeasonParam, offset: number, limit: number): string {
  const params = new URLSearchParams({ limit: String(limit), offset: String(offset) });
  if (season !== "all") params.set("seasonId", String(season));
  return `/api/photos?${params.toString()}`;
}

async function fetchPhotos(season: SeasonParam, offset: number, limit: number): Promise<PhotoItem[]> {
  const res = await fetch(photosUrl(season, offset, limit));
  if (!res.ok) throw new Error("Ошибка загрузки");
  return (await res.json()) as PhotoItem[];
}

/**
 * Галерея фото с фильтром по сезонам. Публичная: анонимы видят только public-фото,
 * комментарии скрыты. Загрузка доступна только со страницы своего профиля.
 * Сетка — чистые миниатюры без подписей; инфо — в полноэкранном просмотре.
 * Подгрузка бесконечная: первые 24 фото сразу, дальше — при прокрутке до низа.
 */
export default function GalleryFeed({
  seasons,
  isLoggedIn,
  viewerId,
  viewerNickname,
  fixedSeasonId,
  initialSeasonId,
  openPhotoId,
}: {
  seasons: SeasonOption[];
  isLoggedIn: boolean;
  viewerId: number | null;
  viewerNickname?: string | null;
  fixedSeasonId?: number | null;
  /** Сезон по умолчанию из ссылки (не фиксированный — фильтр можно менять). */
  initialSeasonId?: number | null;
  /** ID фото для открытия из ссылки (/gallery?photo=ID) — открывает лайтбокс на этом фото. */
  openPhotoId?: number | null;
}) {
  const [photos, setPhotos] = useState<PhotoItem[]>([]);
  const [seasonFilter, setSeasonFilter] = useState<number | "all">(initialSeasonId ?? fixedSeasonId ?? "all");
  const [lightboxIndex, setLightboxIndex] = useState<number | null>(null);
  const [loading, setLoading] = useState(true);
  /** Показываем скелетон только если загрузка реально затянулась (>200 мс),
   *  иначе на локальной сети он мелькает на долю секунды. */
  const [showSkeleton, setShowSkeleton] = useState(false);
  const [loadingMore, setLoadingMore] = useState(false);
  const [hasMore, setHasMore] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [moreError, setMoreError] = useState(false);
  /** Ручной повтор после ошибки первой страницы. */
  const [reloadKey, setReloadKey] = useState(0);

  const sentinelRef = useRef<HTMLDivElement | null>(null);
  /** Сколько фото уже пришло — это offset для следующей страницы. */
  const offsetRef = useRef(0);
  const hasMoreRef = useRef(true);
  const loadingMoreRef = useRef(false);
  /** Поколение запроса: ответы старых сезонов не должны попадать в новую ленту. */
  const generationRef = useRef(0);
  /** Ссылка на фото уже обработана — повторно лайтбокс не открываем. */
  const openedPhotoRef = useRef<number | null>(null);

  // По ссылке на конкретное фото грузим без фильтра сезона, чтобы его найти.
  const seasonParam: SeasonParam = openPhotoId != null ? "all" : (fixedSeasonId ?? seasonFilter);

  // Первая страница (или поиск фото из ссылки). Перезапускается при смене сезона.
  useEffect(() => {
    const gen = ++generationRef.current;
    // setState нельзя вызывать прямо в теле эффекта (каскадные рендеры) —
    // откладываем сброс и загрузку на следующий такт.
    const timer = window.setTimeout(() => {
      offsetRef.current = 0;
      hasMoreRef.current = true;
      loadingMoreRef.current = false;
      setPhotos([]);
      setLoading(true);
      setLoadingMore(false);
      setHasMore(true);
      setMoreError(false);
      setError(null);

      void (async () => {
        try {
          let list: PhotoItem[];
          let lastFull: boolean;

          if (openPhotoId != null) {
            // Ищем фото по ссылке: страница за страницей, пока не найдём
            // (или пока сервер не отдаст неполную страницу / не упрёмся в потолок).
            list = [];
            lastFull = false;
            let offset = 0;
            while (offset < OPEN_PHOTO_SCAN_LIMIT) {
              const limit = Math.min(OPEN_PHOTO_PAGE_SIZE, OPEN_PHOTO_SCAN_LIMIT - offset);
              const page = await fetchPhotos(seasonParam, offset, limit);
              if (gen !== generationRef.current) return;
              list = list.concat(page);
              offset += page.length;
              lastFull = page.length === limit;
              if (list.some((p) => p.id === openPhotoId) || !lastFull) break;
            }
          } else {
            list = await fetchPhotos(seasonParam, 0, PAGE_SIZE);
            if (gen !== generationRef.current) return;
            lastFull = list.length === PAGE_SIZE;
          }

          offsetRef.current = list.length;
          hasMoreRef.current = lastFull;
          setHasMore(lastFull);
          setPhotos(list);
        } catch {
          if (gen === generationRef.current) setError("Не удалось загрузить фото");
        } finally {
          if (gen === generationRef.current) setLoading(false);
        }
      })();
    }, 0);

    return () => window.clearTimeout(timer);
  }, [seasonParam, openPhotoId, reloadKey]);

  // Автооткрытие лайтбокса по ссылке: ждём, пока нужное фото появится в ленте.
  useEffect(() => {
    if (openPhotoId == null || openedPhotoRef.current === openPhotoId) return;
    const idx = photos.findIndex((p) => p.id === openPhotoId);
    if (idx < 0) return;
    const timer = window.setTimeout(() => {
      openedPhotoRef.current = openPhotoId;
      setLightboxIndex(idx);
    }, 0);
    return () => window.clearTimeout(timer);
  }, [photos, openPhotoId]);

  // Скелетон с задержкой: быстрые ответы (localhost) не должны мигать заглушкой.
  useEffect(() => {
    if (!loading) {
      const reset = window.setTimeout(() => setShowSkeleton(false), 0);
      return () => window.clearTimeout(reset);
    }
    const timer = window.setTimeout(() => setShowSkeleton(true), 200);
    return () => window.clearTimeout(timer);
  }, [loading]);

  /** Следующая страница по offset. Параллельные вызовы отсекаются флагом. */
  const loadMore = useCallback(async () => {
    if (loadingMoreRef.current || !hasMoreRef.current) return;
    const gen = generationRef.current;
    loadingMoreRef.current = true;
    setLoadingMore(true);
    try {
      const page = await fetchPhotos(seasonParam, offsetRef.current, PAGE_SIZE);
      if (gen !== generationRef.current) return;
      offsetRef.current += page.length;
      if (page.length < PAGE_SIZE) {
        hasMoreRef.current = false;
        setHasMore(false);
      }
      setMoreError(false);
      setPhotos((prev) => {
        // Страховка от дублей, если лента между запросами успела сдвинуться.
        const seen = new Set(prev.map((p) => p.id));
        return [...prev, ...page.filter((p) => !seen.has(p.id))];
      });
    } catch {
      if (gen === generationRef.current) setMoreError(true);
    } finally {
      if (gen === generationRef.current) {
        loadingMoreRef.current = false;
        setLoadingMore(false);
      }
    }
  }, [seasonParam]);

  // Sentinel внизу сетки: как только он попал в зону видимости — грузим ещё.
  useEffect(() => {
    if (loading || error || !hasMore || photos.length === 0) return;
    const node = sentinelRef.current;
    if (!node) return;
    const observer = new IntersectionObserver(
      (entries) => {
        if (entries.some((e) => e.isIntersecting)) void loadMore();
      },
      { rootMargin: "400px 0px" }
    );
    observer.observe(node);
    return () => observer.disconnect();
  }, [loading, error, hasMore, photos.length, loadMore]);

  const fixed = !!fixedSeasonId;

  return (
    <div className="flex flex-col gap-4">
      {!fixed && (
        <div className="mc-panel-flat no-scrollbar flex flex-wrap gap-1 overflow-x-auto p-1.5 sm:flex-nowrap">
          <SeasonTab
            active={seasonFilter === "all"}
            onClick={() => setSeasonFilter("all")}
            label="Все сезоны"
          />
          {seasons.map((s) => (
            <SeasonTab
              key={s.id}
              active={seasonFilter === s.id}
              onClick={() => setSeasonFilter(s.id)}
              label={`Сезон ${s.number}`}
            />
          ))}
        </div>
      )}

      {loading ? (
        showSkeleton ? (
        <div className="grid grid-cols-1 gap-4 sm:grid-cols-2 lg:grid-cols-3" aria-busy="true" aria-label="Загрузка фотографий">
          {Array.from({ length: 6 }).map((_, i) => (
            <div key={i} className="mc-panel-flat p-1.5 shadow-[4px_4px_0_rgba(0,0,0,.55)]">
              <div className="mc-skeleton aspect-video w-full" />
            </div>
          ))}
        </div>
        ) : null
      ) : error ? (
        <div
          role="alert"
          className="mc-panel-flat flex flex-col items-center gap-3 py-10 text-center text-sm text-[var(--mc-red)]"
        >
          {error}
          <button
            type="button"
            onClick={() => setReloadKey((key) => key + 1)}
            className="mc-btn px-3 py-1.5 text-xs"
          >
            Повторить
          </button>
        </div>
      ) : photos.length === 0 ? (
        <div className="mc-panel-flat py-10 text-center text-sm text-[var(--text-muted)]">
          {fixed ? "В этом сезоне пока нет фото." : "Фото пока нет."}
        </div>
      ) : (
        <>
          <div className="grid grid-cols-1 gap-4 sm:grid-cols-2 lg:grid-cols-3">
            {photos.map((p, i) => (
              <button
                key={p.id}
                type="button"
                onClick={() => setLightboxIndex(i)}
                aria-label={p.caption || "Открыть фото"}
                className="mc-panel-flat group block w-full cursor-pointer p-1.5 text-left shadow-[4px_4px_0_rgba(0,0,0,.55)] focus:outline-none focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-[var(--mc-green-light)]"
              >
                {/* «Отпечаток»: паспарту + чёрная рамка вокруг самого снимка */}
                <span className="block overflow-hidden border-2 border-black bg-black">
                  <img
                    src={p.thumbUrl || p.url}
                    alt=""
                    loading="lazy"
                    decoding="async"
                    onError={(e) => {
                      // У старых фото миниатюры может не быть на диске — фолбэк на оригинал.
                      const img = e.currentTarget;
                      if (img.dataset.fallback === "1") return;
                      img.dataset.fallback = "1";
                      if (p.url) img.src = p.url;
                    }}
                    className="block aspect-video w-full object-cover"
                  />
                </span>
              </button>
            ))}
          </div>

          {hasMore && <div ref={sentinelRef} aria-hidden className="h-1" />}

          {loadingMore && (
            <div className="py-1 text-center text-xs text-[var(--text-muted)]">Загрузка…</div>
          )}
          {moreError && (
            <div className="py-1 text-center text-xs text-[var(--mc-red)]">
              Не удалось загрузить ещё фото
            </div>
          )}
        </>
      )}

      {lightboxIndex != null && photos.length > 0 && (
        <PhotoLightbox
          photos={photos}
          initialIndex={lightboxIndex}
          isLoggedIn={isLoggedIn}
          viewerId={viewerId}
          viewerNickname={viewerNickname ?? null}
          onClose={() => {
            setLightboxIndex(null);
            // Снимаем фокус с миниатюры: иначе после закрытия (Escape) на ней
            // остаётся рамка фокуса и выглядит как «выбранное» фото.
            window.requestAnimationFrame(() => {
              const active = document.activeElement;
              if (active instanceof HTMLElement) active.blur();
            });
          }}
          onChanged={(updated) => {
            setPhotos((prev) => prev.map((p) => (p.id === updated.id ? updated : p)));
          }}
          onDeleted={(photoId) => {
            // Фото удалено: убираем его из ленты и сдвигаем offset,
            // иначе серверная выборка «съест» одно фото на следующей странице.
            setPhotos((prev) => prev.filter((p) => p.id !== photoId));
            offsetRef.current = Math.max(0, offsetRef.current - 1);
            setLightboxIndex(null);
          }}
        />
      )}
    </div>
  );
}

/** Пиксельный таб сезона. */
function SeasonTab({
  active,
  onClick,
  label,
}: {
  active: boolean;
  onClick: () => void;
  label: string;
}) {
  return (
    <button
      onClick={onClick}
      className={`shrink-0 cursor-pointer border-2 px-3 py-1.5 text-[0.72rem] font-bold uppercase tracking-[0.08em] transition-colors ${
        active
          ? "border-black bg-[var(--mc-green)] text-[#0f1a08]"
          : "border-transparent text-[var(--text-muted)] hover:border-black hover:bg-[var(--hover)] hover:text-[var(--text)]"
      }`}
    >
      {label}
    </button>
  );
}
