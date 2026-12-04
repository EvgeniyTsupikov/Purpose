package io.github.evgeniytsupikov.purpose.service

import android.accessibilityservice.AccessibilityService
import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.provider.Settings
import android.view.accessibility.AccessibilityEvent
import io.github.evgeniytsupikov.purpose.data.PurposeSettings
import io.github.evgeniytsupikov.purpose.data.PurposeStore
import io.github.evgeniytsupikov.purpose.debug.DebugLog
import io.github.evgeniytsupikov.purpose.engine.ForegroundFilter
import io.github.evgeniytsupikov.purpose.entry.EntryActivity
import io.github.evgeniytsupikov.purpose.entry.EntryScreen
import io.github.evgeniytsupikov.purpose.engine.SessionEngine
import io.github.evgeniytsupikov.purpose.overlay.CheckOverlay

/**
 * Служба спец. возможностей: узнаёт, какое приложение на экране,
 * и передаёт это в [SessionEngine]. Живёт независимо от Flutter-UI.
 */
class PurposeAccessibilityService : AccessibilityService(), SessionEngine.Host {

    private var engine: SessionEngine? = null

    override fun onServiceConnected() {
        super.onServiceConnected()
        val store = PurposeStore.get(this)
        val orphans = store.closeOrphans()
        store.addEvent(
            PurposeStore.Event.SERVICE_ON,
            System.currentTimeMillis(),
            details = if (orphans > 0) "незакрытых сессий: $orphans" else null,
        )
        engine = SessionEngine(
            host = this,
            filter = ForegroundFilter(this, EntryActivity::class.java.name),
            checkOverlay = CheckOverlay(this),
            store = store,
            settings = { PurposeSettings.DEFAULT }, // этап 3: настройки из SharedPreferences
        )
        isRunning = true
        instance = this
        DebugLog.add("service", "подключена")
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent) {
        if (event.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        val packageName = event.packageName?.toString() ?: return
        DebugLog.add("event", "$packageName / ${event.className}")
        engine?.onWindowChanged(packageName, event.className?.toString())
    }

    override fun onInterrupt() = Unit

    override fun onDestroy() {
        DebugLog.add("service", "остановлена")
        engine?.release()
        PurposeStore.get(this).addEvent(PurposeStore.Event.SERVICE_OFF, System.currentTimeMillis())
        engine = null
        isRunning = false
        instance = null
        super.onDestroy()
    }

    override fun showEntry(packageName: String, appName: String, minuteOptions: List<Int>, skipEnabled: Boolean) {
        DebugLog.add("service", "открыть «Вход» для $packageName")
        EntryActivity.open(this, packageName, appName, minuteOptions, skipEnabled)
    }

    override fun hideEntry() {
        EntryActivity.close()
    }

    /** Ответ с экрана «Вход» (вызывает [EntryActivity], главный поток). */
    fun onEntryResult(packageName: String, result: EntryScreen.Result) {
        engine?.onEntryResult(packageName, result)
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

    /** Сбросить сессию приложения (вызывается из главного потока). */
    fun resetSession(packageName: String) {
        engine?.resetSession(packageName)
    }

    companion object {
        /** Работающая служба в этом процессе; null — не подключена. Только главный поток. */
        @Volatile
        var instance: PurposeAccessibilityService? = null
            private set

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
