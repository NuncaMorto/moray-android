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
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime

data class MorayBackup(
    val schemaVersion: Int = BackupSerializer.CURRENT_SCHEMA_VERSION,
    val exportedAtEpochMs: Long = System.currentTimeMillis(),
    val projects: List<Project>,
    val tasks: List<Task>
)

class BackupFormatException(message: String) : IllegalArgumentException(message)

/**
 * Serializador JSON 100% JVM puro (sem dependências android.* ou org.json)
 * para backup e restauração offline-first dos dados do Moray.
 */
object BackupSerializer {

    const val CURRENT_SCHEMA_VERSION = 1
    private const val APP_NAME = "Moray"

    fun encode(backup: MorayBackup): String {
        val sb = StringBuilder(2048)
        sb.append("{\n")
        sb.append("  \"schemaVersion\": ").append(backup.schemaVersion).append(",\n")
        sb.append("  \"appName\": ").append(quote(APP_NAME)).append(",\n")
        sb.append("  \"exportedAtEpochMs\": ").append(backup.exportedAtEpochMs).append(",\n")

        sb.append("  \"projects\": [")
        if (backup.projects.isNotEmpty()) sb.append('\n')
        backup.projects.forEachIndexed { index, project ->
            appendProject(sb, project)
            if (index < backup.projects.lastIndex) sb.append(',')
            sb.append('\n')
        }
        sb.append(if (backup.projects.isNotEmpty()) "  ],\n" else "],\n")

        sb.append("  \"tasks\": [")
        if (backup.tasks.isNotEmpty()) sb.append('\n')
        backup.tasks.forEachIndexed { index, task ->
            appendTask(sb, task)
            if (index < backup.tasks.lastIndex) sb.append(',')
            sb.append('\n')
        }
        sb.append(if (backup.tasks.isNotEmpty()) "  ]\n" else "]\n")
        sb.append('}')
        return sb.toString()
    }

    fun decode(json: String): MorayBackup {
        val trimmed = json.trim()
        if (trimmed.isEmpty()) {
            throw BackupFormatException("Arquivo de backup vazio.")
        }
        val root = JsonParser(trimmed).parseRootObject()
        val schemaVersion = root.requireInt("schemaVersion")
        if (schemaVersion < 1 || schemaVersion > CURRENT_SCHEMA_VERSION) {
            throw BackupFormatException(
                "Versão de backup não suportada: $schemaVersion (suportado até v$CURRENT_SCHEMA_VERSION)."
            )
        }

        val exportedAt = root.optionalLong("exportedAtEpochMs") ?: 0L
        val projectsRaw = root.requireArray("projects")
        val tasksRaw = root.requireArray("tasks")

        val projects = projectsRaw.mapIndexed { idx, item ->
            val obj = item as? Map<*, *>
                ?: throw BackupFormatException("Projeto inválido na posição $idx.")
            parseProject(obj, idx)
        }
        val tasks = tasksRaw.mapIndexed { idx, item ->
            val obj = item as? Map<*, *>
                ?: throw BackupFormatException("Tarefa inválida na posição $idx.")
            parseTask(obj, idx)
        }

        return MorayBackup(
            schemaVersion = schemaVersion,
            exportedAtEpochMs = exportedAt,
            projects = projects,
            tasks = tasks
        )
    }

    private fun appendProject(sb: StringBuilder, project: Project) {
        sb.append("    {\n")
        sb.append("      \"id\": ").append(quote(project.id)).append(",\n")
        sb.append("      \"name\": ").append(quote(project.name)).append(",\n")
        sb.append("      \"areaName\": ").append(quoteNullable(project.areaName)).append(",\n")
        sb.append("      \"colorIndex\": ").append(project.colorIndex).append(",\n")
        sb.append("      \"shapeToken\": ").append(quote(project.shapeToken.name)).append(",\n")
        sb.append("      \"viewMode\": ").append(quote(project.viewMode.name)).append(",\n")
        sb.append("      \"sortOrder\": ").append(project.sortOrder).append(",\n")
        sb.append("      \"createdAtEpochMs\": ").append(project.createdAtEpochMs).append('\n')
        sb.append("    }")
    }

