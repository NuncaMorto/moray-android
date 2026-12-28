package com.moray.todo.ui.sheets

import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.FileUpload
import androidx.compose.material.icons.outlined.FilterList
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.FolderOff
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Keyboard
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Repeat
import androidx.compose.material.icons.outlined.Restore
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material.icons.outlined.Tag
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SplitButtonDefaults
import androidx.compose.material3.SplitButtonLayout
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimeInput
import androidx.compose.material3.TimePicker
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.moray.todo.BuildConfig
import com.moray.todo.core.designsystem.ExpressiveTaskCheckbox
import com.moray.todo.core.designsystem.LocalReducedMotion
import com.moray.todo.core.designsystem.MarkdownNotesView
import com.moray.todo.core.designsystem.MorayHairline
import com.moray.todo.core.designsystem.MoraySegmentedButtonGroup
import com.moray.todo.core.designsystem.ProjectAccentSwatches
import com.moray.todo.core.designsystem.ProjectAccentSwatchesDark
import com.moray.todo.core.designsystem.ProjectShapeBadge
import com.moray.todo.core.designsystem.formatDurationPt
import com.moray.todo.core.designsystem.formatShortDatePt
import com.moray.todo.core.designsystem.formatTimePt
import com.moray.todo.core.designsystem.projectAccentColor
import com.moray.todo.core.update.MorayUpdateManager
import com.moray.todo.core.update.MorayUpdateUiState
import com.moray.todo.domain.model.AppThemePalette
import com.moray.todo.domain.model.Priority
import com.moray.todo.domain.model.Project
import com.moray.todo.domain.model.ProjectShapeToken
import com.moray.todo.domain.model.RecurrenceBasis
import com.moray.todo.domain.model.RecurrenceFrequency
import com.moray.todo.domain.model.RecurrenceRule
import com.moray.todo.domain.model.Subtask
import com.moray.todo.domain.model.Task
import com.moray.todo.domain.model.ThemeMode
import com.moray.todo.domain.model.TimeBucket
import com.moray.todo.domain.model.UserPreferences
import com.moray.todo.domain.nlp.PortugueseTaskNlpParser
import com.moray.todo.domain.query.SmartList
import com.moray.todo.domain.query.SmartListEngine
import com.moray.todo.domain.query.TaskQueryEngine
import com.moray.todo.domain.query.TaskSearchFilter
import com.moray.todo.domain.release.ReleaseNotesCatalog
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneOffset
import java.util.UUID

private enum class DetailAccordionSection {
    SCHEDULE,
    DEADLINE_RECURRENCE,
    ORGANIZATION
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MorayDatePickerDialog(
    title: String,
    initialDate: LocalDate?,
    onDateSelected: (LocalDate) -> Unit,
    onClear: (() -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val initialMillis = remember(initialDate) {
        initialDate?.atStartOfDay(ZoneOffset.UTC)?.toInstant()?.toEpochMilli()
    }
    val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)
    val today = remember { LocalDate.now() }
    val nextMonday = remember(today) {
        val daysUntilMon = ((8 - today.dayOfWeek.value) % 7).let { if (it == 0) 7 else it }
        today.plusDays(daysUntilMon.toLong())
    }
    val nextSaturday = remember(today) {
        val daysUntilSat = ((6 - today.dayOfWeek.value + 7) % 7).let { if (it == 0) 7 else it }
        today.plusDays(daysUntilSat.toLong())
    }
    val quickPresets = remember(today) {
        listOf(
            "Hoje" to today,
            "Amanhã" to today.plusDays(1),
            "Próx. seg" to nextMonday,
            "Sábado" to nextSaturday
        )
    }

    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(
                enabled = datePickerState.selectedDateMillis != null,
                onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        val picked = Instant.ofEpochMilli(millis)
                            .atZone(ZoneOffset.UTC)
                            .toLocalDate()
                        onDateSelected(picked)
                    }
                    onDismiss()
                }
            ) {
                Text("Confirmar")
            }
        },
        dismissButton = {
            Row {
                if (onClear != null && initialDate != null) {
                    TextButton(
                        onClick = {
                            onClear()
                            onDismiss()
                        }
                    ) {
                        Text("Limpar")
                    }
                }
                TextButton(onClick = onDismiss) {
                    Text("Cancelar")
                }
            }
        }
    ) {
        DatePicker(
            state = datePickerState,
            showModeToggle = false,
            title = {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(start = 24.dp, end = 12.dp, top = 14.dp, bottom = 4.dp)
                )
            },
            headline = {
                // Smart Picker: 4 presets rápidos de 1 toque no lugar da headline gigante do DatePicker
                // (garante zero compressão da grade mensal inclusive em telas compactas API 29)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    quickPresets.forEach { (label, presetDate) ->
                        val isPicked = datePickerState.selectedDateMillis?.let { millis ->
                            Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate() == presetDate
                        } ?: (initialDate == presetDate)
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isPicked) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerLowest
                            },
                            border = BorderStroke(
                                width = 0.75.dp,
                                color = if (isPicked) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.outlineVariant
                                }
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .clickable {
                                    onDateSelected(presetDate)
                                    onDismiss()
                                }
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = if (isPicked) FontWeight.SemiBold else FontWeight.Medium
                                    ),
                                    color = if (isPicked) {
                                        MaterialTheme.colorScheme.onPrimary
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    },
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MorayTimePickerDialog(
    title: String = "Horário do lembrete",
    initialTime: LocalTime?,
    onTimeSelected: (LocalTime) -> Unit,
    onClear: (() -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val defaultTime = initialTime ?: LocalTime.of(9, 0)
    val timePickerState = rememberTimePickerState(
        initialHour = defaultTime.hour,
        initialMinute = defaultTime.minute,
        is24Hour = true
    )
    var useKeyboardInput by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = title, style = MaterialTheme.typography.titleLarge)
                IconButton(onClick = { useKeyboardInput = !useKeyboardInput }) {
                    Icon(
                        imageVector = if (useKeyboardInput) Icons.Outlined.Schedule else Icons.Outlined.Keyboard,
                        contentDescription = if (useKeyboardInput) "Usar relógio" else "Digitar horário"
                    )
                }
            }
        },
        text = {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                if (useKeyboardInput) {
                    TimeInput(state = timePickerState)
                } else {
                    TimePicker(state = timePickerState)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onTimeSelected(LocalTime.of(timePickerState.hour, timePickerState.minute))
                    onDismiss()
                }
            ) {
                Text("Confirmar")
            }
        },
        dismissButton = {
            Row {
                if (onClear != null && initialTime != null) {
                    TextButton(
                        onClick = {
                            onClear()
                            onDismiss()
                        }
                    ) {
                        Text("Limpar")
                    }
                }
                TextButton(onClick = onDismiss) {
                    Text("Cancelar")
                }
            }
        }
    )
}

@OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalMaterial3ExpressiveApi::class
)
@Composable
fun QuickAddBottomSheet(
    projects: List<Project>,
    initialProjectId: String?,
    initialText: String,
    today: LocalDate,
    onDismiss: () -> Unit,
    onCreate: (
        rawText: String,
        overrideDate: LocalDate?,
        overrideTime: LocalTime?,
        overrideDeadline: LocalDate?,
        overridePriority: Priority?,
        overrideProjectId: String?,
        forceInbox: Boolean
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val focusRequester = remember { FocusRequester() }
    var text by remember(initialText) { mutableStateOf(initialText) }
    var selectedDate by remember { mutableStateOf<LocalDate?>(null) }
    var selectedTime by remember { mutableStateOf<LocalTime?>(null) }
    var selectedDeadline by remember { mutableStateOf<LocalDate?>(null) }
    var selectedPriority by remember { mutableStateOf(Priority.NONE) }
    var selectedProjectId by remember(initialProjectId) { mutableStateOf(initialProjectId) }
    var splitMenuExpanded by remember { mutableStateOf(false) }

    var showScheduledDatePicker by remember { mutableStateOf(false) }
    var showDeadlineDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }

    val parsed = remember(text, today) { PortugueseTaskNlpParser.parse(text, today) }
    val canSave = parsed.cleanTitle.isNotBlank()
    val isCustomScheduledDate = selectedDate != null &&
        selectedDate != today &&
        selectedDate != today.plusDays(1)

    LaunchedEffect(Unit) {
        runCatching { focusRequester.requestFocus() }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .navigationBarsPadding()
                .padding(vertical = 8.dp)
        ) {
            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                Text(
                    text = "Captura rápida",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(10.dp))

                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    placeholder = { Text("Ex.: Pagar boleto amanhã às 14h #Casa !alta ~15m") },
                    singleLine = false,
                    maxLines = 3,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(focusRequester)
                )

                // Preview editorial do parser NLP + overrides de chips
                val effectiveScheduledDate = selectedDate ?: parsed.scheduledDate
                val effectiveTime = selectedTime ?: parsed.scheduledTime
                val effectiveDeadline = selectedDeadline ?: parsed.deadlineDate
                val effectivePriority = if (selectedPriority != Priority.NONE) selectedPriority else parsed.priority
                val effectiveProjectName = selectedProjectId?.let { id ->
                    projects.firstOrNull { it.id == id }?.name
                } ?: parsed.projectName

                val previewTokens = buildList {
                    effectiveScheduledDate?.let { add(formatShortDatePt(it, today)) }
                    effectiveTime?.let { add("às ${formatTimePt(it)}") }
                    effectiveDeadline?.let { add("Prazo ${formatShortDatePt(it, today)}") }
                    parsed.recurrenceRule?.let { add(it.toDisplayPt()) }
                    if (effectivePriority != Priority.NONE) add("Prioridade ${effectivePriority.labelPt}")
                    effectiveProjectName?.let { add("#$it") }
                    parsed.durationMinutes?.let { add(formatDurationPt(it)) }
                    parsed.tags.forEach { tag -> add("@$tag") }
                }

                if (previewTokens.isNotEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    Row(
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .padding(top = 5.dp)
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary)
                        )
                        Text(
                            text = previewTokens.joinToString("  ·  "),
                            style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                if (text.isNotBlank() && !canSave) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Adicione um título para a tarefa",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            // Atalhos táteis sangrando até a borda do sheet (scroll affordance natural)
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = selectedDate == today,
                        onClick = { selectedDate = if (selectedDate == today) null else today },
                        label = { Text("Hoje") },
                        leadingIcon = { Icon(Icons.Outlined.CalendarToday, contentDescription = null, modifier = Modifier.size(16.dp)) }
                    )
                }
                item {
                    FilterChip(
                        selected = selectedDate == today.plusDays(1),
                        onClick = {
                            val tmr = today.plusDays(1)
                            selectedDate = if (selectedDate == tmr) null else tmr
                        },
                        label = { Text("Amanhã") }
                    )
                }
                item {
                    FilterChip(
                        selected = isCustomScheduledDate,
                        onClick = { showScheduledDatePicker = true },
                        label = {
                            Text(
                                if (isCustomScheduledDate && selectedDate != null) {
                                    formatShortDatePt(selectedDate!!, today)
                                } else {
                                    "Data"
                                }
                            )
                        },
                        leadingIcon = { Icon(Icons.Outlined.CalendarMonth, contentDescription = null, modifier = Modifier.size(16.dp)) }
                    )
                }
                item {
                    FilterChip(
                        selected = selectedTime != null,
                        onClick = { showTimePicker = true },
                        label = {
                            Text(
                                selectedTime?.let { formatTimePt(it) } ?: "Horário"
                            )
                        },
                        leadingIcon = { Icon(Icons.Outlined.Alarm, contentDescription = null, modifier = Modifier.size(16.dp)) }
                    )
                }
                item {
                    FilterChip(
                        selected = selectedDeadline != null,
                        onClick = { showDeadlineDatePicker = true },
                        label = {
                            Text(
                                selectedDeadline?.let { "Prazo ${formatShortDatePt(it, today)}" } ?: "Prazo"
                            )
                        },
                        leadingIcon = { Icon(Icons.Outlined.Flag, contentDescription = null, modifier = Modifier.size(16.dp)) }
                    )
                }
                item {
                    FilterChip(
                        selected = selectedPriority == Priority.HIGH,
                        onClick = {
                            selectedPriority = if (selectedPriority == Priority.HIGH) Priority.NONE else Priority.HIGH
                        },
                        label = { Text("Alta") }
                    )
                }
                items(projects, key = { it.id }) { proj ->
                    FilterChip(
                        selected = selectedProjectId == proj.id,
                        onClick = {
                            selectedProjectId = if (selectedProjectId == proj.id) null else proj.id
                        },
                        label = { Text("#${proj.name}") }
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onDismiss) {
                    Text("Cancelar")
                }
                Spacer(Modifier.width(8.dp))

                Box {
                    SplitButtonLayout(
                        leadingButton = {
                            SplitButtonDefaults.LeadingButton(
                                enabled = canSave,
                                onClick = {
                                    onCreate(
                                        text,
                                        selectedDate,
                                        selectedTime,
                                        selectedDeadline,
                                        selectedPriority,
                                        selectedProjectId,
                                        false
                                    )
                                    onDismiss()
                                }
                            ) {
                                Text("Salvar")
                            }
                        },
                        trailingButton = {
                            SplitButtonDefaults.TrailingButton(
                                checked = splitMenuExpanded,
                                enabled = canSave,
                                onCheckedChange = { splitMenuExpanded = it }
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.KeyboardArrowDown,
                                    contentDescription = "Mais opções ao salvar"
                                )
                            }
                        }
                    )

                    DropdownMenu(
                        expanded = splitMenuExpanded,
                        onDismissRequest = { splitMenuExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Salvar e criar outra") },
                            onClick = {
                                splitMenuExpanded = false
                                onCreate(
                                    text,
                                    selectedDate,
                                    selectedTime,
                                    selectedDeadline,
                                    selectedPriority,
                                    selectedProjectId,
                                    false
                                )
                                text = ""
                                selectedDate = null
                                selectedTime = null
                                selectedDeadline = null
                                selectedPriority = Priority.NONE
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Salvar direto na Inbox") },
                            onClick = {
                                splitMenuExpanded = false
                                onCreate(text, null, null, null, selectedPriority, null, true)
                                onDismiss()
                            }
                        )
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
        }
    }

    if (showScheduledDatePicker) {
        MorayDatePickerDialog(
            title = "Quando fazer",
            initialDate = selectedDate ?: parsed.scheduledDate ?: today,
            onDateSelected = { selectedDate = it },
            onClear = { selectedDate = null },
            onDismiss = { showScheduledDatePicker = false }
        )
    }

    if (showDeadlineDatePicker) {
        MorayDatePickerDialog(
            title = "Prazo final",
            initialDate = selectedDeadline ?: parsed.deadlineDate ?: today.plusDays(3),
            onDateSelected = { selectedDeadline = it },
            onClear = { selectedDeadline = null },
            onDismiss = { showDeadlineDatePicker = false }
        )
    }

    if (showTimePicker) {
        MorayTimePickerDialog(
            title = "Horário do lembrete",
            initialTime = selectedTime ?: parsed.scheduledTime,
            onTimeSelected = { selectedTime = it },
            onClear = { selectedTime = null },
            onDismiss = { showTimePicker = false }
        )
    }
}

