package ru.alopetsiyacraft.mobile.ui

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.launch
import ru.alopetsiyacraft.mobile.data.Api
import ru.alopetsiyacraft.mobile.data.AchievementRow
import ru.alopetsiyacraft.mobile.data.Me
import ru.alopetsiyacraft.mobile.data.PlayerRow as PlayerRowData
import ru.alopetsiyacraft.mobile.data.Prefs
import ru.alopetsiyacraft.mobile.data.Summary
import ru.alopetsiyacraft.mobile.ui.components.Chip
import ru.alopetsiyacraft.mobile.ui.components.EmptyLine
import ru.alopetsiyacraft.mobile.ui.components.ErrorLine
import ru.alopetsiyacraft.mobile.ui.components.HeadAvatar
import ru.alopetsiyacraft.mobile.ui.components.LoadingBox
import ru.alopetsiyacraft.mobile.ui.components.LogoBlock
import ru.alopetsiyacraft.mobile.ui.components.McPanel
import ru.alopetsiyacraft.mobile.ui.components.PixelButton
import ru.alopetsiyacraft.mobile.ui.components.PlayerRow
import ru.alopetsiyacraft.mobile.ui.components.StatCell
import ru.alopetsiyacraft.mobile.ui.components.StarryBackground
import ru.alopetsiyacraft.mobile.ui.theme.Bg
import ru.alopetsiyacraft.mobile.ui.theme.BgAlt
import ru.alopetsiyacraft.mobile.ui.theme.Blue
import ru.alopetsiyacraft.mobile.ui.theme.Card
import ru.alopetsiyacraft.mobile.ui.theme.CardAlt
import ru.alopetsiyacraft.mobile.ui.theme.Gold
import ru.alopetsiyacraft.mobile.ui.theme.Green
import ru.alopetsiyacraft.mobile.ui.theme.GreenLight
import ru.alopetsiyacraft.mobile.ui.theme.Line
import ru.alopetsiyacraft.mobile.ui.theme.Muted
import ru.alopetsiyacraft.mobile.ui.theme.Red
import ru.alopetsiyacraft.mobile.ui.theme.TextMain
import ru.alopetsiyacraft.mobile.ui.theme.TextSecondary

@Composable
fun AppRoot() {
    val context = LocalContext.current
    var ready by remember { mutableStateOf(Prefs.serverUrl(context) != null) }

    if (!ready) {
        SetupScreen(onConnected = { ready = true })
    } else {
        MainApp()
    }
}

/* ------------------------------- setup -------------------------------- */

@Composable
private fun SetupScreen(onConnected: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var url by remember { mutableStateOf("http://192.168.0.187:3000") }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    StarryBackground {
        Column(
            Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing).padding(20.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            LogoBlock(40)
            Spacer(Modifier.height(10.dp))
            BrandTitle(24)
            Spacer(Modifier.height(18.dp))
            McPanel("Подключение", accent = true) {
                Text(
                    "Адрес сайта сервера — тот же, что в браузере.",
                    color = TextSecondary,
                    fontSize = 11.sp,
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = url,
                    onValueChange = { url = it },
                    singleLine = true,
                    placeholder = { Text("http://…", fontSize = 12.sp) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri, imeAction = ImeAction.Done),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(0.dp),
                    colors = fieldColors(),
                )
                ErrorLine(error)
                Spacer(Modifier.height(10.dp))
                PixelButton(
                    if (loading) "Подключение…" else "Подключиться",
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !loading && url.isNotBlank(),
                    onClick = {
                        loading = true
                        error = null
                        scope.launch {
                            try {
                                Api.summary(url.trim())
                                Prefs.setServerUrl(context, url)
                                onConnected()
                            } catch (e: Exception) {
                                error = "Не удалось подключиться: ${e.message ?: "ошибка сети"}"
                            } finally {
                                loading = false
                            }
                        }
                    },
                )
            }
        }
    }
}

/* ------------------------------- main --------------------------------- */

private data class MenuItem(val label: String, val route: String, val icon: ImageVector)

