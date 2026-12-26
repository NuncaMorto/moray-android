package com.moray.todo.domain.nlp

import androidx.compose.runtime.Immutable
import com.moray.todo.domain.model.Priority
import com.moray.todo.domain.model.RecurrenceBasis
import com.moray.todo.domain.model.RecurrenceFrequency
import com.moray.todo.domain.model.RecurrenceRule
import com.moray.todo.domain.model.TimeBucket
import java.text.Normalizer
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.temporal.TemporalAdjusters

@Immutable
data class ParsedTaskInput(
    val cleanTitle: String,
    val scheduledDate: LocalDate? = null,
    val scheduledTime: LocalTime? = null,
    val timeBucket: TimeBucket = TimeBucket.ANYTIME,
    val deadlineDate: LocalDate? = null,
    val durationMinutes: Int? = null,
    val priority: Priority = Priority.NONE,
    val projectName: String? = null,
    val tags: List<String> = emptyList(),
    val recurrenceRule: RecurrenceRule? = null,
    val reminderEnabled: Boolean = false
)

/**
 * Parser determinístico 100% offline para captura rápida em Português (BR).
 * Exemplos suportados:
 * - "Pagar internet amanhã às 14h30 todo mês #Casa @financeiro !alta ~15m"
 * - "Trocar filtro de água a cada 30 dias após concluir #Casa"
 * - "Entregar relatório sexta prazo 25/04 !1 ~1h30"
 */
object PortugueseTaskNlpParser {

    private data class SpanRemoval(val range: IntRange)

    private const val WB_START = """(?<![\p{L}\p{N}_])"""
    private const val WB_END = """(?![\p{L}\p{N}_])"""

    private val diacriticsRegex = Regex("\\p{InCombiningDiacriticalMarks}+")

    private val projectRegex = Regex("""(?<!\S)#([\p{L}\p{N}_-]+)""")
    private val tagRegex = Regex("""(?<!\S)@([\p{L}\p{N}_-]+)""")
    private val priorityRegex = Regex(
        """(?<!\S)(!1|!2|!3|!alta|!urgente|!m[eé]dia|!baixa|p1|p2|p3)(?!\S)""",
        RegexOption.IGNORE_CASE
    )
    private val durationRegex = Regex(
        """(?<!\S)~(?:(\d+)\s*h(?:\s*(\d+)(?:\s*m(?:in)?)?)?|(\d+)\s*m(?:in)?)(?!\S)""",
        RegexOption.IGNORE_CASE
    )
    private val timeRegex = Regex(
        """(?:$WB_START[aà]s\s+)?$WB_START([01]?\d|2[0-3])(?:h(?:([0-5]\d))?|:([0-5]\d))$WB_END""",
        RegexOption.IGNORE_CASE
    )

    // Recurrence patterns
    private val everyNDaysAfterCompletionRegex = Regex(
        """${WB_START}a\s+cada\s+(\d+)\s+(dias?|semanas?|m[eê]s(?:es)?)\s+ap[oó]s\s+concluir$WB_END""",
        RegexOption.IGNORE_CASE
    )
    private val everyNRegex = Regex(
        """${WB_START}a\s+cada\s+(\d+)\s+(dias?|semanas?|m[eê]s(?:es)?)$WB_END""",
        RegexOption.IGNORE_CASE
    )
    private val everyWeekdayRegex = Regex(
        """${WB_START}tod[ao]\s+(segunda|ter[cç]a|quarta|quinta|sexta|s[aá]bado|domingo)(?:-feira)?$WB_END""",
        RegexOption.IGNORE_CASE
    )
    private val everyFixedRegex = Regex(
        """$WB_START(todos?\s+os?\s+dias?|todo\s+dia|diariamente|toda\s+semana|semanalmente|todo\s+m[eê]s|mensalmente|todo\s+ano|anualmente)$WB_END""",
        RegexOption.IGNORE_CASE
    )

