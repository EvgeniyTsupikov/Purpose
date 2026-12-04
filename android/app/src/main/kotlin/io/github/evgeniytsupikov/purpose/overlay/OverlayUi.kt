package io.github.evgeniytsupikov.purpose.overlay

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.RippleDrawable
import android.os.Build
import android.util.TypedValue
import android.view.Gravity
import android.view.HapticFeedbackConstants
import android.view.KeyEvent
import android.view.View
import android.view.WindowInsets
import android.view.WindowInsetsController
import android.view.WindowManager
import android.widget.FrameLayout
import android.window.OnBackInvokedCallback
import android.window.OnBackInvokedDispatcher
import android.widget.TextView
import io.github.evgeniytsupikov.purpose.debug.DebugLog

/**
 * Общие элементы нативных оверлеев: цвета, кнопки, параметры окна.
 * Вёрстка — кодом, без XML: оверлеев немного, а так всё видно в одном месте.
 */
internal object OverlayUi {

    const val BACKGROUND = 0xFF0E1014.toInt() // непрозрачный: контент приложения не виден
    const val TEXT = 0xFFF2F2F5.toInt()
    const val TEXT_MUTED = 0xFF9AA0AB.toInt()
    const val ACCENT = 0xFF7C6CFF.toInt()
    const val ACCENT_TEXT = 0xFFFFFFFF.toInt()
    const val SURFACE = 0xFF1E2229.toInt()
    const val SURFACE_BORDER = 0xFF343A45.toInt()
    const val DISABLED = 0xFF2A2E36.toInt()
    const val RIPPLE = 0x40FFFFFF

    fun dp(context: Context, value: Int): Int =
        TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            value.toFloat(),
            context.resources.displayMetrics,
        ).toInt()

    /**
     * Окно на всю область между системными панелями: строка состояния (шторка)
     * и кнопки навигации остаются видимыми и нажимаемыми.
     * Фокусируемое — чтобы работали клавиатура и «Назад».
     *
     * Размер и положение задаются явно: на S23 Ultra `fitInsetsTypes` для
     * TYPE_ACCESSIBILITY_OVERLAY не срабатывал, и окно закрывало панель навигации.
     */
    @Suppress("DEPRECATION") // ADJUST_RESIZE и getMetrics — для окон поверх приложений и Android < 11
    fun fullScreenParams(context: Context): WindowManager.LayoutParams {
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            // IN_SCREEN: x/y — координаты экрана. NOT_TOUCH_MODAL: касания вне окна
            // (шторка, кнопки навигации) уходят системе; приложение под окном недоступно.
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
            PixelFormat.TRANSLUCENT,
        )
        params.gravity = Gravity.TOP or Gravity.START
        // Клавиатуру не показываем автоматически: она открывается по нажатию на поле.
        params.softInputMode = WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE or
            WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val wm = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
            val metrics = wm.currentWindowMetrics
            val bars = metrics.windowInsets.getInsetsIgnoringVisibility(
                WindowInsets.Type.systemBars() or WindowInsets.Type.displayCutout(),
            )
            val bounds = metrics.bounds
            params.fitInsetsTypes = 0 // отступы уже учтены в размере
            params.x = bars.left
            params.y = bars.top
            params.width = bounds.width() - bars.left - bars.right
            params.height = bounds.height() - bars.top - bars.bottom
            DebugLog.add(
                "overlay",
                "экран ${bounds.width()}x${bounds.height()}, панели: верх ${bars.top}, низ ${bars.bottom} → " +
                    "окно ${params.width}x${params.height}",
            )
        }
        return params
    }

    fun text(context: Context, value: String, sizeSp: Float, color: Int = TEXT, bold: Boolean = false) =
        TextView(context).apply {
            text = value
            setTextColor(color)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, sizeSp)
            if (bold) typeface = Typeface.DEFAULT_BOLD
        }

    /** Кнопка-«пилюля». [filled] — главная (яркая), иначе контурная. */
    fun pill(context: Context, label: String, filled: Boolean, sizeSp: Float = 17f) =
        TextView(context).apply {
            text = label
            gravity = Gravity.CENTER
            setTextSize(TypedValue.COMPLEX_UNIT_SP, sizeSp)
            typeface = Typeface.DEFAULT_BOLD
            minHeight = dp(context, 52)
            val h = dp(context, 20)
            setPadding(h, 0, h, 0)
            isClickable = true
            isFocusable = true
            setPillStyle(this, filled = filled, enabled = true)
        }

    /**
     * Стиль «пилюли». [enabled] = false — только вид: кнопка остаётся нажимаемой,
     * чтобы по тапу объяснить, чего не хватает (см. «Начать» в EntryScreen).
     */
    fun setPillStyle(view: TextView, filled: Boolean, enabled: Boolean) {
        val context = view.context
        val shape = GradientDrawable().apply {
            cornerRadius = dp(context, 28).toFloat()
            when {
                !enabled -> setColor(DISABLED)
                filled -> setColor(ACCENT)
                else -> {
                    setColor(SURFACE)
                    setStroke(dp(context, 1), SURFACE_BORDER)
                }
            }
        }
        view.background = withRipple(shape, dp(context, 28).toFloat())
        view.setTextColor(
            when {
                !enabled -> TEXT_MUTED
                filled -> ACCENT_TEXT
                else -> TEXT
            },
        )
    }

    /** Второстепенная текстовая кнопка («Пропустить», «Нужно ещё»). */
    fun textButton(context: Context, label: String, sizeSp: Float = 15f, action: () -> Unit) =
        text(context, label, sizeSp, TEXT_MUTED).apply {
            gravity = Gravity.CENTER
            minHeight = dp(context, 48)
            isClickable = true
            background = withRipple(null, dp(context, 24).toFloat())
            onTap(this, label, action)
        }

    /** Волна при нажатии поверх [content]; без content — только волна (для текстовых кнопок). */
    fun withRipple(content: Drawable?, radius: Float): RippleDrawable {
        val mask = GradientDrawable().apply {
            cornerRadius = radius
            setColor(Color.WHITE)
        }
        return RippleDrawable(ColorStateList.valueOf(RIPPLE), content, mask)
    }

    /** Нажатие: короткая вибрация (как у системных кнопок) + запись в журнал отладки. */
    fun onTap(view: View, name: String, action: () -> Unit) {
        view.setOnClickListener {
            it.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
            DebugLog.add("tap", name)
            action()
        }
    }

    /** Фон поля ввода. */
    fun fieldBackground(context: Context) = GradientDrawable().apply {
        cornerRadius = dp(context, 16).toFloat()
        setColor(SURFACE)
        setStroke(dp(context, 1), SURFACE_BORDER)
    }
}

