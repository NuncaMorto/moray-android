package com.moray.todo.domain.intake

/**
 * Normaliza textos e links recebidos via compartilhamento nativo do Android (ACTION_SEND text/plain)
 * para pré-preencher a Captura Rápida de forma limpa, compacta e sem duplicar assunto + corpo.
 */
object SharedTextNormalizer {

    const val MAX_LENGTH: Int = 280

    private val invisibleCharsRegex = Regex("[\u200B\u200C\u200D\uFEFF]")
    private val whitespaceRegex = Regex("\\s+")

    fun normalize(
        text: String?,
        subject: String? = null,
        maxLength: Int = MAX_LENGTH
    ): String? {
        val cleanText = cleanSegment(text)
        val cleanSubject = cleanSegment(subject)

        val combined = when {
            cleanText.isEmpty() && cleanSubject.isEmpty() -> return null
            cleanSubject.isEmpty() -> cleanText
            cleanText.isEmpty() -> cleanSubject
            cleanText.contains(cleanSubject, ignoreCase = true) -> cleanText
            cleanSubject.contains(cleanText, ignoreCase = true) -> cleanSubject
            else -> "$cleanSubject — $cleanText"
        }

        if (maxLength <= 0) return ""
        if (combined.length <= maxLength) return combined
        if (maxLength == 1) return "…"

        return combined.take(maxLength - 1).trimEnd() + "…"
    }

    private fun cleanSegment(raw: String?): String {
        if (raw.isNullOrBlank()) return ""
        return raw
            .replace(invisibleCharsRegex, "")
            .replace(whitespaceRegex, " ")
            .trim()
    }
}
