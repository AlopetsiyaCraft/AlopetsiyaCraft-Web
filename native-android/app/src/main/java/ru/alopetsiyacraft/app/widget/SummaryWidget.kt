package ru.alopetsiyacraft.app.widget

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.Action
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import ru.alopetsiyacraft.app.MainActivity
import ru.alopetsiyacraft.app.data.Api
import ru.alopetsiyacraft.app.data.Prefs

/**
 * Домашний виджет: онлайн, сезон и число игроков.
 * Данные публичные, авторизация не нужна. Тап открывает приложение.
 */
class SummaryWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val summary = runCatching {
            val url = Prefs.serverUrl(context) ?: return@runCatching null
            Api.summary(url)
        }.getOrNull()

        val launchApp = actionStartActivity(Intent(context, MainActivity::class.java))

        provideContent {
            WidgetContent(summary, launchApp)
        }
    }
}

@Composable
private fun WidgetContent(summary: ru.alopetsiyacraft.app.data.Summary?, launchApp: Action) {
    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(ColorProvider(Color(0xFF121212)))
            .padding(12.dp)
            .clickable(launchApp),
        verticalAlignment = Alignment.Top,
    ) {
        Text(
            text = "АЛОПЕЦИЯКРАФТ",
            style = TextStyle(
                color = ColorProvider(Color(0xFF7CC576)),
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
            ),
        )
        Spacer(GlanceModifier.height(8.dp))

        if (summary == null) {
            Text(
                text = "Откройте приложение и укажите адрес сервера",
                style = TextStyle(color = ColorProvider(Color(0xFF9A9A9A)), fontSize = 11.sp),
            )
            return@Column
        }

        Text(
            text = "Онлайн: ${summary.online}",
            style = TextStyle(
                color = ColorProvider(Color(0xFFE6E6E6)),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
            ),
        )
        Spacer(GlanceModifier.height(4.dp))
        Text(
            text = "Сезон ${summary.season ?: "—"} · игроков ${summary.totalPlayers}",
            style = TextStyle(color = ColorProvider(Color(0xFF9A9A9A)), fontSize = 11.sp),
        )
        if (summary.players.isNotEmpty()) {
            Spacer(GlanceModifier.height(6.dp))
            Text(
                text = "Топ: ${summary.players.first().nickname}",
                style = TextStyle(color = ColorProvider(Color(0xFFF2C94C)), fontSize = 11.sp),
            )
        }
    }
}

class SummaryWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = SummaryWidget()
}
