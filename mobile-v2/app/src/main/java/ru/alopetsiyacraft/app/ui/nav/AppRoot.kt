package ru.alopetsiyacraft.app.ui.nav

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import kotlinx.coroutines.launch
import ru.alopetsiyacraft.app.AppViewModel
import ru.alopetsiyacraft.app.ui.auth.LoginScreen
import ru.alopetsiyacraft.app.ui.auth.RegisterScreen
import ru.alopetsiyacraft.app.ui.components.GrassLine
import ru.alopetsiyacraft.app.ui.components.McButton
import ru.alopetsiyacraft.app.ui.components.McInput
import ru.alopetsiyacraft.app.ui.components.McPanel
import ru.alopetsiyacraft.app.ui.components.mcBodyBackground
import ru.alopetsiyacraft.app.ui.components.mcSurface
import ru.alopetsiyacraft.app.ui.home.HomeScreen
import ru.alopetsiyacraft.app.ui.gallery.GalleryScreen
import ru.alopetsiyacraft.app.ui.home.HomeViewModel
import ru.alopetsiyacraft.app.ui.inventory.InventoryScreen
import ru.alopetsiyacraft.app.ui.inventory.InventoryViewModel
import ru.alopetsiyacraft.app.ui.menu.MenuDrawer
import ru.alopetsiyacraft.app.ui.notifications.LocalNotificationLink
import ru.alopetsiyacraft.app.ui.notifications.LocalNotifications
import ru.alopetsiyacraft.app.ui.notifications.NotificationsViewModel
import ru.alopetsiyacraft.app.ui.profile.ProfileScreen
import ru.alopetsiyacraft.app.ui.profile.ProfileTab
import ru.alopetsiyacraft.app.ui.profile.ProfileViewModel
import ru.alopetsiyacraft.app.ui.stats.StatsScreen
import ru.alopetsiyacraft.app.ui.stats.StatsViewModel
import ru.alopetsiyacraft.app.ui.settings.LayoutViewModel
import ru.alopetsiyacraft.app.ui.settings.ProfileLayoutScreen
import ru.alopetsiyacraft.app.ui.settings.SettingsScreen
import ru.alopetsiyacraft.app.ui.settings.SettingsViewModel
import ru.alopetsiyacraft.app.ui.market.MarketDetailScreen
import ru.alopetsiyacraft.app.ui.market.MarketMainScreen
import ru.alopetsiyacraft.app.ui.market.MarketMyScreen
import ru.alopetsiyacraft.app.ui.market.MarketSellScreen
import ru.alopetsiyacraft.app.ui.market.MarketViewModel
import ru.alopetsiyacraft.app.ui.shop.ShopScreen
import ru.alopetsiyacraft.app.ui.shop.ShopViewModel
import ru.alopetsiyacraft.app.ui.wallet.WalletScreen
import ru.alopetsiyacraft.app.ui.wallet.WalletViewModel
import ru.alopetsiyacraft.app.ui.seasons.SeasonDetailScreen
import ru.alopetsiyacraft.app.ui.seasons.SeasonTab
import ru.alopetsiyacraft.app.ui.seasons.SeasonsListScreen
import ru.alopetsiyacraft.app.ui.seasons.SeasonsViewModel
import ru.alopetsiyacraft.app.ui.theme.McColors
import ru.alopetsiyacraft.app.ui.theme.McText

