package io.github.evgeniytsupikov.purpose.core.settings

/**
 * [PurposeSettings] ↔ a plain map with the spec's camelCase keys — the channel format
 * (`getSettings` / `setSettings`) and the `settings` object of the export file.
 * Pure Kotlin: covered by unit tests.
 */
object SettingsCodec {

    fun toMap(settings: PurposeSettings): Map<String, Any> = mapOf(
        "enabled" to settings.enabled,
        "trackedPackages" to settings.trackedPackages.sorted(),
        "entryMinutes" to settings.entryMinutes,
        "extensionMinutes" to settings.extensionMinutes,
        "skipEnabled" to settings.skipEnabled,
        "skipMinutes" to settings.skipMinutes,
        "pauseThresholdMinutes" to settings.pauseThresholdMinutes,
        "ignoreRepeatMinutes" to settings.ignoreRepeatMinutes,
        "ignoresBeforeKick" to settings.ignoresBeforeKick,
    )

    /** null — a field is missing, has the wrong type, or the values are out of range. */
    fun fromMap(map: Map<*, *>): PurposeSettings? {
        val settings = PurposeSettings(
            enabled = map["enabled"] as? Boolean ?: return null,
            trackedPackages = strings(map["trackedPackages"])?.toSet() ?: return null,
            entryMinutes = ints(map["entryMinutes"]) ?: return null,
            extensionMinutes = ints(map["extensionMinutes"]) ?: return null,
            skipEnabled = map["skipEnabled"] as? Boolean ?: return null,
            skipMinutes = int(map["skipMinutes"]) ?: return null,
            pauseThresholdMinutes = int(map["pauseThresholdMinutes"]) ?: return null,
            ignoreRepeatMinutes = int(map["ignoreRepeatMinutes"]) ?: return null,
            ignoresBeforeKick = int(map["ignoresBeforeKick"]) ?: return null,
        )
        return settings.takeIf { it.isValid() }
    }

    /** Whole numbers only (the channel sends Int or Long; JSON may give Double). */
    private fun int(value: Any?): Int? = when (value) {
        is Int -> value
        is Long -> value.takeIf { it in Int.MIN_VALUE..Int.MAX_VALUE }?.toInt()
        is Double -> value.takeIf { it % 1.0 == 0.0 && it in -1e9..1e9 }?.toInt()
        else -> null
    }

    private fun ints(value: Any?): List<Int>? =
        (value as? List<*>)?.map { int(it) ?: return null }

    private fun strings(value: Any?): List<String>? =
        (value as? List<*>)?.map { (it as? String)?.takeIf(String::isNotBlank) ?: return null }
}
