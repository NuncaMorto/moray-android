package com.moray.todo.data.repository

import android.content.Context
import androidx.glance.appwidget.updateAll
import androidx.room.withTransaction
import com.moray.todo.data.local.MorayDatabase
import com.moray.todo.data.local.toDomain
import com.moray.todo.data.local.toEntity
import com.moray.todo.domain.backup.BackupSerializer
import com.moray.todo.domain.backup.MorayBackup
import com.moray.todo.domain.insights.CompletionInsightsEngine
import com.moray.todo.domain.model.Priority
import com.moray.todo.domain.model.Project
import com.moray.todo.domain.model.ProjectShapeToken
import com.moray.todo.domain.model.Subtask
import com.moray.todo.domain.model.Task
import com.moray.todo.domain.model.TaskDuplicator
import com.moray.todo.domain.model.TimeBucket
import com.moray.todo.domain.recurrence.RecurrenceEngine
import com.moray.todo.domain.sync.SyncConflictEngine
import com.moray.todo.domain.sync.SyncMergeResult
import com.moray.todo.notifications.ReminderScheduler
import com.moray.todo.widget.QuickAddWidget
import com.moray.todo.widget.TodayTasksWidget
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.time.LocalTime
import java.util.UUID

class TaskRepository(
    private val context: Context,
    private val database: MorayDatabase,
    private val reminderScheduler: ReminderScheduler
) {
    private val taskDao = database.taskDao()
    private val projectDao = database.projectDao()

    val tasksFlow: Flow<List<Task>> = taskDao.observeAllWithSubtasks()
        .map { list -> list.map { it.toDomain() } }

    val projectsFlow: Flow<List<Project>> = projectDao.observeAll()
        .map { list -> list.map { it.toDomain() } }

    suspend fun findOrCreateProjectByName(name: String): Project {
        val clean = name.trim()
        val existing = projectDao.findByName(clean)
        if (existing != null) return existing.toDomain()
        val count = projectDao.count()
        val shapes = ProjectShapeToken.entries
        val created = Project(
            name = clean,
            colorIndex = count % 6,
            shapeToken = shapes[count % shapes.size],
            sortOrder = count
        )
        projectDao.upsert(created.toEntity())
        return created
    }

    suspend fun saveProject(project: Project) {
        projectDao.upsert(project.toEntity())
        refreshWidgets()
    }

    suspend fun deleteProject(project: Project) {
        projectDao.delete(project.toEntity())
        refreshWidgets()
    }

    suspend fun saveTask(task: Task) {
        taskDao.upsertTask(task.toEntity())
        taskDao.deleteSubtasksForTask(task.id)
        if (task.subtasks.isNotEmpty()) {
            taskDao.upsertSubtasks(task.subtasks.mapIndexed { idx, sub ->
                sub.copy(taskId = task.id, sortOrder = idx).toEntity()
            })
        }
        if (task.reminderEnabled && !task.isCompleted && task.scheduledDate != null && task.scheduledTime != null) {
            reminderScheduler.schedule(task)
        } else {
            reminderScheduler.cancel(task.id)
        }
        refreshWidgets()
    }

    suspend fun getTaskById(taskId: String): Task? =
        taskDao.getByIdWithSubtasks(taskId)?.toDomain()

    suspend fun duplicateTask(source: Task): Task {
        val duplicate = TaskDuplicator.duplicate(source)
        saveTask(duplicate)
        return duplicate
    }

    /**
     * Alterna conclusão. Se a tarefa tiver recorrência e for concluída, cria automaticamente
     * a próxima ocorrência (Data Fixa ou Após Concluir) e agenda seu lembrete.
     */
    suspend fun toggleTaskCompletion(taskId: String, today: LocalDate = LocalDate.now()): Task? {
        val current = taskDao.getByIdWithSubtasks(taskId)?.toDomain() ?: return null
        val nowCompleted = !current.isCompleted
        val updated = current.copy(
            isCompleted = nowCompleted,
            completedAtEpochMs = if (nowCompleted) System.currentTimeMillis() else null
        )
        taskDao.upsertTask(updated.toEntity())

        if (nowCompleted) {
            reminderScheduler.cancel(updated.id)
            if (updated.recurrenceRule != null) {
                val next = RecurrenceEngine.computeNextOccurrence(updated, completionDate = today)
                if (next != null) {
                    val nextId = UUID.randomUUID().toString()
                    val nextTask = updated.copy(
                        id = nextId,
                        scheduledDate = next.nextScheduledDate,
                        deadlineDate = next.nextDeadlineDate,
                        isCompleted = false,
                        completedAtEpochMs = null,
                        createdAtEpochMs = System.currentTimeMillis(),
                        subtasks = updated.subtasks.map {
                            it.copy(id = UUID.randomUUID().toString(), taskId = nextId, isCompleted = false)
                        }
                    )
                    saveTask(nextTask)
                }
            }
        } else if (updated.reminderEnabled && updated.scheduledDate != null && updated.scheduledTime != null) {
            reminderScheduler.schedule(updated)
        }

        refreshWidgets()
        return updated
    }

    suspend fun toggleSubtask(subtask: Subtask) {
        taskDao.updateSubtask(subtask.copy(isCompleted = !subtask.isCompleted).toEntity())
        refreshWidgets()
    }

    suspend fun snoozeTask(taskId: String, minutes: Long?, tomorrowMorning: Boolean = false) {
        val current = taskDao.getByIdWithSubtasks(taskId)?.toDomain() ?: return
        val updated = if (tomorrowMorning) {
            current.copy(
                scheduledDate = LocalDate.now().plusDays(1),
                scheduledTime = LocalTime.of(9, 0),
                timeBucket = TimeBucket.MORNING,
                reminderEnabled = true
            )
        } else {
            val baseTime = LocalTime.now().plusMinutes(minutes ?: 15L).withSecond(0).withNano(0)
            current.copy(
                scheduledDate = LocalDate.now(),
                scheduledTime = baseTime,
                reminderEnabled = true
            )
        }
        saveTask(updated)
    }

    suspend fun rescheduleTasks(taskIds: Collection<String>, targetDate: LocalDate) {
        taskIds.forEach { id ->
            val task = taskDao.getByIdWithSubtasks(id)?.toDomain() ?: return@forEach
            saveTask(task.copy(scheduledDate = targetDate))
        }
    }

    suspend fun moveTasksToProject(taskIds: Collection<String>, projectId: String?) {
        taskIds.forEach { id ->
            val task = taskDao.getByIdWithSubtasks(id)?.toDomain() ?: return@forEach
            saveTask(task.copy(projectId = projectId))
        }
    }

    suspend fun setPriorityForTasks(taskIds: Collection<String>, priority: Priority) {
        taskIds.forEach { id ->
            val task = taskDao.getByIdWithSubtasks(id)?.toDomain() ?: return@forEach
            saveTask(task.copy(priority = priority))
        }
    }

    suspend fun deleteTask(taskId: String) {
        reminderScheduler.cancel(taskId)
        taskDao.deleteTaskById(taskId)
        refreshWidgets()
    }

    suspend fun deleteTasks(taskIds: Collection<String>) {
        taskIds.forEach { reminderScheduler.cancel(it) }
        taskDao.deleteTasksByIds(taskIds.toList())
        refreshWidgets()
    }

    suspend fun reopenTask(taskId: String): Task? {
        val current = taskDao.getByIdWithSubtasks(taskId)?.toDomain() ?: return null
        if (!current.isCompleted) return current
        val reopened = current.copy(
            isCompleted = false,
            completedAtEpochMs = null
        )
        taskDao.upsertTask(reopened.toEntity())
        if (reopened.reminderEnabled && reopened.scheduledDate != null && reopened.scheduledTime != null) {
            reminderScheduler.schedule(reopened)
        }
        refreshWidgets()
        return reopened
    }

    suspend fun clearCompletedOlderThanDays(
        today: LocalDate = LocalDate.now(),
        olderThanDays: Long = CompletionInsightsEngine.DEFAULT_CLEANUP_DAYS
    ): Int {
        val allTasks = taskDao.getAllWithSubtasks().map { it.toDomain() }
        val toDelete = CompletionInsightsEngine.findCompletedOlderThanDays(
            tasks = allTasks,
            today = today,
            olderThanDays = olderThanDays
        )
        if (toDelete.isEmpty()) return 0
        val ids = toDelete.map { it.id }
        ids.forEach { reminderScheduler.cancel(it) }
        taskDao.deleteTasksByIds(ids)
        refreshWidgets()
        return ids.size
    }

    suspend fun rescheduleAllActiveReminders() {
        val tasks = taskDao.getTasksWithActiveReminders().map { it.toDomain() }
        tasks.forEach { reminderScheduler.schedule(it) }
    }

    suspend fun getTodayTasksSnapshot(): List<Task> {
        val todayIso = LocalDate.now().toString()
        return taskDao.getTodayAndOverdueTasks(todayIso).map { it.toDomain() }
    }

    suspend fun getTodayWidgetSnapshot(): TodayWidgetSnapshot {
        val todayIso = LocalDate.now().toString()
        val active = taskDao.getTodayAndOverdueTasks(todayIso).map { it.toDomain() }
        val completedCount = taskDao.countTodayCompletedTasks(todayIso)
        return TodayWidgetSnapshot(
            activeTasks = active,
            completedTodayCount = completedCount
        )
    }

    suspend fun exportBackupJson(): BackupExportResult {
        val projects = projectDao.getAll().map { it.toDomain() }
        val tasks = taskDao.getAllWithSubtasks().map { it.toDomain() }
        val json = BackupSerializer.encode(
            MorayBackup(
                schemaVersion = BackupSerializer.CURRENT_SCHEMA_VERSION,
                exportedAtEpochMs = System.currentTimeMillis(),
                projects = projects,
                tasks = tasks
            )
        )
        return BackupExportResult(
            json = json,
            projectsCount = projects.size,
            tasksCount = tasks.size
        )
    }

    suspend fun importBackupJson(json: String): BackupImportResult {
        val backup = BackupSerializer.decode(json)
        val previousTasks = taskDao.getAllWithSubtasks().map { it.task.id }
        previousTasks.forEach { reminderScheduler.cancel(it) }

        val validProjectIds = backup.projects.map { it.id }.toSet()
        var subtasksCount = 0

        database.withTransaction {
            taskDao.deleteAllTasks()
            projectDao.deleteAll()

            backup.projects.forEach { project ->
                projectDao.upsert(project.toEntity())
            }

            backup.tasks.forEach { rawTask ->
                val safeTask = if (rawTask.projectId != null && rawTask.projectId !in validProjectIds) {
                    rawTask.copy(projectId = null)
                } else {
                    rawTask
                }
                taskDao.upsertTask(safeTask.toEntity())
                if (safeTask.subtasks.isNotEmpty()) {
                    subtasksCount += safeTask.subtasks.size
                    taskDao.upsertSubtasks(
                        safeTask.subtasks.mapIndexed { idx, sub ->
                            sub.copy(taskId = safeTask.id, sortOrder = idx).toEntity()
                        }
                    )
                }
            }
        }

        rescheduleAllActiveReminders()
        refreshWidgets()
        return BackupImportResult(
            projectsCount = backup.projects.size,
            tasksCount = backup.tasks.size,
            subtasksCount = subtasksCount
        )
    }

    /**
     * Mescla um JSON vindo do Moray Desktop (ou outro aparelho) sem apagar alterações locais.
     * Tarefas divergentes são retornadas como [SyncMergeResult.conflicts] para resolução humana.
     */
    suspend fun mergeBackupJsonWithConflicts(json: String): SyncMergeResult {
        val backup = BackupSerializer.decode(json)
        val localProjects = projectDao.getAll().map { it.toDomain() }
        val localTasks = taskDao.getAllWithSubtasks().map { it.toDomain() }

        val mergeResult = SyncConflictEngine.merge(
            localProjects = localProjects,
            localTasks = localTasks,
            remoteProjects = backup.projects,
            remoteTasks = backup.tasks
        )

        val validProjectIds = mergeResult.mergedProjects.map { it.id }.toSet()
        database.withTransaction {
            mergeResult.mergedProjects.forEach { project ->
                projectDao.upsert(project.toEntity())
            }
            mergeResult.mergedTasks.forEach { rawTask ->
                val safeTask = if (rawTask.projectId != null && rawTask.projectId !in validProjectIds) {
                    rawTask.copy(projectId = null)
                } else {
                    rawTask
                }
                taskDao.upsertTask(safeTask.toEntity())
                if (safeTask.subtasks.isNotEmpty()) {
                    taskDao.upsertSubtasks(
                        safeTask.subtasks.mapIndexed { idx, sub ->
                            sub.copy(taskId = safeTask.id, sortOrder = idx).toEntity()
                        }
                    )
                }
            }
        }

        rescheduleAllActiveReminders()
        refreshWidgets()
        return mergeResult
    }

    suspend fun applyResolvedConflictTasks(tasks: List<Task>) {
        tasks.forEach { saveTask(it) }
    }

    suspend fun refreshAllWidgets() {
        refreshWidgets()
    }

    /**
     * Apaga permanentemente todas as tarefas, subtarefas e projetos locais,
     * cancela todos os lembretes agendados no AlarmManager e atualiza o widget Glance.
     */
    suspend fun clearAllData() {
        val existingTaskIds = taskDao.getAllWithSubtasks().map { it.task.id }
        existingTaskIds.forEach { reminderScheduler.cancel(it) }

        database.withTransaction {
            taskDao.deleteAllTasks()
            projectDao.deleteAll()
        }

        refreshWidgets()
    }

    private suspend fun refreshWidgets() {
        runCatching { TodayTasksWidget().updateAll(context) }
        runCatching { QuickAddWidget().updateAll(context) }
    }
}

data class BackupExportResult(
    val json: String,
    val projectsCount: Int,
    val tasksCount: Int
)

data class BackupImportResult(
    val projectsCount: Int,
    val tasksCount: Int,
    val subtasksCount: Int
)

data class TodayWidgetSnapshot(
    val activeTasks: List<Task>,
    val completedTodayCount: Int
)
