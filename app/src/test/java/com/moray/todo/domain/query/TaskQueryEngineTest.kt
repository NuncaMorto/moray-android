package com.moray.todo.domain.query

import com.moray.todo.domain.model.Priority
import com.moray.todo.domain.model.Project
import com.moray.todo.domain.model.RecurrenceFrequency
import com.moray.todo.domain.model.RecurrenceRule
import com.moray.todo.domain.model.Task
import com.moray.todo.domain.model.TimeBucket
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime

class TaskQueryEngineTest {

    private val today = LocalDate.of(2026, 12, 21)

    private val workProject = Project(id = "p-work", name = "Trabalho")
    private val homeProject = Project(id = "p-home", name = "Casa")
    private val projectsById = mapOf(
        workProject.id to workProject,
        homeProject.id to homeProject
    )

    private val sampleTasks = listOf(
        Task(
            id = "t1",
            title = "Preparar apresentação do trimestre",
            notesMarkdown = "Revisar slides com **métricas** finais",
            projectId = workProject.id,
            sectionName = "Revisão",
            scheduledDate = today,
            scheduledTime = LocalTime.of(15, 0),
            timeBucket = TimeBucket.AFTERNOON,
            deadlineDate = today.plusDays(2),
            priority = Priority.HIGH,
            tags = listOf("foco", "cliente"),
            reminderEnabled = true,
            isCompleted = false
        ),
        Task(
            id = "t2",
            title = "Comprar café e frutas",
            projectId = homeProject.id,
            scheduledDate = today,
            scheduledTime = LocalTime.of(9, 0),
            timeBucket = TimeBucket.MORNING,
            priority = Priority.LOW,
            tags = listOf("casa"),
            reminderEnabled = false,
            isCompleted = false
        ),
        Task(
            id = "t3",
            title = "Pagar fatura de energia",
            projectId = homeProject.id,
            scheduledDate = today,
            timeBucket = TimeBucket.EVENING,
            deadlineDate = today.plusDays(1),
            priority = Priority.MEDIUM,
            tags = listOf("casa", "financeiro"),
            reminderEnabled = true,
            isCompleted = false
        ),
        Task(
            id = "t4",
            title = "Enviar contrato assinado",
            projectId = workProject.id,
            scheduledDate = today.minusDays(1),
            deadlineDate = today,
            priority = Priority.HIGH,
            tags = listOf("cliente", "jurídico"),
            reminderEnabled = false,
            isCompleted = true
        )
    )

    @Test
    fun `normalizes tags and parses multiple tag inputs cleanly`() {
        assertEquals("trabalho", TaskQueryEngine.normalizeTag("  @Trabalho "))
        assertEquals("foco-diario", TaskQueryEngine.normalizeTag("@@Foco   Diario!"))
        assertEquals("", TaskQueryEngine.normalizeTag("@@@   "))
        assertEquals(
            listOf("casa", "financeiro", "urgente"),
            TaskQueryEngine.parseTagsInput("@Casa, financeiro; @CASA  urgente")
        )
    }

    @Test
    fun `extracts available tags sorted by frequency descending then alphabetically`() {
        val tags = TaskQueryEngine.extractAvailableTags(sampleTasks)
        assertEquals(listOf("casa", "cliente", "financeiro", "foco", "jurídico"), tags)
    }

    @Test
    fun `filters by combinable quick chips and tags`() {
        val highWithDeadlineAndReminder = TaskQueryEngine.filterTasks(
            tasks = sampleTasks,
            filter = TaskSearchFilter(
                highPriorityOnly = true,
                withDeadlineOnly = true,
                withReminderOnly = true
            ),
            projectsById = projectsById
        )
        assertEquals(listOf("t1"), highWithDeadlineAndReminder.map { it.id })

        val homeAndFinance = TaskQueryEngine.filterTasks(
            tasks = sampleTasks,
            filter = TaskSearchFilter(selectedTags = setOf("casa", "financeiro")),
            projectsById = projectsById
        )
        assertEquals(listOf("t3"), homeAndFinance.map { it.id })

        val completedClient = TaskQueryEngine.filterTasks(
            tasks = sampleTasks,
            filter = TaskSearchFilter(
                completedOnly = true,
                selectedTags = setOf("cliente")
            ),
            projectsById = projectsById
        )
        assertEquals(listOf("t4"), completedClient.map { it.id })
    }

