package io.github.evgeniytsupikov.purpose.channel

import io.github.evgeniytsupikov.purpose.core.debug.DebugLog

/** The in-memory debug log for the Flutter debug log screen. */
object DebugMethods {

    fun handlers(): Map<String, MethodHandler> = mapOf(
        "getDebugLog" to { _, result -> result.success(DebugLog.snapshot()) },
        "clearDebugLog" to { _, result ->
            DebugLog.clear()
            result.success(null)
        },
    )
}
