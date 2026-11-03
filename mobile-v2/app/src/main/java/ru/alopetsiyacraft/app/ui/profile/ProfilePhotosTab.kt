package ru.alopetsiyacraft.app.ui.profile

import android.content.Context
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
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import kotlinx.coroutines.launch
import ru.alopetsiyacraft.app.R
import ru.alopetsiyacraft.app.core.net.AlbumDto
import ru.alopetsiyacraft.app.core.net.PhotoDto
import ru.alopetsiyacraft.app.core.net.SeasonDto
import ru.alopetsiyacraft.app.ui.LocalAppContainer
import ru.alopetsiyacraft.app.ui.components.McButton
import ru.alopetsiyacraft.app.ui.components.McButtonSurface
import ru.alopetsiyacraft.app.ui.components.McPanelHead
import ru.alopetsiyacraft.app.ui.components.mcInset
import ru.alopetsiyacraft.app.ui.components.mcSurface
import ru.alopetsiyacraft.app.ui.theme.McColors
import ru.alopetsiyacraft.app.ui.theme.McText
import java.io.File
import java.util.Locale

private const val ALBUM_FILTER_NONE = -1L

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfilePhotosTab(
    profile: ru.alopetsiyacraft.app.core.net.MobileProfileDto,
    vm: ProfileViewModel,
    onOpenPhoto: (List<PhotoDto>, Int) -> Unit,
) {
    val api = LocalAppContainer.current?.api
    val scope = rememberCoroutineScope()
    var photos by remember(profile.id) { mutableStateOf<List<PhotoDto>>(emptyList()) }
    var albums by remember(profile.id) { mutableStateOf<List<AlbumDto>>(emptyList()) }
    var loading by remember(profile.id) { mutableStateOf(true) }
    var error by remember(profile.id) { mutableStateOf<String?>(null) }
    var filter by remember(profile.id) { mutableStateOf<Long?>(null) }
    var seasons by remember { mutableStateOf(vm.seasons) }

    fun refresh() {
        loading = true
        error = null
        scope.launch {
            runCatching {
                val p = api?.getPhotos(limit = 200, userId = profile.id) ?: emptyList()
                val a = api?.getAlbums(profile.id) ?: emptyList()
                p to a
            }.onSuccess { (p, a) ->
                photos = p
                albums = a
                if (filter != null && filter != ALBUM_FILTER_NONE && a.none { it.id == filter }) {
                    filter = null
                }
                loading = false
            }.onFailure {
                error = it.message ?: "Не удалось загрузить фото"
                loading = false
            }
        }
    }

    fun refreshAlbums() {
        scope.launch {
            runCatching { api?.getAlbums(profile.id) ?: emptyList() }
                .onSuccess { a ->
                    albums = a
                    if (filter != null && filter != ALBUM_FILTER_NONE && a.none { it.id == filter }) {
                        filter = null
                    }
                }
        }
    }

    LaunchedEffect(profile.id, profile.isOwn) {
        if (seasons.isEmpty()) {
            runCatching { api?.getSeasons() ?: emptyList() }.onSuccess { seasons = it }
        }
        refresh()
    }

    val filtered = when (filter) {
        null -> photos
        ALBUM_FILTER_NONE -> photos.filter { it.albumId == null }
        else -> photos.filter { it.albumId == filter }
    }

    val chips = buildList {
        add(null to "Все фото (${photos.size})")
        if (photos.any { it.albumId == null }) add(ALBUM_FILTER_NONE to "Без альбома")
        albums.forEach { add(it.id to "${it.name} (${it.photoCount})") }
    }

    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        if (profile.isOwn) {
            PhotoUploadPanel(
                seasons = seasons,
                albums = albums,
                onUploaded = { refresh() },
            )
            PhotoAlbumsPanel(
                albums = albums,
                onChanged = { refreshAlbums() },
            )
        }

        if (chips.size > 1) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                chips.forEach { (key, label) ->
                    PhotoFilterChip(
                        label = label,
                        active = filter == key,
                        onClick = { filter = key },
                    )
                }
            }
        }

        when {
            loading -> Box(
                Modifier.fillMaxWidth().mcInset().padding(vertical = 32.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text("Загрузка…", style = McText.Body14, color = McColors.TextMuted)
            }
            error != null -> Box(
                Modifier.fillMaxWidth().mcInset().padding(vertical = 24.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(error ?: "Не удалось загрузить фото", style = McText.Body14, color = McColors.Red)
                    Spacer(Modifier.height(12.dp))
                    McButton(text = "Повторить", onClick = { refresh() })
                }
            }
            filtered.isEmpty() -> {
                if (profile.isOwn) {
                    Box(
                        Modifier.fillMaxWidth().height(124.dp).mcInset(),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            "Пока нет фото. Загрузи первое — не забудь выбрать сезон!",
                            style = McText.Body14,
                            color = McColors.TextMuted,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 16.dp),
                        )
                    }
                } else {
                    Box(
                        Modifier.fillMaxWidth().height(104.dp).mcInset(),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            "У этого игрока пока нет фото.",
                            style = McText.Body14,
                            color = McColors.TextMuted,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
            else -> PhotoGrid(
                photos = filtered,
                onOpen = { index -> onOpenPhoto(filtered, index) },
            )
        }
    }
}