    private fun appendTask(sb: StringBuilder, task: Task) {
        sb.append("    {\n")
        sb.append("      \"id\": ").append(quote(task.id)).append(",\n")
        sb.append("      \"title\": ").append(quote(task.title)).append(",\n")
        sb.append("      \"notesMarkdown\": ").append(quote(task.notesMarkdown)).append(",\n")
        sb.append("      \"projectId\": ").append(quoteNullable(task.projectId)).append(",\n")
        sb.append("      \"sectionName\": ").append(quoteNullable(task.sectionName)).append(",\n")
        sb.append("      \"scheduledDate\": ").append(quoteNullable(task.scheduledDate?.toString())).append(",\n")
        sb.append("      \"scheduledTime\": ").append(quoteNullable(task.scheduledTime?.toString())).append(",\n")
        sb.append("      \"timeBucket\": ").append(quote(task.timeBucket.name)).append(",\n")
        sb.append("      \"deadlineDate\": ").append(quoteNullable(task.deadlineDate?.toString())).append(",\n")
        sb.append("      \"durationMinutes\": ").append(task.durationMinutes ?: "null").append(",\n")
        sb.append("      \"priority\": ").append(quote(task.priority.name)).append(",\n")
        sb.append("      \"tags\": [")
        task.tags.forEachIndexed { idx, tag ->
            if (idx > 0) sb.append(", ")
            sb.append(quote(tag))
        }
        sb.append("],\n")
        sb.append("      \"recurrenceRule\": ")
        val rule = task.recurrenceRule
        if (rule == null) {
            sb.append("null,\n")
        } else {
            sb.append("{\n")
            sb.append("        \"frequency\": ").append(quote(rule.frequency.name)).append(",\n")
            sb.append("        \"interval\": ").append(rule.interval).append(",\n")
            sb.append("        \"basis\": ").append(quote(rule.basis.name)).append(",\n")
            sb.append("        \"dayOfWeek\": ").append(quoteNullable(rule.dayOfWeek?.name)).append(",\n")
            sb.append("        \"dayOfMonth\": ").append(rule.dayOfMonth ?: "null").append('\n')
            sb.append("      },\n")
        }
        sb.append("      \"reminderEnabled\": ").append(task.reminderEnabled).append(",\n")
        sb.append("      \"reminderUrgent\": ").append(task.reminderUrgent).append(",\n")
        sb.append("      \"isCompleted\": ").append(task.isCompleted).append(",\n")
        sb.append("      \"completedAtEpochMs\": ").append(task.completedAtEpochMs ?: "null").append(",\n")
        sb.append("      \"createdAtEpochMs\": ").append(task.createdAtEpochMs).append(",\n")
        sb.append("      \"sortOrder\": ").append(task.sortOrder).append(",\n")
        sb.append("      \"subtasks\": [")
        if (task.subtasks.isNotEmpty()) sb.append('\n')
        task.subtasks.forEachIndexed { idx, sub ->
            sb.append("        {\n")
            sb.append("          \"id\": ").append(quote(sub.id)).append(",\n")
            sb.append("          \"taskId\": ").append(quote(task.id)).append(",\n")
            sb.append("          \"title\": ").append(quote(sub.title)).append(",\n")
            sb.append("          \"isCompleted\": ").append(sub.isCompleted).append(",\n")
            sb.append("          \"sortOrder\": ").append(sub.sortOrder).append('\n')
            sb.append("        }")
            if (idx < task.subtasks.lastIndex) sb.append(',')
            sb.append('\n')
        }
        sb.append(if (task.subtasks.isNotEmpty()) "      ]\n" else "]\n")
        sb.append("    }")
    }

