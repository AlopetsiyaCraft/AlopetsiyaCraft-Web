"use client";

import { useState } from "react";

import type { InventoryStack } from "@/lib/inventory";

/** Предмет, подготовленный сервером: имя уже переведено, иконка известна. */
export interface PreparedStack extends InventoryStack {
  /** URL иконки, отрисованной из ассетов игры, или null — адрес не собрался. */
  icon: string | null;
  /** Переведённые названия заклинаний (null, если нет перевода). */
  enchantmentNames?: (string | null)[];
}

export interface PreparedContainers {
  main: (PreparedStack | null)[];
  armor: (PreparedStack | null)[];
  offhand: (PreparedStack | null)[];
  enderChest: (PreparedStack | null)[];
}

interface Props {
  containers: PreparedContainers;
  updatedAt: Date | null;
  playersOnline?: boolean;
}

const CONTAINER_LABELS: { key: keyof PreparedContainers; label: string }[] = [
  { key: "main", label: "Инвентарь" },
  { key: "armor", label: "Броня" },
  { key: "offhand", label: "Оффхенд" },
  { key: "enderChest", label: "Эндер-сундук" },
];

function Counter({ n }: { n: number }) {
  // Количество показываем только для стаков > 1 (как в игре).
  if (n <= 1) return null;
  return (
    <span className="absolute bottom-0 right-0.5 text-[13px] font-bold text-white drop-shadow-[1px_1px_0_rgba(0,0,0,0.9)] pointer-events-none leading-none">
      {n}
    </span>
  );
}

/**
 * Иконка предмета. Если рендерер не смог нарисовать предмет (например, сундук или
 * череп — их в игре рисует BlockEntityRenderer, а не модель), картинка не
 * загрузится, и мы показываем букву от названия, как это делает игра для
 * неизвестных предметов.
 */
function ItemImage({ stack }: { stack: PreparedStack }) {
  const [failed, setFailed] = useState(false);
  if (!stack.icon || failed) {
    const letter = stack.name?.trim().charAt(0).toUpperCase() || "?";
    return (
      <div
        className="w-full h-full flex items-center justify-center text-[var(--text-muted)] text-sm font-bold opacity-60 select-none"
        title={stack.name}
      >
        {letter}
      </div>
    );
  }
  return (
    // eslint-disable-next-line @next/next/no-img-element
    <img
      src={stack.icon}
      alt=""
      draggable={false}
      className="w-full h-full object-contain"
      style={{ imageRendering: "pixelated" }}
      onError={() => setFailed(true)}
    />
  );
}

function Tooltip({ stack }: { stack: PreparedStack }) {
  const durability =
    stack.maxDamage && stack.damage !== undefined
      ? Math.max(0, stack.maxDamage - stack.damage)
      : null;
  const durabilityPct = durability !== null && stack.maxDamage ? durability / stack.maxDamage : null;
  const durabilityColor =
    durabilityPct === null
      ? "text-[var(--text-secondary)]"
      : durabilityPct > 0.5
        ? "text-[var(--mc-green-light)]"
        : durabilityPct > 0.2
          ? "text-[var(--mc-gold)]"
          : "text-[var(--mc-red)]";

  return (
    <div className="pointer-events-none absolute bottom-[calc(100%+8px)] left-1/2 -translate-x-1/2 z-50 hidden w-max max-w-[280px] opacity-0 transition-opacity duration-100 group-hover:opacity-100 md:block">
      <div className="mc-panel px-3 py-2.5">
        <div className="text-sm font-semibold text-white">{stack.name}</div>
        {stack.count > 1 && <div className="text-xs text-[var(--text-secondary)]">Кол-во: {stack.count}</div>}
        {durability !== null && stack.maxDamage && (
          <div className={`text-xs ${durabilityColor}`}>
            Прочность: {durability} / {stack.maxDamage}
          </div>
        )}
        {stack.enchantments && stack.enchantments.length > 0 && (
          <div className="mt-1 flex flex-col gap-0.5">
            {stack.enchantments.map((en, i) => (
              <div key={i} className="text-xs text-[var(--mc-blue)]">
                {enchantmentName(stack, i)}
                {en.lvl > 1 ? ` ${roman(en.lvl)}` : ""}
              </div>
            ))}
          </div>
        )}
        {stack.lore && stack.lore.length > 0 && (
          <div className="mt-1 flex flex-col gap-0.5 text-xs italic text-[var(--text-muted)]">
            {stack.lore.map((line, i) => (
              <div key={i}>{line}</div>
            ))}
          </div>
        )}
        <div className="mt-1.5 pt-1.5 border-t border-white/10 font-mono text-[10px] text-[var(--text-muted)] break-all">
          {stack.id}
        </div>
      </div>
    </div>
  );
}

