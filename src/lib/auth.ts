import NextAuth from "next-auth";
import Credentials from "next-auth/providers/credentials";
import bcrypt from "bcryptjs";
import { db } from "./db";
import { users } from "./db/schema";
import { sql } from "drizzle-orm";

export const { handlers, signIn, signOut, auth } = NextAuth({
  trustHost: true,
  providers: [
    Credentials({
      name: "Minecraft",
      credentials: {
        nickname: { label: "Никнейм", type: "text" },
        password: { label: "Пароль", type: "password" },
      },
      async authorize(credentials) {
        // Ник сравниваем без учёта регистра и пробелов — так же, как при
        // входе на Minecraft-сервер (/api/auth/mc-login). Иначе «AlexMilash»
        // и «alexmilash» — разные аккаунты для сайта, но один для игры.
        const nickname =
          typeof credentials?.nickname === "string" ? credentials.nickname.trim() : "";
        const password =
          typeof credentials?.password === "string" ? credentials.password : "";

        if (!nickname || !password) {
          return null;
        }

        const user = await db
          .select()
          .from(users)
          .where(sql`lower(${users.nickname}) = ${nickname.toLowerCase()}`)
          .get();

        if (!user) {
          return null;
        }

        const isValid = await bcrypt.compare(
          password,
          user.passwordHash
        );

        if (!isValid) {
          return null;
        }

        return {
          id: user.id.toString(),
          name: user.nickname,
          email: null,
          image: null,
        };
      },
    }),
  ],
  session: {
    strategy: "jwt",
  },
  callbacks: {
    async jwt({ token, user }) {
      if (user) {
        token.id = user.id;
      }
      return token;
    },
    async session({ session, token }) {
      if (session.user && token.id) {
        session.user.id = token.id as string;
      }
      return session;
    },
  },
  pages: {
    signIn: "/auth/login",
  },
});
