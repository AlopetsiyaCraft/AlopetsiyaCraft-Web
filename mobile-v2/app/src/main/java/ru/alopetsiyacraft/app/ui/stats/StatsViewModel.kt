package ru.alopetsiyacraft.app.ui.stats

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import ru.alopetsiyacraft.app.AlopetsiyaApp
import ru.alopetsiyacraft.app.core.net.AchievementDto
import ru.alopetsiyacraft.app.core.net.MobileStatsDto

class StatsViewModel(application: Application) : AndroidViewModel(application) {
    private val api = (application as AlopetsiyaApp).container.api
    private var loadJob: Job? = null

    var stats by mutableStateOf<MobileStatsDto?>(null)
        private set
    var achievements by mutableStateOf<List<AchievementDto>>(emptyList())
        private set
    var loading by mutableStateOf(true)
        private set
    var error by mutableStateOf<String?>(null)
        private set
    var sort by mutableStateOf("play_time")
        private set

    init {
        load("play_time")
    }

    fun load(sortKey: String) {
        loadJob?.cancel()
        sort = sortKey
        loading = true
        error = null
        loadJob = viewModelScope.launch {
            runCatching {
                val statsJob = async { api.getMobileStats(sortKey) }
                val achievementsJob = async {
                    if (achievements.isEmpty()) api.getAchievements(8) else achievements
                }
                statsJob.await() to achievementsJob.await()
            }.onSuccess { (data, achievementsData) ->
                stats = data
                achievements = achievementsData.take(8)
                loading = false
            }.onFailure {
                error = it.message ?: "Не удалось загрузить статистику"
                loading = false
            }
        }
    }
}
