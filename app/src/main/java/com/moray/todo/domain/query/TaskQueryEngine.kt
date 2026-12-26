package com.moray.todo.domain.query

import androidx.compose.runtime.Immutable
import com.moray.todo.domain.model.Priority
import com.moray.todo.domain.model.Project
import com.moray.todo.domain.model.Task
import java.time.LocalDate
import java.time.LocalTime
import java.util.Locale

enum class TaskSortOption(val labelPt: String) {
    DEFAULT("Período"),
    PRIORITY("Prioridade"),
    DEADLINE("Prazo final")
}

@Immutable
data class TaskSearchFilter(
    val query: String = "",
    val highPriorityOnly: Boolean = false,
    val withDeadlineOnly: Boolean = false,
    val withReminderOnly: Boolean = false,
    val completedOnly: Boolean = false,
    val recurringOnly: Boolean = false,
    val withoutProjectOnly: Boolean = false,
    val selectedTags: Set<String> = emptySet()
) {
    val hasActiveFilters: Boolean
        get() = highPriorityOnly ||
            withDeadlineOnly ||
            withReminderOnly ||
            completedOnly ||
            recurringOnly ||
            withoutProjectOnly ||
            selectedTags.isNotEmpty()

    val hasAnyCriteria: Boolean
        get() = query.isNotBlank() || hasActiveFilters
}

/**
 * Motor determinístico 100% JVM (sem dependências android.*) para:
 * - Normalização e sugestão de @tags
 * - Busca textual combinada com filtros rápidos e @tags
 * - Ordenação rápida (Período, Prioridade, Prazo final)
 */
object TaskQueryEngine {

    private val invalidTagCharsRegex = Regex("""[^\p{L}\p{N}_-]""")
    private val whitespaceRegex = Regex("""\s+""")
    private val multiTagSplitRegex = Regex("""[\s,;]+""")

    fun normalizeTag(raw: String): String {
        val stripped = raw.trim().trimStart('@')
        if (stripped.isEmpty()) return ""
        val hyphenated = whitespaceRegex.replace(stripped, "-")
        val cleaned = invalidTagCharsRegex.replace(hyphenated, "")
        return cleaned.trim('-', '_').lowercase(Locale.ROOT)
    }

    fun parseTagsInput(raw: String): List<String> {
        if (raw.isBlank()) return emptyList()
        return multiTagSplitRegex.split(raw.trim())
            .mapNotNull { token -> normalizeTag(token).ifEmpty { null } }
            .distinct()
    }

    /**
     * Extrai todas as tags existentes nas tarefas, ordenadas por frequência (desc)
     * e em seguida alfabeticamente.
     */
    fun extractAvailableTags(tasks: List<Task>): List<String> {
        val counts = linkedMapOf<String, Int>()
        tasks.forEach { task ->
            task.tags.mapNotNull { normalizeTag(it).ifEmpty { null } }
                .distinct()
                .forEach { tag ->
                    counts[tag] = (counts[tag] ?: 0) + 1
                }
        }
        return counts.entries
            .sortedWith(compareByDescending<Map.Entry<String, Int>> { it.value }.thenBy { it.key })
            .map { it.key }
    }

    fun filterTasks(
        tasks: List<Task>,
        filter: TaskSearchFilter,
        projectsById: Map<String, Project> = emptyMap()
    ): List<Task> {
        val queryTrimmed = filter.query.trim().lowercase(Locale.ROOT)
        val queryWithoutAt = queryTrimmed.removePrefix("@")
        val requiredTags = filter.selectedTags
            .mapNotNull { normalizeTag(it).ifEmpty { null } }
            .toSet()

        val filtered = tasks.filter { task ->
            if (filter.completedOnly) {
                if (!task.isCompleted) return@filter false
            } else {
                if (task.isCompleted) return@filter false
            }

            if (filter.highPriorityOnly && task.priority != Priority.HIGH) {
                return@filter false
            }

            if (filter.withDeadlineOnly && task.deadlineDate == null) {
                return@filter false
            }

            if (filter.withReminderOnly && !task.reminderEnabled) {
                return@filter false
            }

            if (filter.recurringOnly && task.recurrenceRule == null) {
                return@filter false
            }

            if (filter.withoutProjectOnly && task.projectId != null) {
                return@filter false
            }

            if (requiredTags.isNotEmpty()) {
                val taskTagSet = task.tags.mapNotNull { normalizeTag(it).ifEmpty { null } }.toSet()
                if (!taskTagSet.containsAll(requiredTags)) return@filter false
            }

            if (queryTrimmed.isNotEmpty()) {
                val matchesTitle = task.title.lowercase(Locale.ROOT).contains(queryTrimmed)
                val matchesNotes = task.notesMarkdown.lowercase(Locale.ROOT).contains(queryTrimmed)
                val matchesSection = task.sectionName?.lowercase(Locale.ROOT)?.contains(queryTrimmed) == true
                val matchesProject = task.projectId
                    ?.let { projectsById[it]?.name?.lowercase(Locale.ROOT)?.contains(queryTrimmed) } == true
                val matchesTag = task.tags.any { rawTag ->
                    val norm = normalizeTag(rawTag)
                    (queryWithoutAt.isNotEmpty() && norm.contains(queryWithoutAt)) ||
                        "@$norm".contains(queryTrimmed)
                }
                if (!matchesTitle && !matchesNotes && !matchesSection && !matchesProject && !matchesTag) {
                    return@filter false
                }
            }

            true
        }

        return filtered.sortedWith(
            compareBy<Task>(
                { -it.priority.level },
                { it.deadlineDate ?: LocalDate.MAX },
                { it.scheduledDate ?: LocalDate.MAX },
                { it.scheduledTime ?: LocalTime.MAX },
                { it.title.lowercase(Locale.ROOT) }
            )
        )
    }

    fun sortTasks(
        tasks: List<Task>,
        sortOption: TaskSortOption
    ): List<Task> {
        val comparator = when (sortOption) {
            TaskSortOption.DEFAULT -> compareBy<Task>(
                { it.timeBucket.sortOrder },
                { it.scheduledTime ?: LocalTime.MAX },
                { -it.priority.level },
                { it.sortOrder },
                { it.title.lowercase(Locale.ROOT) }
            )

            TaskSortOption.PRIORITY -> compareBy<Task>(
                { -it.priority.level },
                { it.deadlineDate ?: LocalDate.MAX },
                { it.scheduledDate ?: LocalDate.MAX },
                { it.scheduledTime ?: LocalTime.MAX },
                { it.title.lowercase(Locale.ROOT) }
            )

            TaskSortOption.DEADLINE -> compareBy<Task>(
                { it.deadlineDate ?: LocalDate.MAX },
                { it.scheduledDate ?: LocalDate.MAX },
                { -it.priority.level },
                { it.timeBucket.sortOrder },
                { it.title.lowercase(Locale.ROOT) }
            )
        }
        return tasks.sortedWith(comparator)
    }
}
