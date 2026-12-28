"use client";

/** Тумблер выбора/снятия активного питомца. */
export default function PetSelectButton({
  active,
  busy,
  onClick,
}: {
  active: boolean;
  busy?: boolean;
  onClick: () => void;
}) {
  return (
    <div className="mt-3 flex items-center justify-end">
      <button
        type="button"
        role="switch"
        aria-checked={active}
        aria-label="Активный питомец"
        onClick={onClick}
        disabled={busy}
        className={`relative h-6 w-11 shrink-0 border-2 border-black transition-colors disabled:opacity-60 ${
          active ? "bg-[var(--mc-green)]" : "bg-[var(--bg)]"
        }`}
      >
        <span
          aria-hidden="true"
          className={`absolute top-0.5 h-4 w-4 border-2 border-black bg-[var(--text)] transition-all ${
            active ? "left-[1.35rem]" : "left-0.5"
          }`}
        />
      </button>
    </div>
  );
}
