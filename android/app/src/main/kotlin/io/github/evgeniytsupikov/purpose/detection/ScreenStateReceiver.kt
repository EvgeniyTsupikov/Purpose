package io.github.evgeniytsupikov.purpose.detection

import android.app.KeyguardManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import io.github.evgeniytsupikov.purpose.core.debug.DebugLog

/**
 * Screen off / unlock. Screen off counts as leaving the app (spec: the timer must not
 * run and the Check screen must not appear on the lock screen); there may be no window
 * event for it, hence broadcasts.
 *
 * "Back" = `ACTION_USER_PRESENT` (unlocked) or `ACTION_SCREEN_ON` without a locked keyguard.
 */
class ScreenStateReceiver(
    private val onScreenOff: () -> Unit,
    private val onUnlocked: () -> Unit,
) : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        DebugLog.add("screen", intent.action?.substringAfterLast('.') ?: "?")
        when (intent.action) {
            Intent.ACTION_SCREEN_OFF -> onScreenOff()
            Intent.ACTION_USER_PRESENT -> onUnlocked()
            Intent.ACTION_SCREEN_ON -> {
                val keyguard = context.getSystemService(Context.KEYGUARD_SERVICE) as KeyguardManager
                if (!keyguard.isKeyguardLocked) onUnlocked()
            }
        }
    }

    fun register(context: Context) {
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_OFF)
            addAction(Intent.ACTION_SCREEN_ON)
            addAction(Intent.ACTION_USER_PRESENT)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.registerReceiver(this, filter, Context.RECEIVER_NOT_EXPORTED)
        } else {
            context.registerReceiver(this, filter)
        }
    }

    fun unregister(context: Context) {
        try {
            context.unregisterReceiver(this)
        } catch (_: IllegalArgumentException) {
            // Not registered.
        }
    }
}
