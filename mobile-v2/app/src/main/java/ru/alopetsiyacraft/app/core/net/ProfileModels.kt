package ru.alopetsiyacraft.app.core.net

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

@Serializable
data class ProfileLayoutItemDto(
    val id: String = "",
    val visible: Boolean = true,
    val width: String = "half",
)

@Serializable
data class FriendPreviewDto(
    val id: Long = 0,
    val nickname: String = "",
    val skinUrl: String? = null,
    val since: String = "",
)

@Serializable
data class PhotoPreviewDto(
    val id: Long = 0,
    val url: String = "",
    val thumbUrl: String = "",
    val caption: String? = null,
    val createdAt: String = "",
)

@Serializable
data class AudioPreviewDto(
    val id: Long = 0,
    val title: String = "",
    val artist: String? = null,
    val coverUrl: String? = null,
    val coverThumbUrl: String? = null,
    val url: String = "",
    val createdAt: String = "",
)

@Serializable
data class FeaturedAchievementDto(
    val id: Long = 0,
    val title: String = "",
    val description: String? = null,
    val icon: String = "",
    val frame: String = "task",
    val createdAt: String = "",
)

@Serializable
data class TopRankDto(
    val category: String = "",
    val value: Long = 0,
    val rank: Int = 0,
)

@Serializable
data class MobileProfileDto(
    val id: Long = 0,
    val nickname: String = "",
    val skinUrl: String? = null,
    val bld: Long = 0,
    val chips: Long = 0,
    val role: String = "user",
    val createdAt: String = "",
    val nickColor: String? = null,
    val profileBg: String = "default",
    val profileBgUrl: String? = null,
    val profileFrame: String? = null,
    val socials: Map<String, JsonElement> = emptyMap(),
    val previousNames: List<String> = emptyList(),
    val online: Boolean = false,
    val isOwn: Boolean = false,
    val isFriend: Boolean = false,
    val isIncomingRequest: Boolean = false,
    val isOutgoingRequest: Boolean = false,
    val counts: CountsDto = CountsDto(),
    val layout: List<ProfileLayoutItemDto> = emptyList(),
    val friendsPreview: List<FriendPreviewDto> = emptyList(),
    val photosPreview: List<PhotoPreviewDto> = emptyList(),
    val audioPreview: List<AudioPreviewDto> = emptyList(),
    val statsUpdatedAt: String? = null,
    val featuredAchievements: List<FeaturedAchievementDto> = emptyList(),
    val topRanks: List<TopRankDto> = emptyList(),
)

@Serializable
data class MobileStatCategoryDto(
    val key: String = "",
    val label: String = "",
    val hint: String = "",
    val format: String = "raw",
)

@Serializable
data class MobileStatsRowDto(
    val nickname: String = "",
    val skinUrl: String? = null,
    val values: Map<String, Long> = emptyMap(),
)

@Serializable
data class MobileStatsDto(
    val sort: String = "play_time",
    val categories: List<MobileStatCategoryDto> = emptyList(),
    val rows: List<MobileStatsRowDto> = emptyList(),
    val total: Int = 0,
    val viewer: String? = null,
)

@Serializable
data class WallPostDto(
    val id: Long = 0,
    val userId: Long = 0,
    val text: String = "",
    val createdAt: Long = 0,
    val authorNickname: String = "unknown",
    val authorSkinUrl: String? = null,
    val authorNickColor: String? = null,
    val authorFrame: String? = null,
    val photos: List<PhotoDto> = emptyList(),
    val commentCount: Int = 0,
)

@Serializable
data class WallCommentDto(
    val id: Long = 0,
    val postId: Long = 0,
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
data class FriendUserDto(
    val id: Long = 0,
    val nickname: String = "",
    val skinUrl: String? = null,
    val since: Long = 0,
)

@Serializable
data class FriendsResponseDto(
    val accepted: List<FriendUserDto> = emptyList(),
    val incoming: List<FriendUserDto> = emptyList(),
    val outgoing: List<FriendUserDto> = emptyList(),
)

@Serializable
data class AudioTrackDto(
    val id: Long = 0,
    val title: String = "",
    val artist: String? = null,
    val size: Long = 0,
    val createdAt: Long = 0,
    val url: String = "",
    val coverUrl: String? = null,
    val coverThumbUrl: String? = null,
)

@Serializable
data class WallPostRequest(
    val text: String,
    val photoIds: List<Long> = emptyList(),
)

@Serializable
data class WallCommentRequest(
    val text: String,
    val parentId: Long? = null,
)

@Serializable
data class FriendRequestBody(val nickname: String)

@Serializable
data class FriendRespondBody(val friendUserId: Long, val accept: Boolean)

@Serializable
data class MessageResponse(
    val status: String? = null,
    val message: String? = null,
    val error: String? = null,
)

@Serializable
data class ProfileFriendsDto(
    val accepted: List<FriendPreviewDto> = emptyList(),
    val incoming: List<FriendPreviewDto> = emptyList(),
    val outgoing: List<FriendPreviewDto> = emptyList(),
    val isOwn: Boolean = false,
)

@Serializable
data class AlbumDto(
    val id: Long = 0,
    val name: String = "",
    val photoCount: Int = 0,
    val createdAt: Long = 0,
)

@Serializable
data class AlbumCreateResponse(
    val id: Long = 0,
    val name: String = "",
    val error: String? = null,
)

@Serializable
data class PhotoUploadResponse(
    val id: Long = 0,
    val url: String = "",
    val thumbUrl: String = "",
    val postUrl: String = "",
    val message: String? = null,
    val error: String? = null,
)

@Serializable
data class NameRequest(val name: String)

@Serializable
data class DiscRequestResponse(
    val requestId: Long = 0,
    val alreadyOwned: Boolean = false,
    val bld: Long = 0,
    val error: String? = null,
)

@Serializable
data class DiscStatusResponse(
    val status: String = "",
    val error: String? = null,
    val trackId: Long = 0,
)

@Serializable
data class SkinUploadResponse(
    val message: String? = null,
    val skinUrl: String = "",
    val error: String? = null,
)

@Serializable
data class CapeUploadResponse(
    val message: String? = null,
    val capeUrl: String = "",
    val error: String? = null,
)

@Serializable
data class ProfileBgUploadResponse(
    val message: String? = null,
    val profileBgImage: String = "",
    val error: String? = null,
)

@Serializable
data class ProfileSaveRequest(
    val nickColor: String = "",
    val profileBg: String = "",
    val profileFrame: String = "",
    val socials: Map<String, String> = emptyMap(),
    val featuredAchievements: List<Long> = emptyList(),
)

@Serializable
data class ProfileLayoutRequest(val layout: List<ProfileLayoutItemDto>)

@Serializable
data class DiscordActionRequest(val action: String)

@Serializable
data class SkinModelRequest(val model: String)
