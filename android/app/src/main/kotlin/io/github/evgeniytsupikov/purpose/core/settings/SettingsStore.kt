package io.github.evgeniytsupikov.purpose.core.settings

import android.content.Context

/**
 * Settings persisted in SharedPreferences. The service reads [current] on every event,
 * so a change from Flutter applies at once. For now only the master switch is stored;
 * the rest comes from [PurposeSettings.DEFAULT] (stage 3 adds the others).
 */
class SettingsStore(context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    /** Master switch: false — Purpose shows nothing, the service only watches. */
    var enabled: Boolean
        get() = prefs.getBoolean(KEY_ENABLED, true)
        set(value) = prefs.edit().putBoolean(KEY_ENABLED, value).apply()

    fun current(): PurposeSettings = PurposeSettings.DEFAULT.copy(enabled = enabled)

    private companion object {
        const val FILE = "purpose_settings"
        const val KEY_ENABLED = "enabled"
    }
}
