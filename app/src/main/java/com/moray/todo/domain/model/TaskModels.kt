package com.moray.todo.domain.model

import androidx.compose.runtime.Immutable
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.util.UUID

enum class Priority(val level: Int, val labelPt: String) {
    NONE(0, "Nenhuma"),
    LOW(1, "Baixa"),
    MEDIUM(2, "Média"),
    HIGH(3, "Alta");

    companion object {
        fun fromLevel(level: Int): Priority = entries.firstOrNull { it.level == level } ?: NONE
    }
}

enum class TimeBucket(val labelPt: String, val sortOrder: Int) {
    MORNING("Manhã", 1),
    AFTERNOON("Tarde", 2),
    EVENING("Esta noite", 3),
    ANYTIME("Qualquer hora", 4)
}

enum class RecurrenceFrequency(val labelPt: String) {
    DAILY("Diária"),
    WEEKLY("Semanal"),
    MONTHLY("Mensal"),
    YEARLY("Anual")
}

enum class RecurrenceBasis(val labelPt: String) {
    FIXED_DATE("Data fixa"),
    AFTER_COMPLETION("Após concluir")
}

@Immutable
data class RecurrenceRule(
    val frequency: RecurrenceFrequency,
    val interval: Int = 1,
    val basis: RecurrenceBasis = RecurrenceBasis.FIXED_DATE,
    val dayOfWeek: DayOfWeek? = null,
    val dayOfMonth: Int? = null
) {
    fun toDisplayPt(): String {
        val base = when {
            frequency == RecurrenceFrequency.DAILY && interval == 1 -> "Todo dia"
            frequency == RecurrenceFrequency.DAILY -> "A cada $interval dias"
            frequency == RecurrenceFrequency.WEEKLY && interval == 1 && dayOfWeek != null ->
                "Toda ${dayOfWeek.toPtShortName()}"
            frequency == RecurrenceFrequency.WEEKLY && interval == 1 -> "Toda semana"
            frequency == RecurrenceFrequency.WEEKLY -> "A cada $interval semanas"
            frequency == RecurrenceFrequency.MONTHLY && interval == 1 -> "Todo mês"
            frequency == RecurrenceFrequency.MONTHLY -> "A cada $interval meses"
            frequency == RecurrenceFrequency.YEARLY && interval == 1 -> "Todo ano"
            else -> "A cada $interval anos"
        }
        return if (basis == RecurrenceBasis.AFTER_COMPLETION) "$base (após concluir)" else base
    }
}

fun DayOfWeek.toPtShortName(): String = when (this) {
    DayOfWeek.MONDAY -> "segunda"
    DayOfWeek.TUESDAY -> "terça"
    DayOfWeek.WEDNESDAY -> "quarta"
    DayOfWeek.THURSDAY -> "quinta"
    DayOfWeek.FRIDAY -> "sexta"
    DayOfWeek.SATURDAY -> "sábado"
    DayOfWeek.SUNDAY -> "domingo"
}

enum class ProjectShapeToken(val labelPt: String) {
    COOKIE_6("Biscoito"),
    CLOVER_4("Trevo"),
    ARCH("Arco"),
    GEM("Gema"),
    FLOWER("Flor"),
    SUNNY("Sol"),
    PILL("Pílula"),
    HEART("Coração")
}

enum class ProjectViewMode(val labelPt: String) {
    LIST("Lista"),
    COLUMNS("Colunas")
}

enum class TodayViewMode(val labelPt: String) {
    LIST("Lista"),
    TIMELINE("Linha do tempo")
}

enum class ThemeMode(val labelPt: String) {
    SYSTEM("Sistema"),
    LIGHT("Claro"),
    DARK("Escuro")
}

enum class AppThemePalette(val labelPt: String) {
    MORAY_TEAL("Papel & Maré"),
    CORAL_SUNSET("Linho & Terracota"),
    FOREST_MOSS("Pedra & Pinho"),
    INDIGO_NIGHT("Grafite & Âmbar")
}

@Immutable
data class Project(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val areaName: String? = null,
    val colorIndex: Int = 0,
    val shapeToken: ProjectShapeToken = ProjectShapeToken.COOKIE_6,
    val viewMode: ProjectViewMode = ProjectViewMode.LIST,
    val sortOrder: Int = 0,
    val createdAtEpochMs: Long = System.currentTimeMillis()
)

@Immutable
data class Subtask(
    val id: String = UUID.randomUUID().toString(),
    val taskId: String,
    val title: String,
    val isCompleted: Boolean = false,
    val sortOrder: Int = 0
)

@Immutable
data class Task(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val notesMarkdown: String = "",
    val projectId: String? = null,
    val sectionName: String? = null,
    val scheduledDate: LocalDate? = null,
    val scheduledTime: LocalTime? = null,
    val timeBucket: TimeBucket = TimeBucket.ANYTIME,
    val deadlineDate: LocalDate? = null,
    val durationMinutes: Int? = null,
    val priority: Priority = Priority.NONE,
    val tags: List<String> = emptyList(),
    val recurrenceRule: RecurrenceRule? = null,
    val reminderEnabled: Boolean = false,
    val reminderUrgent: Boolean = false,
    val isCompleted: Boolean = false,
    val completedAtEpochMs: Long? = null,
    val createdAtEpochMs: Long = System.currentTimeMillis(),
    val sortOrder: Int = 0,
    val subtasks: List<Subtask> = emptyList()
) {
    fun isOverdueScheduled(today: LocalDate): Boolean =
        !isCompleted && scheduledDate != null && scheduledDate.isBefore(today)

    fun isDeadlinePast(today: LocalDate): Boolean =
        !isCompleted && deadlineDate != null && deadlineDate.isBefore(today)

    fun isDeadlineApproaching(today: LocalDate): Boolean =
        !isCompleted && deadlineDate != null &&
            !deadlineDate.isBefore(today) &&
            !deadlineDate.isAfter(today.plusDays(2))

    fun isScheduledForToday(today: LocalDate): Boolean =
        scheduledDate == today || (scheduledDate == null && deadlineDate == today)

    fun isInbox(): Boolean =
        projectId == null && scheduledDate == null && deadlineDate == null && !isCompleted

    val completedSubtasksCount: Int
        get() = subtasks.count { it.isCompleted }
}

@Immutable
data class ProjectWithStats(
    val project: Project,
    val activeCount: Int,
    val completedCount: Int
) {
    val totalCount: Int get() = activeCount + completedCount
    val progress: Float get() = if (totalCount == 0) 0f else completedCount.toFloat() / totalCount
}

@Immutable
data class UserPreferences(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val dynamicColor: Boolean = false,
    val palette: AppThemePalette = AppThemePalette.MORAY_TEAL,
    val reducedMotion: Boolean = false,
    val showCompletedToday: Boolean = false,
    val defaultFocusMinutes: Int = 25
)
