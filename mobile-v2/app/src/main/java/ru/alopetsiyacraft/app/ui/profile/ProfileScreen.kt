package ru.alopetsiyacraft.app.ui.profile

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.alopetsiyacraft.app.core.net.GalleryPhoto
import ru.alopetsiyacraft.app.core.net.MeDto
import ru.alopetsiyacraft.app.core.net.PhotoDto
import ru.alopetsiyacraft.app.core.net.SessionState
import ru.alopetsiyacraft.app.core.net.WallCommentDto
import ru.alopetsiyacraft.app.ui.components.GrassLine
import ru.alopetsiyacraft.app.ui.components.McButton
import ru.alopetsiyacraft.app.ui.components.McPanel
import ru.alopetsiyacraft.app.ui.components.SiteHeader
import ru.alopetsiyacraft.app.ui.components.mcBodyBackground
import ru.alopetsiyacraft.app.ui.gallery.PhotoLightbox
import ru.alopetsiyacraft.app.ui.theme.McColors
import ru.alopetsiyacraft.app.ui.theme.McText
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private data class ComposerTarget(val postId: Long, val replyTo: WallCommentDto?)
private data class LightboxTarget(val photos: List<PhotoDto>, val index: Int)

@Composable
fun ProfileScreen(
    vm: ProfileViewModel,
    nick: String,
    tab: ProfileTab,
    session: SessionState,
    me: MeDto?,
    onOpenMenu: () -> Unit,
    onNotifications: () -> Unit,
    onHome: () -> Unit,
    onLogin: () -> Unit,
    onSelectTab: (ProfileTab) -> Unit,
    onOpenProfile: (String) -> Unit,
    onSettings: () -> Unit,
    onLink: (String) -> Unit,
) {
    val context = LocalContext.current
    var composer by remember { mutableStateOf<ComposerTarget?>(null) }
    var composerSending by remember { mutableStateOf(false) }
    var composerError by remember { mutableStateOf<String?>(null) }
    var lightbox by remember { mutableStateOf<LightboxTarget?>(null) }
    var musicUploadOpen by remember { mutableStateOf(false) }
    var musicRefresh by remember { mutableStateOf(0) }

    LaunchedEffect(nick, session.isLoggedIn) {
        vm.open(nick)
    }
    LaunchedEffect(composer) {
        if (composer == null) {
            composerSending = false
            composerError = null
        }
    }

    BackHandler(enabled = composer != null) { composer = null }
    BackHandler(enabled = musicUploadOpen) { musicUploadOpen = false }
    LaunchedEffect(tab) { if (tab != ProfileTab.MUSIC) musicUploadOpen = false }

    Box(Modifier.fillMaxSize().background(McColors.Bg)) {
        Column(
            Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars),
        ) {
            SiteHeader(
                session = session,
                me = me,
                onOpenMenu = onOpenMenu,
                onLogin = onLogin,
                onNotifications = onNotifications,
                onLogoClick = onHome,
            )

            when (vm.phase) {
                ProfilePhase.LOADING -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("Загрузка…", style = McText.Body14, color = McColors.TextMuted)
                    }
                }
                ProfilePhase.GUEST -> GuestProfile(onLogin = onLogin, onHome = onHome)
                ProfilePhase.NOT_FOUND -> NotFoundProfile(onHome = onHome)
                ProfilePhase.ERROR -> ProfileError(
                    message = vm.loadError ?: "Не удалось загрузить профиль",
                    onRetry = { vm.retry() },
                    onHome = onHome,
                )
                ProfilePhase.READY -> {
                    val profile = vm.profile ?: return@Column
                    val listState = rememberLazyListState()
                    val scope = rememberCoroutineScope()
                    LaunchedEffect(tab) { listState.scrollToItem(0) }
                    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
                    Box(Modifier.fillMaxSize()) {
                        LazyColumn(
                            state = listState,
                            modifier = Modifier.fillMaxSize().imePadding(),
                            contentPadding = PaddingValues(bottom = 112.dp + navBottom),
                        ) {
                            item(key = "head") {
                                Column(
                                    Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp)
                                        .padding(top = if (tab == ProfileTab.OVERVIEW || tab == ProfileTab.WALL) 32.dp else 32.dp),
                                ) {
                                    if (tab == ProfileTab.OVERVIEW || tab == ProfileTab.WALL) {
                                        ProfileHeaderCard(
                                            profile = profile,
                                            onEdit = onSettings,
                                        )
                                        Spacer(Modifier.height(20.dp))
                                    }
                                }
                            }
                            item(key = "content") {
                                Box(Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                                    when (tab) {
                                        ProfileTab.OVERVIEW -> ProfileOverviewContent(
                                            vm = vm,
                                            onLink = onLink,
                                            onOpenProfile = onOpenProfile,
                                            onPlayTrack = {
                                                Toast.makeText(
                                                    context,
                                                    "Плеер появится на следующем шаге",
                                                    Toast.LENGTH_SHORT,
                                                ).show()
                                            },
                                        )
                                        ProfileTab.WALL -> ProfileWallContent(
                                            vm = vm,
                                            onOpenProfile = onOpenProfile,
                                            onOpenPhoto = { photos, index -> lightbox = LightboxTarget(photos, index) },
                                            onOpenComposer = { postId, reply ->
                                                composerError = null
                                                composer = ComposerTarget(postId, reply)
                                            },
                                            onComposerFocus = {
                                                scope.launch { delay(900); listState.scrollToItem(1) }
                                            },
                                            onPlayTrack = {
                                                Toast.makeText(
                                                    context,
                                                    "Плеер появится на следующем шаге",
                                                    Toast.LENGTH_SHORT,
                                                ).show()
                                            },
                                            onLink = onLink,
                                        )
                                        ProfileTab.MUSIC -> ProfileMusicTab(
                                            profile = profile,
                                            refreshToken = musicRefresh,
                                            onRequestUpload = { musicUploadOpen = true },
                                        )
                                        ProfileTab.PHOTOS -> ProfilePhotosTab(
                                            profile = profile,
                                            vm = vm,
                                            onOpenPhoto = { photos, index ->
                                                lightbox = LightboxTarget(photos, index)
                                            },
                                        )
                                        ProfileTab.FRIENDS -> ProfileFriendsTab(
                                            profile = profile,
                                            vm = vm,
                                            onOpenProfile = onOpenProfile,
                                        )
                                    }
                                }
                            }
                        }

                        ProfileBottomTabs(
                            active = tab,
                            isOwn = profile.isOwn,
                            onSelect = onSelectTab,
                            onSettings = onSettings,
                            modifier = Modifier.align(Alignment.BottomCenter),
                        )

                        if (musicUploadOpen && tab == ProfileTab.MUSIC) {
                            AudioUploadOverlay(
                                onClose = { musicUploadOpen = false },
                                onUploaded = {
                                    musicUploadOpen = false
                                    musicRefresh += 1
                                },
                            )
                        }
                    }
                }
            }
        }

        val target = composer
        if (target != null) {
            WallCommentComposerDialog(
                replyTo = target.replyTo,
                sending = composerSending,
                error = composerError,
                onClose = { composer = null },
                onSend = { text ->
                    if (!composerSending) {
                        composerSending = true
                        composerError = null
                        vm.addWallComment(target.postId, text, target.replyTo?.id) { ok ->
                            composerSending = false
                            if (ok) composer = null
                            else composerError = "Не удалось отправить комментарий"
                        }
                    }
                },
            )
        }

        val lb = lightbox
        if (lb != null) {
            val galleryPhotos = lb.photos.map { it.toGalleryPhoto() }
            PhotoLightbox(
                photos = galleryPhotos,
                initialIndex = lb.index,
                isLoggedIn = session.isLoggedIn,
                onClose = { lightbox = null },
                onSeasonClick = { onLink("seasons") },
            )
        }
    }
}

