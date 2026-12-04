package io.github.evgeniytsupikov.purpose.engine

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.view.inputmethod.InputMethodManager
import io.github.evgeniytsupikov.purpose.debug.DebugLog

/**
 * Отсекает «сквозные» окна: они появляются поверх приложения, но не означают,
 * что пользователь из него ушёл (клавиатура, шторка, запись экрана, сам Purpose и т.п.).
 *
 * Без этого фильтра панель записи экрана выглядела бы как уход из Instagram:
 * экран «Вход» пересоздавался (мигание, пропадала клавиатура) — S23 Ultra, 2026-12-04.
 */
class ForegroundFilter(
    context: Context,
    /** Activity экрана «Вход»: открывается поверх целевого приложения — не уход из него. */
    private val entryActivityClass: String,
) {

    private val ownPackage = context.packageName
    private val packageManager = context.packageManager
    private val inputMethodManager =
        context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager

    /** Кэш «это полноэкранный экран приложения (Activity)?» по `пакет/класс`. */
    private val activityCache = HashMap<String, Boolean>()

    /**
     * true — событие не означает смену приложения на экране: клавиатура, шторка,
     * всплывающие окна и панели других приложений (запись экрана, пузыри, тосты),
     * собственные оверлеи Purpose.
     *
     * Сменой приложения считаем только открытие **Activity** (полноэкранного экрана)
     * или любое окно рабочего стола / «Недавних».
     */
    fun isTransient(packageName: String, className: String?): Boolean = when {
        packageName == ownPackage && className == entryActivityClass -> true
        packageName in SYSTEM_OVERLAYS || packageName in imePackages() -> true
        packageName in launcherPackages() -> false
        else -> !isActivity(packageName, className)
    }

    /**
     * Окно рабочего стола, которое не является его Activity (у Samsung — `FrameLayout`).
     * Так выглядит и настоящий уход на рабочий стол, и анимация перехода, когда служба
     * открывает «Вход» в отдельной задаче (2026-12-04, S23 Ultra: «Вход» закрывался
     * и открывался заново по кругу).
     */
    fun isLauncherPanel(packageName: String, className: String?): Boolean =
        packageName in launcherPackages() && !isActivity(packageName, className)

    private fun isActivity(packageName: String, className: String?): Boolean {
        if (className.isNullOrEmpty()) return false
        val key = "$packageName/$className"
        activityCache[key]?.let { return it }
        val result = try {
            packageManager.getActivityInfo(ComponentName(packageName, className), 0)
            true
        } catch (_: PackageManager.NameNotFoundException) {
            // Пакет может быть скрыт от нас (видимость пакетов Android 11+): тогда — по имени класса.
            if (isVisible(packageName)) false else className.endsWith("Activity")
        }
        if (!result) DebugLog.add("filter", "не экран приложения: $key")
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

    /** Рабочие столы (у Samsung это ещё и «Недавние»). */
    private fun launcherPackages(): Set<String> =
        packageManager.queryIntentActivities(
            Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME),
            PackageManager.MATCH_DEFAULT_ONLY,
        ).mapTo(HashSet()) { it.activityInfo.packageName }

    /** Клавиатуры: список может меняться (установили новую), поэтому читаем каждый раз. */
    private fun imePackages(): Set<String> =
        try {
            inputMethodManager.enabledInputMethodList.mapTo(HashSet()) { it.packageName }
        } catch (_: RuntimeException) {
            emptySet()
        }

    private companion object {
        val SYSTEM_OVERLAYS = setOf(
            "android", // системные диалоги (выбор приложения, «приложение не отвечает»)
            "com.android.systemui", // шторка, экран блокировки, громкость
            "com.samsung.android.app.cocktailbarservice", // Samsung Edge-панель
            "com.samsung.android.honeyboard", // клавиатура Samsung (на случай, если её нет в списке IME)
        )
    }
}
