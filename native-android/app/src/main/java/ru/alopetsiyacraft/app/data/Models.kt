package ru.alopetsiyacraft.app.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Summary(
    val season: Int? = null,
    val online: Int = 0,
    val totalPlayers: Int = 0,
    val totalAchievements: Int = 0,
    val serverAddress: String = "",
    val players: List<PlayerRow> = emptyList(),
    val achievements: List<AchievementRow> = emptyList(),
)

@Serializable
data class PlayerRow(
    val nickname: String = "",
    val skinUrl: String? = null,
    val online: Boolean = false,
    val playTime: Long = 0,
    val blocksMined: Long = 0,
    val deaths: Long = 0,
)

@Serializable
data class AchievementRow(
    val id: Int = 0,
    val nickname: String = "",
    val title: String = "",
    val description: String? = null,
    val icon: String? = null,
    val skinUrl: String? = null,
    val createdAt: String? = null,
)

@Serializable
data class SessionUser(
    val name: String? = null,
    val id: String? = null,
)

@Serializable
data class Session(
    val user: SessionUser? = null,
    val expires: String? = null,
)

@Serializable
data class ChatMessage(
    val id: Long = 0,
    val nickname: String = "",
    val message: String = "",
    val source: String? = null,
    val createdAt: String? = null,
    val skinUrl: String? = null,
)

@Serializable
data class SkinInfo(
    val skinUrl: String? = null,
)

@Serializable
data class LoginRequest(
    val nickname: String,
    val password: String,
)

@Serializable
data class ChatRequest(
    val message: String,
    @SerialName("seasonId") val seasonId: Int? = null,
)