private val MENU = listOf(
    MenuItem("Главная", "home", Icons.Filled.Home),
    MenuItem("Статистика", "stats", Icons.Filled.BarChart),
    MenuItem("Чат", "chat", Icons.Filled.Chat),
    MenuItem("Профиль", "profile", Icons.Filled.Person),
)

@Composable
private fun MainApp() {
    val context = LocalContext.current
    val navController = rememberNavController()
    var me by remember { mutableStateOf<Me?>(null) }
    var menuOpen by remember { mutableStateOf(false) }
    var showLogin by remember { mutableStateOf(false) }
    var tick by remember { mutableStateOf(0) }

    LaunchedEffect(tick) { me = Api.me(context) }

    fun refresh() { tick++ }
    fun go(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    if (showLogin) {
        LoginScreen(
            onDone = { showLogin = false; refresh(); go("profile") },
            onClose = { showLogin = false },
        )
        return
    }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().background(Bg)) {
            AppHeader(
                nickname = me?.nickname,
                skinUrl = me?.skinUrl,
                onLogin = { showLogin = true },
                onMenu = { menuOpen = true },
                onProfile = { go("profile") },
            )
            NavHost(
                navController = navController,
                startDestination = "home",
                modifier = Modifier.weight(1f).navigationBarsPadding(),
            ) {
                composable("home") { HomeScreen(onLogin = { showLogin = true }) }
                composable("stats") { StatsScreen() }
                composable("chat") { ChatPlaceholder() }
                composable("profile") {
                    ProfileScreen(
                        me = me,
                        onLogin = { showLogin = true },
                        onLogout = {
                            Api.logout(context)
                            me = null
                            refresh()
                            go("home")
                        },
                        onRefresh = { refresh() },
                    )
                }
            }
        }

        if (menuOpen) {
            MenuPanel(
                me = me,
                onClose = { menuOpen = false },
                onNavigate = { route -> menuOpen = false; go(route) },
                onLogin = { menuOpen = false; showLogin = true },
                onLogout = {
                    Api.logout(context)
                    me = null
                    refresh()
                    menuOpen = false
                    go("home")
                },
            )
        }
    }
}

@Composable
private fun AppHeader(
    nickname: String?,
    skinUrl: String?,
    onLogin: () -> Unit,
    onMenu: () -> Unit,
    onProfile: () -> Unit,
) {
    Column(Modifier.fillMaxWidth().statusBarsPadding()) {
        Box(Modifier.fillMaxWidth().height(4.dp).background(Green))
        Row(
            Modifier
                .fillMaxWidth()
                .height(54.dp)
                .background(BgAlt)
                .border(2.dp, Line)
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            LogoBlock()
            Spacer(Modifier.width(8.dp))
            BrandTitle(17, Modifier.weight(1f))
            if (nickname != null) {
                Row(Modifier.clickable { onProfile() }, verticalAlignment = Alignment.CenterVertically) {
                    HeadAvatar(skinUrl, 26, nickname)
                    Spacer(Modifier.width(6.dp))
                    Text(
                        nickname,
                        color = TextSecondary,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.width(70.dp),
                    )
                }
                Spacer(Modifier.width(8.dp))
            } else {
                PixelButton("Войти", onLogin)
                Spacer(Modifier.width(8.dp))
            }
            Icon(
                Icons.Filled.Menu,
                contentDescription = "Меню",
                tint = TextMain,
                modifier = Modifier.size(26.dp).clickable { onMenu() },
            )
        }
    }
}