function enchantmentName(stack: PreparedStack, index: number): string {
  const names = stack.enchantmentNames;
  if (names && names[index]) return names[index];
  const id = stack.enchantments?.[index];
  if (!id) return "";
  const name = id.id.includes(":") ? id.id.split(":")[1]! : id.id;
  return name.replace(/_/g, " ");
}

function roman(n: number): string {
  const vals: [number, string][] = [
    [100, "C"], [90, "XC"], [50, "L"], [40, "XL"], [10, "X"],
    [9, "IX"], [5, "V"], [4, "IV"], [1, "I"],
  ];
  let s = "";
  let v = n;
  for (const [val, sym] of vals) {
    while (v >= val) {
      s += sym;
      v -= val;
    }
  }
  return s;
}

function Slot({
  stack,
  size = 44,
  fluid = false,
}: {
  stack: PreparedStack | null;
  size?: number;
  fluid?: boolean;
}) {
  const boxClass = fluid ? "mc-inset relative aspect-square w-full" : "mc-inset relative";
  const boxStyle = fluid ? undefined : { width: size, height: size };
  if (!stack) {
    return <div className={boxClass} style={boxStyle} />;
  }
  return (
    <div className={`${boxClass} group transition-transform`} style={boxStyle}>
      <div className="absolute inset-[2px] flex items-center justify-center p-0.5">
        <ItemImage stack={stack} />
      </div>
      <Counter n={stack.count} />
      <div className="absolute inset-0 hover:bg-white/10 cursor-pointer" />
      <Tooltip stack={stack} />
    </div>
  );
}

function GridRow({ stacks, cols }: { stacks: (PreparedStack | null)[]; cols: number }) {
  const padded = [...stacks];
  while (padded.length < cols) padded.push(null);
  return (
    <div className="grid w-full min-w-0 grid-cols-9 gap-[3px]">
      {padded.slice(0, cols).map((s, i) => (
        <Slot key={i} stack={s} fluid />
      ))}
    </div>
  );
}

function ContainerBlock({
  title,
  item,
  className = "",
}: {
  title: string;
  item: React.ReactNode;
  className?: string;
}) {
  return (
    <section className={`mc-panel ${className}`}>
      <div className="mc-head">{title}</div>
      <div className="p-2 sm:p-4">{item}</div>
    </section>
  );
}

export default function InventoryGrid({ containers, updatedAt }: Props) {
  // Рюкзак: 4 ряда по 9.
  const mainRows: (PreparedStack | null)[][] = [];
  for (let r = 0; r < 4; r++) mainRows.push(containers.main.slice(r * 9, r * 9 + 9));

  // Броня (ботынки внизу, шлем сверху — как в игре) + оффхенд рядом.
  const armorCol = [...containers.armor].reverse();

  return (
    <div className="flex flex-col gap-6">
      <ContainerBlock
        title="Инвентарь (36)"
        className="w-full max-w-[456px]"
        item={
          <div className="flex w-full max-w-[420px] flex-col gap-[3px]">
            {mainRows.map((row, i) => (
              <GridRow key={i} stacks={row} cols={9} />
            ))}
          </div>
        }
      />

      <div className="flex flex-wrap items-start gap-8">
        <ContainerBlock
          title="Броня и оффхенд"
          item={
            <div className="flex gap-[3px] items-center">
              <div className="flex flex-col gap-[3px]">
                {armorCol.map((s, i) => (
                  <Slot key={i} stack={s} />
                ))}
              </div>
              <div className="mx-1" />
              <Slot stack={containers.offhand[0] ?? null} />
            </div>
          }
        />
        <ContainerBlock
          title="Эндер-сундук (27)"
          className="w-full max-w-[456px]"
          item={
            <div className="flex w-full flex-col gap-[3px]">
              {[0, 1, 2].map((r) => (
                <GridRow key={r} stacks={containers.enderChest.slice(r * 9, r * 9 + 9)} cols={9} />
              ))}
            </div>
          }
        />
      </div>

      {updatedAt && (
        <section className="mc-panel overflow-hidden">
          <div className="mc-head">Снимок</div>
          <div className="px-4 py-3 text-sm text-[var(--text-muted)]">
            Снимок сохранён:{" "}
            <span className="text-[var(--text-secondary)]">
              {updatedAt.toLocaleString("ru-RU")}
            </span>{" "}
            — обновляется при выходе с сервера.
          </div>
        </section>
      )}
    </div>
  );
}