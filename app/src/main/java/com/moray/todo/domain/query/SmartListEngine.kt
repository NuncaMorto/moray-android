package com.moray.todo.domain.query

import androidx.compose.runtime.Immutable
import com.moray.todo.domain.model.Project
import com.moray.todo.domain.model.Task
import java.util.UUID

enum class SmartListIcon {
    PRIORITY,
    DEADLINE,
    RECURRING,
    NO_PROJECT,
    FILTER
}

@Immutable
data class SmartList(
    val id: String,
    val name: String,
    val filter: TaskSearchFilter,
    val isBuiltIn: Boolean = false,
    val icon: SmartListIcon = SmartListIcon.FILTER,
    val createdAtEpochMs: Long = 0L
)

/**
 * Motor determinístico 100% JVM (sem dependências android.*) para Filtros Inteligentes
 * (Smart Lists prontas + listas customizadas salvas a partir da Busca).
 */
object SmartListEngine {

    const val BUILTIN_HIGH_PRIORITY_ID = "builtin_high_priority"
    const val BUILTIN_WITH_DEADLINE_ID = "builtin_with_deadline"
    const val BUILTIN_RECURRING_ID = "builtin_recurring"
    const val BUILTIN_WITHOUT_PROJECT_ID = "builtin_without_project"

    val builtInLists: List<SmartList> = listOf(
        SmartList(
            id = BUILTIN_HIGH_PRIORITY_ID,
            name = "Alta prioridade",
            filter = TaskSearchFilter(highPriorityOnly = true),
            isBuiltIn = true,
            icon = SmartListIcon.PRIORITY
        ),
        SmartList(
            id = BUILTIN_WITH_DEADLINE_ID,
            name = "Com prazo",
            filter = TaskSearchFilter(withDeadlineOnly = true),
            isBuiltIn = true,
            icon = SmartListIcon.DEADLINE
        ),
        SmartList(
            id = BUILTIN_RECURRING_ID,
            name = "Recorrentes",
            filter = TaskSearchFilter(recurringOnly = true),
            isBuiltIn = true,
            icon = SmartListIcon.RECURRING
        ),
        SmartList(
            id = BUILTIN_WITHOUT_PROJECT_ID,
            name = "Sem projeto",
            filter = TaskSearchFilter(withoutProjectOnly = true),
            isBuiltIn = true,
            icon = SmartListIcon.NO_PROJECT
        )
    )

    fun allSmartLists(customLists: List<SmartList>): List<SmartList> =
        builtInLists + customLists.filterNot { it.isBuiltIn }

    fun findById(id: String, customLists: List<SmartList>): SmartList? =
        allSmartLists(customLists).firstOrNull { it.id == id }

    fun filterTasks(
        smartList: SmartList,
        tasks: List<Task>,
        projectsById: Map<String, Project> = emptyMap()
    ): List<Task> = TaskQueryEngine.filterTasks(
        tasks = tasks,
        filter = smartList.filter,
        projectsById = projectsById
    )

    fun countMatches(
        smartList: SmartList,
        tasks: List<Task>,
        projectsById: Map<String, Project> = emptyMap()
    ): Int = filterTasks(smartList, tasks, projectsById).size

    fun createCustom(
        name: String,
        filter: TaskSearchFilter,
        id: String = UUID.randomUUID().toString(),
        createdAtEpochMs: Long = System.currentTimeMillis()
    ): SmartList? {
        val cleanName = name.trim()
        val normalizedFilter = normalizeFilter(filter)
        if (cleanName.isEmpty() || !normalizedFilter.hasAnyCriteria) return null
        return SmartList(
            id = id,
            name = cleanName,
            filter = normalizedFilter,
            isBuiltIn = false,
            icon = SmartListIcon.FILTER,
            createdAtEpochMs = createdAtEpochMs
        )
    }

    fun renameCustom(
        customLists: List<SmartList>,
        id: String,
        newName: String
    ): List<SmartList> {
        val cleanName = newName.trim()
        if (cleanName.isEmpty()) return customLists
        return customLists.map { list ->
            if (!list.isBuiltIn && list.id == id) list.copy(name = cleanName) else list
        }
    }

    fun deleteCustom(
        customLists: List<SmartList>,
        id: String
    ): List<SmartList> = customLists.filterNot { !it.isBuiltIn && it.id == id }

    fun suggestNameForFilter(filter: TaskSearchFilter): String {
        val normalized = normalizeFilter(filter)
        if (normalized.query.isNotBlank()) {
            return normalized.query.replaceFirstChar { it.uppercase() }.take(28)
        }
        if (normalized.selectedTags.size == 1) {
            return "@${normalized.selectedTags.first()}"
        }
        val parts = mutableListOf<String>()
        if (normalized.highPriorityOnly) parts += "Alta prioridade"
        if (normalized.withDeadlineOnly) parts += "Com prazo"
        if (normalized.withReminderOnly) parts += "Com lembrete"
        if (normalized.recurringOnly) parts += "Recorrentes"
        if (normalized.withoutProjectOnly) parts += "Sem projeto"
        if (normalized.completedOnly) parts += "Concluídas"
        if (normalized.selectedTags.size > 1) {
            parts += normalized.selectedTags.sorted().take(2).joinToString(" ") { "@$it" }
        }
        return parts.take(2).joinToString(" · ").ifBlank { "Meu filtro" }
    }