@Composable
private fun MenuPanel(
    me: Me?,
    onClose: () -> Unit,
    onNavigate: (String) -> Unit,
    onLogin: () -> Unit,
    onLogout: () -> Unit,
) {
    Box(Modifier.fillMaxSize()) {
        Box(Modifier.fillMaxSize().background(Color(0x99000000)).clickable { onClose() })
        Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.End) {
            Column(
                Modifier
                    .width(300.dp)
                    .fillMaxHeight()
                    .background(Card)
                    .border(2.dp, Line)
                    .statusBarsPadding()
                    .navigationBarsPadding()
            ) {
                Box(Modifier.fillMaxWidth().height(4.dp).background(Green))
                Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    LogoBlock(26)
                    Spacer(Modifier.width(8.dp))
                    BrandTitle(15)
                }
                Box(Modifier.fillMaxWidth().height(2.dp).background(Line))
                LazyColumn(Modifier.weight(1f)) {
                    items(MENU) { item ->
                        Row(
                            Modifier.fillMaxWidth().clickable { onNavigate(item.route) }.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(item.icon, contentDescription = null, tint = GreenLight, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(10.dp))
                            Text(item.label, color = TextMain, fontSize = 13.sp)
                        }
                    }
                }
                Box(Modifier.fillMaxWidth().height(2.dp).background(Line))
                if (me != null) {
                    Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        HeadAvatar(me.skinUrl, 26, me.nickname)
                        Spacer(Modifier.width(8.dp))
                        Text(me.nickname, color = TextMain, fontSize = 12.sp, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Icon(
                            Icons.Filled.Logout,
                            contentDescription = "Выйти",
                            tint = Red,
                            modifier = Modifier.size(20.dp).clickable { onLogout() },
                        )
                    }
                } else {
                    Text(
                        "ВОЙТИ",
                        color = GreenLight,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        modifier = Modifier.fillMaxWidth().clickable { onLogin() }.padding(14.dp),
                    )
                }
            }
        }
    }
}

/* ------------------------------- login -------------------------------- */

@Composable
private fun LoginScreen(onDone: () -> Unit, onClose: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var nickname by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val server = Prefs.serverUrl(context).orEmpty()

    StarryBackground {
        Column(
            Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing).imePadding().padding(20.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                LogoBlock(24)
                Spacer(Modifier.width(8.dp))
                BrandTitle(19)
            }
            Spacer(Modifier.height(14.dp))
            McPanel("Вход в аккаунт", accent = true) {
                Text("Войди, чтобы писать в чат и смотреть профиль.", color = TextSecondary, fontSize = 11.sp)
                Spacer(Modifier.height(12.dp))
                Text("НИКНЕЙМ MINECRAFT", color = Muted, fontSize = 9.sp)
                Spacer(Modifier.height(4.dp))
                OutlinedTextField(
                    value = nickname,
                    onValueChange = { nickname = it },
                    singleLine = true,
                    placeholder = { Text("Nickname", fontSize = 12.sp) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(0.dp),
                    colors = fieldColors(),
                )
                Spacer(Modifier.height(8.dp))
                Text("ПАРОЛЬ", color = Muted, fontSize = 9.sp)
                Spacer(Modifier.height(4.dp))
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    singleLine = true,
                    placeholder = { Text("••••••", fontSize = 12.sp) },
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(0.dp),
                    colors = fieldColors(),
                )
                ErrorLine(error)
                Spacer(Modifier.height(10.dp))
                PixelButton(
                    if (loading) "Вход…" else "Войти",
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !loading && nickname.isNotBlank() && password.isNotBlank(),
                    onClick = {
                        loading = true
                        error = null
                        scope.launch {
                            val result = Api.login(context, nickname, password)
                            loading = false
                            if (result == null) onDone() else error = result
                        }
                    },
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "Зарегистрироваться",
                    color = GreenLight,
                    fontSize = 10.sp,
                    modifier = Modifier.clickable {
                        runCatching {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("$server/auth/register")))
                        }
                    },
                )
            }
            Spacer(Modifier.height(10.dp))
            Text("Продолжить без входа", color = Muted, fontSize = 11.sp, modifier = Modifier.clickable { onClose() }.padding(8.dp))
        }
    }
}

/* ------------------------------- home --------------------------------- */

