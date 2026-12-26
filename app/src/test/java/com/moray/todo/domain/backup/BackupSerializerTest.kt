package com.moray.todo.domain.backup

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
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime

class BackupSerializerTest {

    @Test
    fun `round-trip preserves projects, tasks, subtasks, tags, optional fields and both recurrence bases`() {
        val projectWork = Project(
            id = "proj-work",
            name = "Trabalho & Carreira",
            areaName = "Profissional",
            colorIndex = 2,
            shapeToken = ProjectShapeToken.ARCH,
            viewMode = ProjectViewMode.COLUMNS,
            sortOrder = 0,
            createdAtEpochMs = 1_760_000_000_000L
        )
        val projectHome = Project(
            id = "proj-home",
            name = "Casa",
            areaName = null,
            colorIndex = 4,
            shapeToken = ProjectShapeToken.FLOWER,
            viewMode = ProjectViewMode.LIST,
            sortOrder = 1,
            createdAtEpochMs = 1_760_000_050_000L
        )

        val fixedRecurrenceTask = Task(
            id = "task-fixed",
            title = "Revisar orçamento \"Q4\" \\ relatórios",
            notesMarkdown = "Linha 1\n- **Conferir** recibos\tOK\nLink: https://exemplo.local",
            projectId = projectWork.id,
            sectionName = "Em andamento",
            scheduledDate = LocalDate.of(2026, 12, 22),
            scheduledTime = LocalTime.of(14, 30),
            timeBucket = TimeBucket.AFTERNOON,
            deadlineDate = LocalDate.of(2026, 12, 30),
            durationMinutes = 45,
            priority = Priority.HIGH,
            tags = listOf("finanças", "urgente", "revisão"),
            recurrenceRule = RecurrenceRule(
                frequency = RecurrenceFrequency.WEEKLY,
                interval = 2,
                basis = RecurrenceBasis.FIXED_DATE,
                dayOfWeek = DayOfWeek.FRIDAY,
                dayOfMonth = null
            ),
            reminderEnabled = true,
            reminderUrgent = true,
            isCompleted = false,
            completedAtEpochMs = null,
            createdAtEpochMs = 1_760_001_000_000L,
            sortOrder = 0,
            subtasks = listOf(
                Subtask(id = "sub-1", taskId = "task-fixed", title = "Exportar planilha", isCompleted = true, sortOrder = 0),
                Subtask(id = "sub-2", taskId = "task-fixed", title = "Validar metas com equipe", isCompleted = false, sortOrder = 1)
            )
        )

        val afterCompletionTask = Task(
            id = "task-after",
            title = "Trocar filtro de água da cozinha",
            notesMarkdown = "Contar 30 dias após a troca real",
            projectId = projectHome.id,
            sectionName = null,
            scheduledDate = LocalDate.of(2026, 12, 24),
            scheduledTime = LocalTime.of(9, 15),
            timeBucket = TimeBucket.MORNING,
            deadlineDate = null,
            durationMinutes = 15,
            priority = Priority.MEDIUM,
            tags = listOf("casa", "manutenção"),
            recurrenceRule = RecurrenceRule(
                frequency = RecurrenceFrequency.DAILY,
                interval = 30,
                basis = RecurrenceBasis.AFTER_COMPLETION,
                dayOfWeek = null,
                dayOfMonth = 15
            ),
            reminderEnabled = true,
            reminderUrgent = false,
            isCompleted = true,
            completedAtEpochMs = 1_760_009_000_000L,
            createdAtEpochMs = 1_760_002_000_000L,
            sortOrder = 1,
            subtasks = emptyList()
        )

        val minimalInboxTask = Task(
            id = "task-inbox",
            title = "Ideia solta sem campos opcionais",
            notesMarkdown = "",
            projectId = null,
            sectionName = null,
            scheduledDate = null,
            scheduledTime = null,
            timeBucket = TimeBucket.ANYTIME,
            deadlineDate = null,
            durationMinutes = null,
            priority = Priority.NONE,
            tags = emptyList(),
            recurrenceRule = null,
            reminderEnabled = false,
            reminderUrgent = false,
            isCompleted = false,
            completedAtEpochMs = null,
            createdAtEpochMs = 1_760_003_000_000L,
            sortOrder = 2,
            subtasks = emptyList()
        )

        val original = MorayBackup(
            schemaVersion = BackupSerializer.CURRENT_SCHEMA_VERSION,
            exportedAtEpochMs = 1_766_340_000_000L,
            projects = listOf(projectWork, projectHome),
            tasks = listOf(fixedRecurrenceTask, afterCompletionTask, minimalInboxTask)
        )

        val encoded = BackupSerializer.encode(original)
        assertTrue(encoded.contains("\"schemaVersion\": 1"))
        assertTrue(encoded.contains("\"FIXED_DATE\""))
        assertTrue(encoded.contains("\"AFTER_COMPLETION\""))

        val decoded = BackupSerializer.decode(encoded)
        assertEquals(original, decoded)
        assertEquals(2, decoded.projects.size)
        assertEquals(3, decoded.tasks.size)
        assertEquals(2, decoded.tasks[0].subtasks.size)
        assertEquals(RecurrenceBasis.FIXED_DATE, decoded.tasks[0].recurrenceRule?.basis)
        assertEquals(DayOfWeek.FRIDAY, decoded.tasks[0].recurrenceRule?.dayOfWeek)
        assertEquals(RecurrenceBasis.AFTER_COMPLETION, decoded.tasks[1].recurrenceRule?.basis)
        assertEquals(15, decoded.tasks[1].recurrenceRule?.dayOfMonth)
        assertNull(decoded.tasks[2].scheduledDate)
        assertNull(decoded.tasks[2].deadlineDate)
        assertNull(decoded.tasks[2].recurrenceRule)
    }

