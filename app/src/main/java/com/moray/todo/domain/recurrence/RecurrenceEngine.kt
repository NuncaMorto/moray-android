package com.moray.todo.domain.recurrence

import com.moray.todo.domain.model.RecurrenceBasis
import com.moray.todo.domain.model.RecurrenceFrequency
import com.moray.todo.domain.model.RecurrenceRule
import com.moray.todo.domain.model.Task
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import java.time.temporal.TemporalAdjusters

data class NextOccurrence(
    val nextScheduledDate: LocalDate,
    val nextDeadlineDate: LocalDate?
)

/**
 * Motor de recorrência dupla (Data Fixa vs. Após Concluir).
 * 100% JVM puro usando java.time.
 */
object RecurrenceEngine {

    fun computeNextOccurrence(
        task: Task,
        completionDate: LocalDate = LocalDate.now()
    ): NextOccurrence? {
        val rule = task.recurrenceRule ?: return null
        val step = rule.interval.coerceAtLeast(1).toLong()

        val nextScheduled = when (rule.basis) {
            RecurrenceBasis.AFTER_COMPLETION -> advanceOnce(completionDate, rule, step)
            RecurrenceBasis.FIXED_DATE -> {
                val anchor = task.scheduledDate ?: completionDate
                var candidate = advanceOnce(anchor, rule, step)
                // Se a tarefa ficou atrasada vários ciclos, avança de forma limpa para o próximo ciclo futuro
                var guard = 0
                while (!candidate.isAfter(completionDate) && guard < 400) {
                    candidate = advanceOnce(candidate, rule, step)
                    guard++
                }
                candidate
            }
        }

        // Mantém a mesma folga relativa entre Quando (scheduledDate) e Prazo (deadlineDate)
        val nextDeadline = if (task.deadlineDate != null && task.scheduledDate != null) {
            val gapDays = ChronoUnit.DAYS.between(task.scheduledDate, task.deadlineDate)
            nextScheduled.plusDays(gapDays)
        } else if (task.deadlineDate != null) {
            advanceOnce(task.deadlineDate, rule, step)
        } else {
            null
        }

        return NextOccurrence(
            nextScheduledDate = nextScheduled,
            nextDeadlineDate = nextDeadline
        )
    }

    private fun advanceOnce(base: LocalDate, rule: RecurrenceRule, step: Long): LocalDate {
        return when (rule.frequency) {
            RecurrenceFrequency.DAILY -> base.plusDays(step)
            RecurrenceFrequency.WEEKLY -> {
                if (rule.dayOfWeek != null && step == 1L) {
                    base.with(TemporalAdjusters.next(rule.dayOfWeek))
                } else {
                    base.plusWeeks(step)
                }
            }
            RecurrenceFrequency.MONTHLY -> {
                val targetMonth = base.plusMonths(step)
                val desiredDay = rule.dayOfMonth ?: base.dayOfMonth
                targetMonth.withDayOfMonth(desiredDay.coerceAtMost(targetMonth.lengthOfMonth()))
            }
            RecurrenceFrequency.YEARLY -> base.plusYears(step)
        }
    }
}
