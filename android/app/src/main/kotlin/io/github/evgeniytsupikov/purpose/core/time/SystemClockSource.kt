package io.github.evgeniytsupikov.purpose.core.time

import android.os.SystemClock

/** Real [Clock]: `SystemClock.elapsedRealtime()` and `System.currentTimeMillis()`. */
object SystemClockSource : Clock {
    override fun elapsedMs(): Long = SystemClock.elapsedRealtime()
    override fun wallMs(): Long = System.currentTimeMillis()
}
