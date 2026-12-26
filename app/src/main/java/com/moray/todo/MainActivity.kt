package com.moray.todo

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.speech.RecognizerIntent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.core.content.ContextCompat
import com.moray.todo.core.update.MorayUpdateManager
import com.moray.todo.domain.intake.SharedTextNormalizer
import com.moray.todo.ui.MorayApp
import com.moray.todo.ui.MorayViewModel

class MainActivity : ComponentActivity() {

    companion object {
        const val ACTION_QUICK_ADD = "com.moray.todo.ACTION_QUICK_ADD"
        const val ACTION_START_FOCUS = "com.moray.todo.ACTION_START_FOCUS"
        const val EXTRA_OPEN_QUICK_ADD = "extra_open_quick_add"
        const val EXTRA_START_FOCUS = "extra_start_focus"
        const val EXTRA_OPEN_TASK_ID = "extra_open_task_id"
    }

    private val viewModel: MorayViewModel by viewModels {
        val app = application as MorayApplication
        MorayViewModel.Factory(app.taskRepository, app.preferencesRepository)
    }

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* Permissão tratada de forma graciosa pelo ReminderReceiver */ }

    private val voiceCaptureLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val spoken = result.data
            ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            ?.firstOrNull()
            ?.trim()
        if (!spoken.isNullOrEmpty()) {
            viewModel.openQuickAdd(initialText = spoken)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        MorayUpdateManager.purgeCachedApks(this)
        if (savedInstanceState == null) {
            handleIncomingIntent(intent)
        }

        setContent {
            MorayApp(
                viewModel = viewModel,
                onLaunchVoiceCapture = ::launchVoiceCapture,
                onRequestNotificationPermission = ::requestNotificationPermissionIfNeeded
            )
        }
    }

    override fun onResume() {
        super.onResume()
        MorayUpdateManager.onActivityResumed(this)
    }

    override fun onPause() {
        MorayUpdateManager.onActivityPaused(this)
        super.onPause()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        MorayUpdateManager.onWindowFocusChanged(hasFocus)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIncomingIntent(intent)
    }

    private fun handleIncomingIntent(intent: Intent?) {
        if (intent == null) return

        when {
            intent.action == Intent.ACTION_SEND && intent.type?.startsWith("text/") == true -> {
                val sharedText = intent.getStringExtra(Intent.EXTRA_TEXT)
                val sharedSubject = intent.getStringExtra(Intent.EXTRA_SUBJECT)
                val normalized = SharedTextNormalizer.normalize(
                    text = sharedText,
                    subject = sharedSubject
                )
                viewModel.openQuickAdd(initialText = normalized.orEmpty())
                intent.removeExtra(Intent.EXTRA_TEXT)
                intent.removeExtra(Intent.EXTRA_SUBJECT)
                intent.action = null
                return
            }

            intent.action == ACTION_QUICK_ADD || intent.getBooleanExtra(EXTRA_OPEN_QUICK_ADD, false) -> {
                viewModel.openQuickAdd()
                intent.removeExtra(EXTRA_OPEN_QUICK_ADD)
                if (intent.action == ACTION_QUICK_ADD) intent.action = null
                return
            }

            intent.action == ACTION_START_FOCUS || intent.getBooleanExtra(EXTRA_START_FOCUS, false) -> {
                viewModel.startFocus()
                intent.removeExtra(EXTRA_START_FOCUS)
                if (intent.action == ACTION_START_FOCUS) intent.action = null
                return
            }
        }

        val taskId = intent.getStringExtra(EXTRA_OPEN_TASK_ID)
        if (!taskId.isNullOrBlank()) {
            viewModel.openTaskDetail(taskId)
            intent.removeExtra(EXTRA_OPEN_TASK_ID)
        }
    }

    private fun launchVoiceCapture() {
        val speechIntent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "pt-BR")
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Dite sua tarefa (ex.: Pagar conta amanhã às 14h)")
        }
        runCatching { voiceCaptureLauncher.launch(speechIntent) }
            .onFailure { viewModel.openQuickAdd() }
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }
}
