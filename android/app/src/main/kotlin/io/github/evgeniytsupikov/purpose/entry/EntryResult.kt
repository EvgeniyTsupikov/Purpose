package io.github.evgeniytsupikov.purpose.entry

/** What the user chose on the Entry screen. */
sealed interface EntryResult {
    /** "Start": a task and a time limit. */
    data class Start(val intent: String, val minutes: Int) : EntryResult

    /** "Skip": enter without a task for `skipMinutes`. */
    data object Skip : EntryResult

    /** "Test (5 seconds)": enter without a task; the Check screen appears after 5 seconds. */
    data object Test : EntryResult

    /** "Back": no entering without a task — go to the home screen. */
    data object Back : EntryResult

    /** The screen went away without an answer (Home, Recents, another app, screen off). */
    data object Left : EntryResult
}
