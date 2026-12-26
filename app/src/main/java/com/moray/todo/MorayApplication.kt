package com.moray.todo

import android.app.Application
import com.moray.todo.data.local.MorayDatabase
import com.moray.todo.data.preferences.UserPreferencesRepository
import com.moray.todo.data.repository.TaskRepository
import com.moray.todo.notifications.ReminderScheduler

class MorayApplication : Application() {

    lateinit var database: MorayDatabase
        private set

    lateinit var preferencesRepository: UserPreferencesRepository
        private set

    lateinit var reminderScheduler: ReminderScheduler
        private set

    lateinit var taskRepository: TaskRepository
        private set

    override fun onCreate() {
        super.onCreate()
        database = MorayDatabase.getInstance(this)
        preferencesRepository = UserPreferencesRepository(this)
        reminderScheduler = ReminderScheduler(this)
        reminderScheduler.ensureChannels()
        taskRepository = TaskRepository(
            context = this,
            database = database,
            reminderScheduler = reminderScheduler
        )
    }
}
