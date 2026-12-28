package com.moray.todo.ui

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.DriveFileMove
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.CreateNewFolder
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.Today
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Inbox
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalFloatingToolbar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.moray.todo.BuildConfig
import com.moray.todo.core.designsystem.LocalAnimatedVisibilityScope
import com.moray.todo.core.designsystem.LocalReducedMotion
import com.moray.todo.core.designsystem.LocalSharedTransitionScope
import com.moray.todo.core.designsystem.MorayHairline
import com.moray.todo.core.designsystem.MorayTheme
import com.moray.todo.core.update.MorayUpdateManager
import com.moray.todo.core.update.MorayUpdateUiState
import com.moray.todo.domain.model.Priority
import com.moray.todo.domain.model.Task
import com.moray.todo.notifications.ReminderScheduler
import com.moray.todo.ui.focus.FloatingFocusMiniBar
import com.moray.todo.ui.focus.FocusModeOverlay
import com.moray.todo.ui.screens.InboxScreen
import com.moray.todo.ui.screens.ProjectsScreen
import com.moray.todo.ui.screens.TodayScreen
import com.moray.todo.ui.screens.UpcomingScreen
import com.moray.todo.ui.sheets.ConflictResolutionBottomSheet
import com.moray.todo.ui.sheets.DailyReviewDialog
import com.moray.todo.ui.sheets.LogbookBottomSheet
import com.moray.todo.ui.sheets.ProjectEditorDialog
import com.moray.todo.ui.sheets.QuickAddBottomSheet
import com.moray.todo.ui.sheets.SearchBottomSheet
import com.moray.todo.ui.sheets.SettingsBottomSheet
import com.moray.todo.ui.sheets.TaskDetailBottomSheet
import com.moray.todo.ui.sheets.VoiceCaptureBottomSheet
import com.moray.todo.ui.sheets.WhatsNewDialog
import com.moray.todo.ui.update.MorayUpdateBanner
import com.moray.todo.ui.update.MorayUpdateBottomSheet
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(
    ExperimentalMaterial3ExpressiveApi::class,
    ExperimentalSharedTransitionApi::class,
    ExperimentalFoundationApi::class
)
@Composable
fun MorayApp(
    viewModel: MorayViewModel,
    onLaunchVoiceCapture: () -> Unit,
    onRequestNotificationPermission: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val updateState by MorayUpdateManager.state.collectAsStateWithLifecycle()
    val updateSheetOpen by MorayUpdateManager.isSheetOpen.collectAsStateWithLifecycle()
    val installerHandoffActive by MorayUpdateManager.installerHandoffActive.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    var fabMenuExpanded by remember { mutableStateOf(false) }
    var priorityMenuExpanded by remember { mutableStateOf(false) }
    var rescheduleMenuExpanded by remember { mutableStateOf(false) }
    var projectMenuExpanded by remember { mutableStateOf(false) }

    val reminderScheduler = remember(context) { ReminderScheduler(context) }
    var canScheduleExactAlarms by remember { mutableStateOf(reminderScheduler.canScheduleExactAlarms()) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        canScheduleExactAlarms = reminderScheduler.canScheduleExactAlarms()
        viewModel.syncFocusTimerOnResume()
    }

    fun openExactAlarmSettings() {
        val intent = reminderScheduler.createExactAlarmSettingsIntent()
        if (intent != null) {
            runCatching { context.startActivity(intent) }
                .onFailure {
                    viewModel.emitSnackbar("Não foi possível abrir os ajustes de alarmes exatos")
                }
        }
    }

    val todayListState = rememberLazyListState()
    val inboxListState = rememberLazyListState()
    val upcomingListState = rememberLazyListState()
    val projectsListState = rememberLazyListState()

    var lastEditedTaskSnapshot by remember { mutableStateOf<Task?>(null) }
    LaunchedEffect(state.editingTask) {
        if (state.editingTask != null) {
            lastEditedTaskSnapshot = state.editingTask
        }
    }

    // Storage Access Framework: Exportar backup JSON
    val exportBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        coroutineScope.launch {
            runCatching {
                val export = viewModel.generateBackupJson()
                withContext(Dispatchers.IO) {
                    context.contentResolver.openOutputStream(uri)?.use { stream ->
                        stream.write(export.json.toByteArray(Charsets.UTF_8))
                        stream.flush()
                    } ?: error("Não foi possível abrir o arquivo selecionado")
                }
                export
            }.onSuccess { export ->
                viewModel.setShowSettings(false)
                viewModel.emitSnackbar(
                    "Backup salvo: ${export.projectsCount} projeto(s) e ${export.tasksCount} tarefa(s)"
                )
            }.onFailure { err ->
                viewModel.emitSnackbar("Erro ao exportar backup: ${err.message ?: "tente novamente"}")
            }
        }
    }

    // Storage Access Framework: Restaurar backup JSON
    val importBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        coroutineScope.launch {
            runCatching {
                withContext(Dispatchers.IO) {
                    context.contentResolver.openInputStream(uri)?.use { stream ->
                        stream.bufferedReader(Charsets.UTF_8).readText()
                    } ?: error("Não foi possível ler o arquivo selecionado")
                }
            }.onSuccess { json ->
                viewModel.restoreBackupJson(json)
            }.onFailure { err ->
                viewModel.emitSnackbar("Erro ao ler arquivo: ${err.message ?: "tente novamente"}")
            }
        }
    }

    LaunchedEffect(Unit) {
        viewModel.snackbarEvents.collect { event ->
            val result = snackbarHostState.showSnackbar(
                message = event.message,
                actionLabel = event.undoLabel,
                duration = SnackbarDuration.Short
            )
            if (result == SnackbarResult.ActionPerformed) {
                event.undoAction?.invoke()
            }
        }
    }

    // Back preditivo amigável para voltar da visão de projeto/filtro inteligente ou minimizar foco
    BackHandler(
        enabled = state.selectedTab == MorayTab.PROJECTS &&
            (state.selectedProjectId != null || state.selectedSmartListId != null) &&
            state.editingTask == null
    ) {
        if (state.selectedSmartListId != null) {
            viewModel.openSmartList(null)
        } else {
            viewModel.openProject(null)
        }
    }

    BackHandler(enabled = fabMenuExpanded && state.editingTask == null) {
        fabMenuExpanded = false
    }

    BackHandler(enabled = state.isSelectionMode && state.editingTask == null) {
        viewModel.clearSelection()
    }

    BackHandler(enabled = state.focusSession.active && !state.focusSession.minimized) {
        viewModel.minimizeFocus(true)
    }

    MorayTheme(
        themeMode = state.preferences.themeMode,
        dynamicColor = state.preferences.dynamicColor,
        palette = state.preferences.palette,
        reducedMotionOverride = state.preferences.reducedMotion
    ) {
        val reducedMotion = LocalReducedMotion.current
        val motionScheme = MaterialTheme.motionScheme

        SharedTransitionLayout {
            CompositionLocalProvider(LocalSharedTransitionScope provides this) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.surfaceContainerLow)
                ) {
                    // Transição opaca M3 Expressive entre lista e detalhe da tarefa (zero flash branco)
                    AnimatedContent(
                        targetState = state.editingTask?.id,
                        transitionSpec = {
                            val openingDetail = targetState != null
                            val transform = when {
                                reducedMotion && openingDetail ->
                                    fadeIn(tween(150)) togetherWith ExitTransition.KeepUntilTransitionsFinished
                                reducedMotion ->
                                    EnterTransition.None togetherWith fadeOut(tween(120))
                                openingDetail ->
                                    (fadeIn(motionScheme.fastEffectsSpec()) +
                                        slideInVertically(
                                            animationSpec = motionScheme.defaultSpatialSpec(),
                                            initialOffsetY = { it / 16 }
                                        ) +
                                        scaleIn(
                                            animationSpec = motionScheme.defaultSpatialSpec(),
                                            initialScale = 0.97f
                                        )) togetherWith ExitTransition.KeepUntilTransitionsFinished
                                else ->
                                    EnterTransition.None togetherWith
                                        (fadeOut(motionScheme.fastEffectsSpec()) +
                                            slideOutVertically(
                                                animationSpec = motionScheme.fastSpatialSpec(),
                                                targetOffsetY = { it / 16 }
                                            ) +
                                            scaleOut(
                                                animationSpec = motionScheme.fastSpatialSpec(),
                                                targetScale = 0.97f
                                            ))
                            }
                            transform.apply {
                                targetContentZIndex = if (openingDetail) 1f else 0f
                            }
                        },
                        label = "TaskDetailTransition"
                    ) { targetTaskId ->
                        if (targetTaskId == null) {
                                Scaffold(
                                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                                    topBar = {
                                        val showBanner = !updateSheetOpen &&
                                            !installerHandoffActive &&
                                            state.editingTask == null &&
                                            !(state.focusSession.active && !state.focusSession.minimized) &&
                                            updateState.isBannerVisible
                                        if (showBanner) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .statusBarsPadding()
                                                    .padding(horizontal = 16.dp, vertical = 6.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                MorayUpdateBanner(
                                                    state = updateState,
                                                    visible = true,
                                                    onOpenSheet = { MorayUpdateManager.openUpdateSheet() },
                                                    onInstallNow = { MorayUpdateManager.installDownloadedApk(context) },
                                                    onDismissBanner = { MorayUpdateManager.dismissBannerForCurrentRelease(context) }
                                                )
                                            }
                                        }
                                    },
                                    snackbarHost = {
                                        SnackbarHost(
                                            hostState = snackbarHostState,
                                            modifier = Modifier.padding(end = if (!state.isSelectionMode) 76.dp else 0.dp)
                                        )
                                    },
                                    bottomBar = {
                                        Column(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            if (!state.isSelectionMode) {
                                                FloatingFocusMiniBar(
                                                    session = state.focusSession,
                                                    onExpand = { viewModel.minimizeFocus(false) },
                                                    onToggleRunning = { viewModel.toggleFocusRunning() },
                                                    onStop = { viewModel.stopFocus() }
                                                )

                                                MorayHairline()
                                                NavigationBar(
                                                    containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                                                    tonalElevation = 0.dp
                                                ) {
                                                    MorayTab.entries.forEach { tab ->
                                                        val isSelected = state.selectedTab == tab
                                                        val icon = when (tab) {
                                                            MorayTab.TODAY -> if (isSelected) Icons.Rounded.Today else Icons.Outlined.Today
                                                            MorayTab.INBOX -> if (isSelected) Icons.Rounded.Inbox else Icons.Outlined.Inbox
                                                            MorayTab.UPCOMING -> if (isSelected) Icons.Rounded.CalendarMonth else Icons.Outlined.CalendarMonth
                                                            MorayTab.PROJECTS -> if (isSelected) Icons.Rounded.Folder else Icons.Outlined.Folder
                                                        }
                                                        val badgeCount = when (tab) {
                                                            MorayTab.TODAY -> state.todayActiveTasks.size + state.overdueTasks.size
                                                            MorayTab.INBOX -> state.inboxTasks.size
                                                            else -> 0
                                                        }
                                                        NavigationBarItem(
                                                            selected = isSelected,
                                                            onClick = {
                                                                fabMenuExpanded = false
                                                                viewModel.selectTab(tab)
                                                            },
                                                            colors = NavigationBarItemDefaults.colors(
                                                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                                                selectedTextColor = MaterialTheme.colorScheme.onSurface,
                                                                indicatorColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                                                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                                            ),
                                                            icon = {
                                                                BadgedBox(
                                                                    badge = {
                                                                        if (badgeCount > 0) {
                                                                            Badge(
                                                                                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                                                                contentColor = MaterialTheme.colorScheme.onSurface,
                                                                                modifier = Modifier
                                                                                    .offset(x = 6.dp, y = (-3).dp)
                                                                                    .border(
                                                                                        width = 1.5.dp,
                                                                                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                                                                                        shape = CircleShape
                                                                                    )
                                                                            ) {
                                                                                Text(
                                                                                    text = "$badgeCount",
                                                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                                                        fontFeatureSettings = "tnum"
                                                                                    )
                                                                                )
                                                                            }
                                                                        }
                                                                    }
                                                                ) {
                                                                    Icon(icon, contentDescription = tab.labelPt)
                                                                }
                                                            },
                                                            label = { Text(tab.labelPt) }
                                                        )
                                                    }
                                                }
                                            } else {
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .navigationBarsPadding()
                                                        .padding(vertical = 12.dp),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    HorizontalFloatingToolbar(expanded = true) {
                                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                                            IconButton(onClick = { viewModel.clearSelection() }) {
                                                                Icon(Icons.Outlined.Close, contentDescription = "Cancelar seleção")
                                                            }
                                                            Text(
                                                                text = "${state.selectedTaskIds.size}",
                                                                style = MaterialTheme.typography.titleMedium.copy(
                                                                    fontFeatureSettings = "tnum"
                                                                ),
                                                                modifier = Modifier.padding(horizontal = 4.dp)
                                                            )
                                                            Spacer(Modifier.width(2.dp))
                                                            IconButton(onClick = { viewModel.batchCompleteSelected() }) {
                                                                Icon(
                                                                    Icons.Outlined.CheckCircle,
                                                                    contentDescription = "Concluir selecionadas",
                                                                    tint = MaterialTheme.colorScheme.primary
                                                                )
                                                            }
                                                            Box {
                                                                IconButton(onClick = { rescheduleMenuExpanded = true }) {
                                                                    Icon(Icons.Outlined.CalendarMonth, contentDescription = "Reagendar selecionadas")
                                                                }
                                                                DropdownMenu(
                                                                    expanded = rescheduleMenuExpanded,
                                                                    onDismissRequest = { rescheduleMenuExpanded = false }
                                                                ) {
                                                                    DropdownMenuItem(
                                                                        text = { Text("Hoje") },
                                                                        onClick = {
                                                                            rescheduleMenuExpanded = false
                                                                            viewModel.batchRescheduleSelected(state.today)
                                                                        }
                                                                    )
                                                                    DropdownMenuItem(
                                                                        text = { Text("Amanhã") },
                                                                        onClick = {
                                                                            rescheduleMenuExpanded = false
                                                                            viewModel.batchRescheduleSelected(state.today.plusDays(1))
                                                                        }
                                                                    )
                                                                    val daysUntilMon = ((8 - state.today.dayOfWeek.value) % 7).let { if (it == 0) 7 else it }
                                                                    DropdownMenuItem(
                                                                        text = { Text("Próxima segunda") },
                                                                        onClick = {
                                                                            rescheduleMenuExpanded = false
                                                                            viewModel.batchRescheduleSelected(state.today.plusDays(daysUntilMon.toLong()))
                                                                        }
                                                                    )
                                                                }
                                                            }
                                                            Box {
                                                                IconButton(onClick = { projectMenuExpanded = true }) {
                                                                    Icon(Icons.AutoMirrored.Outlined.DriveFileMove, contentDescription = "Mover para projeto")
                                                                }
                                                                DropdownMenu(
                                                                    expanded = projectMenuExpanded,
                                                                    onDismissRequest = { projectMenuExpanded = false }
                                                                ) {
                                                                    DropdownMenuItem(
                                                                        text = { Text("Sem projeto (Inbox)") },
                                                                        onClick = {
                                                                            projectMenuExpanded = false
                                                                            viewModel.batchMoveSelectedToProject(null)
                                                                        }
                                                                    )
                                                                    state.projects.forEach { proj ->
                                                                        DropdownMenuItem(
                                                                            text = { Text(proj.name) },
                                                                            onClick = {
                                                                                projectMenuExpanded = false
                                                                                viewModel.batchMoveSelectedToProject(proj.id)
                                                                            }
                                                                        )
                                                                    }
                                                                }
                                                            }
                                                            if (state.selectedTaskIds.size == 1) {
                                                                val singleSelected = state.tasks.firstOrNull {
                                                                    it.id == state.selectedTaskIds.first() && !it.isCompleted
                                                                }
                                                                if (singleSelected != null) {
                                                                    IconButton(
                                                                        onClick = {
                                                                            viewModel.clearSelection()
                                                                            viewModel.startFocus(singleSelected)
                                                                        }
                                                                    ) {
                                                                        Icon(Icons.Outlined.Timer, contentDescription = "Focar nesta tarefa")
                                                                    }
                                                                }
                                                            }
                                                            Box {
                                                                IconButton(onClick = { priorityMenuExpanded = true }) {
                                                                    Icon(Icons.Outlined.Flag, contentDescription = "Definir prioridade")
                                                                }
                                                                DropdownMenu(
                                                                    expanded = priorityMenuExpanded,
                                                                    onDismissRequest = { priorityMenuExpanded = false }
                                                                ) {
                                                                    Priority.entries.forEach { p ->
                                                                        DropdownMenuItem(
                                                                            text = { Text("Prioridade: ${p.labelPt}") },
                                                                            onClick = {
                                                                                priorityMenuExpanded = false
                                                                                viewModel.batchSetPrioritySelected(p)
                                                                            }
                                                                        )
                                                                    }
                                                                }
                                                            }
                                                            IconButton(onClick = { viewModel.batchDeleteSelected() }) {
                                                                Icon(
                                                                    Icons.Outlined.DeleteOutline,
                                                                    contentDescription = "Excluir selecionadas",
                                                                    tint = MaterialTheme.colorScheme.error
                                                                )
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                ) { innerPadding ->
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(innerPadding)
                                    ) {
                                        AnimatedContent(
                                            targetState = state.selectedTab,
                                            transitionSpec = {
                                                if (reducedMotion) {
                                                    EnterTransition.None togetherWith ExitTransition.None
                                                } else {
                                                    fadeIn(tween(150)) togetherWith fadeOut(tween(120))
                                                }
                                            },
                                            modifier = Modifier.fillMaxSize(),
                                            label = "MainTabTransition"
                                        ) { tab ->
                                            when (tab) {
                                                MorayTab.TODAY -> TodayScreen(
                                                    state = state,
                                                    onSetViewMode = viewModel::setTodayViewMode,
                                                    onSetSortOption = viewModel::setTodaySortOption,
                                                    onOpenLogbook = { viewModel.setShowLogbook(true) },
                                                    onOpenSearch = { viewModel.setShowSearch(true) },
                                                    onOpenSettings = { viewModel.setShowSettings(true) },
                                                    onOpenDailyReview = { viewModel.setShowDailyReview(true) },
                                                    onOpenQuickAdd = { viewModel.openQuickAdd() },
                                                    onRescheduleAllOverdue = viewModel::rescheduleAllOverdueToToday,
                                                    onToggleShowCompleted = viewModel::setShowCompletedToday,
                                                    onToggleComplete = viewModel::toggleTaskCompletion,
                                                    onSnoozeTomorrow = viewModel::snoozeTaskToTomorrow,
                                                    onTaskClick = { task ->
                                                        if (state.isSelectionMode) {
                                                            viewModel.toggleTaskSelection(task.id)
                                                        } else {
                                                            viewModel.openTaskDetail(task.id)
                                                        }
                                                    },
                                                    onTaskLongClick = { viewModel.toggleTaskSelection(it.id) },
                                                    onStartFocus = { viewModel.startFocus(it) },
                                                    onSelectTimelineDate = viewModel::setSelectedTimelineDate,
                                                    onOpenConflictSheet = { viewModel.setShowConflictSheet(true) },
                                                    listState = todayListState
                                                )

                                                MorayTab.INBOX -> InboxScreen(
                                                    state = state,
                                                    onOpenQuickAdd = { viewModel.openQuickAdd() },
                                                    onToggleComplete = viewModel::toggleTaskCompletion,
                                                    onRescheduleTo = { task, date -> viewModel.rescheduleTaskTo(task, date) },
                                                    onTaskClick = { task ->
                                                        if (state.isSelectionMode) {
                                                            viewModel.toggleTaskSelection(task.id)
                                                        } else {
                                                            viewModel.openTaskDetail(task.id)
                                                        }
                                                    },
                                                    onTaskLongClick = { viewModel.toggleTaskSelection(it.id) },
                                                    onStartFocus = { viewModel.startFocus(it) },
                                                    listState = inboxListState
                                                )

                                                MorayTab.UPCOMING -> UpcomingScreen(
                                                    state = state,
                                                    onOpenQuickAdd = { viewModel.openQuickAdd() },
                                                    onToggleComplete = viewModel::toggleTaskCompletion,
                                                    onSnoozeTomorrow = viewModel::snoozeTaskToTomorrow,
                                                    onTaskClick = { task ->
                                                        if (state.isSelectionMode) {
                                                            viewModel.toggleTaskSelection(task.id)
                                                        } else {
                                                            viewModel.openTaskDetail(task.id)
                                                        }
                                                    },
                                                    onTaskLongClick = { viewModel.toggleTaskSelection(it.id) },
                                                    onStartFocus = { viewModel.startFocus(it) },
                                                    listState = upcomingListState
                                                )

                                                MorayTab.PROJECTS -> ProjectsScreen(
                                                    state = state,
                                                    onOpenProject = viewModel::openProject,
                                                    onOpenSmartList = viewModel::openSmartList,
                                                    onRenameSmartList = viewModel::renameCustomSmartList,
                                                    onDeleteSmartList = viewModel::deleteCustomSmartList,
                                                    onOpenSearch = { viewModel.setShowSearch(true) },
                                                    onCreateProject = { viewModel.openProjectEditor(null) },
                                                    onEditProject = { viewModel.openProjectEditor(it) },
                                                    onSetProjectViewMode = viewModel::setProjectViewMode,
                                                    onSetProjectSortOption = viewModel::setProjectSortOption,
                                                    onMoveTaskToSection = viewModel::moveTaskToSection,
                                                    onQuickAddInProject = { viewModel.openQuickAdd(projectId = it) },
                                                    onToggleComplete = viewModel::toggleTaskCompletion,
                                                    onSnoozeTomorrow = viewModel::snoozeTaskToTomorrow,
                                                    onTaskClick = { task ->
                                                        if (state.isSelectionMode) {
                                                            viewModel.toggleTaskSelection(task.id)
                                                        } else {
                                                            viewModel.openTaskDetail(task.id)
                                                        }
                                                    },
                                                    onTaskLongClick = { viewModel.toggleTaskSelection(it.id) },
                                                    onStartFocus = { viewModel.startFocus(it) },
                                                    listState = projectsListState
                                                )
                                            }
                                        }

                                        // FAB Primário de 1 Toque (Things 3 Pattern):
                                        // Toque simples = Nova tarefa imediata; Long-press = menu rápido (Voz, Modo Foco, Novo projeto)
                                        if (!state.isSelectionMode) {
                                            if (fabMenuExpanded) {
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxSize()
                                                        .background(MaterialTheme.colorScheme.scrim.copy(alpha = 0.24f))
                                                        .clickable { fabMenuExpanded = false }
                                                )
                                            }
                                            Column(
                                                horizontalAlignment = Alignment.End,
                                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                                modifier = Modifier
                                                    .align(Alignment.BottomEnd)
                                                    .padding(end = 16.dp, bottom = 16.dp)
                                            ) {
                                                AnimatedVisibility(
                                                    visible = fabMenuExpanded,
                                                    enter = fadeIn(tween(140)) + slideInVertically { it / 3 },
                                                    exit = fadeOut(tween(100)) + slideOutVertically { it / 3 }
                                                ) {
                                                    Column(
                                                        horizontalAlignment = Alignment.End,
                                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                                    ) {
                                                        QuickFabMenuPill(
                                                            label = "Ditar por voz",
                                                            icon = Icons.Outlined.Mic,
                                                            onClick = {
                                                                fabMenuExpanded = false
                                                                viewModel.setShowVoiceSheet(true)
                                                            }
                                                        )
                                                        QuickFabMenuPill(
                                                            label = "Modo Foco",
                                                            icon = Icons.Outlined.Timer,
                                                            onClick = {
                                                                fabMenuExpanded = false
                                                                viewModel.startFocus()
                                                            }
                                                        )
                                                        QuickFabMenuPill(
                                                            label = "Novo projeto",
                                                            icon = Icons.Outlined.CreateNewFolder,
                                                            onClick = {
                                                                fabMenuExpanded = false
                                                                viewModel.openProjectEditor(null)
                                                            }
                                                        )
                                                    }
                                                }

                                                Surface(
                                                    shape = RoundedCornerShape(18.dp),
                                                    color = MaterialTheme.colorScheme.primary,
                                                    contentColor = MaterialTheme.colorScheme.onPrimary,
                                                    shadowElevation = 4.dp,
                                                    modifier = Modifier
                                                        .size(56.dp)
                                                        .clip(RoundedCornerShape(18.dp))
                                                        .combinedClickable(
                                                            role = Role.Button,
                                                            onClickLabel = "Nova tarefa",
                                                            onLongClickLabel = "Abrir ações rápidas (Voz, Foco, Novo projeto)",
                                                            onClick = {
                                                                if (fabMenuExpanded) {
                                                                    fabMenuExpanded = false
                                                                } else {
                                                                    viewModel.openQuickAdd(projectId = state.selectedProjectId)
                                                                }
                                                            },
                                                            onLongClick = {
                                                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                                                fabMenuExpanded = !fabMenuExpanded
                                                            }
                                                        )
                                                ) {
                                                    Box(contentAlignment = Alignment.Center) {
                                                        Icon(
                                                            imageVector = if (fabMenuExpanded) Icons.Outlined.Close else Icons.Outlined.Add,
                                                            contentDescription = if (fabMenuExpanded) "Fechar menu rápido" else "Nova tarefa",
                                                            tint = MaterialTheme.colorScheme.onPrimary
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            } else {
                                val taskToRender = state.tasks.firstOrNull { it.id == targetTaskId }
                                    ?: lastEditedTaskSnapshot
                                if (taskToRender != null) {
                                    TaskDetailBottomSheet(
                                        task = taskToRender,
                                        projects = state.projects,
                                        availableTags = state.availableTags,
                                        today = state.today,
                                        canScheduleExactAlarms = canScheduleExactAlarms,
                                        onDismiss = viewModel::closeTaskDetail,
                                        onSave = viewModel::saveTask,
                                        onDuplicate = viewModel::duplicateTask,
                                        onDelete = viewModel::deleteTask,
                                        onStartFocus = { viewModel.startFocus(it) },
                                        onRequestNotificationPermission = onRequestNotificationPermission,
                                        onOpenExactAlarmSettings = ::openExactAlarmSettings
                                    )
                                }
                            }
                    }

                    // Overlay de Modo Foco em tela cheia com transição sharedBounds ↔ FloatingFocusMiniBar
                    AnimatedVisibility(
                        visible = state.focusSession.active && !state.focusSession.minimized,
                        enter = if (reducedMotion) {
                            fadeIn(tween(150))
                        } else {
                            fadeIn(motionScheme.defaultEffectsSpec())
                        },
                        exit = if (reducedMotion) {
                            fadeOut(tween(120))
                        } else {
                            fadeOut(motionScheme.defaultEffectsSpec())
                        }
                    ) {
                        CompositionLocalProvider(LocalAnimatedVisibilityScope provides this) {
                            val linkedTask = state.focusSession.taskId?.let { id ->
                                state.tasks.firstOrNull { it.id == id }
                            }
                            FocusModeOverlay(
                                session = state.focusSession,
                                linkedTask = linkedTask,
                                onToggleRunning = viewModel::toggleFocusRunning,
                                onSelectPresetMinutes = viewModel::setFocusDurationPreset,
                                onToggleSubtask = viewModel::toggleSubtask,
                                onCompleteLinkedTask = viewModel::toggleTaskCompletion,
                                onMinimize = { viewModel.minimizeFocus(true) },
                                onStop = viewModel::stopFocus
                            )
                        }
                    }

                    // Bottom Sheets & Dialogs
                    if (state.showQuickAdd) {
                        QuickAddBottomSheet(
                            projects = state.projects,
                            initialProjectId = state.quickAddInitialProjectId,
                            initialText = state.quickAddInitialText,
                            today = state.today,
                            onDismiss = viewModel::closeQuickAdd,
                            onCreate = viewModel::createTaskFromQuickAdd
                        )
                    }

                    if (state.showProjectEditor) {
                        ProjectEditorDialog(
                            existing = state.editingProject,
                            onDismiss = viewModel::closeProjectEditor,
                            onSave = { name, area, color, shape ->
                                viewModel.saveProject(state.editingProject, name, area, color, shape)
                            },
                            onDelete = { viewModel.deleteProject(it) }
                        )
                    }

                    if (state.showDailyReview) {
                        DailyReviewDialog(
                            queue = state.reviewQueue,
                            today = state.today,
                            onMoveToday = { viewModel.rescheduleTaskTo(it, state.today) },
                            onMoveTomorrow = { viewModel.rescheduleTaskTo(it, state.today.plusDays(1)) },
                            onComplete = viewModel::toggleTaskCompletion,
                            onDismiss = { viewModel.setShowDailyReview(false) }
                        )
                    }

                    if (state.showSearch) {
                        SearchBottomSheet(
                            filter = state.searchFilter,
                            tasks = state.tasks,
                            projectsById = state.projectById,
                            availableTags = state.availableTags,
                            smartLists = state.smartLists,
                            smartListCounts = state.smartListCounts,
                            today = state.today,
                            onUpdateFilter = viewModel::updateSearchFilter,
                            onResetFilter = viewModel::resetSearchFilter,
                            onApplySmartList = viewModel::applySmartListInSearch,
                            onSaveSmartList = viewModel::saveCustomSmartList,
                            onSelectTask = { viewModel.openTaskDetail(it.id) },
                            onDismiss = { viewModel.setShowSearch(false) }
                        )
                    }

                    if (state.showLogbook && state.editingTask == null) {
                        LogbookBottomSheet(
                            weeklySummary = state.weeklySummary,
                            historyGroups = state.completedHistoryGroups,
                            oldCompletedCount = state.oldCompletedCount,
                            projectsById = state.projectById,
                            onReopenTask = viewModel::reopenCompletedTask,
                            onOpenTask = { viewModel.openTaskDetail(it.id) },
                            onClearOldCompleted = { viewModel.clearOldCompletedTasks() },
                            onDismiss = { viewModel.setShowLogbook(false) }
                        )
                    }

                    if (state.showSettings) {
                        SettingsBottomSheet(
                            preferences = state.preferences,
                            canScheduleExactAlarms = canScheduleExactAlarms,
                            updateState = updateState,
                            onCheckForUpdates = {
                                viewModel.setShowSettings(false)
                                MorayUpdateManager.checkForUpdates(context, force = true)
                                MorayUpdateManager.openUpdateSheet()
                            },
                            onSetThemeMode = viewModel::setThemeMode,
                            onSetDynamicColor = viewModel::setDynamicColor,
                            onSetPalette = viewModel::setPalette,
                            onSetReducedMotion = viewModel::setReducedMotion,
                            onSetDefaultFocusMinutes = viewModel::setDefaultFocusMinutes,
                            onOpenExactAlarmSettings = ::openExactAlarmSettings,
                            onExportBackup = {
                                exportBackupLauncher.launch("moray-backup-${state.today}.json")
                            },
                            onImportBackup = {
                                importBackupLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                            },
                            onClearAllData = viewModel::clearAllData,
                            onOpenLogbook = {
                                viewModel.setShowSettings(false)
                                viewModel.setShowLogbook(true)
                            },
                            onOpenWhatsNew = { viewModel.setShowWhatsNew(true) },
                            onDismiss = { viewModel.setShowSettings(false) }
                        )
                    }

                    if (updateSheetOpen && !installerHandoffActive && updateState !is MorayUpdateUiState.Idle) {
                        MorayUpdateBottomSheet(
                            state = updateState,
                            onDismiss = { MorayUpdateManager.closeUpdateSheet() }
                        )
                    }

                    if (state.showWhatsNew) {
                        WhatsNewDialog(
                            versionName = BuildConfig.VERSION_NAME,
                            onDismiss = { viewModel.setShowWhatsNew(false) }
                        )
                    }

                    if (state.showVoiceSheet) {
                        VoiceCaptureBottomSheet(
                            projects = state.projects,
                            today = state.today,
                            onFallbackSystemVoice = onLaunchVoiceCapture,
                            onDismiss = { viewModel.setShowVoiceSheet(false) },
                            onConfirmTask = { rawText, date, time, deadline, priority, projectId ->
                                viewModel.createTaskFromQuickAdd(
                                    rawText = rawText,
                                    overrideDate = date,
                                    overrideTime = time,
                                    overrideDeadline = deadline,
                                    overridePriority = priority,
                                    overrideProjectId = projectId
                                )
                            }
                        )
                    }

                    if (state.showConflictSheet) {
                        ConflictResolutionBottomSheet(
                            pendingCount = state.pendingSyncTaskIds.size,
                            conflicts = state.syncConflicts,
                            today = state.today,
                            onResolveConflict = viewModel::resolveSyncConflict,
                            onExportNow = {
                                exportBackupLauncher.launch("moray-backup-${state.today}.json")
                            },
                            onImportMerge = {
                                importBackupLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                            },
                            onDismiss = { viewModel.setShowConflictSheet(false) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickFabMenuPill(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        contentColor = MaterialTheme.colorScheme.onSurface,
        shadowElevation = 3.dp,
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}
