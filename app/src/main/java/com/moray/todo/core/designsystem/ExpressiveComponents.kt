package com.moray.todo.core.designsystem

import android.graphics.Matrix as AndroidMatrix
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asComposePath
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.graphics.shapes.Morph
import androidx.graphics.shapes.RoundedPolygon
import androidx.graphics.shapes.toPath
import com.moray.todo.domain.model.Priority
import com.moray.todo.domain.model.Project
import com.moray.todo.domain.model.ProjectShapeToken
import com.moray.todo.domain.model.Task
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

private val ptBrLocale = Locale("pt", "BR")
private val dayMonthFormatter = DateTimeFormatter.ofPattern("d MMM", ptBrLocale)
private val fullHeaderDateFormatter = DateTimeFormatter.ofPattern("EEEE, d 'de' MMMM", ptBrLocale)
private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm", ptBrLocale)

@OptIn(ExperimentalSharedTransitionApi::class)
val LocalSharedTransitionScope = staticCompositionLocalOf<SharedTransitionScope?> { null }
val LocalAnimatedVisibilityScope = staticCompositionLocalOf<AnimatedVisibilityScope?> { null }

fun formatHeaderDatePt(date: LocalDate): String =
    date.format(fullHeaderDateFormatter).replaceFirstChar { it.titlecase(ptBrLocale) }

fun formatShortDatePt(date: LocalDate, today: LocalDate = LocalDate.now()): String = when (date) {
    today -> "Hoje"
    today.plusDays(1) -> "Amanhã"
    today.minusDays(1) -> "Ontem"
    else -> date.format(dayMonthFormatter)
}

fun formatTimePt(time: LocalTime): String = time.format(timeFormatter)

fun formatDurationPt(minutes: Int): String = when {
    minutes >= 60 && minutes % 60 == 0 -> "${minutes / 60}h"
    minutes > 60 -> "${minutes / 60}h${minutes % 60}m"
    else -> "${minutes}m"
}

@Composable
fun priorityAccentColor(priority: Priority): Color = when (priority) {
    Priority.HIGH -> MaterialTheme.colorScheme.error
    Priority.MEDIUM -> MaterialTheme.colorScheme.tertiary
    Priority.LOW -> MaterialTheme.colorScheme.primary
    Priority.NONE -> MaterialTheme.colorScheme.outline
}

/**
 * Linha divisória editorial (0.5dp–1dp sutil) para ritmo de lista e seções.
 */
@Composable
fun MorayHairline(
    modifier: Modifier = Modifier,
    alpha: Float = 0.72f
) {
    HorizontalDivider(
        modifier = modifier,
        thickness = 0.75.dp,
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = alpha)
    )
}

