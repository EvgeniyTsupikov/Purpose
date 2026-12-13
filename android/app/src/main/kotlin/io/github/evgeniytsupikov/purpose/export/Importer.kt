package io.github.evgeniytsupikov.purpose.export

import io.github.evgeniytsupikov.purpose.core.settings.PurposeSettings
import io.github.evgeniytsupikov.purpose.journal.EventLog
import io.github.evgeniytsupikov.purpose.journal.EventType
import io.github.evgeniytsupikov.purpose.session.SessionStore

/**
 * Applies a parsed export file. Idempotent: a session whose `id` already exists is skipped,
 * never overwritten. Settings from the file replace the current ones, except the master
 * switch, which stays as it is on this phone.
 */
class Importer(
    private val sessions: SessionStore,
    private val events: EventLog,
    private val currentSettings: () -> PurposeSettings,
    private val saveSettings: (PurposeSettings) -> Boolean,
) {
    data class Result(val imported: Int, val skipped: Int, val settingsApplied: Boolean)

    fun apply(parsed: ExportFormat.Parsed, at: Long): Result {
        var imported = 0
        for (s in parsed.sessions) if (sessions.insertImported(s)) imported++
        val settingsApplied = parsed.settings
            ?.let { saveSettings(it.copy(enabled = currentSettings().enabled)) }
            ?: false
        val result = Result(imported, parsed.sessions.size - imported, settingsApplied)
        // User-facing journal text, hence Russian.
        events.add(
            EventType.DATA_IMPORTED,
            at,
            details = "добавлено ${result.imported}, уже было ${result.skipped}" +
                if (settingsApplied) ", настройки заменены" else "",
        )
        return result
    }
}
