"use client";

import { useCallback, useEffect, useMemo, useRef, useState } from "react";
import UploadModal from "./UploadModal";
import { usePlayer, type PlayerTrack } from "@/components/player/PlayerContext";
import { DISC_PRICE_BLD } from "@/lib/currency";

interface Track {
  id: number;
  title: string;
  artist: string | null;
  size: number;
  createdAt: number;
  url: string;
  coverUrl: string | null;
  coverThumbUrl: string | null;
}

interface DiscState {
  state: "pending" | "done" | "failed";
  error?: string;
}

const POLL_TIMEOUTS = 30; // 30 × 2 c = до минуты ждём ответа сервера

function formatSize(bytes: number): string {
  return bytes >= 1024 * 1024
    ? `${(bytes / 1024 / 1024).toFixed(1)} МБ`
    : `${Math.max(1, Math.round(bytes / 1024))} КБ`;
}

function formatDuration(sec: number): string {
  const m = Math.floor(sec / 60);
  const s = Math.floor(sec % 60);
  return `${m}:${s.toString().padStart(2, "0")}`;
}

function PlayIcon() {
  return (
    <svg className="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
      <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M14.752 11.168l-3.197-2.132A1 1 0 0010 9.87v4.263a1 1 0 001.555.832l3.197-2.132a1 1 0 000-1.664z" />
      <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M21 12a9 9 0 11-18 0 9 9 0 0118 0z" />
    </svg>
  );
}

function PauseIcon() {
  return (
    <svg className="w-4 h-4" fill="currentColor" viewBox="0 0 24 24">
      <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M10 9a1 1 0 012 0v6a1 1 0 11-2 0V9zm4 0a1 1 0 012 0v6a1 1 0 11-2 0V9z" />
    </svg>
  );
}

