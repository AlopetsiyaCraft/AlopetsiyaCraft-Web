package ru.alopetsiyacraft.app.ui.profile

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import ru.alopetsiyacraft.app.core.net.FriendPreviewDto
import ru.alopetsiyacraft.app.core.net.FriendUserDto
import ru.alopetsiyacraft.app.core.net.MobileProfileDto
import ru.alopetsiyacraft.app.ui.LocalAppContainer
import ru.alopetsiyacraft.app.ui.components.McButton
import ru.alopetsiyacraft.app.ui.components.PlayerHead
import ru.alopetsiyacraft.app.ui.components.mcInset
import ru.alopetsiyacraft.app.ui.components.mcSurface
import ru.alopetsiyacraft.app.ui.theme.McColors
import ru.alopetsiyacraft.app.ui.theme.McText
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private data class FriendItem(
    val id: Long,
    val nickname: String,
    val skinUrl: String?,
    val since: Long?,
)

private data class FriendsData(
    val accepted: List<FriendItem>,
    val incoming: List<FriendItem>,
    val outgoing: List<FriendItem>,
)

private val FRIEND_DATE = DateTimeFormatter.ofPattern("dd.MM.yyyy")

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileFriendsTab(
    profile: MobileProfileDto,
    vm: ProfileViewModel,
    onOpenProfile: (String) -> Unit,
) {
    val api = LocalAppContainer.current?.api
    val scope = rememberCoroutineScope()
    var data by remember(profile.id) { mutableStateOf<FriendsData?>(null) }
    var loading by remember(profile.id) { mutableStateOf(true) }
    var error by remember(profile.id) { mutableStateOf<String?>(null) }
    var query by remember { mutableStateOf("") }
    var results by remember { mutableStateOf<List<FriendPreviewDto>>(emptyList()) }
    var searching by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    var busyId by remember { mutableStateOf<Long?>(null) }

    fun toItem(entry: FriendPreviewDto): FriendItem = FriendItem(
        id = entry.id,
        nickname = entry.nickname,
        skinUrl = entry.skinUrl,
        since = parseFriendIso(entry.since),
    )

    fun load() {
        if (data == null) loading = true
        error = null
        scope.launch {
            runCatching {
                if (profile.isOwn) {
                    val response = api?.getFriends() ?: error("Нет соединения")
                    val accepted = response.accepted.map {
                        FriendItem(it.id, it.nickname, it.skinUrl, it.since)
                    }
                    vm.syncFriends(response.accepted)
                    FriendsData(
                        accepted = accepted,
                        incoming = response.incoming.map { FriendItem(it.id, it.nickname, it.skinUrl, it.since) },
                        outgoing = response.outgoing.map { FriendItem(it.id, it.nickname, it.skinUrl, it.since) },
                    )
                } else {
                    val response = api?.getProfileFriends(profile.nickname) ?: error("Нет соединения")
                    FriendsData(
                        accepted = response.accepted.map(::toItem),
                        incoming = emptyList(),
                        outgoing = emptyList(),
                    )
                }
            }.onSuccess {
                data = it
                loading = false
            }.onFailure {
                error = it.message ?: "Не удалось загрузить друзей"
                loading = false
            }
        }
    }

    fun search() {
        val q = query.trim()
        if (q.length < 2 || searching) return
        searching = true
        message = null
        scope.launch {
            runCatching { api?.searchUsers(q) ?: emptyList() }
                .onSuccess { list ->
                    results = list.filter { it.nickname != profile.nickname }
                }
                .onFailure { message = it.message ?: "Ошибка поиска" }
            searching = false
        }
    }

    fun sendRequest(nickname: String) {
        if (busyId != null) return
        busyId = 0L
        message = null
        scope.launch {
            runCatching { api?.requestFriend(nickname) ?: error("Нет соединения") }
                .onSuccess {
                    message = it.message ?: "Заявка отправлена"
                    query = ""
                    results = emptyList()
                    load()
                }
                .onFailure { message = it.message ?: "Ошибка" }
            busyId = null
        }
    }

    fun respond(userId: Long, accept: Boolean) {
        if (busyId != null) return
        busyId = userId
        message = null
        scope.launch {
            runCatching { api?.respondFriend(userId, accept) ?: error("Нет соединения") }
                .onSuccess {
                    message = if (accept) "Вы друзья!" else "Заявка отклонена"
                    load()
                }
                .onFailure { message = it.message ?: "Ошибка" }
            busyId = null
        }
    }

    fun remove(userId: Long) {
        if (busyId != null) return
        busyId = userId
        message = null
        scope.launch {
            runCatching { api?.deleteFriend(userId) ?: error("Нет соединения") }
                .onSuccess {
                    message = "Готово"
                    load()
                }
                .onFailure { message = it.message ?: "Ошибка" }
            busyId = null
        }
    }

    LaunchedEffect(profile.id, profile.isOwn) { load() }

    val titleShadow = Shadow(
        color = Color(0x8C000000),
        offset = Offset(
            with(LocalDensity.current) { 3.dp.toPx() },
            with(LocalDensity.current) { 3.dp.toPx() },
        ),
    )

    if (profile.isOwn) {
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(24.dp)) {
            Title("ДРУЗЬЯ", titleShadow, height = 22.8.dp)
            AddFriendPanel(
                query = query,
                onQueryChange = { query = it; message = null },
                searching = searching,
                onSearch = { search() },
                results = results,
                data = data,
                busy = busyId != null,
                message = message,
                onAdd = { sendRequest(it) },
            )
            MyFriendsSection(
                data = data,
                loading = loading,
                error = error,
                busyId = busyId,
                onOpenProfile = onOpenProfile,
                onRemove = { remove(it) },
                onRetry = { load() },
            )
            if (!data?.incoming.isNullOrEmpty()) {
                IncomingSection(
                    items = data!!.incoming,
                    busyId = busyId,
                    onOpenProfile = onOpenProfile,
                    onRespond = { id, accept -> respond(id, accept) },
                )
            }
            if (!data?.outgoing.isNullOrEmpty()) {
                OutgoingSection(
                    items = data!!.outgoing,
                    busyId = busyId,
                    onOpenProfile = onOpenProfile,
                    onCancel = { remove(it) },
                )
            }
        }
    } else {
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            PublicFriendsTitle(
                nickname = profile.nickname,
                count = data?.accepted?.size ?: 0,
                shadow = titleShadow,
            )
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
                        Text(error ?: "Не удалось загрузить друзей", style = McText.Body14, color = McColors.Red)
                        Spacer(Modifier.height(12.dp))
                        McButton(text = "Повторить", onClick = { load() })
                    }
                }
                data?.accepted.isNullOrEmpty() -> Box(
                    Modifier.fillMaxWidth().height(104.dp).mcInset(),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        "У этого игрока пока нет друзей.",
                        style = McText.Body14,
                        color = McColors.TextMuted,
                    )
                }
                else -> PublicFriendGrid(data!!.accepted, onOpenProfile)
            }
        }
    }
}

