package com.moray.todo.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface ProjectDao {
    @Query("SELECT * FROM projects ORDER BY sortOrder ASC, createdAtEpochMs ASC")
    fun observeAll(): Flow<List<ProjectEntity>>

    @Query("SELECT * FROM projects ORDER BY sortOrder ASC, createdAtEpochMs ASC")
    suspend fun getAll(): List<ProjectEntity>

    @Query("SELECT * FROM projects WHERE LOWER(name) = LOWER(:name) LIMIT 1")
    suspend fun findByName(name: String): ProjectEntity?

    @Upsert
    suspend fun upsert(project: ProjectEntity)

    @Delete
    suspend fun delete(project: ProjectEntity)

    @Query("DELETE FROM projects")
    suspend fun deleteAll()

    @Query("SELECT COUNT(*) FROM projects")
    suspend fun count(): Int
}

@Dao
interface TaskDao {
    @Transaction
    @Query("SELECT * FROM tasks ORDER BY isCompleted ASC, priorityLevel DESC, sortOrder ASC, createdAtEpochMs DESC")
    fun observeAllWithSubtasks(): Flow<List<TaskWithSubtasks>>

    @Transaction
    @Query("SELECT * FROM tasks ORDER BY sortOrder ASC, createdAtEpochMs ASC")
    suspend fun getAllWithSubtasks(): List<TaskWithSubtasks>

    @Transaction
    @Query("SELECT * FROM tasks WHERE id = :taskId LIMIT 1")
    suspend fun getByIdWithSubtasks(taskId: String): TaskWithSubtasks?

    @Transaction
    @Query("SELECT * FROM tasks WHERE isCompleted = 0 AND reminderEnabled = 1 AND scheduledDate IS NOT NULL AND scheduledTime IS NOT NULL")
    suspend fun getTasksWithActiveReminders(): List<TaskWithSubtasks>

    @Transaction
    @Query("SELECT * FROM tasks WHERE isCompleted = 0 AND (scheduledDate = :todayIso OR (scheduledDate < :todayIso) OR (scheduledDate IS NULL AND deadlineDate = :todayIso)) ORDER BY priorityLevel DESC, scheduledTime ASC")
    suspend fun getTodayAndOverdueTasks(todayIso: String): List<TaskWithSubtasks>

    @Query("SELECT COUNT(*) FROM tasks WHERE isCompleted = 1 AND (scheduledDate = :todayIso OR deadlineDate = :todayIso)")
    suspend fun countTodayCompletedTasks(todayIso: String): Int

    @Upsert
    suspend fun upsertTask(task: TaskEntity)

    @Upsert
    suspend fun upsertSubtasks(subtasks: List<SubtaskEntity>)

    @Query("DELETE FROM subtasks WHERE taskId = :taskId")
    suspend fun deleteSubtasksForTask(taskId: String)

    @Query("DELETE FROM tasks WHERE id = :taskId")
    suspend fun deleteTaskById(taskId: String)

    @Query("DELETE FROM tasks WHERE id IN (:taskIds)")
    suspend fun deleteTasksByIds(taskIds: List<String>)

    @Query("DELETE FROM tasks")
    suspend fun deleteAllTasks()

    @Update
    suspend fun updateSubtask(subtask: SubtaskEntity)

    @Query("SELECT COUNT(*) FROM tasks")
    suspend fun count(): Int
}
