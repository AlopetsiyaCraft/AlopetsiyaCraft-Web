package ru.alopetsiyacraft.app.ui.profile

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import kotlinx.coroutines.launch
import ru.alopetsiyacraft.app.R
import ru.alopetsiyacraft.app.core.net.AchievementDto
import ru.alopetsiyacraft.app.core.net.AudioTrackDto
import ru.alopetsiyacraft.app.core.net.FriendUserDto
import ru.alopetsiyacraft.app.core.net.PhotoDto
import ru.alopetsiyacraft.app.core.net.WallCommentDto
import ru.alopetsiyacraft.app.core.net.WallPostDto
import ru.alopetsiyacraft.app.ui.LocalAppContainer
import ru.alopetsiyacraft.app.ui.components.McButton
import ru.alopetsiyacraft.app.ui.components.PlayerHead
import ru.alopetsiyacraft.app.ui.components.ProfileColors
import ru.alopetsiyacraft.app.ui.components.mcInset
import ru.alopetsiyacraft.app.ui.components.mcSurface
import ru.alopetsiyacraft.app.ui.theme.McColors
import ru.alopetsiyacraft.app.ui.theme.McText
import java.util.Locale

@Composable
fun ProfileWallContent(
    vm: ProfileViewModel,
    onOpenProfile: (String) -> Unit,
    onOpenPhoto: (List<PhotoDto>, Int) -> Unit,
    onOpenComposer: (Long, WallCommentDto?) -> Unit,
    onComposerFocus: () -> Unit,
    onPlayTrack: (AudioTrackDto) -> Unit,
    onLink: (String) -> Unit,
) {
    val profile = vm.profile ?: return
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(24.dp)) {
        if (vm.showcaseAchievements.isNotEmpty()) {
            AchievementsShowcase(vm.showcaseAchievements)
        }

        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            if (profile.isOwn) {
                WallComposer(vm, onComposerFocus)
            }
            when {
                vm.wallLoading && vm.wallPosts.isEmpty() -> {
                    Box(
                        Modifier.fillMaxWidth().mcInset().padding(vertical = 32.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("Загрузка…", style = McText.Body14, color = McColors.TextMuted)
                    }
                }
                vm.wallError != null && vm.wallPosts.isEmpty() -> {
                    Box(
                        Modifier.fillMaxWidth().mcInset().padding(vertical = 24.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                vm.wallError ?: "Не удалось загрузить стену",
                                style = McText.Body14,
                                color = McColors.Red,
                                textAlign = TextAlign.Center,
                            )
                            Spacer(Modifier.height(12.dp))
                            McButton(text = "Повторить", onClick = { vm.retryWall() })
                        }
                    }
                }
                vm.wallPosts.isEmpty() -> {
                    Box(
                        Modifier.fillMaxWidth().mcInset().padding(vertical = 40.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            if (profile.isOwn) "На вашей стене пока пусто." else "На стене пока нет записей.",
                            style = McText.Body14,
                            color = McColors.TextMuted,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
                else -> {
                    vm.wallPosts.forEach { post ->
                        WallPostCard(
                            vm = vm,
                            post = post,
                            onOpenProfile = onOpenProfile,
                            onOpenPhoto = onOpenPhoto,
                            onOpenComposer = onOpenComposer,
                        )
                    }
                }
            }
        }

        WallSidebar(
            vm = vm,
            onOpenProfile = onOpenProfile,
            onPlayTrack = onPlayTrack,
            onLink = onLink,
        )
    }
}

/* --------------------------------------------------------------------- */
/* Showcase                                                               */
/* --------------------------------------------------------------------- */

@Composable
private fun AchievementsShowcase(items: List<AchievementDto>) {
    ProfileBlockPanel(
        title = "Витрина достижений",
        action = "последние",
        actionSuffix = "",
        bodyPadding = androidx.compose.foundation.layout.PaddingValues(0.dp),
    ) {
        Column(
            Modifier.fillMaxWidth().background(Color(0x80000000)),
            verticalArrangement = Arrangement.spacedBy(1.dp),
        ) {
            items.forEach { achievement -> ShowcaseCard(achievement) }
        }
    }
}

@Composable
private fun ShowcaseCard(achievement: AchievementDto) {
    val tint = achievementFrameColor(achievement.frame)
    Column(
        Modifier
            .fillMaxWidth()
            .background(McColors.Card)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(
                Modifier.size(28.dp).border(2.dp, McColors.Border),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    "★",
                    style = McText.Base.copy(fontSize = 14.sp, lineHeight = 18.sp),
                    color = tint,
                )
            }
            Column(Modifier.weight(1f)) {
                Text(
                    achievement.title,
                    style = McText.Base.copy(
                        fontSize = 14.sp,
                        lineHeight = 17.5.sp,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = McColors.Text,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                if (!achievement.description.isNullOrBlank()) {
                    Text(
                        achievement.description!!,
                        style = McText.Base.copy(fontSize = 12.sp, lineHeight = 16.5.sp),
                        color = McColors.TextMuted,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 2.dp),
                    )
                }
            }
        }
        Text(
            formatAchievementDate(achievement.createdAt),
            style = McText.Base.copy(fontSize = 8.96.sp, lineHeight = 13.42.sp),
            color = McColors.TextMuted,
        )
    }
}

