package io.github.evgeniytsupikov.purpose

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import io.flutter.embedding.android.FlutterActivity
import io.flutter.embedding.engine.FlutterEngine
import io.flutter.plugin.common.MethodChannel
import io.github.evgeniytsupikov.purpose.data.PurposeStore
import io.github.evgeniytsupikov.purpose.debug.DebugLog
import io.github.evgeniytsupikov.purpose.service.PurposeAccessibilityService

/**
 * Flutter-UI. Связь с нативной частью — только через [CHANNEL].
 * Список методов канала описан в CLAUDE.md.
 */
class MainActivity : FlutterActivity() {

    override fun configureFlutterEngine(flutterEngine: FlutterEngine) {
        super.configureFlutterEngine(flutterEngine)
        MethodChannel(flutterEngine.dartExecutor.binaryMessenger, CHANNEL)
            .setMethodCallHandler { call, result ->
                when (call.method) {
                    "getStatus" -> result.success(
                        mapOf(
                            "accessibilityEnabled" to PurposeAccessibilityService.isEnabledInSettings(this),
                            "serviceRunning" to PurposeAccessibilityService.isRunning,
                            "versionName" to versionName(),
                            "versionCode" to versionCode(),
                        ),
                    )
                    "openAccessibilitySettings" -> {
                        openSettings(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                        result.success(null)
                    }
                    "openAppInfo" -> {
                        openSettings(
                            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                                .setData(Uri.fromParts("package", packageName, null)),
                        )
                        result.success(null)
                    }
                    "openApp" -> {
                        val pkg = call.argument<String>("packageName")
                        val reset = call.argument<Boolean>("resetSession") ?: false
                        result.success(pkg != null && openApp(pkg, reset))
                    }
                    "getSessions" -> result.success(
                        PurposeStore.get(this).sessions(call.argument<Int>("limit") ?: 200),
                    )
                    "getEvents" -> result.success(
                        PurposeStore.get(this).events(call.argument<Int>("limit") ?: 500),
                    )
                    "getDebugLog" -> result.success(DebugLog.snapshot())
                    "clearDebugLog" -> {
                        DebugLog.clear()
                        result.success(null)
                    }
                    else -> result.notImplemented()
                }
            }
    }

    /** Запуск приложения; [reset] — сначала забыть его сессию, чтобы появилось «Зачем?». */
    private fun openApp(packageName: String, reset: Boolean): Boolean {
        val intent = packageManager.getLaunchIntentForPackage(packageName) ?: return false
        if (reset) PurposeAccessibilityService.instance?.resetSession(packageName)
        DebugLog.add("ui", "открыть $packageName (сброс сессии: $reset)")
        startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        return true
    }

    @Suppress("DEPRECATION")
    private fun packageInfo() = packageManager.getPackageInfo(packageName, 0)

    private fun versionName(): String = packageInfo().versionName ?: "?"

    @Suppress("DEPRECATION")
    private fun versionCode(): Long =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) packageInfo().longVersionCode else packageInfo().versionCode.toLong()

    private fun openSettings(intent: Intent) {
        startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }

    companion object {
        const val CHANNEL = "io.github.evgeniytsupikov.purpose/native"
    }
}
