package com.moray.todo.ui.screens

import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Sort
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.moray.todo.core.designsystem.ExpressiveEmptyState
import com.moray.todo.core.designsystem.LocalReducedMotion
import com.moray.todo.core.designsystem.MorayDisplayFontFamily
import com.moray.todo.core.designsystem.MorayHairline
import com.moray.todo.core.designsystem.MoraySegmentedButtonGroup
import com.moray.todo.core.designsystem.SegmentedTaskCard
import com.moray.todo.core.designsystem.formatDurationPt
import com.moray.todo.core.designsystem.formatHeaderDatePt
import com.moray.todo.core.designsystem.formatTimePt
import com.moray.todo.core.designsystem.priorityAccentColor
import com.moray.todo.core.designsystem.projectAccentColor
import com.moray.todo.domain.model.Priority
import com.moray.todo.domain.model.Project
import com.moray.todo.domain.model.Task
import com.moray.todo.domain.model.TimeBucket
import com.moray.todo.domain.model.TodayViewMode
import com.moray.todo.domain.query.TaskQueryEngine
import com.moray.todo.domain.query.TaskSortOption
import com.moray.todo.ui.MorayUiState
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.TextStyle
import java.util.Locale

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun TodayScreen(
    state: MorayUiState,
    onSetViewMode: (TodayViewMode) -> Unit,
    onSetSortOption: (TaskSortOption) -> Unit,
    onOpenLogbook: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenDailyReview: () -> Unit,
    onOpenQuickAdd: () -> Unit,
    onRescheduleAllOverdue: () -> Unit,
    onToggleShowCompleted: (Boolean) -> Unit,
    onToggleComplete: (Task) -> Unit,
    onSnoozeTomorrow: (Task) -> Unit,
    onTaskClick: (Task) -> Unit,
    onTaskLongClick: (Task) -> Unit,
    onStartFocus: (Task) -> Unit,
    onSelectTimelineDate: (LocalDate) -> Unit = {},
    onOpenConflictSheet: () -> Unit = {},
    listState: LazyListState = rememberLazyListState(),
    modifier: Modifier = Modifier
) {
    val projectsMap = state.projectById
    val todayTotal = state.todayActiveTasks.size + state.todayCompletedTasks.size
    val todayCompleted = state.todayCompletedTasks.size
    val reducedMotion = LocalReducedMotion.current
    val targetProgress = if (todayTotal == 0) 0f else (todayCompleted.toFloat() / todayTotal.toFloat()).coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = targetProgress,
        label = "TodayCompactWavyProgress"
    )
    val selectedDay = state.selectedTimelineDate
    val timelineTasks = remember(state.tasks, selectedDay, state.today, state.todayActiveTasks) {
        val base = if (selectedDay == state.today) {
            state.todayActiveTasks
        } else {
            TaskQueryEngine.sortTasks(
                tasks = state.tasks.filter { !it.isCompleted && it.scheduledDate == selectedDay },
                sortOption = TaskSortOption.DEFAULT
            )
        }
        base.sortedWith(
            compareBy<Task>(
                { it.scheduledTime == null },
                { it.scheduledTime ?: LocalTime.MAX },
                { it.timeBucket.ordinal }
            )
        )
    }

    LazyColumn(
        state = listState,
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surfaceContainerLow),
        contentPadding = PaddingValues(top = 6.dp, bottom = 116.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        // Cabeçalho editorial único e enxuto (~80dp mais espaço acima da dobra -> 4-5 tarefas visíveis logo na abertura)
        item(key = "today_header") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "Hoje",
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        // Indicador discreto não-bloqueante de fila local / conflito (Figma Página 23)
                        val pendingCount = state.pendingSyncTaskIds.size
                        val conflictCount = state.syncConflicts.size
                        if (conflictCount > 0 || pendingCount > 0) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (conflictCount > 0) {
                                    MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.85f)
                                } else {
                                    MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.85f)
                                },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clickable(onClick = onOpenConflictSheet)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (conflictCount > 0) MaterialTheme.colorScheme.error
                                                else Color(0xFFC8872B)
                                            )
                                    )
                                    Text(
                                        text = if (conflictCount > 0) {
                                            "$conflictCount conflito"
                                        } else {
                                            "$pendingCount locais"
                                        },
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFeatureSettings = "tnum",
                                            fontWeight = FontWeight.SemiBold
                                        ),
                                        color = if (conflictCount > 0) {
                                            MaterialTheme.colorScheme.onErrorContainer
                                        } else {
                                            MaterialTheme.colorScheme.onTertiaryContainer
                                        },
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onOpenLogbook) {
                            Icon(
                                Icons.Outlined.History,
                                contentDescription = "Concluídas e ritmo",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = onOpenSearch) {
                            Icon(
                                Icons.Outlined.Search,
                                contentDescription = "Buscar tarefas",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = onOpenSettings) {
                            Icon(
                                Icons.Outlined.Settings,
                                contentDescription = "Configurações",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Linha compacta única: Data + progresso tabular + acesso direto a "Planejar meu dia"
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val dateAndCount = if (todayTotal > 0) {
                        "${formatHeaderDatePt(state.today)}  ·  $todayCompleted/$todayTotal"
                    } else {
                        formatHeaderDatePt(state.today)
                    }
                    Text(
                        text = dateAndCount,
                        style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )

                    if (state.reviewQueue.isNotEmpty()) {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable(onClick = onOpenDailyReview)
                                .padding(horizontal = 6.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "Planejar (${state.reviewQueue.size})",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontFeatureSettings = "tnum"
                                ),
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                                softWrap = false
                            )
                            Icon(
                                imageVector = Icons.Outlined.ChevronRight,
                                contentDescription = "Planejar meu dia",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                // LinearWavyProgressIndicator fino de 4dp (zero excesso vertical)
                if (todayTotal > 0) {
                    Spacer(Modifier.height(6.dp))
                    LinearWavyProgressIndicator(
                        progress = { animatedProgress },
                        amplitude = {
                            if (reducedMotion || todayCompleted >= todayTotal) 0f else 0.7f
                        },
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                    )
                }

                Spacer(Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MoraySegmentedButtonGroup(
                        options = TodayViewMode.entries,
                        selected = state.todayViewMode,
                        labelFor = { it.labelPt },
                        onSelect = onSetViewMode,
                        modifier = Modifier.weight(1f)
                    )
                    if (state.todayViewMode == TodayViewMode.LIST && state.todayActiveTasks.size > 1) {
                        QuickSortMenuButton(
                            selected = state.todaySortOption,
                            onSelect = onSetSortOption
                        )
                    }
                }

                Spacer(Modifier.height(6.dp))
                MorayHairline()
            }
        }

        // Banner discreto de conflito aguardando revisão (Figma Página 23)
        if (state.syncConflicts.isNotEmpty()) {
            item(key = "sync_conflict_banner") {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.65f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                        .clickable(onClick = onOpenConflictSheet)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (state.syncConflicts.size == 1) {
                                    "1 conflito aguardando revisão"
                                } else {
                                    "${state.syncConflicts.size} conflitos aguardando revisão"
                                },
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontFeatureSettings = "tnum"
                                ),
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                            Text(
                                text = "Editado também no Moray Desktop · escolha sem perder dados",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.85f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        TextButton(onClick = onOpenConflictSheet) {
                            Text("Revisar", color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }

        // Bloco acolhedor de tarefas anteriores (barra lateral vertical 3dp — sem caixa saturada)
        if (state.overdueTasks.isNotEmpty()) {
            item(key = "overdue_banner") {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .width(3.dp)
                                .fillMaxHeight()
                                .background(MaterialTheme.colorScheme.tertiary)
                        )
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .padding(start = 14.dp, end = 8.dp, top = 12.dp, bottom = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${state.overdueTasks.size} de dias anteriores",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Sem pressa — reorganize no seu ritmo",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            TextButton(onClick = onRescheduleAllOverdue) {
                                Text("Mover p/ hoje", maxLines = 1, softWrap = false)
                            }
                        }
                    }
                }
            }

            itemsIndexed(
                items = state.overdueTasks,
                key = { _, t -> "overdue_${t.id}" }
            ) { index, task ->
                SegmentedTaskCard(
                    task = task,
                    index = index,
                    groupSize = state.overdueTasks.size,
                    project = task.projectId?.let { projectsMap[it] },
                    selected = task.id in state.selectedTaskIds,
                    today = state.today,
                    onToggleComplete = { onToggleComplete(task) },
                    onSnoozeTomorrow = { onSnoozeTomorrow(task) },
                    onClick = { onTaskClick(task) },
                    onLongClick = { onTaskLongClick(task) },
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .animateItem(placementSpec = MaterialTheme.motionScheme.defaultSpatialSpec())
                )
            }
        }

        // Conteúdo principal: Lista segmentada ou Linha do tempo
        if (state.todayActiveTasks.isEmpty() && state.overdueTasks.isEmpty()) {
            item(key = "today_empty") {
                val isCleanStart = state.tasks.isEmpty()
                ExpressiveEmptyState(
                    title = if (todayCompleted > 0) "Dia 100% concluído" else "Seu dia está leve",
                    subtitle = when {
                        todayCompleted > 0 ->
                            "Você finalizou tudo que planejou. Aproveite o descanso."
                        isCleanStart ->
                            "Comece do zero com leveza — capture tarefas digitando datas como \"hoje às 15h\" naturalmente."
                        else ->
                            "Nenhuma tarefa planejada para hoje. Aproveite a tranquilidade ou adicione algo novo."
                    },
                    polygon = if (todayCompleted > 0) MaterialShapes.Sunny else MaterialShapes.Clover4Leaf,
                    icon = if (todayCompleted > 0) Icons.Outlined.Check else Icons.Outlined.WbSunny,
                    actionLabel = when {
                        todayCompleted > 0 -> null
                        isCleanStart -> "Criar primeira tarefa"
                        else -> "Nova tarefa"
                    },
                    actionIcon = Icons.Outlined.Add,
                    onAction = if (todayCompleted > 0) null else onOpenQuickAdd
                )
            }
        } else if (state.todayViewMode == TodayViewMode.LIST) {
            if (state.todaySortOption == TaskSortOption.DEFAULT) {
                val grouped = TimeBucket.entries.mapNotNull { bucket ->
                    val list = state.todayActiveTasks.filter { it.timeBucket == bucket }
                    if (list.isEmpty()) null else bucket to list
                }
                grouped.forEach { (bucket, bucketTasks) ->
                    item(key = "bucket_header_${bucket.name}") {
                        SectionLabel(
                            title = bucket.labelPt,
                            count = bucketTasks.size
                        )
                    }
                    itemsIndexed(
                        items = bucketTasks,
                        key = { _, t -> "today_${t.id}" }
                    ) { index, task ->
                        SegmentedTaskCard(
                            task = task,
                            index = index,
                            groupSize = bucketTasks.size,
                            project = task.projectId?.let { projectsMap[it] },
                            selected = task.id in state.selectedTaskIds,
                            today = state.today,
                            onToggleComplete = { onToggleComplete(task) },
                            onSnoozeTomorrow = { onSnoozeTomorrow(task) },
                            onClick = { onTaskClick(task) },
                            onLongClick = { onTaskLongClick(task) },
                            isPendingSync = task.id in state.pendingSyncTaskIds,
                            modifier = Modifier
                                .padding(horizontal = 16.dp)
                                .animateItem(placementSpec = MaterialTheme.motionScheme.defaultSpatialSpec())
                        )
                    }
                }
            } else {
                item(key = "today_sorted_header") {
                    SectionLabel(
                        title = "Hoje · Por ${state.todaySortOption.labelPt.lowercase()}",
                        count = state.todayActiveTasks.size
                    )
                }
                itemsIndexed(
                    items = state.todayActiveTasks,
                    key = { _, t -> "today_${t.id}" }
                ) { index, task ->
                    SegmentedTaskCard(
                        task = task,
                        index = index,
                        groupSize = state.todayActiveTasks.size,
                        project = task.projectId?.let { projectsMap[it] },
                        selected = task.id in state.selectedTaskIds,
                        today = state.today,
                        onToggleComplete = { onToggleComplete(task) },
                        onSnoozeTomorrow = { onSnoozeTomorrow(task) },
                        onClick = { onTaskClick(task) },
                        onLongClick = { onTaskLongClick(task) },
                        modifier = Modifier
                            .padding(horizontal = 16.dp)
                            .animateItem(placementSpec = MaterialTheme.motionScheme.defaultSpatialSpec())
                    )
                }
            }
        } else {
            // Visão Linha do tempo / Time-Block Calmo (Figma Página 32: strip 7 dias + blocos tonais + linha de agora)
            item(key = "timeline_week_strip") {
                CalmWeekStrip(
                    today = state.today,
                    selectedDate = selectedDay,
                    onSelectDate = onSelectTimelineDate,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }

            if (selectedDay == state.today) {
                item(key = "timeline_now_indicator") {
                    NowTimelineIndicator(
                        now = LocalTime.now(),
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                    )
                }
            }

            if (timelineTasks.isEmpty()) {
                item(key = "timeline_free_slot") {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                            .clickable(onClick = onOpenQuickAdd)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Dia livre · nenhum bloco agendado",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "+ Bloquear",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            } else {
                itemsIndexed(
                    items = timelineTasks,
                    key = { _, t -> "timeline_${t.id}" }
                ) { _, task ->
                    TimelineTaskRow(
                        task = task,
                        project = task.projectId?.let { projectsMap[it] },
                        onClick = { onTaskClick(task) },
                        onStartFocus = { onStartFocus(task) },
                        modifier = Modifier
                            .padding(horizontal = 16.dp, vertical = 4.dp)
                            .animateItem(placementSpec = MaterialTheme.motionScheme.defaultSpatialSpec())
                    )
                }
                item(key = "timeline_add_block_slot") {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.72f),
                        border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 78.dp, end = 16.dp, top = 6.dp)
                            .clickable(onClick = onOpenQuickAdd)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Espaço livre",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "+ Bloquear",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }

        // Concluídas hoje (colapsável)
        if (state.todayCompletedTasks.isNotEmpty()) {
            item(key = "completed_toggle") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = { onToggleShowCompleted(!state.preferences.showCompletedToday) }
                    ) {
                        Icon(
                            imageVector = if (state.preferences.showCompletedToday) {
                                Icons.Outlined.ExpandLess
                            } else {
                                Icons.Outlined.ExpandMore
                            },
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("Concluídas hoje (${state.todayCompletedTasks.size})")
                    }
                }
            }

            if (state.preferences.showCompletedToday) {
                itemsIndexed(
                    items = state.todayCompletedTasks,
                    key = { _, t -> "done_${t.id}" }
                ) { index, task ->
                    SegmentedTaskCard(
                        task = task,
                        index = index,
                        groupSize = state.todayCompletedTasks.size,
                        project = task.projectId?.let { projectsMap[it] },
                        selected = task.id in state.selectedTaskIds,
                        today = state.today,
                        onToggleComplete = { onToggleComplete(task) },
                        onSnoozeTomorrow = { onSnoozeTomorrow(task) },
                        onClick = { onTaskClick(task) },
                        onLongClick = { onTaskLongClick(task) },
                        modifier = Modifier
                            .padding(horizontal = 16.dp)
                            .animateItem(placementSpec = MaterialTheme.motionScheme.defaultSpatialSpec())
                    )
                }
            }
        }
    }
}

/**
 * Seletor de ordenação compacto via DropdownMenu (substitui faixa de chips repetitivos).
 */
@Composable
internal fun QuickSortMenuButton(
    selected: TaskSortOption,
    onSelect: (TaskSortOption) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    val isActive = selected != TaskSortOption.DEFAULT

    Box(modifier = modifier) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = if (isActive) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.75f)
            } else {
                MaterialTheme.colorScheme.surfaceContainer
            },
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .height(48.dp)
                .clip(RoundedCornerShape(16.dp))
                .clickable { expanded = true }
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.Sort,
                    contentDescription = "Ordenar tarefas",
                    tint = if (isActive) {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    modifier = Modifier.size(18.dp)
                )
                if (isActive) {
                    Text(
                        text = selected.labelPt,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            TaskSortOption.entries.forEach { option ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = option.labelPt,
                            fontWeight = if (option == selected) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (option == selected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            }
                        )
                    },
                    trailingIcon = if (option == selected) {
                        {
                            Icon(
                                imageVector = Icons.Outlined.Check,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    } else {
                        null
                    },
                    onClick = {
                        expanded = false
                        onSelect(option)
                    }
                )
            }
        }
    }
}

