package com.moray.todo.ui.focus

import android.os.Build
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.CircularWavyProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.moray.todo.core.designsystem.ExpressiveTaskCheckbox
import com.moray.todo.core.designsystem.LocalAnimatedVisibilityScope
import com.moray.todo.core.designsystem.LocalReducedMotion
import com.moray.todo.core.designsystem.LocalSharedTransitionScope
import com.moray.todo.core.designsystem.MorayDisplayFontFamily
import com.moray.todo.core.designsystem.MorayHairline
import com.moray.todo.core.designsystem.MoraySegmentedButtonGroup
import com.moray.todo.domain.model.Priority
import com.moray.todo.domain.model.Subtask
import com.moray.todo.domain.model.Task
import com.moray.todo.ui.FocusSessionState

@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalSharedTransitionApi::class)
@Composable
fun FocusModeOverlay(
    session: FocusSessionState,
    linkedTask: Task?,
    onToggleRunning: () -> Unit,
    onSelectPresetMinutes: (Int) -> Unit,
    onToggleSubtask: (Subtask) -> Unit,
    onCompleteLinkedTask: (Task) -> Unit,
    onMinimize: () -> Unit,
    onStop: () -> Unit,
    modifier: Modifier = Modifier
) {
    val reducedMotion = LocalReducedMotion.current
    val motionScheme = MaterialTheme.motionScheme
    val sharedScope = LocalSharedTransitionScope.current
    val animScope = LocalAnimatedVisibilityScope.current
    val presets = listOf(15, 25, 45, 50)
    val enableSharedBounds = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
        !reducedMotion && sharedScope != null && animScope != null

    val sharedTimerModifier = if (enableSharedBounds) {
        with(sharedScope!!) {
            Modifier.sharedBounds(
                sharedContentState = rememberSharedContentState(key = "focus_timer"),
                animatedVisibilityScope = animScope!!,
                boundsTransform = { _, _ -> motionScheme.defaultSpatialSpec() }
            )
        }
    } else {
        Modifier
    }

    val hasSubtasks = linkedTask != null && linkedTask.subtasks.isNotEmpty()
    val isCompactHeight = LocalConfiguration.current.screenHeightDp < 680
    val ringSize = when {
        isCompactHeight && hasSubtasks -> 176.dp
        isCompactHeight -> 204.dp
        hasSubtasks -> 228.dp
        else -> 252.dp
    }
    val timerStyle = if (isCompactHeight) {
        MaterialTheme.typography.displayLarge.copy(
            fontSize = 46.sp,
            lineHeight = 50.sp,
            fontFeatureSettings = "tnum"
        )
    } else {
        MaterialTheme.typography.displayLarge.copy(
            fontFeatureSettings = "tnum"
        )
    }

    Surface(
        color = MaterialTheme.colorScheme.surface,
        modifier = modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onMinimize) {
                        Icon(
                            Icons.Outlined.KeyboardArrowDown,
                            contentDescription = "Minimizar foco",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = "Modo Foco",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    IconButton(onClick = onStop) {
                        Icon(
                            Icons.Outlined.Close,
                            contentDescription = "Encerrar foco",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(Modifier.height(if (isCompactHeight) 6.dp else 12.dp))

                Text(
                    text = linkedTask?.title ?: session.taskTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 12.dp)
                )

                if (!hasSubtasks && !isCompactHeight) {
                    Spacer(Modifier.weight(0.55f))
                } else {
                    Spacer(Modifier.height(if (isCompactHeight) 16.dp else 26.dp))
                }

                // Anel ondulado M3E com silêncio visual e tipografia tabular editorial
                Box(
                    modifier = Modifier.size(ringSize),
                    contentAlignment = Alignment.Center
                ) {
                    CircularWavyProgressIndicator(
                        progress = { session.progress.coerceIn(0f, 1f) },
                        amplitude = { if (session.isRunning && !reducedMotion) 0.75f else 0f },
                        trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier.size(ringSize)
                    )
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = session.formattedTime,
                            style = timerStyle,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = sharedTimerModifier
                        )
                        Spacer(Modifier.height(4.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (session.isRunning) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.outline
                                        }
                                    )
                            )
                            Text(
                                text = if (session.isRunning) "Em fluxo" else "Pausado",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Spacer(Modifier.height(if (isCompactHeight) 18.dp else 28.dp))

                MoraySegmentedButtonGroup(
                    options = presets,
                    selected = session.totalSeconds / 60,
                    labelFor = { "${it}m" },
                    onSelect = onSelectPresetMinutes,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )

                Spacer(Modifier.height(if (isCompactHeight) 16.dp else 22.dp))

                // Controles principais na zona do polegar (cabe confortavelmente em 360dp)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { onSelectPresetMinutes((session.totalSeconds / 60).coerceAtLeast(1)) },
                        modifier = Modifier
                            .size(50.dp)
                            .background(MaterialTheme.colorScheme.surfaceContainer, RoundedCornerShape(16.dp))
                    ) {
                        Icon(
                            Icons.Outlined.Refresh,
                            contentDescription = "Reiniciar timer",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    FilledIconButton(
                        onClick = onToggleRunning,
                        shape = RoundedCornerShape(26.dp),
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier.size(width = 104.dp, height = 56.dp)
                    ) {
                        Icon(
                            imageVector = if (session.isRunning) Icons.Outlined.Pause else Icons.Outlined.PlayArrow,
                            contentDescription = if (session.isRunning) "Pausar" else "Retomar",
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    if (linkedTask != null && !linkedTask.isCompleted) {
                        FilledTonalButton(
                            onClick = {
                                onCompleteLinkedTask(linkedTask)
                                onStop()
                            },
                            shape = RoundedCornerShape(16.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                            modifier = Modifier.height(50.dp)
                        ) {
                            Icon(
                                Icons.Outlined.CheckCircle,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(5.dp))
                            Text("Concluir", maxLines = 1, softWrap = false)
                        }
                    }
                }

                if (!hasSubtasks && !isCompactHeight) {
                    Spacer(Modifier.weight(1f))
                } else if (hasSubtasks) {
                    val taskWithSubtasks = linkedTask!!
                    Spacer(Modifier.height(if (isCompactHeight) 14.dp else 24.dp))
                    MorayHairline()
                    Spacer(Modifier.height(6.dp))
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .heightIn(min = 100.dp)
                    ) {
                        item(key = "focus_sub_hdr") {
                            Text(
                                text = "Etapas desta tarefa",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp)
                            )
                        }
                        itemsIndexed(taskWithSubtasks.subtasks, key = { _, it -> it.id }) { idx, sub ->
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    ExpressiveTaskCheckbox(
                                        checked = sub.isCompleted,
                                        priority = Priority.NONE,
                                        onCheckedChange = { onToggleSubtask(sub) }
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
                                }
                                if (idx < taskWithSubtasks.subtasks.lastIndex) {
                                    MorayHairline(modifier = Modifier.padding(start = 48.dp))
                                }
                            }
                        }
                    }
                }
        }
    }
}

/**
 * Mini-barra flutuante de foco com presença calma e borda hairline.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalSharedTransitionApi::class)
@Composable
fun FloatingFocusMiniBar(
    session: FocusSessionState,
    onExpand: () -> Unit,
    onToggleRunning: () -> Unit,
    onStop: () -> Unit,
    modifier: Modifier = Modifier
) {
    val reducedMotion = LocalReducedMotion.current
    val motionScheme = MaterialTheme.motionScheme
    val sharedScope = LocalSharedTransitionScope.current
    val miniBarShape = RoundedCornerShape(20.dp)

    AnimatedVisibility(
        visible = session.active && session.minimized,
        enter = if (reducedMotion) fadeIn(tween(150)) else slideInVertically(initialOffsetY = { it }) + fadeIn(),
        exit = if (reducedMotion) fadeOut(tween(120)) else slideOutVertically(targetOffsetY = { it }) + fadeOut(),
        modifier = modifier
    ) {
        val animScope = this
        val enableShared = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !reducedMotion && sharedScope != null
        CompositionLocalProvider(LocalAnimatedVisibilityScope provides animScope) {
            val sharedTimerModifier = if (enableShared) {
                with(sharedScope!!) {
                    Modifier.sharedBounds(
                        sharedContentState = rememberSharedContentState(key = "focus_timer"),
                        animatedVisibilityScope = animScope,
                        boundsTransform = { _, _ -> motionScheme.defaultSpatialSpec() }
                    )
                }
            } else {
                Modifier
            }

            Surface(
                shape = miniBarShape,
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant),
                shadowElevation = 2.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .clickable(onClick = onExpand)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(
                                if (session.isRunning) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.outline
                                }
                            )
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = session.formattedTime,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = MorayDisplayFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontFeatureSettings = "tnum"
                        ),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = sharedTimerModifier
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = session.taskTitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onToggleRunning) {
                        Icon(
                            imageVector = if (session.isRunning) Icons.Outlined.Pause else Icons.Outlined.PlayArrow,
                            contentDescription = if (session.isRunning) "Pausar foco" else "Retomar foco",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    IconButton(onClick = onStop) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = "Fechar foco",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
