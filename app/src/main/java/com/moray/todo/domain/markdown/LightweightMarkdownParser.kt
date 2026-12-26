package com.moray.todo.domain.markdown

import androidx.compose.runtime.Immutable

@Immutable
sealed interface MarkdownBlock {
    @Immutable
    data class Paragraph(val spans: List<MarkdownSpan>) : MarkdownBlock

    @Immutable
    data class BulletItem(val spans: List<MarkdownSpan>) : MarkdownBlock
}

@Immutable
sealed interface MarkdownSpan {
    @Immutable
    data class Text(val text: String) : MarkdownSpan

    @Immutable
    data class Bold(val text: String) : MarkdownSpan

    @Immutable
    data class Italic(val text: String) : MarkdownSpan

    @Immutable
    data class BoldItalic(val text: String) : MarkdownSpan

    @Immutable
    data class Code(val text: String) : MarkdownSpan

    @Immutable
    data class Link(val label: String, val url: String) : MarkdownSpan
}

/**
 * Parser determinístico e leve de Markdown 100% Kotlin/JVM (zero dependências externas).
 * Suporta:
 * - Listas com marcador (`- `, `* `, `• `)
 * - **negrito**, *itálico*, _itálico_, ***negrito e itálico***, `código`
 * - Links Markdown `[texto](https://...)` e URLs automáticas `https://...` / `http://...`
 */
object LightweightMarkdownParser {

    private val bulletRegex = Regex("""^\s*[-*•]\s+(.+)$""")
    private val trailingUrlPunctuation = setOf('.', ',', ';', ':', '!', '?')

    fun parse(input: String): List<MarkdownBlock> {
        if (input.isBlank()) return emptyList()
        val normalized = input.replace("\r\n", "\n").replace('\r', '\n')
        val blocks = mutableListOf<MarkdownBlock>()

        normalized.split('\n').forEach { rawLine ->
            val trimmedEnd = rawLine.trimEnd()
            if (trimmedEnd.isBlank()) return@forEach

            val bulletMatch = bulletRegex.matchEntire(trimmedEnd)
            if (bulletMatch != null) {
                val content = bulletMatch.groupValues[1].trim()
                if (content.isNotEmpty()) {
                    blocks += MarkdownBlock.BulletItem(parseInline(content))
                }
            } else {
                blocks += MarkdownBlock.Paragraph(parseInline(trimmedEnd.trimStart()))
            }
        }
        return blocks
    }

    fun parseInline(line: String): List<MarkdownSpan> {
        if (line.isEmpty()) return emptyList()

        val spans = mutableListOf<MarkdownSpan>()
        val textBuffer = StringBuilder()

        fun flushText() {
            if (textBuffer.isNotEmpty()) {
                spans += MarkdownSpan.Text(textBuffer.toString())
                textBuffer.setLength(0)
            }
        }

        var i = 0
        val n = line.length
        while (i < n) {
            // 1. Markdown link: [label](url)
            if (line[i] == '[') {
                val parsedLink = tryParseMarkdownLink(line, i)
                if (parsedLink != null) {
                    flushText()
                    spans += parsedLink.span
                    i = parsedLink.nextIndex
                    continue
                }
            }

            // 2. Bare URL: https://... or http://...
            if (startsWithHttpScheme(line, i)) {
                val parsedUrl = tryParseBareUrl(line, i)
                if (parsedUrl != null) {
                    flushText()
                    spans += parsedUrl.span
                    i = parsedUrl.nextIndex
                    continue
                }
            }

            // 3. Inline code: `code`
            if (line[i] == '`') {
                val endIdx = line.indexOf('`', startIndex = i + 1)
                if (endIdx > i + 1) {
                    flushText()
                    spans += MarkdownSpan.Code(line.substring(i + 1, endIdx))
                    i = endIdx + 1
                    continue
                }
            }

            // 4. Bold + Italic: ***text***
            if (line.startsWith("***", startIndex = i)) {
                val endIdx = findClosingDelimiter(line, "***", i + 3)
                if (endIdx != -1) {
                    val inner = line.substring(i + 3, endIdx)
                    if (inner.isNotBlank()) {
                        flushText()
                        spans += MarkdownSpan.BoldItalic(inner)
                        i = endIdx + 3
                        continue
                    }
                }
            }

            // 5. Bold: **text**
            if (line.startsWith("**", startIndex = i)) {
                val endIdx = findClosingDelimiter(line, "**", i + 2)
                if (endIdx != -1) {
                    val inner = line.substring(i + 2, endIdx)
                    if (inner.isNotBlank()) {
                        flushText()
                        spans += MarkdownSpan.Bold(inner)
                        i = endIdx + 2
                        continue
                    }
                }
            }

            // 6. Italic: *text*
            if (line[i] == '*' && !line.startsWith("**", startIndex = i)) {
                if (i + 1 < n && !line[i + 1].isWhitespace()) {
                    val endIdx = findSingleItalicClosing(line, '*', i + 1)
                    if (endIdx != -1) {
                        val inner = line.substring(i + 1, endIdx)
                        if (inner.isNotBlank()) {
                            flushText()
                            spans += MarkdownSpan.Italic(inner)
                            i = endIdx + 1
                            continue
                        }
                    }
                }
            }

            // 7. Italic with underscore: _text_ (never triggers inside snake_case words)
            if (line[i] == '_' && (i == 0 || !line[i - 1].isLetterOrDigit())) {
                if (i + 1 < n && !line[i + 1].isWhitespace() && line[i + 1] != '_') {
                    val endIdx = findUnderscoreItalicClosing(line, i + 1)
                    if (endIdx != -1) {
                        val inner = line.substring(i + 1, endIdx)
                        if (inner.isNotBlank()) {
                            flushText()
                            spans += MarkdownSpan.Italic(inner)
                            i = endIdx + 1
                            continue
                        }
                    }
                }
            }

            textBuffer.append(line[i])
            i++
        }

        flushText()
        return spans
    }

