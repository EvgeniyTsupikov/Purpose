package io.github.evgeniytsupikov.purpose.core.debug

import java.text.SimpleDateFormat
import java.util.ArrayDeque
import java.util.Date
import java.util.Locale

/**
 * In-memory debug log: window events and service decisions, so behaviour can be
 * diagnosed on the phone without a computer or logcat. Shown in Flutter on the
 * debug log screen. Lost when the process restarts.
 *
 * Never write task texts or other user content here.
 */
object DebugLog {

    private const val CAPACITY = 300
    private val entries = ArrayDeque<String>(CAPACITY)
    private val timeFormat = SimpleDateFormat("HH:mm:ss.SSS", Locale.US)

    @Synchronized
    fun add(tag: String, message: String) {
        if (entries.size == CAPACITY) entries.removeFirst()
        entries.addLast("${timeFormat.format(Date())} [$tag] $message")
    }

    /** Newest entries first. */
    @Synchronized
    fun snapshot(): List<String> = entries.toList().asReversed()

    @Synchronized
    fun clear() = entries.clear()
}
