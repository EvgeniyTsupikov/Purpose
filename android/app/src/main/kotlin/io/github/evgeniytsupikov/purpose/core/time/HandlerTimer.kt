package io.github.evgeniytsupikov.purpose.core.time

import android.os.Handler
import android.os.Looper

/** [OneShotTimer] on the main thread. */
class HandlerTimer : OneShotTimer {

    private val handler = Handler(Looper.getMainLooper())
    private var pending: Runnable? = null

    override fun schedule(delayMs: Long, action: () -> Unit) {
        cancel()
        val runnable = Runnable {
            pending = null
            action()
        }
        pending = runnable
        handler.postDelayed(runnable, delayMs)
    }

    override fun cancel() {
        pending?.let(handler::removeCallbacks)
        pending = null
    }
}