private fun PhotoDto.toGalleryPhoto(): GalleryPhoto = GalleryPhoto(
    id = id,
    url = url,
    thumbUrl = thumbUrl.ifBlank { url },
    caption = caption,
    authorNickname = authorNickname,
    skinUrl = null,
    seasonId = seasonId,
    seasonNumber = seasonNumber,
    createdAt = createdAt,
    commentCount = commentCount,
)

@Composable
private fun GuestProfile(onLogin: () -> Unit, onHome: () -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 32.dp),
    ) {
        Text("ПРОФИЛЬ", style = McText.H1, color = McColors.Text)
        Spacer(Modifier.height(20.dp))
        McPanel(Modifier.fillMaxWidth()) {
            Column(Modifier.fillMaxWidth()) {
                GrassLine()
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(40.dp)
                        .background(McColors.CardAlt)
                        .padding(horizontal = 14.4.dp, vertical = 9.6.dp),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    Text("ВХОД В АККАУНТ", style = McText.Head, color = McColors.Text)
                }
                Box(Modifier.fillMaxWidth().height(2.dp).background(McColors.Border))
                Column(Modifier.padding(24.dp)) {
                    Text(
                        "Профили доступны только зарегистрированным игрокам. Войди, чтобы открыть профиль и стену.",
                        style = McText.Body14,
                        color = McColors.TextSecondary,
                    )
                    Spacer(Modifier.height(20.dp))
                    McButton(
                        text = "Войти",
                        onClick = onLogin,
                        primary = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(20.dp))
                    Box(Modifier.fillMaxWidth().height(2.dp).background(Color(0x66000000)))
                    Spacer(Modifier.height(16.dp))
                    Text(
                        "← На главную",
                        style = McText.Body12,
                        color = McColors.TextMuted,
                        modifier = Modifier.clickable(onClick = onHome),
                    )
                }
            }
        }
    }
}

@Composable
private fun NotFoundProfile(onHome: () -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 32.dp),
    ) {
        Text("ПРОФИЛЬ", style = McText.H1, color = McColors.Text)
        Spacer(Modifier.height(20.dp))
        McPanel(Modifier.fillMaxWidth()) {
            Column(Modifier.fillMaxWidth()) {
                GrassLine()
                Column(Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        "ПРОФИЛЬ НЕ НАЙДЕН",
                        style = McText.Head,
                        color = McColors.Text,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        "Возможно, игрок сменил ник или ещё не регистрировался.",
                        style = McText.Body14,
                        color = McColors.TextMuted,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(20.dp))
                    McButton(text = "На главную", onClick = onHome, primary = true)
                }
            }
        }
    }
}

@Composable
private fun ProfileError(message: String, onRetry: () -> Unit, onHome: () -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 32.dp),
    ) {
        Text("ПРОФИЛЬ", style = McText.H1, color = McColors.Text)
        Spacer(Modifier.height(20.dp))
        McPanel(Modifier.fillMaxWidth()) {
            Column(Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    message,
                    style = McText.Body14,
                    color = McColors.Red,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    McButton(text = "Повторить", onClick = onRetry)
                    McButton(text = "На главную", onClick = onHome)
                }
            }
        }
    }
}

@Composable
private fun PlaceholderTab(tab: ProfileTab) {
    ProfileBlockPanel(title = tab.label, action = null) {
        Box(Modifier.fillMaxWidth().height(120.dp), contentAlignment = Alignment.Center) {
            Text(
                "Раздел «${tab.label}» появится на следующем шаге.",
                style = McText.Body14,
                color = McColors.TextMuted,
                textAlign = TextAlign.Center,
            )
        }
    }
}
