package io.github.evgeniytsupikov.purpose.detection

/**
 * Decides which window events mean "another app is now on screen".
 * Implementation: [AndroidWindowFilter].
 */
interface WindowFilter {
    /**
     * true — the window does not mean the user left the current app: keyboard,
     * notification shade, pop-ups of other apps, Purpose's own the Entry screen screen.
     */
    fun isTransient(packageName: String, className: String?): Boolean

    /**
     * A home-screen window that is not one of its Activities (Samsung: `FrameLayout`).
     * It appears both on a real Home press and during the task-switch animation when
     * the Entry screen opens in its own task.
     */
    fun isLauncherPanel(packageName: String, className: String?): Boolean
}
