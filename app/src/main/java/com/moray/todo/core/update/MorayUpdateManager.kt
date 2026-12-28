package com.moray.todo.core.update

import android.app.Activity
import android.app.PendingIntent
import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.PackageInstaller
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import com.moray.todo.BuildConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.lang.ref.WeakReference
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import java.util.Locale

sealed interface MorayUpdateUiState {
    data object Idle : MorayUpdateUiState
    data object Checking : MorayUpdateUiState
    data class UpToDate(val checkedAtEpochMs: Long, val isManualCheck: Boolean) : MorayUpdateUiState
    data class Available(
        val info: AppUpdateReleaseInfo,
        val bannerDismissed: Boolean = false
    ) : MorayUpdateUiState

    data class Downloading(
        val info: AppUpdateReleaseInfo,
        val progress: Float,
        val downloadedBytes: Long,
        val totalBytes: Long,
        val minimized: Boolean = false
    ) : MorayUpdateUiState

    data class Verifying(
        val info: AppUpdateReleaseInfo,
        val minimized: Boolean = false
    ) : MorayUpdateUiState

    data class NeedsInstallPermission(
        val info: AppUpdateReleaseInfo,
        val apkFilePath: String
    ) : MorayUpdateUiState

    data class ReadyToInstall(
        val info: AppUpdateReleaseInfo,
        val apkFilePath: String,
        val installerOpened: Boolean = false
    ) : MorayUpdateUiState

    data class Installing(val info: AppUpdateReleaseInfo) : MorayUpdateUiState

    data class Error(
        val message: String,
        val info: AppUpdateReleaseInfo? = null
    ) : MorayUpdateUiState

    val isBannerVisible: Boolean
        get() = when (this) {
            is Available -> !bannerDismissed
            is Downloading -> minimized
            is Verifying -> minimized
            is NeedsInstallPermission -> true
            is ReadyToInstall -> true
            is Installing -> true
            else -> false
        }

    val tagNameOrNull: String?
        get() = when (this) {
            is Available -> info.tagName
            is Downloading -> info.tagName
            is Verifying -> info.tagName
            is NeedsInstallPermission -> info.tagName
            is ReadyToInstall -> info.tagName
            is Installing -> info.tagName
            is Error -> info?.tagName
            else -> null
        }
}

/**
 * Gerenciador de atualizações in-app via GitHub Releases (`NuncaMorto/moray-android`).
 *
 * Projetado especificamente para **não conflitar com a tela de contexto do Android**:
 * - Fecha o ModalBottomSheet interno e aguarda o detach da janela (`SHEET_DETACH_DELAY_MS`)
 *   ANTES de chamar `startActivity` para o instalador nativo ou tela de permissões,
 *   eliminando sobreposição de scrims, foco roubado ou bloqueio de toques.
 * - No retorno ao app (`onActivityResumed` / `onWindowFocusChanged`), nunca força modal
 *   bloqueante e recupera automaticamente de sessões interrompidas ou process death.
 */
object MorayUpdateManager {

    const val ACTION_INSTALL_SESSION_RESULT = "com.moray.todo.ACTION_UPDATE_INSTALL_RESULT"

    private const val PREFS_NAME = "moray_updater_prefs"
    private const val KEY_LAST_CHECK_MS = "last_check_ms"
    private const val KEY_DISMISSED_TAG = "dismissed_tag"
    private const val KEY_BETA_CHANNEL = "beta_channel_enabled"
    private const val KEY_PENDING_RELAUNCH = "pending_auto_relaunch"
    private const val KEY_PENDING_APK_PATH = "pending_apk_path"
    private const val KEY_PENDING_TARGET_VERSION_CODE = "pending_target_vc"
    private const val KEY_LAST_INSTALL_ERROR = "last_install_error"
    private const val KEY_CACHED_RELEASE_JSON = "cached_release_json"

    private const val AUTO_CHECK_INTERVAL_MS = 30L * 60L * 1000L
    private const val PENDING_APK_MAX_AGE_MS = 24L * 60L * 60L * 1000L
    private const val STALE_SESSION_AGE_MS = 60L * 60L * 1000L
    private const val SHEET_DETACH_DELAY_MS = 120L
    private const val MAX_TEXT_RESPONSE_BYTES = 512 * 1024
    private const val CONNECT_TIMEOUT_MS = 10_000
    private const val READ_TIMEOUT_MS = 20_000
    private const val MAX_REDIRECTS = 5
    private const val APK_MIME_TYPE = "application/vnd.android.package-archive"

    private val ioScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val mainScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val jobLock = Any()

    private val _state = MutableStateFlow<MorayUpdateUiState>(MorayUpdateUiState.Idle)
    val state: StateFlow<MorayUpdateUiState> = _state.asStateFlow()

    private val _isSheetOpen = MutableStateFlow(false)
    val isSheetOpen: StateFlow<Boolean> = _isSheetOpen.asStateFlow()

    private val _installerHandoffActive = MutableStateFlow(false)
    val installerHandoffActive: StateFlow<Boolean> = _installerHandoffActive.asStateFlow()

    @Volatile
    private var activeCheckJob: Job? = null
    @Volatile
    private var activeDownloadJob: Job? = null
    private var foregroundActivityRef: WeakReference<Activity>? = null
    @Volatile
    private var pendingConfirmIntent: Intent? = null