    private data class ParsedMatch(val span: MarkdownSpan, val nextIndex: Int)

    private fun tryParseMarkdownLink(line: String, start: Int): ParsedMatch? {
        val closeBracket = line.indexOf(']', startIndex = start + 1)
        if (closeBracket == -1 || closeBracket + 1 >= line.length || line[closeBracket + 1] != '(') {
            return null
        }
        val closeParen = line.indexOf(')', startIndex = closeBracket + 2)
        if (closeParen == -1) return null

        val label = line.substring(start + 1, closeBracket).trim()
        val url = line.substring(closeBracket + 2, closeParen).trim()
        if (!isSafeUrl(url)) return null

        return ParsedMatch(
            span = MarkdownSpan.Link(label = label.ifEmpty { url }, url = url),
            nextIndex = closeParen + 1
        )
    }

    private fun startsWithHttpScheme(line: String, index: Int): Boolean {
        return line.regionMatches(index, "https://", 0, 8, ignoreCase = true) ||
            line.regionMatches(index, "http://", 0, 7, ignoreCase = true)
    }

    private fun tryParseBareUrl(line: String, start: Int): ParsedMatch? {
        var end = start
        while (end < line.length) {
            val ch = line[end]
            if (ch.isWhitespace() || ch == '<' || ch == '>' || ch == '"' || ch == '\'') break
            end++
        }
        var candidate = line.substring(start, end)
        while (candidate.isNotEmpty() && candidate.last() in trailingUrlPunctuation) {
            candidate = candidate.dropLast(1)
            end--
        }
        // Trim unmatched trailing ')' or ']'
        while (candidate.endsWith(')') && candidate.count { it == ')' } > candidate.count { it == '(' }) {
            candidate = candidate.dropLast(1)
            end--
        }
        while (candidate.endsWith(']') && candidate.count { it == ']' } > candidate.count { it == '[' }) {
            candidate = candidate.dropLast(1)
            end--
        }

        if (!isSafeUrl(candidate)) return null
        val hostPart = candidate.substringAfter("://")
        if (hostPart.isBlank() || hostPart.startsWith('/')) return null

        return ParsedMatch(
            span = MarkdownSpan.Link(label = candidate, url = candidate),
            nextIndex = end
        )
    }

    private fun isSafeUrl(url: String): Boolean {
        if (url.isBlank() || url.any { it.isWhitespace() }) return false
        val lower = url.lowercase()
        return lower.startsWith("https://") ||
            lower.startsWith("http://") ||
            lower.startsWith("mailto:")
    }

    private fun findClosingDelimiter(line: String, delimiter: String, searchFrom: Int): Int {
        var idx = line.indexOf(delimiter, startIndex = searchFrom)
        while (idx != -1) {
            if (idx > searchFrom && !line[idx - 1].isWhitespace()) {
                return idx
            }
            idx = line.indexOf(delimiter, startIndex = idx + 1)
        }
        return -1
    }

    private fun findSingleItalicClosing(line: String, marker: Char, searchFrom: Int): Int {
        var idx = searchFrom
        while (idx < line.length) {
            if (line[idx] == marker) {
                val isDouble = idx + 1 < line.length && line[idx + 1] == marker
                val prevIsMarker = idx > 0 && line[idx - 1] == marker
                if (!isDouble && !prevIsMarker && !line[idx - 1].isWhitespace()) {
                    return idx
                }
            }
            idx++
        }
        return -1
    }

    private fun findUnderscoreItalicClosing(line: String, searchFrom: Int): Int {
        var idx = searchFrom
        while (idx < line.length) {
            if (line[idx] == '_') {
                val validAfter = idx + 1 >= line.length || !line[idx + 1].isLetterOrDigit()
                if (validAfter && !line[idx - 1].isWhitespace()) {
                    return idx
                }
            }
            idx++
        }
        return -1
    }
}
