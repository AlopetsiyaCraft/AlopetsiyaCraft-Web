import { NextRequest, NextResponse } from "next/server";
import { registerUser } from "@/lib/registerUser";

export async function POST(request: NextRequest) {
  try {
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
