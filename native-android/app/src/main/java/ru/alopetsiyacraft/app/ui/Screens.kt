package ru.alopetsiyacraft.app.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Login
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import coil.compose.AsyncImage
import kotlinx.coroutines.launch
import ru.alopetsiyacraft.app.R
import ru.alopetsiyacraft.app.data.AchievementRow
import ru.alopetsiyacraft.app.data.Api
import ru.alopetsiyacraft.app.data.ChatMessage
import ru.alopetsiyacraft.app.data.PlayerRow
import ru.alopetsiyacraft.app.data.Prefs
import ru.alopetsiyacraft.app.data.Session
import ru.alopetsiyacraft.app.data.Summary
import ru.alopetsiyacraft.app.widget.SummaryUpdateWorker

private enum class Stage { SETUP, LOGIN, MAIN }

@Composable
fun AppRoot() {
    val context = LocalContext.current
    var stage by remember {
        mutableStateOf(if (Prefs.serverUrl(context) == null) Stage.SETUP else Stage.MAIN)
    }

    when (stage) {
        Stage.SETUP -> SetupScreen(
            initial = Prefs.serverUrl(context).orEmpty(),
            onConnected = {
                stage = Stage.LOGIN
            },
        )

        Stage.LOGIN -> LoginScreen(
            onDone = { stage = Stage.MAIN },
            onSkip = { stage = Stage.MAIN },
            onBack = { stage = Stage.SETUP },
        )

        Stage.MAIN -> MainScreen(
            onLoginRequest = { stage = Stage.LOGIN },
            onChangeServer = { stage = Stage.SETUP },
            onLogout = {
                Api.logout(context)
                stage = Stage.LOGIN
            },
        )
    }
}

/* ------------------------------- общие блоки ------------------------- */

@Composable
private fun PixelPanel(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(4.dp),
        color = Panel,
        border = BorderStroke(2.dp, Color.Black),
    ) {
        Box(Modifier.padding(12.dp)) { content() }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text.uppercase(),
        style = androidx.compose.material3.MaterialTheme.typography.titleSmall,
        color = Muted,
        modifier = Modifier.padding(bottom = 8.dp),
    )
}

@Composable
private fun Avatar(path: String?, size: Int = 24, fallback: Boolean = true) {
    val context = LocalContext.current
    val url = Api.absolute(context, path)
    if (url != null) {
        AsyncImage(
            model = url,
            contentDescription = null,
            modifier = Modifier
                .size(size.dp)
                .background(Color(0xFF2B2B2B), RoundedCornerShape(2.dp)),
        )
    } else if (fallback) {
        Box(
            Modifier
                .size(size.dp)
                .background(Color(0xFF2B2B2B), RoundedCornerShape(2.dp)),
        )
    }
}

private fun formatPlayTime(ticks: Long): String {
    val minutes = ticks / 20 / 60
    val hours = minutes / 60
    val rest = minutes % 60
    return if (hours > 0) "${hours} ч ${rest} мин" else "$rest мин"
}

@Composable
private fun ErrorLine(message: String?) {
    if (!message.isNullOrBlank()) {
        Text(
            text = message,
            color = Red,
            style = androidx.compose.material3.MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(top = 8.dp),
        )
    }
}

@Composable
private fun LoadingBox() {
    Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(color = Green, strokeWidth = 2.dp)
    }
}

/* ------------------------------- setup ------------------------------- */

