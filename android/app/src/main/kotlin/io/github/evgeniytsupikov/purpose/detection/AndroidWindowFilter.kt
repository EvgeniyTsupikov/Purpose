package io.github.evgeniytsupikov.purpose.detection

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.view.inputmethod.InputMethodManager
import io.github.evgeniytsupikov.purpose.core.debug.DebugLog

/**
 * [WindowFilter] backed by PackageManager.
 *
 * Only an **Activity** (a full screen of an app) or any home-screen window counts as
 * an app change. Without this, the screen-recorder panel looked like leaving Instagram
 * and the Entry screen was recreated (flicker, lost keyboard) — S23 Ultra, 2026-12-04.
 */
class AndroidWindowFilter(
    context: Context,
    /** The Entry screen Activity: opens over the target app, so it is not leaving it. */
    private val entryActivityClass: String,
) : WindowFilter {

    private val ownPackage = context.packageName
    private val packageManager = context.packageManager
    private val inputMethodManager =
        context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager

    /** Cache of "is this `package/class` an Activity?". */
    private val activityCache = HashMap<String, Boolean>()

    override fun isTransient(packageName: String, className: String?): Boolean = when {
        packageName == ownPackage && className == entryActivityClass -> true
        packageName in SYSTEM_OVERLAYS || packageName in imePackages() -> true
        packageName in launcherPackages() -> false
        else -> !isActivity(packageName, className)
    }

    override fun isLauncherPanel(packageName: String, className: String?): Boolean =
        packageName in launcherPackages() && !isActivity(packageName, className)

    private fun isActivity(packageName: String, className: String?): Boolean {
        if (className.isNullOrEmpty()) return false
        val key = "$packageName/$className"
        activityCache[key]?.let { return it }
        val result = try {
            packageManager.getActivityInfo(ComponentName(packageName, className), 0)
            true
        } catch (_: PackageManager.NameNotFoundException) {
            // The package may be hidden from us (package visibility, Android 11+): judge by class name.
            if (isVisible(packageName)) false else className.endsWith("Activity")
        }
        if (!result) DebugLog.add("filter", "not an app screen: $key")
        activityCache[key] = result
        return result
    }

    private fun isVisible(packageName: String): Boolean =
        try {
            packageManager.getApplicationInfo(packageName, 0)
            true
        } catch (_: PackageManager.NameNotFoundException) {
            false
        }

    /** Home screens (on Samsung also Recents). */
    private fun launcherPackages(): Set<String> =
        packageManager.queryIntentActivities(
            Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME),
            PackageManager.MATCH_DEFAULT_ONLY,
        ).mapTo(HashSet()) { it.activityInfo.packageName }

    /** Keyboards. Read every time: the user may install a new one. */
    private fun imePackages(): Set<String> =
        try {
            inputMethodManager.enabledInputMethodList.mapTo(HashSet()) { it.packageName }
        } catch (_: RuntimeException) {
            emptySet()
        }

    private companion object {
        val SYSTEM_OVERLAYS = setOf(
            "android", // system dialogs (app chooser, "app isn't responding")
            "com.android.systemui", // notification shade, lock screen, volume
            "com.samsung.android.app.cocktailbarservice", // Samsung Edge panel
            "com.samsung.android.honeyboard", // Samsung keyboard (in case it is not in the IME list)
        )
    }
}
