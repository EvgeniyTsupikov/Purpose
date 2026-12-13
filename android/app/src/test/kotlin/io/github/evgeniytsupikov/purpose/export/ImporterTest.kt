package io.github.evgeniytsupikov.purpose.export

import io.github.evgeniytsupikov.purpose.core.settings.PurposeSettings
import io.github.evgeniytsupikov.purpose.journal.EventType
import io.github.evgeniytsupikov.purpose.session.FakeEventLog
import io.github.evgeniytsupikov.purpose.session.FakeSessionStore
import io.github.evgeniytsupikov.purpose.session.Outcome
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ImporterTest {

    private val store = FakeSessionStore()
    private val events = FakeEventLog()
    private var settings = PurposeSettings(enabled = false)
    private val importer = Importer(store, events, { settings }, { settings = it; true })

    private fun session(id: String) = ImportedSession(
        id = id, appPackage = "p", appName = "P", intent = "x", plannedMinutes = 5,
        extensions = emptyList(), startedAt = 1, endedAt = 2, activeSeconds = 3,
        outcome = Outcome.DONE, skipped = false, ignoredCount = 0,
    )

    @Test
    fun `import is idempotent by id`() {
        val file = ExportFormat.Parsed(listOf(session("a"), session("b")), settings = null)
        assertEquals(Importer.Result(2, 0, false), importer.apply(file, at = 10))
        assertEquals(Importer.Result(0, 2, false), importer.apply(file, at = 11))
        assertEquals(2, store.rows.size)
        assertEquals(listOf(EventType.DATA_IMPORTED, EventType.DATA_IMPORTED), events.types)
    }

    @Test
    fun `an existing session is not overwritten`() {
        importer.apply(ExportFormat.Parsed(listOf(session("a")), null), at = 10)
        importer.apply(ExportFormat.Parsed(listOf(session("a").copy(intent = "changed")), null), at = 11)
        assertEquals("x", store.rows.getValue("a").intent)
    }

    @Test
    fun `settings are replaced but the master switch stays`() {
        val fromFile = PurposeSettings(enabled = true, skipMinutes = 9)
        val result = importer.apply(ExportFormat.Parsed(emptyList(), fromFile), at = 10)
        assertTrue(result.settingsApplied)
        assertEquals(9, settings.skipMinutes)
        assertFalse(settings.enabled)
    }
}
