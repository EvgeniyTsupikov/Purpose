package io.github.evgeniytsupikov.purpose.overlay

import android.content.Context
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.ScrollView
import io.github.evgeniytsupikov.purpose.debug.DebugLog

/**
 * Экран «Проверка» (заголовок «Still on task?», ТЗ 4.3): время сессии вышло.
 * Выйти — одно нажатие; продолжить — через «Нужно ещё» и выбор минут.
 * Нативное окно TYPE_ACCESSIBILITY_OVERLAY — работает без Flutter.
 */
class CheckOverlay(private val context: Context) {

    sealed interface Result {
        /** «Сделал, выхожу» → HOME, `done`. */
        data object Done : Result
        /** «Залип» → HOME, `distracted`. */
        data object Distracted : Result
        /** «Нужно ещё» → +[minutes]. */
        data class Extend(val minutes: Int) : Result
        /** «Назад» — закрыл без выбора: игнорирование (ТЗ 4.4). */
        data object Ignored : Result
    }

    private val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    private var root: View? = null

    /** Пакет приложения, над которым показано окно; null — скрыто. */
    var shownFor: String? = null
        private set

    fun show(
        packageName: String,
        intent: String,
        extensionMinutes: List<Int>,
        onResult: (Result) -> Unit,
    ) {
        if (shownFor == packageName) return
        hide()
        val ctx = context

        val done = OverlayUi.pill(ctx, "Сделал, выхожу", filled = true, sizeSp = 20f).apply {
            minHeight = OverlayUi.dp(ctx, 64)
        }
        OverlayUi.onTap(done, "Сделал, выхожу") { onResult(Result.Done) }

        val distracted = OverlayUi.pill(ctx, "Залип", filled = false)
        OverlayUi.onTap(distracted, "Залип") { onResult(Result.Distracted) }

        // «Нужно ещё» — второстепенная: сначала раскрывает кнопки продления.
        val extendRow = LinearLayout(ctx).apply {
            orientation = LinearLayout.HORIZONTAL
            visibility = View.GONE
        }
        extensionMinutes.forEachIndexed { i, minutes ->
            val b = OverlayUi.pill(ctx, "+$minutes мин", filled = false, sizeSp = 15f)
            OverlayUi.onTap(b, "+$minutes мин") { onResult(Result.Extend(minutes)) }
            extendRow.addView(
                b,
                LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                    if (i > 0) marginStart = OverlayUi.dp(ctx, 8)
                },
            )
        }
        val more = OverlayUi.textButton(ctx, "Нужно ещё", sizeSp = 14f) {
            extendRow.visibility = if (extendRow.visibility == View.VISIBLE) View.GONE else View.VISIBLE
        }

        val content = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_VERTICAL
            val h = OverlayUi.dp(ctx, 24)
            setPadding(h, h, h, h)

            addView(OverlayUi.text(ctx, "Still on task?", 32f, bold = true))
            addView(OverlayUi.text(ctx, "Твоя задача:", 15f, OverlayUi.TEXT_MUTED), spaced(ctx, top = 24))
            addView(OverlayUi.text(ctx, intent, 26f, bold = true), spaced(ctx, top = 4))
            addView(done, spaced(ctx, top = 40))
            addView(distracted, spaced(ctx, top = 12))
            addView(more, spaced(ctx, top = 16))
            addView(extendRow, spaced(ctx, top = 4))
        }
        val scroll = ScrollView(ctx).apply {
            isFillViewport = true
            addView(content)
        }
        val overlayRoot = OverlayRoot(ctx, "Проверка") { onResult(Result.Ignored) }.apply {
            addView(scroll)
        }

        windowManager.addView(overlayRoot, OverlayUi.fullScreenParams(context))
        root = overlayRoot
        shownFor = packageName
        DebugLog.add("check", "показано над $packageName")
    }

    fun hide() {
        val view = root ?: return
        try {
            windowManager.removeViewImmediate(view)
        } catch (_: IllegalArgumentException) {
            // Окно уже удалено системой.
        }
        DebugLog.add("check", "скрыто (было над $shownFor)")
        root = null
        shownFor = null
    }

    private fun spaced(ctx: Context, top: Int) = LinearLayout.LayoutParams(
        LinearLayout.LayoutParams.MATCH_PARENT,
        LinearLayout.LayoutParams.WRAP_CONTENT,
    ).apply { topMargin = OverlayUi.dp(ctx, top) }
}
