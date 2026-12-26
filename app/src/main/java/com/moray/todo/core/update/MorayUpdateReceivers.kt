package com.moray.todo.core.update

import android.Manifest
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInstaller
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.glance.appwidget.updateAll
import com.moray.todo.BuildConfig
import com.moray.todo.MainActivity
import com.moray.todo.MorayApplication
import com.moray.todo.R
import com.moray.todo.notifications.ReminderScheduler
import com.moray.todo.widget.QuickAddWidget
import com.moray.todo.widget.TodayTasksWidget
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Recebe o resultado da sessão do [PackageInstaller] do Android.
 * Nunca dispara `startActivity` em background (evitando BAL e conflito com a tela nativa).
 */
class MorayUpdateInstallReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action
        if (action != null && action != MorayUpdateManager.ACTION_INSTALL_SESSION_RESULT) {
            return
        }

        val status = intent.getIntExtra(
            PackageInstaller.EXTRA_STATUS,
            PackageInstaller.STATUS_FAILURE
        )
        val message = intent.getStringExtra(PackageInstaller.EXTRA_STATUS_MESSAGE)
        val confirmIntent: Intent? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableExtra(Intent.EXTRA_INTENT, Intent::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getParcelableExtra(Intent.EXTRA_INTENT)
        }

        MorayUpdateManager.onInstallStatusFromReceiver(
            context = context,
            status = status,
            statusMessage = message,
            confirmIntent = confirmIntent
        )
    }
}

/**
 * Executado pelo Android logo após o Moray ser atualizado (`MY_PACKAGE_REPLACED`):
 * limpa APKs em cache, reagenda lembretes exatos, atualiza widgets Glance e publica
 * uma notificação discreta de conclusão (sem violar BAL ou brigar com o instalador nativo).
 */
class MorayPackageReplacedReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_MY_PACKAGE_REPLACED) return

        val appContext = context.applicationContext ?: context
        val pendingResult = runCatching { goAsync() }.getOrNull()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                runCatching { MorayUpdateManager.onPackageReplacedCleanup(appContext) }
                runCatching { MorayUpdateManager.purgeCachedApks(appContext) }
                val app = appContext as? MorayApplication
                if (app != null) {
                    runCatching { app.taskRepository.rescheduleAllActiveReminders() }
                }
                runCatching { TodayTasksWidget().updateAll(appContext) }
                runCatching { QuickAddWidget().updateAll(appContext) }
                runCatching { postUpdatedNotification(appContext) }
            } finally {
                pendingResult?.finish()
            }
        }
    }
}

private fun postUpdatedNotification(context: Context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
        if (!granted) return
    }

    ReminderScheduler(context).ensureChannels()

    val launchIntent = Intent(context, MainActivity::class.java).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
    }
    val pendingIntent = PendingIntent.getActivity(
        context,
        UPDATE_COMPLETE_NOTIFICATION_ID,
        launchIntent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    val notification = NotificationCompat.Builder(context, ReminderScheduler.CHANNEL_REMINDERS)
        .setSmallIcon(R.drawable.ic_tile_quick_add)
        .setContentTitle("Moray atualizado para v${BuildConfig.VERSION_NAME}")
        .setContentText("Toque para abrir. Suas tarefas e lembretes foram preservados.")
        .setAutoCancel(true)
        .setContentIntent(pendingIntent)
        .setPriority(NotificationCompat.PRIORITY_DEFAULT)
        .build()

    runCatching {
        NotificationManagerCompat.from(context).notify(UPDATE_COMPLETE_NOTIFICATION_ID, notification)
    }
}

private const val UPDATE_COMPLETE_NOTIFICATION_ID = 94_001
