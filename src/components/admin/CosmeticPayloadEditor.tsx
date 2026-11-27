"use client";

import { useState } from "react";
import {
  buildNickPayload,
  buildTitlePayload,
  cosmeticCss,
  parseCosmeticPayload,
  type CosmeticStyle,
} from "@/lib/cosmetics";

interface Props {
  kind: string;
  payload: string;
  nickname?: string;
  onChange: (payload: string) => void;
}

function initialColors(payload: string): string[] {
  const parsed = parseCosmeticPayload(payload);
  const colors = (parsed.colors ?? []).filter((color) => /^#[0-9a-f]{6}$/i.test(color));
  return colors.length > 0 ? colors : ["#f2c94c", "#5d9c3c"];
}

export default function CosmeticPayloadEditor({
  kind,
  payload,
  nickname = "AlexMilash",
  onChange,
}: Props) {
  const parsed = parseCosmeticPayload(payload);
  const [title, setTitle] = useState(parsed.title ?? "");
  const [style, setStyle] = useState<CosmeticStyle>(parsed.style ?? "solid");
  const [colors, setColors] = useState<string[]>(initialColors(payload));

  if (kind !== "title" && kind !== "nick_effect") {
    return null;
  }

  function emit(nextTitle: string, nextStyle: CosmeticStyle, nextColors: string[]) {
    const next =
      kind === "title"
        ? buildTitlePayload(nextTitle, nextStyle, nextColors)
        : buildNickPayload(nextStyle, nextColors);
    onChange(JSON.stringify(next));
  }

  function changeTitle(value: string) {
    setTitle(value);
    emit(value, style, colors);
  }

  function changeStyle(value: CosmeticStyle) {
    setStyle(value);
    emit(title, value, colors);
  }

  function changeColor(index: number, value: string) {
    const next = colors.map((color, i) => (i === index ? value : color));
    setColors(next);
    emit(title, style, next);
  }

  function addStop() {
    if (colors.length >= 4) return;
    const next = [...colors, colors[colors.length - 1] ?? "#f2c94c"];
    setColors(next);
    emit(title, style, next);
  }

  function removeStop(index: number) {
    if (colors.length <= 1) return;
    const next = colors.filter((_, i) => i !== index);
    setColors(next);
    emit(title, style, next);
  }

  const previewPayload = parseCosmeticPayload(payload);

  return (
    <div className="flex flex-col gap-3 border-2 border-black bg-[var(--bg)] p-3">
      {kind === "title" && (
        <label className="flex flex-col gap-1 text-xs text-[var(--text-muted)]">
          Текст титула (без скобок)
          <input
            value={title}
            onChange={(e) => changeTitle(e.target.value)}
            maxLength={48}
            placeholder="Легенда Алопеции"
            className="mc-input"
          />
        </label>
      )}

      <div className="flex flex-wrap items-center gap-2 text-xs">
        <span className="text-[var(--text-muted)]">Цвет:</span>
        <button
          type="button"
          onClick={() => changeStyle("solid")}
          className={`mc-btn px-2 py-1 text-[0.65rem] ${
            style === "solid" ? "mc-btn-primary" : ""
          }`}
        >
          Сплошной
        </button>
        <button
          type="button"
          onClick={() => changeStyle("gradient")}
          className={`mc-btn px-2 py-1 text-[0.65rem] ${
            style === "gradient" ? "mc-btn-primary" : ""
          }`}
        >
          Градиент
        </button>
      </div>

      <div className="flex flex-wrap items-center gap-2">
        {colors.map((color, index) => (
          <label
            key={index}
            className="flex items-center gap-1 border-2 border-black bg-[var(--card)] px-2 py-1 text-[0.6rem] text-[var(--text-muted)]"
          >
            {style === "gradient" ? `#${index + 1}` : "Цвет"}
            <input
              type="color"
              value={color}
              onChange={(e) => changeColor(index, e.target.value)}
              className="h-6 w-8 cursor-pointer border-0 bg-transparent p-0"
            />
            {style === "gradient" && colors.length > 1 && (
              <button
                type="button"
                onClick={() => removeStop(index)}
                className="px-1 text-[var(--mc-red)]"
                title="Убрать цвет"
              >
                ×
              </button>
            )}
          </label>
        ))}
        {style === "gradient" && colors.length < 4 && (
          <button
            type="button"
            onClick={addStop}
            className="mc-btn px-2 py-1 text-[0.65rem]"
          >
            + цвет
          </button>
        )}
      </div>

      <div className="flex flex-wrap items-center gap-2 border-t-2 border-black/40 pt-2">
        <span className="text-[0.65rem] text-[var(--text-muted)]">Предпросмотр:</span>
        {kind === "title" ? (
          <span
            className="text-sm font-bold"
            style={cosmeticCss(previewPayload)}
          >
            [{title || "Титул"}]
          </span>
        ) : (
          <span className="text-sm font-bold" style={cosmeticCss(previewPayload)}>
            {nickname}
          </span>
        )}
      </div>

      {kind === "title" && (
        <p className="text-[0.62rem] text-[var(--text-muted)]">
          В чате и на сайте титул может быть градиентным. Над головой в игре
          Fen&apos;s RPG Titles использует ближайший из 16 цветов Minecraft.
        </p>
      )}
    </div>
  );
}
