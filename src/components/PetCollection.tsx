"use client";

import { useRouter } from "next/navigation";
import { useState } from "react";
import type { Pet, PetStatus } from "@/lib/pets";
import PetSelectButton from "@/components/PetSelectButton";

function sortPets(list: Pet[]): Pet[] {
  return [...list].sort((a, b) => {
    if (a.status !== b.status) return a.status === "active" ? -1 : 1;
    if (b.createdAt !== a.createdAt) return b.createdAt - a.createdAt;
    return b.id - a.id;
  });
}

/**
 * Коллекция питомцев в профиле. Держит оптимистичное состояние статусов,
 * чтобы «Убран» / «Активен» переключались сразу после нажатия кнопки.
 */
export default function PetCollection({
  pets: initialPets,
  isOwn,
}: {
  pets: Pet[];
  isOwn: boolean;
}) {
  const router = useRouter();
  const [pets, setPets] = useState(() => sortPets(initialPets));
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState<string | null>(null);

  async function selectPet(orderId: number | null) {
    if (busy) return;
    const previous = pets;
    const optimistic = sortPets(
      pets.map((pet) => {
        const status: PetStatus =
          orderId != null && pet.id === orderId ? "active" : "hidden";
        return {
          ...pet,
          status,
          statusLabel: status === "active" ? "Активен" : "Убран",
        };
      })
    );
    setPets(optimistic);
    setBusy(true);
    setError(null);
    try {
      const res = await fetch("/api/pets/activate", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ orderId }),
      });
      const data = (await res.json().catch(() => ({}))) as { error?: string };
      if (!res.ok) throw new Error(data.error || "Не удалось выбрать питомца");
      router.refresh();
    } catch (e) {
      setPets(previous);
      setError(e instanceof Error ? e.message : "Ошибка");
    } finally {
      setBusy(false);
    }
  }

  return (
    <>
      {error && (
        <p className="border-b-2 border-black/40 px-4 py-2 text-xs text-[var(--mc-red)]">
          {error}
        </p>
      )}
      <div className="grid grid-cols-1 gap-3 p-4 sm:grid-cols-2 lg:grid-cols-3">
        {pets.map((pet) => {
          const active = pet.status === "active";
          return (
            <article
              key={pet.id}
              className={`relative flex flex-col border-2 p-3 ${
                active
                  ? "border-[var(--mc-green-light)] bg-[var(--mc-green)]/10"
                  : "border-black/50 bg-[var(--bg-alt)]"
              }`}
            >
              <span
                className={`mc-chip absolute right-2 top-2 text-[0.58rem] ${
                  active
                    ? "text-[var(--mc-green-light)]"
                    : "text-[var(--text-muted)]"
                }`}
              >
                {pet.statusLabel}
              </span>
              <div className="text-4xl leading-none">{pet.mobIcon}</div>
              <h2 className="mt-2 truncate text-sm font-bold">{pet.name}</h2>
              <p className="mt-0.5 text-xs text-[var(--text-muted)]">
                {pet.mobLabel}
              </p>
              <p className="mt-1 font-mono text-[0.62rem] text-[var(--text-muted)]">
                заказ #{pet.id} · {pet.createdAtLabel}
              </p>
              {isOwn && (
                <PetSelectButton
                  active={active}
                  busy={busy}
                  onClick={() => selectPet(active ? null : pet.id)}
                />
              )}
            </article>
          );
        })}
      </div>
    </>
  );
}
