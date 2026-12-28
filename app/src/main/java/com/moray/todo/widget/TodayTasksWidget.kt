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
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.lazy.LazyColumn
import androidx.glance.appwidget.lazy.itemsIndexed
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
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
import com.moray.todo.core.designsystem.formatShortDatePt
import com.moray.todo.core.designsystem.formatTimePt
import com.moray.todo.data.repository.TodayWidgetSnapshot
import com.moray.todo.domain.model.Priority
import com.moray.todo.domain.model.Task
import com.moray.todo.domain.model.UserPreferences
import kotlinx.coroutines.flow.first
import java.time.LocalDate

private val TaskIdParamKey = ActionParameters.Key<String>("task_id")

class TodayTasksWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = TodayTasksWidget()
}

class ToggleTaskWidgetAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        val taskId = parameters[TaskIdParamKey] ?: return
        val app = context.applicationContext as? MorayApplication ?: return
        app.taskRepository.toggleTaskCompletion(taskId)
    }
}

class TodayTasksWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val app = context.applicationContext as? MorayApplication
        val snapshot = app?.taskRepository?.getTodayWidgetSnapshot()
            ?: TodayWidgetSnapshot(emptyList(), 0)
        val prefs = runCatching { app?.preferencesRepository?.preferencesFlow?.first() }
            .getOrNull() ?: UserPreferences()
        val today = LocalDate.now()
        val colors = MorayGlanceTheme.colorProvidersFor(prefs.palette, prefs.themeMode)

        provideContent {
            GlanceTheme(colors = colors) {
                WidgetContent(
                    context = context,
                    tasks = snapshot.activeTasks,
                    completedTodayCount = snapshot.completedTodayCount,
                    today = today
                )
            }
        }
    }

    @Composable
    private fun WidgetContent(
        context: Context,
        tasks: List<Task>,
        completedTodayCount: Int,
        today: LocalDate
    ) {
        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val quickAddIntent = Intent(context, MainActivity::class.java).apply {
            action = MainActivity.ACTION_QUICK_ADD
            putExtra(MainActivity.EXTRA_OPEN_QUICK_ADD, true)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }

        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(GlanceTheme.colors.surface)
                .cornerRadius(26.dp)
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            // Cabeçalho editorial: "Hoje  3 restantes" + botão squircle 1-toque (+)
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = GlanceModifier
                        .defaultWeight()
                        .clickable(actionStartActivity(openAppIntent)),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Hoje",
                        style = TextStyle(
                            color = GlanceTheme.colors.onSurface,
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Spacer(modifier = GlanceModifier.width(8.dp))
                    Text(
                        text = buildHeaderCountLabel(tasks.size, completedTodayCount),
                        maxLines = 1,
                        style = TextStyle(
                            color = GlanceTheme.colors.primary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    )
                }

                Box(
                    modifier = GlanceModifier
                        .size(44.dp)
                        .cornerRadius(14.dp)
                        .background(GlanceTheme.colors.primary)
                        .clickable(actionStartActivity(quickAddIntent)),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        provider = ImageProvider(R.drawable.ic_tile_quick_add),
                        contentDescription = "Nova tarefa",
                        colorFilter = ColorFilter.tint(GlanceTheme.colors.onPrimary),
                        modifier = GlanceModifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = GlanceModifier.height(8.dp))

            if (tasks.isEmpty()) {
                if (completedTodayCount > 0) {
                    Column(
                        modifier = GlanceModifier
                            .fillMaxSize()
                            .padding(horizontal = 8.dp, vertical = 10.dp)
                            .clickable(actionStartActivity(openAppIntent)),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = GlanceModifier
                                .size(32.dp)
                                .cornerRadius(16.dp)
                                .background(GlanceTheme.colors.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                provider = ImageProvider(R.drawable.ic_widget_check),
                                contentDescription = "Dia concluído",
                                colorFilter = ColorFilter.tint(GlanceTheme.colors.onPrimaryContainer),
                                modifier = GlanceModifier.size(16.dp)
                            )
                        }
                        Spacer(modifier = GlanceModifier.height(6.dp))
                        Text(
                            text = "Dia concluído",
                            style = TextStyle(
                                color = GlanceTheme.colors.onSurface,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Text(
                            text = if (completedTodayCount == 1) {
                                "1 tarefa finalizada hoje"
                            } else {
                                "$completedTodayCount tarefas finalizadas hoje"
                            },
                            style = TextStyle(
                                color = GlanceTheme.colors.onSurfaceVariant,
                                fontSize = 12.sp
                            )
                        )
                    }
                } else {
                    Box(
                        modifier = GlanceModifier
                            .fillMaxSize()
                            .clickable(actionStartActivity(openAppIntent)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Dia leve. Toque em + para capturar.",
                            style = TextStyle(
                                color = GlanceTheme.colors.onSurfaceVariant,
                                fontSize = 13.sp
                            )
                        )
                    }
                }
            } else {
                val visibleTasks = tasks.take(4)
                LazyColumn(modifier = GlanceModifier.fillMaxSize()) {
                    itemsIndexed(visibleTasks) { index, task ->
                        val trailingTime = buildTrailingTimeLabel(task, today)
                        val isHigh = task.priority == Priority.HIGH
                        val openTaskIntent = Intent(context, MainActivity::class.java).apply {
                            putExtra(MainActivity.EXTRA_OPEN_TASK_ID, task.id)
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                        }
                        Column(modifier = GlanceModifier.fillMaxWidth()) {
                            Row(
                                modifier = GlanceModifier
                                    .fillMaxWidth()
                                    .padding(vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = GlanceModifier
                                        .size(38.dp)
                                        .clickable(
                                            actionRunCallback<ToggleTaskWidgetAction>(
                                                actionParametersOf(TaskIdParamKey to task.id)
                                            )
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Image(
                                        provider = ImageProvider(
                                            if (isHigh) R.drawable.ic_widget_priority_dot else R.drawable.ic_widget_circle
                                        ),
                                        contentDescription = if (isHigh) "Prioridade alta" else "Concluir tarefa",
                                        colorFilter = ColorFilter.tint(
                                            if (isHigh) GlanceTheme.colors.error else GlanceTheme.colors.outline
                                        ),
                                        modifier = GlanceModifier.size(18.dp)
                                    )
                                }
                                Text(
                                    text = task.title,
                                    maxLines = 1,
                                    modifier = GlanceModifier
                                        .defaultWeight()
                                        .padding(end = 8.dp)
                                        .clickable(actionStartActivity(openTaskIntent)),
                                    style = TextStyle(
                                        color = GlanceTheme.colors.onSurface,
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                )
                                if (trailingTime.isNotEmpty()) {
                                    Text(
                                        text = trailingTime,
                                        maxLines = 1,
                                        style = TextStyle(
                                            color = if (task.isOverdueScheduled(today)) {
                                                GlanceTheme.colors.error
                                            } else {
                                                GlanceTheme.colors.primary
                                            },
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Medium
                                        )
                                    )
                                }
                            }
                            // Hairline inset alinhada ao texto (referência Figma Página 14)
                            if (index < visibleTasks.lastIndex) {
                                Box(
                                    modifier = GlanceModifier
                                        .fillMaxWidth()
                                        .padding(start = 38.dp)
                                ) {
                                    Box(
                                        modifier = GlanceModifier
                                            .fillMaxWidth()
                                            .height(1.dp)
                                            .background(GlanceTheme.colors.surfaceVariant)
                                    ) {}
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private fun buildHeaderCountLabel(pendingCount: Int, completedTodayCount: Int): String = when {
        pendingCount == 0 && completedTodayCount > 0 ->
            if (completedTodayCount == 1) "1 concluída" else "$completedTodayCount concluídas"
        pendingCount == 0 -> "em dia"
        pendingCount == 1 -> "1 restante"
        else -> "$pendingCount restantes"
    }

    private fun buildTrailingTimeLabel(task: Task, today: LocalDate): String = when {
        task.scheduledTime != null -> formatTimePt(task.scheduledTime)
        task.isOverdueScheduled(today) -> "Atrasada"
        task.deadlineDate != null -> formatShortDatePt(task.deadlineDate, today)
        else -> ""
    }
}