/**
 * Detalhe da tarefa com Progressive Disclosure editorial:
 * - Zona 1: Título sem caixa + notas Markdown direto no canvas.
 * - Zona 2: Etapas em ritmo de hairline.
 * - Zona 3: 3 acordeões colapsáveis com teaser inline (no máx. 1 expandido por vez),
 *   eliminando a parede de 40+ chips simultâneos.
 */
@OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalMaterial3ExpressiveApi::class,
    ExperimentalLayoutApi::class
)
@Composable
fun TaskDetailBottomSheet(
    task: Task,
    projects: List<Project>,
    availableTags: List<String>,
    today: LocalDate,
    canScheduleExactAlarms: Boolean,
    onDismiss: () -> Unit,
    onSave: (Task) -> Unit,
    onDuplicate: (Task) -> Unit,
    onDelete: (Task) -> Unit,
    onStartFocus: (Task) -> Unit,
    onRequestNotificationPermission: () -> Unit,
    onOpenExactAlarmSettings: () -> Unit
) {
    val reducedMotion = LocalReducedMotion.current
    val motionScheme = MaterialTheme.motionScheme

    var title by remember(task.id) { mutableStateOf(task.title) }
    var notes by remember(task.id) { mutableStateOf(task.notesMarkdown) }
    var isEditingNotes by remember(task.id) { mutableStateOf(task.notesMarkdown.isBlank()) }
    var sectionName by remember(task.id) { mutableStateOf(task.sectionName.orEmpty()) }
    var projectId by remember(task.id) { mutableStateOf(task.projectId) }
    var scheduledDate by remember(task.id) { mutableStateOf(task.scheduledDate) }
    var scheduledTime by remember(task.id) { mutableStateOf(task.scheduledTime) }
    var timeBucket by remember(task.id) { mutableStateOf(task.timeBucket) }
    var deadlineDate by remember(task.id) { mutableStateOf(task.deadlineDate) }
    var durationMinutes by remember(task.id) { mutableStateOf(task.durationMinutes) }
    var priority by remember(task.id) { mutableStateOf(task.priority) }
    var tags by remember(task.id) { mutableStateOf(task.tags) }
    var newTagInput by remember { mutableStateOf("") }
    var recurrenceRule by remember(task.id) { mutableStateOf(task.recurrenceRule) }
    var reminderEnabled by remember(task.id) { mutableStateOf(task.reminderEnabled) }
    var reminderUrgent by remember(task.id) { mutableStateOf(task.reminderUrgent) }
    var subtasks by remember(task.id) { mutableStateOf(task.subtasks) }
    var newSubtaskTitle by remember { mutableStateOf("") }
    var showSubtaskInput by remember(task.id) { mutableStateOf(task.subtasks.isNotEmpty()) }

    // 1 grupo expandido por padrão; demais colapsados com resumo inline
    var expandedSection by remember(task.id) {
        mutableStateOf<DetailAccordionSection?>(DetailAccordionSection.SCHEDULE)
    }

    var showScheduledDatePicker by remember { mutableStateOf(false) }
    var showDeadlineDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }

    fun addSubtaskFromInput() {
        val clean = newSubtaskTitle.trim()
        if (clean.isNotEmpty()) {
            subtasks = subtasks + Subtask(
                id = UUID.randomUUID().toString(),
                taskId = task.id,
                title = clean,
                sortOrder = subtasks.size
            )
            newSubtaskTitle = ""
        }
    }

    fun addTagsFromInput() {
        val parsed = TaskQueryEngine.parseTagsInput(newTagInput)
        if (parsed.isNotEmpty()) {
            val existingNorm = tags.map { TaskQueryEngine.normalizeTag(it) }.toSet()
            val toAdd = parsed.filterNot { it in existingNorm }
            if (toAdd.isNotEmpty()) {
                tags = tags + toAdd
            }
            newTagInput = ""
        }
    }

    fun buildUpdatedTask(): Task {
        val pendingSub = newSubtaskTitle.trim()
        val finalSubtasks = if (pendingSub.isNotEmpty()) {
            subtasks + Subtask(
                id = UUID.randomUUID().toString(),
                taskId = task.id,
                title = pendingSub,
                sortOrder = subtasks.size
            )
        } else {
            subtasks
        }
        val parsedNewTags = TaskQueryEngine.parseTagsInput(newTagInput)
        val existingNorm = tags.map { TaskQueryEngine.normalizeTag(it) }.toSet()
        val finalTags = tags + parsedNewTags.filterNot { it in existingNorm }

        return task.copy(
            title = title.trim().ifBlank { task.title },
            notesMarkdown = notes,
            projectId = projectId,
            sectionName = if (projectId != null) sectionName.trim().ifBlank { null } else null,
            scheduledDate = scheduledDate,
            scheduledTime = scheduledTime,
            timeBucket = timeBucket,
            deadlineDate = deadlineDate,
            durationMinutes = durationMinutes,
            priority = priority,
            tags = finalTags,
            recurrenceRule = recurrenceRule,
            reminderEnabled = reminderEnabled,
            reminderUrgent = reminderUrgent,
            subtasks = finalSubtasks
        )
    }

    BackHandler {
        onSave(buildUpdatedTask())
        onDismiss()
    }

    val presetScheduledDates = remember(today) {
        setOf(today, today.plusDays(1), today.plusDays(7))
    }
    val presetDeadlineDates = remember(today) {
        setOf(today.plusDays(2), today.plusDays(7), today.plusDays(30))
    }
    val presetReminderTimes = remember {
        listOf(
            LocalTime.of(9, 0),
            LocalTime.of(14, 0),
            LocalTime.of(18, 0),
            LocalTime.of(20, 30)
        )
    }

    val selectedProjectName = remember(projectId, projects) {
        projects.firstOrNull { it.id == projectId }?.name
    }

    val scheduleTeaser = remember(scheduledDate, timeBucket, scheduledTime, reminderEnabled, durationMinutes, today) {
        buildList {
            scheduledDate?.let { add(formatShortDatePt(it, today)) } ?: add("Sem data")
            if (timeBucket != TimeBucket.ANYTIME) add(timeBucket.labelPt)
            if (reminderEnabled && scheduledTime != null) add(formatTimePt(scheduledTime!!))
            durationMinutes?.let { add(formatDurationPt(it)) }
        }.joinToString(" · ")
    }

    val deadlineTeaser = remember(deadlineDate, recurrenceRule, today) {
        buildList {
            deadlineDate?.let { add("Prazo ${formatShortDatePt(it, today)}") } ?: add("Sem prazo")
            recurrenceRule?.let { add(it.toDisplayPt()) } ?: add("Não repetir")
        }.joinToString(" · ")
    }

    val orgTeaser = remember(selectedProjectName, priority, tags) {
        buildList {
            add(selectedProjectName?.let { "#$it" } ?: "Inbox")
            if (priority != Priority.NONE) add(priority.labelPt)
            if (tags.isNotEmpty()) add(tags.take(2).joinToString(" ") { "@$it" })
        }.joinToString(" · ")
    }

    Surface(
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
        ) {
            // Top bar limpa
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        onSave(buildUpdatedTask())
                        onDismiss()
                    }
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                        contentDescription = "Voltar e salvar"
                    )
                }
                Text(
                    text = selectedProjectName ?: "Inbox",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = { onDuplicate(buildUpdatedTask()) }) {
                    Icon(
                        imageVector = Icons.Outlined.ContentCopy,
                        contentDescription = "Duplicar tarefa",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = { onDelete(task) }) {
                    Icon(
                        Icons.Outlined.DeleteOutline,
                        contentDescription = "Excluir tarefa",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }

            MorayHairline()

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Spacer(Modifier.height(14.dp))

                // Zona 1: Título editorial sem caixa + notas Markdown
                BasicTextField(
                    value = title,
                    onValueChange = { title = it },
                    textStyle = MaterialTheme.typography.headlineMedium.copy(
                        color = MaterialTheme.colorScheme.onSurface
                    ),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    decorationBox = { inner ->
                        if (title.isEmpty()) {
                            Text(
                                text = "Título da tarefa",
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)
                            )
                        }
                        inner()
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Notas",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    TextButton(
                        onClick = { isEditingNotes = !isEditingNotes },
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Icon(
                            imageVector = if (isEditingNotes) Icons.Outlined.Visibility else Icons.Outlined.Edit,
                            contentDescription = null,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(if (isEditingNotes) "Visualizar" else "Editar")
                    }
                }

                AnimatedContent(
                    targetState = isEditingNotes,
                    transitionSpec = {
                        if (reducedMotion) {
                            fadeIn(tween(120)) togetherWith fadeOut(tween(100))
                        } else {
                            fadeIn(motionScheme.fastEffectsSpec()) togetherWith
                                fadeOut(motionScheme.fastEffectsSpec())
                        }
                    },
                    label = "NotesMarkdownMode"
                ) { editing ->
                    if (editing) {
                        OutlinedTextField(
                            value = notes,
                            onValueChange = { notes = it },
                            placeholder = { Text("Notas (suporta **negrito**, *itálico*, - listas e links)") },
                            minLines = 2,
                            maxLines = 5,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else {
                        MarkdownNotesView(
                            markdown = notes,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))
                MorayHairline()

                // Zona 2: Etapas (Subtarefas) em ritmo de hairline
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Etapas",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (subtasks.isNotEmpty()) {
                            Text(
                                text = "${subtasks.count { it.isCompleted }}/${subtasks.size}",
                                style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    subtasks.forEach { sub ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ExpressiveTaskCheckbox(
                                checked = sub.isCompleted,
                                priority = Priority.NONE,
                                onCheckedChange = {
                                    subtasks = subtasks.map {
                                        if (it.id == sub.id) it.copy(isCompleted = !it.isCompleted) else it
                                    }
                                }
                            )
                            Text(
                                text = sub.title,
                                style = MaterialTheme.typography.bodyMedium,
                                textDecoration = if (sub.isCompleted) TextDecoration.LineThrough else null,
                                color = if (sub.isCompleted) {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                },
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(onClick = { subtasks = subtasks.filterNot { it.id == sub.id } }) {
                                Icon(
                                    Icons.Outlined.DeleteOutline,
                                    contentDescription = "Remover etapa",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    if (showSubtaskInput) {
                        OutlinedTextField(
                            value = newSubtaskTitle,
                            onValueChange = { newSubtaskTitle = it },
                            placeholder = { Text("Adicionar nova etapa...") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(onDone = { addSubtaskFromInput() }),
                            trailingIcon = {
                                IconButton(
                                    enabled = newSubtaskTitle.isNotBlank(),
                                    onClick = { addSubtaskFromInput() }
                                ) {
                                    Icon(Icons.Outlined.Add, contentDescription = "Adicionar etapa")
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp)
                        )
                    } else {
                        TextButton(
                            onClick = { showSubtaskInput = true },
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Add,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text("Adicionar etapa")
                        }
                    }
                }

                MorayHairline()

                // Zona 3: Acordeão 1 — Agendamento & Lembrete (controles segmentados limpos, sem sopa de chips)
                DetailAccordionGroup(
                    title = "Agendamento & Lembrete",
                    teaser = scheduleTeaser,
                    icon = Icons.Outlined.CalendarMonth,
                    expanded = expandedSection == DetailAccordionSection.SCHEDULE,
                    onToggle = {
                        expandedSection = if (expandedSection == DetailAccordionSection.SCHEDULE) {
                            null
                        } else {
                            DetailAccordionSection.SCHEDULE
                        }
                    }
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        val dateChoice = when (scheduledDate) {
                            today -> "Hoje"
                            today.plusDays(1) -> "Amanhã"
                            today.plusDays(7) -> "+7d"
                            null -> "Livre"
                            else -> formatShortDatePt(scheduledDate!!, today)
                        }
                        val dateOptions = listOf("Hoje", "Amanhã", "+7d", if (scheduledDate != null && scheduledDate !in presetScheduledDates) dateChoice else "Outra")
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Data",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (scheduledDate != null) {
                                TextButton(
                                    onClick = {
                                        scheduledDate = null
                                        scheduledTime = null
                                        reminderEnabled = false
                                    },
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                                ) {
                                    Text("Sem data", style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                        MoraySegmentedButtonGroup(
                            options = dateOptions,
                            selected = if (scheduledDate == null) "" else dateChoice,
                            labelFor = { it },
                            onSelect = { opt ->
                                when (opt) {
                                    "Hoje" -> scheduledDate = today
                                    "Amanhã" -> scheduledDate = today.plusDays(1)
                                    "+7d" -> scheduledDate = today.plusDays(7)
                                    else -> showScheduledDatePicker = true
                                }
                            }
                        )

                        MoraySegmentedButtonGroup(
                            options = TimeBucket.entries,
                            selected = timeBucket,
                            labelFor = { bucket ->
                                when (bucket) {
                                    TimeBucket.MORNING -> "Manhã"
                                    TimeBucket.AFTERNOON -> "Tarde"
                                    TimeBucket.EVENING -> "Noite"
                                    TimeBucket.ANYTIME -> "Livre"
                                }
                            },
                            onSelect = { timeBucket = it }
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { showTimePicker = true }
                                .padding(vertical = 2.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    Icons.Outlined.Alarm,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.width(10.dp))
                                Column {
                                    Text("Lembrete exato", style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        text = scheduledTime?.let { "Tocar às ${formatTimePt(it)}" }
                                            ?: "Toque para escolher qualquer horário",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Switch(
                                checked = reminderEnabled,
                                onCheckedChange = { enabled ->
                                    reminderEnabled = enabled
                                    if (enabled) {
                                        onRequestNotificationPermission()
                                        if (scheduledTime == null) {
                                            val now = LocalTime.now()
                                            if (now.hour >= 22) {
                                                if (scheduledDate == null) scheduledDate = today.plusDays(1)
                                                scheduledTime = LocalTime.of(9, 0)
                                            } else {
                                                if (scheduledDate == null) scheduledDate = today
                                                scheduledTime = LocalTime.of((now.hour + 1).coerceAtMost(23), 0)
                                            }
                                        } else if (scheduledDate == null) {
                                            scheduledDate = today
                                        }
                                    }
                                }
                            )
                        }

                        if (reminderEnabled) {
                            val quickTimes = listOf(LocalTime.of(9, 0), LocalTime.of(14, 0), LocalTime.of(18, 0))
                            val customTimeLabel = scheduledTime
                                ?.takeIf { it !in quickTimes }
                                ?.let { formatTimePt(it) } ?: "Outro"
                            val timeOptions = listOf("09:00", "14:00", "18:00", customTimeLabel)
                            val activeTimeLabel = scheduledTime?.let { formatTimePt(it) }.orEmpty()
                            MoraySegmentedButtonGroup(
                                options = timeOptions,
                                selected = activeTimeLabel,
                                labelFor = { it },
                                onSelect = { opt ->
                                    when (opt) {
                                        "09:00" -> scheduledTime = LocalTime.of(9, 0)
                                        "14:00" -> scheduledTime = LocalTime.of(14, 0)
                                        "18:00" -> scheduledTime = LocalTime.of(18, 0)
                                        else -> showTimePicker = true
                                    }
                                }
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Alarme urgente",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Switch(
                                    checked = reminderUrgent,
                                    onCheckedChange = { reminderUrgent = it }
                                )
                            }
                        }

                        if (reminderEnabled && !canScheduleExactAlarms) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.7f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(onClick = onOpenExactAlarmSettings)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.WarningAmber,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onTertiaryContainer,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "Alarmes exatos desativados no sistema. Toque para liberar precisão máxima.",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }

                        Text(
                            text = "Duração estimada",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        MoraySegmentedButtonGroup(
                            options = listOf(null, 15, 25, 45, 60),
                            selected = durationMinutes,
                            labelFor = { mins ->
                                when (mins) {
                                    null -> "Livre"
                                    60 -> "1h"
                                    else -> "${mins}m"
                                }
                            },
                            onSelect = { durationMinutes = it }
                        )
                    }
                }

                MorayHairline()

                // Zona 3: Acordeão 2 — Prazo & Repetição
                DetailAccordionGroup(
                    title = "Prazo & Repetição",
                    teaser = deadlineTeaser,
                    icon = Icons.Outlined.Repeat,
                    expanded = expandedSection == DetailAccordionSection.DEADLINE_RECURRENCE,
                    onToggle = {
                        expandedSection = if (expandedSection == DetailAccordionSection.DEADLINE_RECURRENCE) {
                            null
                        } else {
                            DetailAccordionSection.DEADLINE_RECURRENCE
                        }
                    }
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = "Prazo final (separado de Quando fazer)",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        val isCustomDeadline = deadlineDate != null && deadlineDate !in presetDeadlineDates
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            FilterChip(
                                selected = deadlineDate == null,
                                onClick = { deadlineDate = null },
                                label = { Text("Sem prazo") }
                            )
                            FilterChip(
                                selected = deadlineDate == today.plusDays(2),
                                onClick = { deadlineDate = today.plusDays(2) },
                                label = { Text("Em 2 dias") }
                            )
                            FilterChip(
                                selected = deadlineDate == today.plusDays(7),
                                onClick = { deadlineDate = today.plusDays(7) },
                                label = { Text("Em 7 dias") }
                            )
                            FilterChip(
                                selected = deadlineDate == today.plusDays(30),
                                onClick = { deadlineDate = today.plusDays(30) },
                                label = { Text("Em 30 dias") }
                            )
                            FilterChip(
                                selected = isCustomDeadline,
                                onClick = { showDeadlineDatePicker = true },
                                leadingIcon = {
                                    Icon(
                                        Icons.Outlined.Flag,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                label = {
                                    Text(
                                        if (isCustomDeadline && deadlineDate != null) {
                                            formatShortDatePt(deadlineDate!!, today)
                                        } else {
                                            "Escolher"
                                        }
                                    )
                                }
                            )
                        }

                        Text(
                            text = "Repetição",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            val presets = listOf(
                                null to "Não repetir",
                                RecurrenceRule(RecurrenceFrequency.DAILY, 1, RecurrenceBasis.FIXED_DATE) to "Todo dia",
                                RecurrenceRule(RecurrenceFrequency.WEEKLY, 1, RecurrenceBasis.FIXED_DATE) to "Semanal",
                                RecurrenceRule(RecurrenceFrequency.MONTHLY, 1, RecurrenceBasis.FIXED_DATE) to "Mensal",
                                RecurrenceRule(RecurrenceFrequency.DAILY, 14, RecurrenceBasis.AFTER_COMPLETION) to "14d após concluir",
                                RecurrenceRule(RecurrenceFrequency.DAILY, 30, RecurrenceBasis.AFTER_COMPLETION) to "30d após concluir"
                            )
                            presets.forEach { (rule, label) ->
                                FilterChip(
                                    selected = recurrenceRule == rule,
                                    onClick = {
                                        recurrenceRule = rule
                                        if (rule != null && scheduledDate == null) scheduledDate = today
                                    },
                                    label = { Text(label) }
                                )
                            }
                        }
                    }
                }

                MorayHairline()

                // Zona 3: Acordeão 3 — Organização (Prioridade, Projeto, Seção & Tags)
                DetailAccordionGroup(
                    title = "Organização",
                    teaser = orgTeaser,
                    icon = Icons.Outlined.Tag,
                    expanded = expandedSection == DetailAccordionSection.ORGANIZATION,
                    onToggle = {
                        expandedSection = if (expandedSection == DetailAccordionSection.ORGANIZATION) {
                            null
                        } else {
                            DetailAccordionSection.ORGANIZATION
                        }
                    }
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = "Prioridade",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        MoraySegmentedButtonGroup(
                            options = Priority.entries,
                            selected = priority,
                            labelFor = { p -> if (p == Priority.NONE) "Sem" else p.labelPt },
                            onSelect = { priority = it }
                        )

                        Text(
                            text = "Projeto",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            item {
                                FilterChip(
                                    selected = projectId == null,
                                    onClick = {
                                        projectId = null
                                        sectionName = ""
                                    },
                                    label = { Text("Inbox") }
                                )
                            }
                            items(projects, key = { it.id }) { proj ->
                                FilterChip(
                                    selected = projectId == proj.id,
                                    onClick = { projectId = proj.id },
                                    label = { Text(proj.name) }
                                )
                            }
                        }

                        if (projectId != null) {
                            OutlinedTextField(
                                value = sectionName,
                                onValueChange = { sectionName = it },
                                label = { Text("Seção / Coluna (opcional)") },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        Text(
                            text = "Tags (@etiquetas)",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        if (tags.isNotEmpty()) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                tags.forEach { tag ->
                                    InputChip(
                                        selected = true,
                                        onClick = { tags = tags.filterNot { it == tag } },
                                        label = { Text("@$tag") },
                                        trailingIcon = {
                                            Icon(
                                                imageVector = Icons.Outlined.Close,
                                                contentDescription = "Remover tag @$tag",
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = newTagInput,
                                onValueChange = { newTagInput = it },
                                placeholder = { Text("Adicionar @tag (ex.: foco, casa)") },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                                keyboardActions = KeyboardActions(onDone = { addTagsFromInput() }),
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(Modifier.width(8.dp))
                            IconButton(
                                enabled = newTagInput.isNotBlank(),
                                onClick = { addTagsFromInput() }
                            ) {
                                Icon(Icons.Outlined.Add, contentDescription = "Adicionar tag")
                            }
                        }

                        val normalizedCurrentTags = remember(tags) {
                            tags.map { TaskQueryEngine.normalizeTag(it) }.toSet()
                        }
                        val suggestedTags = remember(availableTags, normalizedCurrentTags) {
                            availableTags.filterNot { it in normalizedCurrentTags }
                        }
                        if (suggestedTags.isNotEmpty()) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                suggestedTags.take(6).forEach { suggestion ->
                                    AssistChip(
                                        onClick = { tags = tags + suggestion },
                                        label = { Text("@$suggestion") },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = Icons.Outlined.Add,
                                                contentDescription = null,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))
            }

            // Rodapé fixo ancorado na zona do polegar com hairline
            MorayHairline()
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilledTonalButton(
                        onClick = {
                            val updated = buildUpdatedTask()
                            onSave(updated)
                            onDismiss()
                            onStartFocus(updated)
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            Icons.Outlined.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("Focar", maxLines = 1, softWrap = false)
                    }
                    Button(
                        onClick = {
                            onSave(buildUpdatedTask())
                            onDismiss()
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            Icons.Outlined.Check,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("Salvar", maxLines = 1, softWrap = false)
                    }
                }
            }
        }
    }

    if (showScheduledDatePicker) {
        MorayDatePickerDialog(
            title = "Quando fazer",
            initialDate = scheduledDate ?: today,
            onDateSelected = { scheduledDate = it },
            onClear = {
                scheduledDate = null
                scheduledTime = null
                reminderEnabled = false
            },
            onDismiss = { showScheduledDatePicker = false }
        )
    }

    if (showDeadlineDatePicker) {
        MorayDatePickerDialog(
            title = "Prazo final",
            initialDate = deadlineDate ?: today.plusDays(3),
            onDateSelected = { deadlineDate = it },
            onClear = { deadlineDate = null },
            onDismiss = { showDeadlineDatePicker = false }
        )
    }

    if (showTimePicker) {
        MorayTimePickerDialog(
            title = "Horário do lembrete",
            initialTime = scheduledTime,
            onTimeSelected = { time ->
                scheduledTime = time
                reminderEnabled = true
                if (scheduledDate == null) scheduledDate = today
                onRequestNotificationPermission()
            },
            onClear = {
                scheduledTime = null
                reminderEnabled = false
            },
            onDismiss = { showTimePicker = false }
        )
    }
}

@Composable
private fun DetailAccordionGroup(
    title: String,
    teaser: String,
    icon: ImageVector,
    expanded: Boolean,
    onToggle: () -> Unit,
    content: @Composable () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .minimumInteractiveComponentSize()
                .clickable(onClick = onToggle)
                .padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (expanded) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                modifier = Modifier.size(19.dp)
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (!expanded && teaser.isNotBlank()) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = teaser,
                        style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Icon(
                imageVector = if (expanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                contentDescription = if (expanded) "Recolher" else "Expandir",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
        }
        AnimatedVisibility(visible = expanded) {
            Box(modifier = Modifier.padding(bottom = 14.dp)) {
                content()
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProjectEditorDialog(
    existing: Project?,
    onDismiss: () -> Unit,
    onSave: (name: String, areaName: String?, colorIndex: Int, shape: ProjectShapeToken) -> Unit,
    onDelete: ((Project) -> Unit)? = null
) {
    var name by remember(existing) { mutableStateOf(existing?.name.orEmpty()) }
    var areaName by remember(existing) { mutableStateOf(existing?.areaName.orEmpty()) }
    var colorIndex by remember(existing) { mutableIntStateOf(existing?.colorIndex ?: 0) }
    var shapeToken by remember(existing) { mutableStateOf(existing?.shapeToken ?: ProjectShapeToken.COOKIE_6) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (existing == null) "Novo projeto" else "Editar projeto") },
        text = {
            val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
            val swatches = if (isDark) ProjectAccentSwatchesDark else ProjectAccentSwatches
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nome do projeto") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = areaName,
                    onValueChange = { areaName = it },
                    label = { Text("Área (ex.: Vida, Trabalho, Estudos)") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Cor do projeto", style = MaterialTheme.typography.titleSmall)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    swatches.forEachIndexed { idx, swatch ->
                        val selected = idx == colorIndex
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .clickable { colorIndex = idx },
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(swatch)
                                    .then(
                                        if (selected) {
                                            Modifier.border(2.5.dp, MaterialTheme.colorScheme.onSurface, CircleShape)
                                        } else {
                                            Modifier
                                        }
                                    )
                            )
                        }
                    }
                }

                Text("Forma expressiva", style = MaterialTheme.typography.titleSmall)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val accent = projectAccentColor(colorIndex)
                    ProjectShapeToken.entries.forEach { token ->
                        val selected = token == shapeToken
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (selected) accent.copy(alpha = 0.18f) else MaterialTheme.colorScheme.surfaceContainerHigh
                                )
                                .clickable { shapeToken = token }
                                .padding(6.dp)
                        ) {
                            ProjectShapeBadge(
                                shapeToken = token,
                                accentColor = accent,
                                size = 32.dp
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                enabled = name.isNotBlank(),
                onClick = { onSave(name, areaName.ifBlank { null }, colorIndex, shapeToken) }
            ) {
                Text("Salvar")
            }
        },
        dismissButton = {
            Row {
                if (existing != null && onDelete != null) {
                    TextButton(onClick = { onDelete(existing); onDismiss() }) {
                        Text("Excluir", color = MaterialTheme.colorScheme.error)
                    }
                }
                TextButton(onClick = onDismiss) {
                    Text("Cancelar")
                }
            }
        }
    )
}

@Composable
fun DailyReviewDialog(
    queue: List<Task>,
    today: LocalDate,
    onMoveToday: (Task) -> Unit,
    onMoveTomorrow: (Task) -> Unit,
    onComplete: (Task) -> Unit,
    onDismiss: () -> Unit
) {
    var skippedIds by remember { mutableStateOf(setOf<String>()) }
    val current = queue.firstOrNull { it.id !in skippedIds }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Planejar meu dia") },
        text = {
            if (current == null) {
                Text("Tudo revisado. Seu dia está organizado com clareza.")
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Restam ${queue.count { it.id !in skippedIds }} item(ns) para triagem",
                        style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = current.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (current.scheduledDate != null) {
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "Agendada antes para ${formatShortDatePt(current.scheduledDate, today)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { onMoveToday(current) },
                            modifier = Modifier.weight(1f)
                        ) { Text("Hoje") }
                        FilledTonalButton(
                            onClick = { onMoveTomorrow(current) },
                            modifier = Modifier.weight(1f)
                        ) { Text("Amanhã") }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { onComplete(current) },
                            modifier = Modifier.weight(1f)
                        ) { Text("Já fiz") }
                        TextButton(
                            onClick = { skippedIds = skippedIds + current.id },
                            modifier = Modifier.weight(1f)
                        ) { Text("Depois") }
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchBottomSheet(
    filter: TaskSearchFilter,
    tasks: List<Task>,
    projectsById: Map<String, Project>,
    availableTags: List<String>,
    smartLists: List<SmartList>,
    smartListCounts: Map<String, Int>,
    today: LocalDate,
    onUpdateFilter: ((TaskSearchFilter) -> TaskSearchFilter) -> Unit,
    onResetFilter: () -> Unit,
    onApplySmartList: (SmartList) -> Unit,
    onSaveSmartList: (String, TaskSearchFilter) -> Unit,
    onSelectTask: (Task) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val results = remember(filter, tasks, projectsById) {
        TaskQueryEngine.filterTasks(tasks = tasks, filter = filter, projectsById = projectsById)
    }
    var showSaveDialog by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
        ) {
            OutlinedTextField(
                value = filter.query,
                onValueChange = { next -> onUpdateFilter { it.copy(query = next) } },
                placeholder = { Text("Buscar por título, nota, projeto ou @tag...") },
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                trailingIcon = {
                    if (filter.query.isNotEmpty()) {
                        IconButton(onClick = { onUpdateFilter { it.copy(query = "") } }) {
                            Icon(Icons.Outlined.Close, contentDescription = "Limpar busca")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )

            if (smartLists.isNotEmpty() && !filter.hasAnyCriteria) {
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "Filtros inteligentes",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(smartLists, key = { "search_smart_${it.id}" }) { smartList ->
                        val count = smartListCounts[smartList.id] ?: 0
                        AssistChip(
                            onClick = { onApplySmartList(smartList) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Outlined.FilterList,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            label = {
                                Text(
                                    text = "${smartList.name} ($count)",
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item(key = "flt_high") {
                    FilterChip(
                        selected = filter.highPriorityOnly,
                        onClick = { onUpdateFilter { it.copy(highPriorityOnly = !it.highPriorityOnly) } },
                        leadingIcon = {
                            Icon(Icons.Outlined.Flag, contentDescription = null, modifier = Modifier.size(16.dp))
                        },
                        label = { Text("Alta prioridade") }
                    )
                }
                item(key = "flt_deadline") {
                    FilterChip(
                        selected = filter.withDeadlineOnly,
                        onClick = { onUpdateFilter { it.copy(withDeadlineOnly = !it.withDeadlineOnly) } },
                        leadingIcon = {
                            Icon(Icons.Outlined.Event, contentDescription = null, modifier = Modifier.size(16.dp))
                        },
                        label = { Text("Com prazo") }
                    )
                }
                item(key = "flt_reminder") {
                    FilterChip(
                        selected = filter.withReminderOnly,
                        onClick = { onUpdateFilter { it.copy(withReminderOnly = !it.withReminderOnly) } },
                        leadingIcon = {
                            Icon(Icons.Outlined.Alarm, contentDescription = null, modifier = Modifier.size(16.dp))
                        },
                        label = { Text("Com lembrete") }
                    )
                }
                item(key = "flt_recurring") {
                    FilterChip(
                        selected = filter.recurringOnly,
                        onClick = { onUpdateFilter { it.copy(recurringOnly = !it.recurringOnly) } },
                        leadingIcon = {
                            Icon(Icons.Outlined.Repeat, contentDescription = null, modifier = Modifier.size(16.dp))
                        },
                        label = { Text("Recorrentes") }
                    )
                }
                item(key = "flt_no_project") {
                    FilterChip(
                        selected = filter.withoutProjectOnly,
                        onClick = { onUpdateFilter { it.copy(withoutProjectOnly = !it.withoutProjectOnly) } },
                        leadingIcon = {
                            Icon(Icons.Outlined.FolderOff, contentDescription = null, modifier = Modifier.size(16.dp))
                        },
                        label = { Text("Sem projeto") }
                    )
                }
                item(key = "flt_done") {
                    FilterChip(
                        selected = filter.completedOnly,
                        onClick = { onUpdateFilter { it.copy(completedOnly = !it.completedOnly) } },
                        leadingIcon = {
                            Icon(Icons.Outlined.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                        },
                        label = { Text("Concluídas") }
                    )
                }
            }

            if (availableTags.isNotEmpty()) {
                Spacer(Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(availableTags, key = { "search_tag_$it" }) { tag ->
                        val selected = tag in filter.selectedTags
                        FilterChip(
                            selected = selected,
                            onClick = {
                                onUpdateFilter { current ->
                                    val nextTags = if (selected) {
                                        current.selectedTags - tag
                                    } else {
                                        current.selectedTags + tag
                                    }
                                    current.copy(selectedTags = nextTags)
                                }
                            },
                            label = { Text("@$tag") }
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp, bottom = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = when (results.size) {
                        0 -> "Nenhum resultado"
                        1 -> "1 resultado"
                        else -> "${results.size} resultados"
                    },
                    style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    softWrap = false
                )
                if (filter.hasAnyCriteria) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        FilledTonalButton(
                            onClick = { showSaveDialog = true },
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.BookmarkAdd,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text("Salvar filtro", maxLines = 1, softWrap = false)
                        }
                        TextButton(onClick = onResetFilter) {
                            Text("Limpar", maxLines = 1, softWrap = false)
                        }
                    }
                }
            }

            MorayHairline()

            if (results.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Nenhuma tarefa encontrada",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Ajuste os filtros ou tente outro termo de busca.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .heightIn(min = 120.dp, max = 360.dp)
                ) {
                    itemsIndexed(results, key = { _, it -> it.id }) { idx, task ->
                        val project = task.projectId?.let { projectsById[it] }
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onDismiss()
                                    onSelectTask(task)
                                }
                                .padding(vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = task.title,
                                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                                textDecoration = if (task.isCompleted) TextDecoration.LineThrough else null,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            val subtitleParts = buildList {
                                project?.let { add(it.name) }
                                task.scheduledDate?.let { add(formatShortDatePt(it, today)) }
                                task.scheduledTime?.let { add(formatTimePt(it)) }
                                task.deadlineDate?.let { add("Prazo ${formatShortDatePt(it, today)}") }
                                if (task.priority != Priority.NONE) add(task.priority.labelPt)
                                task.tags.take(2).forEach { add("@$it") }
                            }
                            if (subtitleParts.isNotEmpty()) {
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
                                        text = subtitleParts.joinToString("  ·  "),
                                        style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                        if (idx < results.lastIndex) {
                            MorayHairline()
                        }
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
        }
    }

    if (showSaveDialog) {
        var listName by remember(filter) {
            mutableStateOf(SmartListEngine.suggestNameForFilter(filter))
        }
        val summary = remember(filter) { SmartListEngine.summarizeFilterPt(filter) }

        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            title = { Text("Salvar como filtro inteligente") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = listName,
                        onValueChange = { listName = it },
                        label = { Text("Nome do filtro") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (summary.isNotBlank()) {
                        Text(
                            text = "Critérios: $summary",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = listName.isNotBlank(),
                    onClick = {
                        onSaveSmartList(listName, filter)
                        showSaveDialog = false
                    }
                ) {
                    Text("Salvar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSaveDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsBottomSheet(
    preferences: UserPreferences,
    canScheduleExactAlarms: Boolean,
    updateState: MorayUpdateUiState = MorayUpdateUiState.Idle,
    onCheckForUpdates: () -> Unit = {},
    onSetThemeMode: (ThemeMode) -> Unit,
    onSetDynamicColor: (Boolean) -> Unit,
    onSetPalette: (AppThemePalette) -> Unit,
    onSetReducedMotion: (Boolean) -> Unit,
    onSetDefaultFocusMinutes: (Int) -> Unit,
    onOpenExactAlarmSettings: () -> Unit,
    onExportBackup: () -> Unit,
    onImportBackup: () -> Unit,
    onClearAllData: () -> Unit,
    onOpenLogbook: () -> Unit,
    onOpenWhatsNew: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showClearDataConfirmDialog by remember { mutableStateOf(false) }
    var betaChannelEnabled by remember { mutableStateOf(MorayUpdateManager.isBetaChannelEnabled(context)) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Configurações",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            // Seção 1: Aparência
            Text(
                text = "Aparência",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            MoraySegmentedButtonGroup(
                options = ThemeMode.entries,
                selected = preferences.themeMode,
                labelFor = { it.labelPt },
                onSelect = onSetThemeMode
            )

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Cores dinâmicas do Android", style = MaterialTheme.typography.titleSmall)
                        Text(
                            "Substitui a paleta editorial pelas cores do papel de parede",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = preferences.dynamicColor,
                        onCheckedChange = onSetDynamicColor
                    )
                }
            }

            val showEditorialPalettes = Build.VERSION.SDK_INT < Build.VERSION_CODES.S || !preferences.dynamicColor
            if (showEditorialPalettes) {
                Text(
                    text = "Paleta autoral",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                val paletteSwatches = mapOf(
                    AppThemePalette.MORAY_TEAL to Color(0xFF0F6A5D),
                    AppThemePalette.CORAL_SUNSET to Color(0xFFB44327),
                    AppThemePalette.FOREST_MOSS to Color(0xFF275E41),
                    AppThemePalette.INDIGO_NIGHT to Color(0xFF8F5B1E)
                )
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppThemePalette.entries.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            pair.forEach { palette ->
                                val isSelected = preferences.palette == palette
                                val dotColor = paletteSwatches[palette] ?: MaterialTheme.colorScheme.primary
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (isSelected) {
                                        MaterialTheme.colorScheme.surfaceContainerLowest
                                    } else {
                                        MaterialTheme.colorScheme.surfaceContainer
                                    },
                                    border = BorderStroke(
                                        width = if (isSelected) 1.25.dp else 0.5.dp,
                                        color = if (isSelected) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.outlineVariant
                                        }
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable { onSetPalette(palette) }
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(10.dp)
                                                .clip(CircleShape)
                                                .background(dotColor)
                                        )
                                        Text(
                                            text = palette.labelPt,
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                                            ),
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                            if (pair.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Reduzir movimento", style = MaterialTheme.typography.titleSmall)
                    Text(
                        "Suaviza molas elásticas e ondulações",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = preferences.reducedMotion,
                    onCheckedChange = onSetReducedMotion
                )
            }

            MorayHairline()

            // Seção 2: Modo Foco
            Text(
                text = "Duração padrão do Modo Foco",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            MoraySegmentedButtonGroup(
                options = listOf(15, 25, 45, 50),
                selected = preferences.defaultFocusMinutes,
                labelFor = { "${it}m" },
                onSelect = onSetDefaultFocusMinutes
            )

            MorayHairline()

            // Seção 3: Lembretes & Alarmes exatos (indicador geométrico 6dp, zero badge pill)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Lembretes e alarmes exatos",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(
                                    if (canScheduleExactAlarms) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.tertiary
                                    }
                                )
                        )
                        Text(
                            text = if (canScheduleExactAlarms) "Ativo" else "Aproximado",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (canScheduleExactAlarms) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.tertiary
                            }
                        )
                    }
                }
                Text(
                    text = if (canScheduleExactAlarms) {
                        "Seus lembretes disparam no minuto exato, mesmo com a tela bloqueada."
                    } else {
                        "O Android está limitando alarmes exatos. Libere nos ajustes para precisão no minuto."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (!canScheduleExactAlarms) {
                    FilledTonalButton(
                        onClick = onOpenExactAlarmSettings,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Alarm,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("Permitir alarmes exatos")
                    }
                }
            }

            MorayHairline()

            // Seção 4: Dados e backup local
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Dados e backup local (JSON)",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Seus projetos, tarefas, etapas, tags e recorrências ficam 100% no seu aparelho.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    FilledTonalButton(
                        onClick = onExportBackup,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.FileUpload,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("Exportar", maxLines = 1, softWrap = false)
                    }
                    OutlinedButton(
                        onClick = onImportBackup,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Restore,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("Restaurar", maxLines = 1, softWrap = false)
                    }
                }
                TextButton(
                    onClick = { showClearDataConfirmDialog = true },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Icon(
                        imageVector = Icons.Outlined.DeleteOutline,
                        contentDescription = null,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("Apagar todos os dados")
                }
            }

            MorayHairline()

            // Seção 5: Atualizações, Histórico e Sobre em linhas hairline
            val updateSubtitle = when (updateState) {
                is MorayUpdateUiState.Available -> "Nova versão ${updateState.info.tagName} disponível"
                is MorayUpdateUiState.ReadyToInstall -> "${updateState.info.tagName} verificada e pronta para instalar"
                is MorayUpdateUiState.Downloading -> "Baixando ${updateState.info.tagName}..."
                is MorayUpdateUiState.Verifying -> "Verificando integridade SHA-256..."
                is MorayUpdateUiState.NeedsInstallPermission -> "Autorize a instalação para concluir ${updateState.info.tagName}"
                is MorayUpdateUiState.Installing -> "Preparando instalador do Android..."
                is MorayUpdateUiState.Error -> updateState.message
                is MorayUpdateUiState.Checking -> "Verificando no GitHub..."
                is MorayUpdateUiState.UpToDate -> "Você já está na versão mais recente"
                else -> "Buscar novas versões direto pelo GitHub Releases"
            }
            Column(modifier = Modifier.padding(bottom = 12.dp)) {
                SettingsActionRow(
                    icon = Icons.Outlined.SystemUpdate,
                    title = "Atualizações do app",
                    subtitle = updateSubtitle,
                    trailingLabel = updateState.tagNameOrNull ?: "Verificar",
                    onClick = onCheckForUpdates
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 34.dp, bottom = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Receber versões de teste (Beta)", style = MaterialTheme.typography.bodySmall)
                        Text(
                            "Inclui pré-lançamentos publicados no GitHub",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = betaChannelEnabled,
                        onCheckedChange = { enabled ->
                            betaChannelEnabled = enabled
                            MorayUpdateManager.setBetaChannelEnabled(context, enabled)
                        }
                    )
                }
                MorayHairline()
                SettingsActionRow(
                    icon = Icons.Outlined.History,
                    title = "Concluídas & Ritmo",
                    subtitle = "Resumo dos últimos 7 dias e histórico",
                    trailingLabel = null,
                    onClick = onOpenLogbook
                )
                MorayHairline()
                SettingsActionRow(
                    icon = Icons.Outlined.Info,
                    title = "Novidades da versão",
                    subtitle = "Moray · 100% Offline-First",
                    trailingLabel = "v${BuildConfig.VERSION_NAME}",
                    onClick = onOpenWhatsNew
                )
            }
        }
    }

    if (showClearDataConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showClearDataConfirmDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Outlined.WarningAmber,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error
                )
            },
            title = { Text("Apagar todos os dados?") },
            text = {
                Text(
                    "Esta ação remove permanentemente todos os seus projetos, tarefas, etapas, tags e cancela todos os lembretes ativos. Não é possível desfazer."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showClearDataConfirmDialog = false
                        onClearAllData()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    )
                ) {
                    Text("Apagar tudo")
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDataConfirmDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
private fun SettingsActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    trailingLabel: String?,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp)
        )
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (trailingLabel != null) {
            Text(
                text = trailingLabel,
                style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.width(4.dp))
        }
        Icon(
            imageVector = Icons.Outlined.ChevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
fun WhatsNewDialog(
    versionName: String = BuildConfig.VERSION_NAME,
    onDismiss: () -> Unit
) {
    val currentEntry = remember(versionName) {
        ReleaseNotesCatalog.entryForVersion(versionName) ?: ReleaseNotesCatalog.entries.first()
    }
    val previousEntries = remember(currentEntry) {
        ReleaseNotesCatalog.entries.filterNot { it.versionName == currentEntry.versionName }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Novidades", style = MaterialTheme.typography.titleLarge)
                Text(
                    text = "v$versionName",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontFeatureSettings = "tnum"
                    ),
                    color = MaterialTheme.colorScheme.primary
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = currentEntry.headline,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary
                )

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    currentEntry.highlights.forEach { item ->
                        Row(verticalAlignment = Alignment.Top) {
                            Text(
                                text = "•",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.width(8.dp))
                            MarkdownNotesView(
                                markdown = item,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                if (previousEntries.isNotEmpty()) {
                    MorayHairline()
                    Text(
                        text = "Versões anteriores",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    previousEntries.forEachIndexed { idx, entry ->
                        Column(
                            modifier = Modifier.padding(vertical = 4.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "v${entry.versionName}",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        fontFeatureSettings = "tnum"
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = entry.releaseDate,
                                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = entry.headline,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (idx < previousEntries.lastIndex) {
                            MorayHairline()
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) {
                Text("Entendi")
            }
        }
    )
}
