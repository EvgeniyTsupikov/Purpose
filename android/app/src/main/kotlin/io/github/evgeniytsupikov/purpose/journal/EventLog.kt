package io.github.evgeniytsupikov.purpose.journal

/** The journal feed: a readable timeline for the user. Implementation: [SqliteEventLog]. */
interface EventLog {
    /** [type] is one of [EventType]; [details] is a short user-facing note (Russian). */
    fun add(
        type: String,
        at: Long,
        appPackage: String? = null,
        appName: String? = null,
        sessionId: String? = null,
        details: String? = null,
    )

    /** Newest first, as maps for Flutter. */
    fun list(limit: Int): List<Map<String, Any?>>
}
