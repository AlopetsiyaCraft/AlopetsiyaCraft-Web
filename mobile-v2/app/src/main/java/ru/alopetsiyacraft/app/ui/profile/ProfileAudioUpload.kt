package ru.alopetsiyacraft.app.ui.profile

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Handler
import android.os.Looper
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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import kotlinx.coroutines.launch
import ru.alopetsiyacraft.app.R
import ru.alopetsiyacraft.app.ui.LocalAppContainer
import ru.alopetsiyacraft.app.ui.components.McButton
import ru.alopetsiyacraft.app.ui.components.McButtonSurface
import ru.alopetsiyacraft.app.ui.components.mcInset
import ru.alopetsiyacraft.app.ui.components.mcSurface
import ru.alopetsiyacraft.app.ui.theme.McColors
import ru.alopetsiyacraft.app.ui.theme.McText
import java.io.File

private const val MAX_AUDIO_BYTES = 15L * 1024L * 1024L

private data class PickedAudio(val file: File, val name: String, val mime: String)

@Composable
fun AudioUploadOverlay(
    onClose: () -> Unit,
    onUploaded: () -> Unit,
) {
    val api = LocalAppContainer.current?.api
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val main = remember { Handler(Looper.getMainLooper()) }
    var audio by remember { mutableStateOf<PickedAudio?>(null) }
    var cover by remember { mutableStateOf<File?>(null) }
    var uploading by remember { mutableStateOf(false) }
    var progress by remember { mutableStateOf(0f) }
    var error by remember { mutableStateOf<String?>(null) }

    fun close() {
        if (!uploading) onClose()
    }

    DisposableEffect(Unit) {
        onDispose {
            audio?.file?.delete()
            cover?.delete()
        }
    }

    val audioPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        runCatching { copyPickedAudio(context, uri) }
            .onSuccess { picked ->
                audio?.file?.delete()
                audio = picked
                error = null
            }
            .onFailure { error = it.message ?: "Не удалось выбрать файл" }
    }

    val coverPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        runCatching { cropSquareCover(context, uri) }
            .onSuccess { picked ->
                cover?.delete()
                cover = picked
                error = null
            }
            .onFailure { error = it.message ?: "Фото должно быть картинкой" }
    }

    fun upload() {
        val selectedAudio = audio
        if (selectedAudio == null) {
            error = "Сначала выбери файл песни (.mp3)"
            return
        }
        val selectedCover = cover
        if (selectedCover == null) {
            error = "Выбери фото и кадрируй его в квадрате 1:1 — обложка обязательна"
            return
        }
        uploading = true
        progress = 0f
        error = null
        scope.launch {
            runCatching {
                api?.uploadAudio(
                    file = selectedAudio.file,
                    fileName = selectedAudio.name,
                    mime = selectedAudio.mime,
                    cover = selectedCover,
                    coverName = "cover.png",
                    onProgress = { value -> main.post { progress = value } },
                ) ?: error("Нет соединения")
            }.onSuccess {
                selectedAudio.file.delete()
                selectedCover.delete()
                audio = null
                cover = null
                uploading = false
                onUploaded()
            }.onFailure {
                uploading = false
                error = it.message ?: "Ошибка загрузки"
            }
        }
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(Color(0xB3000000))
            .clickable(onClick = ::close),
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(top = 191.41.dp)
                .heightIn(min = 269.19.dp)
                .mcSurface()
                .clickable(onClick = {}),
        ) {
            Column(Modifier.fillMaxWidth().padding(2.dp)) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .height(53.19.dp)
                        .background(McColors.CardAlt)
                        .padding(horizontal = 14.4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        "ЗАГРУЗИТЬ ПЕСНЮ",
                        style = McText.Base.copy(
                            fontSize = 16.sp,
                            lineHeight = 24.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = McColors.Text,
                        maxLines = 1,
                        modifier = Modifier.weight(1f),
                    )
                    Box(
                        Modifier
                            .size(32.dp)
                            .mcSurface(flat = true)
                            .clickable(enabled = !uploading, onClick = ::close),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("✕", style = McText.Body14, color = McColors.TextMuted)
                    }
                }
                Column(
                    Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 18.dp),
                ) {
                    Text(
                        "1. Песня (.mp3)",
                        style = McText.Body12,
                        color = McColors.TextMuted,
                    )
                    Spacer(Modifier.height(4.dp))
                    Row(
                        Modifier.fillMaxWidth().height(32.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        McButton(
                            text = "Выбрать файл",
                            onClick = { audioPicker.launch("audio/*") },
                            modifier = Modifier.height(32.dp),
                            style = McText.Body12.copy(fontWeight = FontWeight.SemiBold),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        )
                        Text(
                            audio?.let { "${it.name} · ${formatUploadSize(it.file.length())}" }
                                ?: "Файл не выбран",
                            style = McText.Body12,
                            color = McColors.TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(
                        "2. Фото обложки (любой формат)",
                        style = McText.Body12,
                        color = McColors.TextMuted,
                    )
                    Spacer(Modifier.height(4.dp))
                    Row(
                        Modifier.fillMaxWidth().height(40.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        McButton(
                            text = if (cover == null) "Выбрать фото" else "Обложка готова ✓",
                            onClick = { coverPicker.launch("image/*") },
                            modifier = Modifier.height(40.dp),
                            style = McText.Body14.copy(fontWeight = FontWeight.SemiBold),
                            contentPadding = PaddingValues(horizontal = 15.2.dp, vertical = 8.dp),
                        )
                    }
                    cover?.let { file ->
                        Spacer(Modifier.height(8.dp))
                        Row(
                            Modifier.fillMaxWidth().height(64.dp),
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Box(
                                Modifier
                                    .size(64.dp)
                                    .border(2.dp, McColors.Border)
                                    .background(McColors.Bubble),
                            ) {
                                AsyncImage(
                                    model = file,
                                    contentDescription = "Превью обложки",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize().padding(2.dp),
                                )
                            }
                            Box(
                                Modifier
                                    .size(32.dp)
                                    .clickable {
                                        file.delete()
                                        cover = null
                                        error = null
                                    },
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    "✕",
                                    style = McText.Body14,
                                    color = McColors.TextMuted,
                                )
                            }
                        }
                    }
                    if (error != null) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            error ?: "",
                            style = McText.Body14,
                            color = McColors.Red,
                            maxLines = 2,
                        )
                    }
                    if (uploading) {
                        Spacer(Modifier.height(8.dp))
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .border(1.dp, McColors.Border)
                                .background(McColors.Bg),
                        ) {
                            Box(
                                Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(progress.coerceIn(0f, 1f))
                                    .background(McColors.GreenLight),
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(
                        Modifier.fillMaxWidth().height(44.dp),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        McButton(
                            text = "Отмена",
                            onClick = ::close,
                            enabled = !uploading,
                            modifier = Modifier.width(95.42.dp).height(40.dp),
                            style = McText.Body14.copy(fontWeight = FontWeight.SemiBold),
                            contentPadding = PaddingValues(horizontal = 15.2.dp, vertical = 8.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        McButton(
                            text = if (uploading) "Загружаем…" else "Загрузить",
                            onClick = { upload() },
                            primary = true,
                            enabled = audio != null && cover != null && !uploading,
                            modifier = Modifier.width(125.94.dp).height(40.dp),
                            style = McText.Body14.copy(fontWeight = FontWeight.SemiBold),
                            contentPadding = PaddingValues(horizontal = 15.2.dp, vertical = 8.dp),
                        )
                    }
                }
            }
        }
    }
}

private fun formatUploadSize(bytes: Long): String =
    if (bytes >= 1024L * 1024L) {
        String.format(java.util.Locale.US, "%.1f МБ", bytes / 1024.0 / 1024.0)
    } else {
        "${maxOf(1L, Math.round(bytes / 1024.0))} КБ"
    }

private fun copyPickedAudio(context: Context, uri: Uri): PickedAudio {
    var displayName = "track.mp3"
    var size = -1L
    context.contentResolver.query(
        uri,
        arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE),
        null,
        null,
        null,
    )?.use { cursor ->
        if (cursor.moveToFirst()) {
            val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
            if (nameIndex >= 0) cursor.getString(nameIndex)?.let { displayName = it }
            if (sizeIndex >= 0 && !cursor.isNull(sizeIndex)) size = cursor.getLong(sizeIndex)
        }
    }
    if (!displayName.lowercase(java.util.Locale.ROOT).endsWith(".mp3")) {
        throw IllegalArgumentException("Только файлы .mp3")
    }
    if (size > MAX_AUDIO_BYTES) {
        throw IllegalArgumentException("Файл больше 15 МБ")
    }
    val safeName = displayName.replace(Regex("[^A-Za-z0-9._-]"), "_")
    val file = File(context.cacheDir, "audio-upload-${System.currentTimeMillis()}-$safeName")
    val input = context.contentResolver.openInputStream(uri)
        ?: throw IllegalArgumentException("Не удалось открыть файл")
    input.use { source ->
        file.outputStream().use { target -> source.copyTo(target) }
    }
    if (file.length() > MAX_AUDIO_BYTES) {
        file.delete()
        throw IllegalArgumentException("Файл больше 15 МБ")
    }
    return PickedAudio(
        file = file,
        name = displayName,
        mime = context.contentResolver.getType(uri) ?: "audio/mpeg",
    )
}