@Composable
private fun SetupScreen(initial: String, onConnected: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var url by remember { mutableStateOf(initial.ifBlank { "http://192.168.0.187:3000" }) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Bg)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        androidx.compose.foundation.Image(
            painter = painterResource(R.mipmap.ic_launcher),
            contentDescription = null,
            modifier = Modifier.size(96.dp),
        )
        Spacer(Modifier.height(16.dp))
        Text("АлопецияКрафт", style = androidx.compose.material3.MaterialTheme.typography.titleLarge, color = TextMain)
        Spacer(Modifier.height(6.dp))
        Text(
            "Адрес сайта сервера",
            style = androidx.compose.material3.MaterialTheme.typography.bodySmall,
            color = Muted,
        )
        Spacer(Modifier.height(16.dp))

        OutlinedTextField(
            value = url,
            onValueChange = { url = it },
            singleLine = true,
            label = { Text("http://…") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri, imeAction = ImeAction.Done),
            modifier = Modifier.fillMaxWidth(),
        )
        ErrorLine(error)

        Spacer(Modifier.height(16.dp))
        Button(
            onClick = {
                loading = true
                error = null
                scope.launch {
                    try {
                        Api.summary(url.trim())
                        Prefs.setServerUrl(context, url)
                        SummaryUpdateWorker.updateNow(context)
                        onConnected()
                    } catch (e: Exception) {
                        error = "Не удалось подключиться: ${e.message ?: "ошибка сети"}"
                    } finally {
                        loading = false
                    }
                }
            },
            enabled = !loading && url.isNotBlank(),
            modifier = Modifier.fillMaxWidth(),
        ) {
            if (loading) CircularProgressIndicator(Modifier.size(18.dp), color = Color.Black, strokeWidth = 2.dp)
            else Text("Подключиться")
        }

        Spacer(Modifier.height(12.dp))
        Text(
            "Тот же адрес, что в браузере. Дома это http://192.168.0.187:3000",
            style = androidx.compose.material3.MaterialTheme.typography.bodySmall,
            color = Muted,
        )
    }
}

/* ------------------------------- login ------------------------------- */

@Composable
private fun LoginScreen(onDone: () -> Unit, onSkip: () -> Unit, onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var nickname by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Bg)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(24.dp)
            .imePadding(),
        verticalArrangement = Arrangement.Center,
    ) {
        Text("Вход", style = androidx.compose.material3.MaterialTheme.typography.titleLarge, color = TextMain)
        Spacer(Modifier.height(6.dp))
        Text(
            "Тот же ник и пароль, что на сайте",
            style = androidx.compose.material3.MaterialTheme.typography.bodySmall,
            color = Muted,
        )
        Spacer(Modifier.height(20.dp))

        OutlinedTextField(
            value = nickname,
            onValueChange = { nickname = it },
            singleLine = true,
            label = { Text("Никнейм Minecraft") },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            singleLine = true,
            label = { Text("Пароль") },
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
            modifier = Modifier.fillMaxWidth(),
        )
        ErrorLine(error)

        Spacer(Modifier.height(18.dp))
        Button(
            onClick = {
                loading = true
                error = null
                scope.launch {
                    val result = Api.login(context, nickname, password)
                    loading = false
                    if (result == null) onDone() else error = result
                }
            },
            enabled = !loading && nickname.isNotBlank() && password.isNotBlank(),
            modifier = Modifier.fillMaxWidth(),
        ) {
            if (loading) CircularProgressIndicator(Modifier.size(18.dp), color = Color.Black, strokeWidth = 2.dp)
            else Text("Войти")
        }

        Spacer(Modifier.height(8.dp))
        TextButton(onClick = onSkip, modifier = Modifier.fillMaxWidth()) {
            Text("Продолжить без входа", color = Muted)
        }
        TextButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
            Text("Сменить адрес сервера", color = Muted)
        }
    }
}

/* ------------------------------- main ------------------------------- */

private data class Tab(val route: String, val label: String, val icon: androidx.compose.ui.graphics.vector.ImageVector)

private val TABS = listOf(
    Tab("home", "Главная", Icons.Filled.Home),
    Tab("stats", "Статистика", Icons.Filled.BarChart),
    Tab("chat", "Чат", Icons.Filled.Chat),
    Tab("profile", "Профиль", Icons.Filled.Person),
)

