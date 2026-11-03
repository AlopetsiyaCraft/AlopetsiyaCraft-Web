package ru.alopetsiyacraft.app.ui.profile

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import ru.alopetsiyacraft.app.R
import ru.alopetsiyacraft.app.core.net.AchievementDto
import ru.alopetsiyacraft.app.core.net.AudioTrackDto
import ru.alopetsiyacraft.app.core.net.FriendUserDto
import ru.alopetsiyacraft.app.core.net.PhotoDto
import ru.alopetsiyacraft.app.core.net.SeasonDto
import ru.alopetsiyacraft.app.ui.LocalAppContainer
import ru.alopetsiyacraft.app.ui.components.McButton
import ru.alopetsiyacraft.app.ui.components.McLoadingState
import ru.alopetsiyacraft.app.ui.components.PlayerHead
import ru.alopetsiyacraft.app.ui.components.drawInsetBorder
import ru.alopetsiyacraft.app.ui.components.mcInset
import ru.alopetsiyacraft.app.ui.components.mcSurface
import ru.alopetsiyacraft.app.ui.theme.McColors
import ru.alopetsiyacraft.app.ui.theme.McText
import java.util.Locale

private val DEFAULT_OVERVIEW_ORDER = listOf(
    "stats", "radar", "top", "achievements", "season", "friends", "photos", "audio",
)

private val STAT_KEYS = listOf(
    "play_time",
    "blocks_mined",
    "mob_kills",
    "player_kills",
    "deaths",
    "walk_one_cm",
    "jumps",
    "damage_dealt",
)

@Composable
fun ProfileOverviewContent(
    vm: ProfileViewModel,
    onLink: (String) -> Unit,
    onOpenProfile: (String) -> Unit,
    onPlayTrack: (AudioTrackDto) -> Unit,
) {
    val profile = vm.profile
    val sourceLayout = profile?.layout.orEmpty()
    val visibleIds = if (sourceLayout.isEmpty()) {
        DEFAULT_OVERVIEW_ORDER
    } else {
        sourceLayout.filter { it.visible }.map { it.id }
    }
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        visibleIds.forEach { id ->
            if (id == "friends" && (profile?.counts?.friends ?: 0) > 0 && vm.friends.isEmpty()) {
                return@forEach
            }
            when (id) {
                "stats" -> StatsBlock(vm)
                "radar" -> RadarBlock(vm, onLink)
                "top" -> TopBlock(vm, onLink)
                "achievements" -> AchievementsBlock(vm, onLink)
                "season" -> SeasonBlock(vm, onLink)
                "friends" -> FriendsBlock(vm, onOpenProfile, onLink)
                "photos" -> PhotosBlock(vm, onLink)
                "audio" -> AudioBlock(vm, onLink, onPlayTrack)
            }
        }
    }
}

@Composable
fun ProfileBlockPanel(
    title: String,
    action: String?,
    onAction: (() -> Unit)? = null,
    actionSuffix: String = " →",
    bodyPadding: androidx.compose.foundation.layout.PaddingValues =
        androidx.compose.foundation.layout.PaddingValues(12.dp),
    content: @Composable () -> Unit,
) {
    Box(Modifier.fillMaxWidth().mcSurface()) {
        Column(Modifier.padding(2.dp)) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .height(38.38.dp)
                    .background(McColors.CardAlt)
                    .padding(horizontal = 14.4.dp, vertical = 9.6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = title.uppercase(Locale.ROOT),
                    style = McText.Head,
                    color = McColors.Text,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                if (action != null) {
                    Text(
                        text = action + actionSuffix,
                        style = McText.Base.copy(fontSize = 9.28.sp, lineHeight = 13.92.sp),
                        color = McColors.TextMuted,
                        maxLines = 1,
                        modifier = if (onAction != null) Modifier.clickable(onClick = onAction) else Modifier,
                    )
                }
            }
            Box(Modifier.fillMaxWidth().height(2.dp).background(McColors.Border))
            Column(Modifier.fillMaxWidth().padding(bodyPadding)) { content() }
        }
    }
}

