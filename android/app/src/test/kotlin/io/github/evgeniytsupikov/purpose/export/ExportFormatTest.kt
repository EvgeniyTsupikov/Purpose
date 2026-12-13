package io.github.evgeniytsupikov.purpose.export

import io.github.evgeniytsupikov.purpose.core.settings.PurposeSettings
import io.github.evgeniytsupikov.purpose.session.Outcome
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class ExportFormatTest {

    private fun session(id: String, outcome: String? = "done", planned: Long = 5) = mapOf(
        "id" to id,
        "appPackage" to "com.instagram.android",
        "appName" to "Instagram",
        "intent" to "Ответить Ане",
        "plannedMinutes" to planned,
        "extensions" to listOf(1, 5),
        "startedAt" to 1_700_000_000_000L,
        "endedAt" to 1_700_000_600_000L,
        "activeSeconds" to 420L,
        "outcome" to outcome,
        "skipped" to false,
        "ignoredCount" to 1L,
    )

    private val settings = PurposeSettings(trackedPackages = setOf("a.b"), entryMinutes = listOf(3, 7))

    private fun export(vararg sessions: Map<String, Any?>) =
        ExportFormat.build(sessions.toList(), settings, "0.6.0", "2026-12-13T02:00:00+01:00")

    @Test
    fun `the envelope follows the spec`() {
        val root = JSONObject(export(session("s1")))
        assertEquals("life-control-export", root.getString("format"))
        assertEquals(1, root.getInt("formatVersion"))
        assertEquals("purpose", root.getString("sourceApp"))
        assertEquals("0.6.0", root.getString("sourceAppVersion"))
        assertEquals("2026-12-13T02:00:00+01:00", root.getString("exportedAt"))
        assertEquals(1, root.getJSONObject("data").getJSONArray("sessions").length())
    }

    @Test
    fun `sessions and settings survive a round trip`() {
        val parsed = ExportFormat.parse(export(session("s1")))
        val s = parsed.sessions.single()
        assertEquals("s1", s.id)
        assertEquals("Ответить Ане", s.intent)
        assertEquals(listOf(1, 5), s.extensions)
        assertEquals(420L, s.activeSeconds)
        assertEquals(Outcome.DONE, s.outcome)
        assertEquals(1, s.ignoredCount)
        assertEquals(1_700_000_600_000L, s.endedAt)
        assertEquals(settings, parsed.settings)
    }

    @Test
    fun `a running session arrives as left`() {
        val s = ExportFormat.parse(export(session("s1", outcome = null))).sessions.single()
        assertEquals(Outcome.LEFT, s.outcome)
    }

    @Test
    fun `a test session (0 minutes) is accepted`() {
        assertEquals(0, ExportFormat.parse(export(session("t", planned = 0))).sessions.single().plannedMinutes)
    }

    @Test
    fun `duplicate ids inside the file keep the first`() {
        val parsed = ExportFormat.parse(export(session("s1"), session("s1", outcome = "left")))
        assertEquals(Outcome.DONE, parsed.sessions.single().outcome)
    }

    @Test
    fun `a file without settings leaves them alone`() {
        val root = JSONObject(export(session("s1")))
        root.getJSONObject("data").remove("settings")
        assertNull(ExportFormat.parse(root.toString()).settings)
    }

    @Test
    fun `foreign or broken files are refused with a message`() {
        fun refused(text: String) = assertThrows(ExportFormat.ImportException::class.java) { ExportFormat.parse(text) }
        refused("not json")
        refused("""{"format":"captains-journal-shared-preferences","version":1,"data":{}}""")
        refused(JSONObject(export()).put("formatVersion", 2).toString())
        val badOutcome = JSONObject(export(session("s1", outcome = "won")))
        assertTrue(refused(badOutcome.toString()).message!!.contains("№1"))
        val badSettings = JSONObject(export(session("s1")))
        badSettings.getJSONObject("data").getJSONObject("settings").put("ignoresBeforeKick", 0)
        refused(badSettings.toString())
    }
}
