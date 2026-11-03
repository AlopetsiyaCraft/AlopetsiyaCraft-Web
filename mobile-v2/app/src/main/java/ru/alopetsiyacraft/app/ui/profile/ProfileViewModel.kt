package ru.alopetsiyacraft.app.ui.profile

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import ru.alopetsiyacraft.app.AlopetsiyaApp
import ru.alopetsiyacraft.app.core.net.ApiException
import ru.alopetsiyacraft.app.core.net.AchievementDto
import ru.alopetsiyacraft.app.core.net.AudioTrackDto
import ru.alopetsiyacraft.app.core.net.FriendUserDto
import ru.alopetsiyacraft.app.core.net.MobileProfileDto
import ru.alopetsiyacraft.app.core.net.MobileStatCategoryDto
import ru.alopetsiyacraft.app.core.net.MobileStatsDto
import ru.alopetsiyacraft.app.core.net.PhotoDto
import ru.alopetsiyacraft.app.core.net.SeasonDto
import ru.alopetsiyacraft.app.core.net.WallCommentDto
import ru.alopetsiyacraft.app.core.net.WallPostDto
import java.time.Instant

enum class ProfilePhase { LOADING, READY, GUEST, NOT_FOUND, ERROR }

data class RankRow(
    val category: String,
    val label: String,
    val value: Long,
    val rank: Int,
    val format: String,
)

data class WallCommentsState(
    val loading: Boolean = false,
    val loaded: Boolean = false,
    val error: String? = null,
    val items: List<WallCommentDto> = emptyList(),
)

class ProfileViewModel(application: Application) : AndroidViewModel(application) {
    private val api = (application as AlopetsiyaApp).container.api
    private var loadJob: Job? = null
    private var wallJob: Job? = null
    private var generation = 0

    var phase by mutableStateOf(ProfilePhase.LOADING)
        private set
    var profile by mutableStateOf<MobileProfileDto?>(null)
        private set
    var loadError by mutableStateOf<String?>(null)
        private set

    var stats by mutableStateOf<MobileStatsDto?>(null)
        private set
    var achievements by mutableStateOf<List<AchievementDto>>(emptyList())
        private set
    var audioTracks by mutableStateOf<List<AudioTrackDto>>(emptyList())
        private set
    var photoPreview by mutableStateOf<List<PhotoDto>>(emptyList())
        private set
    var ownPhotos by mutableStateOf<List<PhotoDto>>(emptyList())
        private set
    var seasons by mutableStateOf<List<SeasonDto>>(emptyList())
        private set
    var friends by mutableStateOf<List<FriendUserDto>>(emptyList())
        private set

    var wallPosts by mutableStateOf<List<WallPostDto>>(emptyList())
        private set
    var wallLoading by mutableStateOf(false)
        private set
    var wallError by mutableStateOf<String?>(null)
        private set
    var expandedPosts by mutableStateOf<Set<Long>>(emptySet())
        private set
    val comments = mutableStateMapOf<Long, WallCommentsState>()

    var wallPublishing by mutableStateOf(false)
        private set
    var wallPublishError by mutableStateOf<String?>(null)
        private set
    var friendActionBusy by mutableStateOf(false)
        private set
    var friendActionError by mutableStateOf<String?>(null)
        private set

    private var currentNick: String? = null

    val activeSeason: SeasonDto? get() = seasons.firstOrNull { it.isActive }
    val overviewAchievements: List<AchievementDto>
        get() = achievements.take(6)

    /**
     * The site Wall showcase uses raw DB achievement titles (English for the
     * demo), while the Overview localizes them. Keep the target order from
     * featuredAchievements and map its first 3 without the localization pass.
     */
    val showcaseAchievements: List<AchievementDto>
        get() {
            val loaded = profile ?: return emptyList()
            val featured = loaded.featuredAchievements
            if (featured.isEmpty()) return achievements.take(3)
            return featured.take(3).map { item ->
                AchievementDto(
                    id = item.id,
                    nickname = loaded.nickname,
                    title = item.title,
                    description = item.description,
                    frame = item.frame,
                    icon = item.icon,
                    createdAt = parseIsoMillis(item.createdAt),
                    skinUrl = loaded.skinUrl,
                )
            }
        }

