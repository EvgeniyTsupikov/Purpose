package io.github.evgeniytsupikov.purpose.session

import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase
import io.github.evgeniytsupikov.purpose.core.db.PurposeDatabase
import io.github.evgeniytsupikov.purpose.core.db.longOrNull
import io.github.evgeniytsupikov.purpose.core.db.stringOrNull
import io.github.evgeniytsupikov.purpose.export.ImportedSession
import org.json.JSONArray

/** [SessionStore] on the `sessions` table of [PurposeDatabase]. */
class SqliteSessionStore(private val db: PurposeDatabase) : SessionStore {

    override fun insert(
        id: String,
        appPackage: String,
        appName: String,
        intent: String,
        plannedMinutes: Int,
        skipped: Boolean,
        startedAt: Long,
    ) {
        db.writableDatabase.insertOrThrow(
            TABLE,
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

    override fun insertImported(session: ImportedSession): Boolean =
        db.writableDatabase.insertWithOnConflict(
            TABLE,
            null,
            ContentValues().apply {
                put("id", session.id)
                put("app_package", session.appPackage)
                put("app_name", session.appName)
                put("intent", session.intent)
                put("planned_minutes", session.plannedMinutes)
                put("extensions", JSONArray(session.extensions).toString())
                put("started_at", session.startedAt)
                put("ended_at", session.endedAt)
                put("active_seconds", session.activeSeconds)
                put("outcome", session.outcome.code)
                put("skipped", if (session.skipped) 1 else 0)
                put("ignored_count", session.ignoredCount)
            },
            SQLiteDatabase.CONFLICT_IGNORE,
        ) != -1L

    override fun updateProgress(id: String, activeSeconds: Long, lastSeenAt: Long) = update(id) {
        put("active_seconds", activeSeconds)
        put("ended_at", lastSeenAt)
    }

    override fun close(id: String, outcome: Outcome, endedAt: Long, activeSeconds: Long) = update(id) {
        put("outcome", outcome.code)
        put("ended_at", endedAt)
        put("active_seconds", activeSeconds)
    }

    override fun addExtension(id: String, minutes: Int) {
        val current = db.readableDatabase
            .query(TABLE, arrayOf("extensions"), "id = ?", arrayOf(id), null, null, null)
            .use { c -> if (c.moveToFirst()) JSONArray(c.getString(0)) else return }
        current.put(minutes)
        update(id) { put("extensions", current.toString()) }
    }

    override fun setIgnoredCount(id: String, count: Int) = update(id) { put("ignored_count", count) }

    override fun openSessions(): List<OpenSession> =
        db.readableDatabase.query(TABLE, null, "outcome IS NULL", null, null, null, "started_at ASC")
            .use { c ->
                buildList {
                    while (c.moveToNext()) {
                        add(
                            OpenSession(
                                id = c.stringOrNull("id") ?: continue,
                                appPackage = c.stringOrNull("app_package") ?: continue,
                                appName = c.stringOrNull("app_name") ?: "",
                                intent = c.stringOrNull("intent") ?: "",
                                plannedMinutes = (c.longOrNull("planned_minutes") ?: 0L).toInt(),
                                extensions = c.intList("extensions"),
                                startedAt = c.longOrNull("started_at") ?: 0L,
                                lastSeenAt = c.longOrNull("ended_at"),
                                activeSeconds = c.longOrNull("active_seconds") ?: 0L,
                                ignoredCount = (c.longOrNull("ignored_count") ?: 0L).toInt(),
                            ),
                        )
                    }
                }
            }

    override fun list(limit: Int, since: Long?): List<Map<String, Any?>> =
        db.readableDatabase.query(
            TABLE,
            null,
            since?.let { "started_at >= ?" },
            since?.let { arrayOf(it.toString()) },
            null,
            null,
            "started_at DESC",
            limit.toString(),
        )
            .use { c ->
                buildList {
                    while (c.moveToNext()) {
                        add(
                            mapOf(
                                "id" to c.stringOrNull("id"),
                                "appPackage" to c.stringOrNull("app_package"),
                                "appName" to c.stringOrNull("app_name"),
                                "intent" to c.stringOrNull("intent"),
                                "plannedMinutes" to c.longOrNull("planned_minutes"),
                                "extensions" to c.intList("extensions"),
                                "startedAt" to c.longOrNull("started_at"),
                                "endedAt" to c.longOrNull("ended_at"),
                                "activeSeconds" to c.longOrNull("active_seconds"),
                                "outcome" to c.stringOrNull("outcome"),
                                "skipped" to (c.longOrNull("skipped") == 1L),
                                "ignoredCount" to c.longOrNull("ignored_count"),
                            ),
                        )
                    }
                }
            }

    private fun update(id: String, values: ContentValues.() -> Unit) {
        db.writableDatabase.update(TABLE, ContentValues().apply(values), "id = ?", arrayOf(id))
    }

    private fun android.database.Cursor.intList(column: String): List<Int> {
        val array = JSONArray(stringOrNull(column) ?: "[]")
        return List(array.length()) { array.getInt(it) }
    }

    private companion object {
        const val TABLE = "sessions"
    }
}
