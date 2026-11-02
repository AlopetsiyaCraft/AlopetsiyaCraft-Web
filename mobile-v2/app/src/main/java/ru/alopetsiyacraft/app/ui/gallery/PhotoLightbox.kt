package ru.alopetsiyacraft.app.ui.gallery

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import ru.alopetsiyacraft.app.R
import ru.alopetsiyacraft.app.core.net.GalleryPhoto
import ru.alopetsiyacraft.app.core.net.PhotoCommentDto
import ru.alopetsiyacraft.app.ui.LocalAppContainer
import ru.alopetsiyacraft.app.ui.components.McButton
import ru.alopetsiyacraft.app.ui.components.McPanel
import ru.alopetsiyacraft.app.ui.components.PlayerHead
import ru.alopetsiyacraft.app.ui.components.drawInsetBorder
import ru.alopetsiyacraft.app.ui.components.ProfileColors
import ru.alopetsiyacraft.app.ui.components.mcInset
import ru.alopetsiyacraft.app.ui.theme.McColors
import ru.alopetsiyacraft.app.ui.theme.McText
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private data class CommentsUiState(
    val loading: Boolean = false,
    val loaded: Boolean = false,
    val error: String? = null,
    val items: List<PhotoCommentDto> = emptyList(),
)

private data class FlatComment(val item: PhotoCommentDto, val reply: Boolean)

