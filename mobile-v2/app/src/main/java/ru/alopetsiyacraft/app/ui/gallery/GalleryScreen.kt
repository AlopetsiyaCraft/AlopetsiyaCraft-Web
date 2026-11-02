package ru.alopetsiyacraft.app.ui.gallery

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import ru.alopetsiyacraft.app.core.net.GalleryPhoto
import ru.alopetsiyacraft.app.core.net.MeDto
import ru.alopetsiyacraft.app.core.net.SeasonDto
import ru.alopetsiyacraft.app.core.net.SessionState
import ru.alopetsiyacraft.app.ui.LocalAppContainer
import ru.alopetsiyacraft.app.ui.components.McErrorState
import ru.alopetsiyacraft.app.ui.components.McLoadingState
import ru.alopetsiyacraft.app.ui.components.McPanel
import ru.alopetsiyacraft.app.ui.components.SiteHeader
import ru.alopetsiyacraft.app.ui.components.mcSurface
import ru.alopetsiyacraft.app.ui.theme.McColors
import ru.alopetsiyacraft.app.ui.theme.McText

@OptIn(ExperimentalFoundationApi::class, ExperimentalLayoutApi::class)
@Composable
fun GalleryScreen(
    session: SessionState,
    me: MeDto?,
    onOpenMenu: () -> Unit,
    onNotifications: () -> Unit,
    onHome: () -> Unit,
    onLogin: () -> Unit,
    vm: GalleryViewModel = viewModel(),
) {
    val listState = rememberLazyListState()
    var lightboxIndex by remember { mutableIntStateOf(-1) }

    LaunchedEffect(session.isLoggedIn) { vm.start(session.isLoggedIn) }
    LaunchedEffect(Unit) { listState.scrollToItem(0) }
    LaunchedEffect(vm.filterId) {
        listState.scrollToItem(0)
    }
    LaunchedEffect(listState, vm.photos.size, vm.hasMore, vm.loading) {
        snapshotFlow { listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0 }
            .collect { last ->
                val total = listState.layoutInfo.totalItemsCount
                if (total > 0 && last >= total - 3) vm.loadMore()
            }
    }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
            SiteHeader(
                session = session,
                me = me,
                onOpenMenu = onOpenMenu,
                onLogin = onLogin,
                onNotifications = onNotifications,
                onLogoClick = onHome,
            )
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(bottom = 32.dp),
            ) {
                item(key = "head") {
                    Column(Modifier.padding(horizontal = 16.dp)) {
                        Spacer(Modifier.height(32.dp))
                        GalleryTitle()
                        Spacer(Modifier.height(20.dp))
                        SeasonTabs(
                            seasons = vm.seasons,
                            activeId = vm.filterId,
                            onSelect = { vm.selectFilter(it) },
                        )
                    }
                }

                when {
                    vm.loading -> {
                        items(3, key = { "skeleton-$it" }) { index ->
                            GallerySkeletonCard(Modifier.padding(horizontal = 16.dp), index)
                        }
                    }
                    vm.error != null -> {
                        item(key = "error") {
                            Box(Modifier.padding(horizontal = 16.dp)) {
                                McPanel(flat = true, modifier = Modifier.fillMaxWidth()) {
                                    McErrorState(
                                        text = vm.error ?: "Не удалось загрузить фото",
                                        onRetry = { vm.retry() },
                                        minHeight = 160.dp,
                                    )
                                }
                            }
                        }
                    }
                    vm.photos.isEmpty() -> {
                        item(key = "empty") {
                            Box(Modifier.padding(horizontal = 16.dp)) {
                                McPanel(flat = true, modifier = Modifier.fillMaxWidth()) {
                                    Text(
                                        if (vm.filterId == null) "Фото пока нет." else "В этом сезоне пока нет фото.",
                                        style = McText.Body14,
                                        color = McColors.TextMuted,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth().padding(vertical = 40.dp),
                                    )
                                }
                            }
                        }
                    }
                    else -> {
                        itemsIndexed(vm.photos, key = { _, p -> p.id }) { index, photo ->
                            GalleryCard(
                                photo = photo,
                                modifier = Modifier.padding(horizontal = 16.dp),
                                onClick = { lightboxIndex = index },
                            )
                        }
                    }
                }

                if (vm.loadingMore) {
                    item(key = "more") {
                        McLoadingState(text = "Загрузка…", minHeight = 64.dp)
                    }
                }
            }
        }

        val idx = lightboxIndex
        if (idx in vm.photos.indices) {
            PhotoLightbox(
                photos = vm.photos,
                initialIndex = idx,
                isLoggedIn = session.isLoggedIn,
                onClose = { lightboxIndex = -1 },
                onSeasonClick = { seasonId ->
                    lightboxIndex = -1
                    vm.selectFilter(seasonId)
                },
            )
        }
    }
}

