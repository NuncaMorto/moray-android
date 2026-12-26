package com.moray.todo.domain.markdown

import com.moray.todo.BuildConfig
import com.moray.todo.domain.release.ReleaseNotesCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LightweightMarkdownParserTest {

    @Test
    fun `parses bold, italic, bold italic and inline code spans`() {
        val blocks = LightweightMarkdownParser.parse(
            "Texto **negrito**, *itálico*, _sublinhado_, ***ambos*** e `código`."
        )
        assertEquals(1, blocks.size)
        val paragraph = blocks.first() as MarkdownBlock.Paragraph
        assertEquals(
            listOf(
                MarkdownSpan.Text("Texto "),
                MarkdownSpan.Bold("negrito"),
                MarkdownSpan.Text(", "),
                MarkdownSpan.Italic("itálico"),
                MarkdownSpan.Text(", "),
                MarkdownSpan.Italic("sublinhado"),
                MarkdownSpan.Text(", "),
                MarkdownSpan.BoldItalic("ambos"),
                MarkdownSpan.Text(" e "),
                MarkdownSpan.Code("código"),
                MarkdownSpan.Text(".")
            ),
            paragraph.spans
        )
    }

    @Test
    fun `parses bullet lists with hyphen, asterisk and bullet dot`() {
        val md = """
            Resumo da pauta:

            - Primeiro **item**
            * Segundo *item*
            • Terceiro item
        """.trimIndent()

        val blocks = LightweightMarkdownParser.parse(md)
        assertEquals(4, blocks.size)
        assertTrue(blocks[0] is MarkdownBlock.Paragraph)
        assertEquals(
            MarkdownBlock.BulletItem(
                listOf(MarkdownSpan.Text("Primeiro "), MarkdownSpan.Bold("item"))
            ),
            blocks[1]
        )
        assertEquals(
            MarkdownBlock.BulletItem(
                listOf(MarkdownSpan.Text("Segundo "), MarkdownSpan.Italic("item"))
            ),
            blocks[2]
        )
        assertEquals(
            MarkdownBlock.BulletItem(listOf(MarkdownSpan.Text("Terceiro item"))),
            blocks[3]
        )
    }

    @Test
    fun `parses markdown links and bare URLs while trimming trailing punctuation`() {
        val blocks = LightweightMarkdownParser.parse(
            "Veja [guia oficial](https://developer.android.com/jetpack/compose) ou acesse https://example.com/docs?id=42."
        )
        assertEquals(1, blocks.size)
        val paragraph = blocks.first() as MarkdownBlock.Paragraph
        assertEquals(
            listOf(
                MarkdownSpan.Text("Veja "),
                MarkdownSpan.Link("guia oficial", "https://developer.android.com/jetpack/compose"),
                MarkdownSpan.Text(" ou acesse "),
                MarkdownSpan.Link("https://example.com/docs?id=42", "https://example.com/docs?id=42"),
                MarkdownSpan.Text(".")
            ),
            paragraph.spans
        )
    }

    @Test
    fun `ignores unsafe link schemes and preserves snake_case identifiers`() {
        val blocks = LightweightMarkdownParser.parse(
            "Use var_name_ok e ignore [clique](javascript:alert(1)) sem quebrar **texto aberto"
        )
        assertEquals(1, blocks.size)
        val paragraph = blocks.first() as MarkdownBlock.Paragraph
        assertEquals(
            listOf(
                MarkdownSpan.Text("Use var_name_ok e ignore [clique](javascript:alert(1)) sem quebrar **texto aberto")
            ),
            paragraph.spans
        )
    }

    @Test
    fun `returns empty list for blank markdown`() {
        assertTrue(LightweightMarkdownParser.parse("   \r\n  \n ").isEmpty())
    }

    @Test
    fun `release notes catalog contains entry matching BuildConfig version name`() {
        val current = ReleaseNotesCatalog.entryForVersion(BuildConfig.VERSION_NAME)
        assertNotNull("ReleaseNotesCatalog deve conter entrada para BuildConfig.VERSION_NAME", current)
        assertTrue(current!!.highlights.isNotEmpty())
    }
}
