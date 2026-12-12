package io.github.evgeniytsupikov.purpose.session

import io.github.evgeniytsupikov.purpose.check.CheckResult

/**
 * What [SessionEngine] needs from Android. Implemented by the accessibility service;
 * a fake in tests.
 */
interface SessionHost {
    fun goHome()

    fun appName(packageName: String): String

    /** Open the Entry screen over [packageName]; the answer comes to [SessionEngine.onEntryResult]. */
    fun showEntry(packageName: String, appName: String, minuteOptions: List<Int>, skipEnabled: Boolean)

    /** Close the Entry screen without an answer. */
    fun hideEntry()

    /** Show the Check screen overlay over [packageName]. */
    fun showCheck(packageName: String, intent: String, extensionMinutes: List<Int>, onResult: (CheckResult) -> Unit)

    fun hideCheck()
}
