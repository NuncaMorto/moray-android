package com.moray.todo.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime

class TaskDuplicatorTest {

    @Test
    fun `clones task attributes and resets completion state and subtask completion`() {
        val recurrence = RecurrenceRule(
            frequency = RecurrenceFrequency.WEEKLY,
            interval = 2,
            basis = RecurrenceBasis.AFTER_COMPLETION,
            dayOfWeek = DayOfWeek.WEDNESDAY
        )
        val source = Task(
            id = "task-orig",
            title = "  Revisar orçamento mensal  ",
            notesMarkdown = "Conferir **cartão** e contas fixas",
            projectId = "proj-financas",
            sectionName = "Prioritárias",
            scheduledDate = LocalDate.of(2026, 12, 22),
            scheduledTime = LocalTime.of(10, 30),
            timeBucket = TimeBucket.MORNING,
            deadlineDate = LocalDate.of(2026, 12, 28),
            durationMinutes = 45,
            priority = Priority.HIGH,
            tags = listOf("financeiro", "mensal"),
            recurrenceRule = recurrence,
            reminderEnabled = true,
            reminderUrgent = true,
            isCompleted = true,
            completedAtEpochMs = 1_700_000_000_000L,
            createdAtEpochMs = 1_699_000_000_000L,
            sortOrder = 3,
            subtasks = listOf(
                Subtask(id = "sub-2", taskId = "task-orig", title = "Pagar energia", isCompleted = true, sortOrder = 1),
                Subtask(id = "sub-1", taskId = "task-orig", title = "Exportar extrato", isCompleted = true, sortOrder = 0),
                Subtask(id = "sub-3", taskId = "task-orig", title = "Arquivar comprovantes", isCompleted = false, sortOrder = 2)
            )
        )

        var counter = 0
        val duplicated = TaskDuplicator.duplicate(
            source = source,
            newId = "task-copy",
            nowEpochMs = 1_800_000_000_000L,
            subtaskIdGenerator = { "copy-sub-${++counter}" }
        )

        assertEquals("task-copy", duplicated.id)
        assertNotEquals(source.id, duplicated.id)
        assertEquals("Revisar orçamento mensal", duplicated.title)
        assertEquals(source.notesMarkdown, duplicated.notesMarkdown)
        assertEquals(source.projectId, duplicated.projectId)
        assertEquals(source.sectionName, duplicated.sectionName)
        assertEquals(source.scheduledDate, duplicated.scheduledDate)
        assertEquals(source.scheduledTime, duplicated.scheduledTime)
        assertEquals(source.timeBucket, duplicated.timeBucket)
        assertEquals(source.deadlineDate, duplicated.deadlineDate)
        assertEquals(source.durationMinutes, duplicated.durationMinutes)
        assertEquals(source.priority, duplicated.priority)
        assertEquals(listOf("financeiro", "mensal"), duplicated.tags)
        assertEquals(recurrence, duplicated.recurrenceRule)
        assertTrue(duplicated.reminderEnabled)
        assertTrue(duplicated.reminderUrgent)
        assertFalse(duplicated.isCompleted)
        assertNull(duplicated.completedAtEpochMs)
        assertEquals(1_800_000_000_000L, duplicated.createdAtEpochMs)
        assertEquals(source.sortOrder, duplicated.sortOrder)

        assertEquals(3, duplicated.subtasks.size)
        assertEquals(
            listOf("Exportar extrato", "Pagar energia", "Arquivar comprovantes"),
            duplicated.subtasks.map { it.title }
        )
        assertEquals(listOf("copy-sub-1", "copy-sub-2", "copy-sub-3"), duplicated.subtasks.map { it.id })
        assertEquals(listOf(0, 1, 2), duplicated.subtasks.map { it.sortOrder })
        assertTrue(duplicated.subtasks.all { it.taskId == "task-copy" })
        assertTrue(duplicated.subtasks.none { it.isCompleted })
    }

    @Test
    fun `duplicates minimal inbox task cleanly with unique generated id`() {
        val source = Task(id = "inbox-1", title = "Comprar filtro de café")

        val copy = TaskDuplicator.duplicate(source)

        assertNotEquals(source.id, copy.id)
        assertEquals("Comprar filtro de café", copy.title)
        assertNull(copy.projectId)
        assertNull(copy.sectionName)
        assertNull(copy.recurrenceRule)
        assertTrue(copy.tags.isEmpty())
        assertTrue(copy.subtasks.isEmpty())
        assertFalse(copy.isCompleted)
        assertTrue(copy.isInbox())
    }
}
