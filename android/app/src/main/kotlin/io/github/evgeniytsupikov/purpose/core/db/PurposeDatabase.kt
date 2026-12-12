package io.github.evgeniytsupikov.purpose.core.db

import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

/**
 * The `purpose.db` SQLite file (no Room): schema and migrations only.
 * Tables are read and written by their feature stores:
 * `sessions` — [io.github.evgeniytsupikov.purpose.session.SqliteSessionStore],
 * `events` — [io.github.evgeniytsupikov.purpose.journal.SqliteEventLog].
 *
 * Kotlin is the only writer; Flutter reads through the MethodChannel.
 * Times are epoch ms (UTC). Called on the main thread: writes are short.
 */
class PurposeDatabase private constructor(context: Context) :
    SQLiteOpenHelper(context, NAME, null, VERSION) {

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
        // Add migrations here, version by version. Never drop user data.
    }

    companion object {
        private const val NAME = "purpose.db"
        private const val VERSION = 1

        @Volatile
        private var instance: PurposeDatabase? = null

        /** One instance per process (the service and the Flutter screen share the process). */
        fun get(context: Context): PurposeDatabase =
            instance ?: synchronized(this) {
                instance ?: PurposeDatabase(context.applicationContext).also { instance = it }
            }
    }
}

/** Nullable column readers. */
fun Cursor.stringOrNull(column: String): String? {
    val i = getColumnIndexOrThrow(column)
    return if (isNull(i)) null else getString(i)
}

fun Cursor.longOrNull(column: String): Long? {
    val i = getColumnIndexOrThrow(column)
    return if (isNull(i)) null else getLong(i)
}
