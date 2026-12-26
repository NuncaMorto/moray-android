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
        val today = LocalDate.now()

        provideContent {
            GlanceTheme {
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
                .cornerRadius(24.dp)
                .padding(16.dp)
        ) {
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = GlanceModifier
                        .defaultWeight()
                        .clickable(actionStartActivity(openAppIntent))
                ) {
                    Text(
                        text = "Hoje",
                        style = TextStyle(
                            color = GlanceTheme.colors.onSurface,
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Text(
                        text = buildHeaderSubtitle(tasks.size, completedTodayCount),
                        style = TextStyle(
                            color = GlanceTheme.colors.onSurfaceVariant,
                            fontSize = 12.sp
                        )
                    )
                }

                Box(
                    modifier = GlanceModifier
                        .size(48.dp)
                        .cornerRadius(14.dp)
                        .background(GlanceTheme.colors.primary)
                        .clickable(actionStartActivity(quickAddIntent)),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        provider = ImageProvider(R.drawable.ic_tile_quick_add),
                        contentDescription = "Nova tarefa",
                        colorFilter = ColorFilter.tint(GlanceTheme.colors.onPrimary),
                        modifier = GlanceModifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = GlanceModifier.height(10.dp))

            // Hairline divisória editorial abaixo do cabeçalho
            Box(
                modifier = GlanceModifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(GlanceTheme.colors.surfaceVariant)
            ) {}

            Spacer(modifier = GlanceModifier.height(6.dp))

            if (tasks.isEmpty()) {
                if (completedTodayCount > 0) {
                    Column(
                        modifier = GlanceModifier
                            .fillMaxSize()
                            .padding(horizontal = 8.dp, vertical = 12.dp)
                            .clickable(actionStartActivity(openAppIntent)),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = GlanceModifier
                                .size(34.dp)
                                .cornerRadius(17.dp)
                                .background(GlanceTheme.colors.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                provider = ImageProvider(R.drawable.ic_widget_check),
                                contentDescription = "Dia concluído",
                                colorFilter = ColorFilter.tint(GlanceTheme.colors.onPrimaryContainer),
                                modifier = GlanceModifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = GlanceModifier.height(8.dp))
                        Text(
                            text = "Dia 100% concluído",
                            style = TextStyle(
                                color = GlanceTheme.colors.onSurface,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Spacer(modifier = GlanceModifier.height(2.dp))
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
                            text = "Dia leve. Toque no botão para capturar algo.",
                            style = TextStyle(
                                color = GlanceTheme.colors.onSurfaceVariant,
                                fontSize = 13.sp
                            )
                        )
                    }
                }
            } else {
                val visibleTasks = tasks.take(6)
                LazyColumn(modifier = GlanceModifier.fillMaxSize()) {
                    itemsIndexed(visibleTasks) { index, task ->
                        val metaLine = buildTaskMetaSummary(task, today)
                        val isHigh = task.priority == Priority.HIGH
                        val openTaskIntent = Intent(context, MainActivity::class.java).apply {
                            putExtra(MainActivity.EXTRA_OPEN_TASK_ID, task.id)
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                        }
                        Column(modifier = GlanceModifier.fillMaxWidth()) {
                            Row(
                                modifier = GlanceModifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = GlanceModifier
                                        .size(40.dp)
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
                                Column(
                                    modifier = GlanceModifier
                                        .defaultWeight()
                                        .padding(end = 6.dp)
                                        .clickable(actionStartActivity(openTaskIntent))
                                ) {
                                    Text(
                                        text = task.title,
                                        maxLines = 1,
                                        style = TextStyle(
                                            color = GlanceTheme.colors.onSurface,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Medium
                                        )
                                    )
                                    if (metaLine.isNotEmpty()) {
                                        Text(
                                            text = metaLine,
                                            maxLines = 1,
                                            style = TextStyle(
                                                color = GlanceTheme.colors.onSurfaceVariant,
                                                fontSize = 11.sp
                                            )
                                        )
                                    }
                                }
                            }
                            if (index < visibleTasks.lastIndex) {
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

    private fun buildHeaderSubtitle(pendingCount: Int, completedTodayCount: Int): String = when {
        pendingCount == 0 && completedTodayCount > 0 ->
            if (completedTodayCount == 1) "1 concluída hoje" else "$completedTodayCount concluídas hoje"
        pendingCount == 0 -> "Tudo em dia"
        pendingCount == 1 && completedTodayCount > 0 -> "1 pendente · $completedTodayCount feita(s)"
        pendingCount == 1 -> "1 tarefa pendente"
        completedTodayCount > 0 -> "$pendingCount pendentes · $completedTodayCount feita(s)"
        else -> "$pendingCount tarefas pendentes"
    }

    private fun buildTaskMetaSummary(task: Task, today: LocalDate): String {
        val parts = mutableListOf<String>()
        if (task.isOverdueScheduled(today)) {
            parts += "Atrasada"
        }
        task.scheduledTime?.let { time ->
            parts += formatTimePt(time)
        }
        task.deadlineDate?.let { deadline ->
            parts += "Prazo ${formatShortDatePt(deadline, today)}"
        }
        return parts.joinToString(" · ")
    }
}