@Composable
fun PhotoLightbox(
    photos: List<GalleryPhoto>,
    initialIndex: Int,
    isLoggedIn: Boolean,
    onClose: () -> Unit,
    onSeasonClick: (Long) -> Unit,
) {
    if (photos.isEmpty()) return
    var index by rememberSaveable { mutableIntStateOf(initialIndex.coerceIn(photos.indices)) }
    val photo = photos.getOrNull(index) ?: return
    val api = LocalAppContainer.current?.api
    val app = LocalAppContainer.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val maxPhotoHeight = (LocalConfiguration.current.screenHeightDp * 0.55f).dp

    var ratio by remember(photo.id) { mutableStateOf(16f / 9f) }
    var message by remember { mutableStateOf<String?>(null) }
    var replyingTo by remember { mutableStateOf<PhotoCommentDto?>(null) }
    var composerOpen by remember { mutableStateOf(false) }
    var text by remember { mutableStateOf("") }
    var sending by remember { mutableStateOf(false) }
    var dialogError by remember { mutableStateOf<String?>(null) }
    val commentsCache = remember { mutableStateMapOf<Long, CommentsUiState>() }

    fun go(delta: Int) {
        if (photos.size <= 1) return
        index = (index + delta + photos.size) % photos.size
    }

    fun loadComments(photoId: Long) {
        if (!isLoggedIn || api == null) return
        val cur = commentsCache[photoId]
        if (cur?.loading == true || cur?.loaded == true) return
        commentsCache[photoId] = CommentsUiState(loading = true)
        scope.launch {
            runCatching { api.getPhotoComments(photoId) }
                .onSuccess { commentsCache[photoId] = CommentsUiState(loaded = true, items = it) }
                .onFailure {
                    commentsCache[photoId] = CommentsUiState(
                        loaded = false,
                        error = it.message ?: "Не удалось загрузить комментарии",
                    )
                }
        }
    }

    fun retryComments() {
        commentsCache.remove(photo.id)
        loadComments(photo.id)
    }

    fun toggleLike(comment: PhotoCommentDto) {
        if (!isLoggedIn || api == null) return
        val state = commentsCache[photo.id] ?: return
        scope.launch {
            runCatching { api.togglePhotoCommentLike(photo.id, comment.id) }
                .onSuccess { result ->
                    val cur = commentsCache[photo.id] ?: return@onSuccess
                    commentsCache[photo.id] = cur.copy(
                        items = cur.items.map { item ->
                            if (item.id == comment.id) {
                                item.copy(
                                    likedByMe = result.likedByMe,
                                    likeCount = result.likeCount,
                                    likers = result.likers,
                                )
                            } else item
                        },
                    )
                }
                .onFailure { message = it.message ?: "Не удалось поставить оценку" }
        }
    }

    fun submitComment() {
        val value = text.trim()
        if (value.isEmpty() || sending || api == null) return
        sending = true
        dialogError = null
        scope.launch {
            runCatching { api.postPhotoComment(photo.id, value, replyingTo?.id) }
                .onSuccess { item ->
                    val cur = commentsCache[photo.id] ?: CommentsUiState(loaded = true)
                    commentsCache[photo.id] = cur.copy(loaded = true, items = cur.items + item)
                    text = ""
                    replyingTo = null
                    composerOpen = false
                    message = null
                }
                .onFailure { dialogError = it.message ?: "Не удалось отправить комментарий" }
            sending = false
        }
    }

    LaunchedEffect(photo.id, isLoggedIn) {
        message = null
        replyingTo = null
        text = ""
        composerOpen = false
        dialogError = null
        if (isLoggedIn) loadComments(photo.id)
    }

    BackHandler {
        if (composerOpen) composerOpen = false else onClose()
    }

    val comments = commentsCache[photo.id]
    val measuredRatio = ratio.coerceAtLeast(0.2f)

    Box(Modifier.fillMaxSize().background(Color(0xB3000000))) {
        Column(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
            McPanel(Modifier.fillMaxSize()) {
                Column(Modifier.fillMaxSize()) {
                    BoxWithConstraints(Modifier.fillMaxWidth()) {
                        val h = (maxWidth.value / measuredRatio).dp.coerceAtMost(maxPhotoHeight).coerceAtLeast(120.dp)
                        PhotoArea(
                            photo = photo,
                            height = h,
                            count = photos.size,
                            index = index,
                            onClose = onClose,
                            onPrev = { go(-1) },
                            onNext = { go(1) },
                            onRatio = { ratio = it },
                        )
                    }
                    PhotoBottomBar(
                        photo = photo,
                        onSeasonClick = { onSeasonClick(photo.seasonId) },
                        onShare = {
                            val url = app?.api?.absolute("/gallery?photo=${photo.id}") ?: ""
                            val send = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, url)
                            }
                            context.startActivity(Intent.createChooser(send, "Поделиться фото"))
                        },
                    )
                    // Site's information panel has its own 2 dp border-top; the
                    // photo bar's border is separate, above this line.
                    Box(Modifier.fillMaxWidth().height(2.dp).background(McColors.Border))
                    MetaBlock(photo)
                    if (isLoggedIn) {
                        CommentsSection(
                            modifier = Modifier.weight(1f),
                            photoId = photo.id,
                            state = comments,
                            replyingTo = replyingTo,
                            message = message,
                            onRetry = { retryComments() },
                            onReply = { replyingTo = it },
                            onCancelReply = { replyingTo = null },
                            onLike = { toggleLike(it) },
                            onOpenComposer = {
                                dialogError = null
                                composerOpen = true
                            },
                        )
                    } else {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        }

        if (composerOpen) {
            CommentComposerDialog(
                title = replyingTo?.let { "Ответ ${it.authorNickname}" } ?: "Новый комментарий",
                placeholder = replyingTo?.let { "Ответить ${it.authorNickname}…" } ?: "Написать комментарий…",
                text = text,
                onTextChange = { if (it.length <= 500) text = it },
                sending = sending,
                error = dialogError,
                onClose = { composerOpen = false },
                onCancel = {
                    text = ""
                    replyingTo = null
                    dialogError = null
                    composerOpen = false
                },
                onSend = { submitComment() },
            )
        }
    }
}

@Composable
private fun PhotoArea(
    photo: GalleryPhoto,
    height: Dp,
    count: Int,
    index: Int,
    onClose: () -> Unit,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onRatio: (Float) -> Unit,
) {
    val context = LocalContext.current
    val app = LocalAppContainer.current
    val url = app?.resolveUrl(photo.url)
    val request = remember(photo.id, url) {
        ImageRequest.Builder(context)
            .data(url)
            .size(800, 900)
            .crossfade(false)
            .build()
    }
    Box(
        Modifier
            .fillMaxWidth()
            .height(height)
            .background(Color.Black),
    ) {
        AsyncImage(
            model = request,
            contentDescription = photo.caption ?: "Фото",
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxSize(),
            onSuccess = { success ->
                val d = success.result.drawable
                if (d.intrinsicWidth > 0 && d.intrinsicHeight > 0) {
                    onRatio(d.intrinsicWidth.toFloat() / d.intrinsicHeight.toFloat())
                }
            },
        )
        if (count > 1) {
            Box(
                Modifier
                    .fillMaxSize()
                    .pointerInput(photo.id, count) {
                        detectTapGestures { offset ->
                            if (offset.x < size.width / 2f) onPrev() else onNext()
                        }
                    },
            )
        }
        LightboxSquareButton(
            icon = R.drawable.ic_close,
            description = "Закрыть",
            onClick = onClose,
            modifier = Modifier.align(Alignment.TopEnd).padding(top = 8.dp, end = 8.dp),
        )
        if (count > 1) {
            LightboxArrow(
                icon = R.drawable.ic_chevron_left_round,
                description = "Предыдущее фото",
                onClick = onPrev,
                modifier = Modifier.align(Alignment.CenterStart).padding(start = 12.dp),
            )
            LightboxArrow(
                icon = R.drawable.ic_chevron_right_round,
                description = "Следующее фото",
                onClick = onNext,
                modifier = Modifier.align(Alignment.CenterEnd).padding(end = 12.dp),
            )
            Box(
                Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 8.dp)
                    .width(68.dp)
                    .height(28.dp)
                    .background(Color(0xB3000000))
                    .border(2.dp, McColors.Border)
                    .padding(horizontal = 12.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    "${index + 1} / $count",
                    style = McText.Base.copy(fontSize = 12.sp, lineHeight = 16.sp),
                    color = Color.White,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun LightboxSquareButton(
    icon: Int,
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier
            .size(36.dp)
            .drawBehind {
                val o = 3.dp.toPx()
                drawRect(Color(0x8C000000), topLeft = Offset(o, o), size = size)
                drawRect(McColors.CardAlt)
                val bw = 2.dp.toPx()
                drawRect(McColors.PixelHi, Offset(bw, bw), Size(size.width - bw * 2, bw))
                drawRect(McColors.PixelHi, Offset(bw, bw), Size(bw, size.height - bw * 2))
                drawRect(McColors.PixelSh, Offset(bw, size.height - bw * 2), Size(size.width - bw * 2, bw))
                drawRect(McColors.PixelSh, Offset(size.width - bw * 2, bw), Size(bw, size.height - bw * 2))
                drawInsetBorder()
            }
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painterResource(icon),
            contentDescription = description,
            tint = McColors.Text,
            modifier = Modifier.size(20.dp),
        )
    }
}

@Composable
private fun LightboxArrow(
    icon: Int,
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier
            .size(44.dp)
            .background(McColors.CardAlt.copy(alpha = 0.9f))
            .drawBehind {
                val bw = 2.dp.toPx()
                drawRect(McColors.PixelHi, Offset(bw, bw), Size(size.width - bw * 2, bw))
                drawRect(McColors.PixelHi, Offset(bw, bw), Size(bw, size.height - bw * 2))
                drawRect(McColors.PixelSh, Offset(bw, size.height - bw * 2), Size(size.width - bw * 2, bw))
                drawRect(McColors.PixelSh, Offset(size.width - bw * 2, bw), Size(bw, size.height - bw * 2))
                drawInsetBorder()
            }
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painterResource(icon),
            contentDescription = description,
            tint = Color.White.copy(alpha = 0.9f),
            modifier = Modifier.size(28.dp),
        )
    }
}

@Composable
private fun PhotoBottomBar(
    photo: GalleryPhoto,
    onSeasonClick: () -> Unit,
    onShare: () -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .height(56.dp)
            .background(McColors.Card)
            .drawBehind {
                drawRect(McColors.Border, size = Size(size.width, 2.dp.toPx()))
            }
            .padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = photo.seasonNumber?.let { "Сезон $it" } ?: "Фотографии",
            style = McText.Body14,
            color = McColors.TextSecondary,
            modifier = Modifier.clickable(onClick = onSeasonClick),
        )
        McButton(
            text = "Поделиться",
            onClick = onShare,
            icon = painterResource(R.drawable.ic_share),
            modifier = Modifier.width(160.11.dp).height(40.dp),
            style = McText.Body14.copy(fontWeight = FontWeight.SemiBold),
            contentPadding = PaddingValues(horizontal = 15.2.dp, vertical = 8.dp),
        )
    }
}

