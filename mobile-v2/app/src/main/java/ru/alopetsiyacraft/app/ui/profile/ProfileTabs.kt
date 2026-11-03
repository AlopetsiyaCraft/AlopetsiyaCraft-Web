package ru.alopetsiyacraft.app.ui.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.alopetsiyacraft.app.R
import ru.alopetsiyacraft.app.ui.theme.McColors
import ru.alopetsiyacraft.app.ui.theme.McText

enum class ProfileTab(val key: String, val label: String, val icon: Int) {
    OVERVIEW("overview", "Обзор", R.drawable.ic_profile_grid),
    WALL("wall", "Стена", R.drawable.ic_chat),
    MUSIC("music", "Аудио", R.drawable.ic_music),
    PHOTOS("foto", "Фото", R.drawable.ic_gallery),
    FRIENDS("friends", "Друзья", R.drawable.ic_friends);

    companion object {
        fun fromKey(key: String?): ProfileTab =
            values().firstOrNull { it.key == key } ?: OVERVIEW
    }
}

@Composable
fun ProfileBottomTabs(
    active: ProfileTab,
    isOwn: Boolean,
    onSelect: (ProfileTab) -> Unit,
    onSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier
            .fillMaxWidth()
            .background(McColors.BgAlt),
    ) {
        Box(Modifier.fillMaxWidth().height(2.dp).background(McColors.Border))
        Row(
            Modifier
                .fillMaxWidth()
                .height(53.59.dp)
                .padding(start = 6.dp, end = 6.dp, top = 6.dp, bottom = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.Top,
        ) {
            ProfileTab.values().forEach { tab ->
                ProfileTabItem(
                    tab = tab,
                    active = tab == active,
                    onClick = { onSelect(tab) },
                    modifier = Modifier.weight(1f).height(43.59.dp),
                )
            }
            if (isOwn) {
                Box(
                    Modifier
                        .size(width = 44.dp, height = 43.59.dp)
                        .border(2.dp, Color.Transparent)
                        .clickable(onClick = onSettings),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painterResource(R.drawable.ic_settings),
                        contentDescription = "Настроить блоки",
                        tint = McColors.TextMuted,
                        modifier = Modifier.size(17.59.dp),
                    )
                }
            }
        }
        Box(Modifier.fillMaxWidth().windowInsetsBottomHeight(WindowInsets.navigationBars))
    }
}

@Composable
private fun ProfileTabItem(
    tab: ProfileTab,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .background(if (active) McColors.Green else Color.Transparent)
            .border(2.dp, if (active) McColors.Border else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(2.dp)
            .padding(vertical = 4.dp, horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Icon(
            painterResource(tab.icon),
            contentDescription = tab.label,
            tint = if (active) McColors.GreenInk else McColors.TextMuted,
            modifier = Modifier.size(17.59.dp),
        )
        Text(
            text = tab.label.uppercase(),
            style = McText.Base.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 8.sp,
                lineHeight = 12.sp,
                letterSpacing = 0.32.sp,
            ),
            color = if (active) McColors.GreenInk else McColors.TextMuted,
            maxLines = 1,
            overflow = TextOverflow.Clip,
            textAlign = TextAlign.Center,
        )
    }
}