    private fun prefs(context: Context): SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private fun updatesCacheDir(context: Context): File =
        File(context.applicationContext.cacheDir, "updates").apply { mkdirs() }

    fun isBetaChannelEnabled(context: Context): Boolean =
        prefs(context).getBoolean(KEY_BETA_CHANNEL, true)

    fun setBetaChannelEnabled(context: Context, enabled: Boolean) {
        val appContext = context.applicationContext
        prefs(appContext).edit()
            .putBoolean(KEY_BETA_CHANNEL, enabled)
            .remove(KEY_LAST_CHECK_MS)
            .remove(KEY_CACHED_RELEASE_JSON)
            .apply()
        if (_state.value is MorayUpdateUiState.Available || _state.value is MorayUpdateUiState.UpToDate) {
            _state.value = MorayUpdateUiState.Idle
        }
        checkForUpdates(appContext, force = false)
    }

    fun openUpdateSheet() {
        _installerHandoffActive.value = false
        _isSheetOpen.value = true
    }

    fun closeUpdateSheet() {
        _isSheetOpen.value = false
    }

    fun dismissBannerForCurrentRelease(context: Context) {
        val current = _state.value
        if (current is MorayUpdateUiState.Available) {
            prefs(context).edit().putString(KEY_DISMISSED_TAG, current.info.tagName).apply()
            _state.value = current.copy(bannerDismissed = true)
        }
        _isSheetOpen.value = false
    }

    fun minimizeProgressToBanner() {
        when (val current = _state.value) {
            is MorayUpdateUiState.Downloading -> _state.value = current.copy(minimized = true)
            is MorayUpdateUiState.Verifying -> _state.value = current.copy(minimized = true)
            else -> Unit
        }
        _isSheetOpen.value = false
    }

    fun checkForUpdates(context: Context, force: Boolean = false) {
        val appContext = context.applicationContext
        val currentState = _state.value
        if (isActiveTransferOrInstall(currentState)) {
            if (force) openUpdateSheet()
            return
        }

        val now = System.currentTimeMillis()
        val lastCheck = prefs(appContext).getLong(KEY_LAST_CHECK_MS, 0L)
        if (!force && lastCheck > 0L && (now - lastCheck) < AUTO_CHECK_INTERVAL_MS) {
            if (currentState is MorayUpdateUiState.Idle) {
                restoreCachedReleaseIfStillNewer(appContext)
            }
            return
        }

        synchronized(jobLock) {
            if (activeCheckJob?.isActive == true && !force) return
            activeCheckJob?.cancel()
            if (force) {
                _state.value = MorayUpdateUiState.Checking
            }

            activeCheckJob = ioScope.launch {
                runCatching {
                    val jsonBody = fetchTrustedHttpsText(GitHubReleaseParser.RELEASES_API_URL)
                    currentCoroutineContext().ensureActive()
                    val includeBeta = isBetaChannelEnabled(appContext)
                    val available = GitHubReleaseParser.parseLatestApplicableRelease(
                        releasesJson = jsonBody,
                        currentVersionName = BuildConfig.VERSION_NAME,
                        currentVersionCode = BuildConfig.VERSION_CODE,
                        includePrereleases = includeBeta
                    )

                    prefs(appContext).edit().putLong(KEY_LAST_CHECK_MS, System.currentTimeMillis()).apply()

                    if (available != null) {
                        saveCachedRelease(appContext, available)
                        val existingPendingApk = resolveVerifiedPendingApkForTag(appContext, available)
                        if (existingPendingApk != null) {
                            _state.value = MorayUpdateUiState.ReadyToInstall(
                                info = available,
                                apkFilePath = existingPendingApk.absolutePath,
                                installerOpened = false
                            )
                        } else {
                            val dismissedTag = prefs(appContext).getString(KEY_DISMISSED_TAG, null)
                            val bannerDismissed = !force && !dismissedTag.isNullOrBlank() && dismissedTag == available.tagName
                            _state.value = MorayUpdateUiState.Available(
                                info = available,
                                bannerDismissed = bannerDismissed
                            )
                        }
                        if (force) {
                            _isSheetOpen.value = true
                        }
                    } else {
                        clearCachedReleaseAndDismissal(appContext)
                        _state.value = MorayUpdateUiState.UpToDate(
                            checkedAtEpochMs = System.currentTimeMillis(),
                            isManualCheck = force
                        )
                    }
                }.onFailure { err ->
                    if (err is kotlinx.coroutines.CancellationException) throw err
                    if (force) {
                        _state.value = MorayUpdateUiState.Error(
                            message = friendlyNetworkError(err),
                            info = null
                        )
                        _isSheetOpen.value = true
                    } else if (_state.value is MorayUpdateUiState.Idle) {
                        restoreCachedReleaseIfStillNewer(appContext)
                    } else if (_state.value is MorayUpdateUiState.Checking) {
                        _state.value = MorayUpdateUiState.Idle
                    }
                }
            }
        }
    }

