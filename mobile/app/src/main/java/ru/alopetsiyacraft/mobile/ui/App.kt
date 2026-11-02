package ru.alopetsiyacraft.mobile.ui

import android.content.Intent
import android.media.MediaPlayer
import android.net.Uri
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Store
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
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
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.graphics.drawable.toBitmap
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import coil.compose.AsyncImage
import coil.imageLoader
import coil.request.ImageRequest
import coil.request.SuccessResult
import kotlinx.coroutines.launch
import ru.alopetsiyacraft.mobile.R
import ru.alopetsiyacraft.mobile.ui.theme.*
import ru.alopetsiyacraft.mobile.data.AchievementRow
import ru.alopetsiyacraft.mobile.data.Api
import ru.alopetsiyacraft.mobile.data.AudioTrack
import ru.alopetsiyacraft.mobile.data.ChatMessage
import ru.alopetsiyacraft.mobile.data.Friend
import ru.alopetsiyacraft.mobile.data.GalleryItem
import ru.alopetsiyacraft.mobile.data.HeadTransformation
import ru.alopetsiyacraft.mobile.data.MarketItem
import ru.alopetsiyacraft.mobile.data.Me
import ru.alopetsiyacraft.mobile.data.NotificationItem
import ru.alopetsiyacraft.mobile.data.PlayerRow
import ru.alopetsiyacraft.mobile.data.Prefs
import ru.alopetsiyacraft.mobile.data.SeasonItem
import ru.alopetsiyacraft.mobile.data.ShopItem
import ru.alopetsiyacraft.mobile.data.Summary
import ru.alopetsiyacraft.mobile.data.WalletEntry
import kotlin.random.Random

