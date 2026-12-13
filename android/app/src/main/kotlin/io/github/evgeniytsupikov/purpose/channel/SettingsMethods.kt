package io.github.evgeniytsupikov.purpose.channel

import android.content.Context
import io.github.evgeniytsupikov.purpose.core.apps.InstalledApps
import io.github.evgeniytsupikov.purpose.core.debug.DebugLog
import io.github.evgeniytsupikov.purpose.core.settings.AppLanguage
import io.github.evgeniytsupikov.purpose.core.settings.SettingsCodec
import io.github.evgeniytsupikov.purpose.core.settings.SettingsStore
import io.github.evgeniytsupikov.purpose.service.PurposeAccessibilityService

/** Purpose settings (spec, section 5), the master switch and the app picker list. */
object SettingsMethods {

    fun handlers(context: Context): Map<String, MethodHandler> = mapOf(
        "getSettings" to { _, result ->
            val settings = SettingsStore(context).current()
            val tracked = settings.trackedPackages
                .map { mapOf("packageName" to it, "appName" to InstalledApps.label(context, it)) }
                .sortedBy { (it["appName"] as String).lowercase() }
            result.success(SettingsCodec.toMap(settings) + ("tracked" to tracked))
        },
        "setSettings" to { call, result ->
            val store = SettingsStore(context)
            // The master switch has its own method; whatever `enabled` says here is ignored.
            val args = (call.arguments as? Map<*, *>)?.plus("enabled" to store.enabled)
            val settings = args?.let(SettingsCodec::fromMap)
            val saved = settings != null && store.save(settings)
            DebugLog.add("ui", if (saved) "settings saved" else "settings refused")
            result.success(saved)
        },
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
        "getLanguage" to { _, result -> result.success(SettingsStore(context).language) },
        "setLanguage" to { call, result ->
            val code = AppLanguage.parse(call.argument<String>("code"))
            if (code == null) {
                result.success(false)
            } else {
                SettingsStore(context).language = code
                DebugLog.add("ui", "language $code")
                result.success(true)
            }
        },
        "listLaunchableApps" to { _, result ->
            result.success(
                InstalledApps.launchable(context).map { mapOf("packageName" to it.packageName, "appName" to it.name) },
            )
        },
    )
}
