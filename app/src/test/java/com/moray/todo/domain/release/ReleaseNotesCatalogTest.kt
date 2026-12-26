package com.moray.todo.domain.release

import com.moray.todo.BuildConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ReleaseNotesCatalogTest {

    @Test
    fun `catalog top entry matches BuildConfig version name as single source of truth`() {
        val currentVersion = BuildConfig.VERSION_NAME
        val currentEntry = ReleaseNotesCatalog.entryForVersion(currentVersion)

        assertNotNull("ReleaseNotesCatalog deve conter entrada para $currentVersion", currentEntry)
        assertEquals(
            "A entrada mais recente do catálogo deve corresponder a BuildConfig.VERSION_NAME",
            currentVersion,
            ReleaseNotesCatalog.entries.first().versionName
        )
        assertTrue(currentEntry!!.headline.isNotBlank())
        assertTrue(currentEntry.highlights.isNotEmpty())
        assertTrue(currentEntry.highlights.all { it.isNotBlank() })
    }

    @Test
    fun `catalog versions are unique and have valid ISO dates`() {
        val versions = ReleaseNotesCatalog.entries.map { it.versionName }
        assertEquals(versions.size, versions.distinct().size)

        val isoDateRegex = Regex("\\d{4}-\\d{2}-\\d{2}")
        ReleaseNotesCatalog.entries.forEach { entry ->
            assertTrue(
                "Data inválida em ${entry.versionName}: ${entry.releaseDate}",
                isoDateRegex.matches(entry.releaseDate)
            )
            assertTrue(entry.highlights.isNotEmpty())
        }
    }
}
