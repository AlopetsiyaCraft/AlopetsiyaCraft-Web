package ru.alopetsiyacraft.app.ui.profile

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import ru.alopetsiyacraft.app.R
import ru.alopetsiyacraft.app.core.net.AudioTrackDto
import ru.alopetsiyacraft.app.core.net.MobileProfileDto
import ru.alopetsiyacraft.app.ui.LocalAppContainer
import ru.alopetsiyacraft.app.ui.components.McButton
import ru.alopetsiyacraft.app.ui.components.McButtonSurface
import ru.alopetsiyacraft.app.ui.components.McErrorState
import ru.alopetsiyacraft.app.ui.components.mcInset
import ru.alopetsiyacraft.app.ui.components.mcSurface
import ru.alopetsiyacraft.app.ui.theme.McColors
import ru.alopetsiyacraft.app.ui.theme.McText
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private data class DiscUiState(
    val state: String = "idle",
    val error: String? = null,
)

private val TRACK_DATE = DateTimeFormatter.ofPattern("dd.MM.yyyy")

@Composable
fun ProfileMusicTab(
    profile: MobileProfileDto,
    refreshToken: Int = 0,
    onRequestUpload: () -> Unit = {},
) {
    val app = LocalAppContainer.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var tracks by remember(profile.nickname) { mutableStateOf<List<AudioTrackDto>>(emptyList()) }
    var loading by remember(profile.nickname) { mutableStateOf(true) }
    var error by remember(profile.nickname) { mutableStateOf<String?>(null) }
    var activeId by remember { mutableStateOf<Long?>(null) }
    var playing by remember { mutableStateOf(false) }
    var durationSeconds by remember { mutableStateOf<Int?>(null) }
    var mediaError by remember { mutableStateOf<String?>(null) }
    var player by remember { mutableStateOf<MediaPlayer?>(null) }
    var query by remember { mutableStateOf("") }
    var actionMessage by remember { mutableStateOf<String?>(null) }
    var deleteTarget by remember { mutableStateOf<AudioTrackDto?>(null) }
    var deleting by remember { mutableStateOf(false) }
    val discStates = remember { mutableStateMapOf<Long, DiscUiState>() }

    fun releasePlayer() {
        runCatching { player?.stop() }
        runCatching { player?.release() }
        player = null
    }

    fun load() {
        loading = true
        error = null
        scope.launch {
            runCatching {
                if (profile.isOwn) app?.api?.getMyAudio() ?: emptyList()
                else app?.api?.getAudio(profile.nickname) ?: emptyList()
            }.onSuccess {
                tracks = it
                loading = false
            }.onFailure {
                error = it.message ?: "Не удалось загрузить список аудио"
                loading = false
            }
        }
    }

    LaunchedEffect(profile.nickname, refreshToken) { load() }

    DisposableEffect(Unit) {
        onDispose {
            releasePlayer()
            activeId = null
            playing = false
        }
    }

    fun toggle(track: AudioTrackDto) {
        val current = player
        if (activeId == track.id && current != null) {
            if (playing) {
                runCatching { current.pause() }
                playing = false
            } else {
                runCatching { current.start() }
                playing = true
            }
            return
        }
        releasePlayer()
        activeId = track.id
        playing = true
        durationSeconds = null
        mediaError = null
        val absolute = app?.resolveUrl(track.url)
        if (absolute.isNullOrBlank()) {
            mediaError = "Не удалось воспроизвести трек"
            playing = false
            return
        }
        val mp = MediaPlayer()
        player = mp
        runCatching {
            mp.setAudioAttributes(
                AudioAttributes.Builder()
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .build()
            )
            mp.setDataSource(absolute)
            mp.setOnPreparedListener { prepared ->
                durationSeconds = (prepared.duration / 1000).takeIf { it > 0 }
                prepared.start()
                playing = true
            }
            mp.setOnCompletionListener { playing = false }
            mp.setOnErrorListener { _, _, _ ->
                playing = false
                mediaError = "Не удалось воспроизвести трек"
                true
            }
            mp.prepareAsync()
        }.onFailure {
            playing = false
            mediaError = it.message ?: "Не удалось воспроизвести трек"
            releasePlayer()
        }
    }

    fun makeDisc(track: AudioTrackDto) {
        if (discStates[track.id]?.state == "pending") return
        discStates[track.id] = DiscUiState("pending")
        actionMessage = null
        scope.launch {
            runCatching {
                val request = app?.api?.requestDisc(track.id) ?: error("Нет соединения")
                var done = false
                var failure: String? = null
                for (attempt in 0 until 30) {
                    delay(2000)
                    val status = app?.api?.getDiscStatus(request.requestId)
                    if (status?.status == "done") {
                        done = true
                        break
                    }
                    if (status?.status == "failed") {
                        failure = status.error ?: "Не удалось выдать пластинку"
                        break
                    }
                }
                if (!done && failure == null) {
                    failure = "Сервер не ответил за минуту. Попробуй ещё раз, когда будешь онлайн в игре."
                }
                if (failure != null) error(failure)
                "Пластинка выдана!"
            }.onSuccess {
                discStates[track.id] = DiscUiState("done")
                actionMessage = it
            }.onFailure {
                discStates[track.id] = DiscUiState("failed", it.message)
                actionMessage = it.message ?: "Не удалось выдать пластинку"
            }
        }
    }

    fun confirmDelete() {
        val track = deleteTarget ?: return
        deleting = true
        actionMessage = null
        scope.launch {
            runCatching { app?.api?.deleteAudio(track.id) ?: error("Нет соединения") }
                .onSuccess {
                    if (activeId == track.id) {
                        releasePlayer()
                        activeId = null
                        playing = false
                    }
                    deleteTarget = null
                    actionMessage = "Трек удалён"
                    load()
                }
                .onFailure {
                    actionMessage = it.message ?: "Не удалось удалить трек"
                }
            deleting = false
        }
    }

    val filtered = remember(tracks, query) {
        val q = query.trim().lowercase(Locale.ROOT)
        if (q.isEmpty()) tracks
        else tracks.filter {
            it.title.lowercase(Locale.ROOT).contains(q) ||
                (it.artist?.lowercase(Locale.ROOT)?.contains(q) == true)
        }
    }

    val titleShadow = Shadow(
        color = Color(0x8C000000),
        offset = Offset(
            with(LocalDensity.current) { 3.dp.toPx() },
            with(LocalDensity.current) { 3.dp.toPx() },
        ),
    )

    Column(Modifier.fillMaxWidth()) {
        Box(Modifier.fillMaxWidth().height(25.dp), contentAlignment = Alignment.CenterStart) {
            Row {
                Text(
                    if (profile.isOwn) "МОИ АУДИО" else "АУДИО: ",
                    style = McText.Base.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp,
                        lineHeight = 22.8.sp,
                        letterSpacing = 0.96.sp,
                        shadow = titleShadow,
                    ),
                    color = McColors.Text,
                    maxLines = 1,
                    modifier = Modifier.alignByBaseline(),
                )
                if (!profile.isOwn) {
                    Text(
                        profile.nickname.uppercase(Locale.ROOT),
                        style = McText.Base.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 24.sp,
                            lineHeight = 22.8.sp,
                            letterSpacing = 0.96.sp,
                            shadow = titleShadow,
                        ),
                        color = McColors.Green,
                        maxLines = 1,
                        modifier = Modifier.alignByBaseline(),
                    )
                }
                Spacer(Modifier.width(8.dp))
                Text(
                    "(${tracks.size})",
                    style = McText.Body14,
                    color = McColors.TextMuted,
                    maxLines = 1,
                    modifier = Modifier.alignByBaseline(),
                )
            }
        }

        if (profile.isOwn) {
            Spacer(Modifier.height(4.dp))
            Box(Modifier.fillMaxWidth().height(120.dp)) {
                Text(
                    "Нажимай «Загрузить песню» — внутри выбери песню (.mp3) и фото обложки: " +
                        "обложка кадрируется в квадрате 1:1 (на сайте — обычная фотка), а на " +
                        "пластинке в игре станет пиксельной (16×16).",
                    style = McText.Body14,
                    color = McColors.TextSecondary,
                    maxLines = 6,
                )
            }
            Spacer(Modifier.height(16.dp))
            SearchUploadRow(
                query = query,
                onQueryChange = { query = it },
                onUpload = onRequestUpload,
            )
            Spacer(Modifier.height(16.dp))
        } else {
            Spacer(Modifier.height(16.dp))
        }

        when {
            loading -> Box(
                Modifier.fillMaxWidth().mcInset().padding(vertical = 32.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text("Загрузка…", style = McText.Body14, color = McColors.TextMuted)
            }
            error != null -> McErrorState(
                text = error ?: "Не удалось загрузить список аудио",
                onRetry = { load() },
            )
            tracks.isEmpty() -> Box(
                if (profile.isOwn) Modifier.fillMaxWidth().height(124.dp).mcInset()
                else Modifier.fillMaxWidth().mcInset().padding(vertical = 40.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    if (profile.isOwn) "Пока пусто. Нажми «Загрузить песню» и добавь первую!"
                    else "У этого игрока пока нет аудио.",
                    style = McText.Body14,
                    color = McColors.TextMuted,
                    textAlign = TextAlign.Center,
                )
            }
            filtered.isEmpty() -> Box(
                Modifier.fillMaxWidth().height(124.dp).mcInset(),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    "Ничего не найдено по запросу «${query.trim()}».",
                    style = McText.Body14,
                    color = McColors.TextMuted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 12.dp),
                )
            }
            else -> {
                Box(Modifier.fillMaxWidth().mcSurface()) {
                    Column(Modifier.padding(2.dp)) {
                        filtered.forEachIndexed { index, track ->
                            if (profile.isOwn) {
                                OwnerMusicRow(
                                    index = index,
                                    track = track,
                                    active = activeId == track.id,
                                    playing = activeId == track.id && playing,
                                    durationSeconds = if (activeId == track.id) durationSeconds else null,
                                    discState = discStates[track.id],
                                    onClick = { toggle(track) },
                                    onDisc = { makeDisc(track) },
                                    onDelete = { deleteTarget = track },
                                )
                            } else {
                                MusicRow(
                                    index = index,
                                    track = track,
                                    active = activeId == track.id,
                                    playing = activeId == track.id && playing,
                                    durationSeconds = if (activeId == track.id) durationSeconds else null,
                                    onClick = { toggle(track) },
                                )
                            }
                            if (index != filtered.lastIndex) {
                                Box(Modifier.fillMaxWidth().height(1.dp).background(McColors.Border))
                            }
                        }
                    }
                }
            }
        }

        mediaError?.let {
            Spacer(Modifier.height(10.dp))
            Text(it, style = McText.Body14, color = McColors.Red)
        }
        if (profile.isOwn) {
            actionMessage?.let {
                Spacer(Modifier.height(10.dp))
                Text(
                    it,
                    style = McText.Body14,
                    color = if (it.contains("не удалось", true) || it.contains("недостаточно", true)) {
                        McColors.Red
                    } else {
                        McColors.TextSecondary
                    },
                )
            }
        }
    }

    if (deleteTarget != null) {
        val track = deleteTarget!!
        AlertDialog(
            onDismissRequest = { if (!deleting) deleteTarget = null },
            containerColor = McColors.Card,
            title = { Text("Удалить трек?", style = McText.Body14, color = McColors.Text) },
            text = {
                Text(
                    "Удалить «${track.title}»? Это действие нельзя отменить.",
                    style = McText.Body12,
                    color = McColors.TextMuted,
                )
            },
            confirmButton = {
                TextButton(onClick = { confirmDelete() }, enabled = !deleting) {
                    Text(if (deleting) "Удаляем…" else "Удалить", color = McColors.Red)
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteTarget = null }, enabled = !deleting) {
                    Text("Отмена", color = McColors.TextMuted)
                }
            },
        )
    }
}

