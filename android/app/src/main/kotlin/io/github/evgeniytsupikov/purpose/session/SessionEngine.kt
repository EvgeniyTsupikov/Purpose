package io.github.evgeniytsupikov.purpose.session

import io.github.evgeniytsupikov.purpose.check.CheckResult
import io.github.evgeniytsupikov.purpose.core.debug.DebugLog
import io.github.evgeniytsupikov.purpose.core.settings.PurposeSettings
import io.github.evgeniytsupikov.purpose.core.time.Clock
import io.github.evgeniytsupikov.purpose.core.time.OneShotTimer
import io.github.evgeniytsupikov.purpose.detection.WindowFilter
import io.github.evgeniytsupikov.purpose.entry.EntryResult
import io.github.evgeniytsupikov.purpose.journal.EventType
import java.util.UUID

/**
 * Session rules. Receives "package X is now on screen" and decides what to show:
 *
 * - the Entry screen when a tracked app opens without a session ([SessionHost.showEntry] → [onEntryResult]);
 * - a timer over **active** time (only while the app is on screen);
 * - pause: the app left the screen — the timer stops; back within N minutes — the same
 *   session continues, otherwise it is closed as `left`;
 * - the Check screen when active time reaches the limit: `done`, `distracted` or +minutes;
 * - ignoring the Check screen ("Back"): it repeats after M minutes, K times in a row — `kicked`;
 * - screen off counts as leaving the app; unlocking returns to the app that was on screen
 *   ([onScreenOff], [onUnlocked]);
 * - sessions survive a service restart within N ([restore]);
 * - the master switch off ([PurposeSettings.enabled], [onDisabled]): nothing is shown.
 *
 * Pure Kotlin (no Android imports) — covered by unit tests. All calls come on one thread.
 */
