/**
 * Разбивает текст на обычные куски и ссылки, чтобы в чате можно было
 * кликнуть по URL. Поддерживаются http(s):// и www.
 */

export interface LinkPart {
  text: string;
  /** Заполнено, если это ссылка. */
  href?: string;
}

/**
 * Ссылка не должна «съедать» точку/запятую/закрывающую скобку в конце
 * предложения, поэтому последний символ ограничен.
 */
const URL_RE = /((?:https?:\/\/|www\.)[^\s<>"']*[^\s<>"'.,;:!?)\]])/gi;

export function splitLinks(text: string): LinkPart[] {
  return text.split(URL_RE).map((part, index) => {
    // Нечётные элементы — это захваченные регуляркой ссылки.
    if (index % 2 === 1) {
      return {
        text: part,
        href: part.toLowerCase().startsWith("www.") ? `https://${part}` : part,
      };
    }
    return { text: part };
  });
}