/* --------------------------------------------------------------------- */
/* Composer                                                               */
/* --------------------------------------------------------------------- */

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun WallComposer(vm: ProfileViewModel, onComposerFocus: () -> Unit) {
    var text by rememberSaveable { mutableStateOf("") }
    var selected by remember { mutableStateOf<List<Long>>(emptyList()) }
    var pickerOpen by remember { mutableStateOf(false) }
    val app = LocalAppContainer.current
    Box(Modifier.fillMaxWidth().mcSurface()) {
        Column(Modifier.padding(2.dp).padding(16.dp)) {
            BasicTextField(
                value = text,
                onValueChange = { if (it.length <= 1000) { text = it; vm.clearPublishError() } },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 80.dp)
                    .onFocusChanged {
                        if (it.isFocused) onComposerFocus()
                    }
                    .mcInset()
                    .padding(2.dp)
                    .padding(horizontal = 11.2.dp, vertical = 8.dp),
                textStyle = McText.Body14.copy(color = McColors.Text),
                cursorBrush = SolidColor(McColors.Text),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Default),
                decorationBox = { inner ->
                    Box {
                        if (text.isEmpty()) {
                            Text("Что у вас нового?", style = McText.Body14, color = McColors.TextMuted.copy(alpha = 0.45f))
                        }
                        inner()
                    }
                },
            )

            val selectedPhotos = vm.ownPhotos.filter { it.id in selected }
            if (selectedPhotos.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    selectedPhotos.forEach { photo ->
                        Box(Modifier.size(80.dp).border(2.dp, McColors.Border)) {
                            AsyncImage(
                                model = app?.resolveUrl(photo.url),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                            Box(
                                Modifier
                                    .align(Alignment.TopEnd)
                                    .size(20.dp)
                                    .background(Color(0xB3000000))
                                    .border(2.dp, McColors.Border)
                                    .clickable { selected = selected - photo.id },
                                contentAlignment = Alignment.Center,
                            ) {
                                Text("✕", style = McText.Body12, color = Color.White)
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (vm.ownPhotos.isNotEmpty()) {
                    McButton(
                        text = "Прикрепить фото",
                        onClick = { pickerOpen = !pickerOpen },
                        modifier = Modifier.height(32.dp),
                        style = McText.Base.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                            letterSpacing = 0.72.sp,
                        ),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(
                            horizontal = 10.dp,
                            vertical = 6.dp,
                        ),
                    )
                }
                Text(
                    "${selected.size}/6",
                    style = McText.Body12,
                    color = McColors.TextMuted,
                )
                Spacer(Modifier.weight(1f))
                McButton(
                    text = if (vm.wallPublishing) "Публикуем…" else "Опубликовать",
                    onClick = {
                        vm.publishWall(text, selected) {
                            text = ""
                            selected = emptyList()
                            pickerOpen = false
                        }
                    },
                    primary = true,
                    enabled = !vm.wallPublishing,
                    modifier = Modifier.height(32.dp),
                    style = McText.Base.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                        letterSpacing = 0.72.sp,
                    ),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(
                        horizontal = 12.dp,
                        vertical = 6.dp,
                    ),
                )
            }

            if (vm.wallPublishError != null) {
                Spacer(Modifier.height(8.dp))
                Text(
                    vm.wallPublishError!!,
                    style = McText.Body12,
                    color = McColors.Red,
                )
            }

            if (pickerOpen) {
                Spacer(Modifier.height(12.dp))
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    vm.ownPhotos.chunked(4).forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            row.forEach { photo ->
                                Box(
                                    Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .border(
                                            2.dp,
                                            if (photo.id in selected) McColors.Green else Color.Transparent,
                                        )
                                        .clickable {
                                            selected = if (photo.id in selected) {
                                                selected - photo.id
                                            } else if (selected.size >= 6) {
                                                selected
                                            } else {
                                                selected + photo.id
                                            }
                                        },
                                ) {
                                    AsyncImage(
                                        model = app?.resolveUrl(photo.thumbUrl.ifBlank { photo.url }),
                                        contentDescription = null,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                }
                            }
                            repeat(4 - row.size) { Spacer(Modifier.weight(1f)) }
                        }
                    }
                }
            }
        }
    }
}