@Composable
fun AppRoot(startRoute: String? = null) {
    val vm: AppViewModel = viewModel()
    val homeVm: HomeViewModel = viewModel()
    val profileVm: ProfileViewModel = viewModel()
    val notificationsVm: NotificationsViewModel = viewModel()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val nav = rememberNavController()
    var menuOpen by remember { mutableStateOf(false) }
    var showBaseUrl by remember { mutableStateOf(false) }

    val notificationLink: (String) -> Unit = remember(nav, context) {
        { link -> openNotificationLink(nav, context, link) }
    }

    LaunchedEffect(vm.sessionReady, vm.session.isLoggedIn, vm.baseUrl) {
        if (vm.sessionReady && vm.session.isLoggedIn) {
            notificationsVm.refresh()
        } else {
            notificationsVm.clear()
        }
    }

    Box(Modifier.fillMaxSize().mcBodyBackground()) {
        val start = when {
            startRoute == "gallery" -> "gallery"
            startRoute == "stats" -> "stats"
            startRoute == "music" -> "music"
            startRoute == "market" -> "market"
            startRoute == "market/my" -> "market/my"
            startRoute == "market/sell" -> "market/sell"
            startRoute == "shop" -> "shop"
            startRoute == "inventory" -> "inventory"
            startRoute == "wallet" -> "wallet"
            startRoute == "seasons" -> "seasons"
            !startRoute.isNullOrBlank() && startRoute.startsWith("seasons/") -> startRoute
            !startRoute.isNullOrBlank() && startRoute.startsWith("market/detail/") -> startRoute
            !startRoute.isNullOrBlank() && startRoute.startsWith("market/") ->
                "market/detail/" + Uri.encode(Uri.decode(startRoute.removePrefix("market/")))
            !startRoute.isNullOrBlank() && startRoute.startsWith("profile/") -> startRoute
            else -> "home"
        }
        CompositionLocalProvider(
            LocalNotifications provides notificationsVm,
            LocalNotificationLink provides notificationLink,
        ) { NavHost(
            navController = nav,
            startDestination = start,
            modifier = Modifier.fillMaxSize(),
        ) {
            composable("home") {
                Box(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
                    HomeScreen(
                        vm = homeVm,
                        session = vm.session,
                        me = vm.me,
                        onOpenMenu = { menuOpen = true },
                        onLogin = { nav.navigate("login") },
                        onRegister = { nav.navigate("register") },
                        onNotifications = {},
                        onNavigate = { route ->
                            if (route.startsWith("profile/")) {
                                val target = route.removePrefix("profile/")
                                nav.navigate("profile/${android.net.Uri.encode(target)}") {
                                    launchSingleTop = true
                                }
                            } else {
                                Toast.makeText(context, "Раздел в разработке", Toast.LENGTH_SHORT).show()
                            }
                        },
                        onLogoLongClick = { showBaseUrl = true },
                        onOpenMap = {
                            scope.launch {
                                val url = homeVm.resolveMapUrl()
                                if (url.isNullOrBlank()) {
                                    Toast.makeText(context, "Карта недоступна", Toast.LENGTH_SHORT).show()
                                } else {
                                    runCatching {
                                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                                    }.onFailure {
                                        Toast.makeText(context, "Нет приложения для открытия карты", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            }
                        },
                    )
                }
            }
            composable("market") {
                val marketVm: MarketViewModel = viewModel()
                MarketMainScreen(
                    vm = marketVm,
                    session = vm.session,
                    me = vm.me,
                    onOpenMenu = { menuOpen = true },
                    onNotifications = {},
                    onHome = { nav.navigate("home") { launchSingleTop = true } },
                    onOpenDetail = { key -> nav.navigate("market/detail/${Uri.encode(key)}") { launchSingleTop = true } },
                    onOpenMy = { nav.navigate("market/my") { launchSingleTop = true } },
                    onOpenSell = { nav.navigate("market/sell") { launchSingleTop = true } },
                )
            }
            composable("market/my") {
                val marketVm: MarketViewModel = viewModel()
                MarketMyScreen(
                    vm = marketVm,
                    session = vm.session,
                    me = vm.me,
                    onOpenMenu = { menuOpen = true },
                    onNotifications = {},
                    onHome = { nav.navigate("home") { launchSingleTop = true } },
                    onOpenMarket = { nav.navigate("market") { launchSingleTop = true } },
                    onOpenSell = { nav.navigate("market/sell") { launchSingleTop = true } },
                )
            }
            composable("market/sell") {
                val marketVm: MarketViewModel = viewModel()
                MarketSellScreen(
                    vm = marketVm,
                    session = vm.session,
                    me = vm.me,
                    onOpenMenu = { menuOpen = true },
                    onNotifications = {},
                    onHome = { nav.navigate("home") { launchSingleTop = true } },
                    onOpenMy = { nav.navigate("market/my") { launchSingleTop = true } },
                    onOpenMarket = { nav.navigate("market") { launchSingleTop = true } },
                )
            }
            composable(
                route = "market/detail/{key}",
                arguments = listOf(navArgument("key") { type = NavType.StringType }),
            ) { entry ->
                val marketVm: MarketViewModel = viewModel()
                MarketDetailScreen(
                    vm = marketVm,
                    itemKey = entry.arguments?.getString("key").orEmpty(),
                    session = vm.session,
                    me = vm.me,
                    onOpenMenu = { menuOpen = true },
                    onNotifications = {},
                    onHome = { nav.navigate("home") { launchSingleTop = true } },
                    onBack = { nav.popBackStack() },
                    onOpenSell = { nav.navigate("market/sell") { launchSingleTop = true } },
                )
            }
            composable("seasons") {
                val seasonsVm: SeasonsViewModel = viewModel()
                SeasonsListScreen(
                    vm = seasonsVm,
                    session = vm.session,
                    me = vm.me,
                    onOpenMenu = { menuOpen = true },
                    onNotifications = {},
                    onHome = { nav.navigate("home") { launchSingleTop = true } },
                    onOpenSeason = { number -> nav.navigate("seasons/$number/map") { launchSingleTop = true } },
                )
            }
            composable(
                route = "seasons/{number}",
                arguments = listOf(navArgument("number") { type = NavType.StringType }),
            ) { entry ->
                val number = entry.arguments?.getString("number")?.toIntOrNull() ?: 1
                val seasonsVm: SeasonsViewModel = viewModel()
                SeasonDetailScreen(
                    vm = seasonsVm,
                    number = number,
                    tab = SeasonTab.MAP,
                    session = vm.session,
                    me = vm.me,
                    onOpenMenu = { menuOpen = true },
                    onNotifications = {},
                    onHome = { nav.navigate("home") { launchSingleTop = true } },
                    onSelectTab = { tab -> nav.navigate("seasons/$number/${tab.key}") { launchSingleTop = true } },
                )
            }
            composable(
                route = "seasons/{number}/{tab}",
                arguments = listOf(
                    navArgument("number") { type = NavType.StringType },
                    navArgument("tab") { type = NavType.StringType },
                ),
            ) { entry ->
                val number = entry.arguments?.getString("number")?.toIntOrNull() ?: 1
                val tab = SeasonTab.fromKey(entry.arguments?.getString("tab"))
                val seasonsVm: SeasonsViewModel = viewModel()
                SeasonDetailScreen(
                    vm = seasonsVm,
                    number = number,
                    tab = tab,
                    session = vm.session,
                    me = vm.me,
                    onOpenMenu = { menuOpen = true },
                    onNotifications = {},
                    onHome = { nav.navigate("home") { launchSingleTop = true } },
                    onSelectTab = { selected -> nav.navigate("seasons/$number/${selected.key}") { launchSingleTop = true } },
                )
            }
            composable("shop") {
                val shopVm: ShopViewModel = viewModel()
                ShopScreen(
                    vm = shopVm,
                    session = vm.session,
                    me = vm.me,
                    onOpenMenu = { menuOpen = true },
                    onNotifications = {},
                    onHome = { nav.navigate("home") { launchSingleTop = true } },
                    onOpenMusic = { nav.navigate("music") { launchSingleTop = true } },
                    onOpenWallet = { nav.navigate("wallet") { launchSingleTop = true } },
                )
            }
            composable("wallet") {
                val walletVm: WalletViewModel = viewModel()
                WalletScreen(
                    vm = walletVm,
                    session = vm.session,
                    sessionReady = vm.sessionReady,
                    me = vm.me,
                    onOpenMenu = { menuOpen = true },
                    onNotifications = {
                        Toast.makeText(context, "Уведомления появятся на следующем шаге", Toast.LENGTH_SHORT).show()
                    },
                    onHome = {
                        nav.navigate("home") {
                            popUpTo("home") { inclusive = false }
                            launchSingleTop = true
                        }
                    },
                    onLogin = { nav.navigate("login") },
                )
            }
            composable("inventory") {
                LaunchedEffect(vm.sessionReady, vm.session.isLoggedIn) {
                    if (vm.sessionReady && !vm.session.isLoggedIn) {
                        nav.navigate("login") {
                            popUpTo("inventory") { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                }
                val inventoryVm: InventoryViewModel = viewModel()
                InventoryScreen(
                    vm = inventoryVm,
                    session = vm.session,
                    me = vm.me,
                    onOpenMenu = { menuOpen = true },
                    onNotifications = {
                        Toast.makeText(context, "Уведомления появятся на следующем шаге", Toast.LENGTH_SHORT).show()
                    },
                    onHome = { nav.navigate("home") { launchSingleTop = true } },
                )
            }
            composable("profile/settings") {
                LaunchedEffect(vm.sessionReady, vm.session.isLoggedIn) {
                    if (vm.sessionReady && !vm.session.isLoggedIn) {
                        nav.navigate("login") {
                            popUpTo("profile/settings") { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                }
                val settingsVm: SettingsViewModel = viewModel()
                SettingsScreen(
                    vm = settingsVm,
                    session = vm.session,
                    me = vm.me,
                    onOpenMenu = { menuOpen = true },
                    onNotifications = {},
                    onHome = {
                        nav.navigate("home") {
                            popUpTo("home") { inclusive = false }
                            launchSingleTop = true
                        }
                    },
                    onBackProfile = {
                        val nick = vm.me?.nickname
                        if (nick != null) {
                            nav.navigate("profile/${Uri.encode(nick)}") { launchSingleTop = true }
                        } else {
                            nav.navigate("home") { launchSingleTop = true }
                        }
                    },
                    onOpenLayout = { nav.navigate("profile/settings/layout") { launchSingleTop = true } },
                    onRefreshSession = { vm.refreshSession() },
                )
            }
            composable("profile/settings/layout") {
                LaunchedEffect(vm.sessionReady, vm.session.isLoggedIn) {
                    if (vm.sessionReady && !vm.session.isLoggedIn) {
                        nav.navigate("login") {
                            popUpTo("profile/settings/layout") { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                }
                val layoutVm: LayoutViewModel = viewModel()
                ProfileLayoutScreen(
                    vm = layoutVm,
                    session = vm.session,
                    me = vm.me,
                    onOpenMenu = { menuOpen = true },
                    onNotifications = {},
                    onHome = {
                        nav.navigate("home") {
                            popUpTo("home") { inclusive = false }
                            launchSingleTop = true
                        }
                    },
                    onBackSettings = { nav.popBackStack() },
                )
            }
            composable(
                route = "profile/{nick}",
                arguments = listOf(navArgument("nick") { type = NavType.StringType }),
            ) { entry ->
                ProfileRoute(
                    vm = profileVm,
                    nick = entry.arguments?.getString("nick").orEmpty(),
                    tab = ProfileTab.OVERVIEW,
                    appVm = vm,
                    nav = nav,
                    menuOpen = { menuOpen = true },
                    onNotifications = {},
                    onSettings = {
                        nav.navigate("profile/settings") { launchSingleTop = true }
                    },
                    onLink = { link -> handleProfileLink(nav, context, entry.arguments?.getString("nick").orEmpty(), link) },
                )
            }
            composable(
                route = "profile/{nick}/wall",
                arguments = listOf(navArgument("nick") { type = NavType.StringType }),
            ) { entry ->
                ProfileRoute(
                    vm = profileVm,
                    nick = entry.arguments?.getString("nick").orEmpty(),
                    tab = ProfileTab.WALL,
                    appVm = vm,
                    nav = nav,
                    menuOpen = { menuOpen = true },
                    onNotifications = {},
                    onSettings = {
                        nav.navigate("profile/settings") { launchSingleTop = true }
                    },
                    onLink = { link -> handleProfileLink(nav, context, entry.arguments?.getString("nick").orEmpty(), link) },
                )
            }
            listOf(
                "music" to ProfileTab.MUSIC,
                "foto" to ProfileTab.PHOTOS,
                "friends" to ProfileTab.FRIENDS,
            ).forEach { (suffix, tab) ->
                composable(
                    route = "profile/{nick}/$suffix",
                    arguments = listOf(navArgument("nick") { type = NavType.StringType }),
                ) { entry ->
                    ProfileRoute(
                        vm = profileVm,
                        nick = entry.arguments?.getString("nick").orEmpty(),
                        tab = tab,
                        appVm = vm,
                        nav = nav,
                        menuOpen = { menuOpen = true },
                        onNotifications = {},
                        onSettings = {
                            nav.navigate("profile/settings") { launchSingleTop = true }
                        },
                        onLink = { link -> handleProfileLink(nav, context, entry.arguments?.getString("nick").orEmpty(), link) },
                    )
                }
            }
            composable("stats") {
                val statsVm: StatsViewModel = viewModel()
                StatsScreen(
                    vm = statsVm,
                    session = vm.session,
                    me = vm.me,
                    onOpenMenu = { menuOpen = true },
                    onNotifications = {},
                    onHome = {
                        nav.navigate("home") {
                            popUpTo("home") { inclusive = false }
                            launchSingleTop = true
                        }
                    },
                    onLogin = { nav.navigate("login") },
                    onOpenProfile = { nick ->
                        nav.navigate("profile/${Uri.encode(nick)}") { launchSingleTop = true }
                    },
                )
            }
            composable("music") {
                LaunchedEffect(vm.sessionReady, vm.me?.nickname) {
                    if (!vm.sessionReady) return@LaunchedEffect
                    val nick = vm.me?.nickname
                    if (nick.isNullOrBlank()) {
                        nav.navigate("login") {
                            popUpTo("music") { inclusive = true }
                            launchSingleTop = true
                        }
                    } else {
                        nav.navigate("profile/${Uri.encode(nick)}/music") {
                            popUpTo("music") { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                }
                Box(
                    Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("Загрузка…", style = McText.Body14, color = McColors.TextMuted)
                }
            }
            composable("gallery") {
                GalleryScreen(
                    session = vm.session,
                    me = vm.me,
                    onOpenMenu = { menuOpen = true },
                    onNotifications = {},
                    onHome = {
                        nav.navigate("home") {
                            popUpTo("home") { inclusive = false }
                            launchSingleTop = true
                        }
                    },
                    onLogin = { nav.navigate("login") },
                )
            }
            composable("login") {
                LoginScreen(
                    vm = vm,
                    onBack = { nav.popBackStack() },
                    onRegister = { nav.navigate("register") },
                    onLoggedIn = {
                        nav.navigate("home") {
                            popUpTo("home") { inclusive = false }
                            launchSingleTop = true
                        }
                        homeVm.load()
                    },
                )
            }
            composable("register") {
                RegisterScreen(
                    vm = vm,
                    onBack = { nav.popBackStack() },
                    onLogin = { nav.navigate("login") },
                    onRegistered = {
                        nav.navigate("home") {
                            popUpTo("home") { inclusive = false }
                            launchSingleTop = true
                        }
                        homeVm.load()
                    },
                )
            }
        } // NavHost
        } // notification state for the shared header

        MenuDrawer(
            open = menuOpen,
            session = vm.session,
            me = vm.me,
            onClose = { menuOpen = false },
            onNavigate = { route ->
                menuOpen = false
                val myNick = vm.me?.nickname
                when {
                    route == "gallery" -> nav.navigate("gallery") { launchSingleTop = true }
                    route == "stats" -> nav.navigate("stats") { launchSingleTop = true }
                    route == "market" -> nav.navigate("market") { launchSingleTop = true }
                    route == "shop" -> nav.navigate("shop") { launchSingleTop = true }
                    route == "inventory" -> nav.navigate("inventory") { launchSingleTop = true }
                    route == "wallet" -> nav.navigate("wallet") { launchSingleTop = true }
                    route == "seasons" -> nav.navigate("seasons") { launchSingleTop = true }
                    route == "profile" && myNick != null ->
                        nav.navigate("profile/${android.net.Uri.encode(myNick)}") { launchSingleTop = true }
                    route == "music" ->
                        nav.navigate("music") { launchSingleTop = true }
                    route == "friends" && myNick != null ->
                        nav.navigate("profile/${android.net.Uri.encode(myNick)}/friends") { launchSingleTop = true }
                    route == "settings" -> nav.navigate("profile/settings") { launchSingleTop = true }
                    else -> Toast.makeText(context, "Раздел в разработке", Toast.LENGTH_SHORT).show()
                }
            },
            onLogin = {
                menuOpen = false
                nav.navigate("login")
            },
            onLogout = {
                menuOpen = false
                profileVm.reset()
                vm.logout()
                homeVm.load()
            },
            onThemeToggle = {
                Toast.makeText(context, "Светлая тема появится позже", Toast.LENGTH_SHORT).show()
            },
        )

        if (showBaseUrl) {
            BaseUrlDialog(
                current = vm.baseUrl,
                onDismiss = { showBaseUrl = false },
                onSave = { value ->
                    scope.launch {
                        val result = vm.setBaseUrl(value)
                        showBaseUrl = false
                        result.onSuccess {
                            homeVm.load()
                            Toast.makeText(context, "Адрес сохранён", Toast.LENGTH_SHORT).show()
                        }.onFailure {
                            Toast.makeText(context, it.message ?: "Не удалось сохранить адрес", Toast.LENGTH_LONG).show()
                        }
                    }
                },
            )
        }
    }
}

@Composable
private fun BaseUrlDialog(current: String, onDismiss: () -> Unit, onSave: (String) -> Unit) {
    var value by remember { mutableStateOf(current) }
    Box(
        Modifier
            .fillMaxSize()
            .background(androidx.compose.ui.graphics.Color(0xB3000000))
            .clickable(onClick = onDismiss),
        contentAlignment = Alignment.Center,
    ) {
        McPanel(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
                .clickable(enabled = false) {},
        ) {
            Column(Modifier.fillMaxWidth()) {
                GrassLine()
                Column(Modifier.padding(16.dp)) {
                    Text(
                        "АДРЕС СЕРВЕРА",
                        style = McText.Head,
                        color = McColors.Text,
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        "Сайт и API. Для эмулятора — 10.0.2.2, для телефона — IP компьютера в локальной сети.",
                        style = McText.Body12,
                        color = McColors.TextMuted,
                    )
                    Spacer(Modifier.height(12.dp))
                    McInput(
                        value = value,
                        onValueChange = { value = it },
                        placeholder = "http://10.0.2.2:3001",
                    )
                    Spacer(Modifier.height(16.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        McButton(
                            text = "Отмена",
                            onClick = onDismiss,
                            modifier = Modifier.weight(1f),
                        )
                        McButton(
                            text = "Сохранить",
                            onClick = { onSave(value) },
                            primary = true,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
    }
}


@Composable
private fun ProfileRoute(
    vm: ProfileViewModel,
    nick: String,
    tab: ProfileTab,
    appVm: AppViewModel,
    nav: NavHostController,
    menuOpen: () -> Unit,
    onNotifications: () -> Unit,
    onSettings: () -> Unit,
    onLink: (String) -> Unit,
) {
    val context = LocalContext.current
    ProfileScreen(
        vm = vm,
        nick = nick,
        tab = tab,
        session = appVm.session,
        me = appVm.me,
        onOpenMenu = menuOpen,
        onNotifications = onNotifications,
        onHome = {
            nav.navigate("home") {
                launchSingleTop = true
            }
        },
        onLogin = { nav.navigate("login") },
        onSelectTab = { target -> navigateProfileTab(nav, nick, target) },
        onOpenProfile = { other ->
            nav.navigate("profile/${Uri.encode(other)}") { launchSingleTop = true }
        },
        onSettings = onSettings,
        onLink = onLink,
    )
    @Suppress("UNUSED_EXPRESSION")
    context
}

private fun navigateProfileTab(nav: NavHostController, nick: String, tab: ProfileTab) {
    val base = "profile/${Uri.encode(nick)}"
    val route = if (tab == ProfileTab.OVERVIEW) base else "$base/${tab.key}"
    nav.navigate(route) { launchSingleTop = true }
}

/**
 * Notification `link` values are site paths (`/profile/x/friends`, `/shop`,
 * `/wallet`, …). Map the routes this app already has.
 */
private fun openNotificationLink(nav: NavHostController, context: Context, rawLink: String) {
    val cleaned = rawLink.trim().substringBefore('#').substringBefore('?')
    if (cleaned.isBlank()) return
    val path = if (cleaned.startsWith("http://") || cleaned.startsWith("https://")) {
        runCatching { Uri.parse(cleaned).path }.getOrNull().orEmpty().trim('/')
    } else {
        cleaned.trim('/')
    }
    if (path.isBlank()) return

    when {
        path == "profile/settings/layout" ->
            nav.navigate("profile/settings/layout") { launchSingleTop = true }
        path == "profile/settings" ->
            nav.navigate("profile/settings") { launchSingleTop = true }
        path.startsWith("profile/") -> {
            val segments = path.split('/').filter { it.isNotBlank() }
            val nick = Uri.decode(segments.getOrNull(1).orEmpty())
            if (nick.isBlank()) return
            val tab = segments.getOrNull(2)
            val target = when (tab) {
                "wall", "music", "foto", "friends" -> "profile/${Uri.encode(nick)}/$tab"
                else -> "profile/${Uri.encode(nick)}"
            }
            nav.navigate(target) { launchSingleTop = true }
        }
        path == "gallery" -> nav.navigate("gallery") { launchSingleTop = true }
        path == "stats" -> nav.navigate("stats") { launchSingleTop = true }
        path == "shop" -> nav.navigate("shop") { launchSingleTop = true }
        path == "seasons" -> nav.navigate("seasons") { launchSingleTop = true }
        path.startsWith("seasons/") -> {
            val segments = path.split('/').filter { it.isNotBlank() }
            val number = segments.getOrNull(1)?.toIntOrNull() ?: return
            val tab = when (segments.getOrNull(2)) {
                "results", "map", "build", "chat" -> segments[2]
                "screenshots", "photos" -> "screenshots"
                else -> "map"
            }
            nav.navigate("seasons/$number/$tab") { launchSingleTop = true }
        }
        path == "market" -> nav.navigate("market") { launchSingleTop = true }
        path == "market/my" -> nav.navigate("market/my") { launchSingleTop = true }
        path == "market/sell" -> nav.navigate("market/sell") { launchSingleTop = true }
        path.startsWith("market/detail/") -> {
            val key = Uri.decode(path.removePrefix("market/detail/"))
            nav.navigate("market/detail/${Uri.encode(key)}") { launchSingleTop = true }
        }
        path.startsWith("market/") -> {
            val key = Uri.decode(path.removePrefix("market/"))
            nav.navigate("market/detail/${Uri.encode(key)}") { launchSingleTop = true }
        }
        path == "music" -> nav.navigate("music") { launchSingleTop = true }
        path == "wallet" -> nav.navigate("wallet") { launchSingleTop = true }
        path == "inventory" -> nav.navigate("inventory") { launchSingleTop = true }
        else -> Toast.makeText(context, "Раздел в разработке", Toast.LENGTH_SHORT).show()
    }
}

private fun handleProfileLink(
    nav: NavHostController,
    context: Context,
    nick: String,
    link: String,
) {
    when (link) {
        "music" -> navigateProfileTab(nav, nick, ProfileTab.MUSIC)
        "photos" -> navigateProfileTab(nav, nick, ProfileTab.PHOTOS)
        "friends" -> navigateProfileTab(nav, nick, ProfileTab.FRIENDS)
        else -> Toast.makeText(context, "Раздел появится на следующем шаге", Toast.LENGTH_SHORT).show()
    }
}
