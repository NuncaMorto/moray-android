package com.moray.todo.domain.insights

import androidx.compose.runtime.Immutable
import com.moray.todo.domain.model.Task
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.Month
import java.time.ZoneId
import java.util.Locale

@Immutable
data class DailyCompletionPoint(
    val date: LocalDate,
    val shortDayLabelPt: String,
    val count: Int,
    val isToday: Boolean
)

@Immutable
data class WeeklyCompletionSummary(
    val days: List<DailyCompletionPoint>,
    val totalCompleted: Int,
    val bestDay: DailyCompletionPoint?,
    val maxDailyCount: Int
)

@Immutable
data class CompletedDayGroup(
    val date: LocalDate?,
    val labelPt: String,
    val tasks: List<Task>
)

/**
 * Motor determinístico 100% JVM (sem dependências android.*) para:
 * - Resumo acolhedor dos últimos 7 dias (sem streaks punitivos)
 * - Agrupamento cronológico do Histórico de Concluídas (com fallback seguro sem completedAtEpochMs)
 * - Identificação de concluídas antigas (> N dias) para limpeza segura
 */
object CompletionInsightsEngine {

    const val WEEKLY_WINDOW_DAYS = 7
    const val DEFAULT_CLEANUP_DAYS = 30L

    /**
     * Resolve a data de conclusão de uma tarefa de forma segura:
     * 1) `completedAtEpochMs` (quando registrado na conclusão)
     * 2) Fallback para `scheduledDate` ou `deadlineDate` (para registros legados sem timestamp)
     * 3) `null` se não houver nenhuma data de referência
     */
    fun resolveCompletionDate(
        task: Task,
        zoneId: ZoneId = ZoneId.systemDefault()
    ): LocalDate? {
        val epochMs = task.completedAtEpochMs
        if (epochMs != null && epochMs > 0L) {
            return Instant.ofEpochMilli(epochMs).atZone(zoneId).toLocalDate()
        }
        return task.scheduledDate ?: task.deadlineDate
    }

    fun buildWeeklySummary(
        tasks: List<Task>,
        today: LocalDate,
        zoneId: ZoneId = ZoneId.systemDefault()
    ): WeeklyCompletionSummary {
        val windowStart = today.minusDays((WEEKLY_WINDOW_DAYS - 1).toLong())
        val countsByDate = mutableMapOf<LocalDate, Int>()

        tasks.forEach { task ->
            if (!task.isCompleted) return@forEach
            val date = resolveCompletionDate(task, zoneId) ?: return@forEach
            if (!date.isBefore(windowStart) && !date.isAfter(today)) {
                countsByDate[date] = (countsByDate[date] ?: 0) + 1
            }
        }

        val days = (0 until WEEKLY_WINDOW_DAYS).map { offset ->
            val date = windowStart.plusDays(offset.toLong())
            DailyCompletionPoint(
                date = date,
                shortDayLabelPt = shortDayOfWeekPt(date.dayOfWeek),
                count = countsByDate[date] ?: 0,
                isToday = date == today
            )
        }

        val totalCompleted = days.sumOf { it.count }
        val maxDailyCount = days.maxOfOrNull { it.count } ?: 0
        // Em caso de empate no melhor dia, prioriza o dia mais recente da janela
        val bestDay = if (maxDailyCount > 0) {
            days.lastOrNull { it.count == maxDailyCount }
        } else {
            null
        }

        return WeeklyCompletionSummary(
            days = days,
            totalCompleted = totalCompleted,
            bestDay = bestDay,
            maxDailyCount = maxDailyCount
        )
    }

