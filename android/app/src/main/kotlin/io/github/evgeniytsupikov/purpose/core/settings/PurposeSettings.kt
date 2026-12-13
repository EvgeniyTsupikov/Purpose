package io.github.evgeniytsupikov.purpose.core.settings

/**
 * Purpose settings (spec, section 5). Defaults come from the spec.
 *
 * For now only [DEFAULT] is used; stage 3 stores settings in SharedPreferences
 * and lets Flutter edit them.
 */
data class PurposeSettings(
    val enabled: Boolean = true,
    val trackedPackages: Set<String> = setOf(INSTAGRAM, YOUTUBE),
    val entryMinutes: List<Int> = listOf(5, 15, 30),
    val extensionMinutes: List<Int> = listOf(1, 5),
    val skipEnabled: Boolean = true,
    val skipMinutes: Int = 15,
    /** N: coming back within this time continues the same session. */
    val pauseThresholdMinutes: Int = 5,
    /** M: an ignored Check screen comes back after this much active time. */
    val ignoreRepeatMinutes: Int = 1,
    /** K: this many ignores in a row end the session as `kicked`. */
    val ignoresBeforeKick: Int = 2,
) {
    companion object {
        const val INSTAGRAM = "com.instagram.android"
        const val YOUTUBE = "com.google.android.youtube"

        val DEFAULT = PurposeSettings()
    }
}
