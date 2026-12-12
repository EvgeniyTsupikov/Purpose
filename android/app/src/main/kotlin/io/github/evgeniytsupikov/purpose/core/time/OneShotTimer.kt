package io.github.evgeniytsupikov.purpose.core.time

/** A single pending action: scheduling again replaces the previous one. */
interface OneShotTimer {
    fun schedule(delayMs: Long, action: () -> Unit)
    fun cancel()
}
