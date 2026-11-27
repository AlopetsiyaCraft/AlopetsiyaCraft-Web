import type { CSSProperties } from "react";
import { nickColorValue } from "@/lib/profileCustomization";

export type CosmeticStyle = "solid" | "gradient";
export type CosmeticKind = "title" | "nick_effect";

export interface CosmeticPayload {
  /** For a title: plain text. For a nick effect this is empty. */
  title?: string;
  style?: CosmeticStyle;
  colors?: string[];
  /** Precomputed Fen's RPG Titles string (legacy &-colors). */
  titleGame?: string;
}

const HEX_RE = /^#[0-9a-f]{6}$/i;

/** Minecraft's 16 legacy colours, used for Fen's title/nameplate. */
const LEGACY_COLORS: Array<[string, string]> = [
  ["&0", "#000000"],
  ["&1", "#0000aa"],
  ["&2", "#00aa00"],
  ["&3", "#00aaaa"],
  ["&4", "#aa0000"],
  ["&5", "#aa00aa"],
  ["&6", "#ffaa00"],
  ["&7", "#aaaaaa"],
  ["&8", "#555555"],
  ["&9", "#5555ff"],
  ["&a", "#55ff55"],
  ["&b", "#55ffff"],
  ["&c", "#ff5555"],
  ["&d", "#ff55ff"],
  ["&e", "#ffff55"],
  ["&f", "#ffffff"],
];

function rgb(hex: string): [number, number, number] | null {
  if (!HEX_RE.test(hex)) return null;
  return [
    parseInt(hex.slice(1, 3), 16),
    parseInt(hex.slice(3, 5), 16),
    parseInt(hex.slice(5, 7), 16),
  ];
}

/** Closest legacy Minecraft colour code for a hex colour. */
export function legacyColor(hex: string | null | undefined): string {
  const value = rgb(hex ?? "");
  if (!value) return "&f";
  let best = "&f";
  let bestDistance = Infinity;
  for (const [code, candidate] of LEGACY_COLORS) {
    const c = rgb(candidate);
    if (!c) continue;
    const distance =
      (value[0] - c[0]) ** 2 + (value[1] - c[1]) ** 2 + (value[2] - c[2]) ** 2;
    if (distance < bestDistance) {
      bestDistance = distance;
      best = code;
    }
  }
  return best;
}

export function parseCosmeticPayload(raw: string | null | undefined): CosmeticPayload {
  if (!raw) return {};
  try {
    const value = JSON.parse(raw) as unknown;
    if (!value || typeof value !== "object" || Array.isArray(value)) return {};
    const obj = value as Record<string, unknown>;
    const payload: CosmeticPayload = {};
    if (typeof obj.title === "string") payload.title = sanitizeTitle(obj.title);
    if (obj.style === "gradient" || obj.style === "solid") payload.style = obj.style;
    if (Array.isArray(obj.colors)) {
      payload.colors = obj.colors
        .filter((color): color is string => typeof color === "string")
        .map((color) => color.trim())
        .filter((color) => HEX_RE.test(color))
        .slice(0, 4);
    }
    if (typeof obj.titleGame === "string") payload.titleGame = obj.titleGame;
    return payload;
  } catch {
    return {};
  }
}

/** Plain title text safe for chat components and JSON payloads. */
export function sanitizeTitle(value: string): string {
  return value
    .replace(/<[^>]*>/g, "")
    .replace(/[>&§\r\n\t]/g, "")
    .replace(/\s{2,}/g, " ")
    .trim()
    .slice(0, 48);
}

export function payloadColors(payload: CosmeticPayload): string[] {
  const colors = (payload.colors ?? []).filter((color) => HEX_RE.test(color));
  if (colors.length > 0) return colors;
  return ["#f2c94c"];
}

export function isGradient(payload: CosmeticPayload): boolean {
  return payload.style === "gradient" && payloadColors(payload).length > 1;
}

/** CSS for a title/nickname (solid colour or gradient text). */
export function cosmeticCss(
  payload: CosmeticPayload,
  fallbackColor?: string | null
): CSSProperties {
  const colors = payloadColors(payload);
  if (isGradient(payload)) {
    return {
      backgroundImage: `linear-gradient(90deg, ${colors.join(", ")})`,
      WebkitBackgroundClip: "text",
      backgroundClip: "text",
      color: "transparent",
    };
  }
  return { color: colors[0] ?? nickColorValue(fallbackColor) ?? undefined };
}

export function nickStyleCss(
  rawStyle: string | null | undefined,
  fallbackColor?: string | null
): CSSProperties {
  return cosmeticCss(parseCosmeticPayload(rawStyle), fallbackColor);
}

