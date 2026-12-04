package io.github.evgeniytsupikov.purpose.core.ui

import android.content.Context
import android.graphics.PixelFormat
import android.os.Build
import android.view.Gravity
import android.view.WindowInsets
import android.view.WindowManager
import io.github.evgeniytsupikov.purpose.core.debug.DebugLog

/** Window parameters of accessibility overlays (the Check screen). */
object OverlayWindow {

    /**
     * A TYPE_ACCESSIBILITY_OVERLAY window covering the area between the system bars:
     * the status bar (notification shade) and navigation buttons stay visible and usable.
     * Focusable, so "Back" works.
     *
     * Size and position are explicit: on the S23 Ultra `fitInsetsTypes` did not work for
     * TYPE_ACCESSIBILITY_OVERLAY and the window covered the navigation bar.
     */
    @Suppress("DEPRECATION") // ADJUST_RESIZE for overlay windows
    fun fullScreenParams(context: Context): WindowManager.LayoutParams {
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            // IN_SCREEN: x/y are screen coordinates. NOT_TOUCH_MODAL: touches outside the
            // window (shade, navigation buttons) go to the system; the app below is blocked.
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
            PixelFormat.TRANSLUCENT,
        )
        params.gravity = Gravity.TOP or Gravity.START
        params.softInputMode = WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE or
            WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val wm = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
            val metrics = wm.currentWindowMetrics
            val bars = metrics.windowInsets.getInsetsIgnoringVisibility(
                WindowInsets.Type.systemBars() or WindowInsets.Type.displayCutout(),
            )
            val bounds = metrics.bounds
            params.fitInsetsTypes = 0 // insets are already part of the size
            params.x = bars.left
            params.y = bars.top
            params.width = bounds.width() - bars.left - bars.right
            params.height = bounds.height() - bars.top - bars.bottom
            DebugLog.add(
                "overlay",
                "screen ${bounds.width()}x${bounds.height()}, bars: top ${bars.top}, bottom ${bars.bottom} → " +
                    "window ${params.width}x${params.height}",
            )
        }
        return params
    }
}
