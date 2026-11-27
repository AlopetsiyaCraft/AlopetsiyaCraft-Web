"use client";

import Link from "next/link";
import { useEffect, useState } from "react";
import { cosmeticCss, type CosmeticPayload } from "@/lib/cosmetics";

interface CosmeticItem {
  id: number;
  kind: "title" | "nick_effect";
  key: string;
  active: boolean;
  title: string;
  payload: CosmeticPayload;
}

export default function ProfileCosmeticsForm({ nickname }: { nickname: string }) {
  const [items, setItems] = useState<CosmeticItem[]>([]);
  const [loading, setLoading] = useState(true);
  const [busy, setBusy] = useState<number | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [message, setMessage] = useState<string | null>(null);

  useEffect(() => {
    let cancelled = false;
    fetch("/api/user/cosmetics")
      .then((res) => (res.ok ? res.json() : Promise.reject(new Error("Не удалось загрузить косметику"))))
      .then((data: CosmeticItem[]) => {
        if (!cancelled) setItems(data);
      })
      .catch((e: unknown) => {
        if (!cancelled) setError(e instanceof Error ? e.message : "Ошибка");
      })
      .finally(() => {
        if (!cancelled) setLoading(false);
      });
    return () => {
      cancelled = true;
    };
  }, []);

  async function select(item: CosmeticItem) {
    setBusy(item.id);
    setError(null);
    setMessage(null);
    try {
      const res = await fetch("/api/user/cosmetics", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ id: item.id }),
      });
      const data = (await res.json()) as { error?: string };
      if (!res.ok) throw new Error(data.error || "Не удалось выбрать");
      setItems((prev) =>
        prev.map((entry) =>
          entry.kind === item.kind
            ? { ...entry, active: entry.id === item.id }
            : entry
        )
      );
      setMessage(item.kind === "title" ? "Титул выбран" : "Ник-эффект выбран");
    } catch (e) {
      setError(e instanceof Error ? e.message : "Ошибка");
    } finally {
      setBusy(null);
    }
  }

  const titles = items.filter((item) => item.kind === "title");
  const nicks = items.filter((item) => item.kind === "nick_effect");

  return (
    <section className="mc-panel overflow-hidden">
      <div className="mc-head">Косметика</div>
      <div className="flex flex-col gap-5 p-4">
        <p className="text-xs text-[var(--text-muted)]">
          Титул и цвет ника покупаются в магазине. Активным может быть один титул и
          один ник-эффект; изменения появятся в игре в течение нескольких секунд.
        </p>

        {loading ? (
          <p className="text-sm text-[var(--text-muted)]">Загрузка…</p>
        ) : items.length === 0 ? (
          <p className="text-sm text-[var(--text-muted)]">
            Пока ничего не куплено.{" "}
            <Link href="/shop" className="text-[var(--mc-green-light)] underline">
              Открыть магазин
            </Link>
            .
          </p>
        ) : (
          <>
            {titles.length > 0 && (
              <div>
                <h3 className="mb-2 text-xs font-bold uppercase tracking-[0.1em] text-[var(--text-secondary)]">
                  Титул
                </h3>
                <div className="flex flex-wrap gap-2">
                  {titles.map((item) => (
                    <button
                      key={item.id}
                      type="button"
                      onClick={() => void select(item)}
                      disabled={busy === item.id || item.active}
                      className={`border-2 px-2.5 py-1.5 text-xs transition-colors ${
                        item.active
                          ? "border-[var(--mc-green-light)] bg-[rgba(93,156,60,0.16)]"
                          : "border-black bg-[var(--bg)] hover:bg-[var(--hover)]"
                      }`}
                    >
                      <span style={cosmeticCss(item.payload)}>
                        [{item.title || item.key}]
                      </span>
                      {item.active && (
                        <span className="ml-2 text-[0.6rem] text-[var(--mc-green-light)]">
                          активен
                        </span>
                      )}
                    </button>
                  ))}
                </div>
              </div>
            )}

            {nicks.length > 0 && (
              <div>
                <h3 className="mb-2 text-xs font-bold uppercase tracking-[0.1em] text-[var(--text-secondary)]">
                  Ник-эффект
                </h3>
                <div className="flex flex-wrap gap-2">
                  {nicks.map((item) => (
                    <button
                      key={item.id}
                      type="button"
                      onClick={() => void select(item)}
                      disabled={busy === item.id || item.active}
                      className={`border-2 px-2.5 py-1.5 text-xs transition-colors ${
                        item.active
                          ? "border-[var(--mc-green-light)] bg-[rgba(93,156,60,0.16)]"
                          : "border-black bg-[var(--bg)] hover:bg-[var(--hover)]"
                      }`}
                    >
                      <span style={cosmeticCss(item.payload)}>{nickname}</span>
                      {item.active && (
                        <span className="ml-2 text-[0.6rem] text-[var(--mc-green-light)]">
                          активен
                        </span>
                      )}
                    </button>
                  ))}
                </div>
              </div>
            )}
          </>
        )}

        {error && <p className="text-xs text-[var(--mc-red)]">{error}</p>}
        {message && <p className="text-xs text-[var(--mc-green-light)]">{message}</p>}
      </div>
    </section>
  );
}
