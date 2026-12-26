package com.moray.todo.domain.model

import java.util.UUID

/**
 * Regras puras (JVM) para duplicação de tarefas.
 * Clona título, notas, projeto, seção, agendamento, prazo, duração, prioridade,
 * @tags, recorrência e subtarefas sempre desmarcadas com novos IDs.
 */
object TaskDuplicator {

    fun duplicate(
        source: Task,
        newId: String = UUID.randomUUID().toString(),
        nowEpochMs: Long = System.currentTimeMillis(),
        subtaskIdGenerator: () -> String = { UUID.randomUUID().toString() }
    ): Task {
        val clonedSubtasks = source.subtasks
            .sortedBy { it.sortOrder }
            .mapIndexed { index, subtask ->
                Subtask(
                    id = subtaskIdGenerator(),
                    taskId = newId,
                    title = subtask.title,
                    isCompleted = false,
                    sortOrder = index
                )
            }

        return Task(
            id = newId,
            title = source.title.trim().ifBlank { source.title },
            notesMarkdown = source.notesMarkdown,
            projectId = source.projectId,
            sectionName = source.sectionName,
            scheduledDate = source.scheduledDate,
            scheduledTime = source.scheduledTime,
            timeBucket = source.timeBucket,
            deadlineDate = source.deadlineDate,
            durationMinutes = source.durationMinutes,
            priority = source.priority,
            tags = source.tags.toList(),
            recurrenceRule = source.recurrenceRule,
            reminderEnabled = source.reminderEnabled,
            reminderUrgent = source.reminderUrgent,
            isCompleted = false,
            completedAtEpochMs = null,
            createdAtEpochMs = nowEpochMs,
            sortOrder = source.sortOrder,
            subtasks = clonedSubtasks
        )
    }
}
