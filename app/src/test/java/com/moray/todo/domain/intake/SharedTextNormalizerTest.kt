package com.moray.todo.domain.intake

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SharedTextNormalizerTest {

    @Test
    fun `returns null when both text and subject are null or blank`() {
        assertNull(SharedTextNormalizer.normalize(null, null))
        assertNull(SharedTextNormalizer.normalize("   \n\t  ", "   "))
        assertNull(SharedTextNormalizer.normalize("\u200B\uFEFF  ", "\u200D"))
    }

    @Test
    fun `collapses multiline whitespace and strips zero-width characters`() {
        val raw = "  \uFEFFLer artigo\r\n\r\n   sobre   Material 3\tExpressive\u200B  "
        assertEquals(
            "Ler artigo sobre Material 3 Expressive",
            SharedTextNormalizer.normalize(raw)
        )
    }

    @Test
    fun `combines subject and url text without losing either part`() {
        val result = SharedTextNormalizer.normalize(
            text = "https://developer.android.com/jetpack/compose",
            subject = "Guia Jetpack Compose"
        )
        assertEquals(
            "Guia Jetpack Compose — https://developer.android.com/jetpack/compose",
            result
        )
    }

    @Test
    fun `avoids duplicating subject when text already contains it`() {
        val result = SharedTextNormalizer.normalize(
            text = "Guia Jetpack Compose https://developer.android.com/jetpack/compose",
            subject = "guia jetpack compose"
        )
        assertEquals(
            "Guia Jetpack Compose https://developer.android.com/jetpack/compose",
            result
        )
    }

    @Test
    fun `falls back to subject when text is blank`() {
        assertEquals(
            "Resumo da reunião de sexta",
            SharedTextNormalizer.normalize(text = "  ", subject = "  Resumo da reunião de sexta  ")
        )
    }

    @Test
    fun `truncates very long shared payloads cleanly with ellipsis`() {
        val longText = "a".repeat(400)
        val normalized = SharedTextNormalizer.normalize(longText, maxLength = 50)
        assertEquals(50, normalized!!.length)
        assertTrue(normalized.endsWith("…"))
    }
}