@Composable
private fun Title(text: String, shadow: Shadow, height: androidx.compose.ui.unit.Dp = 25.dp) {
    Box(Modifier.fillMaxWidth().height(height), contentAlignment = Alignment.CenterStart) {
        Text(
            text,
            style = McText.Base.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                lineHeight = 22.8.sp,
                letterSpacing = 0.96.sp,
                shadow = shadow,
            ),
            color = McColors.Text,
            maxLines = 1,
        )
    }
}

@Composable
private fun PublicFriendsTitle(nickname: String, count: Int, shadow: Shadow) {
    Box(Modifier.fillMaxWidth().height(25.dp), contentAlignment = Alignment.CenterStart) {
        Row {
            Text(
                "ДРУЗЬЯ ",
                style = McText.Base.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp,
                    lineHeight = 22.8.sp,
                    letterSpacing = 0.96.sp,
                    shadow = shadow,
                ),
                color = McColors.Text,
                maxLines = 1,
                modifier = Modifier.alignByBaseline(),
            )
            Text(
                nickname.uppercase(Locale.ROOT),
                style = McText.Base.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp,
                    lineHeight = 22.8.sp,
                    letterSpacing = 0.96.sp,
                    shadow = shadow,
                ),
                color = McColors.GreenLight,
                maxLines = 1,
                modifier = Modifier.alignByBaseline(),
            )
            Spacer(Modifier.width(8.dp))
            Text(
                "($count)",
                style = McText.Body14,
                color = McColors.TextMuted,
                maxLines = 1,
                modifier = Modifier.alignByBaseline(),
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddFriendPanel(
    query: String,
    onQueryChange: (String) -> Unit,
    searching: Boolean,
    onSearch: () -> Unit,
    results: List<FriendPreviewDto>,
    data: FriendsData?,
    busy: Boolean,
    message: String?,
    onAdd: (String) -> Unit,
) {
    Box(Modifier.fillMaxWidth().mcSurface()) {
        Column(Modifier.padding(2.dp).padding(16.dp)) {
            Text(
                "Добавить в друзья",
                style = McText.Base.copy(
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                ),
                color = McColors.Text,
            )
            Spacer(Modifier.height(12.dp))
            Row(
                Modifier.fillMaxWidth().height(42.84.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                FriendSearchInput(
                    value = query,
                    onValueChange = onQueryChange,
                    onSearch = onSearch,
                    modifier = Modifier.weight(1f).height(42.84.dp),
                )
                McButton(
                    text = if (searching) "…" else "Найти",
                    onClick = onSearch,
                    primary = true,
                    enabled = query.trim().length >= 2 && !searching,
                    modifier = Modifier.width(85.25.dp).height(42.84.dp),
                    style = McText.Body14.copy(fontWeight = FontWeight.SemiBold),
                    contentPadding = PaddingValues(horizontal = 15.2.dp, vertical = 8.dp),
                )
            }
            if (results.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    results.forEach { user ->
                        val accepted = data?.accepted?.any { it.id == user.id } == true
                        val outgoing = data?.outgoing?.any { it.id == user.id } == true
                        val incoming = data?.incoming?.any { it.id == user.id } == true
                        val label = when {
                            accepted -> "В друзьях"
                            outgoing -> "Заявка отправлена"
                            incoming -> "Заявка вам"
                            else -> "Добавить"
                        }
                        Row(
                            Modifier.mcInset().padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            PlayerHead(user.skinUrl, user.nickname, 28.dp)
                            Text(
                                user.nickname,
                                style = McText.Body14,
                                color = McColors.Text,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            McButton(
                                text = label,
                                onClick = { onAdd(user.nickname) },
                                primary = true,
                                enabled = !accepted && !outgoing && !incoming && !busy,
                                modifier = Modifier.height(32.dp),
                                style = McText.Body12.copy(fontWeight = FontWeight.SemiBold),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            )
                        }
                    }
                }
            }
            if (message != null) {
                Spacer(Modifier.height(8.dp))
                Text(message, style = McText.Body14, color = McColors.TextSecondary)
            }
        }
    }
}

@Composable
private fun FriendSearchInput(
    value: String,
    onValueChange: (String) -> Unit,
    onSearch: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier
            .fillMaxWidth()
            .mcInset()
            .padding(2.dp)
            .padding(horizontal = 11.2.dp, vertical = 8.dp),
        singleLine = true,
        textStyle = McText.Base.copy(fontSize = 14.sp, lineHeight = 20.sp, color = McColors.Text),
        cursorBrush = SolidColor(McColors.Text),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text, imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { onSearch() }),
        decorationBox = { inner ->
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.CenterStart) {
                if (value.isEmpty()) {
                    Text(
                        "Ник или часть ника",
                        style = McText.Base.copy(fontSize = 14.sp, lineHeight = 20.sp),
                        color = McColors.TextMuted.copy(alpha = 0.45f),
                        maxLines = 1,
                    )
                }
                inner()
            }
        },
    )
}