@Composable
private fun MainScreen(
    onLoginRequest: () -> Unit,
    onChangeServer: () -> Unit,
    onLogout: () -> Unit,
) {
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val current = backStack?.destination

    Scaffold(
        containerColor = Bg,
        bottomBar = {
            NavigationBar(containerColor = Panel) {
                TABS.forEach { tab ->
                    NavigationBarItem(
                        selected = current?.hierarchy?.any { it.route == tab.route } == true,
                        onClick = {
                            navController.navigate(tab.route) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(tab.icon, contentDescription = tab.label, modifier = Modifier.size(20.dp)) },
                        label = { Text(tab.label, fontSize = 10.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Green,
                            selectedTextColor = Green,
                            unselectedIconColor = Muted,
                            unselectedTextColor = Muted,
                            indicatorColor = Color(0xFF2B2B2B),
                        ),
                    )
                }
            }
        },
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = "home",
            modifier = Modifier.padding(padding),
        ) {
            composable("home") { HomeScreen() }
            composable("stats") { StatsScreen() }
            composable("chat") { ChatScreen(onLoginRequest = onLoginRequest) }
            composable("profile") {
                ProfileScreen(
                    onLoginRequest = onLoginRequest,
                    onChangeServer = onChangeServer,
                    onLogout = onLogout,
                )
            }
        }
    }
}

/* ------------------------------- home ------------------------------- */

@Composable
private fun HomeScreen() {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    var summary by remember { mutableStateOf<Summary?>(null) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var reload by remember { mutableStateOf(0) }

    LaunchedEffect(reload) {
        loading = true
        error = null
        try {
            summary = Api.summary(context)
        } catch (e: Exception) {
            error = e.message ?: "Ошибка сети"
        } finally {
            loading = false
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(Bg).padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                androidx.compose.foundation.Image(
                    painter = painterResource(R.mipmap.ic_launcher),
                    contentDescription = null,
                    modifier = Modifier.size(40.dp),
                )
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text("АлопецияКрафт", style = androidx.compose.material3.MaterialTheme.typography.titleLarge, color = TextMain)
                    val season = summary?.season
                    Text(
                        if (season != null) "Сезон $season · Java 1.21.1" else "Minecraft-сервер",
                        style = androidx.compose.material3.MaterialTheme.typography.bodySmall,
                        color = Muted,
                    )
                }
                IconButton(onClick = { reload++ }) {
                    Icon(Icons.Filled.Refresh, contentDescription = "Обновить", tint = Muted)
                }
            }
        }

        if (loading && summary == null) item { LoadingBox() }
        item { ErrorLine(error) }

        summary?.let { data ->
            item {
                PixelPanel(Modifier.fillMaxWidth()) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        StatColumn("Онлайн", "${data.online}", Green)
                        StatColumn("Игроков", "${data.totalPlayers}", TextMain)
                        StatColumn("Сезон", data.season?.toString() ?: "—", Gold)
                    }
                }
            }

            item {
                PixelPanel(Modifier.fillMaxWidth()) {
                    Column {
                        SectionTitle("Адрес сервера")
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                data.serverAddress,
                                style = androidx.compose.material3.MaterialTheme.typography.bodyMedium,
                                color = TextMain,
                                modifier = Modifier.weight(1f),
                            )
                            IconButton(onClick = { clipboard.setText(AnnotatedString(data.serverAddress)) }) {
                                Icon(Icons.Filled.ContentCopy, contentDescription = "Скопировать", tint = Muted)
                            }
                        }
                    }
                }
            }

            if (data.players.isNotEmpty()) {
                item { Text("Топ игроков", style = androidx.compose.material3.MaterialTheme.typography.titleMedium, color = TextMain) }
                items(data.players.take(5)) { player ->
                    PlayerRowView(player)
                }
            }

            if (data.achievements.isNotEmpty()) {
                item { Text("Последние достижения", style = androidx.compose.material3.MaterialTheme.typography.titleMedium, color = TextMain) }
                items(data.achievements.take(5)) { achievement ->
                    AchievementRowView(achievement)
                }
            }

            item { Spacer(Modifier.height(8.dp)) }
        }
    }
}

