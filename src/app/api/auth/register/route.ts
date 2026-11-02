import { NextRequest, NextResponse } from "next/server";
import { registerUser } from "@/lib/registerUser";
import {
  clientIpFromHeaders,
  registerRateLimitMessage,
  takeRegisterRateLimit,
} from "@/lib/loginRateLimit";

export async function POST(request: NextRequest) {
  try {
    // Не больше 5 попыток регистрации с одного IP за 10 минут. Счётчик
    // увеличивается до обработки, чтобы перебор ников тоже упирался в лимит.
    const ip = clientIpFromHeaders(request.headers);
    const limit = takeRegisterRateLimit(ip);
    if (!limit.ok) {
      return NextResponse.json(
        { error: registerRateLimitMessage(limit) },
        {
          status: 429,
          headers: {
            "Retry-After": String(Math.ceil(limit.retryAfterMs / 1000)),
          },
        }
      );
    }

    const body = await request.json();
    const result = await registerUser(body?.nickname, body?.password);

    if (!result.ok) {
      return NextResponse.json({ error: result.error }, { status: 400 });
    }

    return NextResponse.json(
      { message: "Регистрация успешна", userId: result.userId },
      { status: 201 }
    );
  } catch (error) {
    console.error("Registration error:", error);
    return NextResponse.json(
      { error: "Ошибка сервера" },
      { status: 500 }
    );
  }
}