@Composable
fun AppRoot() {
    val context = LocalContext.current
    var setupDone by remember { mutableStateOf(Prefs.serverUrl(context) != null) }

    if (!setupDone) {
        SetupScreen(
            initial = Prefs.serverUrl(context).orEmpty(),
            onConnected = { setupDone = true },
        )
    } else {
        MainScreen()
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
            .drawWithCache {
                // Звёзды считаются один раз на размер экрана, а не каждый кадр.
                val random = Random(7)
                val stars = List(110) {
                    Triple(
                        random.nextFloat() * size.width,
                        random.nextFloat() * size.height,
                        if (random.nextFloat() > 0.86f) 1.7f else 1f,
                    )
                }
                onDrawBehind {
                    stars.forEach { (x, y, radius) ->
                        drawCircle(Color(0xFF2C372C), radius, Offset(x, y))
                    }
                }
            }
    ) {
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

@Composable
private fun EmptyLine(text: String) {
    Text(text, color = Muted, fontSize = 10.sp, modifier = Modifier.padding(vertical = 6.dp))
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
    return "/api/mc-icon/${parts.first()}/${parts.drop(1).joinToString("/")}"
}

/* ------------------------------ аватары ------------------------------- */

@Composable
private fun HeadAvatar(path: String?, size: Int = 24, label: String? = null) {
    val context = LocalContext.current
    val url = Api.absolute(context, path)
    val px = with(LocalDensity.current) { (size - 4).dp.roundToPx() }.coerceAtLeast(1)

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
        Modifier.size(size.dp).border(2.dp, Line).background(CardAlt).padding(2.dp),
        contentAlignment = Alignment.Center,
    ) {
        val bitmap = image
        if (bitmap != null) {
            Canvas(Modifier.fillMaxSize()) {
                drawImage(bitmap, dstSize = IntSize(px, px), filterQuality = FilterQuality.None)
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

private data class DrawerItem(val label: String, val route: String, val icon: ImageVector)

private val DRAWER_MAIN = listOf(
    DrawerItem("Главная", "home", Icons.Filled.Home),
    DrawerItem("Статистика", "stats", Icons.Filled.BarChart),
    DrawerItem("Галерея", "gallery", Icons.Filled.PhotoLibrary),
    DrawerItem("Маркет", "market", Icons.Filled.ShoppingCart),
    DrawerItem("Магазин", "shop", Icons.Filled.Store),
    DrawerItem("Сезоны", "seasons", Icons.Filled.DateRange),
    DrawerItem("Чат", "chat", Icons.Filled.Chat),
)

private val DRAWER_ACCOUNT = listOf(
    DrawerItem("Профиль", "profile", Icons.Filled.Person),
    DrawerItem("Друзья", "friends", Icons.Filled.People),
    DrawerItem("Инвентарь", "inventory", Icons.Filled.Inventory2),
    DrawerItem("Кошелёк", "wallet", Icons.Filled.AccountBalanceWallet),
    DrawerItem("Мои аудио", "music", Icons.Filled.MusicNote),
    DrawerItem("Уведомления", "notifications", Icons.Filled.Notifications),
)

@Composable
private fun MainScreen() {
    val context = LocalContext.current
    val navController = rememberNavController()

    var me by remember { mutableStateOf<Me?>(null) }
    var showLogin by remember { mutableStateOf(false) }
    var menuOpen by remember { mutableStateOf(false) }
    var changingServer by remember { mutableStateOf(false) }
    var loginTick by remember { mutableStateOf(0) }

    LaunchedEffect(loginTick) {
        me = Api.me(context)
    }

    fun refreshMe() {
        loginTick++
    }

    fun go(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    if (changingServer) {
        SetupScreen(
            initial = Prefs.serverUrl(context).orEmpty(),
            onConnected = {
                changingServer = false
                refreshMe()
                go("home")
            },
        )
        return
    }

    if (showLogin) {
        LoginScreen(
            onDone = {
                showLogin = false
                refreshMe()
                go("profile")
            },
            onSkip = { showLogin = false },
            onBack = { showLogin = false },
        )
        return
    }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().background(Bg)) {
            AppHeader(
                loggedIn = me != null,
                nickname = me?.nickname,
                skinUrl = me?.skinUrl,
                onLogin = { showLogin = true },
                onProfile = { go("profile") },
                onMenu = { menuOpen = true },
                onNotifications = { go("notifications") },
            )

            NavHost(
                navController = navController,
                startDestination = "home",
                modifier = Modifier.weight(1f).navigationBarsPadding(),
                enterTransition = { EnterTransition.None },
                exitTransition = { ExitTransition.None },
                popEnterTransition = { EnterTransition.None },
                popExitTransition = { ExitTransition.None },
            ) {
                composable("home") {
                    HomeScreen(
                        onLoginRequest = { showLogin = true },
                        onOpenMap = {
                            val server = Prefs.serverUrl(context).orEmpty()
                            runCatching {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("$server/#map")))
                            }
                        },
                    )
                }
                composable("stats") { StatsScreen() }
                composable("gallery") { GalleryScreen() }
                composable("market") { MarketScreen() }
                composable("shop") { ShopScreen(onRefresh = { refreshMe() }) }
                composable("seasons") { SeasonsScreen() }
                composable("chat") { ChatScreen(onLoginRequest = { showLogin = true }) }
                composable("friends") { FriendsScreen(me, onLogin = { showLogin = true }) }
                composable("inventory") { InventoryScreen(me, onLogin = { showLogin = true }) }
                composable("wallet") { WalletScreen(me, onLogin = { showLogin = true }) }
                composable("music") { MusicScreen(me, onLogin = { showLogin = true }) }
                composable("notifications") { NotificationsScreen(me, onLogin = { showLogin = true }) }
                composable("profile") {
                    ProfileScreen(
                        me = me,
                        onLoginRequest = { showLogin = true },
                        onChangeServer = { changingServer = true },
                        onLogout = {
                            Api.logout(context)
                            me = null
                            refreshMe()
                            go("home")
                        },
                        onRefresh = { refreshMe() },
                    )
                }
            }
        }

        if (menuOpen) {
            MenuOverlay(
                me = me,
                onNavigate = { route ->
                    menuOpen = false
                    go(route)
                },
                onLogin = {
                    menuOpen = false
                    showLogin = true
                },
                onLogout = {
                    Api.logout(context)
                    me = null
                    refreshMe()
                    menuOpen = false
                },
                onClose = { menuOpen = false },
            )
        }
    }
}

@Composable
private fun MenuOverlay(
    me: Me?,
    onNavigate: (String) -> Unit,
    onLogin: () -> Unit,
    onLogout: () -> Unit,
    onClose: () -> Unit,
) {
    Box(Modifier.fillMaxSize()) {
        Box(
            Modifier
                .fillMaxSize()
                .background(Color(0x99000000))
                .clickable { onClose() }
        )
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
                Row(
                    Modifier.fillMaxWidth().padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    LogoBlock(26)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        buildAnnotatedString {
                            append("АЛОПЕЦИЯ")
                            withStyle(SpanStyle(color = GreenLight)) { append("КРАФТ") }
                        },
                        color = TextMain,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                    )
                }
                Box(Modifier.fillMaxWidth().height(2.dp).background(Line))

                LazyColumn(Modifier.weight(1f)) {
                    item { DrawerSection("Разделы") }
                    items(DRAWER_MAIN) { item ->
                        DrawerRow(item) { onNavigate(item.route) }
                    }
                    item { DrawerSection("Аккаунт") }
                    items(DRAWER_ACCOUNT) { item ->
                        DrawerRow(item) { onNavigate(item.route) }
                    }
                }

                Box(Modifier.fillMaxWidth().height(2.dp).background(Line))
                if (me != null) {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clickable { onNavigate("profile") }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        HeadAvatar(me.skinUrl, 26, me.nickname)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            me.nickname,
                            color = TextMain,
                            fontSize = 12.sp,
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Icon(
                            Icons.Filled.Logout,
                            contentDescription = "Выйти",
                            tint = Red,
                            modifier = Modifier
                                .size(20.dp)
                                .clickable { onLogout() },
                        )
                    }
                } else {
                    Text(
                        "ВОЙТИ",
                        color = GreenLight,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onLogin() }
                            .padding(14.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun AppHeader(
    loggedIn: Boolean,
    nickname: String?,
    skinUrl: String?,
    onLogin: () -> Unit,
    onProfile: () -> Unit,
    onMenu: () -> Unit,
    onNotifications: () -> Unit,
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
                modifier = Modifier.weight(1f),
            )
            Icon(
                Icons.Filled.Notifications,
                contentDescription = "Уведомления",
                tint = TextMain,
                modifier = Modifier.size(24.dp).clickable { onNotifications() }.padding(end = 6.dp),
            )
            if (loggedIn) {
                Box(Modifier.border(2.dp, Line).padding(2.dp).clickable { onMenu() }) {
                    HeadAvatar(skinUrl, 30, nickname)
                }
            } else {
                PixelButton("Войти", onLogin)
            }
        }
    }
}

@Composable
private fun DrawerSection(title: String) {
    Text(
        title.uppercase(),
        color = Muted,
        fontSize = 9.sp,
        letterSpacing = 1.2.sp,
        modifier = Modifier.padding(start = 14.dp, top = 12.dp, bottom = 4.dp),
    )
}

@Composable
private fun DrawerRow(item: DrawerItem, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable { onClick() }.padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(item.icon, contentDescription = null, tint = GreenLight, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(10.dp))
        Text(item.label, color = TextMain, fontSize = 12.sp)
    }
}