    fun startDownloadAndInstall(context: Context, info: AppUpdateReleaseInfo) {
        val appContext = context.applicationContext
        synchronized(jobLock) {
            if (activeDownloadJob?.isActive == true) return

            activeDownloadJob = ioScope.launch {
                pendingConfirmIntent = null
                _installerHandoffActive.value = false
                val cacheDir = updatesCacheDir(appContext)
                purgeDirectoryFiles(cacheDir)
                prefs(appContext).edit()
                    .remove(KEY_LAST_INSTALL_ERROR)
                    .remove(KEY_PENDING_APK_PATH)
                    .remove(KEY_PENDING_TARGET_VERSION_CODE)
                    .apply()

                val safeName = info.apkName.replace(Regex("""[^A-Za-z0-9._-]"""), "_")
                val partFile = File(cacheDir, "$safeName.part")
                val finalApkFile = File(cacheDir, safeName)

                _state.value = MorayUpdateUiState.Downloading(
                    info = info,
                    progress = 0f,
                    downloadedBytes = 0L,
                    totalBytes = info.apkSizeBytes,
                    minimized = false
                )

                var conn: HttpURLConnection? = null
                try {
                    conn = openTrustedConnectionWithRedirects(
                        startUrl = info.apkDownloadUrl,
                        acceptHeader = "application/octet-stream"
                    )
                    val status = conn.responseCode
                    if (status !in 200..299) {
                        throw IllegalStateException("GitHub retornou HTTP $status ao baixar o APK.")
                    }

                    val reportedTotal = conn.contentLengthLong.takeIf { it > 0L } ?: info.apkSizeBytes
                    val digest = MessageDigest.getInstance("SHA-256")
                    var downloaded = 0L
                    var lastEmitMs = 0L

                    conn.inputStream.use { input ->
                        FileOutputStream(partFile).use { output ->
                            val buffer = ByteArray(16 * 1024)
                            while (true) {
                                currentCoroutineContext().ensureActive()
                                val read = input.read(buffer)
                                if (read == -1) break
                                output.write(buffer, 0, read)
                                digest.update(buffer, 0, read)
                                downloaded += read

                                val now = System.currentTimeMillis()
                                if (now - lastEmitMs >= 100L || (reportedTotal > 0L && downloaded >= reportedTotal)) {
                                    lastEmitMs = now
                                    val progress = if (reportedTotal > 0L) {
                                        (downloaded.toFloat() / reportedTotal.toFloat()).coerceIn(0f, 1f)
                                    } else {
                                        0f
                                    }
                                    val currentMinimized =
                                        (_state.value as? MorayUpdateUiState.Downloading)?.minimized ?: false
                                    _state.value = MorayUpdateUiState.Downloading(
                                        info = info,
                                        progress = progress,
                                        downloadedBytes = downloaded,
                                        totalBytes = reportedTotal,
                                        minimized = currentMinimized
                                    )
                                }
                            }
                            output.fd.sync()
                        }
                    }

                    val wasMinimized = (_state.value as? MorayUpdateUiState.Downloading)?.minimized ?: false
                    _state.value = MorayUpdateUiState.Verifying(info = info, minimized = wasMinimized)

                    val actualSha256 = digest.digest().joinToString("") { "%02x".format(Locale.ROOT, it) }
                    val expectedSha256 = resolveExpectedSha256(info)
                    if (expectedSha256 == null || !GitHubReleaseParser.verifySha256Hex(actualSha256, expectedSha256)) {
                        partFile.delete()
                        _state.value = MorayUpdateUiState.Error(
                            message = "Falha na verificação de integridade SHA-256. O arquivo foi descartado por segurança.",
                            info = info
                        )
                        _isSheetOpen.value = true
                        return@launch
                    }

                    if (finalApkFile.exists()) finalApkFile.delete()
                    if (!partFile.renameTo(finalApkFile)) {
                        partFile.copyTo(finalApkFile, overwrite = true)
                        partFile.delete()
                    }

                    triggerInstallOrRequestPermission(appContext, info, finalApkFile)
                } catch (t: Throwable) {
                    partFile.delete()
                    finalApkFile.delete()
                    if (t is kotlinx.coroutines.CancellationException) throw t
                    _state.value = MorayUpdateUiState.Error(
                        message = "Não foi possível baixar a atualização: ${friendlyNetworkError(t)}",
                        info = info
                    )
                    _isSheetOpen.value = true
                } finally {
                    conn?.disconnect()
                }
            }
        }
    }

