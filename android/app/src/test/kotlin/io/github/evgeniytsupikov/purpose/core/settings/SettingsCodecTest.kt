package io.github.evgeniytsupikov.purpose.core.settings

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SettingsCodecTest {

    private val custom = PurposeSettings(
        enabled = false,
        trackedPackages = setOf("a.b", "c.d"),
        entryMinutes = listOf(2, 10),
        extensionMinutes = listOf(3),
        skipEnabled = false,
        skipMinutes = 7,
        pauseThresholdMinutes = 9,
        ignoreRepeatMinutes = 4,
        ignoresBeforeKick = 3,
    )

    @Test
    fun `defaults are valid and track Instagram and YouTube`() {
        assertTrue(PurposeSettings.DEFAULT.isValid())
        assertEquals(
            setOf(PurposeSettings.INSTAGRAM, PurposeSettings.YOUTUBE),
            PurposeSettings.DEFAULT.trackedPackages,
        )
    }

    @Test
    fun `round trip keeps every field`() {
        assertEquals(custom, SettingsCodec.fromMap(SettingsCodec.toMap(custom)))
    }

    @Test
    fun `numbers may come as Long or whole Double`() {
        val map = SettingsCodec.toMap(custom).toMutableMap()
        map["skipMinutes"] = 7L
        map["entryMinutes"] = listOf(2.0, 10L)
        assertEquals(custom, SettingsCodec.fromMap(map))
    }

    @Test
    fun `a missing or wrongly typed field is refused`() {
        val map = SettingsCodec.toMap(custom)
        assertNull(SettingsCodec.fromMap(map - "ignoresBeforeKick"))
        assertNull(SettingsCodec.fromMap(map + ("skipMinutes" to "7")))
        assertNull(SettingsCodec.fromMap(map + ("entryMinutes" to listOf(2.5))))
        assertNull(SettingsCodec.fromMap(map + ("trackedPackages" to listOf(""))))
    }

    @Test
    fun `out-of-range values are refused`() {
        val map = SettingsCodec.toMap(custom)
        assertNull(SettingsCodec.fromMap(map + ("entryMinutes" to emptyList<Int>())))
        assertNull(SettingsCodec.fromMap(map + ("entryMinutes" to listOf(0))))
        assertNull(SettingsCodec.fromMap(map + ("extensionMinutes" to List(PurposeSettings.MAX_BUTTONS + 1) { 1 })))
        assertNull(SettingsCodec.fromMap(map + ("skipMinutes" to PurposeSettings.MAX_MINUTES + 1)))
        assertNull(SettingsCodec.fromMap(map + ("pauseThresholdMinutes" to 0)))
        assertNull(SettingsCodec.fromMap(map + ("ignoresBeforeKick" to PurposeSettings.MAX_IGNORES + 1)))
    }

    @Test
    fun `no tracked apps is allowed`() {
        val none = custom.copy(trackedPackages = emptySet())
        assertTrue(none.isValid())
        assertEquals(none, SettingsCodec.fromMap(SettingsCodec.toMap(none)))
    }

    @Test
    fun `isValid checks the limits`() {
        assertFalse(custom.copy(ignoreRepeatMinutes = PurposeSettings.MAX_THRESHOLD_MINUTES + 1).isValid())
        assertTrue(custom.copy(ignoreRepeatMinutes = PurposeSettings.MAX_THRESHOLD_MINUTES).isValid())
    }
}
