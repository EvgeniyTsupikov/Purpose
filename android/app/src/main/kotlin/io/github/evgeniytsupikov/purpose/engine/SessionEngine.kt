package io.github.evgeniytsupikov.purpose.engine

import android.os.SystemClock
import io.github.evgeniytsupikov.purpose.data.PurposeSettings
import io.github.evgeniytsupikov.purpose.debug.DebugLog
import io.github.evgeniytsupikov.purpose.overlay.WhyOverlay

/**
 * Логика сессий. Получает «на экране теперь пакет X» и решает, что показать.
 *
 * Этап 1: окно «Зачем?» и правило паузы N минут (чтобы окно не появлялось
 * при каждом возврате). Таймер, «Still on task?» и журнал — этап 2.
 *
 * Все методы вызываются в главном потоке (события службы и клики оверлеев).
 */
class SessionEngine(
    private val host: Host,
    private val filter: ForegroundFilter,
    private val whyOverlay: WhyOverlay,
    private val settings: () -> PurposeSettings,
    private val clock: () -> Long = SystemClock::elapsedRealtime,
) {

    /** То, что движку нужно от службы. */
    interface Host {
        fun goHome()
        fun appName(packageName: String): String
    }

    /** Открытая сессия в одном целевом приложении. */
    private data class Session(
        val packageName: String,
        val intent: String,
        val plannedMinutes: Int,
        val skipped: Boolean,
        /** Когда приложение ушло с экрана; null — сейчас на экране. */
        var leftAt: Long? = null,
    )

    private val sessions = HashMap<String, Session>()
    private var foreground: String? = null

    fun onWindowChanged(packageName: String, className: String?) {
        if (filter.isTransient(packageName, className)) return
        if (packageName == foreground) return
        DebugLog.add("engine", "на экране: $packageName (было: $foreground)")
        foreground = packageName

        val now = clock()
        val s = settings()

        // Все остальные сессии — на паузе; просроченные закрываем.
        val thresholdMs = s.pauseThresholdMinutes * MINUTE_MS
        val iterator = sessions.values.iterator()
        while (iterator.hasNext()) {
            val session = iterator.next()
            if (session.packageName == packageName) continue
            val leftAt = session.leftAt ?: now.also { session.leftAt = it }
            if (now - leftAt > thresholdMs) {
                DebugLog.add("engine", "сессия ${session.packageName} закрыта: отсутствие > N")
                iterator.remove() // этап 2: outcome = left
            }
        }

        if (whyOverlay.shownFor != null && whyOverlay.shownFor != packageName) {
            whyOverlay.hide()
        }

        if (!s.enabled || packageName !in s.trackedPackages) return

        val existing = sessions[packageName]
        if (existing != null) {
            val leftAt = existing.leftAt
            if (leftAt == null || now - leftAt <= thresholdMs) {
                existing.leftAt = null // вернулись в срок — сессия продолжается
                DebugLog.add("engine", "сессия $packageName продолжается")
                return
            }
            sessions.remove(packageName) // этап 2: outcome = left
        }

        showWhy(packageName, s)
    }

    private fun showWhy(packageName: String, s: PurposeSettings) {
        whyOverlay.show(
            packageName = packageName,
            appName = host.appName(packageName),
            minuteOptions = s.entryMinutes,
            skipEnabled = s.skipEnabled,
        ) { result ->
            whyOverlay.hide()
            DebugLog.add("engine", "«Зачем?» → ${result::class.simpleName}")
            when (result) {
                is WhyOverlay.Result.Start ->
                    sessions[packageName] = Session(packageName, result.intent, result.minutes, skipped = false)
                WhyOverlay.Result.Skip ->
                    sessions[packageName] = Session(packageName, SKIPPED_INTENT, s.skipMinutes, skipped = true)
                WhyOverlay.Result.Back -> host.goHome()
            }
        }
    }

    /** Забыть сессию приложения: при следующем входе снова «Зачем?» (кнопка проверки во Flutter). */
    fun resetSession(packageName: String) {
        if (sessions.remove(packageName) != null) {
            DebugLog.add("engine", "сессия $packageName сброшена вручную")
        }
    }

    /** Служба отключается: убрать окна. */
    fun release() {
        whyOverlay.hide()
        sessions.clear()
        foreground = null
    }

    companion object {
        const val SKIPPED_INTENT = "— пропущено —"
        private const val MINUTE_MS = 60_000L
    }
}
