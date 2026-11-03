package ru.alopetsiyacraft.app.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.alopetsiyacraft.app.ui.components.mcInset
import ru.alopetsiyacraft.app.ui.theme.McColors
import ru.alopetsiyacraft.app.ui.theme.McText

@Composable
fun SettingsSectionHeading(text: String, modifier: Modifier = Modifier) {
    Text(
        text.uppercase(),
        style = McText.Base.copy(
            fontSize = 14.sp,
            lineHeight = 20.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.4.sp,
        ),
        color = McColors.Text,
        maxLines = 1,
        modifier = modifier,
    )
}

@Composable
fun SettingsInput(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    height: Dp = 42.84.dp,
    fontSize: Int = 16,
    lineHeight: Float = 22.857f,
    imeAction: ImeAction = ImeAction.Next,
    onSubmit: (() -> Unit)? = null,
) {
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .mcInset()
            .padding(2.dp)
            .padding(horizontal = 11.2.dp, vertical = 8.dp),
        singleLine = true,
        textStyle = McText.Base.copy(
            fontSize = fontSize.sp,
            lineHeight = lineHeight.sp,
            color = McColors.Text,
        ),
        cursorBrush = SolidColor(McColors.Text),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text, imeAction = imeAction),
        keyboardActions = KeyboardActions(onDone = { onSubmit?.invoke() }),
        decorationBox = { inner ->
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.CenterStart) {
                if (value.isEmpty()) {
                    Text(
                        placeholder,
                        style = McText.Base.copy(fontSize = fontSize.sp, lineHeight = lineHeight.sp),
                        color = McColors.TextMuted.copy(alpha = 0.45f),
                        maxLines = 1,
                        overflow = TextOverflow.Clip,
                    )
                }
                inner()
            }
        },
    )
}

@Composable
fun SettingsLinkText(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Text(
        text,
        style = McText.Body12,
        color = McColors.GreenLight,
        modifier = modifier.clickable(onClick = onClick),
    )
}

@Composable
fun SettingsExternalText(
    label: String,
    value: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Text(value, style = McText.Body12, color = McColors.TextSecondary)
        Spacer(Modifier.width(4.dp))
        SettingsLinkText(label, onClick)
    }
}

@Composable
fun PreviewGradient(value: String, modifier: Modifier = Modifier) {
    val colors = when (value) {
        "grass" -> listOf(Color(0xFF16240F), Color(0xFF3F6D28), Color(0xFF5D9C3C), Color(0xFF8B7355))
        "nether" -> listOf(Color(0xFF250808), Color(0xFF6B1717), Color(0xFFD64545))
        "end" -> listOf(Color(0xFF0F0A1E), Color(0xFF2E1F4A), Color(0xFF8B5CF6))
        "ocean" -> listOf(Color(0xFF071A2B), Color(0xFF1F4E79), Color(0xFF4A90E2))
        "sunset" -> listOf(Color(0xFF2A1020), Color(0xFFB34A2F), Color(0xFFF2C94C))
        "night" -> listOf(Color(0xFF08080E), Color(0xFF1B1B2B), Color(0xFF3A3A5A))
        else -> listOf(Color(0xFF0D1A08), Color(0xFF3F6D28), Color(0xFF121212))
    }
    Box(
        modifier.background(
            Brush.linearGradient(colors),
        ),
    )
}

@Composable
fun WidthSelect(
    value: String,
    onSelect: (String) -> Unit,
    width: Dp,
    modifier: Modifier = Modifier,
) {
    var open by remember { mutableStateOf(false) }
    val labels = mapOf(
        "third" to "Треть",
        "half" to "Половина",
        "two_thirds" to "Две трети",
        "five_sixths" to "Пять шестых",
        "full" to "Вся ширина",
    )
    Box(modifier.width(width).height(36.dp)) {
        Row(
            Modifier.fillMaxSize().mcInset().clickable { open = true }.padding(horizontal = 11.2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                labels[value] ?: "Половина",
                style = McText.Base.copy(fontSize = 16.sp, lineHeight = 24.sp),
                color = McColors.Text,
                maxLines = 1,
                modifier = Modifier.weight(1f),
            )
            Text("⌄", style = McText.Body12, color = McColors.Text)
        }
        androidx.compose.material3.DropdownMenu(
            expanded = open,
            onDismissRequest = { open = false },
            containerColor = McColors.Card,
            border = androidx.compose.foundation.BorderStroke(2.dp, McColors.Border),
        ) {
            labels.forEach { (key, label) ->
                Box(
                    Modifier.fillMaxWidth().clickable {
                        onSelect(key)
                        open = false
                    }.padding(horizontal = 12.dp, vertical = 8.dp),
                ) {
                    Text(label, style = McText.Body14, color = McColors.Text)
                }
            }
        }
    }
}
