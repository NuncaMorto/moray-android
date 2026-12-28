package com.moray.todo.ui

import android.os.SystemClock
import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.moray.todo.data.preferences.UserPreferencesRepository
import com.moray.todo.data.repository.TaskRepository
import com.moray.todo.domain.insights.CompletedDayGroup
import com.moray.todo.domain.insights.CompletionInsightsEngine
import com.moray.todo.domain.insights.WeeklyCompletionSummary
import com.moray.todo.domain.model.AppThemePalette
import com.moray.todo.domain.model.Priority
import com.moray.todo.domain.model.Project
import com.moray.todo.domain.model.ProjectShapeToken
import com.moray.todo.domain.model.ProjectViewMode
import com.moray.todo.domain.model.ProjectWithStats
import com.moray.todo.domain.model.Subtask
import com.moray.todo.domain.model.Task
import com.moray.todo.domain.model.ThemeMode
import com.moray.todo.domain.model.TodayViewMode
import com.moray.todo.domain.model.UserPreferences
import com.moray.todo.domain.nlp.PortugueseTaskNlpParser
import com.moray.todo.domain.query.SmartList
import com.moray.todo.domain.query.SmartListEngine
import com.moray.todo.domain.query.TaskQueryEngine
import com.moray.todo.domain.query.TaskSearchFilter
import com.moray.todo.domain.query.TaskSortOption
import com.moray.todo.domain.sync.ConflictResolutionChoice
import com.moray.todo.domain.sync.SyncConflict
import com.moray.todo.domain.sync.SyncConflictEngine
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime
import java.util.UUID

enum class MorayTab(val labelPt: String) {
    TODAY("Hoje"),
    INBOX("Inbox"),
    UPCOMING("Em breve"),
    PROJECTS("Projetos")
}

@Immutable
data class FocusSessionState(
    val active: Boolean = false,
    val minimized: Boolean = false,
    val taskId: String? = null,
    val taskTitle: String = "Sessão de Foco",
    val totalSeconds: Int = 25 * 60,
    val remainingSeconds: Int = 25 * 60,
    val isRunning: Boolean = false
) {
    val progress: Float
        get() = if (totalSeconds <= 0) 0f else remainingSeconds.toFloat() / totalSeconds.toFloat()

    val formattedTime: String
        get() {
            val mins = remainingSeconds / 60
            val secs = remainingSeconds % 60
            return "%02d:%02d".format(mins, secs)
        }
}

@Immutable
data class SnackbarMessage(
    val message: String,
    val undoLabel: String? = null,
    val undoAction: (() -> Unit)? = null
)

@Immutable
data class MorayUiState(
    val selectedTab: MorayTab = MorayTab.TODAY,
    val todayViewMode: TodayViewMode = TodayViewMode.LIST,
    val todaySortOption: TaskSortOption = TaskSortOption.DEFAULT,
    val projectSortOption: TaskSortOption = TaskSortOption.DEFAULT,
    val selectedProjectId: String? = null,
    val selectedSmartListId: String? = null,
    val tasks: List<Task> = emptyList(),
    val projects: List<Project> = emptyList(),
    val projectsWithStats: List<ProjectWithStats> = emptyList(),
    val customSmartLists: List<SmartList> = emptyList(),
    val smartLists: List<SmartList> = SmartListEngine.builtInLists,
    val smartListCounts: Map<String, Int> = emptyMap(),
    val availableTags: List<String> = emptyList(),
    val weeklySummary: WeeklyCompletionSummary = WeeklyCompletionSummary(
        days = emptyList(),
        totalCompleted = 0,
        bestDay = null,
        maxDailyCount = 0
    ),
    val completedHistoryGroups: List<CompletedDayGroup> = emptyList(),
    val oldCompletedCount: Int = 0,
    val preferences: UserPreferences = UserPreferences(),
    val selectedTaskIds: Set<String> = emptySet(),
    val editingTask: Task? = null,
    val editingProject: Project? = null,
    val showQuickAdd: Boolean = false,
    val quickAddInitialProjectId: String? = null,
    val quickAddInitialText: String = "",
    val showProjectEditor: Boolean = false,
    val showSearch: Boolean = false,
    val searchFilter: TaskSearchFilter = TaskSearchFilter(),
    val showLogbook: Boolean = false,
    val showSettings: Boolean = false,
    val showWhatsNew: Boolean = false,
    val showDailyReview: Boolean = false,
    val showVoiceSheet: Boolean = false,
    val showConflictSheet: Boolean = false,
    val pendingSyncTaskIds: Set<String> = emptySet(),
    val syncConflicts: List<SyncConflict> = emptyList(),
    val selectedTimelineDate: LocalDate = LocalDate.now(),
    val focusSession: FocusSessionState = FocusSessionState(),
    val today: LocalDate = LocalDate.now()
) {
    val isSelectionMode: Boolean get() = selectedTaskIds.isNotEmpty()
    val projectById: Map<String, Project> get() = projects.associateBy { it.id }

    val selectedSmartList: SmartList?
        get() = selectedSmartListId?.let { id -> smartLists.firstOrNull { it.id == id } }

    val overdueTasks: List<Task>
        get() = tasks.filter { it.isOverdueScheduled(today) }

    val todayActiveTasks: List<Task>
        get() = TaskQueryEngine.sortTasks(
            tasks = tasks.filter { !it.isCompleted && it.isScheduledForToday(today) },
            sortOption = todaySortOption
        )

    val todayCompletedTasks: List<Task>
        get() = tasks.filter { it.isCompleted && (it.scheduledDate == today || it.deadlineDate == today) }

    val inboxTasks: List<Task>
        get() = tasks.filter { it.isInbox() }

    val reviewQueue: List<Task>
        get() = (overdueTasks + inboxTasks).distinctBy { it.id }
}

