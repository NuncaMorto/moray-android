package com.moray.todo.notifications

import android.Manifest
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.moray.todo.MainActivity
import com.moray.todo.R

class ReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val taskId = intent.getStringExtra(ReminderScheduler.EXTRA_TASK_ID) ?: return
        val taskTitle = intent.getStringExtra(ReminderScheduler.EXTRA_TASK_TITLE)
            ?.ifBlank { "Lembrete de tarefa" } ?: "Lembrete de tarefa"
        val isUrgent = intent.getBooleanExtra(ReminderScheduler.EXTRA_IS_URGENT, false)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }

        val scheduler = ReminderScheduler(context)
        scheduler.ensureChannels()

        val notificationId = taskId.hashCode()
        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(MainActivity.EXTRA_OPEN_TASK_ID, taskId)
        }
        val contentPendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val completeAction = buildActionIntent(
            context,
            taskId,
            notificationId,
            ReminderActionReceiver.ACTION_COMPLETE,
            requestOffset = 1
        )
        val snooze15Action = buildActionIntent(
            context,
            taskId,
            notificationId,
            ReminderActionReceiver.ACTION_SNOOZE_15M,
            requestOffset = 2
        )
        val snoozeTomorrowAction = buildActionIntent(
            context,
            taskId,
            notificationId,
            ReminderActionReceiver.ACTION_SNOOZE_TOMORROW,
            requestOffset = 3
        )

        val channelId = if (isUrgent) {
            ReminderScheduler.CHANNEL_URGENT
        } else {
            ReminderScheduler.CHANNEL_REMINDERS
        }

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(if (isUrgent) "Urgente · $taskTitle" else taskTitle)
            .setContentText("Toque para abrir ou conclua direto pela notificação")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(if (isUrgent) NotificationCompat.CATEGORY_ALARM else NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .setContentIntent(contentPendingIntent)
            .addAction(0, "Concluir", completeAction)
            .addAction(0, "+15 min", snooze15Action)
            .addAction(0, "Amanhã 9h", snoozeTomorrowAction)
            .build()

        NotificationManagerCompat.from(context).notify(notificationId, notification)
    }

    private fun buildActionIntent(
        context: Context,
        taskId: String,
        notificationId: Int,
        action: String,
        requestOffset: Int
    ): PendingIntent {
        val intent = Intent(context, ReminderActionReceiver::class.java).apply {
            this.action = action
            putExtra(ReminderScheduler.EXTRA_TASK_ID, taskId)
            putExtra(ReminderActionReceiver.EXTRA_NOTIFICATION_ID, notificationId)
        }
        return PendingIntent.getBroadcast(
            context,
            notificationId + requestOffset,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