    // Deadline patterns ("prazo ...")
    private val deadlineRegex = Regex(
        """${WB_START}prazo\s+(?:para\s+|dia\s+)?(hoje|amanh[aã]|depois\s+de\s+amanh[aã]|(\d{1,2})/(\d{1,2})(?:/(\d{2,4}))?|(\d{1,2})|(segunda|ter[cç]a|quarta|quinta|sexta|s[aá]bado|domingo)(?:-feira)?)$WB_END""",
        RegexOption.IGNORE_CASE
    )

    // Scheduled date patterns
    private val relativeDaysRegex = Regex(
        """$WB_START(?:em|daqui\s+a)\s+(\d+)\s+(dias?|semanas?|m[eê]s(?:es)?)$WB_END""",
        RegexOption.IGNORE_CASE
    )
    private val explicitDateSlashRegex = Regex(
        """$WB_START(?:dia\s+)?(\d{1,2})/(\d{1,2})(?:/(\d{2,4}))?$WB_END""",
        RegexOption.IGNORE_CASE
    )
    private val explicitDayOfMonthRegex = Regex(
        """${WB_START}dia\s+(\d{1,2})$WB_END""",
        RegexOption.IGNORE_CASE
    )
    private val namedDateRegex = Regex(
        """$WB_START(depois\s+de\s+amanh[aã]|amanh[aã]|hoje)$WB_END""",
        RegexOption.IGNORE_CASE
    )
    private val weekdayDateRegex = Regex(
        """$WB_START(?:(pr[oó]xim[ao]|nessa|esta|na)\s+)?(segunda|ter[cç]a|quarta|quinta|sexta|s[aá]bado|domingo)(?:-feira)?$WB_END""",
        RegexOption.IGNORE_CASE
    )

    // Time bucket patterns
    private val bucketRegex = Regex(
        """$WB_START(esta\s+noite|hoje\s+[aà]\s+noite|[aà]\s+noite|de\s+noite|pela\s+manh[aã]|de\s+manh[aã]|[aà]\s+tarde|de\s+tarde)$WB_END""",
        RegexOption.IGNORE_CASE
    )