@Composable
private fun MetaBlock(photo: GalleryPhoto) {
    Column(
        Modifier
            .fillMaxWidth()
            .height(74.dp)
            .background(McColors.Card)
            .drawBehind {
                drawRect(
                    McColors.Border,
                    topLeft = Offset(0f, size.height - 2.dp.toPx()),
                    size = Size(size.width, 2.dp.toPx()),
                )
            }
            .padding(horizontal = 20.dp, vertical = 16.dp),
    ) {
        Text(
            photo.authorNickname,
            style = McText.Base.copy(fontSize = 16.sp, lineHeight = 24.sp, fontWeight = FontWeight.SemiBold),
            color = McColors.Green,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            photo.seasonNumber?.let { "Сезон $it" } ?: "Без сезона",
            style = McText.Base.copy(fontSize = 12.sp, lineHeight = 16.sp),
            color = McColors.TextMuted,
            maxLines = 1,
        )
    }
}

@Composable
private fun CommentsSection(
    modifier: Modifier = Modifier,
    photoId: Long,
    state: CommentsUiState?,
    replyingTo: PhotoCommentDto?,
    message: String?,
    onRetry: () -> Unit,
    onReply: (PhotoCommentDto) -> Unit,
    onCancelReply: () -> Unit,
    onLike: (PhotoCommentDto) -> Unit,
    onOpenComposer: () -> Unit,
) {
    Column(modifier.fillMaxWidth().background(McColors.Card)) {
        Box(Modifier.fillMaxWidth().height(2.dp).background(McColors.Border))
        Box(Modifier.fillMaxWidth().height(32.dp)) {
            Text(
                text = if (state?.loaded == true) "Комментарии (${state.items.size})" else "Комментарии",
                style = McText.Body14.copy(fontWeight = FontWeight.SemiBold, letterSpacing = 0.28.sp),
                color = McColors.Text,
                modifier = Modifier.padding(start = 20.dp, top = 12.dp),
            )
        }
        Spacer(Modifier.height(8.dp))
        if (message != null) {
            Text(
                message!!,
                style = McText.Body12,
                color = McColors.Red,
                modifier = Modifier.padding(horizontal = 20.dp).padding(bottom = 4.dp),
            )
        }
        val listState = rememberLazyListState()
        val flat = remember(state?.items) { flattenComments(state?.items.orEmpty()) }
        Box(Modifier.weight(1f).fillMaxWidth()) {
            when {
                state == null || state.loading -> {
                    Text(
                        "Загрузка…",
                        style = McText.Body14,
                        color = McColors.TextMuted,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                    )
                }
                state.error != null -> {
                    Row(
                        Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text("Не удалось загрузить комментарии", style = McText.Body14, color = McColors.TextMuted)
                        Text(
                            "Повторить",
                            style = McText.Body14,
                            color = McColors.Green,
                            modifier = Modifier.clickable(onClick = onRetry),
                        )
                    }
                }
                flat.isEmpty() -> {
                    Text(
                        "Комментариев пока нет",
                        style = McText.Body14,
                        color = McColors.TextMuted,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                    )
                }
                else -> {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(flat, key = { it.item.id }) { row ->
                            CommentRow(
                                comment = row.item,
                                reply = row.reply,
                                onReply = { onReply(row.item) },
                                onLike = { onLike(row.item) },
                            )
                        }
                    }
                }
            }
        }
        if (replyingTo != null) {
            Spacer(Modifier.height(12.dp))
            ReplyBanner(
                comment = replyingTo,
                onCancel = onCancelReply,
                modifier = Modifier.padding(horizontal = 20.dp),
            )
        }
        if (replyingTo != null) {
            Spacer(Modifier.height(12.dp))
        }
        Box(
            Modifier
                .fillMaxWidth()
                .height(58.dp)
                .background(McColors.Card)
                .drawBehind {
                    drawRect(McColors.Border, size = Size(size.width, 2.dp.toPx()))
                }
                .padding(horizontal = 20.dp, vertical = 8.dp),
        ) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(40.dp)
                    .mcInset()
                    .clickable(onClick = onOpenComposer)
                    .padding(2.dp)
                    .padding(horizontal = 11.2.dp, vertical = 8.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                Text(
                    text = replyingTo?.let { "Ответить ${it.authorNickname}…" } ?: "Написать комментарий…",
                    style = McText.Body14,
                    color = McColors.TextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun ReplyBanner(
    comment: PhotoCommentDto,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier
            .fillMaxWidth()
            .height(40.dp)
            .mcInset()
            .padding(2.dp)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        PlayerHead(comment.authorSkinUrl, comment.authorNickname, 24.dp)
        Text(
            buildString {
                append("Ответ @${comment.authorNickname}")
                if (comment.text.isNotBlank()) {
                    append(": «")
                    append(comment.text.take(40))
                    if (comment.text.length > 40) append("…")
                    append("»")
                }
            },
            style = McText.Base.copy(fontSize = 12.sp, lineHeight = 16.sp),
            color = McColors.TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        Text(
            "✕",
            style = McText.Body14,
            color = McColors.TextMuted,
            modifier = Modifier.clickable(onClick = onCancel),
        )
    }
}

@Composable
private fun CommentRow(
    comment: PhotoCommentDto,
    reply: Boolean,
    onReply: () -> Unit,
    onLike: () -> Unit,
) {
    val nickColor = ProfileColors.nickColor(comment.authorNickColor)
    val frameColor = ProfileColors.frameColor(comment.authorFrame)
    Row(
        Modifier
            .fillMaxWidth()
            .padding(start = if (reply) 42.dp else 0.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            Modifier
                .padding(top = 2.dp)
                .then(
                    if (frameColor != null) Modifier.drawBehind {
                        val o = 2.dp.toPx()
                        drawRect(
                            frameColor,
                            topLeft = Offset(-o, -o),
                            size = Size(size.width + o * 2, size.height + o * 2),
                            style = Stroke(o),
                        )
                    } else Modifier
                ),
        ) {
            PlayerHead(comment.authorSkinUrl, comment.authorNickname, 32.dp)
        }
        Column(Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    comment.authorNickname,
                    style = McText.Body14.copy(fontWeight = FontWeight.Medium),
                    color = nickColor ?: McColors.Text,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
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
                Text(vkDate(comment.createdAt), style = McText.Body12, color = McColors.TextMuted)
                Text(
                    "Ответить",
                    style = McText.Body12,
                    color = McColors.TextMuted,
                    modifier = Modifier.clickable(onClick = onReply),
                )
                Spacer(Modifier.weight(1f))
                if (comment.likeCount > 0 || comment.likedByMe) {
                    Row(
                        Modifier.clickable(onClick = onLike),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            painter = painterResource(
                                if (comment.likedByMe) R.drawable.ic_heart_filled else R.drawable.ic_heart
                            ),
                            contentDescription = if (comment.likedByMe) "Убрать оценку" else "Оценить",
                            tint = if (comment.likedByMe) McColors.Red else McColors.TextMuted,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            comment.likeCount.toString(),
                            style = McText.Base.copy(fontSize = 12.sp, lineHeight = 16.sp),
                            color = if (comment.likedByMe) McColors.Red else McColors.TextMuted,
                        )
                    }
                }
            }
        }
    }
}

private fun flattenComments(items: List<PhotoCommentDto>): List<FlatComment> {
    if (items.isEmpty()) return emptyList()
    val byId = items.associateBy { it.id }
    val roots = mutableListOf<PhotoCommentDto>()
    val children = mutableMapOf<Long, MutableList<PhotoCommentDto>>()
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
    val out = mutableListOf<FlatComment>()
    for (root in roots) {
        out.add(FlatComment(root, false))
        children[root.id]?.forEach { out.add(FlatComment(it, true)) }
    }
    return out
}

@Composable
private fun CommentComposerDialog(
    title: String,
    placeholder: String,
    text: String,
    onTextChange: (String) -> Unit,
    sending: Boolean,
    error: String?,
    onClose: () -> Unit,
    onCancel: () -> Unit,
    onSend: () -> Unit,
) {
    val focusRequester = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current
    var focused by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(60)
        focusRequester.requestFocus()
        keyboard?.show()
    }
    Box(Modifier.fillMaxSize().background(Color(0xD9000000)).clickable(
        interactionSource = remember { MutableInteractionSource() },
        indication = null,
    ) { onClose() }) {
        Column(
            Modifier
                .fillMaxWidth()
                .background(McColors.BgAlt)
                .drawBehind {
                    val h = size.height
                    drawRect(
                        McColors.Border,
                        topLeft = Offset(0f, h - 2.dp.toPx()),
                        size = Size(size.width, 2.dp.toPx()),
                    )
                    drawRect(Color(0x80000000), topLeft = Offset(0f, h), size = Size(size.width, 4.dp.toPx()))
                }
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                ) {}
                .windowInsetsPadding(WindowInsets.statusBars),
        ) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .height(53.2.dp)
                    .background(McColors.CardAlt)
                    .drawBehind {
                        drawRect(McColors.PixelHi, size = Size(size.width, 2.dp.toPx()))
                        drawRect(
                            McColors.Border,
                            topLeft = Offset(0f, size.height - 2.dp.toPx()),
                            size = Size(size.width, 2.dp.toPx()),
                        )
                    }
                    .padding(horizontal = 14.4.dp, vertical = 9.6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(9.6.dp),
            ) {
                Text(
                    title.uppercase(),
                    style = McText.Head,
                    color = McColors.Text,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    "${text.length}/500",
                    style = McText.Base.copy(fontSize = 9.92.sp, lineHeight = 14.88.sp),
                    color = McColors.TextMuted,
                )
                Box(
                    Modifier
                        .size(32.dp)
                        .background(McColors.Card)
                        .border(2.dp, McColors.Border)
                        .clickable(onClick = onClose),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painterResource(R.drawable.ic_close),
                        contentDescription = "Закрыть",
                        tint = McColors.TextSecondary,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
            Column(
                Modifier
                    .padding(horizontal = 12.dp)
                    .padding(top = 12.dp, bottom = 14.dp),
            ) {
                BasicTextField(
                    value = text,
                    onValueChange = onTextChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(92.dp)
                        .focusRequester(focusRequester)
                        .onFocusChanged { focused = it.isFocused }
                        .drawBehind {
                            val bw = 2.dp.toPx()
                            if (focused) {
                                drawRect(
                                    McColors.GreenLight,
                                    topLeft = Offset(-bw, -bw),
                                    size = Size(size.width + bw * 2, size.height + bw * 2),
                                    style = Stroke(bw),
                                )
                            }
                            drawRect(McColors.BgAlt)
                            drawRect(McColors.PixelSh, Offset(bw, bw), Size(size.width - bw * 2, bw))
                            drawRect(McColors.PixelSh, Offset(bw, bw), Size(bw, size.height - bw * 2))
                            drawRect(Color(0x12FFFFFF), Offset(bw, size.height - bw * 2), Size(size.width - bw * 2, bw))
                            drawRect(Color(0x12FFFFFF), Offset(size.width - bw * 2, bw), Size(bw, size.height - bw * 2))
                            drawInsetBorder()
                        }
                        .padding(2.dp)
                        .padding(horizontal = 11.2.dp, vertical = 8.dp),
                    textStyle = McText.Base.copy(color = McColors.Text),
                    cursorBrush = SolidColor(McColors.Text),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = { onSend() }),
                    decorationBox = { inner ->
                        Box(Modifier.fillMaxSize()) {
                            if (text.isEmpty()) {
                                Text(
                                    placeholder,
                                    style = McText.Base,
                                    color = McColors.TextMuted.copy(alpha = 0.45f),
                                )
                            }
                            inner()
                        }
                    },
                )
                if (error != null) {
                    Text(
                        error,
                        style = McText.Body12,
                        color = McColors.Red,
                        modifier = Modifier.padding(top = 6.dp),
                    )
                }
                Spacer(Modifier.height(13.dp))
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    McButton(
                        text = "Отмена",
                        onClick = onCancel,
                        modifier = Modifier.width(95.42.dp).height(40.dp),
                        style = McText.Body14.copy(fontWeight = FontWeight.SemiBold),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    McButton(
                        text = if (sending) "…" else "Отправить",
                        onClick = onSend,
                        primary = true,
                        enabled = !sending && text.isNotBlank(),
                        modifier = Modifier.width(125.94.dp).height(40.dp),
                        style = McText.Body14.copy(fontWeight = FontWeight.SemiBold),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                    )
                }
            }
        }
    }
}

private val RU_SHORT_MONTH = DateTimeFormatter.ofPattern("d MMM", Locale("ru"))

private fun vkDate(ts: Long): String {
    if (ts <= 0) return ""
    val zone = ZoneId.systemDefault()
    val d = Instant.ofEpochMilli(ts).atZone(zone)
    val now = LocalDate.now(zone)
    val time = String.format(Locale.US, "%d:%02d", d.hour, d.minute)
    return when {
        d.toLocalDate() == now -> "сегодня в $time"
        d.toLocalDate() == now.minusDays(1) -> "вчера в $time"
        d.year == now.year -> "${RU_SHORT_MONTH.format(d).replace(".", "")} в $time"
        else -> "${RU_SHORT_MONTH.format(d).replace(".", "")} ${d.year} в $time"
    }
}
