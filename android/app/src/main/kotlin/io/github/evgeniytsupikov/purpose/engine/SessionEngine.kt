package io.github.evgeniytsupikov.purpose.engine

import android.os.SystemClock
import io.github.evgeniytsupikov.purpose.data.PurposeSettings
import io.github.evgeniytsupikov.purpose.data.PurposeStore
import io.github.evgeniytsupikov.purpose.data.PurposeStore.Event
import io.github.evgeniytsupikov.purpose.data.PurposeStore.Outcome
import io.github.evgeniytsupikov.purpose.debug.DebugLog
import io.github.evgeniytsupikov.purpose.overlay.WhyOverlay
import java.util.UUID

/**
 * Логика сессий. Получает «на экране теперь пакет X» и решает, что показать.
 *
 * Сейчас: окно «Зачем?», правило паузы N минут, учёт активного времени,
 * запись сессий и ленты событий в [PurposeStore].
 * Этап 2: таймер, «Still on task?», продления, игнорирование.
 *
 * Все методы вызываются в главном потоке (события службы и клики оверлеев).
 */
class SessionEngine(
    private val host: Host,
    private val filter: ForegroundFilter,
    private val whyOverlay: WhyOverlay,
    private val store: PurposeStore,
    private val settings: () -> PurposeSettings,
    /** Монотонные часы — для длительностей (не зависят от смены времени). */
    private val clock: () -> Long = SystemClock::elapsedRealtime,
    /** Настенные часы — для записей журнала. */
    private val wallClock: () -> Long = System::currentTimeMillis,
) {

    /** То, что движку нужно от службы. */
    interface Host {
        fun goHome()
        fun appName(packageName: String): String
    }

    /** Открытая сессия в одном целевом приложении. */
    private class Session(
        val id: String,
        val packageName: String,
        val appName: String,
        /** Накопленное активное время до последней паузы. */
        var activeMs: Long = 0,
        /** С какого момента идёт текущий активный отрезок; null — пауза. */
        var resumedAt: Long?,
        /** Когда приложение ушло с экрана (монотонно и по настенным часам). */
        var leftAt: Long? = null,
        var leftAtWall: Long? = null,
    ) {
        val activeSeconds: Long get() = activeMs / 1000
    }

    private val sessions = HashMap<String, Session>()
    private var foreground: String? = null

    fun onWindowChanged(packageName: String, className: String?) {
        if (filter.isTransient(packageName, className)) return
        if (packageName == foreground) return
        DebugLog.add("engine", "на экране: $packageName (было: $foreground)")
        foreground = packageName

        val now = clock()
        val s = settings()
        val thresholdMs = s.pauseThresholdMinutes * MINUTE_MS

        // Остальные сессии — на паузе; просроченные закрываем.
        val iterator = sessions.values.iterator()
        while (iterator.hasNext()) {
            val session = iterator.next()
            if (session.packageName == packageName) continue
            if (session.leftAt == null) pause(session, now)
            if (now - session.leftAt!! > thresholdMs) {
                closeLeft(session)
                iterator.remove()
            }
        }

        if (whyOverlay.shownFor != null && whyOverlay.shownFor != packageName) {
            whyOverlay.hide()
        }

        if (!s.enabled || packageName !in s.trackedPackages) return

        val existing = sessions[packageName]
        if (existing != null) {
            val leftAt = existing.leftAt
            if (leftAt == null) return
            if (now - leftAt <= thresholdMs) {
                resume(existing, now)
                return
            }
            closeLeft(existing)
            sessions.remove(packageName)
        }

        showWhy(packageName, s)
    }

    private fun pause(session: Session, now: Long) {
        session.resumedAt?.let { session.activeMs += now - it }
        session.resumedAt = null
        session.leftAt = now
        val wall = wallClock()
        session.leftAtWall = wall
        store.updateProgress(session.id, session.activeSeconds, wall)
        store.addEvent(
            Event.APP_LEFT, wall, session.packageName, session.appName, session.id,
            details = "активно ${session.activeSeconds} с",
        )
        DebugLog.add("engine", "пауза ${session.packageName}, активно ${session.activeSeconds} с")
    }

    private fun resume(session: Session, now: Long) {
        val awaySeconds = (now - (session.leftAt ?: now)) / 1000
        session.leftAt = null
        session.leftAtWall = null
        session.resumedAt = now
        store.addEvent(
            Event.APP_RETURNED, wallClock(), session.packageName, session.appName, session.id,
            details = "отсутствие $awaySeconds с",
        )
        DebugLog.add("engine", "сессия ${session.packageName} продолжается")
    }

    /** Отсутствовали дольше N — сессия закрыта (`left`) моментом ухода. */
    private fun closeLeft(session: Session) {
        val endedAt = session.leftAtWall ?: wallClock()
        store.closeSession(session.id, Outcome.LEFT, endedAt, session.activeSeconds)
        store.addEvent(
            Event.SESSION_ENDED, endedAt, session.packageName, session.appName, session.id,
            details = Outcome.LEFT.code,
        )
        DebugLog.add("engine", "сессия ${session.packageName} закрыта: отсутствие > N")
    }

    private fun showWhy(packageName: String, s: PurposeSettings) {
        val appName = host.appName(packageName)
        store.addEvent(Event.WHY_SHOWN, wallClock(), packageName, appName)
        whyOverlay.show(
            packageName = packageName,
            appName = appName,
            minuteOptions = s.entryMinutes,
            skipEnabled = s.skipEnabled,
        ) { result ->
            whyOverlay.hide()
            DebugLog.add("engine", "«Зачем?» → ${result::class.simpleName}")
            when (result) {
                is WhyOverlay.Result.Start ->
                    startSession(packageName, appName, result.intent, result.minutes, skipped = false)
                WhyOverlay.Result.Skip ->
                    startSession(packageName, appName, SKIPPED_INTENT, s.skipMinutes, skipped = true)
                WhyOverlay.Result.Back -> {
                    store.addEvent(Event.WHY_BACK, wallClock(), packageName, appName)
                    host.goHome()
                }
            }
        }
    }

    private fun startSession(packageName: String, appName: String, intent: String, minutes: Int, skipped: Boolean) {
        val id = UUID.randomUUID().toString()
        val wall = wallClock()
        store.insertSession(id, packageName, appName, intent, minutes, skipped, wall)
        store.addEvent(
            if (skipped) Event.SESSION_SKIPPED else Event.SESSION_STARTED,
            wall, packageName, appName, id,
            details = "$minutes мин",
        )
        sessions[packageName] = Session(id, packageName, appName, resumedAt = clock())
    }

    /** Забыть сессию приложения: при следующем входе снова «Зачем?» (кнопка проверки во Flutter). */
    fun resetSession(packageName: String) {
        val session = sessions.remove(packageName) ?: return
        val now = clock()
        session.resumedAt?.let { session.activeMs += now - it }
        val wall = wallClock()
        store.closeSession(session.id, Outcome.LEFT, session.leftAtWall ?: wall, session.activeSeconds)
        store.addEvent(Event.SESSION_RESET, wall, packageName, session.appName, session.id)
        DebugLog.add("engine", "сессия $packageName сброшена вручную")
    }

    /** Служба отключается: убрать окна, закрыть открытые сессии. */
    fun release() {
        whyOverlay.hide()
        val now = clock()
        for (session in sessions.values) {
            session.resumedAt?.let { session.activeMs += now - it }
            store.closeSession(session.id, Outcome.LEFT, session.leftAtWall ?: wallClock(), session.activeSeconds)
        }
        sessions.clear()
        foreground = null
    }

    companion object {
        const val SKIPPED_INTENT = "— пропущено —"
        private const val MINUTE_MS = 60_000L
    }
}