/* ------------------------------------------------------------------ */
/* Upload panel                                                       */
/* ------------------------------------------------------------------ */

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PhotoUploadPanel(
    seasons: List<SeasonDto>,
    albums: List<AlbumDto>,
    onUploaded: () -> Unit,
) {
    val api = LocalAppContainer.current?.api
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var file by remember { mutableStateOf<File?>(null) }
    var fileName by remember { mutableStateOf("") }
    var fileMime by remember { mutableStateOf("image/jpeg") }
    var seasonId by remember { mutableStateOf<Long?>(null) }
    var albumId by remember { mutableStateOf<Long?>(null) }
    var visibility by remember { mutableStateOf("public") }
    var caption by remember { mutableStateOf("") }
    var uploading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var success by remember { mutableStateOf<String?>(null) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        error = null
        success = null
        scope.launch {
            runCatching { copyPickedPhoto(context, uri) }
                .onSuccess { picked ->
                    file?.delete()
                    file = picked.file
                    fileName = picked.name
                    fileMime = picked.mime
                }
                .onFailure {
                    file?.delete()
                    file = null
                    error = it.message ?: "Не удалось выбрать файл"
                }
        }
    }

    Box(Modifier.fillMaxWidth().mcSurface()) {
        Column(Modifier.padding(2.dp)) {
            McPanelHead(title = "Загрузить фото")
            Column(Modifier.padding(16.dp)) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(128.dp)
                        .clickable { picker.launch("image/*") }
                        .drawBehind {
                            drawRect(McColors.Bg)
                            drawRect(
                                McColors.BorderSoft,
                                style = Stroke(
                                    width = 2.dp.toPx(),
                                    pathEffect = PathEffect.dashPathEffect(
                                        floatArrayOf(6.dp.toPx(), 6.dp.toPx())
                                    ),
                                ),
                            )
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    if (file != null) {
                        AsyncImage(
                            model = file,
                            contentDescription = "Предпросмотр",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    } else {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                "📷",
                                style = McText.Base.copy(fontSize = 24.sp, lineHeight = 32.sp),
                                color = McColors.TextMuted,
                            )
                            Text("Выбрать файл", style = McText.Body12, color = McColors.TextMuted)
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                Column {
                    FieldLabel("Сезон", required = true)
                    Spacer(Modifier.height(4.dp))
                    PixelSelect(
                        value = seasonId,
                        options = seasons.map { it.id to "Сезон ${it.number} — ${it.name}" },
                        placeholder = "Выберите сезон…",
                        emptyChoice = false,
                        onSelect = { seasonId = it },
                    )
                    Spacer(Modifier.height(12.dp))

                    FieldLabel("Альбом (необязательно)")
                    Spacer(Modifier.height(4.dp))
                    PixelSelect(
                        value = albumId,
                        options = albums.map { it.id to it.name },
                        placeholder = "Без альбома",
                        emptyChoice = true,
                        onSelect = { albumId = it },
                    )
                    Spacer(Modifier.height(12.dp))

                    FieldLabel("Кто будет видеть")
                    Spacer(Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        VisibilityButton(
                            text = "Всем",
                            active = visibility == "public",
                            width = 107.67.dp,
                            onClick = { visibility = "public" },
                        )
                        VisibilityButton(
                            text = "Только зарегистрированным",
                            active = visibility == "registered",
                            width = 191.33.dp,
                            onClick = { visibility = "registered" },
                        )
                    }
                    Spacer(Modifier.height(12.dp))

                    InsetTextInput(
                        value = caption,
                        onValueChange = { if (it.length <= 200) caption = it },
                        placeholder = "Подпись (необязательно)",
                        height = 42.84.dp,
                        singleLine = true,
                        style = McText.Base.copy(fontSize = 16.sp, lineHeight = 22.857.sp),
                    )
                    Spacer(Modifier.height(12.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        McButton(
                            text = if (uploading) "Загружаем…" else "Загрузить",
                            onClick = {
                                val f = file
                                if (f == null) return@McButton
                                if (seasonId == null) {
                                    error = "Нужно выбрать сезон — фото попадёт в галерею сезона"
                                    return@McButton
                                }
                                uploading = true
                                error = null
                                success = null
                                scope.launch {
                                    runCatching {
                                        api?.uploadPhoto(
                                            file = f,
                                            fileName = fileName,
                                            mime = fileMime,
                                            seasonId = seasonId!!,
                                            albumId = albumId,
                                            visibility = visibility,
                                            caption = caption.trim(),
                                        ) ?: error("Нет соединения")
                                    }.onSuccess {
                                        success = "Фото загружено!"
                                        f.delete()
                                        file = null
                                        fileName = ""
                                        caption = ""
                                        albumId = null
                                        onUploaded()
                                    }.onFailure {
                                        error = it.message ?: "Ошибка загрузки"
                                    }
                                    uploading = false
                                }
                            },
                            primary = true,
                            enabled = file != null && !uploading,
                            modifier = Modifier.width(125.94.dp).height(40.dp),
                            style = McText.Body14.copy(fontWeight = FontWeight.SemiBold),
                            contentPadding = PaddingValues(horizontal = 15.2.dp, vertical = 8.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        if (error != null) {
                            Text(
                                error ?: "",
                                style = McText.Body12,
                                color = McColors.Red,
                                maxLines = 2,
                                modifier = Modifier.weight(1f),
                            )
                        } else if (success != null) {
                            Text(
                                success ?: "",
                                style = McText.Body12,
                                color = McColors.GreenLight,
                                maxLines = 2,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                    if (error != null && file == null) {
                        // Keep picker-only errors visible below the row as well.
                        Spacer(Modifier.height(6.dp))
                    }
                }
            }
        }
    }
}

/* ------------------------------------------------------------------ */
/* Albums panel                                                       */
/* ------------------------------------------------------------------ */

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PhotoAlbumsPanel(
    albums: List<AlbumDto>,
    onChanged: () -> Unit,
) {
    val api = LocalAppContainer.current?.api
    val scope = rememberCoroutineScope()
    var newName by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    var renaming by remember { mutableStateOf<AlbumDto?>(null) }
    var renameValue by remember { mutableStateOf("") }
    var deleting by remember { mutableStateOf<AlbumDto?>(null) }

    fun createAlbum() {
        val name = newName.trim()
        if (name.isEmpty() || busy) return
        busy = true
        message = null
        scope.launch {
            runCatching { api?.createAlbum(name) ?: error("Нет соединения") }
                .onSuccess {
                    newName = ""
                    message = "Альбом создан"
                    onChanged()
                }
                .onFailure { message = it.message ?: "Ошибка" }
            busy = false
        }
    }

    fun renameAlbum() {
        val album = renaming ?: return
        val name = renameValue.trim()
        if (name.isEmpty() || busy) return
        busy = true
        scope.launch {
            runCatching { api?.renameAlbum(album.id, name) ?: error("Нет соединения") }
                .onSuccess {
                    renaming = null
                    message = "Альбом переименован"
                    onChanged()
                }
                .onFailure { message = it.message ?: "Ошибка" }
            busy = false
        }
    }

    fun deleteAlbum() {
        val album = deleting ?: return
        busy = true
        scope.launch {
            runCatching { api?.deleteAlbum(album.id) ?: error("Нет соединения") }
                .onSuccess {
                    deleting = null
                    message = "Альбом удалён"
                    onChanged()
                }
                .onFailure { message = it.message ?: "Ошибка" }
            busy = false
        }
    }

    Box(Modifier.fillMaxWidth().mcSurface()) {
        Column(Modifier.padding(2.dp)) {
            McPanelHead(title = "Альбомы")
            Column(Modifier.padding(16.dp)) {
                if (albums.isNotEmpty()) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(bottom = 12.dp),
                    ) {
                        albums.forEach { album ->
                            Row(
                                Modifier.mcInset().padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(album.name, style = McText.Body12, color = McColors.Text)
                                Text(
                                    "✎",
                                    style = McText.Body12,
                                    color = McColors.TextMuted,
                                    modifier = Modifier.clickable {
                                        renaming = album
                                        renameValue = album.name
                                        message = null
                                    },
                                )
                                Text(
                                    "✕",
                                    style = McText.Body12,
                                    color = McColors.TextMuted,
                                    modifier = Modifier.clickable {
                                        deleting = album
                                        message = null
                                    },
                                )
                            }
                        }
                    }
                }

                Row(
                    Modifier.fillMaxWidth().height(42.84.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    InsetTextInput(
                        value = newName,
                        onValueChange = { if (it.length <= 60) newName = it },
                        placeholder = "Название нового альбома",
                        height = 42.84.dp,
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        style = McText.Base.copy(fontSize = 13.sp, lineHeight = 18.sp),
                    )
                    McButton(
                        text = "Создать",
                        onClick = { createAlbum() },
                        primary = true,
                        enabled = newName.isNotBlank() && !busy,
                        modifier = Modifier.width(105.59.dp).height(42.84.dp),
                        style = McText.Body14.copy(fontWeight = FontWeight.SemiBold),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    )
                }

                if (message != null) {
                    Text(
                        message ?: "",
                        style = McText.Body12,
                        color = if (message?.contains("ошиб", true) == true) McColors.Red else McColors.TextSecondary,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                }

                Spacer(Modifier.height(8.dp))
                Text(
                    "Альбом не обязателен — главное, чтобы фото было привязано к сезону (тогда оно появится в галерее).",
                    style = McText.Body12,
                    color = McColors.TextMuted,
                    maxLines = 3,
                    modifier = Modifier.height(48.dp),
                )
            }
        }
    }

    if (renaming != null) {
        AlertDialog(
            onDismissRequest = { if (!busy) renaming = null },
            containerColor = McColors.Card,
            title = { Text("Переименовать альбом", style = McText.Body14, color = McColors.Text) },
            text = {
                InsetTextInput(
                    value = renameValue,
                    onValueChange = { if (it.length <= 60) renameValue = it },
                    placeholder = "Название",
                    height = 42.84.dp,
                    singleLine = true,
                )
            },
            confirmButton = {
                TextButton(onClick = { renameAlbum() }, enabled = !busy) {
                    Text("Сохранить", color = McColors.GreenLight)
                }
            },
            dismissButton = {
                TextButton(onClick = { renaming = null }, enabled = !busy) {
                    Text("Отмена", color = McColors.TextMuted)
                }
            },
        )
    }
    if (deleting != null) {
        AlertDialog(
            onDismissRequest = { if (!busy) deleting = null },
            containerColor = McColors.Card,
            title = { Text("Удалить альбом?", style = McText.Body14, color = McColors.Text) },
            text = {
                Text(
                    "Фото сохранятся, но останутся без альбома.",
                    style = McText.Body12,
                    color = McColors.TextMuted,
                )
            },
            confirmButton = {
                TextButton(onClick = { deleteAlbum() }, enabled = !busy) {
                    Text("Удалить", color = McColors.Red)
                }
            },
            dismissButton = {
                TextButton(onClick = { deleting = null }, enabled = !busy) {
                    Text("Отмена", color = McColors.TextMuted)
                }
            },
        )
    }
}

/* ------------------------------------------------------------------ */
/* Grid and small controls                                            */
/* ------------------------------------------------------------------ */

@Composable
private fun PhotoGrid(photos: List<PhotoDto>, onOpen: (Int) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        photos.chunked(2).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                row.forEach { photo ->
                    val index = photos.indexOf(photo)
                    PhotoCard(
                        photo = photo,
                        modifier = Modifier.weight(1f),
                        onOpen = { onOpen(index) },
                    )
                }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun PhotoCard(photo: PhotoDto, modifier: Modifier, onOpen: () -> Unit) {
    val app = LocalAppContainer.current
    var full by remember(photo.id) { mutableStateOf(false) }
    Box(modifier.mcSurface()) {
        Column(Modifier.padding(2.dp)) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .background(McColors.Bg)
                    .drawBehind {
                        drawRect(
                            McColors.Border,
                            topLeft = Offset(0f, size.height - 2.dp.toPx()),
                            size = Size(size.width, 2.dp.toPx()),
                        )
                    }
                    .clickable(onClick = onOpen),
            ) {
                AsyncImage(
                    model = app?.resolveUrl(if (full) photo.url else photo.thumbUrl),
                    contentDescription = photo.caption ?: "Фото",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                    onError = { full = true },
                )
            }
            Column(Modifier.padding(12.dp)) {
                if (!photo.caption.isNullOrBlank()) {
                    Text(
                        photo.caption!!,
                        style = McText.Body14,
                        color = McColors.Text,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(4.dp))
                }
                Text(
                    buildString {
                        if (photo.seasonNumber != null) append("Сезон ${photo.seasonNumber}")
                        if (photo.albumName != null) {
                            if (isNotEmpty()) append(" · ")
                            append("«${photo.albumName}»")
                        }
                    }.ifBlank { "Без сезона" },
                    style = McText.Body12,
                    color = McColors.TextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    formatPhotoDate(photo.createdAt),
                    style = McText.Body12,
                    color = McColors.TextMuted,
                )
                if (photo.commentCount > 0) {
                    Text(
                        "💬 ${photo.commentCount}",
                        style = McText.Body12,
                        color = McColors.TextMuted,
                    )
                }
            }
        }
    }
}

@Composable
private fun PhotoFilterChip(label: String, active: Boolean, onClick: () -> Unit) {
    Box(
        Modifier
            .height(32.dp)
            .background(if (active) McColors.Green else McColors.CardAlt)
            .border(2.dp, McColors.Border)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            label.uppercase(Locale.ROOT),
            style = McText.Base.copy(fontSize = 12.sp, lineHeight = 16.sp),
            color = if (active) McColors.GreenInk else McColors.Text,
            maxLines = 1,
        )
    }
}

@Composable
private fun FieldLabel(text: String, required: Boolean = false) {
    Row(Modifier.height(16.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(text, style = McText.Body12, color = McColors.TextMuted)
        if (required) {
            Spacer(Modifier.width(2.dp))
            Text("*", style = McText.Body12, color = McColors.Red)
        }
    }
}

@Composable
private fun PixelSelect(
    value: Long?,
    options: List<Pair<Long, String>>,
    placeholder: String,
    emptyChoice: Boolean,
    onSelect: (Long?) -> Unit,
) {
    var open by remember { mutableStateOf(false) }
    val selected = options.firstOrNull { it.first == value }?.second
    Box(Modifier.fillMaxWidth()) {
        Row(
            Modifier
                .fillMaxWidth()
                .height(44.dp)
                .mcInset()
                .clickable { open = true }
                .padding(horizontal = 11.2.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                selected ?: placeholder,
                style = McText.Base.copy(fontSize = 16.sp, lineHeight = 22.857.sp),
                color = if (selected == null && !emptyChoice) McColors.TextMuted else McColors.Text,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Icon(
                painterResource(R.drawable.ic_chevron_down),
                contentDescription = null,
                tint = McColors.Text,
                modifier = Modifier.size(16.dp),
            )
        }
        DropdownMenu(
            expanded = open,
            onDismissRequest = { open = false },
            containerColor = McColors.Card,
            border = androidx.compose.foundation.BorderStroke(2.dp, McColors.Border),
        ) {
            if (emptyChoice) {
                Box(
                    Modifier.fillMaxWidth().clickable {
                        onSelect(null)
                        open = false
                    }.padding(horizontal = 12.dp, vertical = 10.dp),
                ) {
                    Text("Без альбома", style = McText.Body14, color = McColors.Text)
                }
            } else {
                Box(
                    Modifier.fillMaxWidth().clickable {
                        onSelect(null)
                        open = false
                    }.padding(horizontal = 12.dp, vertical = 10.dp),
                ) {
                    Text("Выберите сезон…", style = McText.Body14, color = McColors.TextMuted)
                }
            }
            options.forEach { (id, label) ->
                Box(
                    Modifier.fillMaxWidth().clickable {
                        onSelect(id)
                        open = false
                    }.padding(horizontal = 12.dp, vertical = 10.dp),
                ) {
                    Text(label, style = McText.Body14, color = McColors.Text)
                }
            }
        }
    }
}

@Composable
private fun VisibilityButton(
    text: String,
    active: Boolean,
    width: Dp,
    onClick: () -> Unit,
) {
    McButtonSurface(
        onClick = onClick,
        primary = active,
        modifier = Modifier.width(width).height(52.dp),
        contentPadding = PaddingValues(horizontal = 15.2.dp, vertical = 8.dp),
    ) {
        Text(
            text.uppercase(Locale.ROOT),
            style = McText.Base.copy(
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                letterSpacing = 0.72.sp,
            ),
            color = if (active) McColors.GreenInk else McColors.Text,
            textAlign = TextAlign.Center,
            maxLines = 2,
        )
    }
}

@Composable
private fun InsetTextInput(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    height: Dp,
    singleLine: Boolean,
    modifier: Modifier = Modifier,
    style: androidx.compose.ui.text.TextStyle = McText.Body14,
) {
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .mcInset()
            .padding(2.dp)
            .padding(horizontal = 11.2.dp, vertical = 8.dp),
        singleLine = singleLine,
        textStyle = style.copy(color = McColors.Text),
        cursorBrush = SolidColor(McColors.Text),
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Text,
            imeAction = if (singleLine) ImeAction.Done else ImeAction.Default,
        ),
        keyboardActions = KeyboardActions(onDone = {}),
        decorationBox = { inner ->
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.CenterStart) {
                if (value.isEmpty()) {
                    Text(
                        placeholder,
                        style = style,
                        color = McColors.TextMuted.copy(alpha = 0.45f),
                        maxLines = 1,
                    )
                }
                inner()
            }
        },
    )
}

private data class PickedPhoto(val file: File, val name: String, val mime: String)

private fun copyPickedPhoto(context: Context, uri: Uri): PickedPhoto {
    var displayName = "photo.jpg"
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
    val mime = context.contentResolver.getType(uri) ?: "image/jpeg"
    if (!Regex("(?i)\\.(jpg|jpeg|png|webp|gif)$").containsMatchIn(displayName)) {
        val ext = when (mime) {
            "image/png" -> "png"
            "image/webp" -> "webp"
            "image/gif" -> "gif"
            else -> "jpg"
        }
        displayName = "$displayName.$ext"
    }
    if (size > 12L * 1024L * 1024L) {
        throw IllegalArgumentException("Файл больше 12 МБ")
    }
    val safeName = displayName.replace(Regex("[^A-Za-z0-9._-]"), "_")
    val file = File(context.cacheDir, "profile-upload-${System.currentTimeMillis()}-$safeName")
    val input = context.contentResolver.openInputStream(uri)
        ?: throw IllegalArgumentException("Не удалось открыть файл")
    input.use { source ->
        file.outputStream().use { target -> source.copyTo(target) }
    }
    if (file.length() > 12L * 1024L * 1024L) {
        file.delete()
        throw IllegalArgumentException("Файл больше 12 МБ")
    }
    return PickedPhoto(file = file, name = safeName, mime = mime)
}

private fun formatPhotoDate(ts: Long): String =
    if (ts <= 0) ""
    else java.time.Instant.ofEpochMilli(ts)
        .atZone(java.time.ZoneId.systemDefault())
        .toLocalDate()
        .format(java.time.format.DateTimeFormatter.ofPattern("dd.MM.yyyy"))
