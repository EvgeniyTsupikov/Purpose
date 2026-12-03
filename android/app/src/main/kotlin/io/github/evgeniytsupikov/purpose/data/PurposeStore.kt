package io.github.evgeniytsupikov.purpose.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import org.json.JSONArray

/**
 * Локальное хранилище Purpose: файл `purpose.db` (SQLite, без Room).
 * Единственный писатель — нативная часть; Flutter читает через MethodChannel.
 *
 * - `sessions` — журнал сессий (ТЗ, раздел 6);
 * - `events` — лента событий: понятная хронология для пользователя.
 *
 * Время — epoch ms (UTC). Вызывается из главного потока: записи короткие.
 */
class PurposeStore private constructor(context: Context) :
    SQLiteOpenHelper(context, DB_NAME, null, DB_VERSION) {

    /** Итог сессии (ТЗ, раздел 6). null в БД — сессия ещё идёт. */
    enum class Outcome(val code: String) { DONE("done"), DISTRACTED("distracted"), KICKED("kicked"), LEFT("left") }

    /** Типы событий ленты. Тексты для пользователя — во Flutter (`journal_page.dart`). */
    object Event {
        const val SERVICE_ON = "service_on"
        const val SERVICE_OFF = "service_off"
        const val WHY_SHOWN = "why_shown"
        const val WHY_BACK = "why_back"
        const val SESSION_STARTED = "session_started"
        const val SESSION_SKIPPED = "session_skipped"
        const val SESSION_TEST = "session_test"
        const val CHECK_SHOWN = "check_shown"
        const val EXTENDED = "extended"
        const val CHECK_IGNORED = "check_ignored"
        const val APP_LEFT = "app_left"
        const val APP_RETURNED = "app_returned"
        const val SESSION_ENDED = "session_ended"
        const val SESSION_RESET = "session_reset"
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE sessions (
                id TEXT PRIMARY KEY,
                app_package TEXT NOT NULL,
                app_name TEXT NOT NULL,
                intent TEXT NOT NULL,
                planned_minutes INTEGER NOT NULL,
                extensions TEXT NOT NULL DEFAULT '[]',
                started_at INTEGER NOT NULL,
                ended_at INTEGER,
                active_seconds INTEGER NOT NULL DEFAULT 0,
                outcome TEXT,
                skipped INTEGER NOT NULL DEFAULT 0,
                ignored_count INTEGER NOT NULL DEFAULT 0
            )
            """.trimIndent(),
        )
        db.execSQL("CREATE INDEX sessions_started_at ON sessions(started_at)")
        db.execSQL(
            """
            CREATE TABLE events (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                at INTEGER NOT NULL,
                type TEXT NOT NULL,
                app_package TEXT,
                app_name TEXT,
                session_id TEXT,
                details TEXT
            )
            """.trimIndent(),
        )
        db.execSQL("CREATE INDEX events_at ON events(at)")
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // Миграции добавлять здесь по версиям; данные не удалять.
    }

    // --- Сессии ---

    fun insertSession(
        id: String,
        appPackage: String,
        appName: String,
        intent: String,
        plannedMinutes: Int,
        skipped: Boolean,
        startedAt: Long,
    ) {
        writableDatabase.insertOrThrow(
            "sessions",
            null,
            ContentValues().apply {
                put("id", id)
                put("app_package", appPackage)
                put("app_name", appName)
                put("intent", intent)
                put("planned_minutes", plannedMinutes)
                put("started_at", startedAt)
                put("skipped", if (skipped) 1 else 0)
            },
        )
    }

    /**
     * Промежуточное сохранение (на каждой паузе): если процесс убьют,
     * в журнале останется последнее известное время.
     */
    fun updateProgress(id: String, activeSeconds: Long, lastSeenAt: Long) {
        writableDatabase.update(
            "sessions",
            ContentValues().apply {
                put("active_seconds", activeSeconds)
                put("ended_at", lastSeenAt)
            },
            "id = ?",
            arrayOf(id),
        )
    }

    fun closeSession(id: String, outcome: Outcome, endedAt: Long, activeSeconds: Long) {
        writableDatabase.update(
            "sessions",
            ContentValues().apply {
                put("outcome", outcome.code)
                put("ended_at", endedAt)
                put("active_seconds", activeSeconds)
            },
            "id = ?",
            arrayOf(id),
        )
    }

    /** Продление («Нужно ещё»): дописывает минуты в `extensions`. */
    fun addExtension(id: String, minutes: Int) {
        val db = writableDatabase
        val current = db.query("sessions", arrayOf("extensions"), "id = ?", arrayOf(id), null, null, null)
            .use { c -> if (c.moveToFirst()) JSONArray(c.getString(0)) else return }
        current.put(minutes)
        db.update("sessions", ContentValues().apply { put("extensions", current.toString()) }, "id = ?", arrayOf(id))
    }

    fun setIgnoredCount(id: String, count: Int) {
        writableDatabase.update(
            "sessions",
            ContentValues().apply { put("ignored_count", count) },
            "id = ?",
            arrayOf(id),
        )
    }

    /**
     * Сессии без итога, оставшиеся после перезапуска службы/процесса:
     * движок о них уже не знает — закрываем как `left` с последним известным временем.
     */
    fun closeOrphans(): Int =
        writableDatabase.update(
            "sessions",
            ContentValues().apply { put("outcome", Outcome.LEFT.code) },
            "outcome IS NULL",
            null,
        ).also {
            writableDatabase.execSQL(
                "UPDATE sessions SET ended_at = started_at + active_seconds * 1000 WHERE ended_at IS NULL",
            )
        }

    /** Новые первыми. Формат — как в ТЗ (camelCase), для Flutter и экспорта. */
    fun sessions(limit: Int): List<Map<String, Any?>> =
        readableDatabase.query(
            "sessions", null, null, null, null, null, "started_at DESC", limit.toString(),
        ).use { c ->
            buildList {
                while (c.moveToNext()) {
                    fun str(col: String) = c.getString(c.getColumnIndexOrThrow(col))
                    fun long(col: String): Long? {
                        val i = c.getColumnIndexOrThrow(col)
                        return if (c.isNull(i)) null else c.getLong(i)
                    }
                    val extensions = JSONArray(str("extensions"))
                    add(
                        mapOf(
                            "id" to str("id"),
                            "appPackage" to str("app_package"),
                            "appName" to str("app_name"),
                            "intent" to str("intent"),
                            "plannedMinutes" to long("planned_minutes"),
                            "extensions" to List(extensions.length()) { extensions.getInt(it) },
                            "startedAt" to long("started_at"),
                            "endedAt" to long("ended_at"),
                            "activeSeconds" to long("active_seconds"),
                            "outcome" to str("outcome"),
                            "skipped" to (long("skipped") == 1L),
                            "ignoredCount" to long("ignored_count"),
                        ),
                    )
                }
            }
        }

    // --- Лента событий ---

    fun addEvent(
        type: String,
        at: Long,
        appPackage: String? = null,
        appName: String? = null,
        sessionId: String? = null,
        details: String? = null,
    ) {
        writableDatabase.insert(
            "events",
            null,
            ContentValues().apply {
                put("at", at)
                put("type", type)
                put("app_package", appPackage)
                put("app_name", appName)
                put("session_id", sessionId)
                put("details", details)
            },
        )
        trimEvents()
    }

    /** Новые первыми. */
    fun events(limit: Int): List<Map<String, Any?>> =
        readableDatabase.query(
            "events", null, null, null, null, null, "at DESC, id DESC", limit.toString(),
        ).use { c ->
            buildList {
                while (c.moveToNext()) {
                    fun str(col: String): String? {
                        val i = c.getColumnIndexOrThrow(col)
                        return if (c.isNull(i)) null else c.getString(i)
                    }
                    add(
                        mapOf(
                            "at" to c.getLong(c.getColumnIndexOrThrow("at")),
                            "type" to str("type"),
                            "appPackage" to str("app_package"),
                            "appName" to str("app_name"),
                            "sessionId" to str("session_id"),
                            "details" to str("details"),
                        ),
                    )
                }
            }
        }

    /** Лента не растёт бесконечно: храним последние [MAX_EVENTS]. Журнал сессий не обрезается. */
    private fun trimEvents() {
        writableDatabase.execSQL(
            "DELETE FROM events WHERE id <= (SELECT id FROM events ORDER BY id DESC LIMIT 1 OFFSET $MAX_EVENTS)",
        )
    }

    companion object {
        private const val DB_NAME = "purpose.db"
        private const val DB_VERSION = 1
        private const val MAX_EVENTS = 5000

        @Volatile
        private var instance: PurposeStore? = null

        /** Один экземпляр на процесс (служба и Flutter-экран живут в одном процессе). */
        fun get(context: Context): PurposeStore =
            instance ?: synchronized(this) {
                instance ?: PurposeStore(context.applicationContext).also { instance = it }
            }
    }
}