    fun summarizeFilterPt(filter: TaskSearchFilter): String {
        val normalized = normalizeFilter(filter)
        val parts = mutableListOf<String>()
        if (normalized.query.isNotBlank()) parts += "\"${normalized.query}\""
        if (normalized.highPriorityOnly) parts += "Alta prioridade"
        if (normalized.withDeadlineOnly) parts += "Com prazo"
        if (normalized.withReminderOnly) parts += "Com lembrete"
        if (normalized.recurringOnly) parts += "Recorrentes"
        if (normalized.withoutProjectOnly) parts += "Sem projeto"
        if (normalized.completedOnly) parts += "Concluídas"
        normalized.selectedTags.sorted().forEach { tag ->
            parts += "@$tag"
        }
        return parts.joinToString(" · ")
    }

    fun normalizeFilter(filter: TaskSearchFilter): TaskSearchFilter = filter.copy(
        query = filter.query.trim(),
        selectedTags = filter.selectedTags
            .mapNotNull { TaskQueryEngine.normalizeTag(it).ifEmpty { null } }
            .toSet()
    )
}

/**
 * Serializador JSON 100% JVM puro (sem dependências android.* ou org.json)
 * para persistência local das Listas Inteligentes customizadas no DataStore.
 */
object SmartListSerializer {

    const val SCHEMA_VERSION = 1

    fun encode(lists: List<SmartList>): String {
        val customOnly = lists.filterNot { it.isBuiltIn }
        val sb = StringBuilder(256)
        sb.append("{\"schemaVersion\":").append(SCHEMA_VERSION).append(",\"lists\":[")
        customOnly.forEachIndexed { index, list ->
            if (index > 0) sb.append(',')
            val f = SmartListEngine.normalizeFilter(list.filter)
            sb.append('{')
            sb.append("\"id\":").append(quote(list.id)).append(',')
            sb.append("\"name\":").append(quote(list.name)).append(',')
            sb.append("\"icon\":").append(quote(list.icon.name)).append(',')
            sb.append("\"createdAtEpochMs\":").append(list.createdAtEpochMs).append(',')
            sb.append("\"filter\":{")
            sb.append("\"query\":").append(quote(f.query)).append(',')
            sb.append("\"highPriorityOnly\":").append(f.highPriorityOnly).append(',')
            sb.append("\"withDeadlineOnly\":").append(f.withDeadlineOnly).append(',')
            sb.append("\"withReminderOnly\":").append(f.withReminderOnly).append(',')
            sb.append("\"completedOnly\":").append(f.completedOnly).append(',')
            sb.append("\"recurringOnly\":").append(f.recurringOnly).append(',')
            sb.append("\"withoutProjectOnly\":").append(f.withoutProjectOnly).append(',')
            sb.append("\"selectedTags\":[")
            f.selectedTags.sorted().forEachIndexed { tIdx, tag ->
                if (tIdx > 0) sb.append(',')
                sb.append(quote(tag))
            }
            sb.append("]}}")
        }
        sb.append("]}")
        return sb.toString()
    }

    fun decode(rawJson: String?): List<SmartList> {
        val trimmed = rawJson?.trim().orEmpty()
        if (trimmed.isEmpty()) return emptyList()
        return runCatching {
            val root = MinimalJsonParser(trimmed).parseObject()
            val version = (root["schemaVersion"] as? Number)?.toInt() ?: return emptyList()
            if (version < 1 || version > SCHEMA_VERSION) return emptyList()
            val rawLists = root["lists"] as? List<*> ?: return emptyList()
            rawLists.mapNotNull { item ->
                val obj = item as? Map<*, *> ?: return@mapNotNull null
                val id = (obj["id"] as? String)?.trim()?.ifEmpty { null } ?: return@mapNotNull null
                val name = (obj["name"] as? String)?.trim()?.ifEmpty { null } ?: return@mapNotNull null
                val icon = (obj["icon"] as? String)?.let {
                    runCatching { SmartListIcon.valueOf(it) }.getOrNull()
                } ?: SmartListIcon.FILTER
                val createdAt = (obj["createdAtEpochMs"] as? Number)?.toLong() ?: 0L
                val fObj = obj["filter"] as? Map<*, *> ?: return@mapNotNull null
                val tags = (fObj["selectedTags"] as? List<*>)
                    ?.mapNotNull { (it as? String)?.let { raw -> TaskQueryEngine.normalizeTag(raw).ifEmpty { null } } }
                    ?.toSet()
                    ?: emptySet()
                val filter = SmartListEngine.normalizeFilter(
                    TaskSearchFilter(
                        query = (fObj["query"] as? String).orEmpty(),
                        highPriorityOnly = (fObj["highPriorityOnly"] as? Boolean) ?: false,
                        withDeadlineOnly = (fObj["withDeadlineOnly"] as? Boolean) ?: false,
                        withReminderOnly = (fObj["withReminderOnly"] as? Boolean) ?: false,
                        completedOnly = (fObj["completedOnly"] as? Boolean) ?: false,
                        recurringOnly = (fObj["recurringOnly"] as? Boolean) ?: false,
                        withoutProjectOnly = (fObj["withoutProjectOnly"] as? Boolean) ?: false,
                        selectedTags = tags
                    )
                )
                if (!filter.hasAnyCriteria) return@mapNotNull null
                SmartList(
                    id = id,
                    name = name,
                    filter = filter,
                    isBuiltIn = false,
                    icon = icon,
                    createdAtEpochMs = createdAt
                )
            }
        }.getOrDefault(emptyList())
    }

