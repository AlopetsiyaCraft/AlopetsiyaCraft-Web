package ru.alopetsiyacraft.app.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.material.icons.filled.Login
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import coil.imageLoader
import coil.request.ImageRequest
import coil.request.SuccessResult
import kotlinx.coroutines.launch
import ru.alopetsiyacraft.app.R
import ru.alopetsiyacraft.app.data.AchievementRow
import ru.alopetsiyacraft.app.data.Api
import ru.alopetsiyacraft.app.data.ChatMessage
import ru.alopetsiyacraft.app.data.HeadTransformation
import ru.alopetsiyacraft.app.data.PlayerRow
import ru.alopetsiyacraft.app.data.Prefs
import ru.alopetsiyacraft.app.data.Session
import ru.alopetsiyacraft.app.data.Summary
import ru.alopetsiyacraft.app.widget.SummaryUpdateWorker
import kotlin.random.Random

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
            onConnected = { stage = Stage.LOGIN },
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

/* ------------------------------ примитивы сайта ----------------------- */

@Composable
private fun StarryBackground(content: @Composable () -> Unit) {
    Box(
        Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    0f to Color(0xFF101410),
                    0.55f to Bg,
                    1f to Color(0xFF17210F),
                )
            )
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val random = Random(7)
            repeat(110) {
                val x = random.nextFloat() * size.width
                val y = random.nextFloat() * size.height
                val radius = if (random.nextFloat() > 0.86f) 1.7f else 1f
                drawCircle(Color(0xFF2C372C), radius, Offset(x, y))
            }
        }
        content()
    }
}

@Composable
private fun LogoBlock(size: Int = 22) {
    Column(
        Modifier
            .size(size.dp)
            .border(2.dp, Line)
    ) {
        Box(Modifier.fillMaxWidth().weight(1f).background(Green))
        Box(Modifier.fillMaxWidth().weight(1f).background(Dirt))
    }
}

@Composable
private fun AppHeader(
    loggedIn: Boolean,
    nickname: String?,
    skinUrl: String?,
    onLogin: () -> Unit,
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
            Text(
                buildAnnotatedString {
                    append("АЛОПЕЦИЯ")
                    withStyle(SpanStyle(color = GreenLight)) { append("КРАФТ") }
                },
                color = TextMain,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                maxLines = 1,
            )
            Spacer(Modifier.weight(1f))
            if (loggedIn) {
                Row(
                    Modifier.clickable { onProfile() },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    HeadAvatar(skinUrl, 26, nickname)
                    Spacer(Modifier.width(6.dp))
                    Text(
                        nickname.orEmpty(),
                        color = TextSecondary,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.width(72.dp),
                    )
                }
            } else {
                PixelButton("Войти", onLogin)
            }
        }
    }
}

@Composable
private fun PixelButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Box(
        modifier
            .border(2.dp, Line)
            .background(if (enabled) Green else CardAlt)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text.uppercase(),
            color = if (enabled) Color(0xFF0F1A08) else Muted,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            maxLines = 1,
        )
    }
}