@Composable
internal fun SectionLabel(
    title: String,
    count: Int,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 22.dp, end = 22.dp, top = 18.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = "$count",
            style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun CalmWeekStrip(
    today: LocalDate,
    selectedDate: LocalDate,
    onSelectDate: (LocalDate) -> Unit,
    modifier: Modifier = Modifier
) {
    val ptBr = remember { Locale("pt", "BR") }
    val days = remember(today) { (0L..6L).map { today.plusDays(it) } }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        days.forEach { day ->
            val isSelected = day == selectedDate
            val dow = day.dayOfWeek.getDisplayName(TextStyle.SHORT, ptBr)
                .replace(".", "")
                .replaceFirstChar { it.uppercase(ptBr) }
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                modifier = Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .clickable { onSelectDate(day) }
            ) {
                Column(
                    modifier = Modifier.padding(vertical = 8.dp, horizontal = 2.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = dow,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        maxLines = 1
                    )
                    Text(
                        text = "%02d".format(day.dayOfMonth),
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = MorayDisplayFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontFeatureSettings = "tnum"
                        ),
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.onPrimary
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun NowTimelineIndicator(
    now: LocalTime,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "%02d:%02d".format(now.hour, now.minute),
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.SemiBold,
                fontFeatureSettings = "tnum"
            ),
            color = MaterialTheme.colorScheme.error,
            modifier = Modifier.width(54.dp)
        )
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.error)
        )
        Spacer(Modifier.width(4.dp))
        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.5.dp)
                .background(MaterialTheme.colorScheme.error.copy(alpha = 0.72f))
        )
    }
}

