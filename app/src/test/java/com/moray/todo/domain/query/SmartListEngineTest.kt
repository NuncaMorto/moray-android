package com.moray.todo.domain.query

import com.moray.todo.domain.model.Priority
import com.moray.todo.domain.model.Project
import com.moray.todo.domain.model.RecurrenceFrequency
import com.moray.todo.domain.model.RecurrenceRule
import com.moray.todo.domain.model.Task
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class SmartListEngineTest {

    private val today = LocalDate.of(2026, 12, 22)
    private val workProject = Project(id = "p-work", name = "Trabalho")
    private val projectsById = mapOf(workProject.id to workProject)

    private val sampleTasks = listOf(
        Task(
            id = "t-high",
            title = "Fechar proposta urgente",
            projectId = workProject.id,
            priority = Priority.HIGH,
            deadlineDate = today.plusDays(1),
            reminderEnabled = true,
            tags = listOf("cliente", "foco")
        ),
        Task(
            id = "t-recurring",
            title = "Revisar finanças da semana",
            projectId = workProject.id,
            priority = Priority.MEDIUM,
            recurrenceRule = RecurrenceRule(frequency = RecurrenceFrequency.WEEKLY),
            tags = listOf("rotina")
        ),
        Task(
            id = "t-orphan",
            title = "Comprar pilhas AA",
            projectId = null,
            priority = Priority.NONE,
            deadlineDate = today.plusDays(4),
            tags = listOf("casa")
        ),
        Task(
            id = "t-completed-high",
            title = "Enviar relatório mensal",
            projectId = null,
            priority = Priority.HIGH,
            deadlineDate = today,
            recurrenceRule = RecurrenceRule(frequency = RecurrenceFrequency.MONTHLY),
            tags = listOf("cliente"),
            isCompleted = true
        )
    )

    @Test
    fun `built-in smart lists evaluate all four criteria accurately and exclude completed tasks`() {
        assertEquals(4, SmartListEngine.builtInLists.size)

        val highList = SmartListEngine.findById(SmartListEngine.BUILTIN_HIGH_PRIORITY_ID, emptyList())!!
        assertEquals(listOf("t-high"), SmartListEngine.filterTasks(highList, sampleTasks, projectsById).map { it.id })

        val deadlineList = SmartListEngine.findById(SmartListEngine.BUILTIN_WITH_DEADLINE_ID, emptyList())!!
        assertEquals(
            listOf("t-high", "t-orphan"),
            SmartListEngine.filterTasks(deadlineList, sampleTasks, projectsById).map { it.id }
        )

        val recurringList = SmartListEngine.findById(SmartListEngine.BUILTIN_RECURRING_ID, emptyList())!!
        assertEquals(
            listOf("t-recurring"),
            SmartListEngine.filterTasks(recurringList, sampleTasks, projectsById).map { it.id }
        )

        val noProjectList = SmartListEngine.findById(SmartListEngine.BUILTIN_WITHOUT_PROJECT_ID, emptyList())!!
        assertEquals(
            listOf("t-orphan"),
            SmartListEngine.filterTasks(noProjectList, sampleTasks, projectsById).map { it.id }
        )
        assertEquals(1, SmartListEngine.countMatches(noProjectList, sampleTasks, projectsById))
    }

    @Test
    fun `creates, renames and deletes custom smart lists while protecting built-in lists`() {
        assertNull(SmartListEngine.createCustom("   ", TaskSearchFilter(highPriorityOnly = true)))
        assertNull(SmartListEngine.createCustom("Vazio", TaskSearchFilter()))

        val created = SmartListEngine.createCustom(
            name = "  Clientes urgentes  ",
            filter = TaskSearchFilter(
                query = " proposta ",
                highPriorityOnly = true,
                withDeadlineOnly = true,
                withReminderOnly = true,
                selectedTags = setOf("@Cliente", "FOCO")
            ),
            id = "custom-1",
            createdAtEpochMs = 1700000000000L
        )
        assertNotNull(created)
        assertEquals("Clientes urgentes", created!!.name)
        assertEquals("proposta", created.filter.query)
        assertEquals(setOf("cliente", "foco"), created.filter.selectedTags)
        assertEquals(
            listOf("t-high"),
            SmartListEngine.filterTasks(created, sampleTasks, projectsById).map { it.id }
        )

        val renamed = SmartListEngine.renameCustom(listOf(created), "custom-1", "VIPs")
        assertEquals("VIPs", renamed.first().name)

        // Blank rename is ignored
        val unchanged = SmartListEngine.renameCustom(renamed, "custom-1", "   ")
        assertEquals("VIPs", unchanged.first().name)

        // Delete removes custom list
        val afterDelete = SmartListEngine.deleteCustom(renamed, "custom-1")
        assertTrue(afterDelete.isEmpty())

        // Built-in lists remain protected from rename/delete
        val builtInProtection = SmartListEngine.deleteCustom(
            SmartListEngine.builtInLists,
            SmartListEngine.BUILTIN_HIGH_PRIORITY_ID
        )
        assertEquals(4, builtInProtection.size)
    }

    @Test
    fun `serializes and deserializes custom smart lists cleanly with unicode and special characters`() {
        val customLists = listOf(
            SmartList(
                id = "c-1",
                name = "Relatórios \"Q4\" \\ Revisão",
                filter = TaskSearchFilter(
                    query = "orçamento 2026",
                    highPriorityOnly = true,
                    withDeadlineOnly = true,
                    withReminderOnly = true,
                    completedOnly = false,
                    recurringOnly = false,
                    withoutProjectOnly = false,
                    selectedTags = setOf("financeiro", "ação")
                ),
                isBuiltIn = false,
                icon = SmartListIcon.FILTER,
                createdAtEpochMs = 1766400000000L
            ),
            SmartList(
                id = "c-2",
                name = "Concluídas cliente",
                filter = TaskSearchFilter(
                    completedOnly = true,
                    selectedTags = setOf("cliente")
                ),
                isBuiltIn = false,
                icon = SmartListIcon.FILTER,
                createdAtEpochMs = 1766400005000L
            )
        )

        val encoded = SmartListSerializer.encode(SmartListEngine.builtInLists + customLists)
        val decoded = SmartListSerializer.decode(encoded)

        // Built-in lists are not duplicated in custom storage
        assertEquals(2, decoded.size)
        assertEquals(customLists[0].id, decoded[0].id)
        assertEquals(customLists[0].name, decoded[0].name)
        assertEquals(customLists[0].filter, decoded[0].filter)
        assertEquals(customLists[1].filter, decoded[1].filter)

        // Decoded filter matches completed client task accurately
        assertEquals(
            listOf("t-completed-high"),
            SmartListEngine.filterTasks(decoded[1], sampleTasks, projectsById).map { it.id }
        )
    }

    @Test
    fun `serializer gracefully handles empty, malformed or future schema inputs`() {
        assertEquals(emptyList<SmartList>(), SmartListSerializer.decode(null))
        assertEquals(emptyList<SmartList>(), SmartListSerializer.decode(""))
        assertEquals(emptyList<SmartList>(), SmartListSerializer.decode("{invalid json"))
        assertEquals(
            emptyList<SmartList>(),
            SmartListSerializer.decode("{\"schemaVersion\":99,\"lists\":[]}")
        )
    }

    @Test
    fun `summarizes and suggests readable Portuguese names for filters`() {
        val filter = TaskSearchFilter(
            highPriorityOnly = true,
            withDeadlineOnly = true,
            selectedTags = setOf("foco")
        )
        assertEquals("Alta prioridade · Com prazo · @foco", SmartListEngine.summarizeFilterPt(filter))
        assertEquals("@foco", SmartListEngine.suggestNameForFilter(filter))

        val queryFilter = TaskSearchFilter(query = "reunião", withReminderOnly = true)
        assertEquals("Reunião", SmartListEngine.suggestNameForFilter(queryFilter))
    }
}
