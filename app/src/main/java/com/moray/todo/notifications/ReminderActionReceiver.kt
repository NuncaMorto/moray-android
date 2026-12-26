package com.moray.todo.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationManagerCompat
import com.moray.todo.MorayApplication
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ReminderActionReceiver : BroadcastReceiver() {

    companion object {
        const val ACTION_COMPLETE = "com.moray.todo.ACTION_COMPLETE"
        const val ACTION_SNOOZE_15M = "com.moray.todo.ACTION_SNOOZE_15M"
        const val ACTION_SNOOZE_TOMORROW = "com.moray.todo.ACTION_SNOOZE_TOMORROW"
        const val EXTRA_NOTIFICATION_ID = "extra_notification_id"
    }

    override fun onReceive(context: Context, intent: Intent) {
        val taskId = intent.getStringExtra(ReminderScheduler.EXTRA_TASK_ID) ?: return
        val notificationId = intent.getIntExtra(EXTRA_NOTIFICATION_ID, taskId.hashCode())
        val pendingResult = goAsync()

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val repo = (context.applicationContext as MorayApplication).taskRepository
                when (intent.action) {
                    ACTION_COMPLETE -> repo.toggleTaskCompletion(taskId)
                    ACTION_SNOOZE_15M -> repo.snoozeTask(taskId, minutes = 15L)
                    ACTION_SNOOZE_TOMORROW -> repo.snoozeTask(taskId, minutes = null, tomorrowMorning = true)
                }
                NotificationManagerCompat.from(context).cancel(notificationId)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
