package ru.alopetsiyacraft.app.core.net

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.jsonObject
import okhttp3.FormBody
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import okio.BufferedSink
import okio.source
import java.io.File
import java.io.IOException
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString

class ApiException(val status: Int, val body: String) : IOException("HTTP $status")

/**
 * All HTTP goes through one OkHttp client with a persistent cookie jar.
 * Redirects are never followed automatically: NextAuth login depends on
 * inspecting the 302 and its Set-Cookie headers.
 */
class ApiClient(
    private val baseUrlProvider: () -> String,
    val cookieJar: PersistentCookieJar,
) {
    val json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
        explicitNulls = false
        encodeDefaults = true
    }

    val client: OkHttpClient = OkHttpClient.Builder()
        .cookieJar(cookieJar)
        .followRedirects(false)
        .followSslRedirects(false)
        .connectTimeout(java.time.Duration.ofSeconds(12))
        .readTimeout(java.time.Duration.ofSeconds(25))
        .writeTimeout(java.time.Duration.ofSeconds(25))
        .build()

    val baseUrl: String get() = baseUrlProvider()

    fun absolute(path: String?): String? {
        if (path.isNullOrBlank()) return null
        if (path.startsWith("http://") || path.startsWith("https://")) return path
        val b = baseUrl.trimEnd('/')
        return "$b/${path.trimStart('/')}"
    }

    /**
     * Some server fields (for example `mapUrl`) contain the server's own
     * loopback address. On an emulator/phone `127.0.0.1` is the device, so
     * swap that host for the configured site host and keep the map port.
     */
    fun rewriteHost(path: String?): String? {
        if (path.isNullOrBlank()) return null
        val parsed = path.toHttpUrlOrNull() ?: return path
        if (parsed.host !in setOf("127.0.0.1", "localhost", "0.0.0.0")) return path
        val base = baseUrl.toHttpUrlOrNull() ?: return path
        return parsed.newBuilder().host(base.host).build().toString()
    }

    private fun url(path: String): String {
        return if (path.startsWith("http://") || path.startsWith("https://")) path
        else baseUrl.trimEnd('/') + "/" + path.trimStart('/')
    }

    suspend fun get(path: String): RawResponse = withContext(Dispatchers.IO) {
        val request = Request.Builder()
            .url(url(path))
            .get()
            .header("Accept", "application/json")
            .build()
        execute(request)
    }

    suspend fun postForm(path: String, fields: List<Pair<String, String>>): RawResponse =
        withContext(Dispatchers.IO) {
            val form = FormBody.Builder().apply {
                fields.forEach { (key, value) -> add(key, value) }
            }.build()
            val request = Request.Builder()
                .url(url(path))
                .post(form)
                .header("Accept", "application/json, text/html;q=0.9")
                .header("Origin", baseUrl)
                .header("Referer", baseUrl + "/")
                .build()
            execute(request)
        }

    suspend fun postJson(path: String, body: String): RawResponse = withContext(Dispatchers.IO) {
        val request = Request.Builder()
            .url(url(path))
            .post(body.toRequestBody("application/json; charset=utf-8".toMediaType()))
            .header("Accept", "application/json")
            .header("Origin", baseUrl)
            .header("Referer", baseUrl + "/")
            .build()
        execute(request)
    }

    suspend fun patchJson(path: String, body: String): RawResponse = withContext(Dispatchers.IO) {
        val request = Request.Builder()
            .url(url(path))
            .patch(body.toRequestBody("application/json; charset=utf-8".toMediaType()))
            .header("Accept", "application/json")
            .header("Origin", baseUrl)
            .header("Referer", baseUrl + "/")
            .build()
        execute(request)
    }

    suspend fun delete(path: String): RawResponse = withContext(Dispatchers.IO) {
        val request = Request.Builder()
            .url(url(path))
            .delete()
            .header("Accept", "application/json")
            .header("Origin", baseUrl)
            .header("Referer", baseUrl + "/")
            .build()
        execute(request)
    }

    private fun encodeSegment(value: String): String =
        java.net.URLEncoder.encode(value, "UTF-8").replace("+", "%20")

    private fun execute(request: Request): RawResponse {
        val response: Response = client.newCall(request).execute()
        response.use {
            return RawResponse(
                code = it.code,
                body = it.body?.string().orEmpty(),
                location = it.header("Location"),
                headers = it.headers,
            )
        }
    }

    suspend inline fun <reified T> getJson(path: String): T {
        val response = get(path)
        if (response.code !in 200..299) throw ApiException(response.code, response.body)
        return json.decodeFromString(response.body)
    }

    suspend fun getSession(): SessionState {
        val response = get("/api/auth/session")
        if (!response.isSuccessful) return SessionState()
        val trimmed = response.body.trim()
        if (trimmed.isEmpty() || trimmed == "null") return SessionState()
        val element = json.parseToJsonElement(trimmed)
        if (element !is JsonElement) return SessionState()
        val obj = runCatching { element.jsonObject }.getOrNull() ?: return SessionState()
        val userElement = obj["user"] ?: return SessionState()
        if (userElement is kotlinx.serialization.json.JsonNull) return SessionState()
        return runCatching {
            SessionState(user = json.decodeFromJsonElement(SessionUser.serializer(), userElement))
        }.getOrDefault(SessionState())
    }

    suspend fun getMobileSummary(): MobileSummary = getJson("/api/mobile/summary")
    suspend fun getPlayers(): List<PlayerDto> = getJson("/api/players")
    suspend fun getSeasons(): List<SeasonDto> = getJson("/api/seasons")
    suspend fun getSeason(number: Int): SeasonDetailDto = getJson("/api/mobile/seasons/$number")
    suspend fun getAchievements(limit: Int = 24): List<AchievementDto> =
        getJson("/api/achievements/latest?limit=$limit")
    suspend fun getChat(limit: Int = 50, seasonId: Long? = null): List<ChatMessageDto> {
        val query = buildString {
            append("/api/chat?limit=$limit")
            if (seasonId != null) append("&seasonId=$seasonId")
        }
        return getJson(query)
    }

    /**
     * SSE chat stream. The server sends `data: {message}` events and keep-alive
     * comments; the flow ignores comments and emits parsed messages.
     */
    fun chatStream(): Flow<ChatMessageDto> = flow {
        val request = Request.Builder()
            .url(url("/api/chat/stream"))
            .get()
            .header("Accept", "text/event-stream")
            .build()
        val streamClient = client.newBuilder()
            .readTimeout(java.time.Duration.ZERO)
            .build()
        val response = streamClient.newCall(request).execute()
        try {
            if (!response.isSuccessful) throw IOException("Не удалось открыть чат")
            val source = response.body?.source() ?: throw IOException("Пустой поток чата")
            while (!source.exhausted()) {
                val line = source.readUtf8Line() ?: break
                if (!line.startsWith("data:")) continue
                val payload = line.removePrefix("data:").trim()
                if (payload.isEmpty()) continue
                runCatching { json.decodeFromString<ChatMessageDto>(payload) }
                    .getOrNull()
                    ?.let { emit(it) }
            }
        } finally {
            response.close()
        }
    }.flowOn(Dispatchers.IO)

    suspend fun sendChat(message: String) {
        val response = postJson("/api/chat", json.encodeToString(ChatPostRequest(message)))
        if (!response.isSuccessful) throw IOException("Не удалось отправить сообщение")
    }
    suspend fun getMe(): MeDto = getJson("/api/mobile/me")

    suspend fun getMobileNotifications(limit: Int = 20, offset: Int = 0): NotificationsDto =
        getJson("/api/mobile/notifications?limit=$limit&offset=$offset")

    /**
     * Mark one page of notifications read. The server keeps `POST
     * /api/notifications/read` as-is: either `{ids:[…]}` or `{all:true}`.
     */
    suspend fun markNotificationsRead(ids: List<Long> = emptyList(), all: Boolean = false) {
        val body = json.encodeToString(
            NotificationsReadRequest(
                ids = if (all) null else ids.takeIf { it.isNotEmpty() },
                all = if (all) true else null,
            ),
        )
        val response = postJson("/api/notifications/read", body)
        if (response.code !in 200..299) {
            throw IOException(parseError(response.body) ?: "Не удалось отметить прочитанным")
        }
    }

    suspend fun getMobileGallery(limit: Int = 24): List<MobileGalleryItemDto> =
        getJson("/api/mobile/gallery?limit=$limit")

    suspend fun getPhotos(
        limit: Int = 24,
        offset: Int = 0,
        seasonId: Long? = null,
        userId: Long? = null,
    ): List<PhotoDto> {
        val query = buildString {
            append("/api/photos?limit=$limit&offset=$offset")
            if (seasonId != null) append("&seasonId=$seasonId")
            if (userId != null) append("&userId=$userId")
        }
        return getJson(query)
    }

    suspend fun getPhotoComments(photoId: Long): List<PhotoCommentDto> =
        getJson("/api/photos/$photoId/comments")

    suspend fun postPhotoComment(photoId: Long, text: String, parentId: Long?): PhotoCommentDto {
        val body = json.encodeToString(CommentPostBody(text = text, parentId = parentId))
        val response = postJson("/api/photos/$photoId/comments", body)
        val error = runCatching { json.decodeFromString<ApiError>(response.body).error }.getOrNull()
        if (response.code !in 200..299) throw IOException(error ?: "Не удалось отправить комментарий")
        return json.decodeFromString(response.body)
    }

    suspend fun togglePhotoCommentLike(photoId: Long, commentId: Long): CommentLikeResult {
        val response = postJson("/api/photos/$photoId/comments/$commentId/like", "{}")
        if (response.code !in 200..299) throw IOException("Не удалось поставить оценку")
        return json.decodeFromString(response.body)
    }

    /* ------------------------------------------------------------------ */
    /* Profile + wall                                                      */
    /* ------------------------------------------------------------------ */

    suspend fun getMobileProfile(nick: String): MobileProfileDto =
        getJson("/api/mobile/profile/${encodeSegment(nick)}")

    suspend fun getMobileStats(sort: String = "play_time"): MobileStatsDto =
        getJson("/api/mobile/stats?sort=${encodeSegment(sort)}")

    suspend fun getMobileMarket(limit: Int = 50): List<MobileMarketItemDto> =
        getJson("/api/mobile/market?limit=$limit")

    suspend fun getMobileMarketMain(q: String = "", sort: String = "supply"): MobileMarketMainDto {
        val query = buildString {
            append("/api/mobile/market/main?sort=")
            append(encodeSegment(sort))
            if (q.isNotBlank()) {
                append("&q=")
                append(encodeSegment(q))
            }
        }
        return getJson(query)
    }

    suspend fun getMobileMarketDetail(itemKey: String): MobileMarketDetailDto =
        getJson("/api/mobile/market/${encodeSegment(itemKey)}")

    suspend fun getMobileMarketMy(): MobileMarketMyDto =
        getJson("/api/mobile/market/my")

    suspend fun getMobileShopProducts(): List<ShopProductDto> =
        getJson("/api/mobile/shop")

    suspend fun getMobileShopOrders(limit: Int = 50, offset: Int = 0): ShopOrdersDto =
        getJson("/api/mobile/shop/orders?limit=$limit&offset=$offset")

    suspend fun getMobileShopState(): ShopStateDto =
        getJson("/api/mobile/shop/state")

    suspend fun getMobileInventory(): MobileInventoryDto =
        getJson("/api/mobile/inventory")

    suspend fun getMobileWallet(limit: Int = 20, offset: Int = 0): MobileWalletDto =
        getJson("/api/mobile/wallet?limit=$limit&offset=$offset")

    suspend fun exchangeWallet(from: String, amount: Long): WalletExchangeResponse {
        val response = postJson(
            "/api/wallet/exchange",
            json.encodeToString(WalletExchangeRequest(from = from, amount = amount)),
        )
        if (response.code !in 200..299) {
            throw IOException(parseError(response.body) ?: "Не удалось обменять")
        }
        return json.decodeFromString(response.body)
    }

    suspend fun getMobileInventoryJson(): String {
        val response = get("/api/mobile/inventory")
        if (response.code !in 200..299) throw IOException("Не удалось загрузить инвентарь")
        return response.body
    }

    suspend fun buyMarketListing(listingId: Long): TradeActionResponse {
        val response = postJson("/api/market/listings/$listingId/buy", "{}")
        if (response.code !in 200..299) {
            throw IOException(parseError(response.body) ?: "Не удалось купить лот")
        }
        return json.decodeFromString(response.body)
    }

    suspend fun cancelMarketListing(listingId: Long): TradeActionResponse {
        val response = postJson("/api/market/listings/$listingId/cancel", "{}")
        if (response.code !in 200..299) {
            throw IOException(parseError(response.body) ?: "Не удалось снять лот")
        }
        return json.decodeFromString(response.body)
    }

    suspend fun createMarketListing(container: String, slot: Int, priceBld: Int): TradeActionResponse {
        val body = json.encodeToString(MarketListingRequest(container, slot, priceBld))
        val response = postJson("/api/market/listings", body)
        if (response.code !in 200..299) {
            throw IOException(parseError(response.body) ?: "Не удалось выставить лот")
        }
        return json.decodeFromString(response.body)
    }

    suspend fun createMarketOrder(itemKey: String, priceBld: Int): TradeActionResponse {
        val body = json.encodeToString(MarketOrderRequest(itemKey, priceBld))
        val response = postJson("/api/market/orders", body)
        if (response.code !in 200..299) {
            throw IOException(parseError(response.body) ?: "Не удалось создать заявку")
        }
        return json.decodeFromString(response.body)
    }

    suspend fun cancelMarketOrder(orderId: Long): TradeActionResponse {
        val response = postJson("/api/market/orders/$orderId/cancel", "{}")
        if (response.code !in 200..299) {
            throw IOException(parseError(response.body) ?: "Не удалось отменить заявку")
        }
        return json.decodeFromString(response.body)
    }

    suspend fun buyShopProduct(productId: Long): ShopBuyResponse {
        val response = postJson("/api/shop/buy", json.encodeToString(ShopBuyRequest(productId)))
        if (response.code !in 200..299) {
            throw IOException(parseError(response.body) ?: "Не удалось купить товар")
        }
        return json.decodeFromString(response.body)
    }

    suspend fun spinDailyBonus(): DailySpinResponse {
        val response = postJson("/api/daily-bonus/spin", "{}")
        if (response.code !in 200..299) {
            throw IOException(parseError(response.body) ?: "Не удалось прокрутить колесо")
        }
        return json.decodeFromString(response.body)
    }

    suspend fun changeName(nickname: String): MessageResponse {
        val response = postJson("/api/user/name", json.encodeToString(NameRequest(nickname)))
        if (response.code !in 200..299) {
            throw IOException(parseError(response.body) ?: "Не удалось изменить никнейм")
        }
        return json.decodeFromString(response.body)
    }

    suspend fun uploadSkin(file: File, fileName: String): SkinUploadResponse =
        uploadSingleFile("/api/user/skin", "skin", file, fileName, "image/png")

    suspend fun deleteSkin(): MessageResponse {
        val response = delete("/api/user/skin")
        if (response.code !in 200..299) throw IOException(parseError(response.body) ?: "Не удалось удалить скин")
        return json.decodeFromString(response.body)
    }

    suspend fun uploadCape(file: File, fileName: String): CapeUploadResponse =
        uploadSingleFile("/api/user/cape", "cape", file, fileName, "image/png")

    suspend fun deleteCape(): MessageResponse {
        val response = delete("/api/user/cape")
        if (response.code !in 200..299) throw IOException(parseError(response.body) ?: "Не удалось удалить плащ")
        return json.decodeFromString(response.body)
    }

    suspend fun setSkinModel(model: String): MessageResponse {
        val response = postJson("/api/user/skin-model", json.encodeToString(SkinModelRequest(model)))
        if (response.code !in 200..299) throw IOException(parseError(response.body) ?: "Не удалось сохранить модель")
        return json.decodeFromString(response.body)
    }

    suspend fun saveProfileCustomization(request: ProfileSaveRequest): MessageResponse {
        val response = postJson("/api/user/profile", json.encodeToString(request))
        if (response.code !in 200..299) {
            throw IOException(parseError(response.body) ?: "Не удалось сохранить профиль")
        }
        return json.decodeFromString(response.body)
    }

    suspend fun uploadProfileBg(file: File, fileName: String, mime: String): ProfileBgUploadResponse =
        uploadSingleFile("/api/user/profile-bg", "file", file, fileName, mime)

    suspend fun deleteProfileBg(): MessageResponse {
        val response = delete("/api/user/profile-bg")
        if (response.code !in 200..299) throw IOException(parseError(response.body) ?: "Не удалось удалить фон")
        return json.decodeFromString(response.body)
    }

    suspend fun saveProfileLayout(layout: List<ProfileLayoutItemDto>): MessageResponse {
        val body = json.encodeToString(ProfileLayoutRequest(layout))
        val response = postJson("/api/profile/layout", body)
        if (response.code !in 200..299) {
            throw IOException(parseError(response.body) ?: "Не удалось сохранить раскладку")
        }
        return MessageResponse(message = "Раскладка сохранена")
    }

    suspend fun unlinkDiscord(): MessageResponse {
        val response = postJson("/api/discord/me", json.encodeToString(DiscordActionRequest("unlink")))
        if (response.code !in 200..299) throw IOException(parseError(response.body) ?: "Ошибка отвязки")
        return MessageResponse(message = "Привязка Discord удалена.")
    }

    private suspend inline fun <reified T> uploadSingleFile(
        path: String,
        field: String,
        file: File,
        fileName: String,
        mime: String,
    ): T = withContext(Dispatchers.IO) {
        val multipart = MultipartBody.Builder()
            .setType(MultipartBody.FORM)
            .addFormDataPart(field, fileName, file.asRequestBody(mime.toMediaType()))
            .build()
        val request = Request.Builder()
            .url(url(path))
            .post(multipart)
            .header("Accept", "application/json")
            .header("Origin", baseUrl)
            .header("Referer", baseUrl + "/")
            .build()
        val response = execute(request)
        if (response.code !in 200..299) {
            throw IOException(parseError(response.body) ?: "Ошибка загрузки")
        }
        json.decodeFromString(response.body)
    }

    suspend fun getProfileFriends(nick: String): ProfileFriendsDto =
        getJson("/api/mobile/profile/${encodeSegment(nick)}/friends")

    suspend fun searchUsers(query: String): List<FriendPreviewDto> =
        getJson("/api/users/search?q=${encodeSegment(query)}")

    suspend fun getAlbums(userId: Long): List<AlbumDto> =
        getJson("/api/albums?userId=$userId")

    suspend fun createAlbum(name: String): AlbumCreateResponse {
        val response = postJson("/api/albums", json.encodeToString(NameRequest(name)))
        if (response.code !in 200..299) {
            throw IOException(parseError(response.body) ?: "Не удалось создать альбом")
        }
        return json.decodeFromString(response.body)
    }

    suspend fun renameAlbum(albumId: Long, name: String): MessageResponse {
        val response = patchJson("/api/albums/$albumId", json.encodeToString(NameRequest(name)))
        if (response.code !in 200..299) {
            throw IOException(parseError(response.body) ?: "Не удалось переименовать альбом")
        }
        return json.decodeFromString(response.body)
    }

    suspend fun deleteAlbum(albumId: Long): MessageResponse {
        val response = delete("/api/albums/$albumId")
        if (response.code !in 200..299) {
            throw IOException(parseError(response.body) ?: "Не удалось удалить альбом")
        }
        return json.decodeFromString(response.body)
    }

    suspend fun uploadPhoto(
        file: File,
        fileName: String,
        mime: String,
        seasonId: Long,
        albumId: Long?,
        visibility: String,
        caption: String,
    ): PhotoUploadResponse = withContext(Dispatchers.IO) {
        val multipart = MultipartBody.Builder()
            .setType(MultipartBody.FORM)
            .addFormDataPart("file", fileName, file.asRequestBody(mime.toMediaType()))
            .addFormDataPart("seasonId", seasonId.toString())
            .apply { if (albumId != null) addFormDataPart("albumId", albumId.toString()) }
            .addFormDataPart("visibility", visibility)
            .addFormDataPart("caption", caption)
            .build()
        val request = Request.Builder()
            .url(url("/api/photos"))
            .post(multipart)
            .header("Accept", "application/json")
            .header("Origin", baseUrl)
            .header("Referer", baseUrl + "/")
            .build()
        val response = execute(request)
        if (response.code !in 200..299) {
            val message = runCatching {
                json.decodeFromString<PhotoUploadResponse>(response.body).error
            }.getOrNull()
            throw IOException(message ?: "Не удалось загрузить фото")
        }
        json.decodeFromString(response.body)
    }

    suspend fun getWall(userId: Long): List<WallPostDto> =
        getJson("/api/wall?userId=$userId")

    suspend fun getWallComments(postId: Long): List<WallCommentDto> =
        getJson("/api/wall/$postId/comments")

    suspend fun postWall(text: String, photoIds: List<Long>): WallPostDto {
        val body = json.encodeToString(WallPostRequest(text = text, photoIds = photoIds))
        val response = postJson("/api/wall", body)
        if (response.code !in 200..299) {
            throw IOException(parseError(response.body) ?: "Не удалось опубликовать запись")
        }
        return json.decodeFromString(response.body)
    }

    suspend fun postWallComment(postId: Long, text: String, parentId: Long?): WallCommentDto {
        val body = json.encodeToString(WallCommentRequest(text = text, parentId = parentId))
        val response = postJson("/api/wall/$postId/comments", body)
        if (response.code !in 200..299) {
            throw IOException(parseError(response.body) ?: "Не удалось отправить комментарий")
        }
        return json.decodeFromString(response.body)
    }

    suspend fun toggleWallCommentLike(postId: Long, commentId: Long): CommentLikeResult {
        val response = postJson("/api/wall/$postId/comments/$commentId/like", "{}")
        if (response.code !in 200..299) {
            throw IOException(parseError(response.body) ?: "Не удалось поставить оценку")
        }
        return json.decodeFromString(response.body)
    }

    suspend fun getFriends(): FriendsResponseDto = getJson("/api/friends")

    suspend fun getAudio(user: String): List<AudioTrackDto> =
        getJson("/api/audio?user=${encodeSegment(user)}")

    suspend fun getMyAudio(): List<AudioTrackDto> = getJson("/api/audio")

    suspend fun uploadAudio(
        file: File,
        fileName: String,
        mime: String,
        cover: File,
        coverName: String,
        onProgress: (Float) -> Unit = {},
    ): AudioTrackDto = withContext(Dispatchers.IO) {
        val total = (file.length() + cover.length()).coerceAtLeast(1L)
        var sent = 0L
        fun progressBody(sourceFile: File, type: String): RequestBody =
            object : RequestBody() {
                override fun contentType() = type.toMediaType()
                override fun contentLength() = sourceFile.length()
                override fun writeTo(sink: BufferedSink) {
                    sourceFile.source().use { source ->
                        while (true) {
                            val read = source.read(sink.buffer, 8192L)
                            if (read == -1L) break
                            sink.flush()
                            sent += read
                            onProgress((sent.toFloat() / total).coerceIn(0f, 1f))
                        }
                    }
                }
            }
        val multipart = MultipartBody.Builder()
            .setType(MultipartBody.FORM)
            .addFormDataPart("file", fileName, progressBody(file, mime))
            .addFormDataPart("cover", coverName, progressBody(cover, "image/png"))
            .build()
        val request = Request.Builder()
            .url(url("/api/audio/upload"))
            .post(multipart)
            .header("Accept", "application/json")
            .header("Origin", baseUrl)
            .header("Referer", baseUrl + "/")
            .build()
        val response = execute(request)
        if (response.code !in 200..299) {
            throw IOException(parseError(response.body) ?: "Не удалось загрузить песню")
        }
        json.decodeFromString(response.body)
    }

    suspend fun deleteAudio(trackId: Long): MessageResponse {
        val response = delete("/api/audio/$trackId")
        if (response.code !in 200..299) {
            throw IOException(parseError(response.body) ?: "Не удалось удалить трек")
        }
        return json.decodeFromString(response.body)
    }

    suspend fun requestDisc(trackId: Long): DiscRequestResponse {
        val response = postJson("/api/audio/$trackId/disc", "{}")
        if (response.code !in 200..299) {
            throw IOException(parseError(response.body) ?: "Не удалось создать заявку")
        }
        return json.decodeFromString(response.body)
    }

    suspend fun getDiscStatus(requestId: Long): DiscStatusResponse =
        getJson("/api/audio/request/$requestId")

    suspend fun requestFriend(nickname: String): MessageResponse {
        val body = json.encodeToString(FriendRequestBody(nickname))
        val response = postJson("/api/friends/request", body)
        if (response.code !in 200..299) {
            throw IOException(parseError(response.body) ?: "Не удалось отправить заявку")
        }
        return json.decodeFromString(response.body)
    }

    suspend fun respondFriend(userId: Long, accept: Boolean): MessageResponse {
        val body = json.encodeToString(FriendRespondBody(friendUserId = userId, accept = accept))
        val response = postJson("/api/friends/respond", body)
        if (response.code !in 200..299) {
            throw IOException(parseError(response.body) ?: "Не удалось ответить на заявку")
        }
        return json.decodeFromString(response.body)
    }

    suspend fun deleteFriend(userId: Long): MessageResponse {
        val response = delete("/api/friends/$userId")
        if (response.code !in 200..299) {
            throw IOException(parseError(response.body) ?: "Не удалось удалить из друзей")
        }
        return json.decodeFromString(response.body)
    }

    private fun parseError(body: String): String? =
        runCatching { json.decodeFromString<ApiError>(body).error }.getOrNull()

    suspend fun login(nickname: String, password: String): SessionState {
        val csrf = runCatching { getJson<CsrfResponse>("/api/auth/csrf").csrfToken }
            .getOrElse { throw IOException("Не удалось получить CSRF-токен") }
        if (csrf.isBlank()) throw IOException("Пустой CSRF-токен")

        val response = postForm(
            "/api/auth/callback/credentials",
            listOf(
                "csrfToken" to csrf,
                "nickname" to nickname,
                "password" to password,
                "callbackUrl" to "/",
            ),
        )
        // NextAuth returns 302 on both success and failure; the session is the
        // only reliable signal, so always ask for it afterwards.
        val session = getSession()
        if (!session.isLoggedIn) {
            val location = response.location.orEmpty()
            if (response.code == 429) throw IOException("Слишком много попыток. Подождите.")
            if (location.contains("TooMany") || location.contains("rate")) {
                throw IOException("Слишком много попыток. Подождите.")
            }
            throw IOException("Неверный никнейм или пароль")
        }
        return session
    }

    suspend fun register(nickname: String, password: String): Long {
        val body = json.encodeToString(RegisterRequest(nickname, password))
        val response = postJson("/api/auth/register", body)
        if (response.code !in 200..299) {
            val message = runCatching {
                json.decodeFromString<RegisterResponse>(response.body).error
            }.getOrNull()
            throw IOException(message ?: "Не удалось зарегистрироваться")
        }
        val parsed = runCatching { json.decodeFromString<RegisterResponse>(response.body) }.getOrNull()
        return parsed?.userId ?: 0L
    }

    suspend fun signOut() {
        val csrf = runCatching { getJson<CsrfResponse>("/api/auth/csrf").csrfToken }.getOrNull()
        if (!csrf.isNullOrBlank()) {
            runCatching {
                postForm(
                    "/api/auth/signout",
                    listOf("csrfToken" to csrf, "callbackUrl" to "/"),
                )
            }
        }
        cookieJar.clear()
    }

    data class RawResponse(
        val code: Int,
        val body: String,
        val location: String?,
        val headers: okhttp3.Headers,
    ) {
        val isSuccessful: Boolean get() = code in 200..299
    }
}
