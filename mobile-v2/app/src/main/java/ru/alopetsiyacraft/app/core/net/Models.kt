package ru.alopetsiyacraft.app.core.net

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

@Serializable
data class SessionUser(
    val name: String = "",
    val email: String? = null,
    val image: String? = null,
    val id: String? = null,
)

@Serializable
data class SessionResponse(
    val user: SessionUser? = null,
    val expires: String? = null,
)

@Serializable
data class SessionState(
    val user: SessionUser? = null,
) {
    val isLoggedIn: Boolean get() = user?.name?.isNotBlank() == true
}

@Serializable
data class CsrfResponse(val csrfToken: String = "")

@Serializable
data class ApiError(val error: String? = null)

@Serializable
data class MobileSummary(
    val season: Int? = null,
    val online: Int = 0,
    val totalPlayers: Int = 0,
    val totalAchievements: Int = 0,
    val serverAddress: String = "192.168.0.187:25565",
    val players: List<SummaryPlayer> = emptyList(),
    val achievements: List<SummaryAchievement> = emptyList(),
)

@Serializable
data class SummaryPlayer(
    val nickname: String = "",
    val skinUrl: String? = null,
    val online: Boolean = false,
    val playTime: Long = 0,
    val blocksMined: Long = 0,
    val deaths: Long = 0,
)

@Serializable
data class SummaryAchievement(
    val id: Long = 0,
    val nickname: String = "",
    val title: String = "",
    val description: String? = null,
    val icon: String? = null,
    val skinUrl: String? = null,
    val createdAt: String = "",
)

@Serializable
data class PlayerDto(
    val id: Long = 0,
    val nickname: String = "",
    val skinUrl: String? = null,
    val lastActiveAt: String? = null,
    val status: String = "offline",
)

@Serializable
data class SeasonDto(
    val id: Long = 0,
    val number: Int = 0,
    val name: String = "",
    val description: String? = null,
    @SerialName("isActive") val isActive: Boolean = false,
    val modpackUrl: String? = null,
    val createdAt: String = "",
)

@Serializable
data class SeasonDetailDto(
    val id: Long = 0,
    val number: Int = 0,
    val name: String = "",
    val description: String? = null,
    val isActive: Boolean = false,
    val modpackUrl: String? = null,
    val createdAt: String = "",
    val mapUrl: String? = null,
    val results: SeasonResultsDto = SeasonResultsDto(),
    val counts: SeasonCountsDto = SeasonCountsDto(),
    val resources: SeasonResourcesDto = SeasonResourcesDto(),
)

@Serializable
data class SeasonResultsDto(
    val events: List<SeasonEventDto> = emptyList(),
    val rewards: List<SeasonRewardDto> = emptyList(),
    val winners: List<SeasonWinnerDto> = emptyList(),
    val totalRewardBld: Long = 0,
    val totalRewardChips: Long = 0,
)

@Serializable
data class SeasonEventDto(
    val id: Long = 0,
    val title: String = "",
    val description: String? = null,
    val startsAt: String = "",
    val endsAt: String? = null,
    val icon: String? = null,
)

@Serializable
data class SeasonRewardDto(
    val id: Long = 0,
    val place: Int? = null,
    val title: String = "",
    val description: String? = null,
    val rewardBld: Long = 0,
    val rewardChips: Long = 0,
)

@Serializable
data class SeasonWinnerDto(
    val id: Long = 0,
    val place: Int = 0,
    val nickname: String = "",
    val note: String? = null,
    val rewardBld: Long = 0,
    val rewardChips: Long = 0,
)

@Serializable
data class SeasonCountsDto(
    val photos: Int = 0,
    val chatMessages: Int = 0,
)

@Serializable
data class SeasonResourcesDto(
    val photos: String = "",
    val chat: String = "",
)

@Serializable
data class ChatMessageDto(
    val id: Long = 0,
    val nickname: String = "",
    val message: String = "",
    val source: String? = null,
    val createdAt: String = "",
    val skinUrl: String? = null,
    val nickColor: String? = null,
    val frame: String? = null,
    val replyToId: Long? = null,
)

@Serializable
data class AchievementDto(
    val id: Long = 0,
    val nickname: String = "",
    val advancementId: String? = null,
    val title: String = "",
    val description: String? = null,
    val frame: String = "task",
    val icon: String? = null,
    val createdAt: Long = 0,
    val skinUrl: String? = null,
)

@Serializable
data class MeDto(
    val nickname: String = "",
    val skinUrl: String? = null,
    val bld: Long = 0,
    val chips: Long = 0,
    val role: String = "user",
    val createdAt: String? = null,
    val nickColor: String? = null,
    val profileBg: String? = null,
    val profileBgUrl: String? = null,
    val profileFrame: String? = null,
    val socials: Map<String, JsonElement> = emptyMap(),
    val profileLayout: List<ProfileLayoutItemDto> = emptyList(),
    val counts: CountsDto = CountsDto(),
    val online: Boolean = false,
    val unreadNotifications: Int = 0,
    val skinModel: String = "wide",
    val capeUrl: String? = null,
    val nameChangeCredits: Int = 0,
    val profileBgUnlocked: Boolean = false,
    val unlockedFrames: List<String> = listOf("none"),
    val discordId: String? = null,
    val discordOauthConfigured: Boolean = false,
    val achievements: List<MeAchievementDto> = emptyList(),
)

@Serializable
data class MeAchievementDto(
    val id: Long = 0,
    val title: String = "",
    val description: String? = null,
    val icon: String? = null,
    val frame: String = "task",
    val createdAt: String = "",
)

@Serializable
data class CountsDto(
    val friends: Int = 0,
    val photos: Int = 0,
    val audio: Int = 0,
)

@Serializable
data class ChatPostRequest(val message: String)

@Serializable
data class RegisterRequest(val nickname: String, val password: String)

@Serializable
data class RegisterResponse(
    val message: String? = null,
    val userId: Long? = null,
    val error: String? = null,
)