    fun onActivityResumed(activity: Activity) {
        foregroundActivityRef = WeakReference(activity)
        val appContext = activity.applicationContext
        val p = prefs(appContext)
        val pendingTargetVc = p.getInt(KEY_PENDING_TARGET_VERSION_CODE, -1)

        if (pendingTargetVc > 0 && BuildConfig.VERSION_CODE >= pendingTargetVc) {
            onPackageReplacedCleanup(appContext)
            purgeCachedApks(appContext)
            _installerHandoffActive.value = false
            _isSheetOpen.value = false
            _state.value = MorayUpdateUiState.Idle
            return
        }

        val persistedErr = p.getString(KEY_LAST_INSTALL_ERROR, null)?.takeIf { it.isNotBlank() }
        if (persistedErr != null) {
            p.edit().remove(KEY_LAST_INSTALL_ERROR).apply()
            _installerHandoffActive.value = false
            if (_state.value !is MorayUpdateUiState.Error) {
                _state.value = MorayUpdateUiState.Error(
                    message = persistedErr,
                    info = extractInfo(_state.value)
                )
                _isSheetOpen.value = true
            }
            return
        }

        // Retornou ao Moray: libera o banner discreto sem forçar modal bloqueante
        _installerHandoffActive.value = false

        val deferredConfirm = pendingConfirmIntent
        if (deferredConfirm != null) {
            pendingConfirmIntent = null
            handoffAfterSheetDetach { liveActivity ->
                val launched = runCatching { liveActivity.startActivity(Intent(deferredConfirm)) }.isSuccess
                if (launched) {
                    val cur = _state.value
                    if (cur is MorayUpdateUiState.ReadyToInstall) {
                        _state.value = cur.copy(installerOpened = true)
                    }
                } else {
                    _installerHandoffActive.value = false
                }
            }
            return
        }

        when (val current = _state.value) {
            is MorayUpdateUiState.NeedsInstallPermission -> {
                if (appContext.packageManager.canRequestPackageInstalls()) {
                    val apkFile = File(current.apkFilePath)
                    if (apkFile.isFile) {
                        _state.value = MorayUpdateUiState.ReadyToInstall(
                            info = current.info,
                            apkFilePath = apkFile.absolutePath,
                            installerOpened = false
                        )
                        launchSystemInstallerCleanly(activity, current.info, apkFile)
                    } else {
                        _state.value = MorayUpdateUiState.Available(info = current.info, bannerDismissed = false)
                    }
                }
            }

            is MorayUpdateUiState.Installing -> {
                // Evita estado Installing travado caso o usuário tenha dispensado a tela do sistema
                val hasLiveSession = runCatching {
                    appContext.packageManager.packageInstaller.mySessions.any { it.isActive }
                }.getOrDefault(false)
                if (!hasLiveSession) {
                    val pendingApk = resolvePendingApkFile(appContext)
                    _state.value = if (pendingApk != null) {
                        MorayUpdateUiState.ReadyToInstall(current.info, pendingApk.absolutePath, installerOpened = true)
                    } else {
                        MorayUpdateUiState.Available(current.info, bannerDismissed = false)
                    }
                }
            }

            else -> Unit
        }

        checkForUpdates(appContext, force = false)
    }

    fun onWindowFocusChanged(hasFocus: Boolean) {
        // Rede de segurança caso o instalador não chegue a pausar a Activity (ex.: janela flutuante One UI)
        if (hasFocus && _installerHandoffActive.value) {
            _installerHandoffActive.value = false
        }
    }

    fun onActivityPaused(activity: Activity) {
        if (foregroundActivityRef?.get() === activity) {
            foregroundActivityRef = null
        }
    }

    fun openUnknownSourcesSettings(context: Context) {
        handoffAfterSheetDetach { liveActivity ->
            val launchCtx = liveActivity ?: context
            val intent = Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${launchCtx.packageName}")
            ).apply {
                if (launchCtx !is Activity) {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            }
            runCatching { launchCtx.startActivity(intent) }.onFailure {
                _installerHandoffActive.value = false
            }
        }
    }

    fun installDownloadedApk(context: Context) {
        val appContext = context.applicationContext
        val info = extractInfo(_state.value)
        val apkFile = resolvePendingApkFile(appContext)
        if (apkFile == null) {
            _state.value = MorayUpdateUiState.Error(
                message = "O pacote verificado não está mais em cache. Toque em \"Tentar novamente\" para baixar.",
                info = info
            )
            _isSheetOpen.value = true
            return
        }

        if (!appContext.packageManager.canRequestPackageInstalls()) {
            if (info != null) {
                _state.value = MorayUpdateUiState.NeedsInstallPermission(info, apkFile.absolutePath)
            }
            _isSheetOpen.value = true
            return
        }

        val launchContext = aliveForegroundActivity() ?: context
        launchSystemInstallerCleanly(launchContext, info, apkFile)
    }

    fun retryFromError(context: Context) {
        pendingConfirmIntent = null
        _installerHandoffActive.value = false
        prefs(context).edit().remove(KEY_LAST_INSTALL_ERROR).apply()
        val current = _state.value
        if (current is MorayUpdateUiState.Error && current.info != null) {
            startDownloadAndInstall(context, current.info)
        } else {
            checkForUpdates(context, force = true)
        }
    }

    fun purgeCachedApks(context: Context) {
        if (isActiveTransferOrInstall(_state.value) || activeDownloadJob?.isActive == true) return
        val appContext = context.applicationContext
        ioScope.launch {
            if (isActiveTransferOrInstall(_state.value) || activeDownloadJob?.isActive == true) return@launch
            abandonOnlyStaleSessions(appContext)
            val dir = updatesCacheDir(appContext)
            if (!dir.exists() || !dir.isDirectory) return@launch
            val p = prefs(appContext)
            val pendingPath = p.getString(KEY_PENDING_APK_PATH, null)
            val pendingTargetVc = p.getInt(KEY_PENDING_TARGET_VERSION_CODE, -1).takeIf { it > 0 }
            val nowMs = System.currentTimeMillis()
            var retained = false

            dir.listFiles()?.forEach { file ->
                val isPending = pendingPath != null && file.absolutePath == pendingPath && file.isFile
                val expired = (nowMs - file.lastModified()) > PENDING_APK_MAX_AGE_MS
                val alreadyInstalled = pendingTargetVc != null && BuildConfig.VERSION_CODE >= pendingTargetVc
                if (!isPending || expired || alreadyInstalled) {
                    runCatching { if (file.isDirectory) file.deleteRecursively() else file.delete() }
                } else {
                    retained = true
                }
            }

            if (!retained && pendingPath != null) {
                p.edit()
                    .remove(KEY_PENDING_APK_PATH)
                    .remove(KEY_PENDING_TARGET_VERSION_CODE)
                    .apply()
            }
        }
    }