    private val targetStatsRow get() = stats?.rows?.firstOrNull {
        it.nickname.equals(profile?.nickname, ignoreCase = true)
    }

    val statValues: Map<String, Long> get() = targetStatsRow?.values.orEmpty()
    val hasStats: Boolean get() = targetStatsRow?.values?.values?.any { it > 0 } == true

    val maxByCategory: Map<String, Long>
        get() {
            val rows = stats?.rows.orEmpty()
            val result = mutableMapOf<String, Long>()
            for (category in stats?.categories.orEmpty()) {
                result[category.key] = rows.maxOfOrNull { it.values[category.key] ?: 0 } ?: 0
            }
            return result
        }

    val statCategories: List<MobileStatCategoryDto>
        get() = stats?.categories.orEmpty()

    val topRanks: List<RankRow>
        get() {
            val categories = statCategories
            return profile?.topRanks.orEmpty().map { row ->
                RankRow(
                    category = row.category,
                    label = statLabel(row.category, categories),
                    value = row.value,
                    rank = row.rank,
                    format = statFormat(row.category, categories),
                )
            }
        }

    val statsUpdatedAtLabel: String?
        get() = formatStatsUpdatedAt(profile?.statsUpdatedAt)

    fun open(nick: String, force: Boolean = false) {
        if (!force && nick == currentNick && phase == ProfilePhase.READY) return
        currentNick = nick
        loadJob?.cancel()
        wallJob?.cancel()
        val gen = ++generation
        phase = ProfilePhase.LOADING
        loadError = null
        profile = null
        stats = null
        achievements = emptyList()
        audioTracks = emptyList()
        photoPreview = emptyList()
        ownPhotos = emptyList()
        friends = emptyList()
        wallPosts = emptyList()
        wallLoading = false
        wallError = null
        expandedPosts = emptySet()
        comments.clear()
        wallPublishError = null
        friendActionError = null

        loadJob = viewModelScope.launch {
            try {
                val loaded = api.getMobileProfile(nick)
                if (gen != generation) return@launch
                profile = loaded
                phase = ProfilePhase.READY
                loadExtras(loaded, gen)
                loadWall(loaded, gen)
            } catch (e: ApiException) {
                if (gen != generation) return@launch
                phase = when (e.status) {
                    401 -> ProfilePhase.GUEST
                    404 -> ProfilePhase.NOT_FOUND
                    else -> {
                        loadError = "Не удалось загрузить профиль (${e.status})"
                        ProfilePhase.ERROR
                    }
                }
            } catch (e: Exception) {
                if (gen != generation) return@launch
                loadError = e.message ?: "Не удалось загрузить профиль"
                phase = ProfilePhase.ERROR
            }
        }
    }

    fun retry() {
        currentNick?.let { open(it, force = true) }
    }

    private fun loadExtras(loaded: MobileProfileDto, gen: Int) {
        if (gen == generation) {
            friends = loaded.friendsPreview.map { friend ->
                FriendUserDto(
                    id = friend.id,
                    nickname = friend.nickname,
                    skinUrl = friend.skinUrl,
                    since = parseIsoMillis(friend.since),
                )
            }
            photoPreview = loaded.photosPreview.map { photo ->
                PhotoDto(
                    id = photo.id,
                    caption = photo.caption,
                    createdAt = parseIsoMillis(photo.createdAt),
                    url = photo.url,
                    thumbUrl = photo.thumbUrl,
                    postUrl = photo.url,
                    authorNickname = loaded.nickname,
                )
            }
            audioTracks = loaded.audioPreview.map { track ->
                AudioTrackDto(
                    id = track.id,
                    title = track.title,
                    artist = track.artist,
                    createdAt = parseIsoMillis(track.createdAt),
                    url = track.url,
                    coverUrl = track.coverUrl,
                    coverThumbUrl = track.coverThumbUrl,
                )
            }
        }

        viewModelScope.launch {
            coroutineScope {
                val statsJob = async { runCatching { api.getMobileStats() } }
                // The profile payload carries raw DB achievements. The latest
                // endpoint is used only as a Russian-localization lookup by id,
                // matching the site Overview's localizeAdvancement call.
                val achievementsJob = async { runCatching { api.getAchievements(100) } }
                val seasonsJob = async {
                    if (seasons.isEmpty()) runCatching { api.getSeasons() } else null
                }
                val ownPhotosJob = async {
                    if (loaded.isOwn) {
                        runCatching { api.getPhotos(limit = 200, userId = loaded.id) }
                    } else null
                }

                statsJob.await().onSuccess { if (gen == generation) stats = it }
                val latest = achievementsJob.await().getOrDefault(emptyList())
                if (gen == generation) {
                    achievements = resolveFeaturedAchievements(loaded, latest)
                }
                seasonsJob?.await()?.onSuccess { if (gen == generation) seasons = it }
                ownPhotosJob?.await()?.onSuccess { if (gen == generation) ownPhotos = it }
            }
        }
    }

