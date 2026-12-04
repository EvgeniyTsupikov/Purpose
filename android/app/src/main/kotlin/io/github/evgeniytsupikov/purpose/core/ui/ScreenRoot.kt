package io.github.evgeniytsupikov.purpose.core.ui

import android.content.Context
import android.os.Build
import android.os.SystemClock
import android.view.KeyEvent
import android.view.WindowInsets
import android.view.WindowInsetsController
import android.widget.FrameLayout
import android.window.OnBackInvokedCallback
import android.window.OnBackInvokedDispatcher
import io.github.evgeniytsupikov.purpose.core.debug.DebugLog

/**
 * Root container of a native screen (Activity or overlay window): catches "Back"
 * (button and gesture) and keeps content clear of the keyboard and system bars.
 *
 * [name] is the screen name for the debug log (the Entry screen, the Check screen).
 */
class ScreenRoot(
    context: Context,
    private val name: String,
    backHandler: () -> Unit,
) : FrameLayout(context) {

    /** "Back" may arrive both as a key and via OnBackInvokedCallback — react once. */
    private var lastBackAt = 0L
    private val onBack: () -> Unit = {
        val now = SystemClock.uptimeMillis()
        if (now - lastBackAt > BACK_DEBOUNCE_MS) {
            lastBackAt = now
            DebugLog.add("screen", "$name: back")
            backHandler()
        }
    }

    /** "Back" on Android 13+ (gesture and button with predictive back). */
    private val backCallback: Any? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) OnBackInvokedCallback { onBack() } else null

    init {
        setBackgroundColor(Palette.BACKGROUND)
        // The container never takes focus itself, so it cannot steal it from the text field.
        // "Back" still reaches dispatchKeyEvent while the window is focused.
        descendantFocusability = FOCUS_AFTER_DESCENDANTS
    }

    override fun onWindowFocusChanged(hasWindowFocus: Boolean) {
        super.onWindowFocusChanged(hasWindowFocus)
        DebugLog.add("screen", "$name: window focus = $hasWindowFocus")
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
                "screen",
                "$name: keyboard=${insets.isVisible(WindowInsets.Type.ime())}, " +
                    "status bar=${insets.isVisible(WindowInsets.Type.statusBars())}, " +
                    "navigation=${insets.isVisible(WindowInsets.Type.navigationBars())}, " +
                    "window ${width}x$height",
            )
            // The window frame already excludes system bars; this pads for the keyboard
            // (and for the bars, if the system still reports them to the window).
            val bars = insets.getInsets(WindowInsets.Type.systemBars() or WindowInsets.Type.ime())
            child.setPadding(0, bars.top, 0, bars.bottom)
        } else {
            child.setPadding(0, insets.systemWindowInsetTop, 0, insets.systemWindowInsetBottom)
        }
        return insets
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            // A focused window controls the system bars: ask to show them explicitly.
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

    private companion object {
        const val BACK_DEBOUNCE_MS = 500
    }
}