    internal fun onPackageReplacedCleanup(context: Context) {
        pendingConfirmIntent = null
        prefs(context).edit()
            .remove(KEY_LAST_INSTALL_ERROR)
            .remove(KEY_PENDING_APK_PATH)
            .remove(KEY_PENDING_TARGET_VERSION_CODE)
            .remove(KEY_PENDING_RELAUNCH)
            .apply()
    }

    internal fun onInstallStatusFromReceiver(
        context: Context,
        status: Int,
        statusMessage: String?,
        confirmIntent: Intent?
    ) {
        val appContext = context.applicationContext
        val info = extractInfo(_state.value)

        when (status) {
            PackageInstaller.STATUS_PENDING_USER_ACTION -> {
                val liveActivity = aliveForegroundActivity()
                if (confirmIntent != null && liveActivity != null) {
                    handoffAfterSheetDetach { active ->
                        val started = runCatching { active.startActivity(Intent(confirmIntent)) }.isSuccess
                        if (started) {
                            pendingConfirmIntent = null
                        } else {
                            _installerHandoffActive.value = false
                            fallbackInstallPendingApk(appContext, info)
                        }
                    }
                } else if (liveActivity == null) {
                    val pendingApk = resolvePendingApkFile(appContext)
                    pendingConfirmIntent = confirmIntent?.let { Intent(it) }
                    if (info != null) {
                        _state.value = MorayUpdateUiState.ReadyToInstall(
                            info = info,
                            apkFilePath = pendingApk?.absolutePath.orEmpty(),
                            installerOpened = false
                        )
                    }
                } else {
                    fallbackInstallPendingApk(appContext, info)
                }
            }

            PackageInstaller.STATUS_SUCCESS -> {
                pendingConfirmIntent = null
                _installerHandoffActive.value = false
                onPackageReplacedCleanup(appContext)
                _state.value = MorayUpdateUiState.Idle
                _isSheetOpen.value = false
                purgeDirectoryFiles(updatesCacheDir(appContext))
            }

            else -> {
                pendingConfirmIntent = null
                _installerHandoffActive.value = false
                val errorMessage = mapInstallFailureMessage(status, statusMessage)
                if (errorMessage == null) {
                    val pendingApk = resolvePendingApkFile(appContext)
                    _state.value = when {
                        pendingApk != null && info != null ->
                            MorayUpdateUiState.ReadyToInstall(info, pendingApk.absolutePath, installerOpened = true)
                        info != null ->
                            MorayUpdateUiState.Available(info, bannerDismissed = false)
                        else -> MorayUpdateUiState.Idle
                    }
                    _isSheetOpen.value = false
                } else {
                    prefs(appContext).edit()
                        .putString(KEY_LAST_INSTALL_ERROR, errorMessage)
                        .apply()
                    _state.value = MorayUpdateUiState.Error(errorMessage, info)
                    _isSheetOpen.value = true
                }
            }
        }
    }

    private fun triggerInstallOrRequestPermission(
        appContext: Context,
        info: AppUpdateReleaseInfo,
        apkFile: File
    ) {
        val editor = prefs(appContext).edit()
            .putString(KEY_PENDING_APK_PATH, apkFile.absolutePath)
            .remove(KEY_LAST_INSTALL_ERROR)
        if (info.versionCode != null) {
            editor.putInt(KEY_PENDING_TARGET_VERSION_CODE, info.versionCode)
        } else {
            editor.remove(KEY_PENDING_TARGET_VERSION_CODE)
        }
        editor.apply()

        if (!appContext.packageManager.canRequestPackageInstalls()) {
            _state.value = MorayUpdateUiState.NeedsInstallPermission(info, apkFile.absolutePath)
            _isSheetOpen.value = true
            return
        }

        _state.value = MorayUpdateUiState.ReadyToInstall(
            info = info,
            apkFilePath = apkFile.absolutePath,
            installerOpened = false
        )

        // Só dispara automaticamente se o Moray estiver em primeiro plano; em segundo plano mostra o banner calmo
        if (aliveForegroundActivity() != null) {
            launchSystemInstallerCleanly(appContext, info, apkFile)
        }
    }

    /**
     * Fecha o ModalBottomSheet interno e aguarda o detach da Dialog Window
     * ANTES de abrir a tela de contexto nativa do Android.
     */
    private fun handoffAfterSheetDetach(action: (Activity) -> Unit) {
        val wasSheetOpen = _isSheetOpen.value
        _isSheetOpen.value = false
        _installerHandoffActive.value = true
        mainScope.launch {
            if (wasSheetOpen) {
                delay(SHEET_DETACH_DELAY_MS)
            }
            val liveActivity = aliveForegroundActivity()
            if (liveActivity != null) {
                action(liveActivity)
            } else {
                _installerHandoffActive.value = false
            }
        }
    }

