package ru.alopetsiyacraft.app.ui.gallery

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import ru.alopetsiyacraft.app.AlopetsiyaApp
import ru.alopetsiyacraft.app.core.net.GalleryPhoto
import ru.alopetsiyacraft.app.core.net.MobileGalleryItemDto
import ru.alopetsiyacraft.app.core.net.PhotoDto
import ru.alopetsiyacraft.app.core.net.SeasonDto
import java.time.Instant

class GalleryViewModel(application: Application) : AndroidViewModel(application) {
    private val api = (application as AlopetsiyaApp).container.api
    private var generation = 0

    var seasons by mutableStateOf<List<SeasonDto>>(emptyList())
        private set
    var photos by mutableStateOf<List<GalleryPhoto>>(emptyList())
        private set
    var filterId by mutableStateOf<Long?>(null)
        private set
    var loading by mutableStateOf(true)
        private set
    var loadingMore by mutableStateOf(false)
        private set
    var hasMore by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set
    var isLoggedIn by mutableStateOf(false)
        private set

    private var started = false

    /** First call configures auth before the first request; later auth changes reload. */
    fun start(loggedIn: Boolean) {
        if (!started) {
            started = true
            isLoggedIn = loggedIn
            loadFirst()
        } else if (isLoggedIn != loggedIn) {
            isLoggedIn = loggedIn
            loadFirst()
        }
    }

    fun selectFilter(id: Long?) {
        if (filterId == id) return
        filterId = id
        photos = emptyList()
        loadFirst()
    }

    fun retry() {
        loadFirst()
    }

    fun loadFirst() {
        val gen = ++generation
        loading = true
        loadingMore = false
        error = null
        viewModelScope.launch {
            if (seasons.isEmpty()) {
                seasons = runCatching { api.getSeasons() }.getOrDefault(emptyList())
            }
            try {
                val list = if (filterId == null) {
                    // Guests get the public-only mobile feed; logged-in users see the
                    // same feed as the website, including registered-only photos.
                    if (isLoggedIn) {
                        api.getPhotos(limit = PAGE_SIZE, offset = 0)
                            .map { it.toGalleryPhoto(seasons) }
                    } else {
                        api.getMobileGallery(PAGE_SIZE).map { it.toGalleryPhoto(seasons) }
                    }
                } else {
                    api.getPhotos(limit = PAGE_SIZE, offset = 0, seasonId = filterId)
                        .map { it.toGalleryPhoto(seasons) }
                }
                if (gen != generation) return@launch
                photos = list
                hasMore = list.size == PAGE_SIZE
                error = null
            } catch (e: Exception) {
                if (gen != generation) return@launch
                photos = emptyList()
                hasMore = false
                error = e.message ?: "Не удалось загрузить фото"
            } finally {
                if (gen == generation) loading = false
            }
        }
    }

    fun loadMore() {
        if (loading || loadingMore || !hasMore) return
        val gen = generation
        loadingMore = true
        viewModelScope.launch {
            try {
                val page = api.getPhotos(limit = PAGE_SIZE, offset = photos.size, seasonId = filterId)
                    .map { it.toGalleryPhoto(seasons) }
                if (gen != generation) return@launch
                val seen = photos.map { it.id }.toSet()
                photos = photos + page.filter { it.id !in seen }
                hasMore = page.size == PAGE_SIZE
            } catch (_: Exception) {
                if (gen == generation) hasMore = false
            } finally {
                if (gen == generation) loadingMore = false
            }
        }
    }

    private fun MobileGalleryItemDto.toGalleryPhoto(seasons: List<SeasonDto>): GalleryPhoto {
        val created = runCatching { Instant.parse(createdAt).toEpochMilli() }.getOrDefault(0L)
        return GalleryPhoto(
            id = id,
            url = url,
            thumbUrl = thumbUrl ?: url,
            caption = caption,
            authorNickname = nickname,
            skinUrl = skinUrl,
            seasonId = seasonId,
            seasonNumber = seasons.firstOrNull { it.id == seasonId }?.number,
            createdAt = created,
            commentCount = 0,
        )
    }

    private fun PhotoDto.toGalleryPhoto(@Suppress("UNUSED_PARAMETER") seasons: List<SeasonDto>) = GalleryPhoto(
        id = id,
        url = url,
        thumbUrl = thumbUrl.ifBlank { url },
        caption = caption,
        authorNickname = authorNickname,
        skinUrl = null,
        seasonId = seasonId,
        seasonNumber = seasonNumber,
        createdAt = createdAt,
        commentCount = commentCount,
    )

    companion object {
        const val PAGE_SIZE = 24
    }
}