private fun cropSquareCover(context: Context, uri: Uri): File {
    val mime = context.contentResolver.getType(uri)
    if (mime != null && !mime.startsWith("image/")) {
        throw IllegalArgumentException("Фото должно быть картинкой")
    }
    val input = context.contentResolver.openInputStream(uri)
        ?: throw IllegalArgumentException("Фото должно быть картинкой")
    val bitmap = input.use { BitmapFactory.decodeStream(it) }
        ?: throw IllegalArgumentException("Фото должно быть картинкой")
    val side = minOf(bitmap.width, bitmap.height)
    if (side <= 0) {
        bitmap.recycle()
        throw IllegalArgumentException("Фото должно быть картинкой")
    }
    val square = Bitmap.createBitmap(
        bitmap,
        (bitmap.width - side) / 2,
        (bitmap.height - side) / 2,
        side,
        side,
    )
    val scaled = if (side > 512) {
        Bitmap.createScaledBitmap(square, 512, 512, true)
    } else {
        square
    }
    val file = File(context.cacheDir, "audio-cover-${System.currentTimeMillis()}.png")
    file.outputStream().use { out ->
        scaled.compress(Bitmap.CompressFormat.PNG, 100, out)
    }
    if (scaled !== square) scaled.recycle()
    if (square !== bitmap) square.recycle()
    bitmap.recycle()
    if (file.length() <= 0L) {
        file.delete()
        throw IllegalArgumentException("Фото должно быть картинкой")
    }
    return file
}
