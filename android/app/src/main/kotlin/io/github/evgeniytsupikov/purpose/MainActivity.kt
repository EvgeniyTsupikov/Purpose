package io.github.evgeniytsupikov.purpose

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import io.flutter.embedding.android.FlutterActivity
import io.flutter.embedding.engine.FlutterEngine
import io.flutter.plugin.common.MethodChannel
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
                    "getDebugLog" -> result.success(DebugLog.snapshot())
                    "clearDebugLog" -> {
                        DebugLog.clear()
                        result.success(null)
                    }
                    else -> result.notImplemented()
                }
            }
    }

    private fun openSettings(intent: Intent) {
        startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }

    companion object {
        const val CHANNEL = "io.github.evgeniytsupikov.purpose/native"
    }
}
