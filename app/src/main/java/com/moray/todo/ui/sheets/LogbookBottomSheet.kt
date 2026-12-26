package com.moray.todo.ui.sheets

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.Replay
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.moray.todo.core.designsystem.ExpressiveEmptyState
import com.moray.todo.core.designsystem.LocalReducedMotion
import com.moray.todo.core.designsystem.MorayDisplayFontFamily
import com.moray.todo.core.designsystem.MorayHairline
import com.moray.todo.core.designsystem.formatTimePt
import com.moray.todo.core.designsystem.projectAccentColor
import com.moray.todo.domain.insights.CompletedDayGroup
import com.moray.todo.domain.insights.CompletionInsightsEngine
import com.moray.todo.domain.insights.DailyCompletionPoint
import com.moray.todo.domain.insights.WeeklyCompletionSummary
import com.moray.todo.domain.model.Project
import com.moray.todo.domain.model.Task
import com.moray.todo.ui.screens.SectionLabel
import java.time.Instant
import java.time.ZoneId

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun LogbookBottomSheet(
    weeklySummary: WeeklyCompletionSummary,
    historyGroups: List<CompletedDayGroup>,
    oldCompletedCount: Int,
    projectsById: Map<String, Project>,
    onReopenTask: (Task) -> Unit,
    onOpenTask: (Task) -> Unit,
    onClearOldCompleted: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showCleanConfirmDialog by remember { mutableStateOf(false) }
    val totalHistoryTasks = remember(historyGroups) { historyGroups.sumOf { it.tasks.size } }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.92f)
                .navigationBarsPadding(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            item(key = "logbook_title") {
                Column(modifier = Modifier.padding(bottom = 14.dp)) {
                    Text(
                        text = "Concluídas & Ritmo",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = CompletionInsightsEngine.warmSummarySubtitlePt(weeklySummary),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Faixa executiva de 3 KPIs tabulares separados por hairline
            item(key = "logbook_kpi_strip") {
                Column(modifier = Modifier.fillMaxWidth()) {
                    MorayHairline()
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min)
                            .padding(vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LogbookKpiCell(
                            value = "${weeklySummary.totalCompleted}",
                            label = "Últimos 7 dias",
                            accent = true,
                            modifier = Modifier.weight(1f)
                        )
                        Box(
                            modifier = Modifier
                                .width(0.75.dp)
                                .fillMaxHeight()
                                .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.72f))
                        )
                        LogbookKpiCell(
                            value = "${weeklySummary.bestDay?.count ?: 0}",
                            label = weeklySummary.bestDay?.shortDayLabelPt
                                ?.replaceFirstChar { it.uppercase() }
                                ?.let { "Pico ($it)" } ?: "Melhor dia",
                            accent = false,
                            modifier = Modifier.weight(1f)
                        )
                        Box(
                            modifier = Modifier
                                .width(0.75.dp)
                                .fillMaxHeight()
                                .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.72f))
                        )
                        LogbookKpiCell(
                            value = "$totalHistoryTasks",
                            label = "Histórico",
                            accent = false,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    MorayHairline()
                    Spacer(Modifier.height(14.dp))
                }
            }

            item(key = "weekly_rhythm_chart") {
                WeeklyRhythmChart(
                    summary = weeklySummary,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
            }

            item(key = "history_section_bar") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp, bottom = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Histórico de concluídas",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    if (oldCompletedCount > 0) {
                        TextButton(onClick = { showCleanConfirmDialog = true }) {
                            Icon(
                                imageVector = Icons.Outlined.DeleteSweep,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "Limpar ($oldCompletedCount)",
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }

            if (historyGroups.isEmpty()) {
                item(key = "logbook_empty") {
                    ExpressiveEmptyState(
                        title = "Nenhuma tarefa concluída ainda",
                        subtitle = "Conclua tarefas no seu ritmo — suas entregas e o resumo semanal aparecerão aqui.",
                        polygon = MaterialShapes.Clover4Leaf,
                        icon = Icons.Outlined.Spa,
                        compact = true
                    )
                }
            } else {
                historyGroups.forEach { group ->
                    item(key = "log_hdr_${group.date?.toString() ?: "undated"}") {
                        SectionLabel(
                            title = group.labelPt,
                            count = group.tasks.size,
                            modifier = Modifier.padding(horizontal = 0.dp)
                        )
                    }
                    itemsIndexed(
                        items = group.tasks,
                        key = { _, task -> "log_task_${task.id}" }
                    ) { index, task ->
                        CompletedHistoryRow(
                            task = task,
                            index = index,
                            groupSize = group.tasks.size,
                            project = task.projectId?.let { projectsById[it] },
                            onReopen = { onReopenTask(task) },
                            onClick = { onOpenTask(task) },
                            modifier = Modifier.animateItem(
                                placementSpec = MaterialTheme.motionScheme.defaultSpatialSpec()
                            )
                        )
                    }
                }
            }
        }
    }

    if (showCleanConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showCleanConfirmDialog = false },
            title = { Text("Limpar concluídas antigas?") },
            text = {
                Text(
                    "Isso removerá permanentemente $oldCompletedCount tarefa(s) concluída(s) há mais de 30 dias. Tarefas recentes e ativas permanecem intactas."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showCleanConfirmDialog = false
                        onClearOldCompleted()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    )
                ) {
                    Text("Limpar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCleanConfirmDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
private fun LogbookKpiCell(
    value: String,
    label: String,
    accent: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineMedium.copy(
                fontFamily = MorayDisplayFontFamily,
                fontFeatureSettings = "tnum"
            ),
            color = if (accent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun WeeklyRhythmChart(
    summary: WeeklyCompletionSummary,
    modifier: Modifier = Modifier
) {
    val reducedMotion = LocalReducedMotion.current
    val motionScheme = MaterialTheme.motionScheme

    if (summary.days.isEmpty()) return

    val maxVal = summary.maxDailyCount.coerceAtLeast(1)

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            summary.days.forEach { dayPoint ->
                val isBest = summary.bestDay?.date == dayPoint.date && dayPoint.count > 0
                val targetFraction = if (dayPoint.count == 0) {
                    0.08f
                } else {
                    (0.20f + 0.80f * (dayPoint.count.toFloat() / maxVal.toFloat())).coerceIn(0.20f, 1f)
                }
                val barFraction by animateFloatAsState(
                    targetValue = targetFraction,
                    animationSpec = if (reducedMotion) {
                        tween(150)
                    } else {
                        motionScheme.defaultSpatialSpec()
                    },
                    label = "DayBar_${dayPoint.date}"
                )
                DailyBarColumn(
                    point = dayPoint,
                    isBest = isBest,
                    barFraction = barFraction,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun DailyBarColumn(
    point: DailyCompletionPoint,
    isBest: Boolean,
    barFraction: Float,
    modifier: Modifier = Modifier
) {
    val barColor = when {
        point.count == 0 -> MaterialTheme.colorScheme.outlineVariant
        isBest -> MaterialTheme.colorScheme.primary
        point.isToday -> MaterialTheme.colorScheme.onSurface
        else -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.36f)
    }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Text(
            text = "${point.count}",
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = if (point.count > 0 && (isBest || point.isToday)) FontWeight.SemiBold else FontWeight.Normal,
                fontFeatureSettings = "tnum"
            ),
            color = when {
                point.count == 0 -> MaterialTheme.colorScheme.onSurfaceVariant
                isBest -> MaterialTheme.colorScheme.primary
                else -> MaterialTheme.colorScheme.onSurface
            },
            maxLines = 1,
            softWrap = false
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp),
            contentAlignment = Alignment.BottomCenter
        ) {
            if (point.count == 0) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2.dp)
                        .clip(CircleShape)
                        .background(barColor)
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight(barFraction)
                        .clip(RoundedCornerShape(8.dp))
                        .background(barColor)
                )
            }
        }

        Text(
            text = if (point.isToday) "Hoje" else point.shortDayLabelPt.replaceFirstChar { it.uppercase() },
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (point.isToday || isBest) FontWeight.SemiBold else FontWeight.Normal
            ),
            color = if (point.isToday) {
                MaterialTheme.colorScheme.onSurface
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
            maxLines = 1,
            softWrap = false
        )
    }
}

@Composable
private fun CompletedHistoryRow(
    task: Task,
    index: Int,
    groupSize: Int,
    project: Project?,
    onReopen: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isFirst = index == 0
    val isLast = index == groupSize - 1
    val shape = RoundedCornerShape(
        topStart = if (isFirst) 18.dp else 4.dp,
        topEnd = if (isFirst) 18.dp else 4.dp,
        bottomStart = if (isLast) 18.dp else 4.dp,
        bottomEnd = if (isLast) 18.dp else 4.dp
    )

    val completedTimeLabel = remember(task.completedAtEpochMs) {
        task.completedAtEpochMs?.takeIf { it > 0L }?.let { ms ->
            val time = Instant.ofEpochMilli(ms).atZone(ZoneId.systemDefault()).toLocalTime()
            formatTimePt(time)
        }
    }

    Surface(
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Outlined.Check,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.82f),
                    textDecoration = TextDecoration.LineThrough,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                val metaParts = buildList {
                    project?.let { add(it.name) }
                    completedTimeLabel?.let { add("às $it") }
                    if (task.tags.isNotEmpty()) add(task.tags.take(2).joinToString(" ") { "@$it" })
                }
                if (metaParts.isNotEmpty()) {
                    Spacer(Modifier.height(3.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (project != null) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(projectAccentColor(project.colorIndex))
                            )
                        }
                        Text(
                            text = metaParts.joinToString("  ·  "),
                            style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            IconButton(
                onClick = onReopen,
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Icon(
                    imageVector = Icons.Outlined.Replay,
                    contentDescription = "Reabrir tarefa",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(19.dp)
                )
            }
        }
    }
}
