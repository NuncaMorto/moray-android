package com.moray.todo.ui.preview

import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.moray.todo.core.designsystem.MorayTheme
import com.moray.todo.domain.model.Priority
import com.moray.todo.domain.model.Project
import com.moray.todo.domain.model.ProjectShapeToken
import com.moray.todo.domain.model.ProjectWithStats
import com.moray.todo.domain.model.RecurrenceBasis
import com.moray.todo.domain.model.RecurrenceFrequency
import com.moray.todo.domain.model.RecurrenceRule
import com.moray.todo.domain.model.Subtask
import com.moray.todo.domain.model.Task
import com.moray.todo.domain.model.ThemeMode
import com.moray.todo.domain.model.TimeBucket
import com.moray.todo.domain.query.SmartListEngine
import com.moray.todo.ui.FocusSessionState
import com.moray.todo.ui.MorayUiState
import com.moray.todo.ui.focus.FocusModeOverlay
import com.moray.todo.ui.screens.InboxScreen
import com.moray.todo.ui.screens.ProjectsScreen
import com.moray.todo.ui.screens.TodayScreen
import com.moray.todo.ui.sheets.TaskDetailBottomSheet
import java.time.LocalDate
import java.time.LocalTime

private val previewToday: LocalDate = LocalDate.of(2026, 12, 26)

private val previewProjects = listOf(
    Project(
        id = "p1",
        name = "Produto",
        areaName = "Trabalho",
        colorIndex = 0,
        shapeToken = ProjectShapeToken.COOKIE_6
    ),
    Project(
        id = "p2",
        name = "Casa",
        areaName = "Vida",
        colorIndex = 1,
        shapeToken = ProjectShapeToken.CLOVER_4
    ),
    Project(
        id = "p3",
        name = "Leitura",
        areaName = "Estudos",
        colorIndex = 2,
        shapeToken = ProjectShapeToken.ARCH
    )
)

private val previewTasks = listOf(
    Task(
        id = "t1",
        title = "Revisar fluxo de captura rápida offline",
        notesMarkdown = "Conferir **alvos táteis** e contraste no modo escuro.\n- Validar `tnum`\n- Testar swipe",
        projectId = "p1",
        scheduledDate = previewToday,
        scheduledTime = LocalTime.of(10, 30),
        timeBucket = TimeBucket.MORNING,
        deadlineDate = previewToday,
        durationMinutes = 45,
        priority = Priority.HIGH,
        tags = listOf("design", "foco"),
        reminderEnabled = true,
        subtasks = listOf(
            Subtask("s1", "t1", "Auditar paleta 60-30-10", isCompleted = true),
            Subtask("s2", "t1", "Validar contraste de hairlines", isCompleted = false),
            Subtask("s3", "t1", "Exportar APK de testes", isCompleted = false)
        )
    ),
    Task(
        id = "t2",
        title = "Preparar pauta semanal com a equipe",
        projectId = "p1",
        scheduledDate = previewToday,
        scheduledTime = LocalTime.of(15, 0),
        timeBucket = TimeBucket.AFTERNOON,
        durationMinutes = 30,
        priority = Priority.MEDIUM,
        recurrenceRule = RecurrenceRule(RecurrenceFrequency.WEEKLY, 1, RecurrenceBasis.FIXED_DATE)
    ),
    Task(
        id = "t3",
        title = "Separar recibos do mês",
        projectId = "p2",
        scheduledDate = previewToday.minusDays(1),
        timeBucket = TimeBucket.ANYTIME,
        priority = Priority.LOW
    ),
    Task(
        id = "t4",
        title = "Finalizar checklist de acessibilidade",
        projectId = "p1",
        scheduledDate = previewToday,
        timeBucket = TimeBucket.MORNING,
        isCompleted = true
    ),
    Task(
        id = "t5",
        title = "Pesquisar livros de tipografia editorial",
        priority = Priority.NONE
    )
)

private val previewUiState = MorayUiState(
    today = previewToday,
    tasks = previewTasks,
    projects = previewProjects,
    projectsWithStats = listOf(
        ProjectWithStats(previewProjects[0], activeCount = 4, completedCount = 6),
        ProjectWithStats(previewProjects[1], activeCount = 2, completedCount = 5),
        ProjectWithStats(previewProjects[2], activeCount = 3, completedCount = 1)
    ),
    smartLists = SmartListEngine.builtInLists,
    smartListCounts = mapOf(
        "builtin_priority" to 1,
        "builtin_deadline" to 1,
        "builtin_recurring" to 1,
        "builtin_no_project" to 1
    ),
    availableTags = listOf("design", "foco", "casa")
)