    fun groupCompletedHistory(
        tasks: List<Task>,
        today: LocalDate,
        zoneId: ZoneId = ZoneId.systemDefault()
    ): List<CompletedDayGroup> {
        val completed = tasks.filter { it.isCompleted }
        if (completed.isEmpty()) return emptyList()

        val grouped = completed.groupBy { task -> resolveCompletionDate(task, zoneId) }

        val datedGroups = grouped.entries
            .filter { it.key != null }
            .sortedByDescending { it.key!! }
            .map { (date, groupTasks) ->
                CompletedDayGroup(
                    date = date,
                    labelPt = formatGroupDateLabelPt(date, today),
                    tasks = sortCompletedTasksDesc(groupTasks)
                )
            }

        val undatedTasks = grouped[null].orEmpty()
        val undatedGroup = if (undatedTasks.isNotEmpty()) {
            listOf(
                CompletedDayGroup(
                    date = null,
                    labelPt = formatGroupDateLabelPt(null, today),
                    tasks = sortCompletedTasksDesc(undatedTasks)
                )
            )
        } else {
            emptyList()
        }

        return datedGroups + undatedGroup
    }

    /**
     * Retorna tarefas concluídas cuja data de conclusão (ou fallback de criação quando sem data)
     * seja estritamente anterior a `today.minusDays(olderThanDays)`.
     */
    fun findCompletedOlderThanDays(
        tasks: List<Task>,
        today: LocalDate,
        olderThanDays: Long = DEFAULT_CLEANUP_DAYS,
        zoneId: ZoneId = ZoneId.systemDefault()
    ): List<Task> {
        val cutoff = today.minusDays(olderThanDays.coerceAtLeast(1L))
        return tasks.filter { task ->
            if (!task.isCompleted) return@filter false
            val referenceDate = resolveCompletionDate(task, zoneId)
                ?: task.createdAtEpochMs.takeIf { it > 0L }?.let {
                    Instant.ofEpochMilli(it).atZone(zoneId).toLocalDate()
                }
            referenceDate != null && referenceDate.isBefore(cutoff)
        }
    }

    fun formatGroupDateLabelPt(date: LocalDate?, today: LocalDate): String = when (date) {
        null -> "Concluídas anteriormente"
        today -> "Hoje"
        today.minusDays(1) -> "Ontem"
        else -> {
            val monthShort = shortMonthPt(date.month)
            if (date.year == today.year) {
                "${date.dayOfMonth} $monthShort"
            } else {
                "${date.dayOfMonth} $monthShort ${date.year}"
            }
        }
    }

    fun warmSummarySubtitlePt(summary: WeeklyCompletionSummary): String = when {
        summary.totalCompleted == 0 ->
            "Tudo tranquilo por aqui. Conclua tarefas no seu ritmo."
        summary.bestDay != null -> {
            val dayName = if (summary.bestDay.isToday) {
                "Hoje"
            } else {
                summary.bestDay.shortDayLabelPt.replaceFirstChar { it.uppercase() }
            }
            val qty = if (summary.bestDay.count == 1) "1 entrega" else "${summary.bestDay.count} entregas"
            "Dia mais produtivo: $dayName ($qty) · sem pressa, no seu ritmo"
        }
        else -> "Cada passo concluído conta — no seu próprio ritmo."
    }

    fun shortDayOfWeekPt(dayOfWeek: DayOfWeek): String = when (dayOfWeek) {
        DayOfWeek.MONDAY -> "seg"
        DayOfWeek.TUESDAY -> "ter"
        DayOfWeek.WEDNESDAY -> "qua"
        DayOfWeek.THURSDAY -> "qui"
        DayOfWeek.FRIDAY -> "sex"
        DayOfWeek.SATURDAY -> "sáb"
        DayOfWeek.SUNDAY -> "dom"
    }

    private fun shortMonthPt(month: Month): String = when (month) {
        Month.JANUARY -> "jan"
        Month.FEBRUARY -> "fev"
        Month.MARCH -> "mar"
        Month.APRIL -> "abr"
        Month.MAY -> "mai"
        Month.JUNE -> "jun"
        Month.JULY -> "jul"
        Month.AUGUST -> "ago"
        Month.SEPTEMBER -> "set"
        Month.OCTOBER -> "out"
        Month.NOVEMBER -> "nov"
        Month.DECEMBER -> "dez"
    }

    private fun sortCompletedTasksDesc(tasks: List<Task>): List<Task> =
        tasks.sortedWith(
            compareByDescending<Task> { it.completedAtEpochMs ?: it.createdAtEpochMs }
                .thenBy { it.title.lowercase(Locale.ROOT) }
        )
}
