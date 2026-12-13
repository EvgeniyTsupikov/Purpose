package io.github.evgeniytsupikov.purpose.channel

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import io.flutter.plugin.common.MethodChannel
import io.github.evgeniytsupikov.purpose.core.db.PurposeDatabase
import io.github.evgeniytsupikov.purpose.core.debug.DebugLog
import io.github.evgeniytsupikov.purpose.core.settings.SettingsStore
import io.github.evgeniytsupikov.purpose.export.ExportFormat
import io.github.evgeniytsupikov.purpose.export.Importer
import io.github.evgeniytsupikov.purpose.journal.SqliteEventLog
import io.github.evgeniytsupikov.purpose.session.SqliteSessionStore
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Export / import (spec, section 7): share, save to a file, import from a file.
 * Needs the Activity for the system file pickers: [MainActivity] forwards [onActivityResult].
 * Error messages are user-facing, hence Russian.
 */
class ExportMethods(private val activity: Activity) {

    private var pending: MethodChannel.Result? = null

    fun handlers(): Map<String, MethodHandler> = mapOf(
        "shareExport" to { _, result -> share(result) },
        "saveExport" to { _, result ->
            pick(
                REQ_SAVE,
                Intent(Intent.ACTION_CREATE_DOCUMENT)
                    .addCategory(Intent.CATEGORY_OPENABLE)
                    .setType(MIME)
                    .putExtra(Intent.EXTRA_TITLE, fileName()),
                result,
            )
        },
        "importFile" to { _, result ->
            pick(
                REQ_IMPORT,
                Intent(Intent.ACTION_OPEN_DOCUMENT)
                    .addCategory(Intent.CATEGORY_OPENABLE)
                    .setType("*/*")
                    .putExtra(Intent.EXTRA_MIME_TYPES, arrayOf(MIME, "text/plain", "application/octet-stream")),
                result,
            )
        },
    )

    /** true — the request was ours. Answers: save — `bool`, import — result map or null (cancelled). */
    fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?): Boolean {
        if (requestCode != REQ_SAVE && requestCode != REQ_IMPORT) return false
        val result = pending ?: return true
        pending = null
        val uri = data?.data
        if (resultCode != Activity.RESULT_OK || uri == null) {
            result.success(if (requestCode == REQ_SAVE) false else null)
            return true
        }
        try {
            if (requestCode == REQ_SAVE) {
                write(uri, exportJson())
                DebugLog.add("export", "saved")
                result.success(true)
            } else {
                result.success(import(read(uri)))
            }
        } catch (e: ExportFormat.ImportException) {
            DebugLog.add("export", "import refused: ${e.message}")
            result.error("import", e.message, null)
        } catch (e: Exception) {
            DebugLog.add("export", "file error: ${e.javaClass.simpleName}")
            result.error("file", "Не удалось прочитать или записать файл", null)
        }
        return true
    }

    private fun share(result: MethodChannel.Result) {
        val json = exportJson()
        // The text goes through Binder (≈ 1 MB per transaction): a big journal is saved as a file.
        if (json.length > MAX_SHARE_CHARS) {
            result.error("too_big", "Журнал слишком большой для «Поделиться» — сохрани в файл", null)
            return
        }
        val send = Intent(Intent.ACTION_SEND)
            .setType(MIME)
            .putExtra(Intent.EXTRA_SUBJECT, fileName())
            .putExtra(Intent.EXTRA_TEXT, json)
        try {
            activity.startActivity(Intent.createChooser(send, "Экспорт Purpose"))
            DebugLog.add("export", "shared")
            result.success(true)
        } catch (_: ActivityNotFoundException) {
            result.error("unavailable", "Нечем поделиться — сохрани в файл", null)
        }
    }

    private fun pick(code: Int, intent: Intent, result: MethodChannel.Result) {
        if (pending != null) {
            result.error("busy", "Уже открыт выбор файла", null)
            return
        }
        try {
            activity.startActivityForResult(intent, code)
            pending = result
        } catch (_: ActivityNotFoundException) {
            result.error("unavailable", "На телефоне нет выбора файлов", null)
        }
    }

    private fun exportJson(): String {
        val db = PurposeDatabase.get(activity)
        return ExportFormat.build(
            sessions = SqliteSessionStore(db).list(Int.MAX_VALUE),
            settings = SettingsStore(activity).current(),
            appVersion = AppMethods.versionName(activity),
            exportedAt = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX", Locale.US).format(Date()),
        )
    }

    private fun import(text: String): Map<String, Any> {
        val db = PurposeDatabase.get(activity)
        val settings = SettingsStore(activity)
        val r = Importer(SqliteSessionStore(db), SqliteEventLog(db), settings::current, settings::save)
            .apply(ExportFormat.parse(text), System.currentTimeMillis())
        DebugLog.add("export", "imported ${r.imported}, skipped ${r.skipped}, settings ${r.settingsApplied}")
        return mapOf("imported" to r.imported, "skipped" to r.skipped, "settingsApplied" to r.settingsApplied)
    }

    private fun write(uri: Uri, text: String) {
        val stream = activity.contentResolver.openOutputStream(uri) ?: error("no output stream")
        stream.use { it.write(text.toByteArray(Charsets.UTF_8)) }
    }

    /** Reads at most [ExportFormat.MAX_CHARS] + 1 characters, so a huge file is refused, not loaded. */
    private fun read(uri: Uri): String {
        val stream = activity.contentResolver.openInputStream(uri) ?: error("no input stream")
        return stream.bufferedReader(Charsets.UTF_8).use { reader ->
            val buffer = CharArray(ExportFormat.MAX_CHARS + 1)
            var total = 0
            while (total < buffer.size) {
                val n = reader.read(buffer, total, buffer.size - total)
                if (n < 0) break
                total += n
            }
            String(buffer, 0, total)
        }
    }

    private fun fileName() =
        "purpose-export-${SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())}.json"

    private companion object {
        const val REQ_SAVE = 4101
        const val REQ_IMPORT = 4102
        const val MIME = "application/json"
        const val MAX_SHARE_CHARS = 400_000
    }
}
