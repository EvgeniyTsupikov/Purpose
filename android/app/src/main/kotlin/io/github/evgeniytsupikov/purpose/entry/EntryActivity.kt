package io.github.evgeniytsupikov.purpose.entry

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import io.github.evgeniytsupikov.purpose.core.debug.DebugLog
import io.github.evgeniytsupikov.purpose.service.PurposeAccessibilityService

/**
 * The Entry screen screen as a native Activity (no Flutter).
 *
 * Why not an overlay: in a TYPE_ACCESSIBILITY_OVERLAY window on the S23 Ultra the
 * keyboard appeared and hid at once (three fix attempts, 2026-12-03/04). In a normal
 * Activity the keyboard works as usual.
 *
 * The service opens it ([PurposeAccessibilityService.showEntry]) over the target app,
 * in its own task, hidden from Recents. It reports the answer to the service and closes.
 */
class EntryActivity : Activity() {

    private lateinit var targetPackage: String

    /** The answer has been reported (or the service closed the screen) — do not report again. */
    private var reported = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        targetPackage = intent.getStringExtra(EXTRA_PACKAGE) ?: run {
            finish()
            return
        }
        current = this
        setContentView(
            EntryScreen.build(
                context = this,
                appName = intent.getStringExtra(EXTRA_APP_NAME) ?: targetPackage,
                minuteOptions = intent.getIntArrayExtra(EXTRA_MINUTES)?.toList() ?: listOf(5, 15, 30),
                skipEnabled = intent.getBooleanExtra(EXTRA_SKIP, true),
                onResult = ::report,
            ),
        )
        DebugLog.add("entry", "opened for $targetPackage")
    }

    private fun report(result: EntryResult) {
        if (reported) return
        reported = true
        DebugLog.add("entry", "result: ${result::class.simpleName}")
        PurposeAccessibilityService.instance?.onEntryResult(targetPackage, result)
        finishWithoutAnimation()
    }

    @Deprecated("System back button on old Android versions")
    @Suppress("DEPRECATION")
    override fun onBackPressed() {
        report(EntryResult.Back)
    }

    /**
     * The screen is no longer visible and there is no answer — the user left (Home, Recents…).
     * While the Entry screen is open the engine ignores home-screen panels, so the screen reports leaving itself.
     */
    override fun onStop() {
        super.onStop()
        if (!reported && !isChangingConfigurations) report(EntryResult.Left)
    }

    override fun onDestroy() {
        if (current === this) current = null
        super.onDestroy()
    }

    @Suppress("DEPRECATION")
    private fun finishWithoutAnimation() {
        finish()
        overridePendingTransition(0, 0)
    }

    companion object {
        private const val EXTRA_PACKAGE = "package"
        private const val EXTRA_APP_NAME = "app_name"
        private const val EXTRA_MINUTES = "minutes"
        private const val EXTRA_SKIP = "skip"

        /** The open Entry screen; null — closed. Main thread only. */
        private var current: EntryActivity? = null

        fun open(context: Context, packageName: String, appName: String, minutes: List<Int>, skipEnabled: Boolean) {
            val intent = Intent(context, EntryActivity::class.java)
                .putExtra(EXTRA_PACKAGE, packageName)
                .putExtra(EXTRA_APP_NAME, appName)
                .putExtra(EXTRA_MINUTES, minutes.toIntArray())
                .putExtra(EXTRA_SKIP, skipEnabled)
                .addFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK or
                        Intent.FLAG_ACTIVITY_CLEAR_TASK or
                        Intent.FLAG_ACTIVITY_NO_ANIMATION or
                        Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS,
                )
            context.startActivity(intent)
        }

        /** Close without an answer (the user left the target app, or the service stops). */
        fun close() {
            current?.let {
                it.reported = true
                it.finishWithoutAnimation()
            }
        }
    }
}
