import Link from "next/link";
import { notFound } from "next/navigation";
import { eq } from "drizzle-orm";
import { auth } from "@/lib/auth";
import { db } from "@/lib/db";
import { users } from "@/lib/db/schema";
import { loadPetCollection } from "@/lib/pets";
import PetCollection from "@/components/PetCollection";

export default async function ProfilePetsPage({
  params,
}: {
  params: Promise<{ nick: string }>;
}) {
  const { nick } = await params;
  const session = await auth();
  const viewerId = session?.user?.id ? parseInt(session.user.id, 10) : null;

  const target = await db
    .select({
      id: users.id,
      nickname: users.nickname,
    })
    .from(users)
    .where(eq(users.nickname, nick))
    .get();
  if (!target) notFound();
  const isOwn = viewerId === target.id;

  const pets = await loadPetCollection(target.id);

  return (
    <div className="flex flex-col gap-4">
      <section className="mc-panel overflow-hidden">
        <div className="mc-head flex items-center justify-between gap-2">
          <span>Питомцы</span>
          <span className="text-[0.58rem] font-normal normal-case tracking-normal text-[var(--text-muted)]">
            {pets.length} в коллекции
          </span>
        </div>
        <div className="border-b-2 border-black/40 px-4 py-3 text-sm text-[var(--text-secondary)]">
          {isOwn
            ? "Активный питомец следует за тобой в игре. Одновременно можно держать только одного — остальные ждут в коллекции. Смена применяется в течение ~10 секунд."
            : "Питомцы игрока. Активный питомец следует за хозяином в игре."}
        </div>

        {pets.length === 0 ? (
          <div className="flex flex-col items-start gap-3 p-5">
            <p className="text-sm text-[var(--text-muted)]">
              {isOwn
                ? "У тебя пока нет питомцев."
                : "У игрока пока нет питомцев."}
            </p>
            {isOwn && (
              <Link href="/shop" className="mc-btn mc-btn-primary px-3 py-1.5 text-xs">
                Перейти в магазин
              </Link>
            )}
          </div>
        ) : (
          <PetCollection key={target.id} pets={pets} isOwn={isOwn} />
        )}
      </section>
    </div>
  );
}