@Composable
private fun MyFriendsSection(
    data: FriendsData?,
    loading: Boolean,
    error: String?,
    busyId: Long?,
    onOpenProfile: (String) -> Unit,
    onRemove: (Long) -> Unit,
    onRetry: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionHeading("Мои друзья", data?.accepted?.size ?: 0)
        when {
            loading -> Text("Загрузка…", style = McText.Body14, color = McColors.TextMuted)
            error != null -> Row(verticalAlignment = Alignment.CenterVertically) {
                Text(error, style = McText.Body14, color = McColors.Red)
                Spacer(Modifier.width(8.dp))
                Text(
                    "Повторить",
                    style = McText.Body14,
                    color = McColors.GreenLight,
                    modifier = Modifier.clickable(onClick = onRetry),
                )
            }
            data?.accepted.isNullOrEmpty() -> Text(
                "У вас пока нет друзей.",
                style = McText.Body14,
                color = McColors.TextMuted,
            )
            else -> Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                // The site keeps the self list one column at 375 (`sm:grid-cols-2`
                // only starts at 640 px), so the “в друзьях с …” line stays readable.
                data!!.accepted.forEach { friend ->
                    AcceptedFriendCard(
                        friend = friend,
                        modifier = Modifier.fillMaxWidth(),
                        busy = busyId == friend.id,
                        onOpenProfile = onOpenProfile,
                        onRemove = onRemove,
                    )
                }
            }
        }
    }
}