    private fun parseProject(obj: Map<*, *>, index: Int): Project {
        val id = obj.requireNonBlankString("id", "projeto[$index]")
        val name = obj.requireNonBlankString("name", "projeto[$index]")
        return Project(
            id = id,
            name = name,
            areaName = obj.optionalString("areaName"),
            colorIndex = obj.optionalInt("colorIndex") ?: 0,
            shapeToken = obj.optionalString("shapeToken")
                ?.let { runCatching { ProjectShapeToken.valueOf(it) }.getOrNull() }
                ?: ProjectShapeToken.COOKIE_6,
            viewMode = obj.optionalString("viewMode")
                ?.let { runCatching { ProjectViewMode.valueOf(it) }.getOrNull() }
                ?: ProjectViewMode.LIST,
            sortOrder = obj.optionalInt("sortOrder") ?: index,
            createdAtEpochMs = obj.optionalLong("createdAtEpochMs") ?: 0L
        )
    }

    private fun parseTask(obj: Map<*, *>, index: Int): Task {
        val id = obj.requireNonBlankString("id", "tarefa[$index]")
        val title = obj.requireNonBlankString("title", "tarefa[$index]")

        val tags = (obj["tags"] as? List<*>)
            ?.mapNotNull { (it as? String)?.trim()?.ifBlank { null } }
            ?: emptyList()

        val recurrenceRule = (obj["recurrenceRule"] as? Map<*, *>)?.let { ruleObj ->
            val freqName = ruleObj.requireNonBlankString("frequency", "tarefa[$index].recurrenceRule")
            val freq = runCatching { RecurrenceFrequency.valueOf(freqName) }.getOrNull()
                ?: throw BackupFormatException("Frequência de recorrência inválida: $freqName")
            val basis = ruleObj.optionalString("basis")
                ?.let { runCatching { RecurrenceBasis.valueOf(it) }.getOrNull() }
                ?: RecurrenceBasis.FIXED_DATE
            val dow = ruleObj.optionalString("dayOfWeek")
                ?.let { runCatching { DayOfWeek.valueOf(it) }.getOrNull() }
            RecurrenceRule(
                frequency = freq,
                interval = (ruleObj.optionalInt("interval") ?: 1).coerceAtLeast(1),
                basis = basis,
                dayOfWeek = dow,
                dayOfMonth = ruleObj.optionalInt("dayOfMonth")
            )
        }

        val subtasks = (obj["subtasks"] as? List<*>)?.mapIndexed { subIdx, subRaw ->
            val subObj = subRaw as? Map<*, *>
                ?: throw BackupFormatException("Subtarefa inválida em tarefa[$index].subtasks[$subIdx].")
            Subtask(
                id = subObj.requireNonBlankString("id", "tarefa[$index].subtasks[$subIdx]"),
                taskId = id,
                title = subObj.requireNonBlankString("title", "tarefa[$index].subtasks[$subIdx]"),
                isCompleted = subObj.optionalBoolean("isCompleted") ?: false,
                sortOrder = subObj.optionalInt("sortOrder") ?: subIdx
            )
        } ?: emptyList()

        return Task(
            id = id,
            title = title,
            notesMarkdown = obj.optionalString("notesMarkdown") ?: "",
            projectId = obj.optionalString("projectId"),
            sectionName = obj.optionalString("sectionName"),
            scheduledDate = obj.optionalString("scheduledDate")?.let(::parseLocalDate),
            scheduledTime = obj.optionalString("scheduledTime")?.let(::parseLocalTime),
            timeBucket = obj.optionalString("timeBucket")
                ?.let { runCatching { TimeBucket.valueOf(it) }.getOrNull() }
                ?: TimeBucket.ANYTIME,
            deadlineDate = obj.optionalString("deadlineDate")?.let(::parseLocalDate),
            durationMinutes = obj.optionalInt("durationMinutes"),
            priority = obj.optionalString("priority")
                ?.let { runCatching { Priority.valueOf(it) }.getOrNull() }
                ?: Priority.NONE,
            tags = tags,
            recurrenceRule = recurrenceRule,
            reminderEnabled = obj.optionalBoolean("reminderEnabled") ?: false,
            reminderUrgent = obj.optionalBoolean("reminderUrgent") ?: false,
            isCompleted = obj.optionalBoolean("isCompleted") ?: false,
            completedAtEpochMs = obj.optionalLong("completedAtEpochMs"),
            createdAtEpochMs = obj.optionalLong("createdAtEpochMs") ?: 0L,
            sortOrder = obj.optionalInt("sortOrder") ?: index,
            subtasks = subtasks
        )
    }