@Composable
private fun Chip(text: String, dot: Color? = null) {
    Row(
        Modifier
            .border(2.dp, Line)
            .background(BgAlt)
            .padding(horizontal = 6.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (dot != null) {
            Box(Modifier.size(7.dp).background(dot))
            Spacer(Modifier.width(5.dp))
        }
        Text(text.uppercase(), color = TextSecondary, fontSize = 9.sp, maxLines = 1)
    }
}

@Composable
private fun McPanel(
    title: String? = null,
    modifier: Modifier = Modifier,
    accent: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(modifier.fillMaxWidth().border(2.dp, Line).background(Card)) {
        if (accent) Box(Modifier.fillMaxWidth().height(4.dp).background(Green))
        if (title != null) {
            Text(
                title.uppercase(),
                color = TextSecondary,
                fontSize = 11.sp,
                letterSpacing = 1.2.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(BgAlt)
                    .padding(horizontal = 10.dp, vertical = 9.dp),
            )
            Box(Modifier.fillMaxWidth().height(2.dp).background(Line))
        }
        Column(Modifier.padding(10.dp), content = content)
    }
}

@Composable
private fun StatCell(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Column(
        modifier
            .border(2.dp, Line)
            .background(CardAlt)
            .padding(horizontal = 10.dp, vertical = 8.dp)
    ) {
        Text(label.uppercase(), color = Muted, fontSize = 9.sp, maxLines = 1)
        Spacer(Modifier.height(2.dp))
        Text(value, color = color, fontWeight = FontWeight.Bold, fontSize = 22.sp)
    }
}

@Composable
private fun ErrorLine(message: String?) {
    if (!message.isNullOrBlank()) {
        Text(
            text = message,
            color = Red,
            fontSize = 10.sp,
            modifier = Modifier.padding(top = 6.dp),
        )
    }
}

@Composable
private fun LoadingBox() {
    Box(Modifier.fillMaxWidth().padding(20.dp), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(color = GreenLight, strokeWidth = 2.dp)
    }
}

private fun formatPlayTime(ticks: Long): String {
    val minutes = ticks / 20 / 60
    val hours = minutes / 60
    val rest = minutes % 60
    return if (hours > 0) "${hours}ч ${rest}м" else "${rest}м"
}

private fun achievementIconPath(icon: String?): String? {
    if (icon.isNullOrBlank()) return null
    val parts = icon.split(":")
    if (parts.size < 2) return null
    val namespace = parts.first()
    val path = parts.drop(1).joinToString("/")
    if (namespace.isBlank() || path.isBlank()) return null
    return "/api/mc-icon/$namespace/$path"
}

/* ------------------------------ аватары ------------------------------- */

@Composable
private fun HeadAvatar(path: String?, size: Int = 24, label: String? = null) {
    val context = LocalContext.current
    val url = Api.absolute(context, path)
    val px = with(LocalDensity.current) { size.dp.roundToPx() }.coerceAtLeast(1)

    var image by remember(url) { mutableStateOf<ImageBitmap?>(null) }
    LaunchedEffect(url) {
        image = null
        if (url != null) {
            val request = ImageRequest.Builder(context)
                .data(url)
                .allowHardware(false)
                .transformations(HeadTransformation())
                .build()
            val result = context.imageLoader.execute(request)
            val drawable = (result as? SuccessResult)?.drawable
            if (drawable != null) image = drawable.toBitmap().asImageBitmap()
        }
    }

    Box(
        Modifier.size(size.dp).border(2.dp, Line).background(CardAlt),
        contentAlignment = Alignment.Center,
    ) {
        val bitmap = image
        if (bitmap != null) {
            Canvas(Modifier.fillMaxSize()) {
                drawImage(
                    image = bitmap,
                    dstSize = IntSize(px, px),
                    filterQuality = FilterQuality.None,
                )
            }
        } else if (!label.isNullOrBlank()) {
            Text(
                label.take(1).uppercase(),
                color = Muted,
                fontSize = (size * 0.45).sp,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
private fun ItemIcon(path: String?, size: Int = 20) {
    val context = LocalContext.current
    val url = Api.absolute(context, path)
    if (url == null) {
        Text("★", color = Gold, fontSize = size.sp)
        return
    }
    var image by remember(url) { mutableStateOf<ImageBitmap?>(null) }
    LaunchedEffect(url) {
        val request = ImageRequest.Builder(context).data(url).allowHardware(false).build()
        val result = context.imageLoader.execute(request)
        val drawable = (result as? SuccessResult)?.drawable
        image = drawable?.toBitmap()?.asImageBitmap()
    }
    val bitmap = image
    if (bitmap != null) {
        val px = with(LocalDensity.current) { size.dp.roundToPx() }.coerceAtLeast(1)
        Canvas(Modifier.size(size.dp)) {
            drawImage(bitmap, dstSize = IntSize(px, px), filterQuality = FilterQuality.None)
        }
    } else {
        Box(Modifier.size(size.dp).background(CardAlt))
    }
}

/* ------------------------------- setup -------------------------------- */

@Composable
private fun SetupScreen(initial: String, onConnected: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var url by remember { mutableStateOf(initial.ifBlank { "http://192.168.0.187:3000" }) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    StarryBackground {
        Column(
            Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(20.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            LogoBlock(40)
            Spacer(Modifier.height(10.dp))
            Text(
                buildAnnotatedString {
                    append("АЛОПЕЦИЯ")
                    withStyle(SpanStyle(color = GreenLight)) { append("КРАФТ") }
                },
                color = TextMain,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
            )
            Spacer(Modifier.height(18.dp))

            McPanel("Подключение", accent = true) {
                Text(
                    "Адрес сайта сервера — тот же, что в браузере. Дома это http://192.168.0.187:3000",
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
                                SummaryUpdateWorker.updateNow(context)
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

/* ------------------------------- login -------------------------------- */

@Composable
private fun LoginScreen(onDone: () -> Unit, onSkip: () -> Unit, onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var nickname by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val server = Prefs.serverUrl(context).orEmpty()

    StarryBackground {
        Column(
            Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .imePadding()
                .padding(20.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                LogoBlock(24)
                Spacer(Modifier.width(8.dp))
                Text(
                    buildAnnotatedString {
                        append("АЛОПЕЦИЯ")
                        withStyle(SpanStyle(color = GreenLight)) { append("КРАФТ") }
                    },
                    color = TextMain,
                    fontWeight = FontWeight.Bold,
                    fontSize = 19.sp,
                )
            }
            Spacer(Modifier.height(14.dp))

            McPanel("Вход в аккаунт", accent = true) {
                Text(
                    "Войди, чтобы писать в чат и смотреть свой профиль.",
                    color = TextSecondary,
                    fontSize = 11.sp,
                )
                Spacer(Modifier.height(12.dp))
                Text("НИКНЕЙМ MINECRAFT", color = Muted, fontSize = 9.sp)
                Spacer(Modifier.height(4.dp))
                OutlinedTextField(
                    value = nickname,
                    onValueChange = { nickname = it },
                    singleLine = true,
                    placeholder = { Text("Nickname", fontSize = 12.sp) },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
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
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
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
                            if (result == null) {
                                SummaryUpdateWorker.updateNow(context)
                                onDone()
                            } else {
                                error = result
                            }
                        }
                    },
                )
                Spacer(Modifier.height(8.dp))
                Box(Modifier.fillMaxWidth().height(2.dp).background(Line))
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.Center, modifier = Modifier.fillMaxWidth()) {
                    Text("Нет аккаунта? ", color = TextSecondary, fontSize = 10.sp)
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
            }

            Spacer(Modifier.height(10.dp))
            Text(
                "← Продолжить без входа",
                color = Muted,
                fontSize = 11.sp,
                modifier = Modifier.clickable { onSkip() }.padding(8.dp),
            )
            Text(
                "Сменить адрес сервера",
                color = Muted,
                fontSize = 10.sp,
                modifier = Modifier.clickable { onBack() }.padding(6.dp),
            )
        }
    }
}

/* ------------------------------- main --------------------------------- */

private data class Tab(
    val route: String,
    val label: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
)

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
    val context = LocalContext.current
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val current = backStack?.destination

    var nickname by remember { mutableStateOf<String?>(null) }
    var skinUrl by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        val session = Api.session(context)
        nickname = session?.user?.name
        val name = nickname
        if (!name.isNullOrBlank()) skinUrl = Api.skinUrl(context, name)
    }

    Column(Modifier.fillMaxSize().background(Bg)) {
        AppHeader(
            loggedIn = !nickname.isNullOrBlank(),
            nickname = nickname,
            skinUrl = skinUrl,
            onLogin = onLoginRequest,
            onProfile = {
                navController.navigate("profile") {
                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                }
            },
        )

        NavHost(
            navController = navController,
            startDestination = "home",
            modifier = Modifier.weight(1f),
        ) {
            composable("home") {
                HomeScreen(
                    onLoginRequest = onLoginRequest,
                    onOpenMap = {
                        val server = Prefs.serverUrl(context).orEmpty()
                        runCatching {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("$server/#map")))
                        }
                    },
                )
            }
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

        BottomBar(
            currentRoute = current?.route,
            onSelect = { route ->
                navController.navigate(route) {
                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                }
            },
        )
    }
}

@Composable
private fun BottomBar(currentRoute: String?, onSelect: (String) -> Unit) {
    Column(Modifier.fillMaxWidth().background(BgAlt).navigationBarsPadding()) {
        Box(Modifier.fillMaxWidth().height(2.dp).background(Line))
        Row(Modifier.fillMaxWidth()) {
            TABS.forEach { tab ->
                val active = currentRoute == tab.route ||
                    (tab.route == "home" && currentRoute == null)
                Column(
                    Modifier
                        .weight(1f)
                        .clickable { onSelect(tab.route) }
                        .padding(vertical = 7.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(Modifier.height(2.dp).width(18.dp).background(if (active) GreenLight else Color.Transparent))
                    Spacer(Modifier.height(4.dp))
                    Icon(
                        tab.icon,
                        contentDescription = tab.label,
                        tint = if (active) GreenLight else Muted,
                        modifier = Modifier.size(19.dp),
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        tab.label,
                        color = if (active) GreenLight else Muted,
                        fontSize = 9.sp,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

/* ------------------------------- home --------------------------------- */

@Composable
private fun HomeScreen(onLoginRequest: () -> Unit, onOpenMap: () -> Unit) {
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

    StarryBackground {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(12.dp),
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
                    Text(
                        buildAnnotatedString {
                            append("АЛОПЕЦИЯ")
                            withStyle(SpanStyle(color = GreenLight)) { append("КРАФТ") }
                        },
                        color = TextMain,
                        fontWeight = FontWeight.Bold,
                        fontSize = 30.sp,
                        lineHeight = 34.sp,
                    )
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
                            Modifier
                                .weight(1f)
                                .border(2.dp, Line)
                                .background(Card)
                                .padding(horizontal = 8.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Chip("IP")
                            Spacer(Modifier.width(7.dp))
                            Text(
                                summary?.serverAddress ?: "—",
                                color = TextMain,
                                fontSize = 13.sp,
                                maxLines = 1,
                                modifier = Modifier.weight(1f),
                            )
                            Icon(
                                Icons.Filled.ContentCopy,
                                contentDescription = "Скопировать",
                                tint = Muted,
                                modifier = Modifier
                                    .size(18.dp)
                                    .clickable {
                                        summary?.serverAddress?.let { clipboard.setText(AnnotatedString(it)) }
                                    },
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        PixelButton("Карта мира", onOpenMap)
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
                        Spacer(Modifier.height(8.dp))
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .border(2.dp, Line)
                                .background(CardAlt)
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(Modifier.size(8.dp).background(GreenLight))
                            Spacer(Modifier.width(8.dp))
                            Text("Сервер принимает игроков", color = TextSecondary, fontSize = 11.sp)
                        }
                    }
                }

                item {
                    McPanel("Как зайти на сервер") {
                        HowToStep("1", "Открой Minecraft", "Java Edition 1.21.1, любой лаунчер.")
                        Spacer(Modifier.height(8.dp))
                        HowToStep("2", "Добавь сервер", "«Сетевая игра» → «Добавить сервер» и вставь IP.")
                        Spacer(Modifier.height(8.dp))
                        HowToStep("3", "Заходи в игру", "Ник — как на сайте, чтобы видеть статистику и профиль.")
                    }
                }

                val onlinePlayers = data.players.filter { it.online }
                if (onlinePlayers.isNotEmpty()) {
                    item {
                        McPanel("Сейчас на сервере") {
                            onlinePlayers.take(6).forEachIndexed { index, player ->
                                if (index > 0) Box(Modifier.fillMaxWidth().height(1.dp).background(Line))
                                PlayerRowView(player)
                            }
                        }
                    }
                }

                if (data.achievements.isNotEmpty()) {
                    item {
                        McPanel("Последние достижения") {
                            data.achievements.take(6).forEachIndexed { index, achievement ->
                                if (index > 0) Box(Modifier.fillMaxWidth().height(1.dp).background(Line))
                                AchievementRowView(achievement)
                            }
                        }
                    }
                }

                if (data.online == 0) {
                    item {
                        Text(
                            "Сейчас на сервере никого нет — заходи первым.",
                            color = Muted,
                            fontSize = 10.sp,
                            modifier = Modifier.padding(horizontal = 2.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HowToStep(number: String, title: String, text: String) {
    Row(verticalAlignment = Alignment.Top) {
        Box(
            Modifier.size(24.dp).border(2.dp, Line).background(Green),
            contentAlignment = Alignment.Center,
        ) {
            Text(number, color = Color(0xFF0F1A08), fontWeight = FontWeight.Bold, fontSize = 13.sp)
        }
        Spacer(Modifier.width(10.dp))
        Column {
            Text(title, color = TextMain, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            Text(text, color = TextSecondary, fontSize = 10.sp, lineHeight = 15.sp)
        }
    }
}

@Composable
private fun PlayerRowView(player: PlayerRow) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        HeadAvatar(player.skinUrl, 24, player.nickname)
        Spacer(Modifier.width(8.dp))
        Column(Modifier.weight(1f)) {
            Text(player.nickname, color = TextMain, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(formatPlayTime(player.playTime), color = Muted, fontSize = 9.sp)
        }
        if (player.online) {
            Box(Modifier.size(8.dp).background(GreenLight))
        }
    }
}

@Composable
private fun AchievementRowView(achievement: AchievementRow) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ItemIcon(achievementIconPath(achievement.icon), 20)
        Spacer(Modifier.width(8.dp))
        Column(Modifier.weight(1f)) {
            Text(
                achievement.title,
                color = TextMain,
                fontSize = 12.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(achievement.nickname, color = GreenLight, fontSize = 10.sp)
        }
    }
}

/* ------------------------------- stats -------------------------------- */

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

    StarryBackground {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item {
                Text(
                    "СТАТИСТИКА",
                    color = TextMain,
                    fontWeight = FontWeight.Bold,
                    fontSize = 26.sp,
                )
            }
            item {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    singleLine = true,
                    placeholder = { Text("Поиск игрока", fontSize = 12.sp) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(0.dp),
                    colors = fieldColors(),
                )
            }
            item {
                McPanel("Рейтинг игроков") {
                    Row(Modifier.fillMaxWidth().padding(bottom = 6.dp)) {
                        Text("#", color = Muted, fontSize = 9.sp, modifier = Modifier.width(20.dp))
                        Spacer(Modifier.width(28.dp))
                        Text("ИГРОК", color = Muted, fontSize = 9.sp, modifier = Modifier.weight(1f))
                        Text("ВРЕМЯ", color = Muted, fontSize = 9.sp, modifier = Modifier.width(52.dp))
                        Text("БЛОКИ", color = Muted, fontSize = 9.sp, modifier = Modifier.width(38.dp))
                        Text("СМ.", color = Muted, fontSize = 9.sp, modifier = Modifier.width(30.dp))
                    }
                    Box(Modifier.fillMaxWidth().height(2.dp).background(Line))
                    if (loading) LoadingBox()
                    ErrorLine(error)
                    filtered.forEachIndexed { index, player ->
                        val rank = players.indexOf(player) + 1
                        Row(
                            Modifier.fillMaxWidth().padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                "$rank",
                                color = if (rank <= 3) Gold else Muted,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.width(20.dp),
                            )
                            HeadAvatar(player.skinUrl, 22, player.nickname)
                            Spacer(Modifier.width(6.dp))
                            Text(
                                player.nickname,
                                color = TextMain,
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                            Text(
                                formatPlayTime(player.playTime),
                                color = TextSecondary,
                                fontSize = 10.sp,
                                modifier = Modifier.width(52.dp),
                            )
                            Text(
                                "${player.blocksMined}",
                                color = TextSecondary,
                                fontSize = 10.sp,
                                modifier = Modifier.width(38.dp),
                            )
                            Text(
                                "${player.deaths}",
                                color = TextSecondary,
                                fontSize = 10.sp,
                                modifier = Modifier.width(30.dp),
                            )
                        }
                        if (index < filtered.lastIndex) {
                            Box(Modifier.fillMaxWidth().height(1.dp).background(Line))
                        }
                    }
                }
            }
        }
    }
}

/* ------------------------------- chat --------------------------------- */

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
            Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("ЧАТ", color = TextMain, fontWeight = FontWeight.Bold, fontSize = 26.sp, modifier = Modifier.weight(1f))
            Icon(
                Icons.Filled.Refresh,
                contentDescription = "Обновить",
                tint = Muted,
                modifier = Modifier.size(22.dp).clickable { scope.launch { load() } },
            )
        }

        Column(
            Modifier
                .weight(1f)
                .padding(horizontal = 12.dp)
                .border(2.dp, Line)
                .background(Card)
        ) {
            Row(
                Modifier.fillMaxWidth().background(BgAlt).padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("СООБЩЕНИЯ", color = TextSecondary, fontSize = 10.sp, letterSpacing = 1.2.sp)
                Spacer(Modifier.weight(1f))
                if (needsLogin) {
                    Text(
                        "ВОЙТИ",
                        color = Gold,
                        fontSize = 10.sp,
                        modifier = Modifier.clickable { onLoginRequest() },
                    )
                }
            }
            Box(Modifier.fillMaxWidth().height(2.dp).background(Line))

            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(8.dp),
            ) {
                if (loading) item { LoadingBox() }
                items(messages) { message ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 5.dp), verticalAlignment = Alignment.Top) {
                        HeadAvatar(message.skinUrl, 20, message.nickname)
                        Spacer(Modifier.width(7.dp))
                        Column {
                            Text(message.nickname, color = GreenLight, fontSize = 9.sp)
                            Text(message.message, color = TextMain, fontSize = 12.sp, lineHeight = 17.sp)
                        }
                    }
                }
            }
        }

        ErrorLine(error)

        Row(
            Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                maxLines = 3,
                placeholder = { Text("Сообщение", fontSize = 12.sp) },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(0.dp),
                colors = fieldColors(),
            )
            Spacer(Modifier.width(8.dp))
            Box(
                Modifier
                    .size(46.dp)
                    .border(2.dp, Line)
                    .background(if (text.isBlank() || sending) CardAlt else Green)
                    .clickable(enabled = text.isNotBlank() && !sending) {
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
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Filled.Send, contentDescription = "Отправить", tint = Color(0xFF0F1A08), modifier = Modifier.size(20.dp))
            }
        }
    }
}

/* ------------------------------- profile ------------------------------ */

@Composable
private fun ProfileScreen(
    onLoginRequest: () -> Unit,
    onChangeServer: () -> Unit,
    onLogout: () -> Unit,
) {
    val context = LocalContext.current
    var session by remember { mutableStateOf<Session?>(null) }
    var skinUrl by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(true) }
    val server = Prefs.serverUrl(context).orEmpty()

    LaunchedEffect(Unit) {
        val current = Api.session(context)
        session = current
        val name = current?.user?.name
        if (!name.isNullOrBlank()) skinUrl = Api.skinUrl(context, name)
        loading = false
    }

    val name = session?.user?.name

    StarryBackground {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item {
                Text("ПРОФИЛЬ", color = TextMain, fontWeight = FontWeight.Bold, fontSize = 26.sp)
            }

            if (loading) {
                item { LoadingBox() }
            } else if (name.isNullOrBlank()) {
                item {
                    McPanel("Аккаунт", accent = true) {
                        Text("Ты не вошёл", color = TextMain, fontSize = 13.sp)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Войди, чтобы писать в чат и видеть свой профиль.",
                            color = TextSecondary,
                            fontSize = 10.sp,
                        )
                        Spacer(Modifier.height(10.dp))
                        PixelButton("Войти", onClick = onLoginRequest, modifier = Modifier.fillMaxWidth())
                    }
                }
            } else {
                item {
                    McPanel("Аккаунт", accent = true) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            HeadAvatar(skinUrl, 44, name)
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(name, color = TextMain, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                Text("Вы вошли в аккаунт", color = GreenLight, fontSize = 10.sp)
                            }
                        }
                    }
                }
            }

            item {
                McPanel("Сервер") {
                    Text(server, color = TextMain, fontSize = 11.sp)
                    Spacer(Modifier.height(8.dp))
                    PixelButton("Сменить адрес", onClick = onChangeServer, modifier = Modifier.fillMaxWidth())
                }
            }

            item {
                McPanel("Сайт") {
                    Text(
                        "Открыть сайт в браузере",
                        color = Blue,
                        fontSize = 11.sp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                runCatching {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(server)))
                                }
                            }
                            .padding(vertical = 4.dp),
                    )
                }
            }

            if (!name.isNullOrBlank()) {
                item {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clickable { onLogout() }
                            .padding(vertical = 8.dp),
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