class SessionEngine(
    private val host: SessionHost,
    private val filter: WindowFilter,
    private val recorder: SessionRecorder,
    private val settings: () -> PurposeSettings,
    private val clock: Clock,
    private val timer: OneShotTimer,
) {
    private val sessions = HashMap<String, Session>()

    /** Package currently on screen (as far as the engine knows). */
    private var foreground: String? = null

    /** App the Entry screen is open for; null — closed. */
    private var entryFor: String? = null

    /** App the Check screen is shown over; null — hidden. */
    private var checkFor: String? = null

    /** Last app seen on screen; unlike [foreground] it survives the Entry screen's Left. */
    private var lastApp: String? = null

    /** App that was on screen when the screen went off; null — the screen is on. */
    private var screenOffApp: String? = null

    /**
     * Pick up sessions left open by a previous run of the service (killed process, app update,
     * reboot). The gap is measured in wall time from the last save: up to N — the session
     * continues paused (as if the user had left the app then), longer, a test session or a
     * clock that went backwards — closed as `left` at the last known moment.
     * Call once, before any window event. Returns (continued, closed).
     */
    fun restore(open: List<OpenSession>): Pair<Int, Int> {
        val now = clock.elapsedMs()
        val wall = clock.wallMs()
        val thresholdMs = settings().pauseThresholdMs
        var continued = 0
        var closed = 0
        for (row in open) {
            val lastSeen = row.lastSeenAt ?: row.startedAt
            val gap = wall - lastSeen
            val duplicate = sessions[row.appPackage]
            if (row.intent == TEST_INTENT || gap < 0 || gap > thresholdMs) {
                recorder.closedOnRestore(row, lastSeen)
                closed++
                continue
            }
            if (duplicate != null) { // never expected: keep the newest (rows come oldest first)
                closeQuietly(duplicate, Outcome.LEFT, duplicate.leftAtWall ?: wall)
                continued--
                closed++
            }
            val session = Session(
                id = row.id,
                packageName = row.appPackage,
                appName = row.appName,
                intent = row.intent,
                test = false,
                checkDueActiveMs = (row.plannedMinutes + row.extensions.sum()) * MINUTE_MS,
                resumedAt = null,
            )
            session.restorePaused(row.activeSeconds * 1000, leftAt = now - gap, leftAtWall = lastSeen)
            session.ignoredCount = row.ignoredCount
            sessions[row.appPackage] = session
            continued++
        }
        log("restored: $continued continue, $closed closed")
        return continued to closed
    }

    fun onWindowChanged(packageName: String, className: String?) {
        if (filter.isTransient(packageName, className)) return
        if (entryFor != null && filter.isLauncherPanel(packageName, className)) {
            // While the Entry screen is open, home-screen panels are the task-switch animation, not
            // leaving. Real leaving is reported by the Entry screen itself (EntryResult.Left).
            log("Entry screen is open: home-screen panel ignored")
            return
        }
        if (packageName == foreground) return
        onAppOnScreen(packageName)
    }

    /**
     * The screen went off: like leaving the app — sessions pause (the timer stops) and the
     * Entry and Check screens close. They come back on [onUnlocked] if still due.
     */
    fun onScreenOff() {
        if (screenOffApp == null) screenOffApp = lastApp ?: NOTHING
        log("screen off (on screen: $lastApp)")
        suspendAll()
    }

    /**
     * Purpose was switched off (master switch): like leaving the app — sessions pause and the
     * Entry and Check screens close. While off, [onAppOnScreen] shows nothing; a paused session
     * continues if the user comes back within N after switching on again.
     */
    fun onDisabled() {
        log("Purpose switched off")
        suspendAll()
    }

    /** Pause every session, close the Entry and Check screens, forget what is on screen. */
    private fun suspendAll() {
        val now = clock.elapsedMs()
        for (session in sessions.values) if (!session.isPaused) pause(session, now)
        if (entryFor != null) {
            entryFor = null
            host.hideEntry()
        }
        if (checkFor != null) hideCheck()
        foreground = null
    }

    /**
     * The user is back (unlocked, or the screen turned on without a lock screen).
     * A window event may not come after unlocking, so return to the app that was on
     * screen — unless an event has already said what is there now.
     */
    fun onUnlocked() {
        val app = screenOffApp ?: return
        screenOffApp = null
        if (foreground != null || app == NOTHING) return
        log("unlocked: back to $app")
        onAppOnScreen(app)
    }

    /** [packageName] is now on screen (a real app change, already filtered). */
    private fun onAppOnScreen(packageName: String) {
        log("on screen: $packageName (was: $foreground)")
        foreground = packageName
        lastApp = packageName

        val now = clock.elapsedMs()
        val s = settings()
        pauseOthers(packageName, now, s)

        if (entryFor != null && entryFor != packageName) {
            entryFor = null
            host.hideEntry()
        }
        if (checkFor != null && checkFor != packageName) hideCheck()

        if (!s.enabled || packageName !in s.trackedPackages) return

        val existing = sessions[packageName]
        if (existing != null) {
            val leftAt = existing.leftAt ?: return
            if (now - leftAt <= s.pauseThresholdMs) {
                resume(existing, now)
                return
            }
            end(existing, Outcome.LEFT, existing.leftAtWall ?: clock.wallMs())
        }
        showEntry(packageName, s)
    }

    /** Answer from the Entry screen. A stale one (the user has already left) is ignored. */
    fun onEntryResult(packageName: String, result: EntryResult) {
        if (entryFor != packageName) {
            log("Entry screen → ${result.name}: stale, ignored")
            return
        }
        entryFor = null
        log("Entry screen → ${result.name}")
        val s = settings()
        val appName = host.appName(packageName)
        when (result) {
            is EntryResult.Start ->
                start(packageName, appName, result.intent, result.minutes, EventType.SESSION_STARTED)
            EntryResult.Skip -> start(packageName, appName, SKIPPED_INTENT, s.skipMinutes, EventType.SESSION_SKIPPED)
            EntryResult.Test -> start(packageName, appName, TEST_INTENT, 0, EventType.SESSION_TEST)
            EntryResult.Back -> {
                recorder.entryBack(packageName, appName, clock.wallMs())
                host.goHome()
            }
            // Left without answering: the app's next appearance shows the Entry screen again.
            EntryResult.Left -> if (foreground == packageName) foreground = null
        }
    }

    /** Forget the app's session, so the Entry screen shows next time (Flutter "Open Instagram"). */
    fun resetSession(packageName: String) {
        val session = sessions.remove(packageName) ?: return
        timer.cancel()
        val wall = clock.wallMs()
        recorder.reset(session, session.leftAtWall ?: wall, session.activeSeconds(clock.elapsedMs()), wall)
        log("session $packageName reset manually")
    }

    /** The service is stopping: remove windows, close open sessions. */
    fun release() {
        timer.cancel()
        if (entryFor != null) host.hideEntry()
        entryFor = null
        hideCheck()
        val now = clock.elapsedMs()
        for (session in sessions.values) {
            recorder.closedOnShutdown(session, session.leftAtWall ?: clock.wallMs(), session.activeSeconds(now))
        }
        sessions.clear()
        foreground = null
    }

    // --- Pause and timer ---

    /** Pause sessions of other apps; close those away longer than N. */
    private fun pauseOthers(packageName: String, now: Long, s: PurposeSettings) {
        val iterator = sessions.values.iterator()
        while (iterator.hasNext()) {
            val session = iterator.next()
            if (session.packageName == packageName) continue
            if (!session.isPaused) pause(session, now)
            if (now - session.leftAt!! > s.pauseThresholdMs) {
                closeQuietly(session, Outcome.LEFT, session.leftAtWall ?: clock.wallMs())
                iterator.remove()
            }
        }
    }

    private fun pause(session: Session, now: Long) {
        timer.cancel()
        session.pause(now, clock.wallMs())
        val active = session.activeSeconds(now)
        recorder.paused(session, active, clock.wallMs())
        log("paused ${session.packageName}, active $active s")
    }

    private fun resume(session: Session, now: Long) {
        val awayMs = session.resume(now)
        recorder.resumed(session, awayMs / 1000, clock.wallMs())
        log("session ${session.packageName} continues")
        scheduleCheck(session)
    }

    /** Schedule the Check screen for the moment active time reaches the limit. */
    private fun scheduleCheck(session: Session) {
        timer.cancel()
        val delay = session.checkDueActiveMs - session.activeMs(clock.elapsedMs())
        log("Check screen in ${delay / 1000} s")
        if (delay <= 0) showCheck(session) else timer.schedule(delay) { onCheckDue() }
    }

    private fun onCheckDue() {
        val session = foreground?.let { sessions[it] } ?: return
        if (session.isPaused) return
        showCheck(session)
    }

    // --- the Entry screen ---

    private fun showEntry(packageName: String, s: PurposeSettings) {
        if (entryFor == packageName) return
        val appName = host.appName(packageName)
        recorder.entryShown(packageName, appName, clock.wallMs())
        entryFor = packageName
        host.showEntry(packageName, appName, s.entryMinutes, s.skipEnabled)
    }

    private fun start(packageName: String, appName: String, intent: String, minutes: Int, type: String) {
        val test = type == EventType.SESSION_TEST
        val session = Session(
            id = UUID.randomUUID().toString(),
            packageName = packageName,
            appName = appName,
            intent = intent,
            test = test,
            checkDueActiveMs = if (test) TEST_MS else minutes * MINUTE_MS,
            resumedAt = clock.elapsedMs(),
        )
        recorder.started(session, minutes, type, clock.wallMs())
        sessions[packageName] = session
        if (foreground == packageName) scheduleCheck(session)
    }

    // --- the Check screen ---

    private fun showCheck(session: Session) {
        if (checkFor == session.packageName) return
        val s = settings()
        recorder.checkShown(session, clock.wallMs())
        checkFor = session.packageName
        host.showCheck(session.packageName, session.intent, s.extensionMinutes) { onCheckResult(session, it) }
    }

    private fun onCheckResult(session: Session, result: CheckResult) {
        hideCheck()
        log("Check screen → $result")
        val s = settings()
        val now = clock.elapsedMs()
        when (result) {
            CheckResult.Done -> finish(session, Outcome.DONE)
            CheckResult.Distracted -> finish(session, Outcome.DISTRACTED)
            is CheckResult.Extend -> {
                session.ignoredCount = 0
                session.checkDueActiveMs = session.activeMs(now) + result.minutes * MINUTE_MS
                recorder.extended(session, result.minutes, clock.wallMs())
                scheduleCheck(session)
            }
            CheckResult.Ignored -> {
                session.ignoredCount++
                recorder.ignored(session, s.ignoresBeforeKick, clock.wallMs())
                if (session.ignoredCount >= s.ignoresBeforeKick) {
                    finish(session, Outcome.KICKED)
                } else {
                    val repeatMs = if (session.test) TEST_MS else s.ignoreRepeatMinutes * MINUTE_MS
                    session.checkDueActiveMs = session.activeMs(now) + repeatMs
                    scheduleCheck(session)
                }
            }
        }
    }

    private fun hideCheck() {
        checkFor = null
        host.hideCheck()
    }

    // --- Ending ---

    /** Outcome from the Check screen: record it and go to the home screen. */
    private fun finish(session: Session, outcome: Outcome) {
        end(session, outcome, clock.wallMs())
        host.goHome()
    }

    private fun end(session: Session, outcome: Outcome, endedAt: Long) {
        closeQuietly(session, outcome, endedAt)
        sessions.remove(session.packageName)
    }

    /** Close without removing from [sessions] (the caller may be iterating it). */
    private fun closeQuietly(session: Session, outcome: Outcome, endedAt: Long) {
        if (foreground == session.packageName) timer.cancel()
        val active = session.activeSeconds(clock.elapsedMs())
        recorder.ended(session, outcome, endedAt, active)
        log("session ${session.packageName} closed: ${outcome.code}, active $active s")
    }

    private val PurposeSettings.pauseThresholdMs get() = pauseThresholdMinutes * MINUTE_MS

    private val EntryResult.name get() = this::class.simpleName

    private fun log(message: String) = DebugLog.add("engine", message)

    companion object {
        /** Stored as the session's task text (shown in the journal), hence Russian. */
        const val SKIPPED_INTENT = "— пропущено —"
        const val TEST_INTENT = "— тест (5 секунд) —"
        const val MINUTE_MS = 60_000L
        const val TEST_MS = 5_000L

        /** [screenOffApp] when nothing was known to be on screen. */
        private const val NOTHING = ""
    }
}
