package io.github.evgeniytsupikov.purpose.core.settings

/** Interface languages (owner's decision): Russian, English, Ukrainian, German. */
object AppLanguage {

    val SUPPORTED = listOf("ru", "en", "uk", "de")

    /** [code] if it is a supported language, else null. */
    fun parse(code: String?): String? = code?.trim()?.lowercase()?.takeIf { it in SUPPORTED }
}
