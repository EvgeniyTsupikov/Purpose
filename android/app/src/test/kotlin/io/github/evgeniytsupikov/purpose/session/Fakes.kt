package io.github.evgeniytsupikov.purpose.session

import io.github.evgeniytsupikov.purpose.check.CheckResult
import io.github.evgeniytsupikov.purpose.core.time.Clock
import io.github.evgeniytsupikov.purpose.core.time.OneShotTimer
import io.github.evgeniytsupikov.purpose.detection.WindowFilter
import io.github.evgeniytsupikov.purpose.export.ImportedSession
import io.github.evgeniytsupikov.purpose.journal.EventLog

/** Manual time: [advance] moves both clocks and fires the timer when due. */
class FakeTime : Clock, OneShotTimer {
    var now = 1_000_000L
    private var dueAt: Long? = null
    private var action: (() -> Unit)? = null

    override fun elapsedMs() = now
    override fun wallMs() = now + WALL_OFFSET

    override fun schedule(delayMs: Long, action: () -> Unit) {
        dueAt = now + delayMs
        this.action = action
    }

    override fun cancel() {
        dueAt = null
        action = null
    }

    val pendingInMs: Long? get() = dueAt?.let { it - now }

    fun advance(ms: Long) {
        val due = dueAt
        if (due != null && now + ms >= due) {
            val rest = now + ms - due
            now = due
            val fire = action!!
            cancel()
            fire()
            advance(rest)
        } else {
            now += ms
        }
    }

    companion object {
        const val WALL_OFFSET = 1_700_000_000_000L
    }
}

class FakeHost : SessionHost {
    val calls = mutableListOf<String>()
    var checkCallback: ((CheckResult) -> Unit)? = null

    override fun goHome() {
        calls += "home"
    }

    override fun appName(packageName: String) = "App($packageName)"

    override fun showEntry(packageName: String, appName: String, minuteOptions: List<Int>, skipEnabled: Boolean) {
        calls += "showEntry:$packageName"
    }

    override fun hideEntry() {
        calls += "hideEntry"
    }

    override fun showCheck(
        packageName: String,
        intent: String,
        extensionMinutes: List<Int>,
        onResult: (CheckResult) -> Unit,
    ) {
        calls += "showCheck:$packageName"
        checkCallback = onResult
    }

    override fun hideCheck() {
        calls += "hideCheck"
    }

    /** Answer the currently shown the Check screen. */
    fun answerCheck(result: CheckResult) = checkCallback!!.invoke(result)
}

/** Window filter by explicit lists. */
class FakeFilter : WindowFilter {
    val transient = mutableSetOf<String>()
    val launcherPanels = mutableSetOf<String>()

    override fun isTransient(packageName: String, className: String?) = packageName in transient
    override fun isLauncherPanel(packageName: String, className: String?) = packageName in launcherPanels
}

class FakeSessionStore : SessionStore {
    data class Row(
        val id: String,
        val appPackage: String,
        val intent: String,
        val plannedMinutes: Int,
        val skipped: Boolean,
        var outcome: Outcome? = null,
        var activeSeconds: Long = 0,
        var endedAt: Long? = null,
        val extensions: MutableList<Int> = mutableListOf(),
        var ignoredCount: Int = 0,
        val appName: String = "",
        val startedAt: Long = 0,
    )

    val rows = linkedMapOf<String, Row>()

    override fun insert(
        id: String,
        appPackage: String,
        appName: String,
        intent: String,
        plannedMinutes: Int,
        skipped: Boolean,
        startedAt: Long,
    ) {
        rows[id] = Row(id, appPackage, intent, plannedMinutes, skipped, appName = appName, startedAt = startedAt)
    }

    override fun insertImported(session: ImportedSession): Boolean {
        if (session.id in rows) return false
        rows[session.id] = Row(
            session.id, session.appPackage, session.intent, session.plannedMinutes, session.skipped,
            outcome = session.outcome, activeSeconds = session.activeSeconds, endedAt = session.endedAt,
            extensions = session.extensions.toMutableList(), ignoredCount = session.ignoredCount,
            appName = session.appName, startedAt = session.startedAt,
        )
        return true
    }

    override fun updateProgress(id: String, activeSeconds: Long, lastSeenAt: Long) {
        rows.getValue(id).apply {
            this.activeSeconds = activeSeconds
            endedAt = lastSeenAt
        }
    }

    override fun close(id: String, outcome: Outcome, endedAt: Long, activeSeconds: Long) {
        rows.getValue(id).apply {
            this.outcome = outcome
            this.endedAt = endedAt
            this.activeSeconds = activeSeconds
        }
    }

    override fun addExtension(id: String, minutes: Int) {
        rows.getValue(id).extensions += minutes
    }

    override fun setIgnoredCount(id: String, count: Int) {
        rows.getValue(id).ignoredCount = count
    }

    override fun openSessions() = rows.values.filter { it.outcome == null }.map {
        OpenSession(
            id = it.id,
            appPackage = it.appPackage,
            appName = it.appName,
            intent = it.intent,
            plannedMinutes = it.plannedMinutes,
            extensions = it.extensions.toList(),
            startedAt = it.startedAt,
            lastSeenAt = it.endedAt,
            activeSeconds = it.activeSeconds,
            ignoredCount = it.ignoredCount,
        )
    }
    override fun list(limit: Int, since: Long?) = emptyList<Map<String, Any?>>()

    val only: Row get() = rows.values.single()
}

class FakeEventLog : EventLog {
    val types = mutableListOf<String>()

    override fun add(
        type: String,
        at: Long,
        appPackage: String?,
        appName: String?,
        sessionId: String?,
        details: String?,
    ) {
        types += type
    }

    override fun list(limit: Int) = emptyList<Map<String, Any?>>()
}
