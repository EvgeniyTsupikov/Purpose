package io.github.evgeniytsupikov.purpose.session

/**
 * An open session in one tracked app. Only **active** time counts:
 * while the app is off screen the session is paused.
 */
class Session(
    val id: String,
    val packageName: String,
    val appName: String,
    val intent: String,
    /** Test session: the Check screen and its repeat after ignoring come after 5 seconds. */
    val test: Boolean,
    /** Active time at which the Check screen is due. */
    var checkDueActiveMs: Long,
    /** Start of the current active stretch (monotonic ms); null while paused. */
    private var resumedAt: Long?,
) {
    /** Active time accumulated before the current stretch. */
    private var activeMs: Long = 0

    /** When the app left the screen: monotonic ms (for durations) and wall ms (for the journal). */
    var leftAt: Long? = null
        private set
    var leftAtWall: Long? = null
        private set

    /** the Check screen ignored this many times in a row. */
    var ignoredCount: Int = 0

    val isPaused: Boolean get() = resumedAt == null

    fun activeMs(now: Long): Long = activeMs + (resumedAt?.let { now - it } ?: 0)

    fun activeSeconds(now: Long): Long = activeMs(now) / 1000

    fun pause(now: Long, wallNow: Long) {
        resumedAt?.let { activeMs += now - it }
        resumedAt = null
        leftAt = now
        leftAtWall = wallNow
    }

    /**
     * Rebuild a session saved before the service restarted: [activeMs] already counted,
     * paused since [leftAt] (monotonic) / [leftAtWall] (wall).
     */
    fun restorePaused(activeMs: Long, leftAt: Long, leftAtWall: Long) {
        this.activeMs = activeMs
        resumedAt = null
        this.leftAt = leftAt
        this.leftAtWall = leftAtWall
    }

    /** Returns how long the app was away, ms. */
    fun resume(now: Long): Long {
        val away = now - (leftAt ?: now)
        leftAt = null
        leftAtWall = null
        resumedAt = now
        return away
    }
}
