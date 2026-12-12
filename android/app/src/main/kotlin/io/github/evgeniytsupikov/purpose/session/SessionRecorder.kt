package io.github.evgeniytsupikov.purpose.session

import io.github.evgeniytsupikov.purpose.journal.EventLog
import io.github.evgeniytsupikov.purpose.journal.EventType

/**
 * Writes session changes to the session journal and the event feed, so
 * [SessionEngine] only decides and never deals with storage.
 * `details` strings are user-facing, hence Russian.
 */
class SessionRecorder(
    private val sessions: SessionStore,
    private val events: EventLog,
) {
    fun entryShown(packageName: String, appName: String, at: Long) =
        events.add(EventType.WHY_SHOWN, at, packageName, appName)

    fun entryBack(packageName: String, appName: String, at: Long) =
        events.add(EventType.WHY_BACK, at, packageName, appName)

    /** [type] — [EventType.SESSION_STARTED], [EventType.SESSION_SKIPPED] or [EventType.SESSION_TEST]. */
    fun started(session: Session, plannedMinutes: Int, type: String, at: Long) {
        sessions.insert(
            session.id, session.packageName, session.appName, session.intent, plannedMinutes,
            skipped = type == EventType.SESSION_SKIPPED, startedAt = at,
        )
        event(type, session, at, if (session.test) "5 с" else "$plannedMinutes мин")
    }

    fun paused(session: Session, activeSeconds: Long, at: Long) {
        sessions.updateProgress(session.id, activeSeconds, at)
        event(EventType.APP_LEFT, session, at, "активно $activeSeconds с")
    }

    fun resumed(session: Session, awaySeconds: Long, at: Long) =
        event(EventType.APP_RETURNED, session, at, "отсутствие $awaySeconds с")

    fun checkShown(session: Session, at: Long) = event(EventType.CHECK_SHOWN, session, at)

    fun extended(session: Session, minutes: Int, at: Long) {
        sessions.addExtension(session.id, minutes)
        sessions.setIgnoredCount(session.id, 0)
        event(EventType.EXTENDED, session, at, "+$minutes мин")
    }

    fun ignored(session: Session, limit: Int, at: Long) {
        sessions.setIgnoredCount(session.id, session.ignoredCount)
        event(EventType.CHECK_IGNORED, session, at, "${session.ignoredCount} из $limit")
    }

    fun ended(session: Session, outcome: Outcome, endedAt: Long, activeSeconds: Long) {
        sessions.close(session.id, outcome, endedAt, activeSeconds)
        event(EventType.SESSION_ENDED, session, endedAt, outcome.code)
    }

    /** Reset from the Flutter "open Instagram" button. */
    fun reset(session: Session, endedAt: Long, activeSeconds: Long, at: Long) {
        sessions.close(session.id, Outcome.LEFT, endedAt, activeSeconds)
        event(EventType.SESSION_RESET, session, at)
    }

    /** A session from before a service restart could not continue: closed as `left` at [endedAt]. */
    fun closedOnRestore(open: OpenSession, endedAt: Long) {
        sessions.close(open.id, Outcome.LEFT, endedAt, open.activeSeconds)
        events.add(EventType.SESSION_ENDED, endedAt, open.appPackage, open.appName, open.id, Outcome.LEFT.code)
    }

    /** The service stops: close quietly, without a feed entry (the "service stopped" event says it all). */
    fun closedOnShutdown(session: Session, endedAt: Long, activeSeconds: Long) =
        sessions.close(session.id, Outcome.LEFT, endedAt, activeSeconds)

    private fun event(type: String, session: Session, at: Long, details: String? = null) =
        events.add(type, at, session.packageName, session.appName, session.id, details)
}
