package ru.alopetsiyacraft.app.core.net

import kotlinx.serialization.Serializable

/**
 * `GET /api/mobile/notifications?limit=&offset=` response.
 * `createdAt` / `readAt` are ISO-8601 strings; `readAt == null` means unread.
 */
@Serializable
data class NotificationsDto(
    val unread: Int = 0,
    val items: List<NotificationDto> = emptyList(),
    val total: Int = 0,
)

@Serializable
data class NotificationDto(
    val id: Long = 0,
    val type: String = "system",
    val title: String = "",
    val body: String? = null,
    val link: String? = null,
    val createdAt: String = "",
    val readAt: String? = null,
) {
    val isUnread: Boolean get() = readAt == null
}

/** `POST /api/notifications/read` body: `{ids:[…]}` or `{all:true}`. */
@Serializable
data class NotificationsReadRequest(
    val ids: List<Long>? = null,
    val all: Boolean? = null,
)
