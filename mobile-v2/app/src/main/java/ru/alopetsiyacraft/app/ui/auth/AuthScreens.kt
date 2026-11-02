package ru.alopetsiyacraft.app.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import ru.alopetsiyacraft.app.AppViewModel
import ru.alopetsiyacraft.app.ui.components.GrassBlock
import ru.alopetsiyacraft.app.ui.components.GrassLine
import ru.alopetsiyacraft.app.ui.components.McButton
import ru.alopetsiyacraft.app.ui.components.McChip
import ru.alopetsiyacraft.app.ui.components.McInput
import ru.alopetsiyacraft.app.ui.components.McPanel
import ru.alopetsiyacraft.app.ui.components.mcHeroBackground
import ru.alopetsiyacraft.app.ui.theme.McColors
import ru.alopetsiyacraft.app.ui.theme.McText

@Composable
fun LoginScreen(
    vm: AppViewModel,
    onBack: () -> Unit,
    onRegister: () -> Unit,
    onLoggedIn: () -> Unit,
) {
    var nickname by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var pending by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    AuthShell(onBack = onBack) {
        AuthLogo()
        Spacer(Modifier.height(20.dp))
        McPanel(Modifier.fillMaxWidth()) {
            Column(Modifier.fillMaxWidth()) {
                GrassLine()
                AuthPanelHead(title = "Вход в аккаунт")
                Column(Modifier.padding(24.dp)) {
                    Text(
                        "Войди, чтобы писать в чат, смотреть профиль и загружать скриншоты.",
                        style = McText.Body14,
                        color = McColors.TextSecondary,
                    )
                    Spacer(Modifier.height(20.dp))
                    AuthField(
                        label = "Никнейм Minecraft",
                        value = nickname,
                        onValueChange = { nickname = it; error = null },
                        placeholder = "Nickname",
                        keyboardType = KeyboardType.Text,
                    )
                    Spacer(Modifier.height(16.dp))
                    AuthField(
                        label = "Пароль",
                        value = password,
                        onValueChange = { password = it; error = null },
                        placeholder = "••••••••",
                        isPassword = true,
                        imeAction = ImeAction.Done,
                        onSubmit = {
                            if (!pending) {
                                pending = true
                                scope.launch {
                                    val result = vm.login(nickname, password)
                                    pending = false
                                    result.onSuccess { onLoggedIn() }.onFailure {
                                        error = it.message ?: "Неверный никнейм или пароль"
                                    }
                                }
                            }
                        },
                    )
                    if (error != null) {
                        Spacer(Modifier.height(16.dp))
                        AuthError(error!!)
                    }
                    Spacer(Modifier.height(16.dp))
                    McButton(
                        text = if (pending) "Вход…" else "Войти",
                        onClick = {
                            error = null
                            if (nickname.isBlank() || password.isBlank()) {
                                error = "Введите никнейм и пароль"
                                return@McButton
                            }
                            pending = true
                            scope.launch {
                                val result = vm.login(nickname, password)
                                pending = false
                                result.onSuccess { onLoggedIn() }.onFailure {
                                    error = it.message ?: "Неверный никнейм или пароль"
                                }
                            }
                        },
                        primary = true,
                        enabled = !pending,
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(
                            horizontal = 15.2.dp,
                            vertical = 10.dp,
                        ),
                    )
                    Spacer(Modifier.height(20.dp))
                    Box(Modifier.fillMaxWidth().height(2.dp).background(Color(0x66000000)))
                    Spacer(Modifier.height(16.dp))
                    Column(
                        Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(0.dp),
                    ) {
                        Text("Нет аккаунта?", style = McText.Body14, color = McColors.TextMuted)
                        Text(
                            "Зарегистрироваться",
                            style = McText.Body14.copy(fontWeight = FontWeight.SemiBold),
                            color = McColors.GreenLight,
                            modifier = Modifier.clickable(onClick = onRegister),
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(20.dp))
        Text(
            "← На главную",
            style = McText.Body12,
            color = McColors.TextMuted,
            modifier = Modifier.clickable(onClick = onBack),
        )
    }
}

@Composable
fun RegisterScreen(
    vm: AppViewModel,
    onBack: () -> Unit,
    onLogin: () -> Unit,
    onRegistered: () -> Unit,
) {
    var nickname by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var pending by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    fun submit() {
        error = null
        if (nickname.isBlank() || password.isBlank()) {
            error = "Введите никнейм и пароль"
            return
        }
        if (password.length < 6) {
            error = "Пароль должен быть минимум 6 символов"
            return
        }
        if (password != confirm) {
            error = "Пароли не совпадают"
            return
        }
        pending = true
        scope.launch {
            val result = vm.register(nickname, password)
            pending = false
            result.onSuccess { onRegistered() }.onFailure {
                error = it.message ?: "Не удалось зарегистрироваться"
            }
        }
    }

    AuthShell(onBack = onBack) {
        AuthLogo()
        Spacer(Modifier.height(20.dp))
        McPanel(Modifier.fillMaxWidth()) {
            Column(Modifier.fillMaxWidth()) {
                GrassLine()
                AuthPanelHead(
                    title = "Регистрация",
                    right = {
                        McChip(
                            text = "new player",
                            textColor = McColors.TextMuted,
                            style = McText.Base.copy(fontSize = 9.28.sp, lineHeight = 13.92.sp, letterSpacing = 0.74.sp),
                        )
                    },
                )
                Column(Modifier.padding(24.dp)) {
                    AuthField(
                        label = "Никнейм Minecraft",
                        value = nickname,
                        onValueChange = { nickname = it; error = null },
                        placeholder = "Ник в игре",
                    )
                    Text(
                        "Тот же ник, что и в игре",
                        style = McText.Body12,
                        color = McColors.TextMuted,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                    Spacer(Modifier.height(16.dp))
                    AuthField(
                        label = "Пароль",
                        value = password,
                        onValueChange = { password = it; error = null },
                        placeholder = "Минимум 6 символов",
                        isPassword = true,
                    )
                    Spacer(Modifier.height(16.dp))
                    AuthField(
                        label = "Подтвердите пароль",
                        value = confirm,
                        onValueChange = { confirm = it; error = null },
                        placeholder = "Повторите пароль",
                        isPassword = true,
                        imeAction = ImeAction.Done,
                        onSubmit = { if (!pending) submit() },
                    )
                    if (error != null) {
                        Spacer(Modifier.height(16.dp))
                        AuthError(error!!)
                    }
                    Spacer(Modifier.height(16.dp))
                    McButton(
                        text = if (pending) "Регистрация…" else "Зарегистрироваться",
                        onClick = { if (!pending) submit() },
                        primary = true,
                        enabled = !pending,
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(
                            horizontal = 15.2.dp,
                            vertical = 10.dp,
                        ),
                    )
                    Spacer(Modifier.height(20.dp))
                    Box(Modifier.fillMaxWidth().height(2.dp).background(Color(0x66000000)))
                    Spacer(Modifier.height(16.dp))
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        Text("Уже есть аккаунт? ", style = McText.Body14, color = McColors.TextMuted)
                        Text(
                            "Войти",
                            style = McText.Body14.copy(fontWeight = FontWeight.SemiBold),
                            color = McColors.GreenLight,
                            modifier = Modifier.clickable(onClick = onLogin),
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(20.dp))
        Text(
            "← На главную",
            style = McText.Body12,
            color = McColors.TextMuted,
            modifier = Modifier.clickable(onClick = onBack),
        )
    }
}

@Composable
private fun AuthShell(onBack: () -> Unit, content: @Composable () -> Unit) {
    Box(Modifier.fillMaxSize().mcHeroBackground()) {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 40.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            content()
        }
    }
}

@Composable
private fun AuthLogo() {
    val density = LocalDensity.current
    val shadow = Shadow(
        color = Color(0x8C000000),
        offset = Offset(with(density) { 2.dp.toPx() }, with(density) { 2.dp.toPx() }),
    )
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        GrassBlock(size = 28.dp, inset = false)
        Text(
            buildAnnotatedString {
                withStyle(SpanStyle(color = McColors.Text)) { append("АЛОПЕЦИЯ") }
                withStyle(SpanStyle(color = McColors.GreenLight)) { append("КРАФТ") }
            },
            style = McText.Base.copy(
                fontSize = 18.sp,
                lineHeight = 28.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.08.sp,
                shadow = shadow,
            ),
        )
    }
}

@Composable
private fun AuthPanelHead(title: String, right: @Composable () -> Unit = {}) {
    Column(Modifier.fillMaxWidth().background(McColors.CardAlt)) {
        Row(
            Modifier
                .fillMaxWidth()
                .drawBehind {
                    drawRect(McColors.PixelHi, size = androidx.compose.ui.geometry.Size(size.width, 2.dp.toPx()))
                }
                .padding(horizontal = 14.4.dp, vertical = 9.6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(title.uppercase(), style = McText.Head, color = McColors.Text)
            right()
        }
        Box(Modifier.fillMaxWidth().height(2.dp).background(McColors.Border))
    }
}

@Composable
private fun AuthField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    isPassword: Boolean = false,
    keyboardType: KeyboardType = KeyboardType.Text,
    imeAction: ImeAction = ImeAction.Next,
    onSubmit: (() -> Unit)? = null,
) {
    Column(Modifier.fillMaxWidth()) {
        Text(
            label.uppercase(),
            style = McText.Label.copy(letterSpacing = 1.34.sp),
            color = McColors.TextMuted,
            modifier = Modifier.padding(bottom = 6.dp),
        )
        McInput(
            value = value,
            onValueChange = onValueChange,
            placeholder = placeholder,
            isPassword = isPassword,
            keyboardType = keyboardType,
            imeAction = imeAction,
            onSubmit = onSubmit,
        )
    }
}

@Composable
private fun AuthError(message: String) {
    Text(
        message,
        style = McText.Body14,
        color = McColors.Red,
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0x2ED64545))
            .drawBehind {
                drawRect(McColors.Border, style = androidx.compose.ui.graphics.drawscope.Stroke(2.dp.toPx()))
            }
            .padding(horizontal = 12.dp, vertical = 8.dp),
    )
}
