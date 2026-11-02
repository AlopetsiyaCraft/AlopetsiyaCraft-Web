import type { NextRequest } from "next/server";

/**
 * Читает тело запроса с ограничением размера.
 *
 * `request.formData()` читает всё тело в память до того, как маршрут проверит
 * `file.size`, поэтому запрос на гигабайты съедал бы память раньше проверки.
 * Сначала отсекаем по `Content-Length`, затем дочитываем поток с тем же
 * лимитом: chunked-запрос может прийти без этого заголовка.
 *
 * `null` означает «тело больше лимита».
 */
export async function readLimitedBody(
  request: NextRequest,
  limit: number
): Promise<Uint8Array | null> {
  const declared = request.headers.get("content-length");
  if (declared !== null) {
    const size = Number(declared);
    if (Number.isFinite(size) && size > limit) return null;
  }

  if (!request.body) return new Uint8Array(0);

  const reader = request.body.getReader();
  const chunks: Uint8Array[] = [];
  let total = 0;
  for (;;) {
    const { done, value } = await reader.read();
    if (done) break;
    if (!value) continue;
    total += value.byteLength;
    if (total > limit) {
      await reader.cancel();
      return null;
    }
    chunks.push(value);
  }

  const body = new Uint8Array(total);
  let offset = 0;
  for (const chunk of chunks) {
    body.set(chunk, offset);
    offset += chunk.byteLength;
  }
  return body;
}

/** Разбирает multipart из уже прочитанного (и ограниченного) буфера. */
export async function parseFormData(
  body: Uint8Array,
  contentType: string | null
): Promise<FormData | null> {
  try {
    return await new Response(body.buffer as ArrayBuffer, {
      headers: contentType ? { "content-type": contentType } : undefined,
    }).formData();
  } catch {
    return null;
  }
}
