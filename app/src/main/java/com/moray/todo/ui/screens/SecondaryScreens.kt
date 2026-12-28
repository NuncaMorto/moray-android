package com.moray.todo.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.FilterList
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.FolderOff
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material.icons.outlined.Repeat
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.Today
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.moray.todo.core.designsystem.ExpressiveEmptyState
import com.moray.todo.core.designsystem.ExpressiveTaskCheckbox
import com.moray.todo.core.designsystem.MorayDisplayFontFamily
import com.moray.todo.core.designsystem.MorayHairline
import com.moray.todo.core.designsystem.MoraySegmentedButtonGroup
import com.moray.todo.core.designsystem.ProjectShapeBadge
import com.moray.todo.core.designsystem.SegmentedTaskCard
import com.moray.todo.core.designsystem.formatShortDatePt
import com.moray.todo.core.designsystem.projectAccentColor
import com.moray.todo.core.designsystem.toMaterialPolygon
import com.moray.todo.domain.model.Project
import com.moray.todo.domain.model.ProjectViewMode
import com.moray.todo.domain.model.ProjectWithStats
import com.moray.todo.domain.model.Task
import com.moray.todo.domain.model.toPtShortName
import com.moray.todo.domain.query.SmartList
import com.moray.todo.domain.query.SmartListEngine
import com.moray.todo.domain.query.SmartListIcon
import com.moray.todo.domain.query.TaskQueryEngine
import com.moray.todo.domain.query.TaskSortOption
import com.moray.todo.ui.MorayUiState
import java.time.LocalDate

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun InboxScreen(
    state: MorayUiState,
    onOpenQuickAdd: () -> Unit,
    onToggleComplete: (Task) -> Unit,
    onRescheduleTo: (Task, LocalDate) -> Unit,
    onTaskClick: (Task) -> Unit,
    onTaskLongClick: (Task) -> Unit,
    @Suppress("UNUSED_PARAMETER")
    onStartFocus: (Task) -> Unit,
    listState: LazyListState = rememberLazyListState(),
    modifier: Modifier = Modifier
) {
    LazyColumn(
        state = listState,
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surfaceContainerLow),
        contentPadding = PaddingValues(top = 12.dp, bottom = 124.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        item(key = "inbox_header") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                Column(modifier = Modifier.padding(top = 8.dp, bottom = 14.dp)) {
                    Text(
                        text = "Inbox",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = if (state.inboxTasks.isEmpty()) {
                            "Despeje ideias rápido e organize quando tiver calma"
                        } else {
                            "Toque no calendário para trazer para hoje ou deslize para amanhã"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                MorayHairline()
                Spacer(Modifier.height(12.dp))
            }
        }

        if (state.inboxTasks.isEmpty()) {
            item(key = "inbox_empty") {
                val isCleanStart = state.tasks.isEmpty()
                ExpressiveEmptyState(
                    title = if (isCleanStart) "Sua Inbox está pronta" else "Inbox zerada",
                    subtitle = if (isCleanStart) {
                        "Capture ideias soltas e lembretes rápidos para organizar depois no seu ritmo."
                    } else {
                        "Tudo foi organizado em projetos ou agendado no seu calendário."
                    },
                    polygon = MaterialShapes.Flower,
                    icon = Icons.Outlined.Inbox,
                    actionLabel = if (isCleanStart) "Criar primeira tarefa" else "Nova tarefa",
                    actionIcon = Icons.Outlined.Add,
                    onAction = onOpenQuickAdd
                )
            }
        } else {
            itemsIndexed(
                items = state.inboxTasks,
                key = { _, t -> "inbox_${t.id}" }
            ) { index, task ->
                SegmentedTaskCard(
                    task = task,
                    index = index,
                    groupSize = state.inboxTasks.size,
                    project = null,
                    selected = task.id in state.selectedTaskIds,
                    today = state.today,
                    onToggleComplete = { onToggleComplete(task) },
                    onSnoozeTomorrow = { onRescheduleTo(task, state.today.plusDays(1)) },
                    onClick = { onTaskClick(task) },
                    onLongClick = { onTaskLongClick(task) },
                    trailingAction = if (!state.isSelectionMode) {
                        {
                            IconButton(
                                onClick = { onRescheduleTo(task, state.today) },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Today,
                                    contentDescription = "Mover para hoje",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    } else {
                        null
                    },
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .animateItem(placementSpec = MaterialTheme.motionScheme.defaultSpatialSpec())
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun UpcomingScreen(
    state: MorayUiState,
    onOpenQuickAdd: () -> Unit,
    onToggleComplete: (Task) -> Unit,
    onSnoozeTomorrow: (Task) -> Unit,
    onTaskClick: (Task) -> Unit,
    onTaskLongClick: (Task) -> Unit,
    @Suppress("UNUSED_PARAMETER")
    onStartFocus: (Task) -> Unit,
    listState: LazyListState = rememberLazyListState(),
    modifier: Modifier = Modifier
) {
    val projectsMap = state.projectById
    val next7Days = remember(state.today) { (0L..6L).map { state.today.plusDays(it) } }
    var filterDate by remember { mutableStateOf<LocalDate?>(null) }

    val activeScheduled = remember(state.tasks, state.today) {
        state.tasks
            .filter { !it.isCompleted && it.scheduledDate != null && !it.scheduledDate.isBefore(state.today) }
            .sortedWith(compareBy({ it.scheduledDate }, { it.timeBucket.sortOrder }, { -it.priority.level }))
    }

    val filteredTasks = remember(activeScheduled, filterDate) {
        if (filterDate == null) activeScheduled else activeScheduled.filter { it.scheduledDate == filterDate }
    }

    LazyColumn(
        state = listState,
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surfaceContainerLow),
        contentPadding = PaddingValues(top = 12.dp, bottom = 124.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        item(key = "upcoming_header") {
            Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
                Text(
                    text = "Em breve",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "Visão calma dos próximos dias e prazos futuros",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Faixa horizontal dos próximos 7 dias
        item(key = "upcoming_strip") {
            Column(modifier = Modifier.fillMaxWidth()) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item(key = "day_all") {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            DayPill(
                                topLabel = "Todos",
                                dayNumber = "${activeScheduled.size}",
                                selected = filterDate == null,
                                hasTasks = activeScheduled.isNotEmpty(),
                                onClick = { filterDate = null }
                            )
                            Box(
                                modifier = Modifier
                                    .width(0.75.dp)
                                    .height(36.dp)
                                    .background(MaterialTheme.colorScheme.outlineVariant)
                            )
                        }
                    }
                    items(next7Days, key = { it.toString() }) { date ->
                        val count = activeScheduled.count { it.scheduledDate == date }
                        DayPill(
                            topLabel = date.dayOfWeek.toPtShortName().take(3).replaceFirstChar { it.uppercase() },
                            dayNumber = "${date.dayOfMonth}",
                            selected = filterDate == date,
                            hasTasks = count > 0,
                            onClick = { filterDate = if (filterDate == date) null else date }
                        )
                    }
                }
                MorayHairline(modifier = Modifier.padding(horizontal = 20.dp))
            }
        }

        if (filteredTasks.isEmpty()) {
            item(key = "upcoming_empty") {
                val isCleanStart = state.tasks.isEmpty()
                ExpressiveEmptyState(
                    title = "Horizonte livre",
                    subtitle = if (filterDate != null) {
                        "Nenhuma tarefa agendada para este dia."
                    } else {
                        "Agende compromissos e prazos futuros para acompanhar sua semana com calma."
                    },
                    polygon = MaterialShapes.Arch,
                    icon = Icons.Outlined.CalendarMonth,
                    actionLabel = if (isCleanStart) "Criar primeira tarefa" else "Agendar tarefa",
                    actionIcon = Icons.Outlined.Add,
                    onAction = onOpenQuickAdd
                )
            }
        } else {
            val byDate = filteredTasks.groupBy { it.scheduledDate!! }
            byDate.forEach { (date, dayTasks) ->
                item(key = "date_hdr_$date") {
                    SectionLabel(
                        title = "${formatShortDatePt(date, state.today)} · ${date.dayOfWeek.toPtShortName()}",
                        count = dayTasks.size
                    )
                }
                itemsIndexed(
                    items = dayTasks,
                    key = { _, t -> "up_${t.id}" }
                ) { index, task ->
                    SegmentedTaskCard(
                        task = task,
                        index = index,
                        groupSize = dayTasks.size,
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

@Composable
private fun DayPill(
    topLabel: String,
    dayNumber: String,
    selected: Boolean,
    hasTasks: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (selected) {
            MaterialTheme.colorScheme.onSurface
        } else {
            MaterialTheme.colorScheme.surfaceContainerLowest
        },
        border = if (!selected) {
            BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
        } else {
            null
        },
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .width(58.dp)
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = topLabel,
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
                softWrap = false,
                color = if (selected) {
                    MaterialTheme.colorScheme.surface.copy(alpha = 0.78f)
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = dayNumber,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = MorayDisplayFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontFeatureSettings = "tnum"
                ),
                maxLines = 1,
                softWrap = false,
                color = if (selected) {
                    MaterialTheme.colorScheme.surface
                } else {
                    MaterialTheme.colorScheme.onSurface
                }
            )
            Spacer(Modifier.height(4.dp))
            Box(
                modifier = Modifier
                    .size(5.dp)
                    .clip(CircleShape)
                    .background(
                        when {
                            !hasTasks -> Color.Transparent
                            selected -> MaterialTheme.colorScheme.primary
                            else -> MaterialTheme.colorScheme.primary.copy(alpha = 0.75f)
                        }
                    )
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ProjectsScreen(
    state: MorayUiState,
    onOpenProject: (String?) -> Unit,
    onOpenSmartList: (String?) -> Unit,
    onRenameSmartList: (String, String) -> Unit,
    onDeleteSmartList: (String) -> Unit,
    onOpenSearch: () -> Unit,
    onCreateProject: () -> Unit,
    onEditProject: (Project) -> Unit,
    onSetProjectViewMode: (Project, ProjectViewMode) -> Unit,
    onSetProjectSortOption: (TaskSortOption) -> Unit,
    onMoveTaskToSection: (Task, String?, Boolean) -> Unit,
    onQuickAddInProject: (String) -> Unit,
    onToggleComplete: (Task) -> Unit,
    onSnoozeTomorrow: (Task) -> Unit,
    onTaskClick: (Task) -> Unit,
    onTaskLongClick: (Task) -> Unit,
    onStartFocus: (Task) -> Unit,
    listState: LazyListState = rememberLazyListState(),
    modifier: Modifier = Modifier
) {
    val selectedSmartList = state.selectedSmartList
    if (selectedSmartList != null) {
        SmartListDetailView(
            smartList = selectedSmartList,
            allTasks = state.tasks,
            projectsById = state.projectById,
            sortOption = state.projectSortOption,
            selectedTaskIds = state.selectedTaskIds,
            today = state.today,
            onBack = { onOpenSmartList(null) },
            onSetSortOption = onSetProjectSortOption,
            onRename = { newName -> onRenameSmartList(selectedSmartList.id, newName) },
            onDelete = { onDeleteSmartList(selectedSmartList.id) },
            onToggleComplete = onToggleComplete,
            onSnoozeTomorrow = onSnoozeTomorrow,
            onTaskClick = onTaskClick,
            onTaskLongClick = onTaskLongClick,
            onStartFocus = onStartFocus,
            modifier = modifier
        )
        return
    }

    val selectedProject = state.selectedProjectId?.let { id ->
        state.projects.firstOrNull { it.id == id }
    }

    if (selectedProject != null) {
        ProjectDetailView(
            project = selectedProject,
            tasks = state.tasks.filter { it.projectId == selectedProject.id },
            sortOption = state.projectSortOption,
            selectedTaskIds = state.selectedTaskIds,
            today = state.today,
            onBack = { onOpenProject(null) },
            onEditProject = { onEditProject(selectedProject) },
            onSetViewMode = { onSetProjectViewMode(selectedProject, it) },
            onSetSortOption = onSetProjectSortOption,
            onMoveTaskToSection = onMoveTaskToSection,
            onAddTask = { onQuickAddInProject(selectedProject.id) },
            onToggleComplete = onToggleComplete,
            onSnoozeTomorrow = onSnoozeTomorrow,
            onTaskClick = onTaskClick,
            onTaskLongClick = onTaskLongClick,
            onStartFocus = onStartFocus,
            modifier = modifier
        )
        return
    }

    var smartListsExpanded by remember { mutableStateOf(false) }
    var renamingSmartList by remember { mutableStateOf<SmartList?>(null) }
    var deletingSmartList by remember { mutableStateOf<SmartList?>(null) }

    val pairedProjects = remember(state.projectsWithStats) {
        state.projectsWithStats.chunked(2)
    }

    LazyColumn(
        state = listState,
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surfaceContainerLow),
        contentPadding = PaddingValues(top = 12.dp, bottom = 124.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item(key = "projects_header") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp, bottom = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Projetos",
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Filtros e áreas",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    FilledTonalButton(onClick = onCreateProject) {
                        Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Novo", maxLines = 1, softWrap = false)
                    }
                }
                MorayHairline()
            }
        }

        // Filtros Inteligentes direto no canvas (sem card dentro de card)
        item(key = "smart_lists_section") {
            SmartListsEditorialSection(
                builtInLists = SmartListEngine.builtInLists,
                customLists = state.customSmartLists,
                countsById = state.smartListCounts,
                expanded = smartListsExpanded,
                onToggleExpanded = { smartListsExpanded = !smartListsExpanded },
                onOpenSmartList = { onOpenSmartList(it.id) },
                onRequestRename = { renamingSmartList = it },
                onRequestDelete = { deletingSmartList = it },
                onOpenSearch = onOpenSearch,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        if (state.projectsWithStats.isEmpty()) {
            item(key = "projects_empty") {
                ExpressiveEmptyState(
                    title = "Nenhum projeto ainda",
                    subtitle = "Agrupe tarefas por área da vida, trabalho ou objetivo com formas e cores sutis.",
                    polygon = MaterialShapes.Gem,
                    icon = Icons.Outlined.Add,
                    actionLabel = "Criar primeiro projeto",
                    actionIcon = Icons.Outlined.Add,
                    onAction = onCreateProject
                )
            }
        } else {
            item(key = "projects_list_label") {
                Column {
                    MorayHairline(modifier = Modifier.padding(horizontal = 20.dp))
                    SectionLabel(
                        title = "Seus projetos",
                        count = state.projectsWithStats.size
                    )
                }
            }
            itemsIndexed(
                items = pairedProjects,
                key = { _, pair -> pair.joinToString("_") { it.project.id } }
            ) { _, rowPair ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    rowPair.forEach { stats ->
                        ProjectExpressiveCard(
                            stats = stats,
                            onClick = { onOpenProject(stats.project.id) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (rowPair.size == 1) {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }

    renamingSmartList?.let { target ->
        RenameSmartListDialog(
            smartList = target,
            onConfirm = { newName ->
                onRenameSmartList(target.id, newName)
                renamingSmartList = null
            },
            onDismiss = { renamingSmartList = null }
        )
    }

    deletingSmartList?.let { target ->
        DeleteSmartListDialog(
            smartList = target,
            onConfirm = {
                onDeleteSmartList(target.id)
                deletingSmartList = null
            },
            onDismiss = { deletingSmartList = null }
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ProjectExpressiveCard(
    stats: ProjectWithStats,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = projectAccentColor(stats.project.colorIndex)
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                ProjectShapeBadge(
                    shapeToken = stats.project.shapeToken,
                    accentColor = accent,
                    size = 38.dp,
                    labelInitial = stats.project.name
                )
                Text(
                    text = "${stats.activeCount}",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontFeatureSettings = "tnum"
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Spacer(Modifier.height(14.dp))
            Text(
                text = stats.project.name,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = stats.project.areaName ?: "${stats.completedCount}/${stats.totalCount} concluídas",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(12.dp))
            LinearWavyProgressIndicator(
                progress = { stats.progress },
                color = accent,
                trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                amplitude = { 0f },
                stopSize = 0.dp,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ProjectDetailView(
    project: Project,
    tasks: List<Task>,
    sortOption: TaskSortOption,
    selectedTaskIds: Set<String>,
    today: LocalDate,
    onBack: () -> Unit,
    onEditProject: () -> Unit,
    onSetViewMode: (ProjectViewMode) -> Unit,
    onSetSortOption: (TaskSortOption) -> Unit,
    onMoveTaskToSection: (Task, String?, Boolean) -> Unit,
    onAddTask: () -> Unit,
    onToggleComplete: (Task) -> Unit,
    onSnoozeTomorrow: (Task) -> Unit,
    onTaskClick: (Task) -> Unit,
    onTaskLongClick: (Task) -> Unit,
    @Suppress("UNUSED_PARAMETER")
    onStartFocus: (Task) -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = projectAccentColor(project.colorIndex)
    val activeTasks = tasks.filter { !it.isCompleted }
    val doneTasks = tasks.filter { it.isCompleted }
    val progress = if (tasks.isEmpty()) 0f else doneTasks.size.toFloat() / tasks.size
    var movingTask by remember { mutableStateOf<Task?>(null) }

    val existingSectionNames = remember(tasks) {
        tasks.mapNotNull { it.sectionName?.trim()?.ifBlank { null } }.distinct()
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surfaceContainerLow),
        contentPadding = PaddingValues(top = 8.dp, bottom = 124.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        item(key = "proj_detail_header") {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Voltar")
                    }
                    ProjectShapeBadge(
                        shapeToken = project.shapeToken,
                        accentColor = accent,
                        size = 36.dp,
                        labelInitial = project.name
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = project.name,
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (!project.areaName.isNullOrBlank()) {
                            Text(
                                text = project.areaName,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    IconButton(onClick = onEditProject) {
                        Icon(
                            Icons.Outlined.Edit,
                            contentDescription = "Editar projeto",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Column(modifier = Modifier.padding(horizontal = 4.dp, vertical = 12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Text(
                            text = "${doneTasks.size} de ${tasks.size} concluídas",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${(progress * 100).toInt()}%",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = MorayDisplayFontFamily,
                                fontFeatureSettings = "tnum"
                            ),
                            color = accent
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    LinearWavyProgressIndicator(
                        progress = { progress },
                        color = accent,
                        trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        amplitude = { if (activeTasks.isNotEmpty()) 0.65f else 0f },
                        stopSize = 0.dp,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MoraySegmentedButtonGroup(
                            options = ProjectViewMode.entries,
                            selected = project.viewMode,
                            labelFor = { it.labelPt },
                            onSelect = onSetViewMode,
                            modifier = Modifier.weight(1f)
                        )
                        if (project.viewMode == ProjectViewMode.LIST && activeTasks.size > 1) {
                            QuickSortMenuButton(
                                selected = sortOption,
                                onSelect = onSetSortOption
                            )
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    MorayHairline()
                }
            }
        }

        if (tasks.isEmpty()) {
            item(key = "proj_empty") {
                ExpressiveEmptyState(
                    title = "Projeto pronto para começar",
                    subtitle = "Adicione tarefas e organize por seções ou colunas.",
                    polygon = project.shapeToken.toMaterialPolygon(),
                    icon = Icons.Outlined.Add,
                    actionLabel = "Adicionar tarefa neste projeto",
                    actionIcon = Icons.Outlined.Add,
                    onAction = onAddTask
                )
            }
        } else if (project.viewMode == ProjectViewMode.LIST) {
            val sections = activeTasks.groupBy { it.sectionName?.ifBlank { null } ?: "Geral" }
            sections.forEach { (sectionTitle, rawSectionTasks) ->
                val sectionTasks = TaskQueryEngine.sortTasks(rawSectionTasks, sortOption)
                item(key = "sec_$sectionTitle") {
                    SectionLabel(title = sectionTitle, count = sectionTasks.size)
                }
                itemsIndexed(
                    items = sectionTasks,
                    key = { _, t -> "p_task_${t.id}" }
                ) { index, task ->
                    SegmentedTaskCard(
                        task = task,
                        index = index,
                        groupSize = sectionTasks.size,
                        project = null,
                        selected = task.id in selectedTaskIds,
                        today = today,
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
            if (doneTasks.isNotEmpty()) {
                item(key = "proj_done_hdr") {
                    SectionLabel(title = "Concluídas", count = doneTasks.size)
                }
                itemsIndexed(
                    items = doneTasks,
                    key = { _, t -> "p_done_${t.id}" }
                ) { index, task ->
                    SegmentedTaskCard(
                        task = task,
                        index = index,
                        groupSize = doneTasks.size,
                        project = null,
                        selected = task.id in selectedTaskIds,
                        today = today,
                        onToggleComplete = { onToggleComplete(task) },
                        onSnoozeTomorrow = { onSnoozeTomorrow(task) },
                        onClick = { onTaskClick(task) },
                        onLongClick = { onTaskLongClick(task) },
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }
        } else {
            // Visão Colunas (Kanban leve horizontal por seção + Concluídas com chaves prefixadas únicas)
            item(key = "proj_kanban") {
                data class KanbanColumn(
                    val keyId: String,
                    val title: String,
                    val tasks: List<Task>
                )

                val activeSections = activeTasks.groupBy { it.sectionName?.trim()?.ifBlank { null } ?: "A fazer" }
                val columns = buildList {
                    activeSections.forEach { (name, list) ->
                        add(KanbanColumn(keyId = "col_sec_$name", title = name, tasks = list))
                    }
                    add(KanbanColumn(keyId = "col_done", title = "Concluídas", tasks = doneTasks))
                }
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(columns, key = { it.keyId }) { col ->
                        val colTitle = col.title
                        val colTasks = col.tasks
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            modifier = Modifier.width(272.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 4.dp, vertical = 2.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = colTitle,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "${colTasks.size}",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontFeatureSettings = "tnum"
                                        ),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                MorayHairline()
                                if (colTasks.isEmpty()) {
                                    Text(
                                        text = "Nenhuma tarefa aqui",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(8.dp)
                                    )
                                } else {
                                    colTasks.forEach { task ->
                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = MaterialTheme.colorScheme.surfaceContainerLowest,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable { onTaskClick(task) }
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(start = 4.dp, end = 2.dp, top = 4.dp, bottom = 4.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                ExpressiveTaskCheckbox(
                                                    checked = task.isCompleted,
                                                    priority = task.priority,
                                                    onCheckedChange = { onToggleComplete(task) }
                                                )
                                                Column(
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .padding(end = 2.dp)
                                                ) {
                                                    Text(
                                                        text = task.title,
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        maxLines = 2,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    val metaSummary = buildList {
                                                        task.deadlineDate?.let { add("Prazo ${formatShortDatePt(it, today)}") }
                                                        if (task.tags.isNotEmpty()) add("@${task.tags.first()}")
                                                    }.joinToString(" · ")
                                                    if (metaSummary.isNotEmpty()) {
                                                        Text(
                                                            text = metaSummary,
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                    }
                                                }
                                                IconButton(
                                                    onClick = { movingTask = task }
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Outlined.SwapHoriz,
                                                        contentDescription = "Mover de coluna",
                                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    movingTask?.let { targetTask ->
        KanbanMoveTaskDialog(
            task = targetTask,
            existingSections = existingSectionNames,
            onMoveToSection = { sectionName, markCompleted ->
                onMoveTaskToSection(targetTask, sectionName, markCompleted)
                movingTask = null
            },
            onDismiss = { movingTask = null }
        )
    }
}

@Composable
private fun KanbanMoveTaskDialog(
    task: Task,
    existingSections: List<String>,
    onMoveToSection: (sectionName: String?, markCompleted: Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    var newSectionInput by remember { mutableStateOf("") }
    val currentSection = task.sectionName?.trim()?.ifBlank { null }
    val cleanSections = remember(existingSections) {
        existingSections.filter {
            !it.equals("A fazer", ignoreCase = true) && !it.equals("Concluídas", ignoreCase = true)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Mover tarefa de coluna") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                KanbanColumnOptionRow(
                    label = "A fazer",
                    selected = !task.isCompleted && (currentSection == null || currentSection.equals("A fazer", ignoreCase = true)),
                    onClick = { onMoveToSection(null, false) }
                )

                cleanSections.forEach { section ->
                    KanbanColumnOptionRow(
                        label = section,
                        selected = !task.isCompleted && currentSection == section,
                        onClick = { onMoveToSection(section, false) }
                    )
                }

                KanbanColumnOptionRow(
                    label = "Concluídas",
                    selected = task.isCompleted,
                    onClick = { onMoveToSection(currentSection, true) }
                )

                MorayHairline(modifier = Modifier.padding(vertical = 4.dp))

                Text(
                    text = "Ou criar nova seção",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = newSectionInput,
                        onValueChange = { newSectionInput = it },
                        placeholder = { Text("Ex.: Revisão") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    )
                    val trimmedNew = newSectionInput.trim()
                    val isReserved = trimmedNew.equals("Concluídas", ignoreCase = true) ||
                        trimmedNew.equals("A fazer", ignoreCase = true)
                    Button(
                        enabled = trimmedNew.isNotBlank() && !isReserved,
                        onClick = { onMoveToSection(trimmedNew, false) }
                    ) {
                        Text("Mover")
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Fechar")
            }
        }
    )
}

@Composable
private fun KanbanColumnOptionRow(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (selected) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
        } else {
            MaterialTheme.colorScheme.surfaceContainerLowest
        },
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                ),
                color = if (selected) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurface
                }
            )
            if (selected) {
                Icon(
                    imageVector = Icons.Outlined.Check,
                    contentDescription = "Coluna atual",
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun smartListIconVector(icon: SmartListIcon): ImageVector = when (icon) {
    SmartListIcon.PRIORITY -> Icons.Outlined.Flag
    SmartListIcon.DEADLINE -> Icons.Outlined.Event
    SmartListIcon.RECURRING -> Icons.Outlined.Repeat
    SmartListIcon.NO_PROJECT -> Icons.Outlined.FolderOff
    SmartListIcon.FILTER -> Icons.Outlined.FilterList
}

@Composable
private fun smartListAccentColor(icon: SmartListIcon): Color = when (icon) {
    SmartListIcon.PRIORITY -> MaterialTheme.colorScheme.error
    SmartListIcon.DEADLINE -> MaterialTheme.colorScheme.tertiary
    SmartListIcon.RECURRING -> MaterialTheme.colorScheme.secondary
    SmartListIcon.NO_PROJECT -> MaterialTheme.colorScheme.primary
    SmartListIcon.FILTER -> MaterialTheme.colorScheme.primary
}

/**
 * Seção de Filtros Inteligentes direto sobre o canvas (fim do aninhamento card-dentro-de-card).
 */
@Composable
private fun SmartListsEditorialSection(
    builtInLists: List<SmartList>,
    customLists: List<SmartList>,
    countsById: Map<String, Int>,
    expanded: Boolean,
    onToggleExpanded: () -> Unit,
    onOpenSmartList: (SmartList) -> Unit,
    onRequestRename: (SmartList) -> Unit,
    onRequestDelete: (SmartList) -> Unit,
    onOpenSearch: () -> Unit,
    modifier: Modifier = Modifier
) {
    val totalLists = builtInLists.size + customLists.size

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .minimumInteractiveComponentSize()
                .clickable(onClick = onToggleExpanded)
                .padding(horizontal = 6.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "Listas inteligentes",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "·  $totalLists",
                    style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f)
                )
            }
            Icon(
                imageVector = if (expanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                contentDescription = if (expanded) "Recolher filtros" else "Expandir filtros",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
        }

        AnimatedVisibility(visible = expanded) {
            Column(
                modifier = Modifier.padding(top = 4.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // 4 listas inteligentes prontas em grade limpa 2x2 (sem ícones encaixotados)
                builtInLists.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        pair.forEach { list ->
                            val count = countsById[list.id] ?: 0
                            val accent = smartListAccentColor(list.icon)
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .clickable { onOpenSmartList(list) }
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(6.dp)
                                                    .clip(CircleShape)
                                                    .background(accent)
                                            )
                                            Icon(
                                                imageVector = smartListIconVector(list.icon),
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                        Text(
                                            text = "$count",
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontFamily = MorayDisplayFontFamily,
                                                fontWeight = FontWeight.SemiBold,
                                                fontFeatureSettings = "tnum"
                                            ),
                                            color = if (count > 0) {
                                                MaterialTheme.colorScheme.onSurface
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                                            }
                                        )
                                    }
                                    Text(
                                        text = list.name,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontWeight = FontWeight.Medium
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                        if (pair.size == 1) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }

                // Listas customizadas em bloco hairline único
                if (customLists.isNotEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        border = BorderStroke(
                            0.5.dp,
                            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            customLists.forEachIndexed { idx, list ->
                                val count = countsById[list.id] ?: 0
                                val summary = remember(list.filter) {
                                    SmartListEngine.summarizeFilterPt(list.filter)
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onOpenSmartList(list) }
                                        .padding(start = 14.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.FilterList,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = list.name,
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontWeight = FontWeight.Medium
                                            ),
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (summary.isNotBlank()) {
                                            Text(
                                                text = summary,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                    Text(
                                        text = "$count",
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontWeight = FontWeight.SemiBold,
                                            fontFeatureSettings = "tnum"
                                        ),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 6.dp)
                                    )
                                    IconButton(
                                        onClick = { onRequestRename(list) },
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Edit,
                                            contentDescription = "Renomear filtro",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    IconButton(
                                        onClick = { onRequestDelete(list) },
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.DeleteOutline,
                                            contentDescription = "Excluir filtro",
                                            tint = MaterialTheme.colorScheme.error,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                if (idx < customLists.lastIndex) {
                                    MorayHairline(modifier = Modifier.padding(horizontal = 14.dp))
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onOpenSearch) {
                        Icon(
                            imageVector = Icons.Outlined.Search,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("Criar filtro pela Busca", maxLines = 1, softWrap = false)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SmartListDetailView(
    smartList: SmartList,
    allTasks: List<Task>,
    projectsById: Map<String, Project>,
    sortOption: TaskSortOption,
    selectedTaskIds: Set<String>,
    today: LocalDate,
    onBack: () -> Unit,
    onSetSortOption: (TaskSortOption) -> Unit,
    onRename: (String) -> Unit,
    onDelete: () -> Unit,
    onToggleComplete: (Task) -> Unit,
    onSnoozeTomorrow: (Task) -> Unit,
    onTaskClick: (Task) -> Unit,
    onTaskLongClick: (Task) -> Unit,
    @Suppress("UNUSED_PARAMETER")
    onStartFocus: (Task) -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = smartListAccentColor(smartList.icon)
    val matchingTasks = remember(smartList, allTasks, projectsById, sortOption) {
        val raw = SmartListEngine.filterTasks(smartList, allTasks, projectsById)
        if (sortOption == TaskSortOption.DEFAULT) raw else TaskQueryEngine.sortTasks(raw, sortOption)
    }
    val filterSummary = remember(smartList.filter) {
        SmartListEngine.summarizeFilterPt(smartList.filter)
    }
    var showRenameDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surfaceContainerLow),
        contentPadding = PaddingValues(top = 8.dp, bottom = 124.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        item(key = "smart_detail_header") {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Voltar")
                    }
                    Icon(
                        imageVector = smartListIconVector(smartList.icon),
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = smartList.name,
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (filterSummary.isNotBlank()) {
                            Text(
                                text = filterSummary,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    if (!smartList.isBuiltIn) {
                        IconButton(onClick = { showRenameDialog = true }) {
                            Icon(Icons.Outlined.Edit, contentDescription = "Renomear filtro")
                        }
                        IconButton(onClick = { showDeleteDialog = true }) {
                            Icon(
                                Icons.Outlined.DeleteOutline,
                                contentDescription = "Excluir filtro",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
                if (matchingTasks.size > 1) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.End
                    ) {
                        QuickSortMenuButton(
                            selected = sortOption,
                            onSelect = onSetSortOption
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                MorayHairline(modifier = Modifier.padding(horizontal = 4.dp))
            }
        }

        if (matchingTasks.isEmpty()) {
            item(key = "smart_detail_empty") {
                ExpressiveEmptyState(
                    title = "Nenhuma tarefa neste filtro",
                    subtitle = "Assim que alguma tarefa corresponder a estes critérios, ela aparecerá aqui automaticamente.",
                    polygon = MaterialShapes.Clover4Leaf,
                    icon = smartListIconVector(smartList.icon)
                )
            }
        } else {
            item(key = "smart_detail_count") {
                SectionLabel(
                    title = "Tarefas filtradas",
                    count = matchingTasks.size
                )
            }
            itemsIndexed(
                items = matchingTasks,
                key = { _, t -> "smart_${smartList.id}_${t.id}" }
            ) { index, task ->
                SegmentedTaskCard(
                    task = task,
                    index = index,
                    groupSize = matchingTasks.size,
                    project = task.projectId?.let { projectsById[it] },
                    selected = task.id in selectedTaskIds,
                    today = today,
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

    if (showRenameDialog) {
        RenameSmartListDialog(
            smartList = smartList,
            onConfirm = { newName ->
                onRename(newName)
                showRenameDialog = false
            },
            onDismiss = { showRenameDialog = false }
        )
    }

    if (showDeleteDialog) {
        DeleteSmartListDialog(
            smartList = smartList,
            onConfirm = {
                onDelete()
                showDeleteDialog = false
            },
            onDismiss = { showDeleteDialog = false }
        )
    }
}

@Composable
private fun RenameSmartListDialog(
    smartList: SmartList,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember(smartList.id) { mutableStateOf(smartList.name) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Renomear filtro inteligente") },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Nome do filtro") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(
                enabled = name.isNotBlank(),
                onClick = { onConfirm(name) }
            ) {
                Text("Salvar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}

@Composable
private fun DeleteSmartListDialog(
    smartList: SmartList,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Excluir filtro inteligente?") },
        text = {
            Text(
                "O filtro \"${smartList.name}\" será removido, mas suas tarefas permanecem intactas."
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError
                )
            ) {
                Text("Excluir")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}