    @Test
    fun `searches across title, notes, project name, section and at-tags`() {
        val byNote = TaskQueryEngine.filterTasks(
            tasks = sampleTasks,
            filter = TaskSearchFilter(query = "métricas"),
            projectsById = projectsById
        )
        assertEquals(listOf("t1"), byNote.map { it.id })

        val byProject = TaskQueryEngine.filterTasks(
            tasks = sampleTasks,
            filter = TaskSearchFilter(query = "casa"),
            projectsById = projectsById
        )
        assertEquals(listOf("t3", "t2"), byProject.map { it.id })

        val byTagWithAt = TaskQueryEngine.filterTasks(
            tasks = sampleTasks,
            filter = TaskSearchFilter(query = "@financeiro"),
            projectsById = projectsById
        )
        assertEquals(listOf("t3"), byTagWithAt.map { it.id })

        val bySection = TaskQueryEngine.filterTasks(
            tasks = sampleTasks,
            filter = TaskSearchFilter(query = "Revisão"),
            projectsById = projectsById
        )
        assertEquals(listOf("t1"), bySection.map { it.id })
    }

    @Test
    fun `sorts tasks by period, priority and deadline accurately`() {
        val active = sampleTasks.filter { !it.isCompleted }

        val byPeriod = TaskQueryEngine.sortTasks(active, TaskSortOption.DEFAULT)
        assertEquals(listOf("t2", "t1", "t3"), byPeriod.map { it.id })

        val byPriority = TaskQueryEngine.sortTasks(active, TaskSortOption.PRIORITY)
        assertEquals(listOf("t1", "t3", "t2"), byPriority.map { it.id })

        val byDeadline = TaskQueryEngine.sortTasks(active, TaskSortOption.DEADLINE)
        assertEquals(listOf("t3", "t1", "t2"), byDeadline.map { it.id })
    }

    @Test
    fun `filter metadata flags reflect active criteria accurately`() {
        val empty = TaskSearchFilter()
        assertFalse(empty.hasActiveFilters)
        assertFalse(empty.hasAnyCriteria)

        val queryOnly = TaskSearchFilter(query = "café")
        assertFalse(queryOnly.hasActiveFilters)
        assertTrue(queryOnly.hasAnyCriteria)

        val chipOnly = TaskSearchFilter(withDeadlineOnly = true)
        assertTrue(chipOnly.hasActiveFilters)
        assertTrue(chipOnly.hasAnyCriteria)

        val recurringOnly = TaskSearchFilter(recurringOnly = true)
        assertTrue(recurringOnly.hasActiveFilters)
        assertTrue(recurringOnly.hasAnyCriteria)

        val noProjectOnly = TaskSearchFilter(withoutProjectOnly = true)
        assertTrue(noProjectOnly.hasActiveFilters)
        assertTrue(noProjectOnly.hasAnyCriteria)
    }

    @Test
    fun `filters recurring and without-project tasks accurately`() {
        val tasks = sampleTasks + listOf(
            Task(
                id = "t5",
                title = "Pagar aluguel",
                projectId = null,
                recurrenceRule = RecurrenceRule(frequency = RecurrenceFrequency.MONTHLY)
            )
        )

        val recurring = TaskQueryEngine.filterTasks(
            tasks = tasks,
            filter = TaskSearchFilter(recurringOnly = true),
            projectsById = projectsById
        )
        assertEquals(listOf("t5"), recurring.map { it.id })

        val withoutProject = TaskQueryEngine.filterTasks(
            tasks = tasks,
            filter = TaskSearchFilter(withoutProjectOnly = true),
            projectsById = projectsById
        )
        assertEquals(listOf("t5"), withoutProject.map { it.id })
    }
}
