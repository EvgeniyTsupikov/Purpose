package io.github.evgeniytsupikov.purpose.service

import android.accessibilityservice.AccessibilityService
import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.provider.Settings
import android.view.accessibility.AccessibilityEvent
import io.github.evgeniytsupikov.purpose.check.CheckOverlay
import io.github.evgeniytsupikov.purpose.check.CheckResult
import io.github.evgeniytsupikov.purpose.core.db.PurposeDatabase
import io.github.evgeniytsupikov.purpose.core.debug.DebugLog
import io.github.evgeniytsupikov.purpose.core.settings.PurposeSettings
import io.github.evgeniytsupikov.purpose.core.settings.SettingsStore
import io.github.evgeniytsupikov.purpose.core.time.HandlerTimer
import io.github.evgeniytsupikov.purpose.core.time.SystemClockSource
import io.github.evgeniytsupikov.purpose.detection.AndroidWindowFilter
import io.github.evgeniytsupikov.purpose.detection.ScreenStateReceiver
import io.github.evgeniytsupikov.purpose.entry.EntryActivity
import io.github.evgeniytsupikov.purpose.entry.EntryResult
import io.github.evgeniytsupikov.purpose.journal.EventType
import io.github.evgeniytsupikov.purpose.journal.SqliteEventLog
import io.github.evgeniytsupikov.purpose.session.SessionEngine
import io.github.evgeniytsupikov.purpose.session.SessionHost
import io.github.evgeniytsupikov.purpose.session.SessionRecorder
import io.github.evgeniytsupikov.purpose.session.SqliteSessionStore

/**
 * The accessibility service: learns which app is on screen and passes it to [SessionEngine].
 * Also the place where the native parts are wired together. Lives independently of the Flutter UI.
 */
class PurposeAccessibilityService : AccessibilityService(), SessionHost {

    private var engine: SessionEngine? = null
    private var checkOverlay: CheckOverlay? = null
    private val screenState = ScreenStateReceiver(
        onScreenOff = { engine?.onScreenOff() },
        onUnlocked = { engine?.onUnlocked() },
    )

    override fun onServiceConnected() {
        super.onServiceConnected()
        val db = PurposeDatabase.get(this)
        val sessions = SqliteSessionStore(db)
        val events = SqliteEventLog(db)
        checkOverlay = CheckOverlay(this)
        val settings = SettingsStore(this)
        val engine = SessionEngine(
            host = this,
            filter = AndroidWindowFilter(this, EntryActivity::class.java.name),
            recorder = SessionRecorder(sessions, events),
            settings = settings::current,
            clock = SystemClockSource,
            timer = HandlerTimer(),
        )
        val (continued, closed) = engine.restore(sessions.openSessions())
        events.add(
            EventType.SERVICE_ON,
            System.currentTimeMillis(),
            details = restoreDetails(continued, closed),
        )
        this.engine = engine
        screenState.register(this)
        isRunning = true
        instance = this
        DebugLog.add("service", "connected")
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent) {
        if (event.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        val packageName = event.packageName?.toString() ?: return
        DebugLog.add("event", "$packageName / ${event.className}")
        engine?.onWindowChanged(packageName, event.className?.toString())
    }

    override fun onInterrupt() = Unit

    override fun onDestroy() {
        DebugLog.add("service", "stopped")
        screenState.unregister(this)
        engine?.release()
        SqliteEventLog(PurposeDatabase.get(this)).add(EventType.SERVICE_OFF, System.currentTimeMillis())
        engine = null
        checkOverlay = null
        isRunning = false
        instance = null
        super.onDestroy()
    }

    /** Answer from the Entry screen (called by [EntryActivity] on the main thread). */
    fun onEntryResult(packageName: String, result: EntryResult) {
        engine?.onEntryResult(packageName, result)
    }

    /** The master switch changed in the app (main thread). Off — sessions pause, screens close. */
    fun onPurposeEnabledChanged(enabled: Boolean) {
        SqliteEventLog(PurposeDatabase.get(this))
            .add(if (enabled) EventType.PURPOSE_ON else EventType.PURPOSE_OFF, System.currentTimeMillis())
        if (!enabled) engine?.onDisabled()
    }

    /** Forget the app's session (main thread). */
    fun resetSession(packageName: String) {
        engine?.resetSession(packageName)
    }

    /** User-facing journal text, hence Russian. */
    private fun restoreDetails(continued: Int, closed: Int): String? = listOfNotNull(
        if (continued > 0) "продолжено сессий: $continued" else null,
        if (closed > 0) "закрыто сессий: $closed" else null,
    ).joinToString(", ").ifEmpty { null }

    // --- SessionHost ---

    override fun showEntry(packageName: String, appName: String, minuteOptions: List<Int>, skipEnabled: Boolean) {
        DebugLog.add("service", "open Entry screen for $packageName")
        EntryActivity.open(this, packageName, appName, minuteOptions, skipEnabled)
    }

    override fun hideEntry() = EntryActivity.close()

    override fun showCheck(
        packageName: String,
        intent: String,
        extensionMinutes: List<Int>,
        onResult: (CheckResult) -> Unit,
    ) {
        checkOverlay?.show(packageName, intent, extensionMinutes, onResult)
    }

    override fun hideCheck() {
        checkOverlay?.hide()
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
        /** The running service in this process; null — not connected. Main thread only. */
        @Volatile
        var instance: PurposeAccessibilityService? = null
            private set

        /** The service is connected in this process (for the status screen). */
        @Volatile
        var isRunning: Boolean = false
            private set

        private val KNOWN_NAMES = mapOf(
            PurposeSettings.INSTAGRAM to "Instagram",
            PurposeSettings.YOUTUBE to "YouTube",
        )

        /** Whether the service is enabled in the system accessibility settings. */
        fun isEnabledInSettings(context: Context): Boolean {
            val expected = ComponentName(context, PurposeAccessibilityService::class.java)
            val enabled = Settings.Secure.getString(
                context.contentResolver,
                Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES,
            ) ?: return false
            return enabled.split(':').any { ComponentName.unflattenFromString(it) == expected }
        }
    }
}
