package io.github.evgeniytsupikov.purpose.core.settings

import android.content.Context

/**
 * Settings persisted in SharedPreferences. The service reads [current] on every event
 * (SharedPreferences keeps them in memory), so a change from Flutter applies at once.
 * Missing or broken values fall back to [PurposeSettings.DEFAULT].
 */
class SettingsStore(context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    /** Master switch: false — Purpose shows nothing, the service only watches. */
    var enabled: Boolean
        get() = prefs.getBoolean(KEY_ENABLED, true)
        set(value) = prefs.edit().putBoolean(KEY_ENABLED, value).apply()

    /** Interface language chosen by the user; null — not chosen yet (first launch). */
    var language: String?
        get() = AppLanguage.parse(prefs.getString(KEY_LANGUAGE, null))
        set(value) = prefs.edit().putString(KEY_LANGUAGE, AppLanguage.parse(value)).apply()

    fun current(): PurposeSettings {
        val d = PurposeSettings.DEFAULT
        val loaded = PurposeSettings(
            enabled = enabled,
            trackedPackages = prefs.getStringSet(KEY_TRACKED, null)?.toSet() ?: d.trackedPackages,
            entryMinutes = prefs.getString(KEY_ENTRY, null)?.let(::parseInts) ?: d.entryMinutes,
            extensionMinutes = prefs.getString(KEY_EXTENSION, null)?.let(::parseInts) ?: d.extensionMinutes,
            skipEnabled = prefs.getBoolean(KEY_SKIP_ENABLED, d.skipEnabled),
            skipMinutes = prefs.getInt(KEY_SKIP_MINUTES, d.skipMinutes),
            pauseThresholdMinutes = prefs.getInt(KEY_PAUSE, d.pauseThresholdMinutes),
            ignoreRepeatMinutes = prefs.getInt(KEY_IGNORE_REPEAT, d.ignoreRepeatMinutes),
            ignoresBeforeKick = prefs.getInt(KEY_KICK, d.ignoresBeforeKick),
        )
        return if (loaded.isValid()) loaded else d.copy(enabled = enabled)
    }

    /** Saves everything, including [PurposeSettings.enabled]. Invalid settings are refused. */
    fun save(settings: PurposeSettings): Boolean {
        if (!settings.isValid()) return false
        // commit, not apply: the service reads the settings right after, on the same thread.
        return prefs.edit()
            .putBoolean(KEY_ENABLED, settings.enabled)
            .putStringSet(KEY_TRACKED, HashSet(settings.trackedPackages))
            .putString(KEY_ENTRY, settings.entryMinutes.joinToString(","))
            .putString(KEY_EXTENSION, settings.extensionMinutes.joinToString(","))
            .putBoolean(KEY_SKIP_ENABLED, settings.skipEnabled)
            .putInt(KEY_SKIP_MINUTES, settings.skipMinutes)
            .putInt(KEY_PAUSE, settings.pauseThresholdMinutes)
            .putInt(KEY_IGNORE_REPEAT, settings.ignoreRepeatMinutes)
            .putInt(KEY_KICK, settings.ignoresBeforeKick)
            .commit()
    }

    private fun parseInts(text: String): List<Int>? =
        text.split(',').map { it.trim().toIntOrNull() ?: return null }

    private companion object {
        const val FILE = "purpose_settings"
        const val KEY_ENABLED = "enabled"
        const val KEY_TRACKED = "tracked_packages"
        const val KEY_ENTRY = "entry_minutes"
        const val KEY_EXTENSION = "extension_minutes"
        const val KEY_SKIP_ENABLED = "skip_enabled"
        const val KEY_SKIP_MINUTES = "skip_minutes"
        const val KEY_PAUSE = "pause_threshold_minutes"
        const val KEY_IGNORE_REPEAT = "ignore_repeat_minutes"
        const val KEY_KICK = "ignores_before_kick"
        const val KEY_LANGUAGE = "language"
    }
}
