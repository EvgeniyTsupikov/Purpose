package io.github.evgeniytsupikov.purpose.channel

import android.content.Context
import io.github.evgeniytsupikov.purpose.core.debug.DebugLog
import io.github.evgeniytsupikov.purpose.core.settings.SettingsStore
import io.github.evgeniytsupikov.purpose.service.PurposeAccessibilityService

/** Purpose settings: the master on/off switch (stage 3 adds the rest). */
object SettingsMethods {

    fun handlers(context: Context): Map<String, MethodHandler> = mapOf(
        "setPurposeEnabled" to { call, result ->
            val enabled = call.argument<Boolean>("enabled")
            if (enabled == null) {
                result.error("bad_args", "enabled: bool is required", null)
            } else {
                val store = SettingsStore(context)
                if (store.enabled != enabled) {
                    store.enabled = enabled
                    DebugLog.add("ui", "Purpose ${if (enabled) "on" else "off"}")
                    PurposeAccessibilityService.instance?.onPurposeEnabledChanged(enabled)
                }
                result.success(null)
            }
        },
    )
}
