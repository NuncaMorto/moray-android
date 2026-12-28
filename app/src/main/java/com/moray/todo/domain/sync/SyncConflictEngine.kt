package com.moray.todo.domain.sync

import com.moray.todo.domain.model.Project
import com.moray.todo.domain.model.Task
import java.util.UUID

/**
 * Conflito legível entre uma tarefa editada localmente no Android
 * e uma versão divergente recebida do Moray Desktop (ou backup externo).
 */
data class SyncConflict(
    val taskId: String,
    val localTask: Task,
    val remoteTask: Task,
    val remoteSourceLabel: String = "Windows · Moray Desktop"
)

data class SyncMergeResult(
    val mergedProjects: List<Project>,
    val mergedTasks: List<Task>,
    val conflicts: List<SyncConflict>,
    val autoMergedCount: Int
)

enum class ConflictResolutionChoice {
    KEEP_LOCAL,
    KEEP_REMOTE,
    SAVE_BOTH_AS_COPY
}

/**
 * Motor determinístico de mesclagem offline-first Android ↔ Desktop.
 * - Projetos novos são mesclados sem perda.
 * - Tarefas idênticas ou novas entram automaticamente.
 * - Tarefas editadas com divergência relevante geram [SyncConflict] legível
 *   para o usuário escolher (manter local, manter Desktop ou salvar ambas como cópia).
 */
object SyncConflictEngine {

    fun merge(
        localProjects: List<Project>,
        localTasks: List<Task>,
        remoteProjects: List<Project>,
        remoteTasks: List<Task>,
        remoteSourceLabel: String = "Windows · Moray Desktop"
    ): SyncMergeResult {
        val projectsById = LinkedHashMap<String, Project>()
        localProjects.forEach { projectsById[it.id] = it }
        remoteProjects.forEach { remote ->
            if (remote.id !in projectsById) {
                projectsById[remote.id] = remote
            }
        }

        val localById = localTasks.associateBy { it.id }
        val resultTasks = LinkedHashMap<String, Task>()
        localTasks.forEach { resultTasks[it.id] = it }

        val conflicts = mutableListOf<SyncConflict>()
        var autoMerged = 0

        for (remote in remoteTasks) {
            val local = localById[remote.id]
            if (local == null) {
                resultTasks[remote.id] = remote
                autoMerged++
                continue
            }

            if (areSemanticallyEqual(local, remote)) {
                continue
            }

            // Se apenas um lado mudou de forma trivial (ex.: mesmo título e notas, diferença só de ordenação)
            // ou se houve edição concorrente relevante em título/prazo/prioridade/notas/status -> conflito explícito
            conflicts += SyncConflict(
                taskId = local.id,
                localTask = local,
                remoteTask = remote,
                remoteSourceLabel = remoteSourceLabel
            )
        }

        return SyncMergeResult(
            mergedProjects = projectsById.values.toList(),
            mergedTasks = resultTasks.values.toList(),
            conflicts = conflicts,
            autoMergedCount = autoMerged
        )
    }

    fun resolveConflict(
        conflict: SyncConflict,
        choice: ConflictResolutionChoice
    ): List<Task> = when (choice) {
        ConflictResolutionChoice.KEEP_LOCAL -> listOf(conflict.localTask)
        ConflictResolutionChoice.KEEP_REMOTE -> listOf(conflict.remoteTask)
        ConflictResolutionChoice.SAVE_BOTH_AS_COPY -> {
            val copyId = UUID.randomUUID().toString()
            val remoteCopy = conflict.remoteTask.copy(
                id = copyId,
                title = "${conflict.remoteTask.title} (cópia Desktop)",
                subtasks = conflict.remoteTask.subtasks.map { sub ->
                    sub.copy(id = UUID.randomUUID().toString(), taskId = copyId)
                }
            )
            listOf(conflict.localTask, remoteCopy)
        }
    }

    private fun areSemanticallyEqual(a: Task, b: Task): Boolean =
        a.title.trim() == b.title.trim() &&
            a.notesMarkdown.trim() == b.notesMarkdown.trim() &&
            a.scheduledDate == b.scheduledDate &&
            a.scheduledTime == b.scheduledTime &&
            a.deadlineDate == b.deadlineDate &&
            a.priority == b.priority &&
            a.projectId == b.projectId &&
            a.isCompleted == b.isCompleted &&
            a.durationMinutes == b.durationMinutes &&
            a.tags.toSet() == b.tags.toSet()
}