    private fun resolveFeaturedAchievements(
        loaded: MobileProfileDto,
        latest: List<AchievementDto>,
    ): List<AchievementDto> {
        val localizedById = latest.associateBy { it.id }
        val featured = loaded.featuredAchievements
        if (featured.isNotEmpty()) {
            return featured.map { item ->
                val localized = localizedById[item.id]
                AchievementDto(
                    id = item.id,
                    nickname = loaded.nickname,
                    advancementId = localized?.advancementId,
                    title = localized?.title ?: item.title,
                    description = localized?.description ?: item.description,
                    frame = item.frame,
                    icon = item.icon,
                    createdAt = parseIsoMillis(item.createdAt),
                    skinUrl = loaded.skinUrl,
                )
            }
        }
        // Older servers: fall back to the latest feed filtered to this player.
        return latest
            .filter { a -> a.nickname.equals(loaded.nickname, ignoreCase = true) }
            .sortedByDescending { a -> a.createdAt }
            .take(6)
    }

    private fun parseIsoMillis(value: String?): Long =
        runCatching { Instant.parse(value).toEpochMilli() }.getOrDefault(0L)

    private fun loadWall(loaded: MobileProfileDto, gen: Int) {
        wallLoading = true
        wallError = null
        wallJob = viewModelScope.launch {
            try {
                val posts = api.getWall(loaded.id)
                if (gen == generation) wallPosts = posts
            } catch (e: Exception) {
                if (gen == generation) wallError = e.message ?: "Не удалось загрузить стену"
            } finally {
                if (gen == generation) wallLoading = false
            }
        }
    }

    fun retryWall() {
        val loaded = profile ?: return
        loadWall(loaded, generation)
    }

    fun togglePostExpanded(postId: Long) {
        expandedPosts = if (postId in expandedPosts) {
            expandedPosts - postId
        } else {
            expandedPosts + postId
        }
        if (postId in expandedPosts) loadComments(postId)
    }

    fun loadComments(postId: Long, force: Boolean = false) {
        val current = comments[postId]
        if (!force && (current?.loading == true || current?.loaded == true)) return
        comments[postId] = WallCommentsState(loading = true)
        viewModelScope.launch {
            runCatching { api.getWallComments(postId) }
                .onSuccess { comments[postId] = WallCommentsState(loaded = true, items = it) }
                .onFailure {
                    comments[postId] = WallCommentsState(
                        loaded = false,
                        error = it.message ?: "Не удалось загрузить комментарии",
                    )
                }
        }
    }

    fun publishWall(text: String, photoIds: List<Long>, onSuccess: () -> Unit) {
        if (wallPublishing) return
        if (text.isBlank() && photoIds.isEmpty()) {
            wallPublishError = "Напишите текст или прикрепите фото"
            return
        }
        wallPublishing = true
        wallPublishError = null
        viewModelScope.launch {
            runCatching { api.postWall(text.trim(), photoIds) }
                .onSuccess { post ->
                    wallPosts = listOf(post) + wallPosts
                    onSuccess()
                }
                .onFailure { wallPublishError = it.message ?: "Не удалось опубликовать" }
            wallPublishing = false
        }
    }

