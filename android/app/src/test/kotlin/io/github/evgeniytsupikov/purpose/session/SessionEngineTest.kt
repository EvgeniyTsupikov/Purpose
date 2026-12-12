package io.github.evgeniytsupikov.purpose.session

import io.github.evgeniytsupikov.purpose.check.CheckResult
import io.github.evgeniytsupikov.purpose.core.settings.PurposeSettings
import io.github.evgeniytsupikov.purpose.entry.EntryResult
import io.github.evgeniytsupikov.purpose.journal.EventType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SessionEngineTest {

    private val time = FakeTime()
    private val host = FakeHost()
    private val filter = FakeFilter().apply {
        transient += KEYBOARD
        launcherPanels += LAUNCHER
    }
    private val store = FakeSessionStore()
    private val events = FakeEventLog()
    private var settings = PurposeSettings(trackedPackages = setOf(APP))
    private var engine = SessionEngine(
        host = host,
        filter = filter,
        recorder = SessionRecorder(store, events),
        settings = { settings },
        clock = time,
        timer = time,
    )

    private fun open(pkg: String) = engine.onWindowChanged(pkg, "SomeActivity")

    /** Open the tracked app and start a session for [minutes]. */
    private fun startSession(minutes: Int = 5) {
        open(APP)
        engine.onEntryResult(APP, EntryResult.Start("task", minutes))
    }

    // --- the Entry screen ---

    @Test
    fun `tracked app shows Entry screen`() {
        open(APP)
        assertEquals(listOf("showEntry:$APP"), host.calls)
        assertEquals(listOf(EventType.WHY_SHOWN), events.types)
    }

    @Test
    fun `untracked app shows nothing`() {
        open(OTHER)
        assertTrue(host.calls.isEmpty())
    }

    @Test
    fun `transient windows are ignored`() {
        open(APP)
        open(KEYBOARD)
        assertEquals(listOf("showEntry:$APP"), host.calls)
    }

    @Test
    fun `home-screen panel is ignored while Entry screen is open`() {
        open(APP)
        open(LAUNCHER)
        assertEquals(listOf("showEntry:$APP"), host.calls)
    }

    @Test
    fun `home-screen panel without Entry screen means leaving`() {
        startSession()
        open(LAUNCHER)
        assertTrue(store.only.endedAt != null) // progress saved on pause
        assertTrue(EventType.APP_LEFT in events.types)
    }

    @Test
    fun `leaving the app closes Entry screen`() {
        open(APP)
        open(OTHER)
        assertEquals(listOf("showEntry:$APP", "hideEntry"), host.calls)
    }

    @Test
    fun `Back on Entry screen goes home without a session`() {
        open(APP)
        engine.onEntryResult(APP, EntryResult.Back)
        assertEquals("home", host.calls.last())
        assertTrue(store.rows.isEmpty())
        assertEquals(EventType.WHY_BACK, events.types.last())
    }

    @Test
    fun `stale answer is ignored`() {
        open(APP)
        open(OTHER)
        engine.onEntryResult(APP, EntryResult.Start("task", 5))
        assertTrue(store.rows.isEmpty())
    }

    @Test
    fun `leaving Entry screen without an answer shows it again next time`() {
        open(APP)
        engine.onEntryResult(APP, EntryResult.Left)
        open(APP)
        assertEquals(listOf("showEntry:$APP", "showEntry:$APP"), host.calls)
    }

    @Test
    fun `skip starts a session for skipMinutes`() {
        open(APP)
        engine.onEntryResult(APP, EntryResult.Skip)
        assertEquals(SessionEngine.SKIPPED_INTENT, store.only.intent)
        assertTrue(store.only.skipped)
        assertEquals(settings.skipMinutes * 60_000L, time.pendingInMs)
    }

    // --- Timer and pause ---

    @Test
    fun `Check screen appears when active time runs out`() {
        startSession(minutes = 5)
        time.advance(5 * 60_000L - 1)
        assertFalse(host.calls.any { it.startsWith("showCheck") })
        time.advance(1)
        assertEquals("showCheck:$APP", host.calls.last())
    }

    @Test
    fun `time away does not count`() {
        startSession(minutes = 5)
        time.advance(2 * 60_000L)
        open(OTHER)
        time.advance(4 * 60_000L) // away, within N = 5 min
        open(APP)
        assertEquals(3 * 60_000L, time.pendingInMs)
        assertEquals(1, host.calls.count { it.startsWith("showEntry") })
    }

    @Test
    fun `away longer than N closes the session as left`() {
        startSession()
        open(OTHER)
        time.advance(settings.pauseThresholdMinutes * 60_000L + 1)
        open(APP)
        assertEquals(Outcome.LEFT, store.only.outcome)
        assertEquals(2, host.calls.count { it == "showEntry:$APP" })
    }

    @Test
    fun `test session checks after 5 seconds`() {
        open(APP)
        engine.onEntryResult(APP, EntryResult.Test)
        assertEquals(SessionEngine.TEST_MS, time.pendingInMs)
        time.advance(SessionEngine.TEST_MS)
        assertEquals("showCheck:$APP", host.calls.last())
    }

    // --- the Check screen ---

    @Test
    fun `done ends the session and goes home`() {
        startSession()
        time.advance(5 * 60_000L)
        host.answerCheck(CheckResult.Done)
        assertEquals(Outcome.DONE, store.only.outcome)
        assertEquals(300, store.only.activeSeconds)
        assertEquals(listOf("hideCheck", "home"), host.calls.takeLast(2))
    }

    @Test
    fun `distracted ends the session and goes home`() {
        startSession()
        time.advance(5 * 60_000L)
        host.answerCheck(CheckResult.Distracted)
        assertEquals(Outcome.DISTRACTED, store.only.outcome)
        assertEquals("home", host.calls.last())
    }

    @Test
    fun `extend adds minutes and reschedules`() {
        startSession()
        time.advance(5 * 60_000L)
        host.answerCheck(CheckResult.Extend(1))
        assertEquals(listOf(1), store.only.extensions)
        assertEquals(60_000L, time.pendingInMs)
        assertNull(store.only.outcome)
    }

    @Test
    fun `ignoring repeats after M and kicks after K`() {
        startSession()
        time.advance(5 * 60_000L)
        host.answerCheck(CheckResult.Ignored)
        assertEquals(settings.ignoreRepeatMinutes * 60_000L, time.pendingInMs)
        assertEquals(1, store.only.ignoredCount)

        time.advance(settings.ignoreRepeatMinutes * 60_000L)
        host.answerCheck(CheckResult.Ignored)
        assertEquals(Outcome.KICKED, store.only.outcome)
        assertEquals("home", host.calls.last())
    }

    @Test
    fun `extend resets the ignore count`() {
        startSession()
        time.advance(5 * 60_000L)
        host.answerCheck(CheckResult.Ignored)
        time.advance(60_000L)
        host.answerCheck(CheckResult.Extend(5))
        assertEquals(0, store.only.ignoredCount)
        time.advance(5 * 60_000L)
        host.answerCheck(CheckResult.Ignored)
        assertNull(store.only.outcome) // one ignore again, not two
    }

    @Test
    fun `test session repeats after 5 seconds when ignored`() {
        open(APP)
        engine.onEntryResult(APP, EntryResult.Test)
        time.advance(SessionEngine.TEST_MS)
        host.answerCheck(CheckResult.Ignored)
        assertEquals(SessionEngine.TEST_MS, time.pendingInMs)
    }

    @Test
    fun `leaving the app hides Check screen`() {
        startSession()
        time.advance(5 * 60_000L)
        open(OTHER)
        assertTrue("hideCheck" in host.calls)
    }

    // --- Restore after a service restart ---

    /** The process dies without release(); a new engine starts on the same journal. */
    private fun restart(): Pair<Int, Int> {
        time.cancel()
        engine = SessionEngine(host, filter, SessionRecorder(store, events), { settings }, time, time)
        return engine.restore(store.openSessions())
    }

    @Test
    fun `a paused session continues after a restart within N`() {
        startSession(minutes = 5)
        time.advance(2 * 60_000L)
        open(OTHER)
        time.advance(60_000L)
        assertEquals(1 to 0, restart())
        open(APP)
        assertEquals(1, host.calls.count { it.startsWith("showEntry") })
        assertEquals(3 * 60_000L, time.pendingInMs)
        assertEquals(EventType.APP_RETURNED, events.types.last())
        assertNull(store.only.outcome)
    }

    @Test
    fun `a session away longer than N is closed as left after a restart`() {
        startSession()
        time.advance(60_000L)
        open(OTHER)
        val lastSeen = store.only.endedAt
        time.advance(settings.pauseThresholdMinutes * 60_000L + 1)
        assertEquals(0 to 1, restart())
        assertEquals(Outcome.LEFT, store.only.outcome)
        assertEquals(lastSeen, store.only.endedAt)
        assertEquals(60L, store.only.activeSeconds)
        open(APP)
        assertEquals("showEntry:$APP", host.calls.last())
    }

    @Test
    fun `a session never paused restarts from its start`() {
        startSession(minutes = 5)
        time.advance(60_000L) // the active minute was never saved
        restart()
        open(APP)
        assertEquals(5 * 60_000L, time.pendingInMs)
    }

    @Test
    fun `extensions and ignores survive a restart`() {
        startSession(minutes = 5)
        time.advance(5 * 60_000L)
        host.answerCheck(CheckResult.Extend(5))
        time.advance(60_000L)
        open(OTHER)
        restart()
        open(APP)
        assertEquals(4 * 60_000L, time.pendingInMs)
        assertEquals(listOf(5), store.only.extensions)
    }

    @Test
    fun `a test session is closed on restart`() {
        open(APP)
        engine.onEntryResult(APP, EntryResult.Test)
        open(OTHER)
        assertEquals(0 to 1, restart())
        assertEquals(Outcome.LEFT, store.only.outcome)
    }

    @Test
    fun `restart with nothing open restores nothing`() {
        assertEquals(0 to 0, restart())
    }

    // --- Master switch ---

    private fun switchOff() {
        settings = settings.copy(enabled = false)
        engine.onDisabled()
    }

    @Test
    fun `switched off - tracked app shows nothing`() {
        switchOff()
        open(APP)
        assertTrue(host.calls.isEmpty())
        assertTrue(events.types.isEmpty())
    }

    @Test
    fun `switching off pauses the session and hides the Check screen`() {
        startSession(minutes = 5)
        time.advance(5 * 60_000L)
        assertEquals("showCheck:$APP", host.calls.last())
        switchOff()
        assertEquals("hideCheck", host.calls.last())
        assertNull(time.pendingInMs)
        assertTrue(EventType.APP_LEFT in events.types)
    }

    @Test
    fun `switching off closes the Entry screen`() {
        open(APP)
        switchOff()
        assertEquals(listOf("showEntry:$APP", "hideEntry"), host.calls)
    }

    @Test
    fun `the timer does not run while switched off`() {
        startSession(minutes = 5)
        time.advance(60_000L)
        switchOff()
        open(OTHER) // Purpose itself is on screen
        open(APP)
        time.advance(10 * 60_000L)
        assertFalse(host.calls.any { it.startsWith("showCheck") })
    }

    @Test
    fun `switched on again - the app asks again after N`() {
        startSession()
        switchOff()
        open(OTHER)
        time.advance(settings.pauseThresholdMinutes * 60_000L + 1)
        settings = settings.copy(enabled = true)
        open(APP)
        assertEquals(Outcome.LEFT, store.only.outcome)
        assertEquals("showEntry:$APP", host.calls.last())
    }

    @Test
    fun `switched on again within N - the session continues`() {
        startSession(minutes = 5)
        time.advance(60_000L)
        switchOff()
        open(OTHER)
        time.advance(60_000L)
        settings = settings.copy(enabled = true)
        open(APP)
        assertEquals(4 * 60_000L, time.pendingInMs)
        assertEquals(1, host.calls.count { it.startsWith("showEntry") })
    }

    // --- Screen off ---

    @Test
    fun `screen off stops the timer and unlocking resumes it`() {
        startSession(minutes = 5)
        time.advance(2 * 60_000L)
        engine.onScreenOff()
        assertNull(time.pendingInMs)
        time.advance(3 * 60_000L) // locked: does not count
        engine.onUnlocked()
        assertEquals(3 * 60_000L, time.pendingInMs)
        assertEquals(1, host.calls.count { it.startsWith("showEntry") })
    }

    @Test
    fun `Check screen never shows while the screen is off`() {
        startSession(minutes = 5)
        time.advance(5 * 60_000L - 1)
        engine.onScreenOff()
        time.advance(60_000L)
        assertFalse(host.calls.any { it.startsWith("showCheck") })
        engine.onUnlocked()
        time.advance(1)
        assertEquals("showCheck:$APP", host.calls.last())
    }

    @Test
    fun `screen off hides Check and unlocking shows it again`() {
        startSession(minutes = 5)
        time.advance(5 * 60_000L)
        engine.onScreenOff()
        assertEquals("hideCheck", host.calls.last())
        engine.onUnlocked()
        assertEquals("showCheck:$APP", host.calls.last())
        assertEquals(0, store.only.ignoredCount)
    }

    @Test
    fun `screen off closes the Entry screen and unlocking shows it again`() {
        open(APP)
        engine.onScreenOff()
        engine.onEntryResult(APP, EntryResult.Left) // the Activity stops; already closed
        engine.onUnlocked()
        assertEquals(listOf("showEntry:$APP", "hideEntry", "showEntry:$APP"), host.calls)
    }

    @Test
    fun `locked longer than N closes the session as left`() {
        startSession()
        engine.onScreenOff()
        time.advance(settings.pauseThresholdMinutes * 60_000L + 1)
        engine.onUnlocked()
        assertEquals(Outcome.LEFT, store.only.outcome)
        assertEquals("showEntry:$APP", host.calls.last())
    }

    @Test
    fun `a window event after unlocking wins over the remembered app`() {
        startSession()
        engine.onScreenOff()
        open(OTHER) // e.g. unlocked by tapping a notification
        engine.onUnlocked()
        assertEquals(1, host.calls.count { it.startsWith("showEntry") })
        assertNull(time.pendingInMs)
    }

    @Test
    fun `unlocking without a known app does nothing`() {
        engine.onScreenOff()
        engine.onUnlocked()
        assertTrue(host.calls.isEmpty())
    }

    // --- Reset and shutdown ---

    @Test
    fun `reset forgets the session`() {
        startSession()
        engine.resetSession(APP)
        assertEquals(Outcome.LEFT, store.only.outcome)
        assertEquals(EventType.SESSION_RESET, events.types.last())
        assertNull(time.pendingInMs)
    }

    @Test
    fun `release closes open sessions as left`() {
        startSession()
        engine.release()
        assertEquals(Outcome.LEFT, store.only.outcome)
        assertNull(time.pendingInMs)
    }

    private companion object {
        const val APP = "com.instagram.android"
        const val OTHER = "com.other.app"
        const val KEYBOARD = "com.keyboard"
        const val LAUNCHER = "com.launcher"
    }
}
