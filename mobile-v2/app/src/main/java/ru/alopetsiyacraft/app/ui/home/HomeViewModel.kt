package ru.alopetsiyacraft.app.ui.home

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.retryWhen
import kotlinx.coroutines.launch
import ru.alopetsiyacraft.app.AlopetsiyaApp
import ru.alopetsiyacraft.app.core.net.AchievementDto
import ru.alopetsiyacraft.app.core.net.ChatMessageDto
import ru.alopetsiyacraft.app.core.net.MobileSummary
import ru.alopetsiyacraft.app.core.net.PlayerDto
import ru.alopetsiyacraft.app.core.net.SeasonDto

data class SectionState<T>(
    val data: T? = null,
    val loading: Boolean = true,
    val error: String? = null,
)

class HomeViewModel(application: Application) : AndroidViewModel(application) {
    private val api = (application as AlopetsiyaApp).container.api

    var summary by mutableStateOf(SectionState<MobileSummary>())
        private set
    var players by mutableStateOf(SectionState<List<PlayerDto>>())
        private set
    var seasons by mutableStateOf(SectionState<List<SeasonDto>>())
        private set
    var achievements by mutableStateOf(SectionState<List<AchievementDto>>())
        private set
    var chat by mutableStateOf(SectionState<List<ChatMessageDto>>())
        private set
    var refreshing by mutableStateOf(false)
        private set

    init {
        load()
        startChatLive()
    }

    private fun mergeChat(incoming: List<ChatMessageDto>) {
        if (incoming.isEmpty()) return
        val merged = LinkedHashMap<Long, ChatMessageDto>()
        chat.data.orEmpty().forEach { merged[it.id] = it }
        incoming.forEach { merged[it.id] = it }
        chat = SectionState(
            data = merged.values.sortedBy { it.id },
            loading = false,
            error = null,
        )
    }

    private fun startChatLive() {
        viewModelScope.launch {
            api.chatStream()
                .retryWhen { _, _ ->
                    delay(3_000)
                    true
                }
                .collect { mergeChat(listOf(it)) }
        }
        // Polling fallback: covers proxies that buffer SSE and stream gaps.
        viewModelScope.launch {
            while (true) {
                delay(15_000)
                runCatching { api.getChat(limit = 50) }
                    .onSuccess { mergeChat(it) }
            }
        }
    }

    /**
     * Resolve the public map URL through the season detail endpoint and swap
     * a loopback host for the configured site host. The caller opens it in an
     * external browser; no embedded WebView.
     */
    suspend fun resolveMapUrl(): String? {
        val number = seasons.data?.firstOrNull { it.isActive }?.number
            ?: seasons.data?.maxByOrNull { it.number }?.number
            ?: summary.data?.season
            ?: return null
        val detail = runCatching { api.getSeason(number) }.getOrNull()
        return api.rewriteHost(detail?.mapUrl)
    }

    suspend fun sendChat(message: String): Boolean {
        if (message.isBlank()) return false
        return runCatching {
            api.sendChat(message.trim())
            mergeChat(api.getChat(limit = 50))
            true
        }.getOrDefault(false)
    }

    fun load() {
        if (refreshing) return
        refreshing = true
        summary = summary.copy(loading = true, error = null)
        players = players.copy(loading = true, error = null)
        seasons = seasons.copy(loading = true, error = null)
        achievements = achievements.copy(loading = true, error = null)
        chat = chat.copy(loading = true, error = null)

        viewModelScope.launch {
            val jobs = listOf(
                launch {
                    summary = try {
                        SectionState(data = api.getMobileSummary(), loading = false)
                    } catch (e: Exception) {
                        SectionState(loading = false, error = e.message ?: "Ошибка загрузки")
                    }
                },
                launch {
                    players = try {
                        SectionState(data = api.getPlayers(), loading = false)
                    } catch (e: Exception) {
                        SectionState(loading = false, error = e.message ?: "Ошибка загрузки")
                    }
                },
                launch {
                    seasons = try {
                        SectionState(data = api.getSeasons(), loading = false)
                    } catch (e: Exception) {
                        SectionState(loading = false, error = e.message ?: "Ошибка загрузки")
                    }
                },
                launch {
                    achievements = try {
                        SectionState(data = api.getAchievements(), loading = false)
                    } catch (e: Exception) {
                        SectionState(loading = false, error = e.message ?: "Ошибка загрузки")
                    }
                },
                launch {
                    try {
                        mergeChat(api.getChat(limit = 50))
                    } catch (e: Exception) {
                        if (chat.data.isNullOrEmpty()) {
                            chat = SectionState(loading = false, error = e.message ?: "Ошибка загрузки")
                        }
                    }
                },
            )
            jobs.forEach { it.join() }
            refreshing = false
        }
    }
}
