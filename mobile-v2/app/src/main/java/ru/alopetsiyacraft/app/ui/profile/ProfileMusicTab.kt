package ru.alopetsiyacraft.app.ui.profile

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import ru.alopetsiyacraft.app.R
import ru.alopetsiyacraft.app.core.net.AudioTrackDto
import ru.alopetsiyacraft.app.core.net.MobileProfileDto
import ru.alopetsiyacraft.app.ui.LocalAppContainer
import ru.alopetsiyacraft.app.ui.components.McButtonSurface
import ru.alopetsiyacraft.app.ui.components.McErrorState
import ru.alopetsiyacraft.app.ui.components.mcInset
import ru.alopetsiyacraft.app.ui.components.mcSurface
import ru.alopetsiyacraft.app.ui.theme.McColors
import ru.alopetsiyacraft.app.ui.theme.McText
import java.util.Locale
import kotlinx.coroutines.launch

@Composable
fun ProfileMusicTab(
    profile: MobileProfileDto,
) {
    val app = LocalAppContainer.current
    val context = LocalContext.current
    var tracks by remember(profile.nickname) { mutableStateOf<List<AudioTrackDto>>(emptyList()) }
    var loading by remember(profile.nickname) { mutableStateOf(true) }
    var error by remember(profile.nickname) { mutableStateOf<String?>(null) }
    var activeId by remember { mutableStateOf<Long?>(null) }
    var playing by remember { mutableStateOf(false) }
    var durationSeconds by remember { mutableStateOf<Int?>(null) }
    var mediaError by remember { mutableStateOf<String?>(null) }
    var player by remember { mutableStateOf<MediaPlayer?>(null) }
    val scope = rememberCoroutineScope()

    fun releasePlayer() {
        runCatching { player?.stop() }
        runCatching { player?.release() }
        player = null
    }

    fun load() {
        loading = true
        error = null
        // Load through the same API client so the configured origin/cookies
        // are used; audio files themselves are public.
        scope.launch {
            runCatching { app?.api?.getAudio(profile.nickname) ?: emptyList() }
                .onSuccess { tracks = it; loading = false }
                .onFailure { error = it.message ?: "Не удалось загрузить список аудио"; loading = false }
        }
    }

    LaunchedEffect(profile.nickname) { load() }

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
        Spacer(Modifier.height(16.dp))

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
                Modifier.fillMaxWidth().mcInset().padding(vertical = 40.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    if (profile.isOwn) "У вас пока нет аудио." else "У этого игрока пока нет аудио.",
                    style = McText.Body14,
                    color = McColors.TextMuted,
                    textAlign = TextAlign.Center,
                )
            }
            else -> {
                Box(Modifier.fillMaxWidth().mcSurface()) {
                    Column(Modifier.padding(2.dp)) {
                        tracks.forEachIndexed { index, track ->
                            MusicRow(
                                index = index,
                                track = track,
                                active = activeId == track.id,
                                playing = activeId == track.id && playing,
                                durationSeconds = if (activeId == track.id) durationSeconds else null,
                                onClick = { toggle(track) },
                            )
                            if (index != tracks.lastIndex) {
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
    val app = LocalAppContainer.current
    val context = LocalContext.current
    val cover = track.coverThumbUrl ?: track.coverUrl
    val coverRequest = remember(track.id, cover) {
        ImageRequest.Builder(context)
            .data(app?.resolveUrl(cover))
            .crossfade(false)
            .build()
    }
    Row(
        Modifier
            .fillMaxWidth()
            .height(68.dp)
            .clickable(onClick = onClick)
            .padding(start = 12.dp, end = 12.dp, top = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Box(Modifier.width(20.dp).height(36.dp), contentAlignment = Alignment.Center) {
            Text(
                (index + 1).toString(),
                style = McText.Body12,
                color = McColors.TextMuted,
                textAlign = TextAlign.End,
                modifier = Modifier.fillMaxWidth(),
            )
        }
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
                audioMeta(track, index == 0, durationSeconds),
                style = McText.Body12,
                color = McColors.TextMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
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