private data class TransientUiState(
    val selectedTab: MorayTab = MorayTab.TODAY,
    val todayViewMode: TodayViewMode = TodayViewMode.LIST,
    val todaySortOption: TaskSortOption = TaskSortOption.DEFAULT,
    val projectSortOption: TaskSortOption = TaskSortOption.DEFAULT,
    val selectedProjectId: String? = null,
    val selectedSmartListId: String? = null,
    val selectedTaskIds: Set<String> = emptySet(),
    val editingTaskId: String? = null,
    val editingProject: Project? = null,
    val showQuickAdd: Boolean = false,
    val quickAddInitialProjectId: String? = null,
    val quickAddInitialText: String = "",
    val showProjectEditor: Boolean = false,
    val showSearch: Boolean = false,
    val searchFilter: TaskSearchFilter = TaskSearchFilter(),
    val showLogbook: Boolean = false,
    val showSettings: Boolean = false,
    val showWhatsNew: Boolean = false,
    val showDailyReview: Boolean = false,
    val showVoiceSheet: Boolean = false,
    val showConflictSheet: Boolean = false,
    val pendingSyncTaskIds: Set<String> = emptySet(),
    val syncConflicts: List<SyncConflict> = emptyList(),
    val selectedTimelineDate: LocalDate? = null
)

