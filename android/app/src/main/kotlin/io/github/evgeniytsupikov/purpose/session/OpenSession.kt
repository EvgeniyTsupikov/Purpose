package io.github.evgeniytsupikov.purpose.session

/**
 * A session row without an outcome, as saved before the service stopped unexpectedly
 * (process killed, app updated, phone rebooted). [SessionEngine.restore] decides whether
 * it continues or is closed as `left`.
 */
data class OpenSession(
    val id: String,
    val appPackage: String,
    val appName: String,
    val intent: String,
    val plannedMinutes: Int,
    val extensions: List<Int>,
    val startedAt: Long,
    /** Last save on pause (wall ms); null — never paused, the app was last seen at [startedAt]. */
    val lastSeenAt: Long?,
    val activeSeconds: Long,
    val ignoredCount: Int,
)
