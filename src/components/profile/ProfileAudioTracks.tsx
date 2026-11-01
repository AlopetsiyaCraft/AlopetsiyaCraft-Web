"use client";

import { usePlayer, type PlayerTrack } from "@/components/player/PlayerContext";
import type { AudioPreviewItem } from "@/lib/wallPreview";

function PlayIcon({ className = "h-4 w-4" }: { className?: string }) {
  return (
    <svg className={className} fill="currentColor" viewBox="0 0 24 24" aria-hidden>
      <path d="M8 5.5v13l11-6.5-11-6.5z" />
    </svg>
  );
}

function PauseIcon({ className = "h-4 w-4" }: { className?: string }) {
  return (
    <svg className={className} fill="currentColor" viewBox="0 0 24 24" aria-hidden>
      <path d="M7 5h4v14H7zM13 5h4v14h-4z" />
    </svg>
  );
}

function MusicIcon({ className = "h-4 w-4" }: { className?: string }) {
  return (
    <svg className={className} fill="currentColor" viewBox="0 0 24 24" aria-hidden>
      <path d="M12 3v10.55A4 4 0 1 0 14 17V7h4V3h-6z" />
    </svg>
  );
}

/**
 * Список треков в блоке «Аудио» на обзоре профиля.
 * Играет через общий мини-плеер сайта — без нативного <audio controls>.
 */
export default function ProfileAudioTracks({
  tracks,
}: {
  tracks: AudioPreviewItem[];
}) {
  const player = usePlayer();

  const queue: PlayerTrack[] = tracks.map((track) => ({
    id: track.id,
    title: track.title,
    artist: track.artist,
    coverUrl: track.coverThumbUrl ?? track.coverUrl,
    url: track.url,
  }));

  function onTrackClick(track: AudioPreviewItem) {
    if (player.track?.id === track.id) {
      player.toggle();
      return;
    }
    player.play(queue, track.id);
  }

  return (
    <ul className="flex flex-col divide-y-2 divide-black/30">
      {tracks.map((track) => {
        const isActive = player.track?.id === track.id;
        const isPlaying = isActive && player.playing;
        return (
          <li key={track.id}>
            <button
              type="button"
              onClick={() => onTrackClick(track)}
              title={isPlaying ? `Пауза — ${track.title}` : `Слушать — ${track.title}`}
              aria-label={isPlaying ? `Пауза: ${track.title}` : `Слушать: ${track.title}`}
              className={`group flex w-full items-center gap-2 border-2 px-1 py-1.5 text-left transition-colors ${
                isActive
                  ? "border-black bg-[var(--hover)]"
                  : "border-transparent hover:border-black hover:bg-[var(--hover)]"
              }`}
            >
              <span className="relative flex h-9 w-9 shrink-0 items-center justify-center overflow-hidden border-2 border-black bg-[var(--card-alt)] text-[var(--mc-green-light)]">
                {track.coverThumbUrl || track.coverUrl ? (
                  // eslint-disable-next-line @next/next/no-img-element
                  <img
                    src={track.coverThumbUrl ?? (track.coverUrl as string)}
                    alt=""
                    loading="lazy"
                    className="h-full w-full object-cover"
                  />
                ) : (
                  <MusicIcon />
                )}
                <span
                  className={`absolute inset-0 flex items-center justify-center bg-black/55 text-white transition-opacity ${
                    isActive ? "opacity-100" : "opacity-0 group-hover:opacity-100"
                  }`}
                >
                  {isPlaying ? <PauseIcon /> : <PlayIcon />}
                </span>
              </span>

              <span className="min-w-0 flex-1">
                <span className="block truncate text-xs font-medium">
                  {track.title}
                </span>
                <span className="block truncate text-[0.6rem] text-[var(--text-muted)]">
                  {track.artist ||
                    (isActive ? (isPlaying ? "Играет…" : "Пауза") : "Без исполнителя")}
                </span>
              </span>

              {isActive && (
                <span className="shrink-0 text-[0.55rem] uppercase tracking-[0.08em] text-[var(--mc-green-light)]">
                  {isPlaying ? "LIVE" : "Пауза"}
                </span>
              )}
            </button>
          </li>
        );
      })}
    </ul>
  );
}
