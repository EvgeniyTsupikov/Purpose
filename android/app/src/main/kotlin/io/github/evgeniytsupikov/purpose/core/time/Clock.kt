package io.github.evgeniytsupikov.purpose.core.time

/** Time source. An interface so session logic can be tested without Android. */
interface Clock {
    /** Monotonic milliseconds, for durations (not affected by changing the phone's time). */
    fun elapsedMs(): Long

    /** Wall-clock epoch milliseconds, for journal records. */
    fun wallMs(): Long
}