@Preview(
    name = "Hoje — Papel & Maré (Claro)",
    widthDp = 412,
    heightDp = 915,
    showBackground = true
)
@Preview(
    name = "Hoje — Carvão & Maré (Escuro)",
    widthDp = 412,
    heightDp = 915,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    showBackground = true
)
@Composable
fun TodayScreenAuthorialPreview() {
    MorayTheme(themeMode = ThemeMode.SYSTEM, dynamicColor = false) {
        TodayScreen(
            state = previewUiState,
            onSetViewMode = {},
            onSetSortOption = {},
            onOpenLogbook = {},
            onOpenSearch = {},
            onOpenSettings = {},
            onOpenDailyReview = {},
            onOpenQuickAdd = {},
            onRescheduleAllOverdue = {},
            onToggleShowCompleted = {},
            onToggleComplete = {},
            onSnoozeTomorrow = {},
            onTaskClick = {},
            onTaskLongClick = {},
            onStartFocus = {}
        )
    }
}

@Preview(
    name = "Inbox — Claro",
    widthDp = 412,
    heightDp = 915,
    showBackground = true
)
@Composable
fun InboxScreenAuthorialPreview() {
    MorayTheme(themeMode = ThemeMode.LIGHT, dynamicColor = false) {
        InboxScreen(
            state = previewUiState,
            onOpenQuickAdd = {},
            onToggleComplete = {},
            onRescheduleTo = { _, _ -> },
            onTaskClick = {},
            onTaskLongClick = {},
            onStartFocus = {}
        )
    }
}

@Preview(
    name = "Projetos — Claro",
    widthDp = 412,
    heightDp = 915,
    showBackground = true
)
@Preview(
    name = "Projetos — Escuro",
    widthDp = 412,
    heightDp = 915,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    showBackground = true
)
@Composable
fun ProjectsScreenAuthorialPreview() {
    MorayTheme(themeMode = ThemeMode.SYSTEM, dynamicColor = false) {
        ProjectsScreen(
            state = previewUiState,
            onOpenProject = {},
            onOpenSmartList = {},
            onRenameSmartList = { _, _ -> },
            onDeleteSmartList = {},
            onOpenSearch = {},
            onCreateProject = {},
            onEditProject = {},
            onSetProjectViewMode = { _, _ -> },
            onSetProjectSortOption = {},
            onMoveTaskToSection = { _, _, _ -> },
            onQuickAddInProject = {},
            onToggleComplete = {},
            onSnoozeTomorrow = {},
            onTaskClick = {},
            onTaskLongClick = {},
            onStartFocus = {}
        )
    }
}

@Preview(
    name = "Detalhe da Tarefa — Claro",
    widthDp = 412,
    heightDp = 915,
    showBackground = true
)
@Preview(
    name = "Detalhe da Tarefa — Escuro",
    widthDp = 412,
    heightDp = 915,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    showBackground = true
)
@Composable
fun TaskDetailAuthorialPreview() {
    MorayTheme(themeMode = ThemeMode.SYSTEM, dynamicColor = false) {
        TaskDetailBottomSheet(
            task = previewTasks.first(),
            projects = previewProjects,
            availableTags = listOf("design", "foco", "casa"),
            today = previewToday,
            canScheduleExactAlarms = true,
            onDismiss = {},
            onSave = {},
            onDuplicate = {},
            onDelete = {},
            onStartFocus = {},
            onRequestNotificationPermission = {},
            onOpenExactAlarmSettings = {}
        )
    }
}

@Preview(
    name = "Modo Foco — Escuro",
    widthDp = 412,
    heightDp = 915,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    showBackground = true
)
@Composable
fun FocusModeAuthorialPreview() {
    MorayTheme(themeMode = ThemeMode.DARK, dynamicColor = false) {
        FocusModeOverlay(
            session = FocusSessionState(
                active = true,
                minimized = false,
                taskId = "t1",
                taskTitle = previewTasks.first().title,
                totalSeconds = 25 * 60,
                remainingSeconds = 18 * 60 + 42,
                isRunning = true
            ),
            linkedTask = previewTasks.first(),
            onToggleRunning = {},
            onSelectPresetMinutes = {},
            onToggleSubtask = {},
            onCompleteLinkedTask = {},
            onMinimize = {},
            onStop = {}
        )
    }
}