    @Test
    fun `round-trip handles empty backup cleanly`() {
        val empty = MorayBackup(
            schemaVersion = 1,
            exportedAtEpochMs = 1_700_000_000_000L,
            projects = emptyList(),
            tasks = emptyList()
        )

        val json = BackupSerializer.encode(empty)
        val decoded = BackupSerializer.decode(json)

        assertEquals(empty, decoded)
    }

    @Test
    fun `decode parses unicode escapes and normalizes subtask parent id`() {
        val rawJson = """
            {
              "schemaVersion": 1,
              "exportedAtEpochMs": 123456,
              "projects": [],
              "tasks": [
                {
                  "id": "t-1",
                  "title": "Revis\u00e3o de caf\u00e9",
                  "subtasks": [
                    {
                      "id": "s-1",
                      "taskId": "outro-id",
                      "title": "Moer gr\u00e3os",
                      "isCompleted": true
                    }
                  ]
                }
              ]
            }
        """.trimIndent()

        val decoded = BackupSerializer.decode(rawJson)
        assertEquals(1, decoded.tasks.size)
        assertEquals("Revisão de café", decoded.tasks[0].title)
        assertEquals("t-1", decoded.tasks[0].subtasks[0].taskId)
        assertEquals("Moer grãos", decoded.tasks[0].subtasks[0].title)
        assertTrue(decoded.tasks[0].subtasks[0].isCompleted)
    }

    @Test(expected = BackupFormatException::class)
    fun `decode rejects unsupported future schema version`() {
        val futureJson = """
            {
              "schemaVersion": 99,
              "projects": [],
              "tasks": []
            }
        """.trimIndent()

        BackupSerializer.decode(futureJson)
    }

    @Test(expected = BackupFormatException::class)
    fun `decode rejects malformed json`() {
        BackupSerializer.decode("{ \"schemaVersion\": 1, \"projects\": [ }")
    }

    @Test(expected = BackupFormatException::class)
    fun `decode rejects empty input`() {
        BackupSerializer.decode("   ")
    }
}
