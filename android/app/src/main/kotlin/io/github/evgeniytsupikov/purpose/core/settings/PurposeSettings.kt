package io.github.evgeniytsupikov.purpose.core.settings

/**
 * Purpose settings (spec, section 5). Defaults come from the spec.
 * Stored by [SettingsStore]; converted for the channel and export by [SettingsCodec].
 */
data class PurposeSettings(
    /** Master switch (app bar): false — Purpose shows nothing. */
    val enabled: Boolean = true,
    val trackedPackages: Set<String> = setOf(INSTAGRAM, YOUTUBE),
    /** Minute buttons on the Entry screen. */
    val entryMinutes: List<Int> = listOf(5, 15, 30),
    /** "Need more" buttons on the Check screen. */
    val extensionMinutes: List<Int> = listOf(1, 5),
    val skipEnabled: Boolean = true,
    /** Session length after "Skip". */
    val skipMinutes: Int = 15,
    /** N: coming back within this time continues the same session. */
    val pauseThresholdMinutes: Int = 5,
    /** M: an ignored Check screen comes back after this much active time. */
    val ignoreRepeatMinutes: Int = 1,
    /** K: this many ignores in a row end the session as `kicked`. */
    val ignoresBeforeKick: Int = 2,
) {
    /** Values the engine and the screens can work with (limits — [MAX_MINUTES] etc.). */
    fun isValid(): Boolean =
        minuteListOk(entryMinutes) &&
            minuteListOk(extensionMinutes) &&
            skipMinutes in 1..MAX_MINUTES &&
            pauseThresholdMinutes in 1..MAX_THRESHOLD_MINUTES &&
            ignoreRepeatMinutes in 1..MAX_THRESHOLD_MINUTES &&
            ignoresBeforeKick in 1..MAX_IGNORES

    companion object {
        const val INSTAGRAM = "com.instagram.android"
        const val YOUTUBE = "com.google.android.youtube"

        /** Longest session / extension, minutes (a day). */
        const val MAX_MINUTES = 24 * 60

        /** Longest pause threshold / ignore repeat, minutes (half a day). */
        const val MAX_THRESHOLD_MINUTES = 12 * 60
        const val MAX_IGNORES = 20

        /** At most this many buttons fit in one row on the Entry / Check screens. */
        const val MAX_BUTTONS = 4

        val DEFAULT = PurposeSettings()

        private fun minuteListOk(values: List<Int>) =
            values.size in 1..MAX_BUTTONS && values.all { it in 1..MAX_MINUTES }
    }
}
