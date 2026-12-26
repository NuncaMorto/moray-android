package com.moray.todo.ui.screens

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
import androidx.compose.material.icons.automirrored.outlined.EventNote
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.moray.todo.core.designsystem.DailyProgressWavyHeader
import com.moray.todo.core.designsystem.ExpressiveEmptyState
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
import com.moray.todo.domain.query.TaskSortOption
import com.moray.todo.ui.MorayUiState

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
    listState: LazyListState = rememberLazyListState(),
    modifier: Modifier = Modifier
) {
    val projectsMap = state.projectById
    val todayTotal = state.todayActiveTasks.size + state.todayCompletedTasks.size
    val todayCompleted = state.todayCompletedTasks.size

    LazyColumn(
        state = listState,
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surfaceContainerLow),
        contentPadding = PaddingValues(top = 12.dp, bottom = 124.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        // Header editorial direto sobre o canvas (leitura executiva em 5 segundos)
        item(key = "today_header") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp, bottom = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Hoje",
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = formatHeaderDatePt(state.today),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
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

                Spacer(Modifier.height(10.dp))

                DailyProgressWavyHeader(
                    completedCount = todayCompleted,
                    totalCount = todayTotal
                )

                if (state.reviewQueue.isNotEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    MorayHairline()
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .clickable(onClick = onOpenDailyReview)
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.EventNote,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Planejar meu dia",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Medium
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "${state.reviewQueue.size}",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFeatureSettings = "tnum"
                                ),
                                color = MaterialTheme.colorScheme.primary
                            )
                            Icon(
                                imageVector = Icons.Outlined.ChevronRight,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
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

                Spacer(Modifier.height(10.dp))
                MorayHairline()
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
            // Visão Linha do tempo
            item(key = "timeline_header") {
                SectionLabel(
                    title = "Linha do tempo do dia",
                    count = state.todayActiveTasks.size
                )
            }
            itemsIndexed(
                items = state.todayActiveTasks,
                key = { _, t -> "timeline_${t.id}" }
            ) { index, task ->
                TimelineTaskRow(
                    task = task,
                    project = task.projectId?.let { projectsMap[it] },
                    isLast = index == state.todayActiveTasks.lastIndex,
                    onClick = { onTaskClick(task) },
                    onStartFocus = { onStartFocus(task) },
                    modifier = Modifier
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                        .animateItem(placementSpec = MaterialTheme.motionScheme.defaultSpatialSpec())
                )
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
private fun TimelineTaskRow(
    task: Task,
    project: Project?,
    isLast: Boolean,
    onClick: () -> Unit,
    onStartFocus: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = when {
        task.priority == Priority.HIGH || task.priority == Priority.MEDIUM -> priorityAccentColor(task.priority)
        project != null -> projectAccentColor(project.colorIndex)
        else -> MaterialTheme.colorScheme.primary
    }
    val timeLabel = task.scheduledTime?.let { formatTimePt(it) } ?: when (task.timeBucket) {
        TimeBucket.MORNING -> "Manhã"
        TimeBucket.AFTERNOON -> "Tarde"
        TimeBucket.EVENING -> "Noite"
        TimeBucket.ANYTIME -> "Livre"
    }
    val blockHeight = when {
        (task.durationMinutes ?: 0) >= 60 -> 86.dp
        (task.durationMinutes ?: 0) >= 30 -> 72.dp
        else -> 62.dp
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min),
        verticalAlignment = Alignment.Top
    ) {
        Column(
            modifier = Modifier
                .width(60.dp)
                .padding(top = 12.dp),
            horizontalAlignment = Alignment.End
        ) {
            Text(
                text = timeLabel,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontFeatureSettings = "tnum"
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (task.durationMinutes != null) {
                Text(
                    text = formatDurationPt(task.durationMinutes),
                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(Modifier.width(12.dp))

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxHeight()
                .padding(top = 15.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(if (task.priority == Priority.HIGH) 10.dp else 8.dp)
                    .clip(CircleShape)
                    .background(accent)
            )
            if (!isLast) {
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .weight(1f)
                        .background(MaterialTheme.colorScheme.outlineVariant)
                )
            }
        }

        Spacer(Modifier.width(12.dp))

        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
            modifier = Modifier
                .weight(1f)
                .padding(bottom = 8.dp)
                .heightIn(min = blockHeight)
                .clickable(onClick = onClick)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 14.dp, end = 6.dp, top = 12.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = task.title,
                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = buildString {
                            append(project?.name ?: "Sem projeto")
                            if (task.durationMinutes != null) {
                                append("  ·  ")
                                append(formatDurationPt(task.durationMinutes))
                            }
                            if (task.priority != Priority.NONE) {
                                append("  ·  ")
                                append(task.priority.labelPt)
                            }
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(onClick = onStartFocus) {
                    Icon(
                        imageVector = Icons.Outlined.PlayArrow,
                        contentDescription = "Iniciar foco",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
