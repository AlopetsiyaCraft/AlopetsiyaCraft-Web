import LoginForm from "./LoginForm";

/** Куда вернуть после входа: только относительный путь внутри сайта. */
function safeCallback(value: string | string[] | undefined): string {
  const raw = Array.isArray(value) ? value[0] : value;
  if (typeof raw === "string" && raw.startsWith("/") && !raw.startsWith("//")) return raw;
  return "/";
}

export default async function LoginPage({
  searchParams,
}: {
  searchParams: Promise<{ callbackUrl?: string | string[] }>;
}) {
  const params = await searchParams;
  return <LoginForm callbackUrl={safeCallback(params?.callbackUrl)} />;
}

export const metadata = {
  title: "Вход",
};
