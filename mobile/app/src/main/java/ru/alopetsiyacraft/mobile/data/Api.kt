package ru.alopetsiyacraft.mobile.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.FormBody
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import java.util.concurrent.TimeUnit

/**
 * Клиент к сайту. Авторизация — обычная cookie-сессия NextAuth: приложение
 * проходит тот же вход, что и браузер, и дальше носит cookie с собой.
 */
object Api {
    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        coerceInputValues = true
    }

    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .followRedirects(false)
        .build()

    private val JSON_TYPE = "application/json; charset=utf-8".toMediaType()

    private fun request(url: String, cookies: String?): Request.Builder {
        val builder = Request.Builder().url(url).header("Accept", "application/json")
        if (!cookies.isNullOrBlank()) builder.header("Cookie", cookies)
        return builder
    }

    /** Забирает Set-Cookie и складывает в одну строку Cookie для следующих запросов. */
    private fun saveCookies(context: Context, response: Response) {
        val incoming = response.headers("Set-Cookie")
        if (incoming.isEmpty()) return

        val current = Prefs.cookies(context).orEmpty()
            .split(";")
            .map { it.trim() }
            .filter { it.contains("=") }
            .associate { it.substringBefore("=") to it.substringAfter("=") }
            .toMutableMap()

        for (raw in incoming) {
            val pair = raw.substringBefore(";")
            val name = pair.substringBefore("=").trim()
            val value = pair.substringAfter("=", "").trim()
            if (name.isBlank()) continue
            if (value.isEmpty()) current.remove(name) else current[name] = value
        }

        Prefs.setCookies(
            context,
            current.entries.joinToString("; ") { "${it.key}=${it.value}" }.ifBlank { null }
        )
    }

    private fun base(context: Context): String? = Prefs.serverUrl(context)

    fun absolute(context: Context, path: String?): String? {
        if (path.isNullOrBlank()) return null
        if (path.startsWith("http://") || path.startsWith("https://")) return path
        val root = base(context) ?: return null
        return root + (if (path.startsWith("/")) path else "/$path")
    }

    suspend fun summary(context: Context): Summary {
        val root = base(context) ?: error("Не задан адрес сервера")
        return summary(root)
    }

    suspend fun summary(root: String): Summary = withContext(Dispatchers.IO) {
        val req = request("$root/api/mobile/summary", null).get().build()
        client.newCall(req).execute().use { response ->
            val body = response.body?.string().orEmpty()
            if (!response.isSuccessful) error("Сервер ответил ${response.code}")
            json.decodeFromString(Summary.serializer(), body)
        }
    }

    suspend fun session(context: Context): Session? = withContext(Dispatchers.IO) {
        val root = base(context) ?: return@withContext null
        val req = request("$root/api/auth/session", Prefs.cookies(context)).get().build()
        client.newCall(req).execute().use { response ->
            saveCookies(context, response)
            if (!response.isSuccessful) return@withContext null
            val body = response.body?.string().orEmpty()
            if (body.isBlank() || body == "{}") null
            else runCatching { json.decodeFromString(Session.serializer(), body) }.getOrNull()
        }
    }

    /** Возвращает null при успехе или текст ошибки. */
    suspend fun login(context: Context, nickname: String, password: String): String? =
        withContext(Dispatchers.IO) {
            val root = base(context) ?: return@withContext "Не задан адрес сервера"
            try {
                val csrfReq = request("$root/api/auth/csrf", Prefs.cookies(context)).get().build()
                val token = client.newCall(csrfReq).execute().use { response ->
                    saveCookies(context, response)
                    if (!response.isSuccessful) {
                        return@withContext "Сервер недоступен (${response.code})"
                    }
                    val body = response.body?.string().orEmpty()
                    runCatching {
                        json.parseToJsonElement(body).jsonObject["csrfToken"]?.jsonPrimitive?.content
                    }.getOrNull()
                } ?: return@withContext "Не удалось получить CSRF-токен"

                val form = FormBody.Builder()
                    .add("csrfToken", token)
                    .add("nickname", nickname.trim())
                    .add("password", password)
                    .add("callbackUrl", "$root/")
                    .build()

                val loginReq = request("$root/api/auth/callback/credentials", Prefs.cookies(context))
                    .post(form)
                    .build()

                val success = client.newCall(loginReq).execute().use { response ->
                    saveCookies(context, response)
                    val location = response.header("Location").orEmpty()
                    response.code in 300..399 && !location.contains("error=")
                }

                if (!success) return@withContext "Неверный никнейм или пароль"
                val session = session(context)
                if (session?.user?.name.isNullOrBlank()) "Не удалось войти" else null
            } catch (e: Exception) {
                e.message ?: "Ошибка сети"
            }
        }

    /** skinUrl игрока из публичного /api/chat/head (JSON, не картинка). */
    suspend fun skinUrl(context: Context, nickname: String): String? = withContext(Dispatchers.IO) {
        val root = base(context) ?: return@withContext null
        val encoded = java.net.URLEncoder.encode(nickname, "UTF-8")
        val req = request("$root/api/chat/head?nickname=$encoded", null).get().build()
        client.newCall(req).execute().use { response ->
            if (!response.isSuccessful) return@withContext null
            runCatching {
                json.decodeFromString(SkinInfo.serializer(), response.body?.string().orEmpty()).skinUrl
            }.getOrNull()
        }
    }

    suspend fun chat(context: Context, seasonId: Int?, limit: Int = 50): List<ChatMessage> =
        withContext(Dispatchers.IO) {
            val root = base(context) ?: error("Не задан адрес сервера")
            val query = buildString {
                append("?limit=$limit")
                if (seasonId != null) append("&seasonId=$seasonId")
            }
            val req = request("$root/api/chat$query", Prefs.cookies(context)).get().build()
            client.newCall(req).execute().use { response ->
                val body = response.body?.string().orEmpty()
                if (!response.isSuccessful) error("Сервер ответил ${response.code}")
                json.decodeFromString(kotlinx.serialization.builtins.ListSerializer(ChatMessage.serializer()), body)
            }
        }

    /** Возвращает null при успехе или текст ошибки. */
    suspend fun buy(context: Context, productId: Int): String? = withContext(Dispatchers.IO) {
        val root = base(context) ?: return@withContext "Не задан адрес сервера"
        try {
            val payload = json.encodeToString(BuyRequest.serializer(), BuyRequest(productId))
            val req = request("$root/api/shop/buy", Prefs.cookies(context))
                .post(payload.toRequestBody(JSON_TYPE))
                .build()
            client.newCall(req).execute().use { response ->
                saveCookies(context, response)
                if (response.isSuccessful) null
                else {
                    val body = response.body?.string().orEmpty()
                    val message = runCatching {
                        json.parseToJsonElement(body).jsonObject["error"]?.jsonPrimitive?.content
                    }.getOrNull()
                    message ?: "Не удалось купить (${response.code})"
                }
            }
        } catch (e: Exception) {
            e.message ?: "Ошибка сети"
        }
    }

    suspend fun sendChat(context: Context, message: String, seasonId: Int?, replyToId: Long? = null): String? =
        withContext(Dispatchers.IO) {
            val root = base(context) ?: return@withContext "Не задан адрес сервера"
            try {
                val payload = json.encodeToString(ChatRequest.serializer(), ChatRequest(message, seasonId, replyToId))
                val req = request("$root/api/chat", Prefs.cookies(context))
                    .post(payload.toRequestBody(JSON_TYPE))
                    .build()
                client.newCall(req).execute().use { response ->
                    saveCookies(context, response)
                    when {
                        response.isSuccessful -> null
                        response.code == 401 -> "Нужно войти в аккаунт"
                        else -> "Не удалось отправить (${response.code})"
                    }
                }
            } catch (e: Exception) {
                e.message ?: "Ошибка сети"
            }
        }

    private suspend inline fun <reified T> getJson(context: Context, path: String, cookies: Boolean): T? =
        withContext(Dispatchers.IO) {
            val root = base(context) ?: return@withContext null
            val req = request(root + path, if (cookies) Prefs.cookies(context) else null).get().build()
            client.newCall(req).execute().use { response ->
                if (response.code == 401) return@withContext null
                if (!response.isSuccessful) error("Сервер ответил ${response.code}")
                val body = response.body?.string().orEmpty()
                runCatching { json.decodeFromString<T>(body) }.getOrNull()
            }
        }

    suspend fun gallery(context: Context, limit: Int = 48): List<GalleryItem>? =
        getJson(context, "/api/mobile/gallery?limit=$limit", cookies = false)

    suspend fun market(context: Context, limit: Int = 50): List<MarketItem>? =
        getJson(context, "/api/mobile/market?limit=$limit", cookies = false)

    suspend fun shop(context: Context): List<ShopItem>? =
        getJson(context, "/api/mobile/shop", cookies = false)

    suspend fun seasons(context: Context): List<SeasonItem>? =
        getJson(context, "/api/seasons", cookies = false)

    suspend fun me(context: Context): Me? =
        getJson(context, "/api/mobile/me", cookies = true)

    suspend fun audio(context: Context): List<AudioTrack>? =
        getJson(context, "/api/audio", cookies = true)

    /** Скачивает файл трека с cookie-сессией (MediaPlayer не умеет cookie). */
    suspend fun downloadTrack(context: Context, id: Int): ByteArray? = withContext(Dispatchers.IO) {
        val root = base(context) ?: return@withContext null
        val req = request("$root/api/audio/$id/file", Prefs.cookies(context)).get().build()
        client.newCall(req).execute().use { response ->
            if (!response.isSuccessful) return@withContext null
            val body = response.body ?: return@withContext null
            if (body.contentLength() > 40L * 1024 * 1024) return@withContext null
            body.bytes()
        }
    }

    fun logout(context: Context) {
        Prefs.setCookies(context, null)
    }
}