/**
 * Checkbox expressivo Material 3 Expressive:
 * Faz morph real entre Circle e Cookie7Sided usando Morph + fastSpatialSpec()
 * sem alocar Path ou Matrix por frame.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ExpressiveTaskCheckbox(
    checked: Boolean,
    priority: Priority,
    onCheckedChange: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    val motionScheme = MaterialTheme.motionScheme
    val accent = priorityAccentColor(priority)
    val fillTarget = if (priority == Priority.NONE) MaterialTheme.colorScheme.primary else accent

    val morph = remember {
        Morph(
            start = MaterialShapes.Circle.normalized(),
            end = MaterialShapes.Cookie7Sided.normalized()
        )
    }

    val morphProgress by animateFloatAsState(
        targetValue = if (checked) 1f else 0f,
        animationSpec = motionScheme.fastSpatialSpec(),
        label = "CheckboxMorph"
    )
    val checkScale by animateFloatAsState(
        targetValue = if (checked) 1f else 0f,
        animationSpec = motionScheme.fastSpatialSpec(),
        label = "CheckboxIconScale"
    )
    val containerColor by animateColorAsState(
        targetValue = if (checked) fillTarget else Color.Transparent,
        animationSpec = motionScheme.fastEffectsSpec(),
        label = "CheckboxContainerColor"
    )

    val androidPath = remember { android.graphics.Path() }
    val composePath = remember { androidPath.asComposePath() }
    val matrix = remember { AndroidMatrix() }

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .size(48.dp)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Checkbox
            ) {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                onCheckedChange()
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(23.dp)) {
            androidPath.reset()
            morph.toPath(morphProgress.coerceIn(0f, 1f), androidPath)

            matrix.reset()
            matrix.setScale(size.width, size.height)
            androidPath.transform(matrix)

            if (checked || morphProgress > 0.04f) {
                drawPath(path = composePath, color = containerColor)
            }
            drawPath(
                path = composePath,
                color = if (checked) fillTarget else accent,
                style = Stroke(width = 1.75.dp.toPx())
            )
        }

        if (checkScale > 0.02f) {
            Icon(
                imageVector = Icons.Outlined.Check,
                contentDescription = if (checked) "Concluída" else "Pendente",
                tint = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier
                    .size(14.dp)
                    .graphicsLayer {
                        scaleX = checkScale
                        scaleY = checkScale
                    }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ProjectShapeBadge(
    shapeToken: ProjectShapeToken,
    accentColor: Color,
    size: Dp = 36.dp,
    icon: ImageVector? = null,
    labelInitial: String? = null,
    modifier: Modifier = Modifier
) {
    val shape = shapeToken.toMaterialPolygon().toShape()
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(accentColor.copy(alpha = 0.14f)),
        contentAlignment = Alignment.Center
    ) {
        when {
            icon != null -> Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(size * 0.50f)
            )
            !labelInitial.isNullOrBlank() -> Text(
                text = labelInitial.take(1).uppercase(),
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = MorayDisplayFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = accentColor
            )
            else -> Box(
                modifier = Modifier
                    .size(size * 0.30f)
                    .clip(CircleShape)
                    .background(accentColor)
            )
        }
    }
}

/**
 * Cartão segmentado editorial Material 3 Expressive:
 * - Cantos externos (20.dp) e internos sutis (4.dp), com morph ao selecionar.
 * - Metadados em linha tipográfica limpa separada por middots (`·`) e ponto geométrico
 *   do projeto — zero sopa de pílulas.
 * - Gestos de deslizar (Direita = Concluir, Esquerda = Amanhã) com háptico no threshold.
 */