export function titleStyleCss(rawPayload: string | null | undefined): CSSProperties {
  return cosmeticCss(parseCosmeticPayload(rawPayload));
}

/**
 * String for PlayerName Styler's %displayname% / %title% placeholders.
 * Supports solid &#rrggbb and MiniMessage-style gradients.
 */
export function nickString(nickname: string, payload: CosmeticPayload): string {
  const colors = payloadColors(payload);
  const name = sanitizeTitle(nickname) || nickname;
  if (isGradient(payload)) {
    return `<gradient:${colors.join(":")}>${name}</gradient>`;
  }
  return `&#${colors[0].slice(1)}${name}`;
}

/** String for Fen's RPG Titles (legacy &-colour, no gradients). */
export function titleGameString(title: string, payload: CosmeticPayload): string {
  if (payload.titleGame) return payload.titleGame;
  const colors = payloadColors(payload);
  return `${legacyColor(colors[0])}${sanitizeTitle(title)}`;
}

/** Styled title without brackets, for Fen's title above the head. */
export function titleHeadString(title: string, payload: CosmeticPayload): string {
  const colors = payloadColors(payload);
  const text = sanitizeTitle(title);
  if (isGradient(payload)) {
    return `<gradient:${colors.join(":")}>${text}</gradient>`;
  }
  return `&#${colors[0].slice(1)}${text}`;
}

/** String for PlayerName Styler's %title% placeholder (chat/tab). */
export function titleChatString(title: string, payload: CosmeticPayload): string {
  const colors = payloadColors(payload);
  const text = sanitizeTitle(title);
  if (isGradient(payload)) {
    return `<gradient:${colors.join(":")}>${text}</gradient>`;
  }
  return `&#${colors[0].slice(1)}${text}`;
}

/** Build a stored title payload from the admin editor values. */
export function buildTitlePayload(
  title: string,
  style: CosmeticStyle,
  colors: string[]
): CosmeticPayload {
  const clean = sanitizeTitle(title);
  const safeColors = colors
    .map((color) => color.trim())
    .filter((color) => HEX_RE.test(color))
    .slice(0, 4);
  const finalColors = safeColors.length > 0 ? safeColors : ["#f2c94c"];
  return {
    title: clean,
    style: style === "gradient" && finalColors.length > 1 ? "gradient" : "solid",
    colors: finalColors,
    titleGame: `${legacyColor(finalColors[0])}${clean}`,
  };
}

/** Stable key for deduplicating owned cosmetics (colour variants are distinct). */
export function cosmeticKey(
  kind: CosmeticKind,
  title: string | null | undefined,
  payload: CosmeticPayload
): string {
  if (kind === "title") {
    const colors = payloadColors(payload).join(",");
    return `title:${sanitizeTitle(title ?? payload.title ?? "").toLowerCase()}:${payload.style ?? "solid"}:${colors}`;
  }
  return `nick:${JSON.stringify(payload)}`;
}

export function buildNickPayload(style: CosmeticStyle, colors: string[]): CosmeticPayload {
  const safeColors = colors
    .map((color) => color.trim())
    .filter((color) => HEX_RE.test(color))
    .slice(0, 4);
  return {
    style: style === "gradient" && safeColors.length > 1 ? "gradient" : "solid",
    colors: safeColors.length > 0 ? safeColors : ["#5d9c3c", "#f2c94c"],
  };
}

/** Values for the game bridge endpoint. */
export function cosmeticStrings(
  nickname: string,
  title: string | null | undefined,
  titlePayloadRaw: string | null | undefined,
  nickStyleRaw: string | null | undefined,
  nickColor: string | null | undefined
): { titleGame: string; titleHead: string; titleChat: string; nickString: string } {
  const titlePayload = parseCosmeticPayload(titlePayloadRaw);
  const cleanTitle = sanitizeTitle(title ?? titlePayload.title ?? "");
  const nickPayload = parseCosmeticPayload(nickStyleRaw);
  const hasNickStyle = (nickPayload.colors?.length ?? 0) > 0;
  const solidFallback = nickColorValue(nickColor);
  const nick = hasNickStyle
    ? nickString(nickname, nickPayload)
    : solidFallback
      ? `&#${solidFallback.slice(1)}${nickname}`
      : "";
  return {
    titleGame: cleanTitle ? titleGameString(cleanTitle, titlePayload) : "",
    titleHead: cleanTitle ? titleHeadString(cleanTitle, titlePayload) : "",
    titleChat: cleanTitle ? titleChatString(cleanTitle, titlePayload) : "",
    nickString: nick,
  };
}
