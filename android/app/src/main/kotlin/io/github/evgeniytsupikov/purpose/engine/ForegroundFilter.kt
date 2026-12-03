package io.github.evgeniytsupikov.purpose.engine

import android.content.Context
import android.view.inputmethod.InputMethodManager

/**
 * Отсекает «сквозные» окна: они появляются поверх приложения, но не означают,
 * что пользователь из него ушёл (клавиатура, шторка, сам Purpose и т.п.).
 *
 * Без этого фильтра вызов клавиатуры в Instagram выглядел бы как уход из Instagram.
 */
class ForegroundFilter(context: Context) {

    private val ownPackage = context.packageName
    private val inputMethodManager =
        context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager

    fun isTransient(packageName: String): Boolean =
        packageName == ownPackage ||
            packageName in SYSTEM_OVERLAYS ||
            packageName in imePackages()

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
