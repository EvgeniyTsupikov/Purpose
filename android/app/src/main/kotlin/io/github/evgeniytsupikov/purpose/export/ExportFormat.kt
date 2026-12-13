package io.github.evgeniytsupikov.purpose.export

import io.github.evgeniytsupikov.purpose.core.settings.PurposeSettings
import io.github.evgeniytsupikov.purpose.core.settings.SettingsCodec
import io.github.evgeniytsupikov.purpose.session.Outcome
import org.json.JSONArray
import org.json.JSONObject

/**
 * The `life-control-export` v1 envelope (spec, section 7; field list — `docs/export-format.md`).
 * Captain's Journal has its own backup (`captains-journal-shared-preferences`, a dump of its
 * preferences inside a ZIP), not a shared envelope, so this one follows the spec.
 *
 * [ImportException] messages are user-facing, hence Russian.
 */
object ExportFormat {
    const val FORMAT = "life-control-export"
    const val VERSION = 1
    const val SOURCE_APP = "purpose"

    /** Bigger files are refused (≈ 15 000 sessions). */
    const val MAX_CHARS = 5_000_000

    class ImportException(message: String) : Exception(message)

    /** A parsed file: sessions (duplicates inside the file already dropped) and optional settings. */
    data class Parsed(val sessions: List<ImportedSession>, val settings: PurposeSettings?)

    /**
     * [sessions] — maps as [io.github.evgeniytsupikov.purpose.session.SessionStore.list] gives them;
     * [exportedAt] — ISO 8601 with offset.
     */
    fun build(
        sessions: List<Map<String, Any?>>,
        settings: PurposeSettings,
        appVersion: String,
        exportedAt: String,
    ): String {
        val list = JSONArray()
        for (s in sessions) list.put(sessionJson(s))
        val data = JSONObject()
            .put("sessions", list)
            .put("settings", JSONObject(SettingsCodec.toMap(settings).mapValues { (_, v) -> json(v) }))
        return JSONObject()
            .put("format", FORMAT)
            .put("formatVersion", VERSION)
            .put("sourceApp", SOURCE_APP)
            .put("sourceAppVersion", appVersion)
            .put("exportedAt", exportedAt)
            .put("data", data)
            .toString(2)
    }

    fun parse(text: String): Parsed {
        if (text.length > MAX_CHARS) throw ImportException("Файл слишком большой")
        val root = try {
            JSONObject(text)
        } catch (_: Exception) {
            throw ImportException("Это не JSON-файл экспорта")
        }
        if (root.optString("format") != FORMAT) throw ImportException("Это не файл экспорта Purpose")
        if (root.optInt("formatVersion", -1) != VERSION) {
            throw ImportException("Версия файла не поддерживается (нужна $VERSION)")
        }
        val data = root.optJSONObject("data") ?: throw ImportException("В файле нет данных")
        val array = data.optJSONArray("sessions") ?: JSONArray()
        val seen = HashSet<String>()
        val sessions = buildList {
            for (i in 0 until array.length()) {
                val obj = array.optJSONObject(i) ?: throw ImportException("Сессия №${i + 1} повреждена")
                val session = session(obj) ?: throw ImportException("Сессия №${i + 1} повреждена")
                if (seen.add(session.id)) add(session)
            }
        }
        val settings = data.optJSONObject("settings")?.let {
            SettingsCodec.fromMap(plain(it)) ?: throw ImportException("Настройки в файле повреждены")
        }
        return Parsed(sessions, settings)
    }

    private fun sessionJson(s: Map<String, Any?>): JSONObject {
        val obj = JSONObject()
        for (key in SESSION_KEYS) obj.put(key, json(s[key]))
        return obj
    }

    private fun session(obj: JSONObject): ImportedSession? {
        val id = obj.optString("id").trim().ifEmpty { return null }
        val appPackage = obj.optString("appPackage").trim().ifEmpty { return null }
        val startedAt = obj.long("startedAt")?.takeIf { it > 0 } ?: return null
        val planned = obj.long("plannedMinutes")?.takeIf { it in 0..PurposeSettings.MAX_MINUTES } ?: return null
        val outcome = if (obj.isNull("outcome")) {
            Outcome.LEFT
        } else {
            Outcome.fromCode(obj.optString("outcome")) ?: return null
        }
        val extensionsArray = obj.optJSONArray("extensions") ?: JSONArray()
        val extensions = List(extensionsArray.length()) {
            extensionsArray.optLong(it, -1).takeIf { m -> m in 1..PurposeSettings.MAX_MINUTES }?.toInt()
                ?: return null
        }
        val active = obj.long("activeSeconds")?.takeIf { it >= 0 } ?: 0L
        return ImportedSession(
            id = id,
            appPackage = appPackage,
            appName = obj.optString("appName").ifBlank { appPackage },
            intent = obj.optString("intent"),
            plannedMinutes = planned.toInt(),
            extensions = extensions,
            startedAt = startedAt,
            endedAt = obj.long("endedAt")?.takeIf { it >= startedAt } ?: (startedAt + active * 1000),
            activeSeconds = active,
            outcome = outcome,
            skipped = obj.optBoolean("skipped", false),
            ignoredCount = obj.long("ignoredCount")?.takeIf { it in 0..1000 }?.toInt() ?: 0,
        )
    }

    /** A whole number field; null — missing, null, or not a whole number. */
    private fun JSONObject.long(key: String): Long? {
        if (!has(key) || isNull(key)) return null
        val n = opt(key) as? Number ?: return null
        val d = n.toDouble()
        return if (d % 1.0 == 0.0) n.toLong() else null
    }

    /** Kotlin value → JSON value (null → JSONObject.NULL, lists → JSONArray). */
    private fun json(value: Any?): Any = when (value) {
        null -> JSONObject.NULL
        is List<*> -> JSONArray().apply { value.forEach { put(json(it)) } }
        else -> value
    }

    /** JSONObject → plain map with lists (for [SettingsCodec]). */
    private fun plain(obj: JSONObject): Map<String, Any?> =
        obj.keys().asSequence().associateWith { key ->
            when (val v = obj.opt(key)) {
                is JSONArray -> List(v.length()) { v.opt(it) }
                JSONObject.NULL -> null
                else -> v
            }
        }

    private val SESSION_KEYS = listOf(
        "id", "appPackage", "appName", "intent", "plannedMinutes", "extensions",
        "startedAt", "endedAt", "activeSeconds", "outcome", "skipped", "ignoredCount",
    )
}