class MorayViewModel(
    private val repository: TaskRepository,
    private val preferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val transientState = MutableStateFlow(TransientUiState())
    private val focusState = MutableStateFlow(FocusSessionState())
    private var focusTickerJob: Job? = null
    private var focusEndElapsedMs: Long = 0L

    private val _snackbarEvents = MutableSharedFlow<SnackbarMessage>(extraBufferCapacity = 4)
    val snackbarEvents: SharedFlow<SnackbarMessage> = _snackbarEvents.asSharedFlow()

    private val prefsAndSmartListsFlow = combine(
        preferencesRepository.preferencesFlow,
        preferencesRepository.customSmartListsFlow
    ) { prefs, customSmartLists -> prefs to customSmartLists }

    val uiState: StateFlow<MorayUiState> = combine(
        repository.tasksFlow,
        repository.projectsFlow,
        prefsAndSmartListsFlow,
        transientState,
        focusState
    ) { tasks, projects, prefsPair, ui, focus ->
        val (prefs, customSmartLists) = prefsPair
        val today = LocalDate.now()
        val projectsById = projects.associateBy { it.id }
        val stats = projects.map { project ->
            val projectTasks = tasks.filter { it.projectId == project.id }
            ProjectWithStats(
                project = project,
                activeCount = projectTasks.count { !it.isCompleted },
                completedCount = projectTasks.count { it.isCompleted }
            )
        }
        val allSmartLists = SmartListEngine.allSmartLists(customSmartLists)
        val smartListCounts = allSmartLists.associate { list ->
            list.id to SmartListEngine.countMatches(list, tasks, projectsById)
        }
        val validSmartListId = ui.selectedSmartListId?.takeIf { id ->
            allSmartLists.any { it.id == id }
        }
        val weeklySummary = CompletionInsightsEngine.buildWeeklySummary(tasks, today)
        val completedHistoryGroups = CompletionInsightsEngine.groupCompletedHistory(tasks, today)
        val oldCompletedCount = CompletionInsightsEngine.findCompletedOlderThanDays(tasks, today).size

        val editingTask = ui.editingTaskId?.let { id -> tasks.firstOrNull { it.id == id } }
        val availableTags = TaskQueryEngine.extractAvailableTags(tasks)
        MorayUiState(
            selectedTab = ui.selectedTab,
            todayViewMode = ui.todayViewMode,
            todaySortOption = ui.todaySortOption,
            projectSortOption = ui.projectSortOption,
            selectedProjectId = ui.selectedProjectId,
            selectedSmartListId = validSmartListId,
            tasks = tasks,
            projects = projects,
            projectsWithStats = stats,
            customSmartLists = customSmartLists,
            smartLists = allSmartLists,
            smartListCounts = smartListCounts,
            availableTags = availableTags,
            weeklySummary = weeklySummary,
            completedHistoryGroups = completedHistoryGroups,
            oldCompletedCount = oldCompletedCount,
            preferences = prefs,
            selectedTaskIds = ui.selectedTaskIds.filter { id -> tasks.any { it.id == id } }.toSet(),
            editingTask = editingTask,
            editingProject = ui.editingProject,
            showQuickAdd = ui.showQuickAdd,
            quickAddInitialProjectId = ui.quickAddInitialProjectId,
            quickAddInitialText = ui.quickAddInitialText,
            showProjectEditor = ui.showProjectEditor,
            showSearch = ui.showSearch,
            searchFilter = ui.searchFilter,
            showLogbook = ui.showLogbook,
            showSettings = ui.showSettings,
            showWhatsNew = ui.showWhatsNew,
            showDailyReview = ui.showDailyReview,
            showVoiceSheet = ui.showVoiceSheet,
            showConflictSheet = ui.showConflictSheet,
            pendingSyncTaskIds = ui.pendingSyncTaskIds.filter { id -> tasks.any { it.id == id } }.toSet(),
            syncConflicts = ui.syncConflicts,
            selectedTimelineDate = ui.selectedTimelineDate ?: today,
            focusSession = focus,
            today = today
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MorayUiState()
    )

    fun selectTab(tab: MorayTab) {
        transientState.update {
            it.copy(
                selectedTab = tab,
                selectedProjectId = if (tab != MorayTab.PROJECTS) null else it.selectedProjectId,
                selectedSmartListId = if (tab != MorayTab.PROJECTS) null else it.selectedSmartListId,
                selectedTaskIds = emptySet()
            )
        }
    }

    fun setTodayViewMode(mode: TodayViewMode) {
        transientState.update { it.copy(todayViewMode = mode) }
    }

    fun setTodaySortOption(option: TaskSortOption) {
        transientState.update { it.copy(todaySortOption = option) }
    }

    fun setProjectSortOption(option: TaskSortOption) {
        transientState.update { it.copy(projectSortOption = option) }
    }

    fun openProject(projectId: String?) {
        transientState.update {
            it.copy(
                selectedProjectId = projectId,
                selectedSmartListId = if (projectId != null) null else it.selectedSmartListId,
                selectedTaskIds = emptySet()
            )
        }
    }

    fun openSmartList(smartListId: String?) {
        transientState.update {
            it.copy(
                selectedSmartListId = smartListId,
                selectedProjectId = if (smartListId != null) null else it.selectedProjectId,
                selectedTaskIds = emptySet()
            )
        }
    }

    fun applySmartListInSearch(smartList: SmartList) {
        transientState.update {
            it.copy(
                showSearch = true,
                searchFilter = smartList.filter
            )
        }
    }

    fun saveCustomSmartList(name: String, filter: TaskSearchFilter) {
        val created = SmartListEngine.createCustom(name = name, filter = filter) ?: return
        viewModelScope.launch {
            val updated = uiState.value.customSmartLists + created
            preferencesRepository.saveCustomSmartLists(updated)
            _snackbarEvents.tryEmit(SnackbarMessage("Filtro \"${created.name}\" salvo"))
        }
    }

    fun renameCustomSmartList(id: String, newName: String) {
        val current = uiState.value.customSmartLists
        val updated = SmartListEngine.renameCustom(current, id, newName)
        if (updated == current) return
        viewModelScope.launch {
            preferencesRepository.saveCustomSmartLists(updated)
            _snackbarEvents.tryEmit(SnackbarMessage("Filtro renomeado"))
        }
    }

    fun deleteCustomSmartList(id: String) {
        val current = uiState.value.customSmartLists
        val removed = current.firstOrNull { it.id == id } ?: return
        val updated = SmartListEngine.deleteCustom(current, id)
        viewModelScope.launch {
            preferencesRepository.saveCustomSmartLists(updated)
            if (uiState.value.selectedSmartListId == id) {
                openSmartList(null)
            }
            _snackbarEvents.tryEmit(
                SnackbarMessage(
                    message = "Filtro \"${removed.name}\" excluído",
                    undoLabel = "Desfazer",
                    undoAction = {
                        viewModelScope.launch {
                            preferencesRepository.saveCustomSmartLists(uiState.value.customSmartLists + removed)
                        }
                    }
                )
            )
        }
    }

    fun setShowLogbook(show: Boolean) {
        transientState.update { it.copy(showLogbook = show) }
    }

    fun reopenCompletedTask(task: Task) {
        viewModelScope.launch {
            val previous = task
            val reopened = repository.reopenTask(task.id)
            if (reopened != null) {
                _snackbarEvents.tryEmit(
                    SnackbarMessage(
                        message = "Tarefa reaberta",
                        undoLabel = "Desfazer",
                        undoAction = {
                            viewModelScope.launch { repository.saveTask(previous) }
                        }
                    )
                )
            }
        }
    }

    fun clearOldCompletedTasks(olderThanDays: Long = CompletionInsightsEngine.DEFAULT_CLEANUP_DAYS) {
        viewModelScope.launch {
            val removed = repository.clearCompletedOlderThanDays(
                today = LocalDate.now(),
                olderThanDays = olderThanDays
            )
            if (removed > 0) {
                _snackbarEvents.tryEmit(
                    SnackbarMessage("$removed tarefa(s) concluída(s) antiga(s) removida(s)")
                )
            }
        }
    }

    fun openQuickAdd(projectId: String? = null, initialText: String = "") {
        transientState.update {
            it.copy(
                showQuickAdd = true,
                quickAddInitialProjectId = projectId,
                quickAddInitialText = initialText
            )
        }
    }

    fun closeQuickAdd() {
        transientState.update {
            it.copy(showQuickAdd = false, quickAddInitialProjectId = null, quickAddInitialText = "")
        }
    }

    fun openTaskDetail(taskId: String) {
        if (focusState.value.active && !focusState.value.minimized) {
            minimizeFocus(true)
        }
        transientState.update { it.copy(editingTaskId = taskId) }
    }

    fun closeTaskDetail() {
        transientState.update { it.copy(editingTaskId = null) }
    }

    fun openProjectEditor(project: Project? = null) {
        transientState.update { it.copy(showProjectEditor = true, editingProject = project) }
    }

    fun closeProjectEditor() {
        transientState.update { it.copy(showProjectEditor = false, editingProject = null) }
    }

    fun setShowSearch(show: Boolean) {
        transientState.update {
            it.copy(
                showSearch = show,
                searchFilter = if (!show) TaskSearchFilter() else it.searchFilter
            )
        }
    }

    fun updateSearchFilter(transform: (TaskSearchFilter) -> TaskSearchFilter) {
        transientState.update { it.copy(searchFilter = transform(it.searchFilter)) }
    }

    fun resetSearchFilter() {
        transientState.update { it.copy(searchFilter = TaskSearchFilter()) }
    }

    fun setShowSettings(show: Boolean) {
        transientState.update { it.copy(showSettings = show) }
    }

    fun setShowWhatsNew(show: Boolean) {
        transientState.update { it.copy(showWhatsNew = show) }
    }

    fun setShowDailyReview(show: Boolean) {
        transientState.update { it.copy(showDailyReview = show) }
    }

    fun setShowVoiceSheet(show: Boolean) {
        transientState.update { it.copy(showVoiceSheet = show) }
    }

    fun setShowConflictSheet(show: Boolean) {
        transientState.update { it.copy(showConflictSheet = show) }
    }

    fun setSelectedTimelineDate(date: LocalDate) {
        transientState.update { it.copy(selectedTimelineDate = date) }
    }

    fun toggleTaskSelection(taskId: String) {
        transientState.update { state ->
            val next = if (taskId in state.selectedTaskIds) {
                state.selectedTaskIds - taskId
            } else {
                state.selectedTaskIds + taskId
            }
            state.copy(selectedTaskIds = next)
        }
    }

    fun clearSelection() {
        transientState.update { it.copy(selectedTaskIds = emptySet()) }
    }

    fun createTaskFromQuickAdd(
        rawText: String,
        overrideDate: LocalDate?,
        overrideTime: LocalTime? = null,
        overrideDeadline: LocalDate?,
        overridePriority: Priority?,
        overrideProjectId: String?,
        forceInbox: Boolean = false
    ) {
        val parsed = PortugueseTaskNlpParser.parse(rawText, today = LocalDate.now())
        if (parsed.cleanTitle.isBlank()) return

        viewModelScope.launch {
            val resolvedProjectId = when {
                forceInbox -> null
                overrideProjectId != null -> overrideProjectId
                parsed.projectName != null -> repository.findOrCreateProjectByName(parsed.projectName).id
                else -> null
            }
            val finalTime = if (forceInbox) null else (overrideTime ?: parsed.scheduledTime)
            val finalDate = when {
                forceInbox -> null
                overrideDate != null -> overrideDate
                parsed.scheduledDate != null -> parsed.scheduledDate
                finalTime != null -> LocalDate.now()
                else -> null
            }
            val task = Task(
                id = UUID.randomUUID().toString(),
                title = parsed.cleanTitle,
                projectId = resolvedProjectId,
                scheduledDate = finalDate,
                scheduledTime = finalTime,
                timeBucket = parsed.timeBucket,
                deadlineDate = if (forceInbox) null else (overrideDeadline ?: parsed.deadlineDate),
                durationMinutes = parsed.durationMinutes,
                priority = if (overridePriority != null && overridePriority != Priority.NONE) {
                    overridePriority
                } else {
                    parsed.priority
                },
                tags = parsed.tags,
                recurrenceRule = parsed.recurrenceRule,
                reminderEnabled = !forceInbox && (overrideTime != null || parsed.reminderEnabled)
            )
            repository.saveTask(task)
            transientState.update { it.copy(pendingSyncTaskIds = it.pendingSyncTaskIds + task.id) }
            _snackbarEvents.tryEmit(SnackbarMessage("Tarefa adicionada"))
        }
    }

    fun saveTask(task: Task) {
        viewModelScope.launch {
            repository.saveTask(task)
            transientState.update { it.copy(pendingSyncTaskIds = it.pendingSyncTaskIds + task.id) }
        }
    }

    fun duplicateTask(task: Task) {
        viewModelScope.launch {
            repository.saveTask(task)
            val duplicated = repository.duplicateTask(task)
            closeTaskDetail()
            _snackbarEvents.tryEmit(
                SnackbarMessage(
                    message = "Tarefa duplicada",
                    undoLabel = "Desfazer",
                    undoAction = {
                        viewModelScope.launch { repository.deleteTask(duplicated.id) }
                    }
                )
            )
        }
    }

    fun toggleTaskCompletion(task: Task) {
        viewModelScope.launch {
            val previous = task
            val updated = repository.toggleTaskCompletion(task.id)
            if (updated != null && updated.isCompleted) {
                val msg = if (updated.recurrenceRule != null) {
                    "Concluída · próxima recorrência agendada"
                } else {
                    "Tarefa concluída"
                }
                _snackbarEvents.tryEmit(
                    SnackbarMessage(
                        message = msg,
                        undoLabel = "Desfazer",
                        undoAction = {
                            viewModelScope.launch { repository.saveTask(previous) }
                        }
                    )
                )
            }
        }
    }

    fun toggleSubtask(subtask: Subtask) {
        viewModelScope.launch {
            repository.toggleSubtask(subtask)
        }
    }

    fun snoozeTaskToTomorrow(task: Task) {
        viewModelScope.launch {
            val previous = task
            val tomorrow = LocalDate.now().plusDays(1)
            repository.saveTask(task.copy(scheduledDate = tomorrow))
            _snackbarEvents.tryEmit(
                SnackbarMessage(
                    message = "Adiada para amanhã",
                    undoLabel = "Desfazer",
                    undoAction = {
                        viewModelScope.launch { repository.saveTask(previous) }
                    }
                )
            )
        }
    }

    fun rescheduleTaskTo(task: Task, date: LocalDate?) {
        viewModelScope.launch {
            repository.saveTask(task.copy(scheduledDate = date))
        }
    }

    fun rescheduleAllOverdueToToday() {
        val ids = uiState.value.overdueTasks.map { it.id }
        if (ids.isEmpty()) return
        viewModelScope.launch {
            repository.rescheduleTasks(ids, LocalDate.now())
            _snackbarEvents.tryEmit(
                SnackbarMessage("${ids.size} tarefa(s) trazida(s) para hoje")
            )
        }
    }

    fun batchCompleteSelected() {
        val ids = uiState.value.selectedTaskIds
        if (ids.isEmpty()) return
        val snapshot = uiState.value.tasks.filter { it.id in ids }
        viewModelScope.launch {
            snapshot.filter { !it.isCompleted }.forEach { task ->
                repository.toggleTaskCompletion(task.id)
            }
            clearSelection()
            _snackbarEvents.tryEmit(
                SnackbarMessage(
                    message = "${snapshot.size} tarefa(s) concluída(s)",
                    undoLabel = "Desfazer",
                    undoAction = {
                        viewModelScope.launch {
                            snapshot.forEach { repository.saveTask(it) }
                        }
                    }
                )
            )
        }
    }

    fun batchRescheduleSelected(targetDate: LocalDate) {
        val ids = uiState.value.selectedTaskIds
        if (ids.isEmpty()) return
        val snapshot = uiState.value.tasks.filter { it.id in ids }
        viewModelScope.launch {
            repository.rescheduleTasks(ids, targetDate)
            transientState.update { it.copy(pendingSyncTaskIds = it.pendingSyncTaskIds + ids) }
            clearSelection()
            _snackbarEvents.tryEmit(
                SnackbarMessage(
                    message = "${ids.size} tarefa(s) reagendada(s)",
                    undoLabel = "Desfazer",
                    undoAction = {
                        viewModelScope.launch {
                            snapshot.forEach { repository.saveTask(it) }
                        }
                    }
                )
            )
        }
    }

    fun batchSetPrioritySelected(priority: Priority) {
        val ids = uiState.value.selectedTaskIds
        if (ids.isEmpty()) return
        val snapshot = uiState.value.tasks.filter { it.id in ids }
        viewModelScope.launch {
            repository.setPriorityForTasks(ids, priority)
            transientState.update { it.copy(pendingSyncTaskIds = it.pendingSyncTaskIds + ids) }
            clearSelection()
            _snackbarEvents.tryEmit(
                SnackbarMessage(
                    message = "Prioridade atualizada (${ids.size})",
                    undoLabel = "Desfazer",
                    undoAction = {
                        viewModelScope.launch {
                            snapshot.forEach { repository.saveTask(it) }
                        }
                    }
                )
            )
        }
    }

    fun batchMoveSelectedToProject(projectId: String?) {
        val ids = uiState.value.selectedTaskIds
        if (ids.isEmpty()) return
        val snapshot = uiState.value.tasks.filter { it.id in ids }
        viewModelScope.launch {
            repository.moveTasksToProject(ids, projectId)
            transientState.update { it.copy(pendingSyncTaskIds = it.pendingSyncTaskIds + ids) }
            clearSelection()
            _snackbarEvents.tryEmit(
                SnackbarMessage(
                    message = "${ids.size} tarefa(s) movida(s)",
                    undoLabel = "Desfazer",
                    undoAction = {
                        viewModelScope.launch {
                            snapshot.forEach { repository.saveTask(it) }
                        }
                    }
                )
            )
        }
    }

    fun batchDeleteSelected() {
        val ids = uiState.value.selectedTaskIds
        if (ids.isEmpty()) return
        val snapshot = uiState.value.tasks.filter { it.id in ids }
        viewModelScope.launch {
            repository.deleteTasks(ids)
            clearSelection()
            _snackbarEvents.tryEmit(
                SnackbarMessage(
                    message = "${snapshot.size} tarefa(s) excluída(s)",
                    undoLabel = "Desfazer",
                    undoAction = {
                        viewModelScope.launch {
                            snapshot.forEach { repository.saveTask(it) }
                        }
                    }
                )
            )
        }
    }

    fun deleteTask(task: Task) {
        viewModelScope.launch {
            repository.deleteTask(task.id)
            closeTaskDetail()
            _snackbarEvents.tryEmit(
                SnackbarMessage(
                    message = "Tarefa excluída",
                    undoLabel = "Desfazer",
                    undoAction = {
                        viewModelScope.launch { repository.saveTask(task) }
                    }
                )
            )
        }
    }

    fun saveProject(
        existing: Project?,
        name: String,
        areaName: String?,
        colorIndex: Int,
        shapeToken: ProjectShapeToken
    ) {
        val cleanName = name.trim()
        if (cleanName.isEmpty()) return
        viewModelScope.launch {
            val project = (existing ?: Project(name = cleanName)).copy(
                name = cleanName,
                areaName = areaName?.trim()?.ifBlank { null },
                colorIndex = colorIndex,
                shapeToken = shapeToken
            )
            repository.saveProject(project)
            closeProjectEditor()
        }
    }

    fun setProjectViewMode(project: Project, mode: ProjectViewMode) {
        viewModelScope.launch {
            repository.saveProject(project.copy(viewMode = mode))
        }
    }

    fun moveTaskToSection(task: Task, sectionName: String?, markCompleted: Boolean) {
        viewModelScope.launch {
            val cleanSection = sectionName?.trim()?.ifBlank { null }
            when {
                markCompleted && !task.isCompleted -> {
                    val updated = repository.toggleTaskCompletion(task.id)
                    if (updated != null) {
                        _snackbarEvents.tryEmit(SnackbarMessage("Movida para Concluídas"))
                    }
                }
                !markCompleted -> {
                    val updated = task.copy(
                        sectionName = cleanSection,
                        isCompleted = false,
                        completedAtEpochMs = null
                    )
                    repository.saveTask(updated)
                    val targetLabel = cleanSection ?: "A fazer"
                    _snackbarEvents.tryEmit(SnackbarMessage("Movida para $targetLabel"))
                }
            }
        }
    }

    fun deleteProject(project: Project) {
        viewModelScope.launch {
            repository.deleteProject(project)
            if (uiState.value.selectedProjectId == project.id) {
                openProject(null)
            }
        }
    }

    // --- Focus / Pomodoro Mode ---

    fun startFocus(task: Task? = null, durationMinutes: Int? = null) {
        val mins = durationMinutes
            ?: task?.durationMinutes
            ?: uiState.value.preferences.defaultFocusMinutes
        val seconds = mins.coerceIn(1, 120) * 60
        focusEndElapsedMs = SystemClock.elapsedRealtime() + seconds * 1_000L
        focusState.value = FocusSessionState(
            active = true,
            minimized = false,
            taskId = task?.id,
            taskTitle = task?.title ?: "Sessão de Foco",
            totalSeconds = seconds,
            remainingSeconds = seconds,
            isRunning = true
        )
        startFocusTicker()
    }

    fun toggleFocusRunning() {
        val current = focusState.value
        if (!current.active) return
        val nextRunning = !current.isRunning
        if (nextRunning) {
            focusEndElapsedMs = SystemClock.elapsedRealtime() + current.remainingSeconds * 1_000L
            focusState.update { it.copy(isRunning = true) }
            startFocusTicker()
        } else {
            focusTickerJob?.cancel()
            val remaining = computeRemainingSeconds(current.remainingSeconds)
            focusEndElapsedMs = 0L
            focusState.update { it.copy(remainingSeconds = remaining, isRunning = false) }
        }
    }

    fun setFocusDurationPreset(minutes: Int) {
        focusTickerJob?.cancel()
        focusEndElapsedMs = 0L
        val seconds = minutes.coerceIn(1, 120) * 60
        focusState.update {
            it.copy(
                totalSeconds = seconds,
                remainingSeconds = seconds,
                isRunning = false
            )
        }
    }

    fun minimizeFocus(minimize: Boolean) {
        focusState.update { it.copy(minimized = minimize) }
    }

    fun stopFocus() {
        focusTickerJob?.cancel()
        focusEndElapsedMs = 0L
        focusState.value = FocusSessionState()
    }

    fun syncFocusTimerOnResume() {
        val current = focusState.value
        if (!current.active || !current.isRunning || focusEndElapsedMs <= 0L) return
        val remaining = computeRemainingSeconds(current.remainingSeconds)
        focusState.update {
            it.copy(
                remainingSeconds = remaining,
                isRunning = remaining > 0
            )
        }
        if (remaining == 0) {
            focusTickerJob?.cancel()
            focusEndElapsedMs = 0L
            _snackbarEvents.tryEmit(SnackbarMessage("Sessão de foco concluída! Ótimo trabalho."))
        }
    }

    private fun computeRemainingSeconds(fallback: Int): Int {
        if (focusEndElapsedMs <= 0L) return fallback
        val deltaMs = focusEndElapsedMs - SystemClock.elapsedRealtime()
        if (deltaMs <= 0L) return 0
        return ((deltaMs + 999L) / 1_000L).toInt()
    }

    private fun startFocusTicker() {
        focusTickerJob?.cancel()
        focusTickerJob = viewModelScope.launch {
            while (focusState.value.active && focusState.value.isRunning && focusState.value.remainingSeconds > 0) {
                delay(500L)
                val next = computeRemainingSeconds(focusState.value.remainingSeconds)
                focusState.update { current ->
                    current.copy(
                        remainingSeconds = next,
                        isRunning = next > 0 && current.isRunning
                    )
                }
            }
            if (focusState.value.active && focusState.value.remainingSeconds == 0) {
                focusEndElapsedMs = 0L
                _snackbarEvents.tryEmit(SnackbarMessage("Sessão de foco concluída! Ótimo trabalho."))
            }
        }
    }

    // --- Backup Local JSON (100% Offline) ---

    suspend fun generateBackupJson() = repository.exportBackupJson().also {
        transientState.update { it.copy(pendingSyncTaskIds = emptySet()) }
    }

    fun restoreBackupJson(json: String) {
        viewModelScope.launch {
            runCatching { repository.mergeBackupJsonWithConflicts(json) }
                .onSuccess { result ->
                    closeTaskDetail()
                    setShowSettings(false)
                    transientState.update {
                        it.copy(
                            pendingSyncTaskIds = emptySet(),
                            syncConflicts = result.conflicts,
                            showConflictSheet = result.conflicts.isNotEmpty()
                        )
                    }
                    val msg = if (result.conflicts.isNotEmpty()) {
                        "${result.autoMergedCount} sincronizada(s) · ${result.conflicts.size} conflito(s) aguardando revisão"
                    } else {
                        "Sincronização concluída: ${result.mergedProjects.size} projeto(s), ${result.mergedTasks.size} tarefa(s)"
                    }
                    _snackbarEvents.tryEmit(SnackbarMessage(msg))
                }
                .onFailure { error ->
                    val detail = error.message?.take(90) ?: "formato inválido"
                    _snackbarEvents.tryEmit(
                        SnackbarMessage("Não foi possível importar o arquivo: $detail")
                    )
                }
        }
    }

    fun resolveSyncConflict(conflict: SyncConflict, choice: ConflictResolutionChoice) {
        viewModelScope.launch {
            val resolvedTasks = SyncConflictEngine.resolveConflict(conflict, choice)
            repository.applyResolvedConflictTasks(resolvedTasks)
            val remaining = uiState.value.syncConflicts.filterNot { it.taskId == conflict.taskId }
            transientState.update {
                it.copy(
                    syncConflicts = remaining,
                    pendingSyncTaskIds = it.pendingSyncTaskIds - conflict.taskId,
                    showConflictSheet = remaining.isNotEmpty()
                )
            }
            val label = when (choice) {
                ConflictResolutionChoice.KEEP_LOCAL -> "Versão deste aparelho mantida"
                ConflictResolutionChoice.KEEP_REMOTE -> "Versão do Desktop aplicada"
                ConflictResolutionChoice.SAVE_BOTH_AS_COPY -> "Ambas as versões salvas sem perda"
            }
            _snackbarEvents.tryEmit(SnackbarMessage(label))
        }
    }

    fun clearAllData() {
        viewModelScope.launch {
            stopFocus()
            clearSelection()
            closeTaskDetail()
            openProject(null)
            openSmartList(null)
            setShowLogbook(false)
            setShowSettings(false)
            repository.clearAllData()
            preferencesRepository.clearCustomSmartLists()
            _snackbarEvents.tryEmit(SnackbarMessage("Todos os dados foram apagados"))
        }
    }

    fun emitSnackbar(message: String) {
        _snackbarEvents.tryEmit(SnackbarMessage(message))
    }

    // --- User Preferences ---

    fun setThemeMode(mode: ThemeMode) = viewModelScope.launch {
        preferencesRepository.setThemeMode(mode)
        repository.refreshAllWidgets()
    }
    fun setDynamicColor(enabled: Boolean) = viewModelScope.launch {
        preferencesRepository.setDynamicColor(enabled)
        repository.refreshAllWidgets()
    }
    fun setPalette(palette: AppThemePalette) = viewModelScope.launch {
        preferencesRepository.setPalette(palette)
        repository.refreshAllWidgets()
    }
    fun setReducedMotion(enabled: Boolean) = viewModelScope.launch { preferencesRepository.setReducedMotion(enabled) }
    fun setShowCompletedToday(show: Boolean) = viewModelScope.launch { preferencesRepository.setShowCompletedToday(show) }
    fun setDefaultFocusMinutes(minutes: Int) = viewModelScope.launch { preferencesRepository.setDefaultFocusMinutes(minutes) }

    class Factory(
        private val repository: TaskRepository,
        private val preferencesRepository: UserPreferencesRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MorayViewModel(repository, preferencesRepository) as T
        }
    }
}
