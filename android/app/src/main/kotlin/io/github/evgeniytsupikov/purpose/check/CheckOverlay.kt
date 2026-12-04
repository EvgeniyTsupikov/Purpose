package io.github.evgeniytsupikov.purpose.check

import android.content.Context
import android.view.View
import android.view.WindowManager
import io.github.evgeniytsupikov.purpose.core.debug.DebugLog
import io.github.evgeniytsupikov.purpose.core.ui.OverlayWindow

/**
 * Shows [CheckScreen] as a TYPE_ACCESSIBILITY_OVERLAY window — works without Flutter.
 * Needs the accessibility service's context.
 */
class CheckOverlay(private val context: Context) {

    private val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    private var root: View? = null

    /** Package the window is shown over; null — hidden. */
    private var shownFor: String? = null

    fun show(packageName: String, intent: String, extensionMinutes: List<Int>, onResult: (CheckResult) -> Unit) {
        if (shownFor == packageName) return
        hide()
        val view = CheckScreen.build(context, intent, extensionMinutes, onResult)
        windowManager.addView(view, OverlayWindow.fullScreenParams(context))
        root = view
        shownFor = packageName
        DebugLog.add("check", "shown over $packageName")
    }

    fun hide() {
        val view = root ?: return
        try {
            windowManager.removeViewImmediate(view)
        } catch (_: IllegalArgumentException) {
            // The system has already removed the window.
        }
        DebugLog.add("check", "hidden (was over $shownFor)")
        root = null
        shownFor = null
    }
}
