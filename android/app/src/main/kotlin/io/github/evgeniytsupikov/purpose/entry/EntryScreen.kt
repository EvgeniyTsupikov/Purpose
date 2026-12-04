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
import io.github.evgeniytsupikov.purpose.debug.DebugLog
import io.github.evgeniytsupikov.purpose.overlay.OverlayRoot
import io.github.evgeniytsupikov.purpose.overlay.OverlayUi

/**
 * Содержимое экрана «Вход» (заголовок «Зачем?», ТЗ 4.1): задача + время.
 * Показывается в [EntryActivity]; вёрстка — кодом, общие стили — [OverlayUi].
 */
object EntryScreen {

    /** Что выбрал пользователь. */
    sealed interface Result {
        data class Start(val intent: String, val minutes: Int) : Result
        data object Skip : Result
        /** «Тест (5 секунд)»: войти без задачи, экран «Проверка» — через 5 секунд. */
        data object Test : Result
        /** «Назад» — в приложение без задачи не входим, уходим на рабочий стол. */
        data object Back : Result
        /** Экран ушёл без ответа («Домой», «Недавние», шторка → другое приложение, экран погас). */
        data object Left : Result
    }

    fun build(
        context: Context,
        appName: String,
        minuteOptions: List<Int>,
        skipEnabled: Boolean,
        onResult: (Result) -> Unit,
    ): View {
        var selectedMinutes: Int? = null
        val ctx = context

        val input = EditText(ctx).apply {
            hint = "Какая задача?"
            setHintTextColor(OverlayUi.TEXT_MUTED)
            setTextColor(OverlayUi.TEXT)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 20f)
            inputType = InputType.TYPE_CLASS_TEXT or
                InputType.TYPE_TEXT_FLAG_CAP_SENTENCES or
                InputType.TYPE_TEXT_FLAG_MULTI_LINE
            imeOptions = EditorInfo.IME_ACTION_DONE
            maxLines = 4
            background = OverlayUi.fieldBackground(ctx)
            val p = OverlayUi.dp(ctx, 16)
            setPadding(p, p, p, p)
            setOnFocusChangeListener { _, hasFocus ->
                DebugLog.add("entry", "поле ввода: фокус = $hasFocus")
                if (hasFocus) showKeyboard(this)
            }
        }

        val start = OverlayUi.pill(ctx, "Начать", filled = true)
        // Подсказка под «Начать»: появляется, если нажать её раньше времени.
        val hint = OverlayUi.text(ctx, "", 14f, OverlayUi.TEXT_MUTED).apply {
            gravity = Gravity.CENTER
            visibility = View.GONE
        }

        fun missing(): String? {
            val noText = input.text.isBlank()
            val noTime = selectedMinutes == null
            return when {
                noText && noTime -> "Напиши задачу и выбери время"
                noText -> "Напиши задачу"
                noTime -> "Выбери время"
                else -> null
            }
        }

        fun refreshStart() {
            val ready = missing() == null
            OverlayUi.setPillStyle(start, filled = true, enabled = ready)
            if (ready) hint.visibility = View.GONE
        }

        val timeButtons = minuteOptions.map { minutes ->
            OverlayUi.pill(ctx, "$minutes мин", filled = false)
        }
        timeButtons.forEachIndexed { index, button ->
            OverlayUi.onTap(button, "время ${minuteOptions[index]} мин") {
                selectedMinutes = minuteOptions[index]
                timeButtons.forEachIndexed { i, b ->
                    OverlayUi.setPillStyle(b, filled = i == index, enabled = true)
                }
                refreshStart()
            }
        }

        input.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) = refreshStart()
        })
        input.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                hideKeyboard(input)
                true
            } else {
                false
            }
        }

        OverlayUi.onTap(start, "Начать") {
            val problem = missing()
            val minutes = selectedMinutes
            if (problem != null || minutes == null) {
                hint.text = problem ?: ""
                hint.visibility = View.VISIBLE
                return@onTap
            }
            onResult(Result.Start(input.text.toString().trim(), minutes))
        }

        val content = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            val h = OverlayUi.dp(ctx, 24)
            setPadding(h, OverlayUi.dp(ctx, 48), h, h)

            addView(OverlayUi.text(ctx, "Зачем?", 36f, bold = true))
            addView(
                OverlayUi.text(ctx, "Открываешь $appName. Что нужно сделать?", 16f, OverlayUi.TEXT_MUTED),
                spaced(ctx, top = 8),
            )
            addView(input, spaced(ctx, top = 24))
            addView(OverlayUi.text(ctx, "Сколько времени?", 16f, OverlayUi.TEXT_MUTED), spaced(ctx, top = 24))

            val row = LinearLayout(ctx).apply { orientation = LinearLayout.HORIZONTAL }
            timeButtons.forEachIndexed { i, b ->
                row.addView(
                    b,
                    LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                        if (i > 0) marginStart = OverlayUi.dp(ctx, 8)
                    },
                )
            }
            addView(row, spaced(ctx, top = 12))
            addView(start, spaced(ctx, top = 28))
            addView(hint, spaced(ctx, top = 8))

            if (skipEnabled) {
                val skip = OverlayUi.textButton(ctx, "Пропустить") { onResult(Result.Skip) }
                addView(skip, spaced(ctx, top = 8))
            }
            val test = OverlayUi.textButton(ctx, "Тест (5 секунд)") { onResult(Result.Test) }
            addView(test, spaced(ctx, top = 0))
        }
        refreshStart()

        val scroll = ScrollView(ctx).apply {
            isFillViewport = true
            addView(content)
        }
        return OverlayRoot(ctx, "Вход") { onResult(Result.Back) }.apply {
            addView(scroll)
        }

    }

    /** Показ после того, как окно получило фокус, — иначе запрос теряется. */
    private fun showKeyboard(view: View) {
        view.post {
            val imm = view.context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            val shown = imm.showSoftInput(view, InputMethodManager.SHOW_IMPLICIT)
            DebugLog.add("entry", "запрос клавиатуры: принят = $shown")
        }
    }

    private fun hideKeyboard(view: View) {
        val imm = view.context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(view.windowToken, 0)
    }

    private fun spaced(ctx: Context, top: Int) = LinearLayout.LayoutParams(
        LinearLayout.LayoutParams.MATCH_PARENT,
        LinearLayout.LayoutParams.WRAP_CONTENT,
    ).apply { topMargin = OverlayUi.dp(ctx, top) }
}
