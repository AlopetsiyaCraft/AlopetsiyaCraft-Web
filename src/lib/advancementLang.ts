import ru from "./advancementLangRu.json";

/**
 * Русские названия и описания достижений из официальной локализации
 * Minecraft 1.21.1 (assets/minecraft/lang/ru_ru.json).
 * Ключи вида advancements.<path>.title / .description.
 */

export interface LocalizedAdvancement {
  title: string;
  description: string | null;
}

/**
 * В базе встречаются id из других версий/модов — для них в 1.21.1 ключ
 * называется иначе. Алиасы покрывают такие случаи.
 */
const ALIASES: Record<string, string> = {
  "minecraft:husbandry/bred_all_animals": "minecraft:husbandry/breed_all_animals",
  "minecraft:husbandry/obtain_netherite_hoe": "minecraft:husbandry/netherite_hoe",
  "minecraft:adventure/read_power_of_chiseled_bookshelf":
    "minecraft:adventure/read_power_from_chiseled_bookshelf",
};

const translations = ru as Record<string, string>;

/** Ключ локализации для advancement id (`minecraft:story/root`). */
function advancementKey(id: string): string | null {
  const resolved = ALIASES[id] ?? id;
  const [namespace, ...rest] = resolved.split(":");
  const rawPath = rest.join(":");
  if (!rawPath) return null;
  const path = rawPath.replace(/\//g, ".");
  return namespace === "minecraft"
    ? `advancements.${path}`
    : `advancements.${namespace}.${path}`;
}

/**
 * Переводит название и описание достижения на русский.
 * Если перевода нет (модовое достижение), возвращает то, что пришло с сервера.
 */
export function localizeAdvancement(
  id: string,
  fallbackTitle: string,
  fallbackDescription: string | null
): LocalizedAdvancement {
  const key = advancementKey(id);
  if (!key) {
    return { title: fallbackTitle, description: fallbackDescription };
  }
  const title = translations[`${key}.title`];
  const description = translations[`${key}.description`];
  return {
    title: title || fallbackTitle,
    description: description || fallbackDescription,
  };
}
