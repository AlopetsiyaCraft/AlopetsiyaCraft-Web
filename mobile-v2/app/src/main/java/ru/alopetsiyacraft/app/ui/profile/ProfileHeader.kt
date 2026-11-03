package ru.alopetsiyacraft.app.ui.profile

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import kotlinx.serialization.json.JsonElement
import ru.alopetsiyacraft.app.R
import ru.alopetsiyacraft.app.ui.LocalAppContainer
import ru.alopetsiyacraft.app.core.net.MobileProfileDto
import ru.alopetsiyacraft.app.ui.components.McButton
import ru.alopetsiyacraft.app.ui.components.PlayerHead
import ru.alopetsiyacraft.app.ui.components.ProfileColors
import ru.alopetsiyacraft.app.ui.components.mcHeroBackground
import ru.alopetsiyacraft.app.ui.components.mcSurface
import ru.alopetsiyacraft.app.ui.theme.McColors
import ru.alopetsiyacraft.app.ui.theme.McText
import java.util.Locale

private val BANNER_HEIGHT = 184.dp

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileHeaderCard(
    profile: MobileProfileDto,
    onEdit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val nickColor = ProfileColors.nickColor(profile.nickColor) ?: McColors.Text
    val frameColor = ProfileColors.frameColor(profile.profileFrame)
    val titleShadow = Shadow(
        color = Color(0x8C000000),
        offset = Offset(with(density) { 3.dp.toPx() }, with(density) { 3.dp.toPx() }),
    )
    var showPrevious by remember(profile.previousNames) { mutableStateOf(false) }

    Box(modifier.fillMaxWidth().mcSurface()) {
        Column(Modifier.padding(2.dp)) {
            ProfileBanner(profile)

            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, bottom = 20.dp),
            ) {
                // The avatar overlaps the banner by 48 dp. Reserve only the
                // lower half here so following content starts at the same
                // place as the site's -mt-12 flex child.
                // Consume only the lower 48 dp of the 96 dp avatar while
                // placing the whole square 48 dp above the body. A fixed-height
                // Box would constrain the child and squash the head.
                Layout(
                    content = { ProfileAvatar(profile, frameColor) },
                    modifier = Modifier.fillMaxWidth(),
                ) { measurables, constraints ->
                    val avatar = measurables.first().measure(androidx.compose.ui.unit.Constraints())
                    val overlap = 48.dp.roundToPx()
                    layout(constraints.maxWidth, overlap) {
                        avatar.place(0, -overlap)
                    }
                }
                Spacer(Modifier.height(16.dp))
                Row(
                    Modifier
                        .fillMaxWidth()
                        .height(if (profile.previousNames.isNotEmpty()) 28.dp else 22.8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = profile.nickname.uppercase(Locale.ROOT),
                        style = McText.Base.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 24.sp,
                            lineHeight = 22.8.sp,
                            letterSpacing = 0.96.sp,
                            shadow = titleShadow,
                        ),
                        color = nickColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (profile.previousNames.isNotEmpty()) {
                        Spacer(Modifier.width(8.dp))
                        Box {
                            Box(
                                Modifier
                                    .size(28.dp)
                                    .border(2.dp, Color.Transparent)
                                    .clickable { showPrevious = true },
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    painterResource(R.drawable.ic_id_card),
                                    contentDescription = "Старые никнеймы",
                                    tint = McColors.TextMuted,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                            DropdownMenu(
                                expanded = showPrevious,
                                onDismissRequest = { showPrevious = false },
                                containerColor = McColors.Card,
                                border = androidx.compose.foundation.BorderStroke(2.dp, McColors.Border),
                            ) {
                                Column(Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                                    Text(
                                        "Ранее известен как",
                                        style = McText.Body12,
                                        color = McColors.TextMuted,
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        profile.previousNames.joinToString(", "),
                                        style = McText.Body14,
                                        color = McColors.Text,
                                    )
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(4.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    ProfileChip(
                        text = if (profile.role == "admin") "Администратор" else "Игрок",
                        color = McColors.GreenLight,
                    )
                    ProfileChip(
                        text = formatProfileDate(profile.createdAt),
                        color = McColors.TextSecondary,
                    )
                    if (profile.online) {
                        ProfileChip(text = "Онлайн", color = McColors.GreenLight)
                    }
                }

                val socials = socialChips(profile.socials)
                if (socials.isNotEmpty()) {
                    Spacer(Modifier.height(12.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        socials.forEach { (label, href, raw) ->
                            ProfileChip(
                                text = if (href != null) label else "$label: $raw",
                                color = McColors.GreenLight,
                                modifier = if (href != null) {
                                    Modifier.clickable {
                                        runCatching {
                                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(href)))
                                        }
                                    }
                                } else Modifier,
                            )
                        }
                    }
                }

                if (profile.isOwn) {
                    Spacer(Modifier.height(16.dp))
                    McButton(
                        text = "Изменить профиль",
                        onClick = onEdit,
                        primary = true,
                        icon = painterResource(R.drawable.ic_pencil),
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
    }
}

@Composable
private fun ProfileBanner(profile: MobileProfileDto) {
    val app = LocalAppContainer.current
    val brush = profileBackgroundBrush(profile.profileBg)
    var imageFailed by remember(profile.profileBgUrl) { mutableStateOf(false) }
    val usesDefault = (profile.profileBgUrl.isNullOrBlank() || imageFailed) && brush == null
    Box(
        Modifier
            .fillMaxWidth()
            .height(BANNER_HEIGHT)
            .then(
                when {
                    brush != null -> Modifier.background(brush)
                    profile.profileBgUrl.isNullOrBlank() || imageFailed -> Modifier.mcHeroBackground()
                    else -> Modifier.background(Color(0xFF0D1410))
                },
            ),
    ) {
        if (usesDefault) {
            // The Android starfield render is slightly brighter than Chrome's
            // compositing of the same CSS; a top-weighted scrim matches it.
            Box(
                Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0f to Color(0x59000000),
                            0.55f to Color(0x33000000),
                            1f to Color(0x0D000000),
                        ),
                    ),
            )
        }
        if (!profile.profileBgUrl.isNullOrBlank() && !imageFailed) {
            AsyncImage(
                model = app?.resolveUrl(profile.profileBgUrl),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
                onError = { imageFailed = true },
            )
        }
        Box(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(2.dp)
                .background(McColors.Border),
        )
    }
}

@Composable
private fun ProfileAvatar(
    profile: MobileProfileDto,
    frameColor: Color?,
    modifier: Modifier = Modifier,
) {
    val hasFrame = frameColor != null
    Box(
        modifier
            .requiredSize(96.dp)
            .drawBehind {
                val shadow = (if (hasFrame) 4.dp else 3.dp).toPx()
                drawRect(
                    Color(0x8C000000),
                    topLeft = Offset(shadow, shadow),
                    size = Size(size.width, size.height),
                )
                if (frameColor != null) {
                    val ring = 4.dp.toPx()
                    drawRect(
                        frameColor,
                        topLeft = Offset(-ring, -ring),
                        size = Size(size.width + ring * 2, size.height + ring * 2),
                    )
                }
            },
    ) {
        if (!profile.skinUrl.isNullOrBlank()) {
            PlayerHead(
                skinUrl = profile.skinUrl,
                nickname = profile.nickname,
                size = 96.dp,
            )
        } else {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(McColors.BgAlt)
                    .border(2.dp, McColors.Border),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    "Нет скина",
                    style = McText.Base.copy(fontSize = 10.4.sp, lineHeight = 15.6.sp),
                    color = McColors.TextMuted,
                )
            }
        }
    }
}

@Composable
private fun ProfileChip(
    text: String,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .background(McColors.Bubble)
            .border(2.dp, McColors.Border)
            .padding(2.dp)
            .padding(horizontal = 8.dp, vertical = 2.4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = text.uppercase(Locale.ROOT),
            style = McText.Base.copy(
                fontSize = 9.6.sp,
                lineHeight = 14.4.sp,
                letterSpacing = 0.768.sp,
            ),
            color = color,
            maxLines = 1,
        )
    }
}

private data class SocialChip(val label: String, val href: String?, val raw: String)

private fun socialChips(socials: Map<String, JsonElement>): List<SocialChip> {
    val order = listOf("discord", "telegram", "youtube", "twitch", "github", "website")
    val result = mutableListOf<SocialChip>()
    for (key in order) {
        val raw = socialValue(socials[key]) ?: continue
        result += SocialChip(socialLabel(key), socialHref(key, raw), raw)
    }
    return result
}