/* -------------------------- общий каркас экрана ------------------------ */

@Composable
private fun Screen(title: String, content: @Composable ColumnScope.() -> Unit) {
    StarryBackground {
        Column(
            Modifier
                .fillMaxSize()
                .padding(12.dp),
        ) {
            Text(title.uppercase(), color = TextMain, fontWeight = FontWeight.Bold, fontSize = 26.sp)
            Spacer(Modifier.height(10.dp))
            content()
        }
    }
}

@Composable
private fun LoginPrompt(onLogin: () -> Unit, text: String = "Для этого раздела нужен вход в аккаунт.") {
    McPanel("Аккаунт", accent = true) {
        Text(text, color = TextSecondary, fontSize = 11.sp)
        Spacer(Modifier.height(10.dp))
        PixelButton("Войти", onClick = onLogin, modifier = Modifier.fillMaxWidth())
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
                    Row(
                        Modifier.fillMaxWidth().border(2.dp, Line).background(Card).padding(horizontal = 8.dp, vertical = 7.dp),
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
                            modifier = Modifier.size(18.dp).clickable {
                                summary?.serverAddress?.let { clipboard.setText(AnnotatedString(it)) }
                            },
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Box(
                        Modifier.fillMaxWidth().border(2.dp, Line).background(CardAlt)
                            .clickable { onOpenMap() }.padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("КАРТА МИРА", color = TextMain, fontWeight = FontWeight.Bold, fontSize = 12.sp)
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
        if (player.online) Box(Modifier.size(8.dp).background(GreenLight))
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
        Column(Modifier.fillMaxSize().padding(12.dp)) {
            Text("СТАТИСТИКА", color = TextMain, fontWeight = FontWeight.Bold, fontSize = 26.sp)
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                singleLine = true,
                placeholder = { Text("Поиск игрока", fontSize = 12.sp) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(0.dp),
                colors = fieldColors(),
            )
            Spacer(Modifier.height(10.dp))
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
                                Text(formatPlayTime(player.playTime), color = TextSecondary, fontSize = 10.sp, modifier = Modifier.width(52.dp))
                                Text("${player.blocksMined}", color = TextSecondary, fontSize = 10.sp, modifier = Modifier.width(38.dp))
                                Text("${player.deaths}", color = TextSecondary, fontSize = 10.sp, modifier = Modifier.width(30.dp))
                            }
                            if (index < filtered.lastIndex) Box(Modifier.fillMaxWidth().height(1.dp).background(Line))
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
    var replyTo by remember { mutableStateOf<ChatMessage?>(null) }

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
                    Text("ВОЙТИ", color = Gold, fontSize = 10.sp, modifier = Modifier.clickable { onLoginRequest() })
                }
            }
            Box(Modifier.fillMaxWidth().height(2.dp).background(Line))

            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(8.dp),
            ) {
                if (loading) item { LoadingBox() }
                items(messages) { message ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clickable { replyTo = message }
                            .padding(vertical = 5.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        HeadAvatar(message.skinUrl, 20, message.nickname)
                        Spacer(Modifier.width(7.dp))
                        Column {
                            Text(message.nickname, color = GreenLight, fontSize = 9.sp)
                            message.replyTo?.let { quoted ->
                                Row(
                                    Modifier
                                        .fillMaxWidth()
                                        .border(1.dp, Line)
                                        .background(BgAlt)
                                        .padding(4.dp)
                                ) {
                                    Text(
                                        "${quoted.nickname}: ${quoted.message}",
                                        color = Muted,
                                        fontSize = 9.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                Spacer(Modifier.height(3.dp))
                            }
                            Text(message.message, color = TextMain, fontSize = 12.sp, lineHeight = 17.sp)
                        }
                    }
                }
            }
        }

        ErrorLine(error)

        val reply = replyTo
        if (reply != null) {
            Row(
                Modifier.fillMaxWidth().background(BgAlt).padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    "Ответ ${reply.nickname}: ${reply.message}",
                    color = Gold,
                    fontSize = 9.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    "×",
                    color = Red,
                    fontSize = 15.sp,
                    modifier = Modifier.clickable { replyTo = null }.padding(horizontal = 6.dp),
                )
            }
        }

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
                            val result = Api.sendChat(context, text.trim(), summary?.season, reply?.id)
                            sending = false
                            if (result == null) {
                                text = ""
                                replyTo = null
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

/* ------------------------------ галерея ------------------------------- */

@Composable
private fun GalleryScreen() {
    val context = LocalContext.current
    var photos by remember { mutableStateOf<List<GalleryItem>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var opened by remember { mutableStateOf<GalleryItem?>(null) }

    LaunchedEffect(Unit) {
        try {
            photos = Api.gallery(context) ?: emptyList()
        } catch (e: Exception) {
            error = e.message ?: "Ошибка сети"
        } finally {
            loading = false
        }
    }

    StarryBackground {
        Column(Modifier.fillMaxSize().padding(12.dp)) {
            Text("ГАЛЕРЕЯ", color = TextMain, fontWeight = FontWeight.Bold, fontSize = 26.sp)
            Spacer(Modifier.height(10.dp))
            if (loading) LoadingBox()
            ErrorLine(error)
            if (!loading && photos.isEmpty()) EmptyLine("Пока нет публичных фотографий.")
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(photos) { item ->
                    Column(
                        Modifier
                            .border(2.dp, Line)
                            .background(Card)
                            .clickable { opened = item }
                    ) {
                        AsyncImage(
                            model = Api.absolute(context, item.thumbUrl ?: item.url),
                            contentDescription = item.caption,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxWidth().aspectRatio(1f),
                        )
                        Column(Modifier.padding(6.dp)) {
                            Text(
                                item.caption ?: "Скриншот",
                                color = TextMain,
                                fontSize = 10.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(item.nickname.orEmpty(), color = GreenLight, fontSize = 9.sp)
                        }
                    }
                }
            }
        }
    }

    val preview = opened
    if (preview != null) {
        Dialog(
            onDismissRequest = { opened = null },
            properties = DialogProperties(usePlatformDefaultWidth = false),
        ) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(Color(0xF0000000))
                    .clickable { opened = null },
            ) {
                Column(
                    Modifier.fillMaxSize().padding(16.dp),
                    verticalArrangement = Arrangement.Center,
                ) {
                    AsyncImage(
                        model = Api.absolute(context, preview.url),
                        contentDescription = preview.caption,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxWidth().weight(1f, fill = false),
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(preview.caption ?: "Скриншот", color = TextMain, fontSize = 12.sp)
                    Text(preview.nickname.orEmpty(), color = GreenLight, fontSize = 10.sp)
                    Spacer(Modifier.height(10.dp))
                    PixelButton("Закрыть", onClick = { opened = null }, modifier = Modifier.fillMaxWidth())
                }
            }
        }
    }
}

/* ------------------------------- маркет ------------------------------- */

@Composable
private fun MarketScreen() {
    val context = LocalContext.current
    var lots by remember { mutableStateOf<List<MarketItem>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        try {
            lots = Api.market(context) ?: emptyList()
        } catch (e: Exception) {
            error = e.message ?: "Ошибка сети"
        } finally {
            loading = false
        }
    }

    StarryBackground {
        Column(Modifier.fillMaxSize().padding(12.dp)) {
            Text("МАРКЕТ", color = TextMain, fontWeight = FontWeight.Bold, fontSize = 26.sp)
            Spacer(Modifier.height(10.dp))
            if (loading) LoadingBox()
            ErrorLine(error)
            if (!loading && lots.isEmpty()) EmptyLine("Активных лотов сейчас нет.")
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(lots) { item ->
                    McPanel {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            ItemIcon(achievementIconPath(item.icon), 26)
                            Spacer(Modifier.width(8.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    item.itemName.ifBlank { item.itemKey.orEmpty() },
                                    color = TextMain,
                                    fontSize = 12.sp,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text("×${item.count}", color = Muted, fontSize = 9.sp)
                            }
                            Text("${item.priceBld.toInt()} BLD", color = Gold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        if (!item.seller.isNullOrBlank()) {
                            Spacer(Modifier.height(4.dp))
                            Text("Продавец: ${item.seller}", color = TextSecondary, fontSize = 10.sp)
                        }
                    }
                }
            }
        }
    }
}

/* -------------------------------- магазин ----------------------------- */

@Composable
private fun ShopScreen(onRefresh: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var goods by remember { mutableStateOf<List<ShopItem>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var confirm by remember { mutableStateOf<ShopItem?>(null) }
    var buying by remember { mutableStateOf(false) }
    var result by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        try {
            goods = Api.shop(context) ?: emptyList()
        } catch (e: Exception) {
            error = e.message ?: "Ошибка сети"
        } finally {
            loading = false
        }
    }

    StarryBackground {
        Column(Modifier.fillMaxSize().padding(12.dp)) {
            Text("МАГАЗИН", color = TextMain, fontWeight = FontWeight.Bold, fontSize = 26.sp)
            Spacer(Modifier.height(10.dp))
            if (loading) LoadingBox()
            ErrorLine(error)
            if (!result.isNullOrBlank()) {
                Text(result!!, color = GreenLight, fontSize = 11.sp, modifier = Modifier.padding(bottom = 6.dp))
            }
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(goods) { item ->
                    McPanel {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (!item.imageUrl.isNullOrBlank()) {
                                ItemIcon(item.imageUrl, 28)
                            } else {
                                Text(item.icon ?: "★", fontSize = 22.sp)
                            }
                            Spacer(Modifier.width(8.dp))
                            Column(Modifier.weight(1f)) {
                                Text(item.name, color = TextMain, fontSize = 12.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                if (!item.description.isNullOrBlank()) {
                                    Text(item.description, color = TextSecondary, fontSize = 10.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                }
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    "${(item.priceBld ?: item.priceChips ?: 0.0).toInt()} BLD",
                                    color = Gold,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                )
                                Spacer(Modifier.height(4.dp))
                                Box(
                                    Modifier
                                        .border(2.dp, Line)
                                        .background(Green)
                                        .clickable { confirm = item }
                                        .padding(horizontal = 8.dp, vertical = 5.dp)
                                ) {
                                    Text("КУПИТЬ", color = Color(0xFF0F1A08), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    val target = confirm
    if (target != null) {
        AlertDialog(
            onDismissRequest = { if (!buying) confirm = null },
            title = { Text("Купить «${target.name}»?", color = TextMain) },
            text = { Text("Спишется ${(target.priceBld ?: 0.0).toInt()} BLD", color = TextSecondary) },
            confirmButton = {
                TextButton(
                    enabled = !buying,
                    onClick = {
                        buying = true
                        scope.launch {
                            val failure = Api.buy(context, target.id)
                            buying = false
                            confirm = null
                            result = failure ?: "Куплено: ${target.name}"
                            if (failure == null) onRefresh()
                        }
                    },
                ) { Text("Купить") }
            },
            dismissButton = {
                TextButton(onClick = { confirm = null }) { Text("Отмена") }
            },
            containerColor = Card,
            titleContentColor = TextMain,
            textContentColor = TextSecondary,
        )
    }
}

/* ------------------------------- сезоны ------------------------------- */

@Composable
private fun SeasonsScreen() {
    val context = LocalContext.current
    var seasons by remember { mutableStateOf<List<SeasonItem>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        seasons = Api.seasons(context) ?: emptyList()
        loading = false
    }

    StarryBackground {
        Column(Modifier.fillMaxSize().padding(12.dp)) {
            Text("СЕЗОНЫ", color = TextMain, fontWeight = FontWeight.Bold, fontSize = 26.sp)
            Spacer(Modifier.height(10.dp))
            if (loading) LoadingBox()
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(seasons) { season ->
                    McPanel("Сезон ${season.number}") {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(season.name, color = TextMain, fontSize = 12.sp, modifier = Modifier.weight(1f))
                            if (season.isActive) Chip("Активный", dot = GreenLight)
                        }
                        if (!season.description.isNullOrBlank()) {
                            Spacer(Modifier.height(4.dp))
                            Text(season.description, color = TextSecondary, fontSize = 10.sp)
                        }
                    }
                }
            }
        }
    }
}

/* ------------------------------- друзья ------------------------------- */

@Composable
private fun FriendsScreen(me: Me?, onLogin: () -> Unit) {
    Screen("Друзья") {
        if (me == null) {
            LoginPrompt(onLogin)
            return@Screen
        }
        McPanel("Друзья (${me.friends.size})") {
            if (me.friends.isEmpty()) EmptyLine("Пока никого нет. Добавляй друзей на сайте.")
            me.friends.forEachIndexed { index, friend ->
                if (index > 0) Box(Modifier.fillMaxWidth().height(1.dp).background(Line))
                FriendRow(friend)
            }
        }
        if (me.friendRequests > 0) {
            Spacer(Modifier.height(8.dp))
            Text("Заявок в друзья: ${me.friendRequests}", color = Gold, fontSize = 11.sp)
        }
    }
}

@Composable
private fun FriendRow(friend: Friend) {
    Row(Modifier.fillMaxWidth().padding(vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
        HeadAvatar(friend.skinUrl, 24, friend.nickname)
        Spacer(Modifier.width(8.dp))
        Text(friend.nickname, color = TextMain, fontSize = 12.sp, modifier = Modifier.weight(1f))
        if (friend.online) Box(Modifier.size(8.dp).background(GreenLight))
    }
}

/* ------------------------------ инвентарь ----------------------------- */

@Composable
private fun InventoryScreen(me: Me?, onLogin: () -> Unit) {
    Screen("Инвентарь") {
        if (me == null) {
            LoginPrompt(onLogin)
            return@Screen
        }
        McPanel("Снимок инвентаря") {
            val labels = mapOf(
                "main" to "Основной",
                "armor" to "Броня",
                "offhand" to "Оффхенд",
                "enderChest" to "Эндер-сундук",
            )
            labels.forEach { (key, label) ->
                Row(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    Text(label, color = TextSecondary, fontSize = 11.sp, modifier = Modifier.weight(1f))
                    Text("${me.inventory[key] ?: 0}", color = TextMain, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(
                "Полный инвентарь с предметами — на сайте.",
                color = Muted,
                fontSize = 9.sp,
            )
        }
    }
}

/* ------------------------------- кошелёк ------------------------------ */

@Composable
private fun WalletScreen(me: Me?, onLogin: () -> Unit) {
    Screen("Кошелёк") {
        if (me == null) {
            LoginPrompt(onLogin)
            return@Screen
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatCell("BLD", "${me.bld.toInt()}", Gold, Modifier.weight(1f))
            StatCell("Фишки", "${me.chips.toInt()}", GreenLight, Modifier.weight(1f))
        }
        Spacer(Modifier.height(8.dp))
        McPanel("Последние операции") {
            if (me.wallet.isEmpty()) EmptyLine("Операций пока нет.")
            me.wallet.forEachIndexed { index, entry ->
                if (index > 0) Box(Modifier.fillMaxWidth().height(1.dp).background(Line))
                WalletRow(entry)
            }
        }
    }
}

@Composable
private fun WalletRow(entry: WalletEntry) {
    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(entry.reason ?: "Операция", color = TextMain, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(entry.currency.uppercase(), color = Muted, fontSize = 9.sp)
        }
        Text(
            (if (entry.amount > 0) "+" else "") + entry.amount.toInt(),
            color = if (entry.amount >= 0) GreenLight else Red,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
        )
    }
}

/* ------------------------------ уведомления --------------------------- */

@Composable
private fun NotificationsScreen(me: Me?, onLogin: () -> Unit) {
    Screen("Уведомления") {
        if (me == null) {
            LoginPrompt(onLogin)
            return@Screen
        }
        McPanel("Последние (${me.unreadNotifications} новых)") {
            if (me.notifications.isEmpty()) EmptyLine("Уведомлений нет.")
            me.notifications.forEachIndexed { index, item ->
                if (index > 0) Box(Modifier.fillMaxWidth().height(1.dp).background(Line))
                NotificationRow(item)
            }
        }
    }
}

@Composable
private fun NotificationRow(item: NotificationItem) {
    Column(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (!item.read) {
                Box(Modifier.size(7.dp).background(Gold))
                Spacer(Modifier.width(6.dp))
            }
            Text(item.text, color = TextMain, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
        if (!item.body.isNullOrBlank()) {
            Text(item.body, color = TextSecondary, fontSize = 10.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
    }
}

/* -------------------------------- аудио ------------------------------- */

@Composable
private fun MusicScreen(me: Me?, onLogin: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var tracks by remember { mutableStateOf<List<AudioTrack>?>(null) }
    var loading by remember { mutableStateOf(true) }
    var player by remember { mutableStateOf<MediaPlayer?>(null) }
    var playingId by remember { mutableStateOf<Int?>(null) }

    fun stopPlayer() {
        runCatching { player?.stop() }
        runCatching { player?.release() }
        player = null
        playingId = null
    }

    androidx.compose.runtime.DisposableEffect(Unit) {
        onDispose { stopPlayer() }
    }

    LaunchedEffect(me) {
        if (me != null) tracks = Api.audio(context)
        loading = false
    }

    Screen("Мои аудио") {
        if (me == null) {
            LoginPrompt(onLogin)
            return@Screen
        }
        if (loading) LoadingBox()
        val list = tracks
        if (list != null) {
            McPanel("Треки (${list.size})") {
                if (list.isEmpty()) EmptyLine("Треков пока нет.")
                list.forEachIndexed { index, track ->
                    if (index > 0) Box(Modifier.fillMaxWidth().height(1.dp).background(Line))
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clickable {
                                if (playingId == track.id) {
                                    stopPlayer()
                                } else {
                                    stopPlayer()
                                    scope.launch {
                                        val bytes = Api.downloadTrack(context, track.id)
                                        if (bytes != null) {
                                            val file = java.io.File(context.cacheDir, "track-${track.id}.mp3")
                                            file.writeBytes(bytes)
                                            val mp = MediaPlayer()
                                            runCatching {
                                                mp.setDataSource(file.absolutePath)
                                                mp.prepare()
                                                mp.start()
                                            }.onSuccess {
                                                player = mp
                                                playingId = track.id
                                            }.onFailure { runCatching { mp.release() } }
                                        }
                                    }
                                }
                            }
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        AsyncImage(
                            model = Api.absolute(context, "/api/audio/${track.id}/cover"),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.size(36.dp).border(2.dp, Line).background(CardAlt),
                        )
                        Spacer(Modifier.width(8.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                track.title ?: track.name ?: "Трек ${track.id}",
                                color = TextMain,
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(track.artist ?: track.author ?: "", color = Muted, fontSize = 9.sp)
                        }
                        Text(
                            if (playingId == track.id) "СТОП" else "ИГРАТЬ",
                            color = GreenLight,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        } else if (!loading) {
            EmptyLine("Не удалось загрузить треки.")
        }
    }
}

/* ------------------------------- профиль ------------------------------ */

@Composable
private fun ProfileScreen(
    me: Me?,
    onLoginRequest: () -> Unit,
    onChangeServer: () -> Unit,
    onLogout: () -> Unit,
    onRefresh: () -> Unit,
) {
    val context = LocalContext.current
    val server = Prefs.serverUrl(context).orEmpty()

    StarryBackground {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("ПРОФИЛЬ", color = TextMain, fontWeight = FontWeight.Bold, fontSize = 26.sp, modifier = Modifier.weight(1f))
                    Icon(
                        Icons.Filled.Refresh,
                        contentDescription = "Обновить",
                        tint = Muted,
                        modifier = Modifier.size(22.dp).clickable { onRefresh() },
                    )
                }
            }

            if (me == null) {
                item {
                    McPanel("Аккаунт", accent = true) {
                        Text("Ты не вошёл", color = TextMain, fontSize = 13.sp)
                        Spacer(Modifier.height(4.dp))
                        Text("Войди, чтобы видеть баланс, друзей и уведомления.", color = TextSecondary, fontSize = 10.sp)
                        Spacer(Modifier.height(10.dp))
                        PixelButton("Войти", onClick = onLoginRequest, modifier = Modifier.fillMaxWidth())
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
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            StatCell("BLD", "${me.bld.toInt()}", Gold, Modifier.weight(1f))
                            StatCell("Фишки", "${me.chips.toInt()}", GreenLight, Modifier.weight(1f))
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
