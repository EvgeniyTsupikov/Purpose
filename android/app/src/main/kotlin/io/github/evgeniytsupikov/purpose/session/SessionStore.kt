package io.github.evgeniytsupikov.purpose.session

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
     * Sessions without an outcome left over from a previous service/process run:
     * the engine no longer knows them, so they are closed as `left` with the last known time.
     * Returns how many were closed.
     */
    fun closeOrphans(): Int

    /** Newest first, as maps in the spec's camelCase format (for Flutter and export). */
    fun list(limit: Int): List<Map<String, Any?>>
}