    private fun parseLocalDate(raw: String): LocalDate =
        runCatching { LocalDate.parse(raw) }.getOrElse {
            throw BackupFormatException("Data inválida no backup: $raw")
        }

    private fun parseLocalTime(raw: String): LocalTime =
        runCatching { LocalTime.parse(raw) }.getOrElse {
            throw BackupFormatException("Horário inválido no backup: $raw")
        }

    private fun quoteNullable(value: String?): String =
        if (value == null) "null" else quote(value)

    private fun quote(value: String): String {
        val sb = StringBuilder(value.length + 2)
        sb.append('"')
        for (ch in value) {
            when (ch) {
                '"' -> sb.append("\\\"")
                '\\' -> sb.append("\\\\")
                '\b' -> sb.append("\\b")
                '\u000C' -> sb.append("\\f")
                '\n' -> sb.append("\\n")
                '\r' -> sb.append("\\r")
                '\t' -> sb.append("\\t")
                else -> if (ch.code < 0x20) {
                    sb.append("\\u%04x".format(ch.code))
                } else {
                    sb.append(ch)
                }
            }
        }
        sb.append('"')
        return sb.toString()
    }

    private fun Map<*, *>.requireInt(key: String): Int {
        val value = this[key] as? Number
            ?: throw BackupFormatException("Campo numérico obrigatório ausente: $key")
        return value.toInt()
    }

    private fun Map<*, *>.requireArray(key: String): List<*> =
        this[key] as? List<*>
            ?: throw BackupFormatException("Lista obrigatória ausente: $key")

    private fun Map<*, *>.requireNonBlankString(key: String, context: String): String {
        val raw = this[key] as? String
        if (raw.isNullOrBlank()) {
            throw BackupFormatException("Campo obrigatório '$key' ausente ou vazio em $context.")
        }
        return raw
    }

    private fun Map<*, *>.optionalString(key: String): String? =
        this[key] as? String

    private fun Map<*, *>.optionalInt(key: String): Int? =
        (this[key] as? Number)?.toInt()

    private fun Map<*, *>.optionalLong(key: String): Long? =
        (this[key] as? Number)?.toLong()

    private fun Map<*, *>.optionalBoolean(key: String): Boolean? =
        this[key] as? Boolean

    /**
     * Parser JSON RFC 8259 minimalista, sem estado externo e 100% JVM puro.
     */
    private class JsonParser(private val input: String) {
        private var pos: Int = 0

        fun parseRootObject(): Map<String, Any?> {
            skipWhitespace()
            val value = parseValue()
            skipWhitespace()
            if (pos != input.length) {
                throw BackupFormatException("Conteúdo inesperado após o fim do JSON na posição $pos.")
            }
            @Suppress("UNCHECKED_CAST")
            return value as? Map<String, Any?>
                ?: throw BackupFormatException("O backup precisa ser um objeto JSON válido.")
        }

        private fun parseValue(): Any? {
            skipWhitespace()
            if (pos >= input.length) {
                throw BackupFormatException("Fim inesperado do arquivo JSON.")
            }
            return when (val ch = input[pos]) {
                '{' -> parseObject()
                '[' -> parseArray()
                '"' -> parseString()
                't' -> parseLiteral("true", true)
                'f' -> parseLiteral("false", false)
                'n' -> parseLiteral("null", null)
                '-', in '0'..'9' -> parseNumber()
                else -> throw BackupFormatException("Caractere inesperado '$ch' na posição $pos.")
            }
        }

