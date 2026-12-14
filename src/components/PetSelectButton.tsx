"use client";

import { useRouter } from "next/navigation";
import { useState } from "react";

/** Переключает активного питомца через /api/pets/activate. */
export default function PetSelectButton({
  orderId,
  active,
}: {
  orderId: number;
  active: boolean;
}) {
  const router = useRouter();
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState<string | null>(null);

  async function toggle() {
    if (busy) return;
    setBusy(true);
    setError(null);
    try {
      const res = await fetch("/api/pets/activate", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ orderId: active ? null : orderId }),
      });
      const data = (await res.json().catch(() => ({}))) as { error?: string };
      if (!res.ok) throw new Error(data.error || "Не удалось выбрать питомца");
      router.refresh();
    } catch (e) {
      setError(e instanceof Error ? e.message : "Ошибка");
    } finally {
      setBusy(false);
    }
  }

  return (
    <div className="mt-3">
      <button
        type="button"
        onClick={toggle}
        disabled={busy}
        className={`mc-btn w-full px-2 py-1.5 text-[0.68rem] ${
          active ? "mc-btn-danger" : "mc-btn-primary"
        } disabled:opacity-60`}
      >
        {busy ? "..." : active ? "Убрать активного" : "Сделать активным"}
      </button>
      {error && (
        <p className="mt-1 text-[0.65rem] leading-snug text-[var(--mc-red)]">{error}</p>
      )}
    </div>
  );
}