@Composable
private fun TimelineTaskRow(
    task: Task,
    project: Project?,
    onClick: () -> Unit,
    onStartFocus: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = when {
        task.priority == Priority.HIGH -> priorityAccentColor(task.priority)
        project != null -> projectAccentColor(project.colorIndex)
        else -> MaterialTheme.colorScheme.primary
    }
    val timeLabel = task.scheduledTime?.let { formatTimePt(it) } ?: when (task.timeBucket) {
        TimeBucket.MORNING -> "Manhã"
        TimeBucket.AFTERNOON -> "Tarde"
        TimeBucket.EVENING -> "Noite"
        TimeBucket.ANYTIME -> "Livre"
    }
    val rangeLabel = if (task.scheduledTime != null && task.durationMinutes != null) {
        val end = task.scheduledTime.plusMinutes(task.durationMinutes.toLong())
        "${formatTimePt(task.scheduledTime)} – ${formatTimePt(end)}"
    } else {
        task.durationMinutes?.let { formatDurationPt(it) } ?: ""
    }
    val blockHeight = when {
        (task.durationMinutes ?: 0) >= 60 -> 82.dp
        (task.durationMinutes ?: 0) >= 30 -> 70.dp
        else -> 62.dp
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min),
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = timeLabel,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.Medium,
                fontFeatureSettings = "tnum"
            ),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .width(54.dp)
                .padding(top = 12.dp)
        )

        Spacer(Modifier.width(8.dp))

        // Bloco tonal calmo com barra vertical esquerda de 3dp (Figma Página 32)
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = accent.copy(alpha = 0.11f),
            border = BorderStroke(0.75.dp, accent.copy(alpha = 0.24f)),
            modifier = Modifier
                .weight(1f)
                .heightIn(min = blockHeight)
                .clickable(onClick = onClick)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
                    .padding(start = 10.dp, end = 4.dp, top = 10.dp, bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .width(3.dp)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(2.dp))
                        .background(accent)
                )
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = task.title,
                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = buildList {
                            if (rangeLabel.isNotEmpty()) add(rangeLabel)
                            add(project?.name ?: "Pessoal")
                            if (task.priority == Priority.HIGH) add("Alta")
                        }.joinToString(" · "),
                        style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(onClick = onStartFocus) {
                    Icon(
                        imageVector = Icons.Outlined.PlayArrow,
                        contentDescription = "Iniciar foco",
                        tint = accent
                    )
                }
            }
        }
    }
}