@Composable
private fun StatColumn(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = androidx.compose.material3.MaterialTheme.typography.titleLarge, color = color)
        Text(label.uppercase(), style = androidx.compose.material3.MaterialTheme.typography.bodySmall, color = Muted)
    }
}

@Composable
private fun PlayerRowView(player: PlayerRow) {
    PixelPanel(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Avatar(player.skinUrl, 26)
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(player.nickname, style = androidx.compose.material3.MaterialTheme.typography.bodyMedium, color = TextMain)
                Text(
                    formatPlayTime(player.playTime),
                    style = androidx.compose.material3.MaterialTheme.typography.bodySmall,
                    color = Muted,
                )
            }
            if (player.online) {
                Box(Modifier.size(8.dp).background(Green, RoundedCornerShape(1.dp)))
            }
        }
    }
}

@Composable
private fun AchievementRowView(achievement: AchievementRow) {
    PixelPanel(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Avatar(achievement.skinUrl, 22)
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    achievement.title,
                    style = androidx.compose.material3.MaterialTheme.typography.bodyMedium,
                    color = TextMain,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    achievement.nickname,
                    style = androidx.compose.material3.MaterialTheme.typography.bodySmall,
                    color = Green,
                )
            }
        }
    }
}

/* ------------------------------- stats ------------------------------- */

@Composable
private fun StatsScreen() {
    val context = LocalContext.current
    var players by remember { mutableStateOf<List<PlayerRow>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var query by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        try {
            players = Api.summary(context).players
        } catch (e: Exception) {
            error = e.message ?: "Ошибка сети"
        } finally {
            loading = false
        }
    }

    val filtered = remember(players, query) {
        if (query.isBlank()) players
        else players.filter { it.nickname.contains(query.trim(), ignoreCase = true) }
    }

    Column(Modifier.fillMaxSize().background(Bg).padding(16.dp)) {
        Text("Статистика", style = androidx.compose.material3.MaterialTheme.typography.titleLarge, color = TextMain)
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            singleLine = true,
            placeholder = { Text("Поиск игрока") },
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(10.dp))
        if (loading) LoadingBox()
        ErrorLine(error)

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(filtered) { player ->
                val rank = players.indexOf(player) + 1
                PixelPanel(Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "$rank",
                            style = androidx.compose.material3.MaterialTheme.typography.titleSmall,
                            color = if (rank <= 3) Gold else Muted,
                            modifier = Modifier.width(28.dp),
                        )
                        Avatar(player.skinUrl, 26)
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(player.nickname, style = androidx.compose.material3.MaterialTheme.typography.bodyMedium, color = TextMain)
                            Text(
                                formatPlayTime(player.playTime),
                                style = androidx.compose.material3.MaterialTheme.typography.bodySmall,
                                color = Muted,
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("${player.blocksMined} блоков", style = androidx.compose.material3.MaterialTheme.typography.bodySmall, color = Muted)
                            Text("${player.deaths} смертей", style = androidx.compose.material3.MaterialTheme.typography.bodySmall, color = Muted)
                        }
                    }
                }
            }
        }
    }
}

/* ------------------------------- chat ------------------------------- */

