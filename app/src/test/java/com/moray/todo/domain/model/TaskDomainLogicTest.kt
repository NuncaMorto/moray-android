package com.moray.todo.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class TaskDomainLogicTest {

    private val today = LocalDate.of(2026, 4, 20)

    @Test
    fun `separates scheduledDate overdue from deadlineDate urgency`() {
        val task = Task(
            title = "Escrever TCC",
            scheduledDate = today.minusDays(1),
            deadlineDate = today.plusDays(5)
        )

        assertTrue(task.isOverdueScheduled(today))
        assertFalse(task.isDeadlinePast(today))
        assertFalse(task.isDeadlineApproaching(today))
    }

    @Test
    fun `detects approaching deadline within 2 days`() {
        val task = Task(
            title = "Enviar documentos",
            scheduledDate = today,
            deadlineDate = today.plusDays(2)
        )

        assertFalse(task.isOverdueScheduled(today))
        assertTrue(task.isScheduledForToday(today))
        assertTrue(task.isDeadlineApproaching(today))
        assertFalse(task.isDeadlinePast(today))
    }

    @Test
    fun `identifies inbox tasks strictly`() {
        val inboxTask = Task(title = "Ideia solta")
        val scheduledTask = Task(title = "Com data", scheduledDate = today)
        val projectTask = Task(title = "Com projeto", projectId = "proj-1")

        assertTrue(inboxTask.isInbox())
        assertFalse(scheduledTask.isInbox())
        assertFalse(projectTask.isInbox())
    }

    @Test
    fun `computes project progress safely even when empty`() {
        val empty = ProjectWithStats(Project(name = "Vazio"), activeCount = 0, completedCount = 0)
        val half = ProjectWithStats(Project(name = "Meio"), activeCount = 2, completedCount = 2)

        assertEquals(0f, empty.progress, 0.0001f)
        assertEquals(0.5f, half.progress, 0.0001f)
    }
}
