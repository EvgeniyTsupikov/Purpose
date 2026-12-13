package io.github.evgeniytsupikov.purpose.core.apps

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import io.github.evgeniytsupikov.purpose.core.settings.PurposeSettings

/**
 * Installed apps as the user sees them: names and the list for the app picker.
 * Visibility on Android 11+ comes from the `MAIN/LAUNCHER` entry in the manifest's `<queries>`.
 */
object InstalledApps {

    /** An app with a home-screen icon. */
    data class App(val packageName: String, val name: String)

    /** The app's name; for an app that is not installed — a known name or the package. */
    fun label(context: Context, packageName: String): String {
        val pm = context.packageManager
        return try {
            val info = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getApplicationInfo(packageName, PackageManager.ApplicationInfoFlags.of(0))
            } else {
                @Suppress("DEPRECATION")
                pm.getApplicationInfo(packageName, 0)
            }
            pm.getApplicationLabel(info).toString()
        } catch (_: PackageManager.NameNotFoundException) {
            KNOWN_NAMES[packageName] ?: packageName
        }
    }

    /** Apps with a home-screen icon, except Purpose itself, sorted by name. */
    fun launchable(context: Context): List<App> {
        val pm = context.packageManager
        val probe = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val resolved = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.queryIntentActivities(probe, PackageManager.ResolveInfoFlags.of(0))
        } else {
            @Suppress("DEPRECATION")
            pm.queryIntentActivities(probe, 0)
        }
        val byPackage = LinkedHashMap<String, String>()
        for (info in resolved) {
            val pkg = info.activityInfo?.packageName ?: continue
            if (pkg == context.packageName || pkg in byPackage) continue
            byPackage[pkg] = info.loadLabel(pm)?.toString()?.ifBlank { null } ?: label(context, pkg)
        }
        return byPackage.map { (pkg, name) -> App(pkg, name) }.sortedBy { it.name.lowercase() }
    }

    private val KNOWN_NAMES = mapOf(
        PurposeSettings.INSTAGRAM to "Instagram",
        PurposeSettings.YOUTUBE to "YouTube",
    )
}