@Composable
private fun SearchUploadRow(
    query: String,
    onQueryChange: (String) -> Unit,
    onUpload: () -> Unit,
) {
    Row(
        Modifier.fillMaxWidth().height(42.84.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .width(144.02.dp)
                .height(42.84.dp)
                .mcInset()
                .padding(start = 36.dp, end = 8.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            Icon(
                painterResource(R.drawable.ic_search),
                contentDescription = null,
                tint = McColors.TextMuted,
                modifier = Modifier.size(16.dp).align(Alignment.CenterStart).offset(x = (-24).dp),
            )
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                textStyle = McText.Base.copy(fontSize = 16.sp, lineHeight = 22.857.sp, color = McColors.Text),
                cursorBrush = SolidColor(McColors.Text),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text, imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = {}),
                decorationBox = { inner ->
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.CenterStart) {
                        if (query.isEmpty()) {
                            Text(
                                "Поиск по своим песням…",
                                style = McText.Base.copy(fontSize = 16.sp, lineHeight = 22.857.sp),
                                color = McColors.TextMuted.copy(alpha = 0.45f),
                                maxLines = 1,
                            )
                        }
                        inner()
                    }
                },
            )
        }
        McButton(
            text = "Загрузить песню",
            onClick = onUpload,
            primary = true,
            modifier = Modifier.width(186.98.dp).height(40.dp),
            style = McText.Body14.copy(fontWeight = FontWeight.SemiBold),
            contentPadding = PaddingValues(horizontal = 15.2.dp, vertical = 8.dp),
        )
    }
}

