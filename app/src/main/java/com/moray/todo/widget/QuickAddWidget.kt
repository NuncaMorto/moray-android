package com.moray.todo.widget

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.ColorFilter
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalSize
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxHeight
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.moray.todo.MainActivity
import com.moray.todo.MorayApplication
import com.moray.todo.R
import com.moray.todo.core.designsystem.formatTimePt
import com.moray.todo.data.repository.TodayWidgetSnapshot
import com.moray.todo.domain.model.UserPreferences
import kotlinx.coroutines.flow.first

class QuickAddWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = QuickAddWidget()
}

/**
 * Widget Jetpack Glance (2×2 / 2×1) alinhado às 4 paletas autorais Moray:
 * - Em 2×2: mostra a próxima tarefa + progresso "X / Y hoje" + botão + de 1 toque (Figma Página 14).
 * - Em 2×1 compacto: mostra captura rápida 1 toque + Modo Foco.
 */
class QuickAddWidget : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val app = context.applicationContext as? MorayApplication
        val snapshot = app?.taskRepository?.getTodayWidgetSnapshot()
            ?: TodayWidgetSnapshot(emptyList(), 0)
        val prefs = runCatching { app?.preferencesRepository?.preferencesFlow?.first() }
            .getOrNull() ?: UserPreferences()
        val colors = MorayGlanceTheme.colorProvidersFor(prefs.palette, prefs.themeMode)

        provideContent {
            GlanceTheme(colors = colors) {
                QuickAddWidgetContent(context = context, snapshot = snapshot)
            }
        }
    }

    @Composable
    private fun QuickAddWidgetContent(
        context: Context,
        snapshot: TodayWidgetSnapshot
    ) {
        val widgetSize = LocalSize.current
        val isTallCard = widgetSize.height >= 112.dp
        val isUltraCompact = widgetSize.width < 148.dp
        val isCompactWidth = widgetSize.width < 180.dp
        val outerPad = if (widgetSize.height < 60.dp) 4.dp else 10.dp

        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val quickAddIntent = Intent(context, MainActivity::class.java).apply {
            action = MainActivity.ACTION_QUICK_ADD
            putExtra(MainActivity.EXTRA_OPEN_QUICK_ADD, true)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val focusIntent = Intent(context, MainActivity::class.java).apply {
            action = MainActivity.ACTION_START_FOCUS
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }

        if (isTallCard) {
            val nextTask = snapshot.activeTasks.firstOrNull()
            val totalToday = snapshot.activeTasks.size + snapshot.completedTodayCount
            val eyebrow = when {
                nextTask?.scheduledTime != null -> "Próxima · ${formatTimePt(nextTask.scheduledTime)}"
                nextTask != null -> "Próxima de hoje"
                else -> "Hoje"
            }

            Column(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .background(GlanceTheme.colors.surface)
                    .cornerRadius(24.dp)
                    .padding(14.dp)
                    .clickable(actionStartActivity(openAppIntent))
            ) {
                Text(
                    text = eyebrow,
                    maxLines = 1,
                    style = TextStyle(
                        color = GlanceTheme.colors.primary,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Medium
                    )
                )
                Spacer(modifier = GlanceModifier.height(6.dp))
                Text(
                    text = nextTask?.title ?: "Tudo em paz por hoje",
                    maxLines = 2,
                    modifier = GlanceModifier.defaultWeight(),
                    style = TextStyle(
                        color = GlanceTheme.colors.onSurface,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
                Row(
                    modifier = GlanceModifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (totalToday == 0) {
                            "Dia livre"
                        } else {
                            "${snapshot.completedTodayCount} / $totalToday hoje"
                        },
                        maxLines = 1,
                        modifier = GlanceModifier.defaultWeight(),
                        style = TextStyle(
                            color = GlanceTheme.colors.onSurfaceVariant,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    )
                    Box(
                        modifier = GlanceModifier
                            .size(38.dp)
                            .cornerRadius(19.dp)
                            .background(GlanceTheme.colors.primary)
                            .clickable(actionStartActivity(quickAddIntent)),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            provider = ImageProvider(R.drawable.ic_tile_quick_add),
                            contentDescription = "Nova tarefa",
                            colorFilter = ColorFilter.tint(GlanceTheme.colors.onPrimary),
                            modifier = GlanceModifier.size(16.dp)
                        )
                    }
                }
            }
            return
        }

        Row(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(GlanceTheme.colors.surface)
                .cornerRadius(22.dp)
                .padding(outerPad),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = GlanceModifier
                    .defaultWeight()
                    .fillMaxHeight()
                    .cornerRadius(16.dp)
                    .background(GlanceTheme.colors.primary)
                    .clickable(actionStartActivity(quickAddIntent))
                    .padding(horizontal = if (isUltraCompact) 6.dp else 12.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    provider = ImageProvider(R.drawable.ic_tile_quick_add),
                    contentDescription = "Nova tarefa",
                    colorFilter = ColorFilter.tint(GlanceTheme.colors.onPrimary),
                    modifier = GlanceModifier.size(16.dp)
                )
                if (!isUltraCompact) {
                    Spacer(modifier = GlanceModifier.width(6.dp))
                    Text(
                        text = if (isCompactWidth) "Tarefa" else "Nova tarefa",
                        maxLines = 1,
                        style = TextStyle(
                            color = GlanceTheme.colors.onPrimary,
                            fontSize = if (isCompactWidth) 13.sp else 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                    )
                }
            }

            Spacer(modifier = GlanceModifier.width(6.dp))

            Box(
                modifier = GlanceModifier
                    .fillMaxHeight()
                    .width(if (isUltraCompact) 54.dp else if (isCompactWidth) 62.dp else 76.dp)
                    .cornerRadius(16.dp)
                    .background(GlanceTheme.colors.surfaceVariant)
                    .clickable(actionStartActivity(focusIntent))
                    .padding(horizontal = 6.dp, vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Foco",
                    maxLines = 1,
                    style = TextStyle(
                        color = GlanceTheme.colors.onSurfaceVariant,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                )
            }
        }
    }
}
