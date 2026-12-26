package com.moray.todo.domain.insights

import com.moray.todo.domain.model.Task
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneOffset

class CompletionInsightsEngineTest {

    private val utc = ZoneOffset.UTC
    private val today = LocalDate.of(2026, 12, 22)

    private fun epochOn(date: LocalDate, hour: Int = 12): Long =
        date.atTime(hour, 0).toInstant(utc).toEpochMilli()

    @Test
    fun `builds 7-day rolling weekly summary and selects best day with most-recent tie-breaker`() {
        val tasks = listOf(
            // Today (2 completed)
            Task(id = "d0-a", title = "A", isCompleted = true, completedAtEpochMs = epochOn(today, 9)),
            Task(id = "d0-b", title = "B", isCompleted = true, completedAtEpochMs = epochOn(today, 15)),
            // Active task today must NOT be counted
            Task(id = "d0-active", title = "Active", isCompleted = false, scheduledDate = today),
            // 2 days ago (2 completed -> tied with today; today should win tie-breaker)
            Task(id = "d2-a", title = "C", isCompleted = true, completedAtEpochMs = epochOn(today.minusDays(2), 10)),
            Task(id = "d2-b", title = "D", isCompleted = true, completedAtEpochMs = epochOn(today.minusDays(2), 18)),
            // 6 days ago (earliest day inside 7-day window -> counted)
            Task(id = "d6-a", title = "E", isCompleted = true, completedAtEpochMs = epochOn(today.minusDays(6), 11)),
            // 7 days ago (outside 7-day window -> excluded)
            Task(id = "d7-old", title = "F", isCompleted = true, completedAtEpochMs = epochOn(today.minusDays(7), 11)),
            // Completed without completedAtEpochMs, falls back safely to scheduledDate inside window
            Task(id = "d1-fallback", title = "G", isCompleted = true, completedAtEpochMs = null, scheduledDate = today.minusDays(1))
        )

        val summary = CompletionInsightsEngine.buildWeeklySummary(tasks, today, utc)

        assertEquals(7, summary.days.size)
        assertEquals(today.minusDays(6), summary.days.first().date)
        assertEquals(today, summary.days.last().date)
        assertTrue(summary.days.last().isToday)
        assertEquals(6, summary.totalCompleted)
        assertEquals(2, summary.maxDailyCount)
        assertEquals(today, summary.bestDay?.date)

        val byDate = summary.days.associate { it.date to it.count }
        assertEquals(2, byDate[today])
        assertEquals(1, byDate[today.minusDays(1)])
        assertEquals(2, byDate[today.minusDays(2)])
        assertEquals(0, byDate[today.minusDays(3)])
        assertEquals(1, byDate[today.minusDays(6)])
    }

    @Test
    fun `empty weekly summary has zero totals and null bestDay with encouraging subtitle`() {
        val summary = CompletionInsightsEngine.buildWeeklySummary(emptyList(), today, utc)
        assertEquals(7, summary.days.size)
        assertEquals(0, summary.totalCompleted)
        assertEquals(0, summary.maxDailyCount)
        assertNull(summary.bestDay)
        assertTrue(CompletionInsightsEngine.warmSummarySubtitlePt(summary).isNotBlank())
    }

    @Test
    fun `groups completed history chronologically with safe fallback for tasks without completedAtEpochMs`() {
        val tasks = listOf(
            Task(id = "active", title = "Não concluída", isCompleted = false, scheduledDate = today),
            Task(id = "t-today-1", title = "Primeira", isCompleted = true, completedAtEpochMs = epochOn(today, 8)),
            Task(id = "t-today-2", title = "Segunda", isCompleted = true, completedAtEpochMs = epochOn(today, 16)),
            Task(id = "t-yesterday", title = "Ontem fallback", isCompleted = true, completedAtEpochMs = null, scheduledDate = today.minusDays(1)),
            Task(id = "t-older-deadline", title = "Prazo fallback", isCompleted = true, completedAtEpochMs = null, deadlineDate = today.minusDays(5)),
            Task(id = "t-no-date", title = "Sem timestamp", isCompleted = true, completedAtEpochMs = null, scheduledDate = null, deadlineDate = null)
        )

        val groups = CompletionInsightsEngine.groupCompletedHistory(tasks, today, utc)

        assertEquals(4, groups.size)
        assertEquals("Hoje", groups[0].labelPt)
        assertEquals(listOf("t-today-2", "t-today-1"), groups[0].tasks.map { it.id })

        assertEquals("Ontem", groups[1].labelPt)
        assertEquals(listOf("t-yesterday"), groups[1].tasks.map { it.id })

        assertEquals("17 dez", groups[2].labelPt)
        assertEquals(listOf("t-older-deadline"), groups[2].tasks.map { it.id })

        assertNull(groups[3].date)
        assertEquals("Concluídas anteriormente", groups[3].labelPt)
        assertEquals(listOf("t-no-date"), groups[3].tasks.map { it.id })
    }

    @Test
    fun `identifies completed tasks strictly older than 30 days while keeping active and recent tasks`() {
        val tasks = listOf(
            // Exactly 30 days ago -> kept (not strictly > 30 days)
            Task(id = "exact-30", title = "30 dias", isCompleted = true, completedAtEpochMs = epochOn(today.minusDays(30))),
            // 31 days ago -> flagged for cleanup
            Task(id = "old-31", title = "31 dias", isCompleted = true, completedAtEpochMs = epochOn(today.minusDays(31))),
            // Active task 45 days ago -> never cleaned
            Task(id = "active-old", title = "Ativa antiga", isCompleted = false, scheduledDate = today.minusDays(45)),
            // Legacy completed task without completedAtEpochMs, scheduled 40 days ago -> flagged
            Task(id = "legacy-old-sched", title = "Legada agendada", isCompleted = true, completedAtEpochMs = null, scheduledDate = today.minusDays(40)),
            // Legacy completed task without any dates, created 60 days ago -> flagged
            Task(id = "legacy-old-created", title = "Legada antiga", isCompleted = true, completedAtEpochMs = null, createdAtEpochMs = epochOn(today.minusDays(60))),
            // Legacy completed task without any dates, created 5 days ago -> kept
            Task(id = "legacy-recent-created", title = "Legada recente", isCompleted = true, completedAtEpochMs = null, createdAtEpochMs = epochOn(today.minusDays(5)))
        )

        val candidates = CompletionInsightsEngine.findCompletedOlderThanDays(
            tasks = tasks,
            today = today,
            olderThanDays = 30L,
            zoneId = utc
        )

        assertEquals(
            setOf("old-31", "legacy-old-sched", "legacy-old-created"),
            candidates.map { it.id }.toSet()
        )
    }
}
