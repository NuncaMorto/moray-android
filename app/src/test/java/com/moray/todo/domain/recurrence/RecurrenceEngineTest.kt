package com.moray.todo.domain.recurrence

import com.moray.todo.domain.model.RecurrenceBasis
import com.moray.todo.domain.model.RecurrenceFrequency
import com.moray.todo.domain.model.RecurrenceRule
import com.moray.todo.domain.model.Task
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate

class RecurrenceEngineTest {

    @Test
    fun `returns null when task has no recurrence rule`() {
        val task = Task(title = "Sem recorrência", scheduledDate = LocalDate.of(2026, 4, 20))
        assertNull(RecurrenceEngine.computeNextOccurrence(task, LocalDate.of(2026, 4, 20)))
    }

    @Test
    fun `fixed date daily skips missed days cleanly to tomorrow`() {
        val task = Task(
            title = "Tomar vitamina",
            scheduledDate = LocalDate.of(2026, 4, 15),
            recurrenceRule = RecurrenceRule(
                frequency = RecurrenceFrequency.DAILY,
                interval = 1,
                basis = RecurrenceBasis.FIXED_DATE
            )
        )
        val next = RecurrenceEngine.computeNextOccurrence(task, completionDate = LocalDate.of(2026, 4, 20))
        assertEquals(LocalDate.of(2026, 4, 21), next?.nextScheduledDate)
    }

    @Test
    fun `after completion shifts relative to real completion date`() {
        val task = Task(
            title = "Trocar filtro",
            scheduledDate = LocalDate.of(2026, 4, 1),
            recurrenceRule = RecurrenceRule(
                frequency = RecurrenceFrequency.DAILY,
                interval = 30,
                basis = RecurrenceBasis.AFTER_COMPLETION
            )
        )
        // Usuário só completou 10 dias depois do previsto
        val next = RecurrenceEngine.computeNextOccurrence(task, completionDate = LocalDate.of(2026, 4, 11))
        assertEquals(LocalDate.of(2026, 5, 11), next?.nextScheduledDate)
    }

    @Test
    fun `monthly fixed date clamps end of month safely`() {
        val task = Task(
            title = "Fechamento mensal",
            scheduledDate = LocalDate.of(2026, 1, 31),
            recurrenceRule = RecurrenceRule(
                frequency = RecurrenceFrequency.MONTHLY,
                interval = 1,
                basis = RecurrenceBasis.FIXED_DATE,
                dayOfMonth = 31
            )
        )
        val next = RecurrenceEngine.computeNextOccurrence(task, completionDate = LocalDate.of(2026, 1, 31))
        assertEquals(LocalDate.of(2026, 2, 28), next?.nextScheduledDate)
    }

    @Test
    fun `weekly recurrence preserves deadline gap proportionally`() {
        val task = Task(
            title = "Revisar relatório semanal",
            scheduledDate = LocalDate.of(2026, 4, 20), // segunda
            deadlineDate = LocalDate.of(2026, 4, 23),  // +3 dias (quinta)
            recurrenceRule = RecurrenceRule(
                frequency = RecurrenceFrequency.WEEKLY,
                interval = 1,
                basis = RecurrenceBasis.FIXED_DATE,
                dayOfWeek = DayOfWeek.MONDAY
            )
        )
        val next = RecurrenceEngine.computeNextOccurrence(task, completionDate = LocalDate.of(2026, 4, 20))
        assertEquals(LocalDate.of(2026, 4, 27), next?.nextScheduledDate)
        assertEquals(LocalDate.of(2026, 4, 30), next?.nextDeadlineDate)
    }
}
