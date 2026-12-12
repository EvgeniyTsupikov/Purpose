package io.github.evgeniytsupikov.purpose.session

import android.content.ContentValues
import io.github.evgeniytsupikov.purpose.core.db.PurposeDatabase
import io.github.evgeniytsupikov.purpose.core.db.longOrNull
import io.github.evgeniytsupikov.purpose.core.db.stringOrNull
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

    override fun closeOrphans(): Int {
        val closed = db.writableDatabase.update(
            TABLE,
            ContentValues().apply { put("outcome", Outcome.LEFT.code) },
            "outcome IS NULL",
            null,
        )
        db.writableDatabase.execSQL(
            "UPDATE $TABLE SET ended_at = started_at + active_seconds * 1000 WHERE ended_at IS NULL",
        )
        return closed
    }

    override fun list(limit: Int): List<Map<String, Any?>> =
        db.readableDatabase.query(TABLE, null, null, null, null, null, "started_at DESC", limit.toString())
            .use { c ->
                buildList {
                    while (c.moveToNext()) {
                        val extensions = JSONArray(c.stringOrNull("extensions") ?: "[]")
                        add(
                            mapOf(
                                "id" to c.stringOrNull("id"),
                                "appPackage" to c.stringOrNull("app_package"),
                                "appName" to c.stringOrNull("app_name"),
                                "intent" to c.stringOrNull("intent"),
                                "plannedMinutes" to c.longOrNull("planned_minutes"),
                                "extensions" to List(extensions.length()) { extensions.getInt(it) },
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

    private companion object {
        const val TABLE = "sessions"
    }
}