@Composable
private fun GalleryTitle() {
    val density = LocalDensity.current
    val shadow = Shadow(
        color = Color(0x8C000000),
        offset = Offset(with(density) { 3.dp.toPx() }, with(density) { 3.dp.toPx() }),
    )
    Text(
        text = "ГАЛЕРЕЯ",
        style = McText.H1.copy(
            fontSize = 30.sp,
            lineHeight = 28.5.sp,
            letterSpacing = 1.2.sp,
            shadow = shadow,
        ),
        color = McColors.Text,
        maxLines = 1,
        modifier = Modifier.height(28.5.dp),
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SeasonTabs(seasons: List<SeasonDto>, activeId: Long?, onSelect: (Long?) -> Unit) {
    Box(
        Modifier
            .fillMaxWidth()
            .mcSurface(flat = true, shadow = false)
            .padding(2.dp)
            .padding(6.dp),
    ) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            SeasonTab(
                label = "Все сезоны",
                active = activeId == null,
                onClick = { onSelect(null) },
            )
            seasons.forEach { season ->
                SeasonTab(
                    label = "Сезон ${season.number}",
                    active = activeId == season.id,
                    onClick = { onSelect(season.id) },
                )
            }
        }
    }
}

@Composable
private fun SeasonTab(label: String, active: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .height(33.28.dp)
            .background(if (active) McColors.Green else Color.Transparent)
            .border(2.dp, if (active) McColors.Border else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(2.dp)
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label.uppercase(),
            style = McText.Base.copy(
                fontSize = 11.52.sp,
                lineHeight = 17.28.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.9216.sp,
            ),
            color = if (active) McColors.GreenInk else McColors.TextMuted,
            maxLines = 1,
        )
    }
}

@Composable
private fun GalleryCard(photo: GalleryPhoto, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val context = LocalContext.current
    val app = LocalAppContainer.current
    val thumb = app?.resolveUrl(photo.thumbUrl)
    val full = app?.resolveUrl(photo.url)
    var useFull by remember(photo.id) { mutableStateOf(false) }
    val model = remember(photo.id, useFull, thumb, full) {
        ImageRequest.Builder(context)
            .data(if (useFull || thumb == null) full else thumb)
            .size(700, 394)
            .crossfade(false)
            .build()
    }
    Box(
        modifier
            .fillMaxWidth()
            .drawBehind {
                val r = 6.dp.toPx()
                val o = 4.dp.toPx()
                drawRoundRect(
                    color = Color(0x8C000000),
                    topLeft = Offset(o, o),
                    size = size,
                    cornerRadius = CornerRadius(r, r),
                )
                drawRoundRect(
                    color = McColors.CardAlt,
                    cornerRadius = CornerRadius(r, r),
                )
                drawRoundRect(
                    color = McColors.Border,
                    topLeft = Offset(1.dp.toPx(), 1.dp.toPx()),
                    size = Size(size.width - 2.dp.toPx(), size.height - 2.dp.toPx()),
                    cornerRadius = CornerRadius(r, r),
                    style = Stroke(2.dp.toPx()),
                )
            }
            .clickable(onClick = onClick)
            .padding(8.dp),
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(3.dp))
                .background(Color.Black)
                .drawBehind {
                    val w = 2.dp.toPx()
                    drawRoundRect(
                        color = McColors.Border,
                        topLeft = Offset(w / 2f, w / 2f),
                        size = Size(size.width - w, size.height - w),
                        cornerRadius = CornerRadius(3.dp.toPx() - w / 2f, 3.dp.toPx() - w / 2f),
                        style = Stroke(w),
                    )
                }
                .padding(2.dp),
        ) {
            AsyncImage(
                model = model,
                contentDescription = photo.caption ?: "Открыть фото",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f),
                onError = { useFull = true },
            )
        }
    }
}

@Composable
private fun GallerySkeletonCard(modifier: Modifier = Modifier, index: Int) {
    Box(
        modifier
            .fillMaxWidth()
            .drawBehind {
                val r = 6.dp.toPx()
                val o = 4.dp.toPx()
                drawRoundRect(Color(0x8C000000), Offset(o, o), size, CornerRadius(r, r))
                drawRoundRect(McColors.CardAlt, cornerRadius = CornerRadius(r, r))
                drawRoundRect(
                    McColors.Border,
                    Offset(1.dp.toPx(), 1.dp.toPx()),
                    Size(size.width - 2.dp.toPx(), size.height - 2.dp.toPx()),
                    CornerRadius(r, r),
                    style = Stroke(2.dp.toPx()),
                )
            }
            .padding(8.dp),
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .background(McColors.Card.copy(alpha = if (index % 2 == 0) 0.9f else 0.7f)),
        )
    }
}
