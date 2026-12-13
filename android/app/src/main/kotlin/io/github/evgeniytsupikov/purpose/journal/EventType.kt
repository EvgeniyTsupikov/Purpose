package io.github.evgeniytsupikov.purpose.journal

/**
 * Event types of the journal feed, stored as-is in the `events` table.
 * User-facing labels live in Flutter (`lib/features/journal/journal_labels.dart`).
 */
object EventType {
    const val SERVICE_ON = "service_on"
    const val SERVICE_OFF = "service_off"
    const val PURPOSE_ON = "purpose_on"
    const val PURPOSE_OFF = "purpose_off"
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
    const val DATA_IMPORTED = "data_imported"
}
