import NextAuth from "next-auth";
import Credentials from "next-auth/providers/credentials";
import bcrypt from "bcryptjs";
import { db } from "./db";
import { users } from "./db/schema";
import { eq, sql } from "drizzle-orm";
import {
  clientIpFromHeaders,
  resetLoginRateLimit,
  takeLoginRateLimit,
} from "./loginRateLimit";

export const { handlers, signIn, signOut, auth } = NextAuth({
  trustHost: true,
  providers: [
    Credentials({
      name: "Minecraft",
      credentials: {
        nickname: { label: "Никнейм", type: "text" },
        password: { label: "Пароль", type: "password" },
      },
      async authorize(credentials, request) {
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

        // Лимит перебора живёт здесь, а не только в форме входа: прямой
        // POST /api/auth/callback/credentials тоже проходит через authorize().
        // Ключ — ник (его не подделать) + IP из доверенного хопа прокси.
        const ip = clientIpFromHeaders(request?.headers);
        const limit = takeLoginRateLimit(nickname, ip);
        if (!limit.ok) {
          console.warn(`[auth] Лимит попыток входа: nick=${nickname}, ip=${ip}`);
          return null;
        }

        const user = await db
          .select()
          .from(users)
          .where(sql`lower(${users.nickname}) = ${nickname.toLowerCase()}`)
          .get();

        if (!user) {
          console.warn(`[auth] Неудачный вход (нет пользователя): nick=${nickname}, ip=${ip}`);
          return null;
        }

        const isValid = await bcrypt.compare(
          password,
          user.passwordHash
        );

        if (!isValid) {
          console.warn(`[auth] Неудачный вход (пароль): nick=${nickname}, ip=${ip}`);
          return null;
        }

        // Успешный вход не должен оставлять игрока в блокировке.
        resetLoginRateLimit(nickname, ip);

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
        token.name = user.name;
      }
      // Смена ника в настройках не обновляет уже выданный JWT, поэтому
      // подтягиваем актуальный ник из БД: иначе чат и заявки на пластинку
      // уходят под старым ником, которого у игрока уже нет.
      if (token.id) {
        const userId = Number(token.id);
        if (Number.isFinite(userId)) {
          try {
            const row = await db
              .select({ nickname: users.nickname })
              .from(users)
              .where(eq(users.id, userId))
              .get();
            if (row) token.name = row.nickname;
          } catch (error) {
            // Сбой БД не должен ломать вход — останется ник из токена.
            console.error("Не удалось прочитать ник из БД для токена:", error);
          }
        }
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