@Composable
private fun StatsBlock(vm: ProfileViewModel) {
    val categories = vm.statCategories
    ProfileBlockPanel(
        title = "Статистика",
        action = "Вся статистика",
        onAction = { },
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            STAT_KEYS.chunked(2).forEach { pair ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    pair.forEach { key ->
                        StatCell(
                            label = statLabel(key, categories),
                            value = formatStatValue(
                                vm.statValues[key] ?: 0L,
                                statFormat(key, categories),
                            ),
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
        val updatedAt = vm.statsUpdatedAtLabel
        if (updatedAt != null) {
            Text(
                text = "обновлено $updatedAt",
                style = McText.Base.copy(fontSize = 8.8.sp, lineHeight = 13.19.sp),
                color = McColors.TextMuted,
                textAlign = TextAlign.End,
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            )
        }
    }
}

@Composable
private fun StatCell(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier
            .height(58.19.dp)
            .mcInset()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = label.uppercase(Locale.ROOT),
            style = McText.Base.copy(fontSize = 8.8.sp, lineHeight = 13.19.sp, letterSpacing = 1.23.sp),
            color = McColors.TextMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = value,
            style = McText.Base.copy(fontSize = 20.sp, lineHeight = 25.sp),
            color = McColors.Text,
            maxLines = 1,
        )
    }
}

@Composable
private fun RadarBlock(vm: ProfileViewModel, onLink: (String) -> Unit) {
    ProfileBlockPanel(
        title = "Форма игрока",
        action = "Сравнить",
        onAction = { onLink("stats") },
    ) {
        if (vm.hasStats) {
            ProfileRadarChart(vm.statValues, vm.maxByCategory)
        } else {
            EmptyText("Статистика ещё не приходила с сервера.", minHeight = 64.dp)
        }
    }
}

@Composable
private fun TopBlock(vm: ProfileViewModel, onLink: (String) -> Unit) {
    val rows = vm.topRanks
    ProfileBlockPanel(
        title = "Топы сервера",
        action = "Рейтинги",
        onAction = { onLink("stats") },
    ) {
        if (rows.isEmpty()) {
            EmptyText("Пока нет данных для рейтинга.")
        } else {
            Column {
                rows.forEachIndexed { index, row ->
                    Row(
                        Modifier.fillMaxWidth().height(28.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "#${row.rank}",
                            style = McText.Base.copy(fontSize = 12.sp, lineHeight = 16.sp),
                            color = medalColor(row.rank) ?: McColors.Text,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.width(28.dp),
                            maxLines = 1,
                        )
                        Text(
                            text = row.label,
                            style = McText.Base.copy(fontSize = 12.sp, lineHeight = 16.sp),
                            color = McColors.TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            text = formatStatValue(row.value, row.format),
                            style = McText.Base.copy(fontSize = 12.sp, lineHeight = 16.sp),
                            color = McColors.Text,
                            maxLines = 1,
                        )
                    }
                    if (index != rows.lastIndex) {
                        Box(Modifier.fillMaxWidth().height(2.dp).background(Color(0x4D000000)))
                    }
                }
            }
        }
    }
}

@Composable
private fun AchievementsBlock(vm: ProfileViewModel, onLink: (String) -> Unit) {
    val items = vm.overviewAchievements
    ProfileBlockPanel(
        title = "Достижения",
        action = "Витрина",
        onAction = { onLink("appearance") },
    ) {
        if (items.isEmpty()) {
            EmptyText("Достижений пока нет.")
        } else {
            Column(
                Modifier.background(Color(0x66000000)),
                verticalArrangement = Arrangement.spacedBy(1.dp),
            ) {
                items.forEach { achievement -> AchievementRow(achievement) }
            }
        }
    }
}

@Composable
private fun AchievementRow(achievement: AchievementDto) {
    val app = LocalAppContainer.current
    val iconUrl = achievement.iconUrl()
    var failed by remember(iconUrl) { mutableStateOf(false) }
    val tint = achievementFrameColor(achievement.frame)
    Row(
        Modifier
            .fillMaxWidth()
            .background(McColors.Card)
            .padding(8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            Modifier
                .size(28.dp)
                .background(McColors.Bg)
                .border(2.dp, tint),
            contentAlignment = Alignment.Center,
        ) {
            if (iconUrl != null && !failed) {
                AsyncImage(
                    model = app?.resolveUrl(iconUrl),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(20.dp),
                    onError = { failed = true },
                )
            } else {
                Text(
                    "★",
                    style = McText.Base.copy(fontSize = 14.sp, lineHeight = 18.sp),
                    color = tint,
                )
            }
        }
        Column(Modifier.weight(1f)) {
            Text(
                achievement.title,
                style = McText.Base.copy(
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                ),
                color = McColors.Text,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (!achievement.description.isNullOrBlank()) {
                Text(
                    achievement.description!!,
                    style = McText.Base.copy(fontSize = 9.92.sp, lineHeight = 13.64.sp),
                    color = McColors.TextMuted,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun SeasonBlock(vm: ProfileViewModel, onLink: (String) -> Unit) {
    val season = vm.activeSeason
    ProfileBlockPanel(
        title = "Сезон",
        action = "Все сезоны",
        onAction = { onLink("seasons") },
    ) {
        if (season == null) {
            EmptyText("Активный сезон ещё не выбран.")
        } else {
            Row {
                Text(
                    text = season.number.toString(),
                    style = McText.Base.copy(fontSize = 24.sp, lineHeight = 32.sp),
                    color = McColors.GreenLight,
                    modifier = Modifier.alignByBaseline(),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = season.name,
                    style = McText.Base.copy(
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = McColors.Text,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f).alignByBaseline(),
                )
            }
            if (!season.description.isNullOrBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    season.description!!,
                    style = McText.Body12,
                    color = McColors.TextSecondary,
                )
            }
            Spacer(Modifier.height(12.dp))
            McButton(
                text = "Открыть сезон",
                onClick = { onLink("season") },
                modifier = Modifier.height(32.dp),
                style = McText.Base.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    letterSpacing = 0.72.sp,
                ),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(
                    horizontal = 15.2.dp,
                    vertical = 6.dp,
                ),
            )
        }
    }
}

@Composable
private fun FriendsBlock(
    vm: ProfileViewModel,
    onOpenProfile: (String) -> Unit,
    onLink: (String) -> Unit,
) {
    val profile = vm.profile ?: return
    val total = profile.counts.friends
    ProfileBlockPanel(
        title = "Друзья",
        action = "Все ($total)",
        onAction = { onLink("friends") },
        // A non-empty grid is a 56 dp tile row; 4 dp top/bottom padding
        // makes the body exactly 64 dp (outer panel 108.38 dp).
        bodyPadding = if (total > 0) {
            androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 4.dp)
        } else {
            androidx.compose.foundation.layout.PaddingValues(12.dp)
        },
    ) {
        if (total == 0) {
            EmptyText("Друзей пока нет.")
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                vm.friends.take(6).chunked(3).forEach { row ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        row.forEach { friend ->
                            FriendTile(friend, Modifier.weight(1f), onOpenProfile)
                        }
                        repeat(3 - row.size) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FriendTile(
    friend: FriendUserDto,
    modifier: Modifier = Modifier,
    onOpenProfile: (String) -> Unit,
) {
    Column(
        modifier
            .clickable { onOpenProfile(friend.nickname) },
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
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun PhotosBlock(vm: ProfileViewModel, onLink: (String) -> Unit) {
    val photos = vm.photoPreview
    ProfileBlockPanel(
        title = "Фото",
        action = "Все (${vm.profile?.counts?.photos ?: 0})",
        onAction = { onLink("photos") },
    ) {
        if (photos.isEmpty()) {
            EmptyText("Фото пока нет.")
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                photos.chunked(3).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        row.forEach { photo ->
                            PhotoTile(photo, Modifier.weight(1f), onLink)
                        }
                        repeat(3 - row.size) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PhotoTile(photo: PhotoDto, modifier: Modifier, onLink: (String) -> Unit) {
    val app = LocalAppContainer.current
    Box(
        modifier
            .aspectRatio(1f)
            .border(2.dp, McColors.Border)
            .clickable { onLink("lightbox") },
    ) {
        AsyncImage(
            model = app?.resolveUrl(photo.thumbUrl.ifBlank { photo.url }),
            contentDescription = photo.caption ?: "Фото",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
    }
}

@Composable
private fun AudioBlock(
    vm: ProfileViewModel,
    onLink: (String) -> Unit,
    onPlayTrack: (AudioTrackDto) -> Unit,
) {
    val tracks = vm.audioTracks.take(5)
    ProfileBlockPanel(
        title = "Аудио",
        action = "Все (${vm.profile?.counts?.audio ?: 0})",
        onAction = { onLink("music") },
    ) {
        if (tracks.isEmpty()) {
            EmptyText("Треков пока нет.")
        } else {
            Column {
                tracks.forEachIndexed { index, track ->
                    AudioTrackRow(track, onPlayTrack)
                    if (index != tracks.lastIndex) {
                        Box(Modifier.fillMaxWidth().height(2.dp).background(McColors.Border))
                    }
                }
            }
        }
    }
}

@Composable
private fun AudioTrackRow(track: AudioTrackDto, onPlayTrack: (AudioTrackDto) -> Unit) {
    val app = LocalAppContainer.current
    Row(
        Modifier
            .fillMaxWidth()
            .height(52.dp)
            .clickable { onPlayTrack(track) }
            .padding(horizontal = 4.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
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
fun EmptyText(text: String, minHeight: androidx.compose.ui.unit.Dp = 44.dp) {
    Box(
        Modifier.fillMaxWidth().height(minHeight),
        contentAlignment = Alignment.CenterStart,
    ) {
        Text(
            text,
            style = McText.Body14,
            color = McColors.TextMuted,
            modifier = Modifier.padding(horizontal = 4.dp),
        )
    }
}