@Composable
private fun ChatScreen(onLoginRequest: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var messages by remember { mutableStateOf<List<ChatMessage>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var text by remember { mutableStateOf("") }
    var sending by remember { mutableStateOf(false) }
    var needsLogin by remember { mutableStateOf(false) }

    suspend fun load() {
        try {
            val summary = runCatching { Api.summary(context) }.getOrNull()
            messages = Api.chat(context, summary?.season, 50)
            error = null
        } catch (e: Exception) {
            error = e.message ?: "Ошибка сети"
        } finally {
            loading = false
        }
    }

    LaunchedEffect(Unit) { load() }

    Column(Modifier.fillMaxSize().background(Bg).imePadding()) {
        Row(
            Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Чат", style = androidx.compose.material3.MaterialTheme.typography.titleLarge, color = TextMain, modifier = Modifier.weight(1f))
            IconButton(onClick = { scope.launch { load() } }) {
                Icon(Icons.Filled.Refresh, contentDescription = "Обновить", tint = Muted)
            }
        }

        if (loading) LoadingBox()
        ErrorLine(error)
        if (needsLogin) {
            TextButton(onClick = onLoginRequest) {
                Text("Войдите, чтобы писать в чат", color = Gold)
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            items(messages) { message ->
                PixelPanel(Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.Top) {
                        Avatar(message.skinUrl, 20)
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text(message.nickname, style = androidx.compose.material3.MaterialTheme.typography.bodySmall, color = Green)
                            Text(message.message, style = androidx.compose.material3.MaterialTheme.typography.bodyMedium, color = TextMain)
                        }
                    }
                }
            }
        }

        Row(
            Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                singleLine = false,
                maxLines = 3,
                placeholder = { Text("Сообщение") },
                modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.width(8.dp))
            IconButton(
                enabled = !sending && text.isNotBlank(),
                onClick = {
                    sending = true
                    scope.launch {
                        val summary = runCatching { Api.summary(context) }.getOrNull()
                        val result = Api.sendChat(context, text.trim(), summary?.season)
                        sending = false
                        if (result == null) {
                            text = ""
                            needsLogin = false
                            load()
                        } else {
                            needsLogin = result.contains("войти", ignoreCase = true)
                            error = result
                        }
                    }
                },
            ) {
                Icon(Icons.Filled.Send, contentDescription = "Отправить", tint = Green)
            }
        }
    }
}

/* ------------------------------- profile ------------------------------- */

@Composable
private fun ProfileScreen(
    onLoginRequest: () -> Unit,
    onChangeServer: () -> Unit,
    onLogout: () -> Unit,
) {
    val context = LocalContext.current
    var session by remember { mutableStateOf<Session?>(null) }
    var loading by remember { mutableStateOf(true) }
    val server = Prefs.serverUrl(context).orEmpty()

    LaunchedEffect(Unit) {
        session = Api.session(context)
        loading = false
    }

    Column(Modifier.fillMaxSize().background(Bg).padding(16.dp)) {
        Text("Профиль", style = androidx.compose.material3.MaterialTheme.typography.titleLarge, color = TextMain)
        Spacer(Modifier.height(14.dp))

        if (loading) LoadingBox()

        val name = session?.user?.name
        if (!name.isNullOrBlank()) {
            PixelPanel(Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Avatar("/api/chat/head?nickname=$name", 40)
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(name, style = androidx.compose.material3.MaterialTheme.typography.titleMedium, color = TextMain)
                        Text("Вы вошли в аккаунт", style = androidx.compose.material3.MaterialTheme.typography.bodySmall, color = Green)
                    }
                }
            }
        } else if (!loading) {
            PixelPanel(Modifier.fillMaxWidth()) {
                Column {
                    Text("Вы не вошли", style = androidx.compose.material3.MaterialTheme.typography.bodyMedium, color = TextMain)
                    Spacer(Modifier.height(8.dp))
                    Button(onClick = onLoginRequest, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Filled.Login, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Войти")
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        PixelPanel(Modifier.fillMaxWidth()) {
            Column {
                SectionTitle("Сервер")
                Text(server, style = androidx.compose.material3.MaterialTheme.typography.bodySmall, color = TextMain)
                Spacer(Modifier.height(10.dp))
                Button(onClick = onChangeServer, modifier = Modifier.fillMaxWidth()) {
                    Text("Сменить адрес")
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        PixelPanel(Modifier.fillMaxWidth()) {
            Column {
                SectionTitle("Сайт")
                TextButton(
                    onClick = {
                        runCatching {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(server)))
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Открыть сайт в браузере", color = Blue)
                }
            }
        }

        if (!name.isNullOrBlank()) {
            Spacer(Modifier.height(12.dp))
            TextButton(
                onClick = onLogout,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.Filled.Logout, contentDescription = null, tint = Red, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Выйти", color = Red)
            }
        }
    }
}
