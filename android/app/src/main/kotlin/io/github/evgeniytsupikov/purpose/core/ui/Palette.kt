package io.github.evgeniytsupikov.purpose.core.ui

import android.content.Context
import android.util.TypedValue

/** Colors of the native screens (the Entry screen, the Check screen). Keep in sync with `res/values/colors.xml`. */
object Palette {
    const val BACKGROUND = 0xFF0E1014.toInt() // opaque: the app underneath is not visible
    const val TEXT = 0xFFF2F2F5.toInt()
    const val TEXT_MUTED = 0xFF9AA0AB.toInt()
    const val ACCENT = 0xFF7C6CFF.toInt()
    const val ACCENT_TEXT = 0xFFFFFFFF.toInt()
    const val SURFACE = 0xFF1E2229.toInt()
    const val SURFACE_BORDER = 0xFF343A45.toInt()
    const val DISABLED = 0xFF2A2E36.toInt()
    const val RIPPLE = 0x40FFFFFF
}

/** dp → px. */
fun Context.dp(value: Int): Int =
    TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value.toFloat(), resources.displayMetrics).toInt()
