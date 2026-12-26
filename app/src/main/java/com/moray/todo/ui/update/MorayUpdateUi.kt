package com.moray.todo.ui.update

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.moray.todo.BuildConfig
import com.moray.todo.core.designsystem.LocalReducedMotion
import com.moray.todo.core.designsystem.MarkdownNotesView
import com.moray.todo.core.designsystem.MorayHairline
import com.moray.todo.core.update.AppUpdateReleaseInfo
import com.moray.todo.core.update.MorayUpdateManager
import com.moray.todo.core.update.MorayUpdateUiState
import java.util.Locale

/**
 * Faixa editorial flutuante e não-bloqueante no topo quando há atualização disponível,
 * download em segundo plano ou pacote verificado pronto para instalar.
 * Automaticamente oculta durante o handoff para a tela de contexto do Android.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun MorayUpdateBanner(
    state: MorayUpdateUiState,
    visible: Boolean,
    onOpenSheet: () -> Unit,
    onInstallNow: () -> Unit,
    onDismissBanner: () -> Unit,
    modifier: Modifier = Modifier
) {
    val reducedMotion = LocalReducedMotion.current
    val motionScheme = MaterialTheme.motionScheme
    val dismissThresholdPx = with(LocalDensity.current) { 32.dp.toPx() }
    val stateKey = state.tagNameOrNull ?: state::class.simpleName.orEmpty()
    var dragOffsetY by remember(stateKey) { mutableFloatStateOf(0f) }

    val enter = if (reducedMotion) {
        EnterTransition.None
    } else {
        slideInVertically(
            initialOffsetY = { -it },
            animationSpec = motionScheme.defaultSpatialSpec()
        ) + fadeIn(tween(180))
    }
    val exit = if (reducedMotion) {
        ExitTransition.None
    } else {
        slideOutVertically(
            targetOffsetY = { -it },
            animationSpec = tween(160)
        ) + fadeOut(tween(140))
    }

    AnimatedVisibility(
        visible = visible && state.isBannerVisible,
        enter = enter,
        exit = exit,
        modifier = modifier
    ) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
            border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant),
            shadowElevation = 6.dp,
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxWidth()
                .graphicsLayer { translationY = dragOffsetY.coerceAtMost(0f) }
                .pointerInput(stateKey) {
                    detectVerticalDragGestures(
                        onDragEnd = {
                            if (dragOffsetY < -dismissThresholdPx && state is MorayUpdateUiState.Available) {
                                onDismissBanner()
                            }
                            dragOffsetY = 0f
                        },
                        onDragCancel = { dragOffsetY = 0f },
                        onVerticalDrag = { _, dragAmount ->
                            dragOffsetY = (dragOffsetY + dragAmount).coerceIn(-dismissThresholdPx * 2.5f, 0f)
                        }
                    )
                }
                .clip(RoundedCornerShape(18.dp))
                .clickable(onClick = if (state is MorayUpdateUiState.ReadyToInstall) onInstallNow else onOpenSheet)
        ) {
            when (state) {
                is MorayUpdateUiState.Available -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 14.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary)
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Atualização ${state.info.tagName} disponível",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "v${BuildConfig.VERSION_NAME} → ${state.info.tagName} · Toque para ver",
                                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        TextButton(onClick = onOpenSheet) {
                            Text("Ver", maxLines = 1, softWrap = false)
                        }
                        IconButton(
                            onClick = onDismissBanner,
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = "Dispensar aviso de atualização",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                is MorayUpdateUiState.Downloading -> {
                    val pct = (state.progress * 100f).toInt().coerceIn(0, 100)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Baixando ${state.info.tagName}...",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (state.totalBytes > 0L) "$pct%" else formatBytes(state.downloadedBytes),
                                style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        if (state.totalBytes > 0L) {
                            LinearProgressIndicator(
                                progress = { state.progress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(4.dp)
                                    .clip(CircleShape)
                            )
                        } else {
                            LinearProgressIndicator(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(4.dp)
                                    .clip(CircleShape)
                            )
                        }
                    }
                }

                is MorayUpdateUiState.Verifying -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Security,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Verificando integridade SHA-256 de ${state.info.tagName}...",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                is MorayUpdateUiState.NeedsInstallPermission -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 14.dp, end = 8.dp, top = 10.dp, bottom = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.SystemUpdate,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = "Autorize instalar apps para concluir ${state.info.tagName}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = onOpenSheet) {
                            Text("Liberar", maxLines = 1, softWrap = false)
                        }
                    }
                }

                is MorayUpdateUiState.ReadyToInstall -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 14.dp, end = 8.dp, top = 10.dp, bottom = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.VerifiedUser,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${state.info.tagName} verificada e pronta",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Toque para abrir o instalador do Android",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        TextButton(onClick = onInstallNow) {
                            Text("Instalar", maxLines = 1, softWrap = false)
                        }
                    }
                }

                is MorayUpdateUiState.Installing -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 14.dp, end = 8.dp, top = 10.dp, bottom = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.SystemUpdate,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = "Preparando instalador do Android para ${state.info.tagName}...",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = onOpenSheet) {
                            Text("Opções", maxLines = 1, softWrap = false)
                        }
                    }
                }

                else -> Unit
            }
        }
    }
}

/**
 * Sheet editorial de atualização.
 * Ao clicar em "Instalar" ou "Permitir", o MorayUpdateManager fecha este sheet
 * imediatamente antes de abrir a tela de contexto nativa do Android.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MorayUpdateBottomSheet(
    state: MorayUpdateUiState,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            when (state) {
                is MorayUpdateUiState.Checking -> {
                    Text(
                        text = "Verificando atualizações...",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    LinearProgressIndicator(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .clip(CircleShape)
                    )
                    Text(
                        text = "Consultando GitHub Releases de Moray (v${BuildConfig.VERSION_NAME}).",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                is MorayUpdateUiState.UpToDate -> {
                    Text(
                        text = "Moray atualizado",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Você já está na versão mais recente (v${BuildConfig.VERSION_NAME}).",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = onDismiss,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Fechar")
                    }
                }

                is MorayUpdateUiState.Available -> {
                    ReleaseEditorialHeader(info = state.info)
                    SecurityIntegrityNote()
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { MorayUpdateManager.dismissBannerForCurrentRelease(context) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Depois", maxLines = 1, softWrap = false)
                        }
                        Button(
                            onClick = { MorayUpdateManager.startDownloadAndInstall(context, state.info) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.CloudDownload,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text("Baixar", maxLines = 1, softWrap = false)
                        }
                    }
                }

                is MorayUpdateUiState.Downloading -> {
                    val pct = (state.progress * 100f).toInt().coerceIn(0, 100)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Baixando ${state.info.tagName}",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (state.totalBytes > 0L) "$pct%" else formatBytes(state.downloadedBytes),
                            style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    if (state.totalBytes > 0L) {
                        LinearProgressIndicator(
                            progress = { state.progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(5.dp)
                                .clip(CircleShape)
                        )
                        Text(
                            text = "${formatBytes(state.downloadedBytes)} de ${formatBytes(state.totalBytes)}",
                            style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        LinearProgressIndicator(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(5.dp)
                                .clip(CircleShape)
                        )
                    }
                    FilledTonalButton(
                        onClick = { MorayUpdateManager.minimizeProgressToBanner() },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Continuar usando em segundo plano")
                    }
                }

                is MorayUpdateUiState.Verifying -> {
                    Text(
                        text = "Verificando integridade",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    LinearProgressIndicator(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .clip(CircleShape)
                    )
                    Text(
                        text = "Validando assinatura SHA-256 antes de chamar o instalador do Android...",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                is MorayUpdateUiState.NeedsInstallPermission -> {
                    Text(
                        text = "Permissão necessária",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "O pacote ${state.info.tagName} já foi baixado e verificado. Ative \"Permitir desta fonte\" para o Moray nas configurações do Android — ao voltar, o instalador abrirá automaticamente.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onDismiss,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Depois")
                        }
                        Button(
                            onClick = { MorayUpdateManager.openUnknownSourcesSettings(context) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Abrir ajustes", maxLines = 1, softWrap = false)
                        }
                    }
                }

                is MorayUpdateUiState.ReadyToInstall -> {
                    ReleaseEditorialHeader(info = state.info)
                    Text(
                        text = "APK verificado com SHA-256. Ao tocar em Instalar, esta janela será fechada para exibir apenas a confirmação nativa do Android.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onDismiss,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Depois")
                        }
                        Button(
                            onClick = { MorayUpdateManager.installDownloadedApk(context) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Instalar agora", maxLines = 1, softWrap = false)
                        }
                    }
                }

                is MorayUpdateUiState.Installing -> {
                    Text(
                        text = "Preparando instalação",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    LinearProgressIndicator(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .clip(CircleShape)
                    )
                    Text(
                        text = "Aguarde a confirmação nativa do Android ou abra diretamente pelo instalador padrão.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onDismiss,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Fechar", maxLines = 1, softWrap = false)
                        }
                        Button(
                            onClick = { MorayUpdateManager.installDownloadedApk(context) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Abrir instalador", maxLines = 1, softWrap = false)
                        }
                    }
                }

                is MorayUpdateUiState.Error -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ErrorOutline,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = "Não foi possível atualizar",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Text(
                        text = state.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onDismiss,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Fechar")
                        }
                        Button(
                            onClick = { MorayUpdateManager.retryFromError(context) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Tentar novamente", maxLines = 1, softWrap = false)
                        }
                    }
                }

                is MorayUpdateUiState.Idle -> Unit
            }

            Spacer(Modifier.height(6.dp))
        }
    }
}

@Composable
private fun ReleaseEditorialHeader(info: AppUpdateReleaseInfo) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = info.title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(10.dp))
            Text(
                text = if (info.isPrerelease) "Beta · ${info.tagName}" else info.tagName,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontFeatureSettings = "tnum"
                ),
                color = MaterialTheme.colorScheme.primary
            )
        }
        Text(
            text = buildString {
                append("v${BuildConfig.VERSION_NAME} → ${info.tagName}")
                if (info.apkSizeBytes > 0L) {
                    append("  ·  ")
                    append(formatBytes(info.apkSizeBytes))
                }
            },
            style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (info.releaseNotes.isNotBlank()) {
            MorayHairline(modifier = Modifier.padding(vertical = 4.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 180.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                MarkdownNotesView(markdown = info.releaseNotes)
            }
        }
    }
}

@Composable
private fun SecurityIntegrityNote() {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        MorayHairline()
        Row(
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.Security,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .size(16.dp)
                    .padding(top = 2.dp)
            )
            Text(
                text = "Integridade verificada via SHA-256 antes de instalar. Suas tarefas, projetos, etapas e configurações locais são preservados.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private fun formatBytes(bytes: Long): String {
    if (bytes <= 0L) return "0 MB"
    val mb = bytes.toDouble() / (1024.0 * 1024.0)
    return String.format(Locale.US, "%.1f MB", mb)
}