@OptIn(
    ExperimentalMaterial3ExpressiveApi::class,
    ExperimentalFoundationApi::class
)
@Composable
fun SegmentedTaskCard(
    task: Task,
    index: Int,
    groupSize: Int,
    project: Project?,
    selected: Boolean,
    today: LocalDate,
    onToggleComplete: () -> Unit,
    onSnoozeTomorrow: () -> Unit,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    isPendingSync: Boolean = false,
    @Suppress("UNUSED_PARAMETER")
    onStartFocus: (() -> Unit)? = null,
    trailingAction: (@Composable () -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val motionScheme = MaterialTheme.motionScheme
    val reducedMotion = LocalReducedMotion.current
    val haptics = LocalHapticFeedback.current

    val isFirst = index == 0
    val isLast = index == groupSize - 1
    val targetTop = if (selected || isFirst) 20.dp else 4.dp
    val targetBottom = if (selected || isLast) 20.dp else 4.dp

    val cornerSpec = if (reducedMotion) snap<Dp>() else motionScheme.fastSpatialSpec()
    val topCorner by animateDpAsState(
        targetValue = targetTop,
        animationSpec = cornerSpec,
        label = "TopCornerMorph"
    )
    val bottomCorner by animateDpAsState(
        targetValue = targetBottom,
        animationSpec = cornerSpec,
        label = "BottomCornerMorph"
    )
    val cardShape = RoundedCornerShape(
        topStart = topCorner,
        topEnd = topCorner,
        bottomStart = bottomCorner,
        bottomEnd = bottomCorner
    )

    val containerColor by animateColorAsState(
        targetValue = when {
            selected -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
            task.isCompleted -> MaterialTheme.colorScheme.surfaceContainerLow
            else -> MaterialTheme.colorScheme.surfaceContainerLowest
        },
        animationSpec = if (reducedMotion) snap() else motionScheme.fastEffectsSpec(),
        label = "TaskCardColor"
    )

    val latestOnToggleComplete by rememberUpdatedState(onToggleComplete)
    val latestOnSnoozeTomorrow by rememberUpdatedState(onSnoozeTomorrow)

    val dismissState = key(task.id) {
        rememberSwipeToDismissBoxState(
            confirmValueChange = { value ->
                when (value) {
                    SwipeToDismissBoxValue.StartToEnd -> {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        latestOnToggleComplete()
                        false
                    }
                    SwipeToDismissBoxValue.EndToStart -> {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        latestOnSnoozeTomorrow()
                        false
                    }
                    SwipeToDismissBoxValue.Settled -> true
                }
            }
        )
    }

    LaunchedEffect(dismissState.targetValue) {
        if (dismissState.targetValue != SwipeToDismissBoxValue.Settled) {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
    }

    SwipeToDismissBox(
        state = dismissState,
        modifier = modifier.clip(cardShape),
        enableDismissFromStartToEnd = !selected,
        enableDismissFromEndToStart = !selected && !task.isCompleted,
        backgroundContent = {
            val direction = dismissState.dismissDirection
            val isCompleteSwipe = direction == SwipeToDismissBoxValue.StartToEnd
            val bgColor by animateColorAsState(
                targetValue = when (direction) {
                    SwipeToDismissBoxValue.StartToEnd -> MaterialTheme.colorScheme.primaryContainer
                    SwipeToDismissBoxValue.EndToStart -> MaterialTheme.colorScheme.tertiaryContainer
                    SwipeToDismissBoxValue.Settled -> Color.Transparent
                },
                animationSpec = motionScheme.fastEffectsSpec(),
                label = "SwipeBg"
            )
            val iconScale by animateFloatAsState(
                targetValue = if (dismissState.targetValue != SwipeToDismissBoxValue.Settled) 1.15f else 0.92f,
                animationSpec = motionScheme.fastSpatialSpec(),
                label = "SwipeIconScale"
            )

            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .background(bgColor)
                    .padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = if (isCompleteSwipe) Arrangement.Start else Arrangement.End
            ) {
                if (direction != SwipeToDismissBoxValue.Settled) {
                    Icon(
                        imageVector = if (isCompleteSwipe) Icons.Outlined.CheckCircle else Icons.Outlined.CalendarMonth,
                        contentDescription = if (isCompleteSwipe) "Concluir" else "Amanhã",
                        tint = if (isCompleteSwipe) {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        } else {
                            MaterialTheme.colorScheme.onTertiaryContainer
                        },
                        modifier = Modifier
                            .size(20.dp)
                            .graphicsLayer {
                                scaleX = iconScale
                                scaleY = iconScale
                            }
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (isCompleteSwipe) {
                            if (task.isCompleted) "Reabrir" else "Concluir"
                        } else {
                            "Amanhã"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = if (isCompleteSwipe) {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        } else {
                            MaterialTheme.colorScheme.onTertiaryContainer
                        }
                    )
                }
            }
        }
    ) {
        Surface(
            color = containerColor,
            shape = cardShape,
            border = if (selected) {
                BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary)
            } else {
                null
            },
            modifier = Modifier
                .fillMaxWidth()
                .combinedClickable(
                    onClick = onClick,
                    onLongClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        onLongClick()
                    }
                )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 6.dp, end = 14.dp, top = 8.dp, bottom = 10.dp),
                verticalAlignment = Alignment.Top
            ) {
                ExpressiveTaskCheckbox(
                    checked = task.isCompleted,
                    priority = task.priority,
                    onCheckedChange = onToggleComplete
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(top = 12.dp, bottom = 2.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = task.title,
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontWeight = if (task.isCompleted) FontWeight.Normal else FontWeight.Medium
                            ),
                            color = if (task.isCompleted) {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            },
                            textDecoration = if (task.isCompleted) TextDecoration.LineThrough else null,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (isPendingSync) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFC8872B))
                            )
                        }
                    }

                    TaskEditorialMetaLine(
                        task = task,
                        project = project,
                        today = today
                    )
                }

                if (trailingAction != null && !selected) {
                    Box(modifier = Modifier.padding(top = 4.dp)) {
                        trailingAction()
                    }
                }
            }
        }
    }
}

/**
 * Linha tipográfica limpa separada por middots (`·`) com ponto geométrico 6dp do projeto.
 * Reserva cor semântica apenas para prazo urgente/atrasado ou alarme urgente.
 */
