package io.github.evgeniytsupikov.purpose.session

import io.github.evgeniytsupikov.purpose.export.ImportedSession

/** Persistent session journal (spec, section 6). Implementation: [SqliteSessionStore]. */
interface SessionStore {
    fun insert(
        id: String,
        appPackage: String,
        appName: String,
        intent: String,
        plannedMinutes: Int,
        skipped: Boolean,
        startedAt: Long,
    )

    /** Intermediate save on every pause, so a killed process still leaves the last known time. */
    fun updateProgress(id: String, activeSeconds: Long, lastSeenAt: Long)

    fun close(id: String, outcome: Outcome, endedAt: Long, activeSeconds: Long)

    /** "Need more": appends minutes to `extensions`. */
    fun addExtension(id: String, minutes: Int)

    fun setIgnoredCount(id: String, count: Int)

    /**
     * Sessions without an outcome left over from a previous service/process run,
     * oldest first. [SessionEngine.restore] continues or closes them.
     */
    fun openSessions(): List<OpenSession>

    /** Adds a session from an export file; false — its `id` already exists (nothing changed). */
    fun insertImported(session: ImportedSession): Boolean

    /**
     * Newest first, as maps in the spec's camelCase format (for Flutter and export).
     * [since] — only sessions started at or after this moment (epoch ms).
     */
    fun list(limit: Int, since: Long? = null): List<Map<String, Any?>>
}
