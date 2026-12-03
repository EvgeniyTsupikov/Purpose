package io.github.evgeniytsupikov.purpose.debug

import java.text.SimpleDateFormat
import java.util.ArrayDeque
import java.util.Date
import java.util.Locale

/**
 * Журнал отладки в памяти: события окон и решения службы, чтобы разбирать
 * поведение на телефоне без компьютера и logcat. Смотреть — во Flutter,
 * экран «Отладка». Теряется при перезапуске процесса.
 *
 * Не записывать сюда тексты задач и другой пользовательский контент.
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

    /** Новые записи — первыми. */
    @Synchronized
    fun snapshot(): List<String> = entries.toList().asReversed()

    @Synchronized
    fun clear() = entries.clear()
}