export default function MyAudio({
  isOwn,
  targetNickname,
}: {
  isOwn: boolean;
  targetNickname: string;
}) {
  const [tracks, setTracks] = useState<Track[]>([]);
  const [loading, setLoading] = useState(true);
  const [loadError, setLoadError] = useState<string | null>(null);
  const [disc, setDisc] = useState<Record<number, DiscState>>({});
  const [query, setQuery] = useState("");
  const [uploadOpen, setUploadOpen] = useState(false);
  const player = usePlayer();
  const mountedRef = useRef(true);

  useEffect(() => {
    mountedRef.current = true;
    return () => {
      mountedRef.current = false;
    };
  }, []);

  const refresh = useCallback(async () => {
    try {
      const res = await fetch(`/api/audio?user=${encodeURIComponent(targetNickname)}`);
      if (!res.ok) throw new Error("Пользователь не найден");
      const data = (await res.json()) as Track[];
      if (!mountedRef.current) return;
      setTracks(data);
      setLoading(false);
    } catch {
      if (mountedRef.current) {
        setLoadError("Не удалось загрузить список аудио");
        setLoading(false);
      }
    }
  }, [targetNickname]);

  useEffect(() => {
    refresh();
  }, [refresh]);

  const filtered = useMemo(() => {
    const q = query.trim().toLowerCase();
    if (!q) return tracks;
    return tracks.filter(
      (t) =>
        t.title.toLowerCase().includes(q) ||
        (t.artist ? t.artist.toLowerCase().includes(q) : false)
    );
  }, [tracks, query]);

  const queue: PlayerTrack[] = useMemo(
    () =>
      filtered.map((t) => ({
        id: t.id,
        title: t.title,
        artist: t.artist,
        coverUrl: t.coverThumbUrl ?? t.coverUrl,
        url: t.url,
      })),
    [filtered]
  );

  function togglePlay(track: Track) {
    if (player.track?.id === track.id) {
      player.toggle();
      return;
    }
    player.play(queue, track.id);
  }

  async function makeDisc(track: Track) {
    setDisc((prev) => ({ ...prev, [track.id]: { state: "pending" } }));
    let requestId: number | null = null;
    try {
      const res = await fetch(`/api/audio/${track.id}/disc`, { method: "POST" });
      if (!res.ok) {
        const j = (await res.json().catch(() => null)) as { error?: string } | null;
        throw new Error(j?.error || "Не удалось создать заявку");
      }
      const body = (await res.json()) as { requestId: number };
      requestId = body.requestId;

      for (let i = 0; i < POLL_TIMEOUTS; i++) {
        await new Promise((r) => setTimeout(r, 2000));
        if (!mountedRef.current) return;
        const st = await fetch(`/api/audio/request/${requestId}`);
        if (!st.ok) continue;
        const sj = (await st.json()) as { status: string; error?: string | null };
        if (sj.status === "done") {
          setDisc((prev) => ({ ...prev, [track.id]: { state: "done" } }));
          return;
        }
        if (sj.status === "failed") {
          setDisc((prev) => ({ ...prev, [track.id]: { state: "failed", error: sj.error ?? undefined } }));
          return;
        }
      }
      throw new Error("Сервер не ответил за минуту. Попробуй ещё раз, когда будешь онлайн в игре.");
    } catch (e) {
      if (mountedRef.current) {
        setDisc((prev) => ({
          ...prev,
          [track.id]: { state: "failed", error: e instanceof Error ? e.message : "Ошибка" },
        }));
      }
    }
  }

  async function deleteTrack(track: Track) {
    if (!window.confirm(`Удалить «${track.title}»?`)) return;
    const res = await fetch(`/api/audio/${track.id}`, { method: "DELETE" });
    if (res.ok) {
      if (player.track?.id === track.id) player.close();
      await refresh();
    }
  }

  const discButton = (track: Track) => {
    const state = disc[track.id];
    if (state?.state === "done") {
      return (
        <span className="text-[var(--mc-green-light)] text-xs font-medium whitespace-nowrap">Пластинка выдана!</span>
      );
    }
    if (state?.state === "pending") {
      return (
        <span className="text-[var(--text-muted)] text-xs whitespace-nowrap animate-pulse">Выдаём…</span>
      );
    }
    return (
      <button
        onClick={() => makeDisc(track)}
        className="mc-btn mc-btn-primary text-xs whitespace-nowrap"
        title={`Выдать пластинку с этой песней в игре (нужно быть онлайн) — ${DISC_PRICE_BLD} BLD`}
      >
        💿 Пластинка
      </button>
    );
  };

  return (
    <div className="flex flex-col gap-4">
      <div>
        <h1 className="mc-title text-2xl">
          {isOwn ? "Мои аудио" : <>Аудио: <span className="text-[var(--mc-green)]">{targetNickname}</span></>}
          <span className="text-[var(--text-muted)] text-sm font-normal ml-2">({tracks.length})</span>
        </h1>
        {isOwn ? (
          <p className="text-[var(--text-muted)] text-sm mt-1">
            Нажимай «Загрузить песню» — внутри выбери песню (.mp3) и фото обложки:
            обложка кадрируется в квадрате 1:1 (на сайте — обычная фотка), а на
            пластинке в игре станет пиксельной (16×16).
          </p>
        ) : (
          <p className="text-[var(--text-muted)] text-sm mt-1">Публичная библиотека игрока.</p>
        )}
      </div>

      {isOwn && (
        <div className="flex items-center gap-3">
          <div className="relative flex-1 min-w-0">
            <span className="pointer-events-none absolute left-3 top-1/2 -translate-y-1/2 text-[var(--text-muted)]">
              <svg className="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M21 21l-4.35-4.35M17 11a6 6 0 11-12 0 6 6 0 0112 0z" />
              </svg>
            </span>
            <input
              type="search"
              value={query}
              onChange={(e) => setQuery(e.target.value)}
              placeholder="Поиск по своим песням…"
              className="mc-input pl-9 text-sm"
            />
          </div>
          <button
            onClick={() => setUploadOpen(true)}
            className="mc-btn mc-btn-primary shrink-0 text-sm"
            title="Загрузить новую песню с обложкой"
          >
            Загрузить песню
          </button>
        </div>
      )}

      {loading ? (
        <div className="text-[var(--text-muted)] text-sm py-8 text-center">Загрузка…</div>
      ) : loadError ? (
        <div className="text-[var(--mc-red)] text-sm py-8 text-center">{loadError}</div>
      ) : tracks.length === 0 ? (
        <div className="mc-inset py-10 text-center text-[var(--text-muted)] text-sm">
          {isOwn
            ? "Пока пусто. Нажми «Загрузить песню» и добавь первую!"
            : "У этого игрока пока нет аудио."}
        </div>
      ) : filtered.length === 0 ? (
        <div className="mc-inset py-10 text-center text-[var(--text-muted)] text-sm">
          Ничего не найдено по запросу «{query}».
        </div>
      ) : (
        <div className="mc-panel divide-y divide-[var(--border)]">
          {filtered.map((track, i) => {
            const isPlaying = player.track?.id === track.id && player.playing;
            const isActive = player.track?.id === track.id;
            const dState = disc[track.id];
            return (
              <div
                key={track.id}
                className="flex flex-wrap items-center gap-x-3 gap-y-2 px-3 py-3 sm:flex-nowrap sm:px-4"
              >
                <span className="w-5 text-right text-[var(--text-muted)] text-xs">{i + 1}</span>

                <button
                  onClick={() => togglePlay(track)}
                  className={`h-9 w-9 p-0 ${isActive ? "mc-btn mc-btn-primary" : "mc-btn"}`}
                  title={isPlaying ? "Пауза" : "Слушать"}
                >
                  {isPlaying ? <PauseIcon /> : <PlayIcon />}
                </button>

                {track.coverThumbUrl && (
                  <div className="w-9 h-9 border-2 border-black overflow-hidden shrink-0 bg-[var(--hover)]">
                    {/* eslint-disable-next-line @next/next/no-img-element */}
                    <img src={track.coverThumbUrl} alt="" className="w-full h-full object-cover" />
                  </div>
                )}

                <div className="flex-1 min-w-0">
                  <div className="font-medium text-sm truncate">{track.title}</div>
                  <div className="text-[var(--text-muted)] text-xs">
                    {formatSize(track.size)}
                    {isActive && player.duration > 0 ? ` · ${formatDuration(player.duration)}` : ""}
                    {i === 0 ? " · недавно" : ""}
                  </div>
                </div>

                {/* На телефоне действия уходят на отдельную строку, чтобы не сжимать название трека */}
                <div className="flex w-full flex-wrap items-center justify-end gap-2 sm:w-auto sm:flex-nowrap sm:shrink-0">
                  {isOwn && discButton(track)}
                  {isOwn && dState?.state === "failed" && (
                    <span
                      className="max-w-full truncate text-[var(--mc-red)] text-xs sm:max-w-[220px]"
                      title={dState.error}
                    >
                      {dState.error || "Не вышло"}
                    </span>
                  )}
                  {isOwn && (
                    <button
                      onClick={() => deleteTrack(track)}
                      className="mc-btn h-9 w-9 p-0 text-[var(--text-muted)] hover:text-[var(--mc-red)]"
                      title="Удалить"
                    >
                      <svg className="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                        <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M19 7l-.867 12.142A2 2 0 0116.138 21H7.862a2 2 0 01-1.995-1.858L5 7m5 4v6m4-6v6m1-10V4a1 1 0 00-1-1h-4a1 1 0 00-1 1v3M4 7h16" />
                      </svg>
                    </button>
                  )}
                </div>
              </div>
            );
          })}
        </div>
      )}

      {uploadOpen && (
        <UploadModal
          onClose={() => setUploadOpen(false)}
          onUploaded={() => {
            setUploadOpen(false);
            refresh();
          }}
        />
      )}
    </div>
  );
}