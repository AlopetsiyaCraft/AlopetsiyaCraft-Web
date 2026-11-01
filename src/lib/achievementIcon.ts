/** Ссылка на иконку предмета достижения через рендерер ванильных ассетов. */
export function achievementIconUrl(icon: string | null | undefined): string | null {
  if (!icon) return null;
  const [namespace, ...rest] = icon.split(":");
  const path = rest.join("/");
  if (!namespace || !path) return null;
  return `/api/mc-icon/${encodeURIComponent(namespace)}/${path
    .split("/")
    .filter(Boolean)
    .map(encodeURIComponent)
    .join("/")}`;
}
