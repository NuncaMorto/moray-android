package com.moray.todo.ui.sheets

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.Computer
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material.icons.outlined.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.moray.todo.core.designsystem.LocalReducedMotion
import com.moray.todo.core.designsystem.MorayDisplayFontFamily
import com.moray.todo.core.designsystem.MorayHairline
import com.moray.todo.core.designsystem.formatShortDatePt
import com.moray.todo.core.designsystem.formatTimePt
import com.moray.todo.domain.model.Priority
import com.moray.todo.domain.model.Project
import com.moray.todo.domain.nlp.PortugueseTaskNlpParser
import com.moray.todo.domain.sync.ConflictResolutionChoice
import com.moray.todo.domain.sync.SyncConflict
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.LocalTime
import kotlin.math.sin

/**
 * Folha calma de Captura por Voz (Figma Página 31):
 * - Onda em cápsulas (zero esfera neon de IA), respeitando LocalReducedMotion.
 * - Prévia estruturada em tempo real (máx. 2 pills: Data/Hora + Projeto) via NLP PT-BR offline.
 * - Funciona com SpeechRecognizer local e possui fallback direto para microfone do sistema ou edição.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VoiceCaptureBottomSheet(
    projects: List<Project>,
    today: LocalDate,
    onFallbackSystemVoice: () -> Unit,
    onDismiss: () -> Unit,
    onConfirmTask: (
        rawText: String,
        overrideDate: LocalDate?,
        overrideTime: LocalTime?,
        overrideDeadline: LocalDate?,
        overridePriority: Priority?,
        overrideProjectId: String?
    ) -> Unit
) {
    val context = LocalContext.current
    val reducedMotion = LocalReducedMotion.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var transcript by remember { mutableStateOf("") }
    var isListening by remember { mutableStateOf(false) }
    var elapsedSeconds by remember { mutableIntStateOf(0) }
    var statusLabel by remember { mutableStateOf("Toque para falar ou digite") }
    var rmsLevel by remember { mutableStateOf(0.25f) }

    val parsed = remember(transcript, today) {
        if (transcript.isBlank()) null else PortugueseTaskNlpParser.parse(transcript, today = today)
    }

    val recognizerAvailable = remember(context) {
        SpeechRecognizer.isRecognitionAvailable(context)
    }

    var speechRecognizer by remember { mutableStateOf<SpeechRecognizer?>(null) }

    fun startListeningInternal() {
        if (!recognizerAvailable) {
            onDismiss()
            onFallbackSystemVoice()
            return
        }
        runCatching {
            speechRecognizer?.destroy()
            val sr = SpeechRecognizer.createSpeechRecognizer(context)
            sr.setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) {
                    isListening = true
                    statusLabel = "Ouvindo · Transcrição no aparelho"
                }

                override fun onBeginningOfSpeech() {
                    isListening = true
                }

                override fun onRmsChanged(rmsdB: Float) {
                    rmsLevel = ((rmsdB + 2f) / 12f).coerceIn(0.15f, 1f)
                }

                override fun onBufferReceived(buffer: ByteArray?) = Unit
                override fun onEndOfSpeech() {
                    isListening = false
                    statusLabel = "Revise os campos antes de salvar"
                }

                override fun onError(error: Int) {
                    isListening = false
                    statusLabel = if (transcript.isBlank()) {
                        "Não captou áudio · tente de novo ou edite abaixo"
                    } else {
                        "Transcrição pronta para revisão"
                    }
                }

                override fun onResults(results: Bundle?) {
                    val spoken = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        ?.firstOrNull()?.trim()
                    if (!spoken.isNullOrBlank()) {
                        transcript = spoken
                    }
                    isListening = false
                    statusLabel = "Revise os campos antes de salvar"
                }

                override fun onPartialResults(partialResults: Bundle?) {
                    val partial = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        ?.firstOrNull()?.trim()
                    if (!partial.isNullOrBlank()) {
                        transcript = partial
                    }
                }

                override fun onEvent(eventType: Int, params: Bundle?) = Unit
            })
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, "pt-BR")
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            }
            speechRecognizer = sr
            isListening = true
            elapsedSeconds = 0
            statusLabel = "Ouvindo · Transcrição no aparelho"
            sr.startListening(intent)
        }.onFailure {
            isListening = false
            onDismiss()
            onFallbackSystemVoice()
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startListeningInternal()
        } else {
            statusLabel = "Permissão de microfone negada · use o teclado ou o ditado do sistema"
        }
    }

    fun requestOrStartListening() {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            startListeningInternal()
        } else {
            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    LaunchedEffect(isListening) {
        if (isListening) {
            while (isListening) {
                delay(1000L)
                elapsedSeconds++
            }
        }
    }

    LaunchedEffect(Unit) {
        if (recognizerAvailable && ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            startListeningInternal()
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            runCatching { speechRecognizer?.stopListening() }
            runCatching { speechRecognizer?.destroy() }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Cabeçalho: ponto de estado + rótulo + contador tabular
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(
                                if (isListening) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.outline
                            )
                    )
                    Text(
                        text = statusLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (isListening) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = "%d:%02d".format(elapsedSeconds / 60, elapsedSeconds % 60),
                    style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Card limpo de transcrição + máx. 2 pills NLP detectados (Data/Hora + Projeto)
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = transcript,
                        onValueChange = { transcript = it },
                        placeholder = {
                            Text(
                                "Ex.: Revisar contrato amanhã às 14h #Pessoal",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        },
                        textStyle = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                        minLines = 2,
                        maxLines = 4,
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (parsed != null) {
                        val dateTimePill = buildString {
                            parsed.scheduledDate?.let { append(formatShortDatePt(it, today)) }
                            parsed.scheduledTime?.let {
                                if (isNotEmpty()) append(" · ")
                                append(formatTimePt(it))
                            }
                        }
                        val matchedProject = parsed.projectName?.let { raw ->
                            projects.firstOrNull { it.name.equals(raw, ignoreCase = true) }?.name ?: raw
                        }

                        if (dateTimePill.isNotEmpty() || matchedProject != null) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (dateTimePill.isNotEmpty()) {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.CalendarToday,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                                modifier = Modifier.size(13.dp)
                                            )
                                            Text(
                                                text = dateTimePill,
                                                style = MaterialTheme.typography.labelMedium.copy(
                                                    fontFeatureSettings = "tnum"
                                                ),
                                                color = MaterialTheme.colorScheme.onPrimaryContainer
                                            )
                                        }
                                    }
                                }
                                if (matchedProject != null) {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = MaterialTheme.colorScheme.secondaryContainer
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.Folder,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                                modifier = Modifier.size(13.dp)
                                            )
                                            Text(
                                                text = matchedProject,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.onSecondaryContainer
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Onda calma em cápsulas (zero esfera neon)
            CalmCapsuleWaveform(
                active = isListening,
                level = rmsLevel,
                reducedMotion = reducedMotion,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(38.dp)
            )

            // Rodapé com ações diretas
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilledTonalButton(
                    onClick = {
                        if (isListening) {
                            runCatching { speechRecognizer?.stopListening() }
                            isListening = false
                            statusLabel = "Pausado · edite ou confirme"
                        } else {
                            requestOrStartListening()
                        }
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = if (isListening) Icons.Outlined.Stop else Icons.Outlined.Mic,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(if (isListening) "Pausar" else "Falar")
                }

                Button(
                    enabled = transcript.isNotBlank(),
                    onClick = {
                        runCatching { speechRecognizer?.stopListening() }
                        val resolvedProjId = parsed?.projectName?.let { raw ->
                            projects.firstOrNull { it.name.equals(raw, ignoreCase = true) }?.id
                        }
                        onConfirmTask(
                            transcript.trim(),
                            parsed?.scheduledDate,
                            parsed?.scheduledTime,
                            parsed?.deadlineDate,
                            parsed?.priority,
                            resolvedProjId
                        )
                        onDismiss()
                    },
                    modifier = Modifier.weight(1.3f)
                ) {
                    Text(if (isListening) "Parar e salvar" else "Criar tarefa")
                }
            }
        }
    }
}

@Composable
private fun CalmCapsuleWaveform(
    active: Boolean,
    level: Float,
    reducedMotion: Boolean,
    modifier: Modifier = Modifier
) {
    val barCount = 19
    val phase = if (active && !reducedMotion) {
        val transition = rememberInfiniteTransition(label = "voice_wave")
        transition.animateFloat(
            initialValue = 0f,
            targetValue = 6.2831855f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1200, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "wave_phase"
        ).value
    } else {
        0f
    }

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (i in 0 until barCount) {
            val centerBias = 1f - (kotlin.math.abs(i - barCount / 2f) / (barCount / 2f))
            val dynamicAmp = if (active) {
                val wave = if (reducedMotion) 0.5f else (0.5f + 0.5f * sin(phase + i * 0.55f))
                (0.2f + centerBias * 0.8f * (0.45f + level * 0.55f) * wave).coerceIn(0.16f, 1f)
            } else {
                (0.16f + centerBias * 0.14f)
            }
            Box(
                modifier = Modifier
                    .width(3.5.dp)
                    .height((8 + dynamicAmp * 26).dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(
                        if (active) MaterialTheme.colorScheme.primary.copy(alpha = 0.45f + centerBias * 0.55f)
                        else MaterialTheme.colorScheme.outlineVariant
                    )
            )
        }
    }
}

/**
 * Folha humana de Offline-First & Resolução de Conflitos Android ↔ Desktop (Figma Página 23):
 * - Mostra fila local pendente quando não há conflitos.
 * - Quando há conflito, compara lado a lado "Este aparelho" vs "Windows · Moray Desktop"
 *   com opção garantida de "Salvar ambas como cópia separada" (zero perda de dados).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConflictResolutionBottomSheet(
    pendingCount: Int,
    conflicts: List<SyncConflict>,
    today: LocalDate,
    onResolveConflict: (SyncConflict, ConflictResolutionChoice) -> Unit,
    onExportNow: () -> Unit,
    onImportMerge: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val activeConflict = conflicts.firstOrNull()
    var selectedChoice by remember(activeConflict?.taskId) {
        mutableStateOf(ConflictResolutionChoice.KEEP_LOCAL)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (activeConflict == null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CloudOff,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                    Column {
                        Text(
                            text = "Dados protegidos localmente",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = MorayDisplayFontFamily
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (pendingCount > 0) {
                                "$pendingCount alteração(ões) salva(s) no aparelho aguardando envio"
                            } else {
                                "Todas as tarefas estão salvas offline com segurança"
                            },
                            style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                MorayHairline()

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            onDismiss()
                            onExportNow()
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Exportar JSON")
                    }
                    OutlinedButton(
                        onClick = {
                            onDismiss()
                            onImportMerge()
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Mesclar Desktop")
                    }
                }
            } else {
                Text(
                    text = "Editado em dois aparelhos",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontFamily = MorayDisplayFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${activeConflict.localTask.title} · Escolha qual versão manter ou salve ambas sem perder nada.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                ConflictVersionCard(
                    title = "Este aparelho · Android",
                    icon = Icons.Outlined.PhoneAndroid,
                    task = activeConflict.localTask,
                    today = today,
                    selected = selectedChoice == ConflictResolutionChoice.KEEP_LOCAL,
                    onClick = { selectedChoice = ConflictResolutionChoice.KEEP_LOCAL }
                )

                ConflictVersionCard(
                    title = activeConflict.remoteSourceLabel,
                    icon = Icons.Outlined.Computer,
                    task = activeConflict.remoteTask,
                    today = today,
                    selected = selectedChoice == ConflictResolutionChoice.KEEP_REMOTE,
                    onClick = { selectedChoice = ConflictResolutionChoice.KEEP_REMOTE }
                )

                Button(
                    onClick = { onResolveConflict(activeConflict, selectedChoice) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        if (selectedChoice == ConflictResolutionChoice.KEEP_LOCAL) {
                            "Manter versão deste aparelho"
                        } else {
                            "Manter versão do Desktop"
                        }
                    )
                }

                TextButton(
                    onClick = {
                        onResolveConflict(activeConflict, ConflictResolutionChoice.SAVE_BOTH_AS_COPY)
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Salvar ambas como cópia separada",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@Composable
private fun ConflictVersionCard(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    task: com.moray.todo.domain.model.Task,
    today: LocalDate,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 0.75.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                RadioButton(selected = selected, onClick = onClick)
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    val scheduleText = buildString {
                        task.scheduledDate?.let { append(formatShortDatePt(it, today)) } ?: append("Sem data")
                        task.scheduledTime?.let { append(" · ${formatTimePt(it)}") }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Quando",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = scheduleText,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontFeatureSettings = "tnum"
                            ),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Prioridade",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = task.priority.labelPt,
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            if (task.notesMarkdown.isNotBlank()) {
                Text(
                    text = task.notesMarkdown,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
