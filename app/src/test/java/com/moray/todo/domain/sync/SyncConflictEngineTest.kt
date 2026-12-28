package com.moray.todo.domain.sync

import com.moray.todo.domain.model.Priority
import com.moray.todo.domain.model.Project
import com.moray.todo.domain.model.Subtask
import com.moray.todo.domain.model.Task
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class SyncConflictEngineTest {

    private val baseDate = LocalDate.of(2026, 12, 28)

    @Test
    fun `merge imports new desktop tasks without conflict`() {
        val local = listOf(Task(id = "t1", title = "Revisar contrato", scheduledDate = baseDate))
        val remote = listOf(
            Task(id = "t1", title = "Revisar contrato", scheduledDate = baseDate),
            Task(id = "t2", title = "Nova tarefa do Desktop", scheduledDate = baseDate)
        )

        val result = SyncConflictEngine.merge(
            localProjects = emptyList(),
            localTasks = local,
            remoteProjects = listOf(Project(id = "p1", name = "Design System")),
            remoteTasks = remote
        )

        assertEquals(0, result.conflicts.size)
        assertEquals(1, result.autoMergedCount)
        assertEquals(2, result.mergedTasks.size)
        assertEquals(1, result.mergedProjects.size)
    }

    @Test
    fun `merge detects conflict when same task diverges between Android and Desktop`() {
        val local = Task(
            id = "t1",
            title = "Revisar contrato de locação",
            priority = Priority.HIGH,
            scheduledDate = baseDate,
            notesMarkdown = "Confirmar cláusula IPCA"
        )
        val remote = local.copy(
            priority = Priority.MEDIUM,
            scheduledDate = baseDate.plusDays(2),
            notesMarkdown = "Anexar comprovante atualizado"
        )

        val result = SyncConflictEngine.merge(
            localProjects = emptyList(),
            localTasks = listOf(local),
            remoteProjects = emptyList(),
            remoteTasks = listOf(remote)
        )

        assertEquals(1, result.conflicts.size)
        assertEquals("t1", result.conflicts.first().taskId)
    }

    @Test
    fun `resolveConflict SAVE_BOTH_AS_COPY preserves both versions with distinct ids`() {
        val local = Task(id = "t1", title = "Revisar contrato", priority = Priority.HIGH)
        val remote = Task(
            id = "t1",
            title = "Revisar contrato",
            priority = Priority.MEDIUM,
            subtasks = listOf(Subtask(id = "s1", taskId = "t1", title = "Checar anexo"))
        )
        val conflict = SyncConflict(taskId = "t1", localTask = local, remoteTask = remote)

        val resolved = SyncConflictEngine.resolveConflict(conflict, ConflictResolutionChoice.SAVE_BOTH_AS_COPY)

        assertEquals(2, resolved.size)
        assertEquals("t1", resolved[0].id)
        assertNotEquals("t1", resolved[1].id)
        assertTrue(resolved[1].title.contains("cópia"))
        assertEquals(resolved[1].id, resolved[1].subtasks.first().taskId)
    }
}
