package ru.alopetsiyacraft.app.ui.seasons

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import ru.alopetsiyacraft.app.AlopetsiyaApp
import ru.alopetsiyacraft.app.core.net.ChatMessageDto
import ru.alopetsiyacraft.app.core.net.GalleryPhoto
import ru.alopetsiyacraft.app.core.net.SeasonDetailDto
import ru.alopetsiyacraft.app.core.net.SeasonDto

class SeasonsViewModel(application: Application) : AndroidViewModel(application) {
    private val api = (application as AlopetsiyaApp).container.api

    var seasons by mutableStateOf<List<SeasonDto>>(emptyList())
        private set
    var loadingList by mutableStateOf(false)
        private set
    var listError by mutableStateOf<String?>(null)
        private set

    var detail by mutableStateOf<SeasonDetailDto?>(null)
        private set
    var loadingDetail by mutableStateOf(false)
        private set
    var detailError by mutableStateOf<String?>(null)
        private set

    var photos by mutableStateOf<List<GalleryPhoto>>(emptyList())
        private set
    var photosLoading by mutableStateOf(false)
        private set
    var photosError by mutableStateOf<String?>(null)
        private set

    var chat by mutableStateOf<List<ChatMessageDto>>(emptyList())
        private set
    var chatLoading by mutableStateOf(false)
        private set
    var chatError by mutableStateOf<String?>(null)
        private set

    private var loadedPhotosSeason: Long? = null
    private var loadedChatSeason: Long? = null

    fun loadList() {
        if (loadingList) return
        loadingList = true
        listError = null
        viewModelScope.launch {
            runCatching { api.getSeasons() }
                .onSuccess { seasons = it }
                .onFailure { listError = it.message ?: "Не удалось загрузить сезоны" }
            loadingList = false
        }
    }

    fun loadDetail(number: Int) {
        if (loadingDetail) return
        loadingDetail = true
        detailError = null
        detail = null
        photos = emptyList()
        chat = emptyList()
        loadedPhotosSeason = null
        loadedChatSeason = null
        viewModelScope.launch {
            runCatching { api.getSeason(number) }
                .onSuccess { detail = it }
                .onFailure { detailError = it.message ?: "Не удалось загрузить сезон" }
            loadingDetail = false
        }
    }

    fun loadPhotos(seasonId: Long) {
        if (photosLoading || loadedPhotosSeason == seasonId) return
        photosLoading = true
        photosError = null
        viewModelScope.launch {
            runCatching {
                api.getPhotos(limit = 24, seasonId = seasonId).map { photo ->
                    GalleryPhoto(
                        id = photo.id,
                        url = photo.url,
                        thumbUrl = photo.thumbUrl.ifBlank { photo.url },
                        caption = photo.caption,
                        authorNickname = photo.authorNickname,
                        skinUrl = null,
                        seasonId = photo.seasonId,
                        seasonNumber = photo.seasonNumber,
                        createdAt = photo.createdAt,
                        commentCount = photo.commentCount,
                    )
                }
            }.onSuccess {
                photos = it
                loadedPhotosSeason = seasonId
            }.onFailure {
                photosError = it.message ?: "Не удалось загрузить фото"
            }
            photosLoading = false
        }
    }

    fun loadChat(seasonId: Long) {
        if (chatLoading || loadedChatSeason == seasonId) return
        chatLoading = true
        chatError = null
        viewModelScope.launch {
            runCatching { api.getChat(limit = 100, seasonId = seasonId) }
                .onSuccess {
                    chat = it
                    loadedChatSeason = seasonId
                }
                .onFailure { chatError = it.message ?: "Не удалось загрузить чат" }
            chatLoading = false
        }
    }
}
