package io.github.evgeniytsupikov.purpose.check

/** What the user chose on the Check screen. */
sealed interface CheckResult {
    /** "Done" → home screen, outcome `done`. */
    data object Done : CheckResult

    /** "Distracted" → home screen, outcome `distracted`. */
    data object Distracted : CheckResult

    /** "Need more" → +[minutes]. */
    data class Extend(val minutes: Int) : CheckResult

    /** "Back": closed without a choice — counts as ignoring (spec 4.4). */
    data object Ignored : CheckResult
}