        private fun parseObject(): Map<String, Any?> {
            expect('{')
            skipWhitespace()
            val result = LinkedHashMap<String, Any?>()
            if (peek() == '}') {
                pos++
                return result
            }
            while (true) {
                skipWhitespace()
                if (peek() != '"') {
                    throw BackupFormatException("Esperada chave de texto na posição $pos.")
                }
                val key = parseString()
                skipWhitespace()
                expect(':')
                val value = parseValue()
                result[key] = value
                skipWhitespace()
                when (peek()) {
                    ',' -> pos++
                    '}' -> {
                        pos++
                        return result
                    }
                    else -> throw BackupFormatException("Esperado ',' ou '}' no objeto na posição $pos.")
                }
            }
        }

        private fun parseArray(): List<Any?> {
            expect('[')
            skipWhitespace()
            val result = ArrayList<Any?>()
            if (peek() == ']') {
                pos++
                return result
            }
            while (true) {
                result.add(parseValue())
                skipWhitespace()
                when (peek()) {
                    ',' -> pos++
                    ']' -> {
                        pos++
                        return result
                    }
                    else -> throw BackupFormatException("Esperado ',' ou ']' na lista na posição $pos.")
                }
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
                        if (pos >= input.length) {
                            throw BackupFormatException("Sequência de escape incompleta no texto.")
                        }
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
                                if (pos + 4 > input.length) {
                                    throw BackupFormatException("Escape unicode incompleto na posição $pos.")
                                }
                                val hex = input.substring(pos, pos + 4)
                                val code = hex.toIntOrNull(16)
                                    ?: throw BackupFormatException("Escape unicode inválido: \\u$hex")
                                sb.append(code.toChar())
                                pos += 4
                            }
                            else -> throw BackupFormatException("Escape desconhecido '\\$esc'.")
                        }
                    }
                    else -> {
                        if (ch.code < 0x20) {
                            throw BackupFormatException("Caractere de controle não escapado na posição $pos.")
                        }
                        sb.append(ch)
                    }
                }
            }
            throw BackupFormatException("Texto JSON sem aspas de fechamento.")
        }

        private fun parseNumber(): Number {
            val start = pos
            if (peek() == '-') pos++
            var hasDigits = false
            while (pos < input.length && input[pos] in '0'..'9') {
                pos++
                hasDigits = true
            }
            if (!hasDigits) {
                throw BackupFormatException("Número inválido na posição $start.")
            }
            var isFloating = false
            if (peek() == '.') {
                isFloating = true
                pos++
                var fracDigits = false
                while (pos < input.length && input[pos] in '0'..'9') {
                    pos++
                    fracDigits = true
                }
                if (!fracDigits) {
                    throw BackupFormatException("Número decimal inválido na posição $start.")
                }
            }
            if (peek() == 'e' || peek() == 'E') {
                isFloating = true
                pos++
                if (peek() == '+' || peek() == '-') pos++
                var expDigits = false
                while (pos < input.length && input[pos] in '0'..'9') {
                    pos++
                    expDigits = true
                }
                if (!expDigits) {
                    throw BackupFormatException("Expoente inválido na posição $start.")
                }
            }
            val token = input.substring(start, pos)
            return if (isFloating) {
                token.toDoubleOrNull() ?: throw BackupFormatException("Número inválido: $token")
            } else {
                token.toLongOrNull() ?: throw BackupFormatException("Número inteiro inválido: $token")
            }
        }

        private fun parseLiteral(expected: String, result: Any?): Any? {
            if (!input.startsWith(expected, startIndex = pos)) {
                throw BackupFormatException("Literal inválido na posição $pos.")
            }
            pos += expected.length
            return result
        }

        private fun expect(ch: Char) {
            if (pos >= input.length || input[pos] != ch) {
                throw BackupFormatException("Esperado '$ch' na posição $pos.")
            }
            pos++
        }

        private fun peek(): Char? = if (pos < input.length) input[pos] else null

        private fun skipWhitespace() {
            while (pos < input.length && input[pos] in charArrayOf(' ', '\n', '\r', '\t')) {
                pos++
            }
        }
    }
}
