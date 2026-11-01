import { splitLinks } from "@/lib/linkify";

/** Текст с кликабельными ссылками (http/https/www). */
export default function Linkify({ text }: { text: string }) {
  return (
    <>
      {splitLinks(text).map((part, index) =>
        part.href ? (
          <a
            key={index}
            href={part.href}
            target="_blank"
            rel="noopener noreferrer"
            className="break-all text-inherit underline underline-offset-2 hover:text-[var(--mc-green-light)]"
          >
            {part.text}
          </a>
        ) : (
          <span key={index}>{part.text}</span>
        )
      )}
    </>
  );
}
