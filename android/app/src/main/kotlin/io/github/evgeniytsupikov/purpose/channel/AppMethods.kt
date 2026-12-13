package io.github.evgeniytsupikov.purpose.channel

import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import io.github.evgeniytsupikov.purpose.core.debug.DebugLog
import io.github.evgeniytsupikov.purpose.core.settings.SettingsStore
import io.github.evgeniytsupikov.purpose.service.PurposeAccessibilityService

/** Service status (with the master switch), app version, opening system screens and apps. */
object AppMethods {

    fun handlers(context: Context): Map<String, MethodHandler> = mapOf(
        "getStatus" to { _, result ->
            result.success(
                mapOf(
                    "accessibilityEnabled" to PurposeAccessibilityService.isEnabledInSettings(context),
                    "serviceRunning" to PurposeAccessibilityService.isRunning,
                    "purposeEnabled" to SettingsStore(context).enabled,
                    "versionName" to versionName(context),
                    "versionCode" to versionCode(context),
                ),
            )
        },
        "openAccessibilitySettings" to { _, result ->
            openServiceSettings(context)
            result.success(null)
        },
        "openAppInfo" to { _, result ->
            start(
                context,
                Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                    .setData(Uri.fromParts("package", context.packageName, null)),
            )
            result.success(null)
        },
        "openBatterySettings" to { _, result -> result.success(openBatterySettings(context)) },
        "openApp" to { call, result ->
            val pkg = call.argument<String>("packageName")
            val reset = call.argument<Boolean>("resetSession") ?: false
            result.success(pkg != null && openApp(context, pkg, reset))
        },
    )

    /**
     * Opens the settings page of the Purpose service itself (the on/off switch).
     * Android 11+: try the service's details screen; otherwise, or if the phone refuses,
     * the accessibility list with Purpose highlighted (the extras are what Settings
     * search uses; ignored where unsupported).
     */
    private fun openServiceSettings(context: Context) {
        val service = ComponentName(context, PurposeAccessibilityService::class.java).flattenToString()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val details = Intent(ACTION_ACCESSIBILITY_DETAILS_SETTINGS)
                .putExtra(Intent.EXTRA_COMPONENT_NAME, service)
            try {
                start(context, details)
                DebugLog.add("ui", "opened the service details screen")
                return
            } catch (e: ActivityNotFoundException) {
                DebugLog.add("ui", "service details screen unavailable: ${e.message}")
            } catch (e: SecurityException) {
                DebugLog.add("ui", "service details screen refused: ${e.message}")
            }
        }
        val list = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
            .putExtra(EXTRA_FRAGMENT_ARG_KEY, service)
            .putExtra(EXTRA_SHOW_FRAGMENT_ARGUMENTS, Bundle().apply { putString(EXTRA_FRAGMENT_ARG_KEY, service) })
        start(context, list)
        DebugLog.add("ui", "opened the accessibility list")
    }

    /**
     * `Settings.ACTION_ACCESSIBILITY_DETAILS_SETTINGS` is hidden from the public SDK.
     * Settings may protect it with a permission → SecurityException → fallback.
     */
    private const val ACTION_ACCESSIBILITY_DETAILS_SETTINGS = "android.settings.ACCESSIBILITY_DETAILS_SETTINGS"
    private const val EXTRA_FRAGMENT_ARG_KEY = ":settings:fragment_args_key"
    private const val EXTRA_SHOW_FRAGMENT_ARGUMENTS = ":settings:show_fragment_args"

    /**
     * Battery optimization settings, so the system does not stop the service at night
     * (Samsung puts unused apps to sleep). Falls back to App info. false — nothing opened.
     */
    private fun openBatterySettings(context: Context): Boolean {
        val intents = listOf(
            Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS),
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                .setData(Uri.fromParts("package", context.packageName, null)),
        )
        for (intent in intents) {
            try {
                start(context, intent)
                DebugLog.add("ui", "opened ${intent.action}")
                return true
            } catch (e: ActivityNotFoundException) {
                DebugLog.add("ui", "${intent.action} unavailable: ${e.message}")
            }
        }
        return false
    }

    /** Launch an app; [reset] — forget its session first, so the Entry screen appears. */
    private fun openApp(context: Context, packageName: String, reset: Boolean): Boolean {
        val intent = context.packageManager.getLaunchIntentForPackage(packageName) ?: return false
        if (reset) PurposeAccessibilityService.instance?.resetSession(packageName)
        DebugLog.add("ui", "open $packageName (reset session: $reset)")
        start(context, intent)
        return true
    }

    private fun start(context: Context, intent: Intent) =
        context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))

    @Suppress("DEPRECATION")
    private fun packageInfo(context: Context) = context.packageManager.getPackageInfo(context.packageName, 0)

    /** `version` from pubspec.yaml (also written into the export file). */
    fun versionName(context: Context): String = packageInfo(context).versionName ?: "?"

    @Suppress("DEPRECATION")
    private fun versionCode(context: Context): Long {
        val info = packageInfo(context)
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) info.longVersionCode else info.versionCode.toLong()
    }
}
