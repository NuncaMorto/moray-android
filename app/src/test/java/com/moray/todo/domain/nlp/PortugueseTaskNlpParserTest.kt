package com.moray.todo.domain.nlp

import com.moray.todo.domain.model.Priority
import com.moray.todo.domain.model.RecurrenceBasis
import com.moray.todo.domain.model.RecurrenceFrequency
import com.moray.todo.domain.model.TimeBucket
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime

class PortugueseTaskNlpParserTest {

    // Segunda-feira, 20 de abril de 2026
    private val baseMonday = LocalDate.of(2026, 4, 20)

    @Test
    fun `parses rich sentence with date time project tags priority and duration`() {
        val input = "Pagar internet amanhã às 14h30 #Casa @financeiro @urgente !alta ~20m"
        val parsed = PortugueseTaskNlpParser.parse(input, today = baseMonday)

        assertEquals("Pagar internet", parsed.cleanTitle)
        assertEquals(LocalDate.of(2026, 4, 21), parsed.scheduledDate)
        assertEquals(LocalTime.of(14, 30), parsed.scheduledTime)
        assertEquals(TimeBucket.AFTERNOON, parsed.timeBucket)
        assertEquals("Casa", parsed.projectName)
        assertEquals(listOf("financeiro", "urgente"), parsed.tags)
        assertEquals(Priority.HIGH, parsed.priority)
        assertEquals(20, parsed.durationMinutes)
        assertTrue(parsed.reminderEnabled)
    }

    @Test
    fun `parses separate scheduled date and deadline`() {
        val input = "Estudar para prova hoje prazo 25/04 p2 ~1h30"
        val parsed = PortugueseTaskNlpParser.parse(input, today = baseMonday)

        assertEquals("Estudar para prova", parsed.cleanTitle)
        assertEquals(baseMonday, parsed.scheduledDate)
        assertEquals(LocalDate.of(2026, 4, 25), parsed.deadlineDate)
        assertEquals(Priority.MEDIUM, parsed.priority)
        assertEquals(90, parsed.durationMinutes)
    }

    @Test
    fun `parses recurrence after completion`() {
        val input = "Trocar filtro de água a cada 30 dias após concluir #Casa"
        val parsed = PortugueseTaskNlpParser.parse(input, today = baseMonday)

        assertEquals("Trocar filtro de água", parsed.cleanTitle)
        assertEquals("Casa", parsed.projectName)
        assertEquals(baseMonday, parsed.scheduledDate)
        assertEquals(RecurrenceFrequency.DAILY, parsed.recurrenceRule?.frequency)
        assertEquals(30, parsed.recurrenceRule?.interval)
        assertEquals(RecurrenceBasis.AFTER_COMPLETION, parsed.recurrenceRule?.basis)
    }

    @Test
    fun `parses weekly weekday recurrence`() {
        val input = "Enviar relatório toda sexta às 9h #Trabalho"
        val parsed = PortugueseTaskNlpParser.parse(input, today = baseMonday)

        assertEquals("Enviar relatório", parsed.cleanTitle)
        assertEquals(LocalDate.of(2026, 4, 24), parsed.scheduledDate)
        assertEquals(LocalTime.of(9, 0), parsed.scheduledTime)
        assertEquals(TimeBucket.MORNING, parsed.timeBucket)
        assertEquals(RecurrenceFrequency.WEEKLY, parsed.recurrenceRule?.frequency)
        assertEquals(DayOfWeek.FRIDAY, parsed.recurrenceRule?.dayOfWeek)
        assertEquals(RecurrenceBasis.FIXED_DATE, parsed.recurrenceRule?.basis)
    }

    @Test
    fun `parses relative days and evening bucket`() {
        val input = "Ligar para dentista em 3 dias de manhã"
        val parsed = PortugueseTaskNlpParser.parse(input, today = baseMonday)

        assertEquals("Ligar para dentista", parsed.cleanTitle)
        assertEquals(LocalDate.of(2026, 4, 23), parsed.scheduledDate)
        assertEquals(TimeBucket.MORNING, parsed.timeBucket)
        assertNull(parsed.scheduledTime)
        assertFalse(parsed.reminderEnabled)
    }

    @Test
    fun `parses esta noite inferring today`() {
        val input = "Ler capítulo 4 esta noite"
        val parsed = PortugueseTaskNlpParser.parse(input, today = baseMonday)

        assertEquals("Ler capítulo 4", parsed.cleanTitle)
        assertEquals(baseMonday, parsed.scheduledDate)
        assertEquals(TimeBucket.EVENING, parsed.timeBucket)
    }

    @Test
    fun `parses day of month rolling to next month if already passed`() {
        val input = "Pagar aluguel dia 10"
        val parsed = PortugueseTaskNlpParser.parse(input, today = baseMonday)

        assertEquals("Pagar aluguel", parsed.cleanTitle)
        assertEquals(LocalDate.of(2026, 5, 10), parsed.scheduledDate)
    }

    @Test
    fun `falls back safely when input contains only metadata tokens`() {
        val parsed = PortugueseTaskNlpParser.parse("hoje 14h", today = baseMonday)
        assertEquals("hoje 14h", parsed.cleanTitle)
        assertEquals(baseMonday, parsed.scheduledDate)
        assertEquals(LocalTime.of(14, 0), parsed.scheduledTime)
    }
}
