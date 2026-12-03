package io.github.evgeniytsupikov.purpose.data

/**
 * Настройки Purpose (раздел 5 ТЗ). Значения по умолчанию — из ТЗ.
 *
 * Этап 1: используются только значения по умолчанию ([DEFAULT]).
 * Этап 3: хранение в SharedPreferences и редактирование из Flutter.
 */
data class PurposeSettings(
    val enabled: Boolean = true,
    val trackedPackages: Set<String> = setOf(INSTAGRAM),
    val entryMinutes: List<Int> = listOf(5, 15, 30),
    val extensionMinutes: List<Int> = listOf(1, 5),
    val skipEnabled: Boolean = true,
    val skipMinutes: Int = 15,
    val pauseThresholdMinutes: Int = 5,
    val ignoreRepeatMinutes: Int = 1,
    val ignoresBeforeKick: Int = 2,
) {
    companion object {
        const val INSTAGRAM = "com.instagram.android"
        const val YOUTUBE = "com.google.android.youtube"

        /** Этап 1: только Instagram, остальное — по ТЗ. */
        val DEFAULT = PurposeSettings()
    }
}