    fun parse(rawInput: String, today: LocalDate = LocalDate.now()): ParsedTaskInput {
        val trimmed = rawInput.trim()
        if (trimmed.isEmpty()) return ParsedTaskInput(cleanTitle = "")

        val removals = mutableListOf<SpanRemoval>()
        var projectName: String? = null
        val tags = linkedSetOf<String>()
        var priority = Priority.NONE
        var durationMinutes: Int? = null
        var scheduledDate: LocalDate? = null
        var scheduledTime: LocalTime? = null
        var timeBucket = TimeBucket.ANYTIME
        var deadlineDate: LocalDate? = null
        var recurrenceRule: RecurrenceRule? = null

        fun isRangeUsed(range: IntRange): Boolean =
            removals.any { it.range.first <= range.last && range.first <= it.range.last }

        // 1. Project (#projeto)
        projectRegex.find(trimmed)?.let { match ->
            projectName = match.groupValues[1]
            removals += SpanRemoval(match.range)
        }

        // 2. Tags (@tag)
        tagRegex.findAll(trimmed).forEach { match ->
            if (!isRangeUsed(match.range)) {
                tags += match.groupValues[1].lowercase()
                removals += SpanRemoval(match.range)
            }
        }

        // 3. Priority (!alta, p1, etc.)
        priorityRegex.find(trimmed)?.let { match ->
            if (!isRangeUsed(match.range)) {
                val token = stripAccents(match.groupValues[1].lowercase())
                priority = when (token) {
                    "!1", "p1", "!alta", "!urgente" -> Priority.HIGH
                    "!2", "p2", "!media" -> Priority.MEDIUM
                    "!3", "p3", "!baixa" -> Priority.LOW
                    else -> Priority.NONE
                }
                removals += SpanRemoval(match.range)
            }
        }

        // 4. Duration (~30m, ~1h30)
        durationRegex.find(trimmed)?.let { match ->
            if (!isRangeUsed(match.range)) {
                val hours = match.groupValues[1].toIntOrNull()
                val minsAfterHours = match.groupValues[2].toIntOrNull() ?: 0
                val onlyMins = match.groupValues[3].toIntOrNull()
                val total = when {
                    hours != null -> hours * 60 + minsAfterHours
                    onlyMins != null -> onlyMins
                    else -> null
                }
                if (total != null && total in 1..720) {
                    durationMinutes = total
                    removals += SpanRemoval(match.range)
                }
            }
        }

        // 5. Recurrence (check most specific first!)
        everyNDaysAfterCompletionRegex.find(trimmed)?.let { match ->
            if (!isRangeUsed(match.range)) {
                val interval = (match.groupValues[1].toIntOrNull() ?: 1).coerceAtLeast(1)
                val freq = parseFrequencyUnit(match.groupValues[2])
                recurrenceRule = RecurrenceRule(
                    frequency = freq,
                    interval = interval,
                    basis = RecurrenceBasis.AFTER_COMPLETION
                )
                removals += SpanRemoval(match.range)
            }
        }

        if (recurrenceRule == null) {
            everyNRegex.find(trimmed)?.let { match ->
                if (!isRangeUsed(match.range)) {
                    val interval = (match.groupValues[1].toIntOrNull() ?: 1).coerceAtLeast(1)
                    val freq = parseFrequencyUnit(match.groupValues[2])
                    recurrenceRule = RecurrenceRule(
                        frequency = freq,
                        interval = interval,
                        basis = RecurrenceBasis.FIXED_DATE
                    )
                    removals += SpanRemoval(match.range)
                }
            }
        }

        if (recurrenceRule == null) {
            everyWeekdayRegex.find(trimmed)?.let { match ->
                if (!isRangeUsed(match.range)) {
                    val dow = parseDayOfWeek(match.groupValues[1])
                    if (dow != null) {
                        recurrenceRule = RecurrenceRule(
                            frequency = RecurrenceFrequency.WEEKLY,
                            interval = 1,
                            basis = RecurrenceBasis.FIXED_DATE,
                            dayOfWeek = dow
                        )
                        if (scheduledDate == null) {
                            scheduledDate = nextOrSameWeekday(today, dow)
                        }
                        removals += SpanRemoval(match.range)
                    }
                }
            }
        }

        if (recurrenceRule == null) {
            everyFixedRegex.find(trimmed)?.let { match ->
                if (!isRangeUsed(match.range)) {
                    val norm = stripAccents(match.groupValues[1].lowercase())
                    val freq = when {
                        norm.contains("dia") -> RecurrenceFrequency.DAILY
                        norm.contains("seman") -> RecurrenceFrequency.WEEKLY
                        norm.contains("mes") || norm.contains("mensal") -> RecurrenceFrequency.MONTHLY
                        else -> RecurrenceFrequency.YEARLY
                    }
                    recurrenceRule = RecurrenceRule(
                        frequency = freq,
                        interval = 1,
                        basis = RecurrenceBasis.FIXED_DATE
                    )
                    removals += SpanRemoval(match.range)
                }
            }
        }

        // 6. Deadline ("prazo ...")
        deadlineRegex.find(trimmed)?.let { match ->
            if (!isRangeUsed(match.range)) {
                val parsed = parseDeadlineValue(match, today)
                if (parsed != null) {
                    deadlineDate = parsed
                    removals += SpanRemoval(match.range)
                }
            }
        }

        // 7. Scheduled Date
        if (scheduledDate == null) {
            relativeDaysRegex.find(trimmed)?.let { match ->
                if (!isRangeUsed(match.range)) {
                    val amount = (match.groupValues[1].toLongOrNull() ?: 0L).coerceAtLeast(1L)
                    val unit = stripAccents(match.groupValues[2].lowercase())
                    scheduledDate = when {
                        unit.startsWith("dia") -> today.plusDays(amount)
                        unit.startsWith("semana") -> today.plusWeeks(amount)
                        else -> today.plusMonths(amount)
                    }
                    removals += SpanRemoval(match.range)
                }
            }
        }

        if (scheduledDate == null) {
            explicitDateSlashRegex.find(trimmed)?.let { match ->
                if (!isRangeUsed(match.range)) {
                    val day = match.groupValues[1].toIntOrNull()
                    val month = match.groupValues[2].toIntOrNull()
                    val yearRaw = match.groupValues[3].toIntOrNull()
                    val parsed = resolveDayMonthYear(day, month, yearRaw, today)
                    if (parsed != null) {
                        scheduledDate = parsed
                        removals += SpanRemoval(match.range)
                    }
                }
            }
        }

        if (scheduledDate == null) {
            explicitDayOfMonthRegex.find(trimmed)?.let { match ->
                if (!isRangeUsed(match.range)) {
                    val day = match.groupValues[1].toIntOrNull()
                    val parsed = resolveDayOfMonth(day, today)
                    if (parsed != null) {
                        scheduledDate = parsed
                        removals += SpanRemoval(match.range)
                    }
                }
            }
        }

        if (scheduledDate == null) {
            namedDateRegex.find(trimmed)?.let { match ->
                if (!isRangeUsed(match.range)) {
                    val norm = stripAccents(match.groupValues[1].lowercase())
                    scheduledDate = when {
                        norm.startsWith("depois") -> today.plusDays(2)
                        norm == "amanha" -> today.plusDays(1)
                        else -> today
                    }
                    removals += SpanRemoval(match.range)
                }
            }
        }

        if (scheduledDate == null) {
            weekdayDateRegex.find(trimmed)?.let { match ->
                if (!isRangeUsed(match.range)) {
                    val prefix = stripAccents(match.groupValues[1].lowercase())
                    val dow = parseDayOfWeek(match.groupValues[2])
                    if (dow != null) {
                        scheduledDate = if (prefix.startsWith("proxim")) {
                            today.with(TemporalAdjusters.next(dow))
                        } else {
                            nextOrSameWeekday(today, dow)
                        }
                        removals += SpanRemoval(match.range)
                    }
                }
            }
        }

        // 8. Time (às 14h30, 9h, 14:30)
        timeRegex.find(trimmed)?.let { match ->
            if (!isRangeUsed(match.range)) {
                val hour = match.groupValues[1].toIntOrNull()
                val min = match.groupValues[2].toIntOrNull()
                    ?: match.groupValues[3].toIntOrNull()
                    ?: 0
                if (hour != null && hour in 0..23 && min in 0..59) {
                    scheduledTime = LocalTime.of(hour, min)
                    timeBucket = bucketFromTime(scheduledTime!!)
                    if (scheduledDate == null) {
                        scheduledDate = today
                    }
                    removals += SpanRemoval(match.range)
                }
            }
        }

        // 9. TimeBucket ("esta noite", "de manhã", "à tarde")
        bucketRegex.find(trimmed)?.let { match ->
            if (!isRangeUsed(match.range)) {
                val norm = stripAccents(match.groupValues[1].lowercase())
                timeBucket = when {
                    norm.contains("manha") -> TimeBucket.MORNING
                    norm.contains("tarde") -> TimeBucket.AFTERNOON
                    else -> TimeBucket.EVENING
                }
                if (scheduledDate == null && (norm.contains("esta noite") || norm.contains("hoje"))) {
                    scheduledDate = today
                }
                removals += SpanRemoval(match.range)
            }
        }

        // If recurrence was specified without explicit date, default scheduledDate to today
        if (recurrenceRule != null && scheduledDate == null) {
            scheduledDate = today
        }

        val cleaned = buildCleanTitle(trimmed, removals).ifBlank { trimmed }

        return ParsedTaskInput(
            cleanTitle = cleaned,
            scheduledDate = scheduledDate,
            scheduledTime = scheduledTime,
            timeBucket = timeBucket,
            deadlineDate = deadlineDate,
            durationMinutes = durationMinutes,
            priority = priority,
            projectName = projectName,
            tags = tags.toList(),
            recurrenceRule = recurrenceRule,
            reminderEnabled = scheduledTime != null
        )
    }

