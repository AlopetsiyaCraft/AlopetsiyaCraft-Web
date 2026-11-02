package ru.alopetsiyacraft.app.core.net

import kotlinx.serialization.Serializable

@Serializable
data class MobileGalleryItemDto(
    val id: Long = 0,
    val url: String = "",
    val thumbUrl: String? = null,
    val caption: String? = null,
    val nickname: String = "",
    val skinUrl: String? = null,
    val seasonId: Long = 0,
    val createdAt: String = "",
)

@Serializable
data class PhotoDto(
    val id: Long = 0,
    val userId: Long = 0,
    val seasonId: Long = 0,
    val albumId: Long? = null,
    val visibility: String = "public",
    val caption: String? = null,
    val createdAt: Long = 0,
    val size: Long = 0,
    val originalName: String = "",
    val url: String = "",
    val thumbUrl: String = "",
    val postUrl: String = "",
    val authorNickname: String = "unknown",
    val albumName: String? = null,
    val seasonNumber: Int? = null,
    val commentCount: Int = 0,
)

@Serializable
data class CommentLikerDto(
    val nickname: String = "",
    val skinUrl: String? = null,
)

@Serializable
data class PhotoCommentDto(
    val id: Long = 0,
    val photoId: Long = 0,
    val text: String = "",
    val createdAt: Long = 0,
    val authorId: Long = 0,
    val authorNickname: String = "unknown",
    val authorSkinUrl: String? = null,
    val authorNickColor: String? = null,
    val authorFrame: String? = null,
    val parentId: Long? = null,
    val replyToNickname: String? = null,
    val viewerIsAuthor: Boolean = false,
    val likeCount: Int = 0,
    val likedByMe: Boolean = false,
    val likers: List<CommentLikerDto> = emptyList(),
)

@Serializable
data class CommentLikeResult(
    val commentId: Long = 0,
    val liked: Boolean = false,
    val likeCount: Int = 0,
    val likedByMe: Boolean = false,
    val likers: List<CommentLikerDto> = emptyList(),
)

@Serializable
data class CommentPostBody(
    val text: String,
    val parentId: Long? = null,
)

/** Unified gallery item for the grid + lightbox. */
data class GalleryPhoto(
    val id: Long,
    val url: String,
    val thumbUrl: String,
    val caption: String?,
    val authorNickname: String,
    val skinUrl: String?,
    val seasonId: Long,
    val seasonNumber: Int?,
    val createdAt: Long,
    val commentCount: Int,
)
