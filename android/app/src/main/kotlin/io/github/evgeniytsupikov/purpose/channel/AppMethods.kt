package io.github.evgeniytsupikov.purpose.channel

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import io.github.evgeniytsupikov.purpose.core.debug.DebugLog
import io.github.evgeniytsupikov.purpose.service.PurposeAccessibilityService

/** Service status, app version, opening system screens and apps. */
object AppMethods {

    fun handlers(context: Context): Map<String, MethodHandler> = mapOf(
        "getStatus" to { _, result ->
            result.success(
                mapOf(
                    "accessibilityEnabled" to PurposeAccessibilityService.isEnabledInSettings(context),
                    "serviceRunning" to PurposeAccessibilityService.isRunning,
                    "versionName" to versionName(context),
                    "versionCode" to versionCode(context),
                ),
            )
        },
        "openAccessibilitySettings" to { _, result ->
            start(context, Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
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
        "openApp" to { call, result ->
            val pkg = call.argument<String>("packageName")
            val reset = call.argument<Boolean>("resetSession") ?: false
            result.success(pkg != null && openApp(context, pkg, reset))
        },
    )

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

    private fun versionName(context: Context): String = packageInfo(context).versionName ?: "?"

    @Suppress("DEPRECATION")
    private fun versionCode(context: Context): Long {
        val info = packageInfo(context)
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) info.longVersionCode else info.versionCode.toLong()
    }
}