    private fun buildCleanTitle(original: String, removals: List<SpanRemoval>): String {
        if (removals.isEmpty()) return original.trim()
        val sorted = removals.sortedBy { it.range.first }
        val sb = StringBuilder()
        var cursor = 0
        for (removal in sorted) {
            if (removal.range.first > cursor) {
                sb.append(original.substring(cursor, removal.range.first))
            }
            cursor = maxOf(cursor, removal.range.last + 1)
        }
        if (cursor < original.length) {
            sb.append(original.substring(cursor))
        }
        return sb.toString()
            .replace(Regex("""\s{2,}"""), " ")
            .trim()
            .trimEnd(',', ';', '-', ':')
            .trim()
    }

    private fun parseFrequencyUnit(rawUnit: String): RecurrenceFrequency {
        val norm = stripAccents(rawUnit.lowercase())
        return when {
            norm.startsWith("dia") -> RecurrenceFrequency.DAILY
            norm.startsWith("semana") -> RecurrenceFrequency.WEEKLY
            else -> RecurrenceFrequency.MONTHLY
        }
    }

    private fun parseDayOfWeek(rawDay: String): DayOfWeek? {
        return when (stripAccents(rawDay.lowercase())) {
            "segunda" -> DayOfWeek.MONDAY
            "terca" -> DayOfWeek.TUESDAY
            "quarta" -> DayOfWeek.WEDNESDAY
            "quinta" -> DayOfWeek.THURSDAY
            "sexta" -> DayOfWeek.FRIDAY
            "sabado" -> DayOfWeek.SATURDAY
            "domingo" -> DayOfWeek.SUNDAY
            else -> null
        }
    }

