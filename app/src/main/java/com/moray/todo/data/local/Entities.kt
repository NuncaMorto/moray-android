package com.moray.todo.data.local

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation
import com.moray.todo.domain.model.Priority
import com.moray.todo.domain.model.Project
import com.moray.todo.domain.model.ProjectShapeToken
import com.moray.todo.domain.model.ProjectViewMode
import com.moray.todo.domain.model.RecurrenceBasis
import com.moray.todo.domain.model.RecurrenceFrequency
import com.moray.todo.domain.model.RecurrenceRule
import com.moray.todo.domain.model.Subtask
import com.moray.todo.domain.model.Task
import com.moray.todo.domain.model.TimeBucket
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime

@Entity(tableName = "projects")
data class ProjectEntity(
    @PrimaryKey val id: String,
    val name: String,
    val areaName: String?,
    val colorIndex: Int,
    val shapeToken: String,
    val viewMode: String,
    val sortOrder: Int,
    val createdAtEpochMs: Long
)

@Entity(
    tableName = "tasks",
    foreignKeys = [
        ForeignKey(
            entity = ProjectEntity::class,
            parentColumns = ["id"],
            childColumns = ["projectId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index("projectId"),
        Index("scheduledDate"),
        Index("isCompleted")
    ]
)
data class TaskEntity(
    @PrimaryKey val id: String,
    val title: String,
    val notesMarkdown: String,
    val projectId: String?,
    val sectionName: String?,
    val scheduledDate: String?,
    val scheduledTime: String?,
    val timeBucket: String,
    val deadlineDate: String?,
    val durationMinutes: Int?,
    val priorityLevel: Int,
    val tagsSerialized: String,
    val recurrenceFrequency: String?,
    val recurrenceInterval: Int?,
    val recurrenceBasis: String?,
    val recurrenceDayOfWeek: String?,
    val recurrenceDayOfMonth: Int?,
    val reminderEnabled: Boolean,
    val reminderUrgent: Boolean,
    val isCompleted: Boolean,
    val completedAtEpochMs: Long?,
    val createdAtEpochMs: Long,
    val sortOrder: Int
)

@Entity(
    tableName = "subtasks",
    foreignKeys = [
        ForeignKey(
            entity = TaskEntity::class,
            parentColumns = ["id"],
            childColumns = ["taskId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("taskId")]
)
data class SubtaskEntity(
    @PrimaryKey val id: String,
    val taskId: String,
    val title: String,
    val isCompleted: Boolean,
    val sortOrder: Int
)

data class TaskWithSubtasks(
    @Embedded val task: TaskEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "taskId"
    )
    val subtasks: List<SubtaskEntity>
)

fun ProjectEntity.toDomain(): Project = Project(
    id = id,
    name = name,
    areaName = areaName,
    colorIndex = colorIndex,
    shapeToken = runCatching { ProjectShapeToken.valueOf(shapeToken) }.getOrDefault(ProjectShapeToken.COOKIE_6),
    viewMode = runCatching { ProjectViewMode.valueOf(viewMode) }.getOrDefault(ProjectViewMode.LIST),
    sortOrder = sortOrder,
    createdAtEpochMs = createdAtEpochMs
)

fun Project.toEntity(): ProjectEntity = ProjectEntity(
    id = id,
    name = name,
    areaName = areaName,
    colorIndex = colorIndex,
    shapeToken = shapeToken.name,
    viewMode = viewMode.name,
    sortOrder = sortOrder,
    createdAtEpochMs = createdAtEpochMs
)

fun SubtaskEntity.toDomain(): Subtask = Subtask(
    id = id,
    taskId = taskId,
    title = title,
    isCompleted = isCompleted,
    sortOrder = sortOrder
)

fun Subtask.toEntity(): SubtaskEntity = SubtaskEntity(
    id = id,
    taskId = taskId,
    title = title,
    isCompleted = isCompleted,
    sortOrder = sortOrder
)

fun TaskWithSubtasks.toDomain(): Task {
    val rule = task.recurrenceFrequency?.let { freqName ->
        val freq = runCatching { RecurrenceFrequency.valueOf(freqName) }.getOrNull() ?: return@let null
        val basis = task.recurrenceBasis?.let {
            runCatching { RecurrenceBasis.valueOf(it) }.getOrNull()
        } ?: RecurrenceBasis.FIXED_DATE
        val dow = task.recurrenceDayOfWeek?.let { runCatching { DayOfWeek.valueOf(it) }.getOrNull() }
        RecurrenceRule(
            frequency = freq,
            interval = (task.recurrenceInterval ?: 1).coerceAtLeast(1),
            basis = basis,
            dayOfWeek = dow,
            dayOfMonth = task.recurrenceDayOfMonth
        )
    }

    return Task(
        id = task.id,
        title = task.title,
        notesMarkdown = task.notesMarkdown,
        projectId = task.projectId,
        sectionName = task.sectionName,
        scheduledDate = task.scheduledDate?.let { runCatching { LocalDate.parse(it) }.getOrNull() },
        scheduledTime = task.scheduledTime?.let { runCatching { LocalTime.parse(it) }.getOrNull() },
        timeBucket = runCatching { TimeBucket.valueOf(task.timeBucket) }.getOrDefault(TimeBucket.ANYTIME),
        deadlineDate = task.deadlineDate?.let { runCatching { LocalDate.parse(it) }.getOrNull() },
        durationMinutes = task.durationMinutes,
        priority = Priority.fromLevel(task.priorityLevel),
        tags = task.tagsSerialized.split("|").filter { it.isNotBlank() },
        recurrenceRule = rule,
        reminderEnabled = task.reminderEnabled,
        reminderUrgent = task.reminderUrgent,
        isCompleted = task.isCompleted,
        completedAtEpochMs = task.completedAtEpochMs,
        createdAtEpochMs = task.createdAtEpochMs,
        sortOrder = task.sortOrder,
        subtasks = subtasks.sortedBy { it.sortOrder }.map { it.toDomain() }
    )
}

fun Task.toEntity(): TaskEntity = TaskEntity(
    id = id,
    title = title,
    notesMarkdown = notesMarkdown,
    projectId = projectId,
    sectionName = sectionName,
    scheduledDate = scheduledDate?.toString(),
    scheduledTime = scheduledTime?.toString(),
    timeBucket = timeBucket.name,
    deadlineDate = deadlineDate?.toString(),
    durationMinutes = durationMinutes,
    priorityLevel = priority.level,
    tagsSerialized = tags.joinToString("|"),
    recurrenceFrequency = recurrenceRule?.frequency?.name,
    recurrenceInterval = recurrenceRule?.interval,
    recurrenceBasis = recurrenceRule?.basis?.name,
    recurrenceDayOfWeek = recurrenceRule?.dayOfWeek?.name,
    recurrenceDayOfMonth = recurrenceRule?.dayOfMonth,
    reminderEnabled = reminderEnabled,
    reminderUrgent = reminderUrgent,
    isCompleted = isCompleted,
    completedAtEpochMs = completedAtEpochMs,
    createdAtEpochMs = createdAtEpochMs,
    sortOrder = sortOrder
)
