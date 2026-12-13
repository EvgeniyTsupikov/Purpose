package io.github.evgeniytsupikov.purpose.export

import io.github.evgeniytsupikov.purpose.session.Outcome

/**
 * A closed session read from an export file (spec, section 6 fields).
 * A session that was still running in the file arrives as [Outcome.LEFT]:
 * its timer cannot continue on another run or phone.
 */
data class ImportedSession(
    val id: String,
    val appPackage: String,
    val appName: String,
    val intent: String,
    /** 0 — a test session. */
    val plannedMinutes: Int,
    val extensions: List<Int>,
    val startedAt: Long,
    val endedAt: Long,
    val activeSeconds: Long,
    val outcome: Outcome,
    val skipped: Boolean,
    val ignoredCount: Int,
)
