package io.github.evgeniytsupikov.purpose.core.ui

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.RippleDrawable
import android.util.TypedValue
import android.view.Gravity
import android.view.HapticFeedbackConstants
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import io.github.evgeniytsupikov.purpose.core.debug.DebugLog

/**
 * Building blocks of the native screens. Layout is code, no XML and no Material:
 * there are only two screens and everything is visible in one place.
 * Every tap goes through [onTap] (ripple, haptic, debug log entry).
 */
object Widgets {

    fun text(context: Context, value: String, sizeSp: Float, color: Int = Palette.TEXT, bold: Boolean = false) =
        TextView(context).apply {
            text = value
            setTextColor(color)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, sizeSp)
            if (bold) typeface = Typeface.DEFAULT_BOLD
        }

    /** Pill button. [filled] — the main (bright) one, otherwise outlined. */
    fun pill(context: Context, label: String, filled: Boolean, sizeSp: Float = 17f) =
        TextView(context).apply {
            text = label
            gravity = Gravity.CENTER
            setTextSize(TypedValue.COMPLEX_UNIT_SP, sizeSp)
            typeface = Typeface.DEFAULT_BOLD
            minHeight = context.dp(52)
            val h = context.dp(20)
            setPadding(h, 0, h, 0)
            isClickable = true
            isFocusable = true
            setPillStyle(this, filled = filled, enabled = true)
        }

    /**
     * Pill look. [enabled] = false changes only the look: the button stays tappable
     * so a tap can explain what is missing (see "Start" on the Entry screen).
     */
    fun setPillStyle(view: TextView, filled: Boolean, enabled: Boolean) {
        val context = view.context
        val radius = context.dp(28).toFloat()
        val shape = GradientDrawable().apply {
            cornerRadius = radius
            when {
                !enabled -> setColor(Palette.DISABLED)
                filled -> setColor(Palette.ACCENT)
                else -> {
                    setColor(Palette.SURFACE)
                    setStroke(context.dp(1), Palette.SURFACE_BORDER)
                }
            }
        }
        view.background = withRipple(shape, radius)
        view.setTextColor(
            when {
                !enabled -> Palette.TEXT_MUTED
                filled -> Palette.ACCENT_TEXT
                else -> Palette.TEXT
            },
        )
    }

    /** Secondary text button ("Skip", "Need more"). */
    fun textButton(context: Context, label: String, sizeSp: Float = 15f, action: () -> Unit) =
        text(context, label, sizeSp, Palette.TEXT_MUTED).apply {
            gravity = Gravity.CENTER
            minHeight = context.dp(48)
            isClickable = true
            background = withRipple(null, context.dp(24).toFloat())
            onTap(this, label, action)
        }

    /** A row of equal-width buttons with an 8dp gap. */
    fun buttonRow(context: Context, buttons: List<View>) = LinearLayout(context).apply {
        orientation = LinearLayout.HORIZONTAL
        buttons.forEachIndexed { i, b ->
            addView(
                b,
                LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                    if (i > 0) marginStart = context.dp(8)
                },
            )
        }
    }

    /** Tap: short haptic (like system buttons) + debug log entry. */
    fun onTap(view: View, name: String, action: () -> Unit) {
        view.setOnClickListener {
            it.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
            DebugLog.add("tap", name)
            action()
        }
    }

    /** Text field background. */
    fun fieldBackground(context: Context) = GradientDrawable().apply {
        cornerRadius = context.dp(16).toFloat()
        setColor(Palette.SURFACE)
        setStroke(context.dp(1), Palette.SURFACE_BORDER)
    }

    /** Layout params for a vertical column: full width, [top] dp above. */
    fun spaced(context: Context, top: Int) = LinearLayout.LayoutParams(
        LinearLayout.LayoutParams.MATCH_PARENT,
        LinearLayout.LayoutParams.WRAP_CONTENT,
    ).apply { topMargin = context.dp(top) }

    /** Ripple over [content]; without content — ripple only (text buttons). */
    private fun withRipple(content: Drawable?, radius: Float): RippleDrawable {
        val mask = GradientDrawable().apply {
            cornerRadius = radius
            setColor(Color.WHITE)
        }
        return RippleDrawable(ColorStateList.valueOf(Palette.RIPPLE), content, mask)
    }
}