@Composable
private fun HomeScreen(onLogin: () -> Unit) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    var summary by remember { mutableStateOf<Summary?>(null) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        try {
            summary = Api.summary(context)
        } catch (e: Exception) {
            error = e.message ?: "Ошибка сети"
        } finally {
            loading = false
        }
    }

    StarryBackground {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Column {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Chip("Сервер онлайн", dot = GreenLight)
                        Chip("Сезон ${summary?.season ?: "—"}", dot = Gold)
                        Chip("Java 1.21.1")
                    }
                    Spacer(Modifier.height(10.dp))
                    BrandTitle(30)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Уютный Minecraft-сервер для своих: выживание, сезоны, ивенты, музыка из пластинок и живая карта мира.",
                        color = TextSecondary,
                        fontSize = 12.sp,
                        lineHeight = 18.sp,
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Row(
                            Modifier.weight(1f).border(2.dp, Line).background(Card).padding(horizontal = 8.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Chip("IP")
                            Spacer(Modifier.width(7.dp))
                            Text(summary?.serverAddress ?: "—", color = TextMain, fontSize = 13.sp, maxLines = 1, modifier = Modifier.weight(1f))
                            Icon(
                                Icons.Filled.ContentCopy,
                                contentDescription = "Скопировать",
                                tint = Muted,
                                modifier = Modifier.size(18.dp).clickable {
                                    summary?.serverAddress?.let { clipboard.setText(AnnotatedString(it)) }
                                },
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        PixelButton("Карта", onClick = {
                            val server = Prefs.serverUrl(context).orEmpty()
                            runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("$server/#map"))) }
                        })
                    }
                    if (loading) LoadingBox()
                    ErrorLine(error)
                }
            }

            summary?.let { data ->
                item {
                    McPanel("Сводка сервера") {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            StatCell("Игроков", "${data.totalPlayers}", GreenLight, Modifier.weight(1f))
                            StatCell("Сейчас в сети", "${data.online}", Gold, Modifier.weight(1f))
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            StatCell("Достижений", "${data.totalAchievements}", Blue, Modifier.weight(1f))
                            StatCell("Сезон", "${data.season ?: "—"}", TextMain, Modifier.weight(1f))
                        }
                    }
                }
                item {
                    McPanel("Как зайти на сервер") {
                        Text("1. Открой Minecraft Java 1.21.1", color = TextMain, fontSize = 11.sp)
                        Spacer(Modifier.height(4.dp))
                        Text("2. «Сетевая игра» → «Добавить сервер»", color = TextSecondary, fontSize = 10.sp)
                        Spacer(Modifier.height(4.dp))
                        Text("3. Вставь IP и заходи", color = TextSecondary, fontSize = 10.sp)
                    }
                }
                if (data.achievements.isNotEmpty()) {
                    item {
                        McPanel("Последние достижения") {
                            data.achievements.take(5).forEachIndexed { index, achievement ->
                                if (index > 0) Box(Modifier.fillMaxWidth().height(1.dp).background(Line))
                                AchievementRow(achievement)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AchievementRow(achievement: AchievementRow) {
    Row(Modifier.fillMaxWidth().padding(vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
        Text("★", color = Gold, fontSize = 16.sp)
        Spacer(Modifier.width(8.dp))
        Column {
            Text(achievement.title, color = TextMain, fontSize = 12.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text(achievement.nickname, color = GreenLight, fontSize = 10.sp)
        }
    }
}

/* ------------------------------- stats -------------------------------- */

@Composable
private fun StatsScreen() {
    val context = LocalContext.current
    var players by remember { mutableStateOf<List<PlayerRowData>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        players = runCatching { Api.summary(context).players }.getOrDefault(emptyList())
        loading = false
    }

    StarryBackground {
        Column(Modifier.fillMaxSize().padding(12.dp)) {
            Text("СТАТИСТИКА", color = TextMain, fontWeight = FontWeight.Bold, fontSize = 26.sp)
            Spacer(Modifier.height(10.dp))
            McPanel("Рейтинг игроков") {
                Row(Modifier.fillMaxWidth().padding(bottom = 6.dp)) {
                    Text("#", color = Muted, fontSize = 9.sp, modifier = Modifier.width(20.dp))
                    Spacer(Modifier.width(28.dp))
                    Text("ИГРОК", color = Muted, fontSize = 9.sp, modifier = Modifier.weight(1f))
                    Text("ВРЕМЯ", color = Muted, fontSize = 9.sp, modifier = Modifier.width(56.dp))
                }
                Box(Modifier.fillMaxWidth().height(2.dp).background(Line))
                if (loading) LoadingBox()
                players.forEachIndexed { index, player ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("${index + 1}", color = if (index < 3) Gold else Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(20.dp))
                        HeadAvatar(player.skinUrl, 22, player.nickname)
                        Spacer(Modifier.width(6.dp))
                        Text(player.nickname, color = TextMain, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                        Text(formatPlayTime(player.playTime), color = TextSecondary, fontSize = 10.sp, modifier = Modifier.width(56.dp))
                    }
                    if (index < players.lastIndex) Box(Modifier.fillMaxWidth().height(1.dp).background(Line))
                }
            }
        }
    }
}

/* ------------------------------ profile ------------------------------- */

@Composable
private fun ProfileScreen(me: Me?, onLogin: () -> Unit, onLogout: () -> Unit, onRefresh: () -> Unit) {
    val context = LocalContext.current
    val server = Prefs.serverUrl(context).orEmpty()

    StarryBackground {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item { Text("ПРОФИЛЬ", color = TextMain, fontWeight = FontWeight.Bold, fontSize = 26.sp) }
            if (me == null) {
                item {
                    McPanel("Аккаунт", accent = true) {
                        Text("Ты не вошёл", color = TextMain, fontSize = 13.sp)
                        Spacer(Modifier.height(8.dp))
                        PixelButton("Войти", onClick = onLogin, modifier = Modifier.fillMaxWidth())
                    }
                }
            } else {
                item {
                    McPanel("Аккаунт", accent = true) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            HeadAvatar(me.skinUrl, 44, me.nickname)
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(me.nickname, color = TextMain, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                Text("Вы вошли в аккаунт", color = GreenLight, fontSize = 10.sp)
                            }
                        }
                    }
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatCell("BLD", "${me.bld.toInt()}", Gold, Modifier.weight(1f))
                        StatCell("Фишки", "${me.chips.toInt()}", GreenLight, Modifier.weight(1f))
                    }
                }
            }
            item {
                McPanel("Сервер") {
                    Text(server, color = TextMain, fontSize = 11.sp)
                }
            }
            if (me != null) {
                item {
                    Row(
                        Modifier.fillMaxWidth().clickable { onLogout() }.padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Filled.Logout, contentDescription = null, tint = Red, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Выйти", color = Red, fontSize = 11.sp)
                    }
                }
            }
        }
    }
}

/* ------------------------------- chat --------------------------------- */

@Composable
private fun ChatPlaceholder() {
    StarryBackground {
        Column(Modifier.fillMaxSize().padding(12.dp)) {
            Text("ЧАТ", color = TextMain, fontWeight = FontWeight.Bold, fontSize = 26.sp)
            Spacer(Modifier.height(10.dp))
            McPanel {
                EmptyLine("Чат появится на следующем этапе.")
            }
        }
    }
}

/* ------------------------------ helpers ------------------------------- */

@Composable
private fun BrandTitle(size: Int, modifier: Modifier = Modifier) {
    Text(
        buildAnnotatedString {
            append("АЛОПЕЦИЯ")
            withStyle(SpanStyle(color = GreenLight)) { append("КРАФТ") }
        },
        color = TextMain,
        fontWeight = FontWeight.Bold,
        fontSize = size.sp,
        lineHeight = (size + 4).sp,
        maxLines = 1,
        modifier = modifier,
    )
}

@Composable
private fun fieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = GreenLight,
    unfocusedBorderColor = Color(0xFF4A4A4A),
    focusedTextColor = TextMain,
    unfocusedTextColor = TextMain,
    cursorColor = GreenLight,
    focusedContainerColor = Color(0xFF1E1E1E),
    unfocusedContainerColor = Color(0xFF1E1E1E),
)

private fun formatPlayTime(ticks: Long): String {
    val minutes = ticks / 20 / 60
    val hours = minutes / 60
    val rest = minutes % 60
    return if (hours > 0) "${hours}ч ${rest}м" else "${rest}м"
}
