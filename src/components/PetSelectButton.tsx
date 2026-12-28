"use client";

/** Кнопка выбора/снятия активного питомца. */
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
    <div className="mt-3">
      <button
        type="button"
        onClick={onClick}
        disabled={busy}
        className={`mc-btn w-full px-2 py-1.5 text-[0.68rem] ${
          active ? "mc-btn-danger" : "mc-btn-primary"
        } disabled:opacity-60`}
      >
        {busy ? "..." : active ? "Убрать активного" : "Сделать активным"}
      </button>
    </div>
  );
}
