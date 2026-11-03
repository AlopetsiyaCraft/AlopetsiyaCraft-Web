package ru.alopetsiyacraft.app.ui.settings

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import ru.alopetsiyacraft.app.AlopetsiyaApp
import ru.alopetsiyacraft.app.core.net.AchievementDto
import java.time.Instant

data class SettingsData(
    val nickname: String,
    val credits: Int,
    val skinUrl: String?,
    val capeUrl: String?,
    val skinModel: String,
    val nickColor: String,
    val profileBg: String,
    val profileBgImage: String,
    val profileFrame: String,
    val socials: Map<String, String>,
    val featured: List<Long>,
    val achievements: List<AchievementDto>,
    val unlockedFrames: Set<String>,
    val bgUnlocked: Boolean,
    val discordId: String?,
    val oauthConfigured: Boolean,
)

class SettingsViewModel(application: Application) : AndroidViewModel(application) {
    private val api = (application as AlopetsiyaApp).container.api

    var data by mutableStateOf<SettingsData?>(null)
        private set
    var loading by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set

    fun load(nick: String) {
        if (nick.isBlank()) return
        loading = true
        error = null
        viewModelScope.launch {
            runCatching {
                val me = api.getMe()
                // Featured IDs are the only field not present in /api/mobile/me;
                // they still come from the mobile profile API.
                val featured = runCatching { api.getMobileProfile(nick).featuredAchievements }
                    .getOrDefault(emptyList())
                val socials = me.socials.mapNotNull { (key, value) ->
                    (value as? JsonPrimitive)?.contentOrNull
                        ?.takeIf { it.isNotBlank() }
                        ?.let { key to it }
                }.toMap()
                val achievements = me.achievements.map {
                    AchievementDto(
                        id = it.id,
                        nickname = me.nickname,
                        title = it.title,
                        description = it.description,
                        frame = it.frame,
                        icon = it.icon,
                        createdAt = runCatching { Instant.parse(it.createdAt).toEpochMilli() }.getOrDefault(0L),
                    )
                }
                SettingsData(
                    nickname = me.nickname,
                    credits = me.nameChangeCredits,
                    skinUrl = me.skinUrl,
                    capeUrl = me.capeUrl,
                    skinModel = me.skinModel,
                    nickColor = me.nickColor.orEmpty(),
                    profileBg = me.profileBg.orEmpty().ifBlank { "default" },
                    profileBgImage = me.profileBgUrl.orEmpty(),
                    profileFrame = me.profileFrame.orEmpty(),
                    socials = socials,
                    featured = featured.map { it.id },
                    achievements = achievements,
                    unlockedFrames = me.unlockedFrames.toSet(),
                    bgUnlocked = me.profileBgUnlocked,
                    discordId = me.discordId,
                    oauthConfigured = me.discordOauthConfigured,
                )
            }.onSuccess {
                data = it
                loading = false
            }.onFailure {
                error = it.message ?: "Не удалось загрузить настройки"
                loading = false
            }
        }
    }
}
