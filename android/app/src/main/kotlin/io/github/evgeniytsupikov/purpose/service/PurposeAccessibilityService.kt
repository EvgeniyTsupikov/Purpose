package io.github.evgeniytsupikov.purpose.service

import android.accessibilityservice.AccessibilityService
import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.provider.Settings
import android.view.accessibility.AccessibilityEvent
import io.github.evgeniytsupikov.purpose.data.PurposeSettings
import io.github.evgeniytsupikov.purpose.debug.DebugLog
import io.github.evgeniytsupikov.purpose.engine.ForegroundFilter
import io.github.evgeniytsupikov.purpose.engine.SessionEngine
import io.github.evgeniytsupikov.purpose.overlay.WhyOverlay

/**
 * Служба спец. возможностей: узнаёт, какое приложение на экране,
 * и передаёт это в [SessionEngine]. Живёт независимо от Flutter-UI.
 */
class PurposeAccessibilityService : AccessibilityService(), SessionEngine.Host {

    private var engine: SessionEngine? = null

    override fun onServiceConnected() {
        super.onServiceConnected()
        engine = SessionEngine(
            host = this,
            filter = ForegroundFilter(this),
            whyOverlay = WhyOverlay(this),
            settings = { PurposeSettings.DEFAULT }, // этап 3: настройки из SharedPreferences
        )
        isRunning = true
        DebugLog.add("service", "подключена")
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent) {
        if (event.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        val packageName = event.packageName?.toString() ?: return
        DebugLog.add("event", "$packageName / ${event.className}")
        engine?.onWindowChanged(packageName)
    }

    override fun onInterrupt() = Unit

    override fun onDestroy() {
        DebugLog.add("service", "остановлена")
        engine?.release()
        engine = null
        isRunning = false
        super.onDestroy()
    }

    override fun goHome() {
        DebugLog.add("service", "HOME")
        performGlobalAction(GLOBAL_ACTION_HOME)
    }

    override fun appName(packageName: String): String =
        try {
            val info = packageManager.getApplicationInfo(packageName, 0)
            packageManager.getApplicationLabel(info).toString()
        } catch (_: PackageManager.NameNotFoundException) {
            KNOWN_NAMES[packageName] ?: packageName
        }

    companion object {
        /** Служба подключена в этом процессе (для экрана статуса). */
        @Volatile
        var isRunning: Boolean = false
            private set

        private val KNOWN_NAMES = mapOf(
            PurposeSettings.INSTAGRAM to "Instagram",
            PurposeSettings.YOUTUBE to "YouTube",
        )

        /** Включена ли служба в системных настройках спец. возможностей. */
        fun isEnabledInSettings(context: Context): Boolean {
            val expected = ComponentName(context, PurposeAccessibilityService::class.java)
            val enabled = Settings.Secure.getString(
                context.contentResolver,
                Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES,
            ) ?: return false
            return enabled.split(':').any {
                ComponentName.unflattenFromString(it) == expected
            }
        }
    }
}