/**
 * Корневой контейнер оверлея: перехватывает «Назад» (кнопку и жест)
 * и отодвигает содержимое от клавиатуры и системных панелей.
 */
internal class OverlayRoot(
    context: Context,
    private val name: String,
    backHandler: () -> Unit,
) : FrameLayout(context) {

    /** «Назад» может прийти и клавишей, и через OnBackInvokedCallback — срабатываем один раз. */
    private var lastBackAt = 0L
    private val onBack: () -> Unit = {
        val now = android.os.SystemClock.uptimeMillis()
        if (now - lastBackAt > 500) {
            lastBackAt = now
            DebugLog.add("overlay", "$name: «Назад»")
            backHandler()
        }
    }

    init {
        setBackgroundColor(OverlayUi.BACKGROUND)
        // Сам контейнер фокус не берёт: иначе он может отнять его у поля ввода.
        // «Назад» всё равно приходит в dispatchKeyEvent, пока окно в фокусе.
        descendantFocusability = FOCUS_AFTER_DESCENDANTS
    }

    override fun onWindowFocusChanged(hasWindowFocus: Boolean) {
        super.onWindowFocusChanged(hasWindowFocus)
        DebugLog.add("overlay", "$name: фокус окна = $hasWindowFocus")
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (event.keyCode == KeyEvent.KEYCODE_BACK) {
            if (event.action == KeyEvent.ACTION_UP) onBack()
            return true
        }
        return super.dispatchKeyEvent(event)
    }

    @Suppress("DEPRECATION")
    override fun onApplyWindowInsets(insets: WindowInsets): WindowInsets {
        val child = getChildAt(0) ?: return insets
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            DebugLog.add(
                "overlay",
                "$name: клавиатура=${insets.isVisible(WindowInsets.Type.ime())}, " +
                    "строка состояния=${insets.isVisible(WindowInsets.Type.statusBars())}, " +
                    "навигация=${insets.isVisible(WindowInsets.Type.navigationBars())}, " +
                    "окно ${width}x$height",
            )
            // Рамка окна уже без системных панелей; здесь — только отступ от клавиатуры
            // (и от панелей, если система всё же отдала их окну).
            val bars = insets.getInsets(WindowInsets.Type.systemBars() or WindowInsets.Type.ime())
            child.setPadding(0, bars.top, 0, bars.bottom)
        } else {
            child.setPadding(0, insets.systemWindowInsetTop, 0, insets.systemWindowInsetBottom)
        }
        return insets
    }

    /** «Назад» на Android 13+ (жест и кнопка при включённом predictive back). */
    private val backCallback: Any? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) OnBackInvokedCallback { onBack() } else null

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            // Окно в фокусе управляет системными панелями: явно просим их показать.
            windowInsetsController?.let {
                it.systemBarsBehavior = WindowInsetsController.BEHAVIOR_DEFAULT
                it.show(WindowInsets.Type.systemBars())
            }
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            findOnBackInvokedDispatcher()?.registerOnBackInvokedCallback(
                OnBackInvokedDispatcher.PRIORITY_OVERLAY,
                backCallback as OnBackInvokedCallback,
            )
        }
        requestApplyInsets()
    }

    override fun onDetachedFromWindow() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            findOnBackInvokedDispatcher()?.unregisterOnBackInvokedCallback(backCallback as OnBackInvokedCallback)
        }
        super.onDetachedFromWindow()
    }
}
