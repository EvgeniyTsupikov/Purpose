package io.github.evgeniytsupikov.purpose.engine

import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import io.github.evgeniytsupikov.purpose.data.PurposeSettings
import io.github.evgeniytsupikov.purpose.data.PurposeStore
import io.github.evgeniytsupikov.purpose.data.PurposeStore.Event
import io.github.evgeniytsupikov.purpose.data.PurposeStore.Outcome
import io.github.evgeniytsupikov.purpose.debug.DebugLog
import io.github.evgeniytsupikov.purpose.overlay.CheckOverlay
import io.github.evgeniytsupikov.purpose.entry.EntryScreen
import java.util.UUID

/**
 * Логика сессий. Получает «на экране теперь пакет X» и решает, что показать.
 *
 * - экран «Вход» («Зачем?») при входе без сессии — нативный Activity (`EntryActivity`),
 *   открывает его служба через [Host.showEntry], результат приходит в [onEntryResult];
 * - таймер по **активному** времени (пока приложение на экране);
 * - пауза: ушли из приложения — таймер стоит; вернулись за ≤ N мин — продолжается,
 *   иначе сессия закрыта (`left`);
 * - экран «Проверка» («Still on task?»), когда активное время дошло до срока:
 *   «Сделал» (`done`), «Залип» (`distracted`), «Нужно ещё» (+минуты);
 * - игнорирование («Назад» на «Проверке»): повтор через M мин, после K подряд — `kicked`.
 *
 * Все методы вызываются в главном потоке (события службы, клики оверлеев, таймер).
 */