    private fun launchSystemInstallerCleanly(
        launchContext: Context,
        info: AppUpdateReleaseInfo?,
        apkFile: File
    ) {
        val appContext = launchContext.applicationContext
        if (!apkFile.isFile) {
            _state.value = MorayUpdateUiState.Error(
                message = "O arquivo da atualização não está mais em cache. Baixe novamente.",
                info = info
            )
            _isSheetOpen.value = true
            return
        }

        if (!appContext.packageManager.canRequestPackageInstalls()) {
            val resolved = info ?: extractInfo(_state.value)
            if (resolved != null) {
                _state.value = MorayUpdateUiState.NeedsInstallPermission(resolved, apkFile.absolutePath)
            }
            _isSheetOpen.value = true
            return
        }

        handoffAfterSheetDetach { activeActivity ->
            val result = openSystemApkInstaller(activeActivity, apkFile)
            if (result.isSuccess) {
                prefs(appContext).edit().remove(KEY_LAST_INSTALL_ERROR).apply()
                val resolved = info ?: extractInfo(_state.value)
                if (resolved != null) {
                    _state.value = MorayUpdateUiState.ReadyToInstall(
                        info = resolved,
                        apkFilePath = apkFile.absolutePath,
                        installerOpened = true
                    )
                }
            } else {
                _installerHandoffActive.value = false
                startPackageInstallerSession(appContext, info, apkFile)
            }
        }
    }