    private fun nextOrSameWeekday(today: LocalDate, target: DayOfWeek): LocalDate {
        return if (today.dayOfWeek == target) {
            today
        } else {
            today.with(TemporalAdjusters.next(target))
        }
    }

    private fun parseDeadlineValue(match: MatchResult, today: LocalDate): LocalDate? {
        val fullValue = stripAccents(match.groupValues[1].lowercase())
        return when {
            fullValue == "hoje" -> today
            fullValue == "amanha" -> today.plusDays(1)
            fullValue.startsWith("depois") -> today.plusDays(2)
            match.groupValues[2].isNotEmpty() && match.groupValues[3].isNotEmpty() -> {
                resolveDayMonthYear(
                    day = match.groupValues[2].toIntOrNull(),
                    month = match.groupValues[3].toIntOrNull(),
                    yearRaw = match.groupValues[4].toIntOrNull(),
                    today = today
                )
            }
            match.groupValues[5].isNotEmpty() -> {
                resolveDayOfMonth(match.groupValues[5].toIntOrNull(), today)
            }
            match.groupValues[6].isNotEmpty() -> {
                parseDayOfWeek(match.groupValues[6])?.let { nextOrSameWeekday(today, it) }
            }
            else -> null
        }
    }

    private fun resolveDayMonthYear(
        day: Int?,
        month: Int?,
        yearRaw: Int?,
        today: LocalDate
    ): LocalDate? {
        if (day == null || month == null || month !in 1..12 || day !in 1..31) return null
        val year = when {
            yearRaw == null -> today.year
            yearRaw < 100 -> 2000 + yearRaw
            else -> yearRaw
        }
        val candidate = runCatching { LocalDate.of(year, month, day) }.getOrNull() ?: return null
        return if (yearRaw == null && candidate.isBefore(today)) {
            runCatching { LocalDate.of(year + 1, month, day) }.getOrDefault(candidate)
        } else {
            candidate
        }
    }

    private fun resolveDayOfMonth(day: Int?, today: LocalDate): LocalDate? {
        if (day == null || day !in 1..31) return null
        val thisMonthMax = today.lengthOfMonth()
        val currentMonthCandidate = LocalDate.of(today.year, today.month, day.coerceAtMost(thisMonthMax))
        return if (!currentMonthCandidate.isBefore(today)) {
            currentMonthCandidate
        } else {
            val nextMonth = today.plusMonths(1)
            LocalDate.of(nextMonth.year, nextMonth.month, day.coerceAtMost(nextMonth.lengthOfMonth()))
        }
    }

    private fun bucketFromTime(time: LocalTime): TimeBucket = when {
        time.hour < 12 -> TimeBucket.MORNING
        time.hour < 18 -> TimeBucket.AFTERNOON
        else -> TimeBucket.EVENING
    }

    private fun stripAccents(input: String): String {
        val normalized = Normalizer.normalize(input, Normalizer.Form.NFD)
        return diacriticsRegex.replace(normalized, "")
    }
}
