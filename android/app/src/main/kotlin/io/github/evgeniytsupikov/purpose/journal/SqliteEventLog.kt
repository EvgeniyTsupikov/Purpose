package io.github.evgeniytsupikov.purpose.journal

import android.content.ContentValues
import io.github.evgeniytsupikov.purpose.core.db.PurposeDatabase
import io.github.evgeniytsupikov.purpose.core.db.stringOrNull

/** [EventLog] on the `events` table of [PurposeDatabase]; keeps the last [MAX_EVENTS]. */
class SqliteEventLog(private val db: PurposeDatabase) : EventLog {

    override fun add(
        type: String,
        at: Long,
        appPackage: String?,
        appName: String?,
        sessionId: String?,
        details: String?,
    ) {
        db.writableDatabase.insert(
            TABLE,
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
        // The feed must not grow forever. The session journal is never trimmed.
        db.writableDatabase.execSQL(
            "DELETE FROM $TABLE WHERE id <= (SELECT id FROM $TABLE ORDER BY id DESC LIMIT 1 OFFSET $MAX_EVENTS)",
        )
    }

    override fun list(limit: Int): List<Map<String, Any?>> =
        db.readableDatabase.query(TABLE, null, null, null, null, null, "at DESC, id DESC", limit.toString())
            .use { c ->
                buildList {
                    while (c.moveToNext()) {
                        add(
                            mapOf(
                                "at" to c.getLong(c.getColumnIndexOrThrow("at")),
                                "type" to c.stringOrNull("type"),
                                "appPackage" to c.stringOrNull("app_package"),
                                "appName" to c.stringOrNull("app_name"),
                                "sessionId" to c.stringOrNull("session_id"),
                                "details" to c.stringOrNull("details"),
                            ),
                        )
                    }
                }
            }

    private companion object {
        const val TABLE = "events"
        const val MAX_EVENTS = 5000
    }
}
