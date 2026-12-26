package com.moray.todo.notifications

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import com.moray.todo.R
import com.moray.todo.domain.model.Task
import java.time.LocalDateTime
import java.time.ZoneId

class ReminderScheduler(private val context: Context) {

    companion object {
        const val CHANNEL_REMINDERS = "moray_reminders"
        const val CHANNEL_URGENT = "moray_reminders_urgent"
        const val EXTRA_TASK_ID = "extra_task_id"
        const val EXTRA_TASK_TITLE = "extra_task_title"
        const val EXTRA_IS_URGENT = "extra_is_urgent"
    }

    fun ensureChannels() {
        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        val standard = NotificationChannel(
            CHANNEL_REMINDERS,
            context.getString(R.string.notification_channel_reminders_name),
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = context.getString(R.string.notification_channel_reminders_desc)
            enableVibration(true)
        }
        val urgent = NotificationChannel(
            CHANNEL_URGENT,
            context.getString(R.string.notification_channel_urgent_name),
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = context.getString(R.string.notification_channel_urgent_desc)
            enableVibration(true)
            setBypassDnd(true)
        }
        manager.createNotificationChannels(listOf(standard, urgent))
    }

    fun canScheduleExactAlarms(): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return true
        val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return false
        return alarmManager.canScheduleExactAlarms()
    }

    fun createExactAlarmSettingsIntent(): Intent? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return null
        return Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
            data = Uri.parse("package:${context.packageName}")
        }
    }

    /**
     * Agenda o lembrete da tarefa.
     * Retorna `true` se agendado com precisão exata ou `false` se utilizou fallback aproximado
     * (ex.: Android 14+ sem permissão de alarme exato concedida).
     */
    fun schedule(task: Task): Boolean {
        val date = task.scheduledDate ?: return false
        val time = task.scheduledTime ?: return false
        val triggerMs = LocalDateTime.of(date, time)
            .atZone(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()

        if (triggerMs <= System.currentTimeMillis()) return false

        val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return false
        val pendingIntent = buildPendingIntent(task.id, task.title, task.reminderUrgent)

        if (canScheduleExactAlarms()) {
            return try {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMs, pendingIntent)
                true
            } catch (_: SecurityException) {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMs, pendingIntent)
                false
            }
        }

        alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMs, pendingIntent)
        return false
    }

    fun cancel(taskId: String) {
        val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return
        val pendingIntent = buildPendingIntent(taskId, "", false)
        alarmManager.cancel(pendingIntent)
    }

    private fun buildPendingIntent(taskId: String, title: String, urgent: Boolean): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra(EXTRA_TASK_ID, taskId)
            putExtra(EXTRA_TASK_TITLE, title)
            putExtra(EXTRA_IS_URGENT, urgent)
        }
        return PendingIntent.getBroadcast(
            context,
            taskId.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
