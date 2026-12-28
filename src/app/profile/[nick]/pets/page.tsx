import { redirect } from "next/navigation";

/** Питомцы переехали из вкладки профиля в настройки аккаунта. */
export default function ProfilePetsPage() {
  redirect("/profile/settings#pets");
}
