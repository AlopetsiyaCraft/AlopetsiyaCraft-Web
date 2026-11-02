package ru.alopetsiyacraft.mobile.data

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
data class ChatReply(
    val nickname: String = "",
    val message: String = "",
)

@Serializable
data class ChatMessage(
    val id: Long = 0,
    val nickname: String = "",
    val message: String = "",
    val source: String? = null,
    val createdAt: String? = null,
    val skinUrl: String? = null,
    val replyToId: Long? = null,
    val replyTo: ChatReply? = null,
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
    @SerialName("replyToId") val replyToId: Long? = null,
)

@Serializable
data class BuyRequest(val productId: Int)

@Serializable
data class GalleryItem(
    val id: Int = 0,
    val url: String = "",
    val thumbUrl: String? = null,
    val caption: String? = null,
    val nickname: String? = null,
    val skinUrl: String? = null,
    val seasonId: Int? = null,
    val createdAt: String? = null,
)

@Serializable
data class MarketItem(
    val id: Int = 0,
    val itemKey: String? = null,
    val itemName: String = "",
    val count: Int = 1,
    val priceBld: Double = 0.0,
    val seller: String? = null,
    val sellerSkinUrl: String? = null,
    val icon: String? = null,
    val createdAt: String? = null,
)

@Serializable
data class ShopItem(
    val id: Int = 0,
    val name: String = "",
    val description: String? = null,
    val priceChips: Double? = null,
    val priceBld: Double? = null,
    val imageUrl: String? = null,
    val kind: String? = null,
    val icon: String? = null,
)

@Serializable
data class SeasonItem(
    val id: Int = 0,
    val number: Int = 0,
    val name: String = "",
    val description: String? = null,
    val isActive: Boolean = false,
)

@Serializable
data class Friend(
    val nickname: String = "",
    val skinUrl: String? = null,
    val online: Boolean = false,
)

@Serializable
data class WalletEntry(
    val id: Int = 0,
    val amount: Double = 0.0,
    val reason: String? = null,
    val currency: String = "bld",
    val createdAt: String? = null,
)

@Serializable
data class NotificationItem(
    val id: Int = 0,
    val text: String = "",
    val body: String? = null,
    val type: String? = null,
    val link: String? = null,
    val createdAt: String? = null,
    val read: Boolean = false,
)

@Serializable
data class Me(
    val nickname: String = "",
    val skinUrl: String? = null,
    val bld: Double = 0.0,
    val chips: Double = 0.0,
    val friends: List<Friend> = emptyList(),
    val friendRequests: Int = 0,
    val unreadNotifications: Int = 0,
    val inventory: Map<String, Int> = emptyMap(),
    val wallet: List<WalletEntry> = emptyList(),
    val notifications: List<NotificationItem> = emptyList(),
)

@Serializable
data class AudioTrack(
    val id: Int = 0,
    val title: String? = null,
    val name: String? = null,
    val artist: String? = null,
    val author: String? = null,
    val duration: Int? = null,
    val coverUrl: String? = null,
)