@Composable
private fun PublicFriendGrid(friends: List<FriendItem>, onOpenProfile: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        friends.chunked(2).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                row.forEach { friend ->
                    PublicFriendCard(friend, Modifier.weight(1f), onOpenProfile)
                }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun PublicFriendCard(
    friend: FriendItem,
    modifier: Modifier,
    onOpenProfile: (String) -> Unit,
) {
    Box(
        modifier
            .height(58.39.dp)
            .mcSurface()
            .clickable { onOpenProfile(friend.nickname) },
    ) {
        Row(
            Modifier.fillMaxSize().padding(2.dp).padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            PlayerHead(friend.skinUrl, friend.nickname, 32.dp)
            Column(Modifier.weight(1f)) {
                Text(
                    friend.nickname,
                    style = McText.Base.copy(
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        fontWeight = FontWeight.Medium,
                    ),
                    color = McColors.Text,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (friend.since != null) {
                    Text(
                        "с ${friendDate(friend.since)}",
                        style = McText.Base.copy(fontSize = 9.6.sp, lineHeight = 14.4.sp),
                        color = McColors.TextMuted,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
private fun AcceptedFriendCard(
    friend: FriendItem,
    modifier: Modifier,
    busy: Boolean,
    onOpenProfile: (String) -> Unit,
    onRemove: (Long) -> Unit,
) {
    Box(modifier.mcSurface()) {
        Column(Modifier.padding(2.dp).padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PlayerHead(friend.skinUrl, friend.nickname, 48.dp)
                Column(Modifier.weight(1f)) {
                    Text(
                        friend.nickname,
                        style = McText.Base.copy(fontSize = 14.sp, lineHeight = 20.sp),
                        color = McColors.Text,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.clickable { onOpenProfile(friend.nickname) },
                    )
                    if (friend.since != null) {
                        Text(
                            "в друзьях с ${friendDate(friend.since)}",
                            style = McText.Body12,
                            color = McColors.TextMuted,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
        Text(
            "✕",
            style = McText.Body12,
            color = McColors.TextMuted,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .clickable(enabled = !busy) { onRemove(friend.id) }
                .padding(6.dp),
        )
    }
}

@Composable
private fun SectionHeading(title: String, count: Int) {
    Row {
        Text(
            title,
            style = McText.Base.copy(
                fontSize = 18.sp,
                lineHeight = 28.sp,
                fontWeight = FontWeight.SemiBold,
            ),
            color = McColors.Text,
            modifier = Modifier.alignByBaseline(),
        )
        Spacer(Modifier.width(8.dp))
        Text(
            "($count)",
            style = McText.Base.copy(fontSize = 14.sp, lineHeight = 19.sp),
            color = McColors.TextMuted,
            modifier = Modifier.alignByBaseline(),
        )
    }
}

@Composable
private fun IncomingSection(
    items: List<FriendItem>,
    busyId: Long?,
    onOpenProfile: (String) -> Unit,
    onRespond: (Long, Boolean) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionHeading("Входящие заявки", items.size)
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items.forEach { friend ->
                Box(Modifier.fillMaxWidth().mcSurface()) {
                    Row(
                        Modifier.padding(2.dp).padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        PlayerHead(friend.skinUrl, friend.nickname, 48.dp)
                        Column(Modifier.weight(1f)) {
                            Text(
                                friend.nickname,
                                style = McText.Body14.copy(fontWeight = FontWeight.Medium),
                                color = McColors.Text,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.clickable { onOpenProfile(friend.nickname) },
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                McButton(
                                    text = "Принять",
                                    onClick = { onRespond(friend.id, true) },
                                    primary = true,
                                    enabled = busyId == null,
                                    modifier = Modifier.height(32.dp),
                                    style = McText.Body12.copy(fontWeight = FontWeight.SemiBold),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                )
                                McButton(
                                    text = "Отклонить",
                                    onClick = { onRespond(friend.id, false) },
                                    enabled = busyId == null,
                                    modifier = Modifier.height(32.dp),
                                    style = McText.Body12.copy(fontWeight = FontWeight.SemiBold),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OutgoingSection(
    items: List<FriendItem>,
    busyId: Long?,
    onOpenProfile: (String) -> Unit,
    onCancel: (Long) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionHeading("Исходящие заявки", items.size)
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items.forEach { friend ->
                Box(Modifier.fillMaxWidth().mcSurface()) {
                    Row(
                        Modifier.padding(2.dp).padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        PlayerHead(friend.skinUrl, friend.nickname, 48.dp)
                        Column(Modifier.weight(1f)) {
                            Text(
                                friend.nickname,
                                style = McText.Body14.copy(fontWeight = FontWeight.Medium),
                                color = McColors.Text,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.clickable { onOpenProfile(friend.nickname) },
                            )
                            Text(
                                "Заявка отправлена",
                                style = McText.Body12,
                                color = McColors.TextMuted,
                            )
                        }
                    }
                    Text(
                        "✕",
                        style = McText.Body12,
                        color = McColors.TextMuted,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .clickable(enabled = busyId == null) { onCancel(friend.id) }
                            .padding(6.dp),
                    )
                }
            }
        }
    }
}

private fun parseFriendIso(value: String?): Long? {
    if (value.isNullOrBlank()) return null
    return runCatching { Instant.parse(value).toEpochMilli() }.getOrNull()
}

private fun friendDate(ts: Long): String =
    Instant.ofEpochMilli(ts).atZone(ZoneId.systemDefault()).toLocalDate().format(FRIEND_DATE)
