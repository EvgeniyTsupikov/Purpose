package io.github.evgeniytsupikov.purpose.check

import android.content.Context
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.ScrollView
import io.github.evgeniytsupikov.purpose.core.ui.Palette
import io.github.evgeniytsupikov.purpose.core.ui.ScreenRoot
import io.github.evgeniytsupikov.purpose.core.ui.Widgets
import io.github.evgeniytsupikov.purpose.core.ui.Widgets.spaced
import io.github.evgeniytsupikov.purpose.core.ui.dp

/**
 * Layout of the Check screen (title "Still on task?", spec 4.3).
 * Leaving takes one tap; continuing takes "Need more" and picking minutes.
 */
object CheckScreen {

    fun build(context: Context, intent: String, extensionMinutes: List<Int>, onResult: (CheckResult) -> Unit): View {
        val done = Widgets.pill(context, "Сделал, выхожу", filled = true, sizeSp = 20f).apply {
            minHeight = context.dp(64)
        }
        Widgets.onTap(done, "done") { onResult(CheckResult.Done) }

        val distracted = Widgets.pill(context, "Залип", filled = false)
        Widgets.onTap(distracted, "distracted") { onResult(CheckResult.Distracted) }

        // "Need more" is secondary: it first reveals the extension buttons.
        val extendButtons = extensionMinutes.map { minutes ->
            Widgets.pill(context, "+$minutes мин", filled = false, sizeSp = 15f).also {
                Widgets.onTap(it, "extend +$minutes min") { onResult(CheckResult.Extend(minutes)) }
            }
        }
        val extendRow = Widgets.buttonRow(context, extendButtons).apply { visibility = View.GONE }
        val more = Widgets.textButton(context, "Нужно ещё", sizeSp = 14f) {
            extendRow.visibility = if (extendRow.visibility == View.VISIBLE) View.GONE else View.VISIBLE
        }

        val content = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_VERTICAL
            val h = context.dp(24)
            setPadding(h, h, h, h)

            addView(Widgets.text(context, "Still on task?", 32f, bold = true))
            addView(Widgets.text(context, "Твоя задача:", 15f, Palette.TEXT_MUTED), spaced(context, top = 24))
            addView(Widgets.text(context, intent, 26f, bold = true), spaced(context, top = 4))
            addView(done, spaced(context, top = 40))
            addView(distracted, spaced(context, top = 12))
            addView(more, spaced(context, top = 16))
            addView(extendRow, spaced(context, top = 4))
        }
        return ScreenRoot(context, "Check") { onResult(CheckResult.Ignored) }.apply {
            addView(
                ScrollView(context).apply {
                    isFillViewport = true
                    addView(content)
                },
            )
        }
    }
}