    private fun openSystemApkInstaller(context: Context, apkFile: File): Result<Unit> {
        val appContext = context.applicationContext
        return runCatching {
            val apkUri = FileProvider.getUriForFile(
                appContext,
                "${appContext.packageName}.fileprovider",
                apkFile
            )
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(apkUri, APK_MIME_TYPE)
                clipData = ClipData.newRawUri("moray_update", apkUri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                if (context !is Activity) {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            }
            context.startActivity(intent)
        }
    }

    private fun startPackageInstallerSession(
        appContext: Context,
        info: AppUpdateReleaseInfo?,
        apkFile: File
    ) {
        val editor = prefs(appContext).edit()
            .putString(KEY_PENDING_APK_PATH, apkFile.absolutePath)
            .remove(KEY_LAST_INSTALL_ERROR)
        if (info?.versionCode != null) {
            editor.putInt(KEY_PENDING_TARGET_VERSION_CODE, info.versionCode)
        }
        editor.apply()

        if (info != null) {
            _state.value = MorayUpdateUiState.Installing(info)
        }
        _isSheetOpen.value = false

        ioScope.launch {
            runCatching {
                abandonOnlyStaleSessions(appContext)
                val packageInstaller = appContext.packageManager.packageInstaller
                val params = PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL).apply {
                    setAppPackageName(appContext.packageName)
                    setSize(apkFile.length())
                    setInstallReason(PackageManager.INSTALL_REASON_USER)
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        setRequireUserAction(PackageInstaller.SessionParams.USER_ACTION_REQUIRED)
                    }
                }
                val sessionId = packageInstaller.createSession(params)
                packageInstaller.openSession(sessionId).use { session ->
                    session.openWrite("moray_update.apk", 0, apkFile.length()).use { out ->
                        FileInputStream(apkFile).use { input ->
                            input.copyTo(out, bufferSize = 16 * 1024)
                        }
                        session.fsync(out)
                    }
                    val callbackIntent = Intent(appContext, MorayUpdateInstallReceiver::class.java).apply {
                        action = ACTION_INSTALL_SESSION_RESULT
                        `package` = appContext.packageName
                    }
                    val flags = PendingIntent.FLAG_UPDATE_CURRENT or
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) PendingIntent.FLAG_MUTABLE else 0
                    val pendingIntent = PendingIntent.getBroadcast(appContext, sessionId, callbackIntent, flags)
                    session.commit(pendingIntent.intentSender)
                }
            }.onFailure { err ->
                val msg = "Não foi possível abrir o instalador (${err.javaClass.simpleName})."
                prefs(appContext).edit().putString(KEY_LAST_INSTALL_ERROR, msg).apply()
                _state.value = MorayUpdateUiState.Error(msg, info)
                _isSheetOpen.value = true
            }
        }
    }

    private fun fallbackInstallPendingApk(appContext: Context, info: AppUpdateReleaseInfo?) {
        val file = resolvePendingApkFile(appContext)
        if (file == null) {
            val msg = "O pacote verificado não está mais disponível em cache. Baixe novamente."
            _state.value = MorayUpdateUiState.Error(msg, info)
            _isSheetOpen.value = true
            return
        }
        val launchContext = aliveForegroundActivity() ?: appContext
        val result = openSystemApkInstaller(launchContext, file)
        if (result.isSuccess) {
            val resolved = info ?: extractInfo(_state.value)
            if (resolved != null) {
                _state.value = MorayUpdateUiState.ReadyToInstall(resolved, file.absolutePath, installerOpened = true)
            }
        } else {
            _state.value = MorayUpdateUiState.Error("Falha ao abrir o instalador do sistema.", info)
            _isSheetOpen.value = true
        }
    }

    internal fun mapInstallFailureMessage(status: Int, statusMessage: String?): String? = when (status) {
        PackageInstaller.STATUS_FAILURE_ABORTED -> null
        PackageInstaller.STATUS_FAILURE_CONFLICT ->
            "A assinatura do novo APK difere da versão instalada. Exporte um backup JSON em Configurações antes de reinstalar."
        PackageInstaller.STATUS_FAILURE_STORAGE ->
            "Espaço insuficiente no aparelho para concluir a atualização."
        PackageInstaller.STATUS_FAILURE_BLOCKED ->
            "A instalação foi bloqueada pelas configurações de segurança do aparelho."
        PackageInstaller.STATUS_FAILURE_INCOMPATIBLE ->
            "Este pacote não é compatível com a versão do Android deste aparelho."
        PackageInstaller.STATUS_FAILURE_INVALID ->
            "O pacote baixado parece corrompido. Tente baixar novamente."
        else -> {
            val detail = statusMessage?.takeIf { it.isNotBlank() } ?: "código $status"
            "Não foi possível concluir a instalação ($detail)."
        }
    }

    private fun resolveVerifiedPendingApkForTag(context: Context, info: AppUpdateReleaseInfo): File? {
        val pendingPath = prefs(context).getString(KEY_PENDING_APK_PATH, null) ?: return null
        val file = File(pendingPath)
        val safeName = info.apkName.replace(Regex("""[^A-Za-z0-9._-]"""), "_")
        return file.takeIf { it.isFile && it.name == safeName }
    }

    private fun resolvePendingApkFile(context: Context): File? {
        val fromState = when (val st = _state.value) {
            is MorayUpdateUiState.ReadyToInstall -> st.apkFilePath
            is MorayUpdateUiState.NeedsInstallPermission -> st.apkFilePath
            else -> null
        }
        if (!fromState.isNullOrBlank()) {
            val f = File(fromState)
            if (f.isFile) return f
        }
        val fromPrefs = prefs(context).getString(KEY_PENDING_APK_PATH, null)
        if (!fromPrefs.isNullOrBlank()) {
            val f = File(fromPrefs)
            if (f.isFile) return f
        }
        return null
    }

    private fun abandonOnlyStaleSessions(appContext: Context) {
        val now = System.currentTimeMillis()
        runCatching {
            val pi = appContext.packageManager.packageInstaller
            pi.mySessions.forEach { info ->
                val isStale = !info.isActive &&
                    (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q || (now - info.updatedMillis) > STALE_SESSION_AGE_MS)
                if (isStale) {
                    runCatching { pi.abandonSession(info.sessionId) }
                }
            }
        }
    }

    private fun aliveForegroundActivity(): Activity? =
        foregroundActivityRef?.get()?.takeIf { !it.isFinishing && !it.isDestroyed }

    private fun isActiveTransferOrInstall(state: MorayUpdateUiState): Boolean =
        state is MorayUpdateUiState.Downloading ||
            state is MorayUpdateUiState.Verifying ||
            state is MorayUpdateUiState.NeedsInstallPermission ||
            state is MorayUpdateUiState.ReadyToInstall ||
            state is MorayUpdateUiState.Installing

    private fun resolveExpectedSha256(info: AppUpdateReleaseInfo): String? {
        info.expectedSha256?.let { return it }
        val checksumUrl = info.checksumAssetUrl ?: return null
        return runCatching {
            val text = fetchTrustedHttpsText(checksumUrl)
            GitHubReleaseParser.extractSha256FromChecksumText(text, info.apkName)
        }.getOrNull()
    }

    private fun fetchTrustedHttpsText(rawUrl: String): String {
        val conn = openTrustedConnectionWithRedirects(rawUrl, acceptHeader = "application/vnd.github+json")
        try {
            val code = conn.responseCode
            if (code !in 200..299) {
                throw IllegalStateException("GitHub HTTP $code")
            }
            conn.inputStream.use { input ->
                val out = java.io.ByteArrayOutputStream()
                val buf = ByteArray(8192)
                var total = 0
                while (total < MAX_TEXT_RESPONSE_BYTES) {
                    val toRead = minOf(buf.size, MAX_TEXT_RESPONSE_BYTES - total)
                    val read = input.read(buf, 0, toRead)
                    if (read <= 0) break
                    out.write(buf, 0, read)
                    total += read
                }
                return out.toString(Charsets.UTF_8.name())
            }
        } finally {
            conn.disconnect()
        }
    }

    private fun openTrustedConnectionWithRedirects(
        startUrl: String,
        acceptHeader: String
    ): HttpURLConnection {
        var currentUrl = startUrl
        for (hop in 0 until MAX_REDIRECTS) {
            if (!GitHubReleaseParser.isTrustedGitHubUrl(currentUrl)) {
                throw SecurityException("URL não confiável bloqueada: $currentUrl")
            }
            val conn = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                instanceFollowRedirects = false
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = READ_TIMEOUT_MS
                requestMethod = "GET"
                setRequestProperty("Accept", acceptHeader)
                setRequestProperty("User-Agent", "Moray-Android/${BuildConfig.VERSION_NAME}")
            }
            val code = try {
                conn.responseCode
            } catch (t: Throwable) {
                conn.disconnect()
                throw t
            }
            if (code == HttpURLConnection.HTTP_MOVED_PERM ||
                code == HttpURLConnection.HTTP_MOVED_TEMP ||
                code == HttpURLConnection.HTTP_SEE_OTHER ||
                code == 307 ||
                code == 308
            ) {
                val location = conn.getHeaderField("Location")?.trim().orEmpty()
                conn.disconnect()
                if (location.isEmpty()) throw IllegalStateException("Redirecionamento sem destino.")
                currentUrl = URL(URL(currentUrl), location).toString()
                continue
            }
            return conn
        }
        throw IllegalStateException("Muitos redirecionamentos ao acessar o GitHub.")
    }

    private fun purgeDirectoryFiles(dir: File) {
        if (!dir.exists() || !dir.isDirectory) return
        dir.listFiles()?.forEach { file ->
            runCatching { if (file.isDirectory) file.deleteRecursively() else file.delete() }
        }
    }

    private fun extractInfo(state: MorayUpdateUiState): AppUpdateReleaseInfo? = when (state) {
        is MorayUpdateUiState.Available -> state.info
        is MorayUpdateUiState.Downloading -> state.info
        is MorayUpdateUiState.Verifying -> state.info
        is MorayUpdateUiState.NeedsInstallPermission -> state.info
        is MorayUpdateUiState.ReadyToInstall -> state.info
        is MorayUpdateUiState.Installing -> state.info
        is MorayUpdateUiState.Error -> state.info
        else -> null
    }

    private fun saveCachedRelease(appContext: Context, info: AppUpdateReleaseInfo) {
        runCatching {
            val obj = JSONObject()
                .put("tag_name", info.tagName)
                .put("version_name", info.versionName)
                .put("title", info.title)
                .put("release_notes", info.releaseNotes)
                .put("is_prerelease", info.isPrerelease)
                .put("published_at", info.publishedAt)
                .put("html_url", info.htmlUrl)
                .put("apk_name", info.apkName)
                .put("apk_download_url", info.apkDownloadUrl)
                .put("apk_size_bytes", info.apkSizeBytes)
            info.versionCode?.let { obj.put("version_code", it) }
            info.expectedSha256?.let { obj.put("expected_sha256", it) }
            info.checksumAssetUrl?.let { obj.put("checksum_asset_url", it) }
            prefs(appContext).edit().putString(KEY_CACHED_RELEASE_JSON, obj.toString()).apply()
        }
    }

    private fun clearCachedReleaseAndDismissal(appContext: Context) {
        prefs(appContext).edit()
            .remove(KEY_CACHED_RELEASE_JSON)
            .remove(KEY_DISMISSED_TAG)
            .apply()
    }

    private fun restoreCachedReleaseIfStillNewer(appContext: Context) {
        val raw = prefs(appContext).getString(KEY_CACHED_RELEASE_JSON, null) ?: return
        val cached = runCatching {
            val obj = JSONObject(raw)
            val downloadUrl = obj.optString("apk_download_url", "").trim()
            if (!GitHubReleaseParser.isTrustedGitHubUrl(downloadUrl)) return@runCatching null
            val tagName = obj.optString("tag_name", "").trim()
            val apkName = obj.optString("apk_name", "").trim()
            if (tagName.isEmpty() || apkName.isEmpty()) return@runCatching null
            AppUpdateReleaseInfo(
                tagName = tagName,
                versionName = obj.optString("version_name", GitHubReleaseParser.normalizeVersionName(tagName)),
                versionCode = if (obj.has("version_code") && !obj.isNull("version_code")) obj.optInt("version_code") else null,
                title = obj.optString("title", "Moray $tagName"),
                releaseNotes = obj.optString("release_notes", ""),
                isPrerelease = obj.optBoolean("is_prerelease", false),
                publishedAt = obj.optString("published_at", ""),
                htmlUrl = obj.optString("html_url", ""),
                apkName = apkName,
                apkDownloadUrl = downloadUrl,
                apkSizeBytes = obj.optLong("apk_size_bytes", 0L).coerceAtLeast(0L),
                expectedSha256 = obj.optString("expected_sha256", "").takeIf { it.isNotBlank() && !obj.isNull("expected_sha256") },
                checksumAssetUrl = obj.optString("checksum_asset_url", "").takeIf { it.isNotBlank() && !obj.isNull("checksum_asset_url") }
            )
        }.getOrNull() ?: return

        val includeBeta = isBetaChannelEnabled(appContext)
        val stillNewer = GitHubReleaseParser.isNewerRelease(
            candidateVersionName = cached.versionName,
            candidateVersionCode = cached.versionCode,
            currentVersionName = BuildConfig.VERSION_NAME,
            currentVersionCode = BuildConfig.VERSION_CODE
        )
        if (stillNewer && (includeBeta || !cached.isPrerelease)) {
            val pendingApk = resolveVerifiedPendingApkForTag(appContext, cached)
            if (pendingApk != null) {
                _state.value = MorayUpdateUiState.ReadyToInstall(
                    info = cached,
                    apkFilePath = pendingApk.absolutePath,
                    installerOpened = true
                )
            } else {
                val dismissedTag = prefs(appContext).getString(KEY_DISMISSED_TAG, null)
                _state.value = MorayUpdateUiState.Available(
                    info = cached,
                    bannerDismissed = !dismissedTag.isNullOrBlank() && dismissedTag == cached.tagName
                )
            }
        } else {
            clearCachedReleaseAndDismissal(appContext)
        }
    }

    private fun friendlyNetworkError(err: Throwable): String {
        val msg = err.message.orEmpty()
        return when {
            msg.contains("403") -> "Limite temporário de consultas ao GitHub atingido. Tente em instantes."
            msg.contains("404") -> "Nenhuma release pública encontrada no GitHub ainda."
            else -> "Sem conexão ou falha ao consultar atualizações (${err.javaClass.simpleName})."
        }
    }
}