@Composable
private fun TaskEditorialMetaLine(
    task: Task,
    project: Project?,
    today: LocalDate
) {
    val mutedColor = MaterialTheme.colorScheme.onSurfaceVariant
    val errorColor = MaterialTheme.colorScheme.error
    val warningColor = MaterialTheme.colorScheme.tertiary
    val subtleAccent = MaterialTheme.colorScheme.primary

    val hasScheduledOtherDay = task.scheduledDate != null && task.scheduledDate != today
    val hasMeta = project != null ||
        hasScheduledOtherDay ||
        task.scheduledTime != null ||
        task.deadlineDate != null ||
        task.durationMinutes != null ||
        task.recurrenceRule != null ||
        task.subtasks.isNotEmpty() ||
        task.tags.isNotEmpty()

    if (!hasMeta) return

    val urgentDeadline = task.deadlineDate != null &&
        (task.isDeadlinePast(today) || task.isDeadlineApproaching(today))

    val metaString = buildAnnotatedString {
        var first = true
        fun appendSep() {
            if (!first) {
                withStyle(SpanStyle(color = mutedColor.copy(alpha = 0.55f))) {
                    append("  ·  ")
                }
            }
            first = false
        }

        if (project != null) {
            appendSep()
            withStyle(SpanStyle(color = mutedColor, fontWeight = FontWeight.Medium)) {
                append(project.name)
            }
        }

        val scheduledDate = task.scheduledDate
        if (scheduledDate != null && scheduledDate != today) {
            appendSep()
            val overdue = task.isOverdueScheduled(today)
            withStyle(SpanStyle(color = if (overdue) warningColor else mutedColor)) {
                append(formatShortDatePt(scheduledDate, today))
            }
        }

        if (task.scheduledTime != null) {
            appendSep()
            val timeColor = when {
                task.reminderUrgent -> errorColor
                task.reminderEnabled -> subtleAccent
                else -> mutedColor
            }
            withStyle(
                SpanStyle(
                    color = timeColor,
                    fontWeight = if (task.reminderEnabled) FontWeight.Medium else FontWeight.Normal
                )
            ) {
                append(formatTimePt(task.scheduledTime))
            }
        }

        if (task.deadlineDate != null) {
            appendSep()
            withStyle(
                SpanStyle(
                    color = if (urgentDeadline) errorColor else warningColor,
                    fontWeight = if (urgentDeadline) FontWeight.SemiBold else FontWeight.Normal
                )
            ) {
                append("Prazo ${formatShortDatePt(task.deadlineDate, today)}")
            }
        }

        if (task.durationMinutes != null) {
            appendSep()
            withStyle(SpanStyle(color = mutedColor)) {
                append(formatDurationPt(task.durationMinutes))
            }
        }

        if (task.recurrenceRule != null) {
            appendSep()
            withStyle(SpanStyle(color = mutedColor)) {
                append(task.recurrenceRule.toDisplayPt())
            }
        }

        if (task.subtasks.isNotEmpty()) {
            appendSep()
            withStyle(SpanStyle(color = mutedColor)) {
                append("${task.completedSubtasksCount}/${task.subtasks.size} etapas")
            }
        }

        task.tags.take(2).forEach { tag ->
            appendSep()
            withStyle(SpanStyle(color = mutedColor)) {
                append("@$tag")
            }
        }
    }

    Spacer(Modifier.height(4.dp))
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
        } else if (task.reminderEnabled && task.scheduledTime != null) {
            Icon(
                imageVector = Icons.Outlined.Alarm,
                contentDescription = null,
                tint = if (task.reminderUrgent) errorColor else subtleAccent,
                modifier = Modifier.size(12.dp)
            )
        }
        Text(
            text = metaString,
            style = MaterialTheme.typography.labelMedium.copy(
                fontFeatureSettings = "tnum"
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun DailyProgressWavyHeader(
    completedCount: Int,
    totalCount: Int,
    modifier: Modifier = Modifier
) {
    val rawProgress = if (totalCount == 0) 0f else completedCount.toFloat() / totalCount
    val animatedProgress by animateFloatAsState(
        targetValue = rawProgress.coerceIn(0f, 1f),
        animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec(),
        label = "DailyWavyProgress"
    )
    val reducedMotion = LocalReducedMotion.current
    val waveActive = !reducedMotion && totalCount > 0 && completedCount < totalCount

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Text(
                text = when {
                    totalCount == 0 -> "Nenhuma tarefa planejada para hoje"
                    completedCount == totalCount -> "Todas as $totalCount concluídas"
                    else -> "$completedCount de $totalCount concluídas"
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (totalCount > 0) {
                Text(
                    text = "${(rawProgress * 100).toInt()}%",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = MorayDisplayFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontFeatureSettings = "tnum"
                    ),
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        LinearWavyProgressIndicator(
            progress = { animatedProgress },
            amplitude = { if (waveActive) 0.75f else 0f },
            trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            stopSize = 0.dp,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ExpressiveEmptyState(
    title: String,
    subtitle: String,
    polygon: RoundedPolygon = MaterialShapes.Sunny,
    icon: ImageVector = Icons.Outlined.Check,
    actionLabel: String? = null,
    actionIcon: ImageVector? = null,
    onAction: (() -> Unit)? = null,
    compact: Boolean = false,
    modifier: Modifier = Modifier
) {
    val reducedMotion = LocalReducedMotion.current
    val rotation by if (!reducedMotion) {
        rememberInfiniteTransition(label = "EmptyShapeSpin").animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 36000),
                repeatMode = RepeatMode.Restart
            ),
            label = "EmptyShapeRotation"
        )
    } else {
        remember { androidx.compose.runtime.mutableFloatStateOf(0f) }
    }
    val badgeShape = polygon.toShape()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                horizontal = 28.dp,
                vertical = if (compact) 16.dp else 24.dp
            ),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(contentAlignment = Alignment.Center) {
            Box(
                modifier = Modifier
                    .size(if (compact) 54.dp else 64.dp)
                    .graphicsLayer { rotationZ = rotation }
                    .clip(badgeShape)
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            )
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(if (compact) 22.dp else 26.dp)
            )
        }
        Spacer(Modifier.height(if (compact) 12.dp else 14.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        if (actionLabel != null && onAction != null) {
            Spacer(Modifier.height(16.dp))
            FilledTonalButton(onClick = onAction) {
                if (actionIcon != null) {
                    Icon(
                        imageVector = actionIcon,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                }
                Text(actionLabel, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

/**
 * Controle segmentado M3 Expressive com silêncio visual:
 * - Usa contraste tonal neutro (`surfaceContainerLowest` ativo sobre trilha `surfaceContainer`)
 *   para preservar o orçamento de 10% do acento principal, mantendo o morph elástico M3E.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun <T> MoraySegmentedButtonGroup(
    options: List<T>,
    selected: T,
    labelFor: (T) -> String,
    onSelect: (T) -> Unit,
    prominent: Boolean = false,
    modifier: Modifier = Modifier
) {
    val motionScheme = MaterialTheme.motionScheme
    val reducedMotion = LocalReducedMotion.current

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            options.forEachIndexed { index, option ->
                val isSelected = option == selected
                val isFirst = index == 0
                val isLast = index == options.lastIndex
                val interactionSource = remember { MutableInteractionSource() }
                val isPressed by interactionSource.collectIsPressedAsState()

                val startCorner by animateDpAsState(
                    targetValue = when {
                        isSelected || isFirst -> 15.dp
                        else -> 8.dp
                    },
                    animationSpec = motionScheme.fastSpatialSpec(),
                    label = "SegStartCorner"
                )
                val endCorner by animateDpAsState(
                    targetValue = when {
                        isSelected || isLast -> 15.dp
                        else -> 8.dp
                    },
                    animationSpec = motionScheme.fastSpatialSpec(),
                    label = "SegEndCorner"
                )
                val containerColor by animateColorAsState(
                    targetValue = when {
                        isSelected && prominent -> MaterialTheme.colorScheme.primary
                        isSelected -> MaterialTheme.colorScheme.surfaceContainerLowest
                        else -> Color.Transparent
                    },
                    animationSpec = motionScheme.fastEffectsSpec(),
                    label = "SegBgColor"
                )
                val contentColor by animateColorAsState(
                    targetValue = when {
                        isSelected && prominent -> MaterialTheme.colorScheme.onPrimary
                        isSelected -> MaterialTheme.colorScheme.onSurface
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    animationSpec = motionScheme.fastEffectsSpec(),
                    label = "SegContentColor"
                )
                val pressScale by animateFloatAsState(
                    targetValue = if (isPressed && !reducedMotion) 0.97f else 1f,
                    animationSpec = motionScheme.fastSpatialSpec(),
                    label = "SegPressScale"
                )

                val shape = RoundedCornerShape(
                    topStart = startCorner,
                    bottomStart = startCorner,
                    topEnd = endCorner,
                    bottomEnd = endCorner
                )

                Surface(
                    shape = shape,
                    color = containerColor,
                    contentColor = contentColor,
                    border = if (isSelected && !prominent) {
                        BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.8f))
                    } else {
                        null
                    },
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .heightIn(min = 38.dp)
                        .graphicsLayer {
                            scaleX = pressScale
                            scaleY = pressScale
                        }
                        .clip(shape)
                        .clickable(
                            interactionSource = interactionSource,
                            indication = null,
                            role = Role.RadioButton
                        ) {
                            if (!isSelected) onSelect(option)
                        }
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 6.dp, vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = labelFor(option),
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                            ),
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}