/* --------------------------------------------------------------------- */
/* Post                                                                   */
/* --------------------------------------------------------------------- */

@Composable
private fun WallPostCard(
    vm: ProfileViewModel,
    post: WallPostDto,
    onOpenProfile: (String) -> Unit,
    onOpenPhoto: (List<PhotoDto>, Int) -> Unit,
    onOpenComposer: (Long, WallCommentDto?) -> Unit,
) {
    val expanded = post.id in vm.expandedPosts
    val commentsState = vm.comments[post.id]
    val commentCount = if (commentsState?.loaded == true) commentsState.items.size else post.commentCount
    val nickColor = ProfileColors.nickColor(post.authorNickColor) ?: McColors.Text
    val frameColor = ProfileColors.frameColor(post.authorFrame)
    val app = LocalAppContainer.current

    Box(Modifier.fillMaxWidth().mcSurface()) {
        Column(Modifier.padding(2.dp).padding(16.dp)) {
            Row(
                Modifier.fillMaxWidth().height(40.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                AvatarWithFrame(post.authorSkinUrl, post.authorNickname, frameColor, 36.dp)
                Column(Modifier.weight(1f)) {
                    Text(
                        post.authorNickname,
                        style = McText.Base.copy(
                            fontSize = 14.sp,
                            lineHeight = 20.sp,
                            fontWeight = FontWeight.Medium,
                        ),
                        color = nickColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.clickable { onOpenProfile(post.authorNickname) },
                    )
                    Text(
                        formatWallDate(post.createdAt),
                        style = McText.Body12,
                        color = McColors.TextMuted,
                        maxLines = 1,
                    )
                }
            }

            if (post.text.isNotBlank()) {
                Spacer(Modifier.height(12.dp))
                Text(
                    post.text,
                    style = McText.Body14,
                    color = McColors.Text,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            if (post.photos.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                val cols = when {
                    post.photos.size == 1 -> 1
                    post.photos.size == 2 -> 2
                    else -> 2
                }
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    post.photos.chunked(cols).forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            row.forEachIndexed { index, photo ->
                                val globalIndex = post.photos.indexOf(photo)
                                Box(
                                    Modifier
                                        .weight(1f)
                                        .aspectRatio(if (cols == 1) 16f / 9f else 1f)
                                        .border(2.dp, McColors.Border)
                                        .clickable { onOpenPhoto(post.photos, globalIndex) },
                                ) {
                                    AsyncImage(
                                        model = app?.resolveUrl(photo.postUrl.ifBlank { photo.url }),
                                        contentDescription = photo.caption ?: "Фото",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                }
                                if (index == row.lastIndex) Unit
                            }
                            repeat(cols - row.size) { Spacer(Modifier.weight(1f)) }
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            Box(Modifier.fillMaxWidth().height(2.dp).background(McColors.Border))
            Spacer(Modifier.height(9.6.dp))
            Box(
                Modifier
                    .width(172.56.dp)
                    .height(26.05.dp)
                    .background(McColors.Bubble)
                    .border(2.dp, McColors.Border)
                    .clickable { vm.togglePostExpanded(post.id) }
                    .padding(2.dp)
                    .padding(horizontal = 8.dp, vertical = 2.4.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                Text(
                    text = "💬 Комментарии ($commentCount)".uppercase(Locale.ROOT),
                    style = McText.Base.copy(
                        fontSize = 11.52.sp,
                        lineHeight = 17.28.sp,
                        letterSpacing = 0.92.sp,
                    ),
                    color = McColors.TextSecondary,
                    maxLines = 1,
                )
            }

            if (expanded) {
                Spacer(Modifier.height(12.dp))
                WallComments(
                    vm = vm,
                    postId = post.id,
                    state = commentsState,
                    onOpenProfile = onOpenProfile,
                    onOpenComposer = onOpenComposer,
                )
            }
        }
    }
}

@Composable
private fun AvatarWithFrame(
    skinUrl: String?,
    nickname: String,
    frameColor: Color?,
    size: androidx.compose.ui.unit.Dp,
) {
    Box(
        Modifier.drawBehind {
            if (frameColor != null) {
                val ring = 2.dp.toPx()
                drawRect(
                    frameColor,
                    topLeft = Offset(-ring, -ring),
                    size = Size(this.size.width + ring * 2, this.size.height + ring * 2),
                )
            }
        },
    ) {
        PlayerHead(skinUrl, nickname, size)
    }
}

/* --------------------------------------------------------------------- */
/* Comments                                                               */
/* --------------------------------------------------------------------- */

@Composable
private fun WallComments(
    vm: ProfileViewModel,
    postId: Long,
    state: WallCommentsState?,
    onOpenProfile: (String) -> Unit,
    onOpenComposer: (Long, WallCommentDto?) -> Unit,
) {
    val flat = remember(state?.items) { flattenWallComments(state?.items.orEmpty()) }
    Column(Modifier.fillMaxWidth()) {
        when {
            state == null || state.loading -> {
                Text("Загрузка…", style = McText.Body14, color = McColors.TextMuted)
            }
            state.error != null -> {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text("Не удалось загрузить комментарии", style = McText.Body14, color = McColors.TextMuted)
                    Text(
                        "Повторить",
                        style = McText.Body14,
                        color = McColors.Green,
                        modifier = Modifier.clickable { vm.loadComments(postId, force = true) },
                    )
                }
            }
            flat.isEmpty() -> {
                Text("Комментариев пока нет", style = McText.Body14, color = McColors.TextMuted)
            }
            else -> {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    flat.forEach { row ->
                        WallCommentRow(
                            comment = row.comment,
                            reply = row.reply,
                            onReply = { onOpenComposer(postId, row.comment) },
                            onLike = { vm.toggleCommentLike(postId, row.comment.id) },
                            onOpenProfile = onOpenProfile,
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(14.dp))
        Row(
            Modifier.fillMaxWidth().height(42.84.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier
                    .weight(1f)
                    .height(42.84.dp)
                    .mcInset()
                    .clickable { onOpenComposer(postId, null) }
                    .padding(2.dp)
                    .padding(horizontal = 11.2.dp, vertical = 8.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                Text(
                    "Написать комментарий…",
                    style = McText.Body14,
                    color = McColors.TextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            // The site keeps the submit button disabled while the field is
            // empty, but tapping it still opens our mobile composer sheet.
            Box(
                Modifier
                    .width(125.94.dp)
                    .height(42.84.dp)
                    .clickable { onOpenComposer(postId, null) },
            ) {
                McButton(
                    text = "Отправить",
                    onClick = {},
                    primary = true,
                    enabled = false,
                    modifier = Modifier.fillMaxSize(),
                    style = McText.Body14.copy(fontWeight = FontWeight.SemiBold),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(
                        horizontal = 15.2.dp,
                        vertical = 8.dp,
                    ),
                )
            }
        }
    }
}

private data class FlatWallComment(val comment: WallCommentDto, val reply: Boolean)

private fun flattenWallComments(items: List<WallCommentDto>): List<FlatWallComment> {
    if (items.isEmpty()) return emptyList()
    val byId = items.associateBy { it.id }
    val children = mutableMapOf<Long, MutableList<WallCommentDto>>()
    val roots = mutableListOf<WallCommentDto>()
    for (item in items) {
        val parentId = item.parentId
        if (parentId != null && byId.containsKey(parentId)) {
            var anchor = byId[parentId]!!
            var guard = 0
            while (anchor.parentId != null && byId.containsKey(anchor.parentId) && guard++ < 100) {
                anchor = byId[anchor.parentId]!!
            }
            children.getOrPut(anchor.id) { mutableListOf() }.add(item)
        } else {
            roots.add(item)
        }
    }
    val out = mutableListOf<FlatWallComment>()
    for (root in roots) {
        out.add(FlatWallComment(root, false))
        children[root.id]?.forEach { out.add(FlatWallComment(it, true)) }
    }
    return out
}

@Composable
private fun WallCommentRow(
    comment: WallCommentDto,
    reply: Boolean,
    onReply: () -> Unit,
    onLike: () -> Unit,
    onOpenProfile: (String) -> Unit,
) {
    val nickColor = ProfileColors.nickColor(comment.authorNickColor) ?: McColors.Text
    val frameColor = ProfileColors.frameColor(comment.authorFrame)
    Row(
        Modifier
            .fillMaxWidth()
            .padding(start = if (reply) 42.dp else 0.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        AvatarWithFrame(comment.authorSkinUrl, comment.authorNickname, frameColor, 32.dp)
        Column(Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    comment.authorNickname,
                    style = McText.Base.copy(
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        fontWeight = FontWeight.Medium,
                    ),
                    color = nickColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.clickable { onOpenProfile(comment.authorNickname) },
                )
                if (reply && !comment.replyToNickname.isNullOrBlank()) {
                    Text(
                        "→ @${comment.replyToNickname}",
                        style = McText.Body12,
                        color = McColors.TextMuted,
                        maxLines = 1,
                    )
                }
                if (comment.viewerIsAuthor) {
                    Text("· Вы", style = McText.Body12, color = McColors.Green)
                }
            }
            Text(
                comment.text,
                style = McText.Body14,
                color = McColors.Text,
                modifier = Modifier.padding(top = 2.dp),
            )
            Row(
                Modifier.fillMaxWidth().padding(top = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Text(formatVkDate(comment.createdAt), style = McText.Body12, color = McColors.TextMuted)
                Text(
                    "Ответить",
                    style = McText.Body12,
                    color = McColors.TextMuted,
                    modifier = Modifier.clickable(onClick = onReply),
                )
                Spacer(Modifier.weight(1f))
                if (comment.likeCount > 0) {
                    Row(
                        Modifier.clickable(onClick = onLike),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            painterResource(
                                if (comment.likedByMe) R.drawable.ic_heart_filled else R.drawable.ic_heart
                            ),
                            contentDescription = if (comment.likedByMe) "Убрать оценку" else "Оценить",
                            tint = if (comment.likedByMe) McColors.Red else McColors.TextMuted,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            comment.likeCount.toString(),
                            style = McText.Body12,
                            color = if (comment.likedByMe) McColors.Red else McColors.TextMuted,
                        )
                    }
                }
            }
        }
    }
}

/* --------------------------------------------------------------------- */
/* Sidebar                                                                */
/* --------------------------------------------------------------------- */

@Composable
private fun WallSidebar(
    vm: ProfileViewModel,
    onOpenProfile: (String) -> Unit,
    onPlayTrack: (AudioTrackDto) -> Unit,
    onLink: (String) -> Unit,
) {
    val profile = vm.profile ?: return
    val tracks = vm.audioTracks.take(5)
    val friends = vm.friends.take(6)
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(24.dp)) {
        if (tracks.isNotEmpty()) {
            SidebarPanel(
                title = "Аудио",
                count = profile.counts.audio,
                onAll = { onLink("music") },
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
                    tracks.forEach { track -> SidebarAudioRow(track, onPlayTrack) }
                }
            }
        }
        if (profile.counts.friends > 0 && friends.isNotEmpty()) {
            SidebarPanel(
                title = "Друзья",
                count = profile.counts.friends,
                onAll = { onLink("friends") },
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    friends.chunked(3).forEach { row ->
                        Row(Modifier.fillMaxWidth()) {
                            row.forEach { friend ->
                                SidebarFriend(friend, Modifier.weight(1f), onOpenProfile)
                            }
                            repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SidebarPanel(
    title: String,
    count: Int,
    onAll: () -> Unit,
    content: @Composable () -> Unit,
) {
    Box(Modifier.fillMaxWidth().mcSurface()) {
        Column(Modifier.padding(2.dp)) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .height(39.19.dp)
                    .background(McColors.CardAlt)
                    .padding(horizontal = 14.4.dp, vertical = 9.6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    title.uppercase(Locale.ROOT),
                    style = McText.Base.copy(
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = McColors.Text,
                    maxLines = 1,
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    count.toString(),
                    style = McText.Base.copy(fontSize = 14.sp, lineHeight = 20.sp),
                    color = McColors.TextMuted,
                )
                Spacer(Modifier.weight(1f))
                Text(
                    "ВСЕ",
                    style = McText.Body12,
                    color = McColors.GreenLight,
                    modifier = Modifier.clickable(onClick = onAll),
                )
            }
            Box(Modifier.fillMaxWidth().height(2.dp).background(McColors.Border))
            Column(Modifier.fillMaxWidth().padding(12.dp)) { content() }
        }
    }
}

@Composable
private fun SidebarAudioRow(track: AudioTrackDto, onPlayTrack: (AudioTrackDto) -> Unit) {
    val app = LocalAppContainer.current
    Row(
        Modifier
            .fillMaxWidth()
            .height(64.dp)
            .clickable { onPlayTrack(track) }
            .padding(horizontal = 4.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            Modifier.size(44.dp).background(McColors.CardAlt).border(2.dp, McColors.Border),
            contentAlignment = Alignment.Center,
        ) {
            val cover = track.coverThumbUrl ?: track.coverUrl
            if (!cover.isNullOrBlank()) {
                AsyncImage(
                    model = app?.resolveUrl(cover),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize().padding(2.dp),
                )
            } else {
                Icon(
                    painterResource(R.drawable.ic_music),
                    contentDescription = null,
                    tint = McColors.GreenLight,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
        Column(Modifier.weight(1f)) {
            Text(
                track.title,
                style = McText.Base.copy(
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    fontWeight = FontWeight.Medium,
                ),
                color = McColors.Text,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                if (track.artist.isNullOrBlank()) "Без исполнителя" else track.artist,
                style = McText.Body12,
                color = McColors.TextMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun SidebarFriend(
    friend: FriendUserDto,
    modifier: Modifier,
    onOpenProfile: (String) -> Unit,
) {
    Column(
        modifier
            .clickable { onOpenProfile(friend.nickname) }
            .padding(vertical = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        PlayerHead(friend.skinUrl, friend.nickname, 36.dp)
        Text(
            friend.nickname,
            style = McText.Body12,
            color = McColors.TextMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
        )
    }
}