/* ------------------------------------------------------------------ */
/* Rows                                                                */
/* ------------------------------------------------------------------ */

@Composable
private fun OwnerMusicRow(
    index: Int,
    track: AudioTrackDto,
    active: Boolean,
    playing: Boolean,
    durationSeconds: Int?,
    discState: DiscUiState?,
    onClick: () -> Unit,
    onDisc: () -> Unit,
    onDelete: () -> Unit,
) {
    Column(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(start = 12.dp, end = 12.dp, top = 12.dp, bottom = 12.dp),
    ) {
        Row(
            Modifier.fillMaxWidth().height(36.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top,
        ) {
            MusicNumber(index)
            MusicPlayButton(active, playing, onClick)
            MusicCover(track)
            MusicText(track, index == 0, durationSeconds)
        }
        Spacer(Modifier.height(8.dp))
        Row(
            Modifier.fillMaxWidth().height(36.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Spacer(Modifier.weight(1f))
            when (discState?.state) {
                "done" -> Text(
                    "Пластинка выдана!",
                    style = McText.Body12,
                    color = McColors.GreenLight,
                    maxLines = 1,
                )
                "pending" -> Text(
                    "Выдаём…",
                    style = McText.Body12,
                    color = McColors.TextMuted,
                    maxLines = 1,
                )
                else -> McButton(
                    text = "💿 Пластинка",
                    onClick = onDisc,
                    primary = true,
                    modifier = Modifier.height(32.dp),
                    style = McText.Body12.copy(fontWeight = FontWeight.SemiBold),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                )
            }
            Box(
                Modifier
                    .size(36.dp)
                    .mcSurface(flat = true)
                    .clickable(onClick = onDelete),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painterResource(R.drawable.ic_delete),
                    contentDescription = "Удалить",
                    tint = McColors.TextMuted,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}

@Composable
private fun MusicRow(
    index: Int,
    track: AudioTrackDto,
    active: Boolean,
    playing: Boolean,
    durationSeconds: Int?,
    onClick: () -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .height(68.dp)
            .clickable(onClick = onClick)
            .padding(start = 12.dp, end = 12.dp, top = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top,
    ) {
        MusicNumber(index)
        MusicPlayButton(active, playing, onClick)
        MusicCover(track)
        MusicText(track, index == 0, durationSeconds)
    }
}

@Composable
private fun MusicNumber(index: Int) {
    Box(Modifier.width(20.dp).height(36.dp), contentAlignment = Alignment.Center) {
        Text(
            (index + 1).toString(),
            style = McText.Body12,
            color = McColors.TextMuted,
            textAlign = TextAlign.End,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun MusicPlayButton(active: Boolean, playing: Boolean, onClick: () -> Unit) {
    McButtonSurface(
        onClick = onClick,
        primary = active,
        modifier = Modifier.size(36.dp),
        contentPadding = PaddingValues(0.dp),
    ) {
        Icon(
            painterResource(if (playing) R.drawable.ic_pause else R.drawable.ic_play),
            contentDescription = if (playing) "Пауза" else "Слушать",
            tint = if (active) McColors.GreenInk else McColors.Text,
            modifier = Modifier.size(16.dp),
        )
    }
}

@Composable
private fun MusicCover(track: AudioTrackDto) {
    val app = LocalAppContainer.current
    val context = LocalContext.current
    val cover = track.coverThumbUrl ?: track.coverUrl
    val coverRequest = remember(track.id, cover) {
        ImageRequest.Builder(context)
            .data(app?.resolveUrl(cover))
            .crossfade(false)
            .build()
    }
    Box(
        Modifier
            .size(36.dp)
            .background(McColors.Bubble)
            .border(2.dp, McColors.Border),
        contentAlignment = Alignment.Center,
    ) {
        if (!cover.isNullOrBlank()) {
            AsyncImage(
                model = coverRequest,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize().padding(2.dp),
            )
        } else {
            Icon(
                painterResource(R.drawable.ic_music),
                contentDescription = null,
                tint = McColors.GreenLight,
                modifier = Modifier.size(16.dp),
            )
        }
    }
}

@Composable
private fun RowScope.MusicText(track: AudioTrackDto, newest: Boolean, durationSeconds: Int?) {
    Column(Modifier.weight(1f).height(36.dp)) {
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
            audioMeta(track, newest, durationSeconds),
            style = McText.Body12,
            color = McColors.TextMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

private fun audioMeta(track: AudioTrackDto, newest: Boolean, durationSeconds: Int?): String {
    val parts = mutableListOf(formatAudioSize(track.size))
    if (durationSeconds != null) parts += formatDuration(durationSeconds)
    if (newest) parts += "недавно"
    return parts.joinToString(" · ")
}

private fun formatAudioSize(bytes: Long): String =
    if (bytes >= 1024L * 1024L) {
        String.format(Locale.US, "%.1f МБ", bytes / 1024.0 / 1024.0)
    } else {
        "${maxOf(1L, Math.round(bytes / 1024.0))} КБ"
    }

private fun formatDuration(seconds: Int): String =
    "${seconds / 60}:${(seconds % 60).toString().padStart(2, '0')}"