class SessionEngine(
    private val host: Host,
    private val filter: ForegroundFilter,
    private val checkOverlay: CheckOverlay,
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
        /** Открыть экран «Вход» поверх [packageName]. */
        fun showEntry(packageName: String, appName: String, minuteOptions: List<Int>, skipEnabled: Boolean)
        /** Закрыть экран «Вход» без результата. */
        fun hideEntry()
    }

    /** Открытая сессия в одном целевом приложении. */
    private class Session(
        val id: String,
        val packageName: String,
        val appName: String,
        val intent: String,
        /** Тестовая сессия: «Проверка» и повтор после игнорирования — через 5 секунд. */
        val test: Boolean,
        /** Активное время, при котором появится «Проверка». */
        var checkDueActiveMs: Long,
        /** Накопленное активное время до текущего отрезка. */
        var activeMs: Long = 0,
        /** С какого момента идёт текущий активный отрезок; null — пауза. */
        var resumedAt: Long?,
        /** Когда приложение ушло с экрана (монотонно и по настенным часам). */
        var leftAt: Long? = null,
        var leftAtWall: Long? = null,
        /** Игнорирований «Проверки» подряд. */
        var ignoredCount: Int = 0,
    ) {
        fun activeNow(now: Long): Long = activeMs + (resumedAt?.let { now - it } ?: 0)
        fun activeSeconds(now: Long): Long = activeNow(now) / 1000
    }

    private val handler = Handler(Looper.getMainLooper())
    private val checkRunnable = Runnable { onCheckDue() }

    private val sessions = HashMap<String, Session>()
    private var foreground: String? = null

    /** Для какого приложения открыт экран «Вход»; null — закрыт. */
    private var entryFor: String? = null

    fun onWindowChanged(packageName: String, className: String?) {
        if (filter.isTransient(packageName, className)) return
        if (entryFor != null && filter.isLauncherPanel(packageName, className)) {
            // Пока открыт «Вход», окна рабочего стола без Activity — анимация перехода,
            // а не уход. Настоящий уход «Вход» сообщит сам (Result.Left).
            DebugLog.add("engine", "«Вход» открыт: окно рабочего стола пропущено")
            return
        }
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
                close(session, Outcome.LEFT, session.leftAtWall ?: wallClock())
                iterator.remove()
            }
        }

        if (entryFor != null && entryFor != packageName) {
            entryFor = null
            host.hideEntry()
        }
        if (checkOverlay.shownFor != null && checkOverlay.shownFor != packageName) checkOverlay.hide()

        if (!s.enabled || packageName !in s.trackedPackages) return

        val existing = sessions[packageName]
        if (existing != null) {
            val leftAt = existing.leftAt ?: return
            if (now - leftAt <= thresholdMs) {
                resume(existing, now)
                return
            }
            close(existing, Outcome.LEFT, existing.leftAtWall ?: wallClock())
            sessions.remove(packageName)
        }

        showWhy(packageName, s)
    }

    // --- Пауза и таймер ---

    private fun pause(session: Session, now: Long) {
        handler.removeCallbacks(checkRunnable)
        session.resumedAt?.let { session.activeMs += now - it }
        session.resumedAt = null
        session.leftAt = now
        val wall = wallClock()
        session.leftAtWall = wall
        val active = session.activeSeconds(now)
        store.updateProgress(session.id, active, wall)
        store.addEvent(Event.APP_LEFT, wall, session.packageName, session.appName, session.id, "активно $active с")
        DebugLog.add("engine", "пауза ${session.packageName}, активно $active с")
    }

    private fun resume(session: Session, now: Long) {
        val awaySeconds = (now - (session.leftAt ?: now)) / 1000
        session.leftAt = null
        session.leftAtWall = null
        session.resumedAt = now
        store.addEvent(
            Event.APP_RETURNED, wallClock(), session.packageName, session.appName, session.id,
            "отсутствие $awaySeconds с",
        )
        DebugLog.add("engine", "сессия ${session.packageName} продолжается")
        scheduleCheck(session)
    }

    /** Запланировать «Проверку» на момент, когда активное время дойдёт до срока. */
    private fun scheduleCheck(session: Session) {
        handler.removeCallbacks(checkRunnable)
        val delay = session.checkDueActiveMs - session.activeNow(clock())
        DebugLog.add("engine", "«Проверка» через ${delay / 1000} с")
        if (delay <= 0) showCheck(session) else handler.postDelayed(checkRunnable, delay)
    }

    private fun onCheckDue() {
        val session = foreground?.let { sessions[it] } ?: return
        if (session.resumedAt == null) return
        showCheck(session)
    }

    // --- Экран «Вход» ---

    private fun showWhy(packageName: String, s: PurposeSettings) {
        if (entryFor == packageName) return
        val appName = host.appName(packageName)
        store.addEvent(Event.WHY_SHOWN, wallClock(), packageName, appName)
        entryFor = packageName
        host.showEntry(packageName, appName, s.entryMinutes, s.skipEnabled)
    }

    /** Ответ с экрана «Вход». Устаревший (пользователь уже ушёл) — игнорируем. */
    fun onEntryResult(packageName: String, result: EntryScreen.Result) {
        if (entryFor != packageName) {
            DebugLog.add("engine", "«Вход» → ${result::class.simpleName}: устарел, пропущено")
            return
        }
        entryFor = null
        val s = settings()
        val appName = host.appName(packageName)
        DebugLog.add("engine", "«Вход» → ${result::class.simpleName}")
        when (result) {
            is EntryScreen.Result.Start ->
                startSession(packageName, appName, result.intent, result.minutes, Event.SESSION_STARTED)
            EntryScreen.Result.Skip ->
                startSession(packageName, appName, SKIPPED_INTENT, s.skipMinutes, Event.SESSION_SKIPPED)
            EntryScreen.Result.Test ->
                startSession(packageName, appName, TEST_INTENT, 0, Event.SESSION_TEST)
            EntryScreen.Result.Back -> {
                store.addEvent(Event.WHY_BACK, wallClock(), packageName, appName)
                host.goHome()
            }
            EntryScreen.Result.Left -> {
                // Ушли без ответа: следующее появление приложения снова покажет «Вход».
                if (foreground == packageName) foreground = null
            }
        }
    }

    private fun startSession(packageName: String, appName: String, intent: String, minutes: Int, event: String) {
        val id = UUID.randomUUID().toString()
        val wall = wallClock()
        val test = event == Event.SESSION_TEST
        store.insertSession(id, packageName, appName, intent, minutes, skipped = event == Event.SESSION_SKIPPED, wall)
        store.addEvent(event, wall, packageName, appName, id, if (test) "5 с" else "$minutes мин")
        val session = Session(
            id = id,
            packageName = packageName,
            appName = appName,
            intent = intent,
            test = test,
            checkDueActiveMs = if (test) TEST_MS else minutes * MINUTE_MS,
            resumedAt = clock(),
        )
        sessions[packageName] = session
        if (foreground == packageName) scheduleCheck(session)
    }

    // --- Экран «Проверка» ---

    private fun showCheck(session: Session) {
        if (checkOverlay.shownFor == session.packageName) return
        val s = settings()
        store.addEvent(Event.CHECK_SHOWN, wallClock(), session.packageName, session.appName, session.id)
        checkOverlay.show(session.packageName, session.intent, s.extensionMinutes) { result ->
            checkOverlay.hide()
            DebugLog.add("engine", "«Проверка» → $result")
            val now = clock()
            when (result) {
                CheckOverlay.Result.Done -> finish(session, Outcome.DONE)
                CheckOverlay.Result.Distracted -> finish(session, Outcome.DISTRACTED)
                is CheckOverlay.Result.Extend -> {
                    session.ignoredCount = 0
                    session.checkDueActiveMs = session.activeNow(now) + result.minutes * MINUTE_MS
                    store.addExtension(session.id, result.minutes)
                    store.setIgnoredCount(session.id, 0)
                    store.addEvent(
                        Event.EXTENDED, wallClock(), session.packageName, session.appName, session.id,
                        "+${result.minutes} мин",
                    )
                    scheduleCheck(session)
                }
                CheckOverlay.Result.Ignored -> {
                    session.ignoredCount++
                    store.setIgnoredCount(session.id, session.ignoredCount)
                    store.addEvent(
                        Event.CHECK_IGNORED, wallClock(), session.packageName, session.appName, session.id,
                        "${session.ignoredCount} из ${s.ignoresBeforeKick}",
                    )
                    if (session.ignoredCount >= s.ignoresBeforeKick) {
                        finish(session, Outcome.KICKED)
                    } else {
                        val repeatMs = if (session.test) TEST_MS else s.ignoreRepeatMinutes * MINUTE_MS
                        session.checkDueActiveMs = session.activeNow(now) + repeatMs
                        scheduleCheck(session)
                    }
                }
            }
        }
    }

    /** Итог по «Проверке»: записать и уйти на рабочий стол. */
    private fun finish(session: Session, outcome: Outcome) {
        close(session, outcome, wallClock())
        sessions.remove(session.packageName)
        host.goHome()
    }

    private fun close(session: Session, outcome: Outcome, endedAt: Long) {
        if (foreground == session.packageName) handler.removeCallbacks(checkRunnable)
        val active = session.activeSeconds(clock())
        store.closeSession(session.id, outcome, endedAt, active)
        store.addEvent(Event.SESSION_ENDED, endedAt, session.packageName, session.appName, session.id, outcome.code)
        DebugLog.add("engine", "сессия ${session.packageName} закрыта: ${outcome.code}, активно $active с")
    }

    // --- Прочее ---

    /** Забыть сессию приложения: при следующем входе снова «Вход» (кнопка проверки во Flutter). */
    fun resetSession(packageName: String) {
        val session = sessions.remove(packageName) ?: return
        handler.removeCallbacks(checkRunnable)
        val wall = wallClock()
        store.closeSession(session.id, Outcome.LEFT, session.leftAtWall ?: wall, session.activeSeconds(clock()))
        store.addEvent(Event.SESSION_RESET, wall, packageName, session.appName, session.id)
        DebugLog.add("engine", "сессия $packageName сброшена вручную")
    }

    /** Служба отключается: убрать окна, закрыть открытые сессии. */
    fun release() {
        handler.removeCallbacks(checkRunnable)
        if (entryFor != null) host.hideEntry()
        entryFor = null
        checkOverlay.hide()
        val now = clock()
        for (session in sessions.values) {
            store.closeSession(session.id, Outcome.LEFT, session.leftAtWall ?: wallClock(), session.activeSeconds(now))
        }
        sessions.clear()
        foreground = null
    }

    companion object {
        const val SKIPPED_INTENT = "— пропущено —"
        const val TEST_INTENT = "— тест (5 секунд) —"
        private const val MINUTE_MS = 60_000L
        private const val TEST_MS = 5_000L
    }
}
