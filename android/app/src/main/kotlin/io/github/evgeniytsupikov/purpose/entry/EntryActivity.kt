package io.github.evgeniytsupikov.purpose.entry

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import io.github.evgeniytsupikov.purpose.debug.DebugLog
import io.github.evgeniytsupikov.purpose.service.PurposeAccessibilityService

/**
 * Экран «Вход» как отдельный нативный экран (Activity, без Flutter).
 *
 * Почему не оверлей: в окне TYPE_ACCESSIBILITY_OVERLAY на S23 Ultra клавиатура
 * появлялась и сразу пряталась (три попытки исправить — 2026-12-03/04).
 * В обычном Activity клавиатура работает штатно.
 *
 * Открывает служба ([PurposeAccessibilityService.showEntry]) поверх целевого приложения,
 * в отдельной задаче, не попадает в «Недавние». Результат отдаёт службе и закрывается.
 */
class EntryActivity : Activity() {

    private lateinit var targetPackage: String

    /** Результат уже отдан (или экран закрыт по команде службы) — повторно не сообщать. */
    private var reported = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        targetPackage = intent.getStringExtra(EXTRA_PACKAGE) ?: run {
            finish()
            return
        }
        current = this
        setContentView(
            EntryScreen.build(
                context = this,
                appName = intent.getStringExtra(EXTRA_APP_NAME) ?: targetPackage,
                minuteOptions = intent.getIntArrayExtra(EXTRA_MINUTES)?.toList() ?: listOf(5, 15, 30),
                skipEnabled = intent.getBooleanExtra(EXTRA_SKIP, true),
                onResult = ::report,
            ),
        )
        DebugLog.add("entry", "открыт для $targetPackage")
    }

    private fun report(result: EntryScreen.Result) {
        if (reported) return
        reported = true
        DebugLog.add("entry", "результат: ${result::class.simpleName}")
        PurposeAccessibilityService.instance?.onEntryResult(targetPackage, result)
        finishWithoutAnimation()
    }

    @Deprecated("Системная кнопка «Назад» на старых версиях Android")
    @Suppress("DEPRECATION")
    override fun onBackPressed() {
        report(EntryScreen.Result.Back)
    }

    /**
     * Экран перестал быть виден, а ответа нет — пользователь ушёл («Домой», «Недавние»…).
     * Пока «Вход» открыт, служба не верит окнам рабочего стола (см. SessionEngine),
     * поэтому об уходе сообщает сам экран.
     */
    override fun onStop() {
        super.onStop()
        if (!reported && !isChangingConfigurations) report(EntryScreen.Result.Left)
    }

    override fun onDestroy() {
        if (current === this) current = null
        super.onDestroy()
    }

    @Suppress("DEPRECATION")
    private fun finishWithoutAnimation() {
        finish()
        overridePendingTransition(0, 0)
    }

    companion object {
        private const val EXTRA_PACKAGE = "package"
        private const val EXTRA_APP_NAME = "app_name"
        private const val EXTRA_MINUTES = "minutes"
        private const val EXTRA_SKIP = "skip"

        /** Открытый экран «Вход»; null — закрыт. Только главный поток. */
        private var current: EntryActivity? = null

        fun open(context: Context, packageName: String, appName: String, minutes: List<Int>, skipEnabled: Boolean) {
            val intent = Intent(context, EntryActivity::class.java)
                .putExtra(EXTRA_PACKAGE, packageName)
                .putExtra(EXTRA_APP_NAME, appName)
                .putExtra(EXTRA_MINUTES, minutes.toIntArray())
                .putExtra(EXTRA_SKIP, skipEnabled)
                .addFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK or
                        Intent.FLAG_ACTIVITY_CLEAR_TASK or
                        Intent.FLAG_ACTIVITY_NO_ANIMATION or
                        Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS,
                )
            context.startActivity(intent)
        }

        /** Закрыть без результата (ушли из целевого приложения, служба выключена). */
        fun close() {
            current?.let {
                it.reported = true
                it.finishWithoutAnimation()
            }
        }
    }
}