    private fun quote(value: String): String {
        val sb = StringBuilder(value.length + 2)
        sb.append('"')
        value.forEach { ch ->
            when (ch) {
                '"' -> sb.append("\\\"")
                '\\' -> sb.append("\\\\")
                '\b' -> sb.append("\\b")
                '\u000C' -> sb.append("\\f")
                '\n' -> sb.append("\\n")
                '\r' -> sb.append("\\r")
                '\t' -> sb.append("\\t")
                else -> if (ch.code < 0x20) {
                    sb.append(String.format("\\u%04x", ch.code))
                } else {
                    sb.append(ch)
                }
            }
        }
        sb.append('"')
        return sb.toString()
    }

    private class MinimalJsonParser(private val input: String) {
        private var pos = 0

        fun parseObject(): Map<String, Any?> {
            skipWhitespace()
            expect('{')
            val map = linkedMapOf<String, Any?>()
            skipWhitespace()
            if (peek() == '}') {
                pos++
                return map
            }
            while (true) {
                skipWhitespace()
                val key = parseString()
                skipWhitespace()
                expect(':')
                val value = parseValue()
                map[key] = value
                skipWhitespace()
                when (peek()) {
                    ',' -> pos++
                    '}' -> {
                        pos++
                        return map
                    }
                    else -> error("JSON inválido na posição $pos")
                }
            }
        }

        private fun parseArray(): List<Any?> {
            expect('[')
            val list = mutableListOf<Any?>()
            skipWhitespace()
            if (peek() == ']') {
                pos++
                return list
            }
            while (true) {
                list += parseValue()
                skipWhitespace()
                when (peek()) {
                    ',' -> pos++
                    ']' -> {
                        pos++
                        return list
                    }
                    else -> error("Array JSON inválido na posição $pos")
                }
            }
        }

        private fun parseValue(): Any? {
            skipWhitespace()
            return when (peek()) {
                '{' -> parseObject()
                '[' -> parseArray()
                '"' -> parseString()
                't' -> {
                    expectWord("true")
                    true
                }
                'f' -> {
                    expectWord("false")
                    false
                }
                'n' -> {
                    expectWord("null")
                    null
                }
                else -> parseNumber()
            }
        }

        private fun parseString(): String {
            expect('"')
            val sb = StringBuilder()
            while (pos < input.length) {
                val ch = input[pos++]
                when (ch) {
                    '"' -> return sb.toString()
                    '\\' -> {
                        if (pos >= input.length) error("Escape incompleto")
                        when (val esc = input[pos++]) {
                            '"' -> sb.append('"')
                            '\\' -> sb.append('\\')
                            '/' -> sb.append('/')
                            'b' -> sb.append('\b')
                            'f' -> sb.append('\u000C')
                            'n' -> sb.append('\n')
                            'r' -> sb.append('\r')
                            't' -> sb.append('\t')
                            'u' -> {
                                if (pos + 4 > input.length) error("Escape unicode incompleto")
                                val hex = input.substring(pos, pos + 4)
                                sb.append(hex.toInt(16).toChar())
                                pos += 4
                            }
                            else -> error("Escape inválido: \\$esc")
                        }
                    }
                    else -> sb.append(ch)
                }
            }
            error("String JSON não fechada")
        }

        private fun parseNumber(): Number {
            val start = pos
            if (peek() == '-') pos++
            while (pos < input.length && input[pos].isDigit()) pos++
            var isDecimal = false
            if (pos < input.length && input[pos] == '.') {
                isDecimal = true
                pos++
                while (pos < input.length && input[pos].isDigit()) pos++
            }
            val token = input.substring(start, pos)
            return if (isDecimal) token.toDouble() else token.toLong()
        }

        private fun expect(expected: Char) {
            if (pos >= input.length || input[pos] != expected) {
                error("Esperado '$expected' na posição $pos")
            }
            pos++
        }

        private fun expectWord(word: String) {
            if (!input.startsWith(word, pos)) error("Esperado '$word' na posição $pos")
            pos += word.length
        }

        private fun peek(): Char = if (pos < input.length) input[pos] else '\u0000'

        private fun skipWhitespace() {
            while (pos < input.length && input[pos].isWhitespace()) pos++
        }
    }
}