    fun addWallComment(
        postId: Long,
        text: String,
        parentId: Long?,
        onResult: (Boolean) -> Unit,
    ) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch {
            runCatching { api.postWallComment(postId, trimmed, parentId) }
                .onSuccess { item ->
                    val current = comments[postId] ?: WallCommentsState(loaded = true)
                    comments[postId] = current.copy(loaded = true, items = current.items + item)
                    wallPosts = wallPosts.map {
                        if (it.id == postId) it.copy(commentCount = it.commentCount + 1) else it
                    }
                    onResult(true)
                }
                .onFailure { onResult(false) }
        }
    }

    fun toggleCommentLike(postId: Long, commentId: Long) {
        viewModelScope.launch {
            runCatching { api.toggleWallCommentLike(postId, commentId) }
                .onSuccess { result ->
                    val current = comments[postId] ?: return@onSuccess
                    comments[postId] = current.copy(
                        items = current.items.map { comment ->
                            if (comment.id == commentId) {
                                comment.copy(
                                    likedByMe = result.likedByMe,
                                    likeCount = result.likeCount,
                                    likers = result.likers,
                                )
                            } else comment
                        },
                    )
                }
        }
    }

    fun requestFriend() {
        val loaded = profile ?: return
        if (friendActionBusy) return
        friendActionBusy = true
        friendActionError = null
        viewModelScope.launch {
            runCatching { api.requestFriend(loaded.nickname) }
                .onSuccess { result ->
                    profile = loaded.copy(
                        isOutgoingRequest = result.status != "accepted",
                        isFriend = result.status == "accepted",
                        isIncomingRequest = false,
                        counts = loaded.counts.copy(
                            friends = if (result.status == "accepted") loaded.counts.friends + 1 else loaded.counts.friends,
                        ),
                    )
                }
                .onFailure { friendActionError = it.message ?: "Не удалось отправить заявку" }
            friendActionBusy = false
        }
    }

    fun acceptFriendRequest() {
        val loaded = profile ?: return
        if (friendActionBusy) return
        friendActionBusy = true
        friendActionError = null
        viewModelScope.launch {
            runCatching { api.respondFriend(loaded.id, true) }
                .onSuccess {
                    profile = loaded.copy(
                        isFriend = true,
                        isIncomingRequest = false,
                        isOutgoingRequest = false,
                        counts = loaded.counts.copy(friends = loaded.counts.friends + 1),
                    )
                }
                .onFailure { friendActionError = it.message ?: "Не удалось принять заявку" }
            friendActionBusy = false
        }
    }

    fun removeFriend() {
        val loaded = profile ?: return
        if (friendActionBusy) return
        friendActionBusy = true
        friendActionError = null
        viewModelScope.launch {
            runCatching { api.deleteFriend(loaded.id) }
                .onSuccess {
                    profile = loaded.copy(
                        isFriend = false,
                        isIncomingRequest = false,
                        isOutgoingRequest = false,
                        counts = loaded.counts.copy(
                            friends = (loaded.counts.friends - 1).coerceAtLeast(0),
                        ),
                    )
                }
                .onFailure { friendActionError = it.message ?: "Не удалось удалить из друзей" }
            friendActionBusy = false
        }
    }

    fun clearFriendError() {
        friendActionError = null
    }

    fun clearPublishError() {
        wallPublishError = null
    }

    /** Keeps the Overview/Wall friend previews in sync after Friends-tab actions. */
    fun syncFriends(accepted: List<FriendUserDto>) {
        val current = profile ?: return
        friends = accepted
        profile = current.copy(counts = current.counts.copy(friends = accepted.size))
    }

    fun reset() {
        loadJob?.cancel()
        wallJob?.cancel()
        generation++
        currentNick = null
        profile = null
        phase = ProfilePhase.LOADING
        wallPosts = emptyList()
        comments.clear()
    }
}
