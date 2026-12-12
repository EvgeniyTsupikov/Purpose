package io.github.evgeniytsupikov.purpose.entry

import android.content.Context
import android.text.Editable
import android.text.InputType
import android.text.TextWatcher
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import io.github.evgeniytsupikov.purpose.core.debug.DebugLog
import io.github.evgeniytsupikov.purpose.core.ui.Palette
import io.github.evgeniytsupikov.purpose.core.ui.ScreenRoot
import io.github.evgeniytsupikov.purpose.core.ui.Widgets
import io.github.evgeniytsupikov.purpose.core.ui.Widgets.spaced
import io.github.evgeniytsupikov.purpose.core.ui.dp

/**
 * Layout of the Entry screen (title "Зачем?" = "Why?", spec 4.1): a task and a time limit.
 * Hosted by [EntryActivity].
 */
object EntryScreen {

    fun build(
        context: Context,
        appName: String,
        minuteOptions: List<Int>,
        skipEnabled: Boolean,
        onResult: (EntryResult) -> Unit,
    ): View {
        var selectedMinutes: Int? = null
        val input = taskField(context)
        val start = Widgets.pill(context, "Начать", filled = true)
        // Shown under "Start" when it is tapped too early.
        val hint = Widgets.text(context, "", 14f, Palette.TEXT_MUTED).apply {
            gravity = Gravity.CENTER
            visibility = View.GONE
        }

        fun missing(): String? = missingInput(hasText = input.text.isNotBlank(), hasTime = selectedMinutes != null)

        fun refreshStart() {
            val ready = missing() == null
            Widgets.setPillStyle(start, filled = true, enabled = ready)
            if (ready) hint.visibility = View.GONE
        }

        val timeButtons = minuteOptions.map { Widgets.pill(context, "$it мин", filled = false) }
        timeButtons.forEachIndexed { index, button ->
            Widgets.onTap(button, "time ${minuteOptions[index]} min") {
                selectedMinutes = minuteOptions[index]
                timeButtons.forEachIndexed { i, b -> Widgets.setPillStyle(b, filled = i == index, enabled = true) }
                refreshStart()
            }
        }
        input.addTextChangedListener(
            object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
                override fun afterTextChanged(s: Editable?) = refreshStart()
            },
        )

        Widgets.onTap(start, "start") {
            val problem = missing()
            val minutes = selectedMinutes
            if (problem != null || minutes == null) {
                hint.text = problem ?: ""
                hint.visibility = View.VISIBLE
                return@onTap
            }
            onResult(EntryResult.Start(input.text.toString().trim(), minutes))
        }

        val content = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            val h = context.dp(24)
            setPadding(h, context.dp(48), h, h)

            addView(Widgets.text(context, "Зачем?", 36f, bold = true))
            addView(
                Widgets.text(context, "Открываешь $appName. Что нужно сделать?", 16f, Palette.TEXT_MUTED),
                spaced(context, top = 8),
            )
            addView(input, spaced(context, top = 24))
            addView(Widgets.text(context, "Сколько времени?", 16f, Palette.TEXT_MUTED), spaced(context, top = 24))
            addView(Widgets.buttonRow(context, timeButtons), spaced(context, top = 12))
            addView(start, spaced(context, top = 28))
            addView(hint, spaced(context, top = 8))
            if (skipEnabled) {
                addView(Widgets.textButton(context, "Пропустить") { onResult(EntryResult.Skip) }, spaced(context, top = 8))
            }
            addView(Widgets.textButton(context, "Тест (5 секунд)") { onResult(EntryResult.Test) }, spaced(context, top = 0))
        }
        refreshStart()

        return ScreenRoot(context, "Entry") { onResult(EntryResult.Back) }.apply {
            addView(
                ScrollView(context).apply {
                    isFillViewport = true
                    addView(content)
                },
            )
        }
    }

    /** What "Start" still needs, as a hint; null — ready. */
    fun missingInput(hasText: Boolean, hasTime: Boolean): String? = when {
        !hasText && !hasTime -> "Напиши задачу и выбери время"
        !hasText -> "Напиши задачу"
        !hasTime -> "Выбери время"
        else -> null
    }

    private fun taskField(context: Context) = EditText(context).apply {
        hint = "Какая задача?"
        setHintTextColor(Palette.TEXT_MUTED)
        setTextColor(Palette.TEXT)
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 20f)
        inputType = InputType.TYPE_CLASS_TEXT or
            InputType.TYPE_TEXT_FLAG_CAP_SENTENCES or
            InputType.TYPE_TEXT_FLAG_MULTI_LINE
        imeOptions = EditorInfo.IME_ACTION_DONE
        maxLines = 4
        background = Widgets.fieldBackground(context)
        val p = context.dp(16)
        setPadding(p, p, p, p)
        setOnFocusChangeListener { _, hasFocus ->
            DebugLog.add("entry", "text field focus = $hasFocus")
            if (hasFocus) showKeyboard(this)
        }
        setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                hideKeyboard(this)
                true
            } else {
                false
            }
        }
    }

    /** Ask after the window has focus, otherwise the request is lost. */
    private fun showKeyboard(view: View) {
        view.post {
            val shown = view.inputMethodManager().showSoftInput(view, InputMethodManager.SHOW_IMPLICIT)
            DebugLog.add("entry", "keyboard requested: accepted = $shown")
        }
    }

    private fun hideKeyboard(view: View) {
        view.inputMethodManager().hideSoftInputFromWindow(view.windowToken, 0)
    }

    private fun View.inputMethodManager() =
        context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
}
