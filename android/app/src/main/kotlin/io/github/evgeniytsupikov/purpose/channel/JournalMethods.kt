package io.github.evgeniytsupikov.purpose.channel

import android.content.Context
import io.github.evgeniytsupikov.purpose.core.db.PurposeDatabase
import io.github.evgeniytsupikov.purpose.journal.SqliteEventLog
import io.github.evgeniytsupikov.purpose.session.SqliteSessionStore

/** Session journal and event feed for the Flutter journal screen. */
object JournalMethods {

    fun handlers(context: Context): Map<String, MethodHandler> {
        val db = PurposeDatabase.get(context)
        return mapOf(
            "getSessions" to { call, result ->
                val limit = call.argument<Int>("limit") ?: 200
                val since = call.argument<Number>("since")?.toLong()
                result.success(SqliteSessionStore(db).list(limit, since))
            },
            "getEvents" to { call, result ->
                result.success(SqliteEventLog(db).list(call.argument<Int>("limit") ?: 500))
            },
        )
    }
}
