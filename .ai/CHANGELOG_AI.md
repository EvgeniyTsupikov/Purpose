# Журнал изменений AI-ассистентов

Записи добавляются в хронологическом порядке, новая запись — сверху.

## 2026-12-04 04:25 CET

- **AI-агент и версия:** Claude Code
- **Суть изменения:** По журналу отладки владельца (сборка 18): через ~0,5 с после открытия `EntryActivity` служба получает `com.sec.android.app.launcher / android.widget.FrameLayout`, движок считал это уходом на рабочий стол, закрывал «Вход», Instagram снова на экране — «Вход» открывался заново (цикл). Теперь, пока «Вход» открыт, такие окна рабочего стола (не Activity) пропускаются (`ForegroundFilter.isLauncherPanel`), а настоящий уход сообщает сам экран: `EntryActivity.onStop` без ответа → `EntryScreen.Result.Left`, движок сбрасывает `foreground`, чтобы при возврате «Вход» показался снова.
- **Затронутые файлы:** `android/.../entry/EntryActivity.kt`, `android/.../entry/EntryScreen.kt`, `android/.../engine/ForegroundFilter.kt`, `android/.../engine/SessionEngine.kt`, `.ai/ARCHITECTURE.md`, `CHANGELOG.md`, `.ai/CHANGELOG_AI.md`
- **Проблемы, попытки и решения:**
  - *Проблемы:* клавиатура на «Входе» уже появлялась (в журнале `клавиатура=true`), но экран тут же пересоздавался.
  - *Что сработало:* `tool/kotlin_check.sh` — OK. На телефоне не проверено.

---

## 2026-12-04 04:10 CET

- **AI-агент и версия:** Claude Code
- **Суть изменения:** Экран «Вход» переведён с оверлея на нативный Activity (`entry/EntryActivity.kt`, вёрстка `entry/EntryScreen.kt` из бывшего `overlay/WhyOverlay.kt`) — решение владельца, т.к. в `TYPE_ACCESSIBILITY_OVERLAY` клавиатура не держалась. `SessionEngine` открывает его через `Host.showEntry`, результат — `onEntryResult`; `ForegroundFilter` считает его сквозным. `OverlayRoot` ловит «Назад» и через `OnBackInvokedCallback` (Android 13+/16). Номер версии на главном экране: `getStatus` отдаёт `versionName`/`versionCode`, CI собирает с `--build-number=run_number` и `--dart-define=PURPOSE_COMMIT`.
- **Затронутые файлы:**
  - `android/.../entry/EntryActivity.kt`, `android/.../entry/EntryScreen.kt` (новые), `android/.../overlay/WhyOverlay.kt` (удалён), `android/.../overlay/OverlayUi.kt`, `android/.../engine/SessionEngine.kt`, `android/.../engine/ForegroundFilter.kt`, `android/.../service/PurposeAccessibilityService.kt`, `android/.../MainActivity.kt`
  - `android/app/src/main/AndroidManifest.xml`, `res/values/styles.xml`, `res/values/colors.xml` (новый)
  - `lib/native/purpose_channel.dart`, `lib/pages/home_page.dart`, `test/widget_test.dart`, `.github/workflows/ci.yml`
  - `CLAUDE.md`, `CHANGELOG.md`, `.ai/CONTEXT.md`, `.ai/ARCHITECTURE.md`, `.ai/CHANGELOG_AI.md`
- **Проблемы, попытки и решения:**
  - *Проблемы:* ввод текста на «Входе» не работал и после фильтра сквозных окон.
  - *Что сработало:* `flutter analyze` — без замечаний, `flutter test` — 7/7, `tool/kotlin_check.sh` — OK. На телефоне не проверено.

---

## 2026-12-04 00:55 CET

- **AI-агент и версия:** Claude Code
- **Суть изменения:** `ForegroundFilter`: сменой приложения считается только Activity (`getActivityInfo` по пакету/классу события, с кэшем; для скрытых пакетов — по суффиксу `Activity`) или окно рабочего стола (`CATEGORY_HOME`, добавлен `<queries>`). Отброшенные события пишутся в журнал отладки. `OverlayUi.fullScreenParams(context)`: размер и положение окна явно = экран минус системные панели и вырез (`currentWindowMetrics`, `getInsetsIgnoringVisibility`), `FLAG_LAYOUT_IN_SCREEN`, `fitInsetsTypes = 0`.
- **Затронутые файлы:**
  - `android/.../engine/ForegroundFilter.kt`, `android/.../overlay/OverlayUi.kt`, `android/.../overlay/WhyOverlay.kt`, `android/.../overlay/CheckOverlay.kt`, `android/app/src/main/AndroidManifest.xml`
  - `CHANGELOG.md`, `.ai/ARCHITECTURE.md`, `.ai/CHANGELOG_AI.md`
- **Проблемы, попытки и решения:**
  - *Проблемы:* по записи экрана с S23 Ultra: «Вход» на мгновение пропадает (видна лента) и появляется снова; клавиатура появляется и исчезает; нижняя панель навигации закрыта окном (предыдущая попытка с `fitInsetsTypes` и `windowInsetsController.show` не помогла).
  - *Что пробовал:* гипотеза — события `TYPE_WINDOW_STATE_CHANGED` от всплывающих окон других пакетов (панель записи экрана) считались уходом из Instagram, окно пересоздавалось — отсюда и мигание, и пропажа клавиатуры.
  - *Что сработало:* `tool/kotlin_check.sh` — OK. На телефоне не проверено; журнал отладки покажет отброшенные события (`[filter]`) и размер окна (`[overlay] экран … → окно …`).

---

## 2026-12-04 00:38 CET

- **AI-агент и версия:** Claude Code
- **Суть изменения:** Введён словарь экранов: «Вход» («Зачем?») и «Проверка» («Still on task?») — в `CLAUDE.md` и `.ai/CONTEXT.md`. Основа этапа 2: `SessionEngine` планирует «Проверку» по активному времени (`Handler` + `elapsedRealtime`), пауза снимает таймер, возврат после срока показывает «Проверку» сразу. Новый `overlay/CheckOverlay.kt`: «Сделал, выхожу» (`done`, HOME), «Залип» (`distracted`, HOME), «Нужно ещё» → +1 / +5 мин (пишется в `extensions`), «Назад» — игнорирование: повтор через M, после K подряд — `kicked`, HOME. Кнопка «Тест (5 секунд)» на «Входе»: сессия с `planned_minutes = 0`, «Проверка» и повтор после игнорирования — через 5 с. Новые события ленты: `session_test`, `check_shown`, `extended`, `check_ignored`; методы `PurposeStore.addExtension`, `setIgnoredCount`.
- **Затронутые файлы:**
  - `android/.../engine/SessionEngine.kt`, `android/.../overlay/CheckOverlay.kt` (новый), `android/.../overlay/WhyOverlay.kt`, `android/.../overlay/OverlayUi.kt`, `android/.../data/PurposeStore.kt`, `android/.../service/PurposeAccessibilityService.kt`
  - `lib/pages/journal_page.dart`, `lib/pages/home_page.dart`, `lib/native/purpose_channel.dart`
  - `CLAUDE.md`, `CHANGELOG.md`, `.ai/CONTEXT.md`, `.ai/ROADMAP.md`, `.ai/CHANGELOG_AI.md`
- **Проблемы, попытки и решения:**
  - *Проблемы:* владелец попросил кнопку «Тест (5 секунд)», которой нужен следующий экран — «Проверка» из этапа 2; сделана основа этапа 2.
  - *Что сработало:* `flutter analyze` — без замечаний, `flutter test` — 7/7, `tool/kotlin_check.sh` — OK. На телефоне не проверено. Не сделано из этапа 2: экран погас = уход, восстановление сессии после перезапуска службы, YouTube.

---

## 2026-12-04 00:29 CET

- **AI-агент и версия:** Claude Code
- **Суть изменения:** Добавлено хранилище `PurposeStore` (SQLite `purpose.db`, без Room): таблица `sessions` (поля ТЗ, раздел 6) и `events` (лента событий, последние 5000). `SessionEngine` считает активное время (`elapsedRealtime`, без пауз), пишет начало/пропуск сессии, уход/возврат, закрытие `left` по правилу N, ручной сброс; служба при подключении закрывает «осиротевшие» сессии. Методы канала `getSessions`, `getEvents`. Flutter: экран «Журнал» с вкладками «Сессии» / «События» (по просьбе владельца — оба журнала).
- **Затронутые файлы:**
  - `android/.../data/PurposeStore.kt` (новый), `android/.../engine/SessionEngine.kt`, `android/.../service/PurposeAccessibilityService.kt`, `android/.../MainActivity.kt`
  - `lib/models/journal.dart` (новый), `lib/pages/journal_page.dart` (новый), `lib/native/purpose_channel.dart`, `lib/pages/home_page.dart`
  - `test/widget_test.dart`, `test/journal_format_test.dart` (новый)
  - `CLAUDE.md`, `CHANGELOG.md`, `.ai/CONTEXT.md`, `.ai/ARCHITECTURE.md`, `.ai/ROADMAP.md`, `.ai/CHANGELOG_AI.md`
- **Проблемы, попытки и решения:**
  - *Проблемы:* итоги `done` / `distracted` / `kicked` появятся только с окном «Still on task?» (этап 2); пока сессии закрываются как `left`.
  - *Что сработало:* `flutter analyze` — без замечаний, `flutter test` — 7/7, `tool/kotlin_check.sh` — OK. Работа с SQLite на телефоне не проверена.

---

## 2026-12-04 00:18 CET

- **AI-агент и версия:** Claude Code
- **Суть изменения:** Оверлей при показе явно просит систему показать системные панели (`windowInsetsController.show(systemBars)`, `BEHAVIOR_DEFAULT`). В журнал отладки пишется видимость строки состояния, панели навигации, клавиатуры и размер окна.
- **Затронутые файлы:**
  - `android/app/src/main/kotlin/io/github/evgeniytsupikov/purpose/overlay/OverlayUi.kt`, `.ai/CHANGELOG_AI.md`
- **Проблемы, попытки и решения:**
  - *Проблемы:* на S23 Ultra при появлении «Зачем?» пропадает нижняя панель навигации (после правки с `fitInsetsTypes`).
  - *Что пробовал:* гипотеза — окно в фокусе становится управляющим для системных панелей, и Samsung их скрывает.
  - *Что сработало:* `tool/kotlin_check.sh` — OK. На телефоне не проверено; журнал отладки покажет, видна ли панель по мнению системы.

---

## 2026-12-03 23:47 CET

- **AI-агент и версия:** Claude Code
- **Суть изменения:** Оверлеи больше не закрывают системные панели: без `FLAG_LAYOUT_IN_SCREEN`, `fitInsetsTypes = systemBars | displayCutout` (Android 11+), `FLAG_NOT_TOUCH_MODAL` — касания вне окна уходят шторке и кнопкам навигации. «Назад» по-прежнему ведёт на рабочий стол, «Домой» / «Недавние» уводят из Instagram и скрывают окно.
- **Затронутые файлы:**
  - `android/app/src/main/kotlin/io/github/evgeniytsupikov/purpose/overlay/OverlayUi.kt`
  - `CHANGELOG.md`, `.ai/ARCHITECTURE.md`, `.ai/CHANGELOG_AI.md`
- **Проблемы, попытки и решения:**
  - *Проблемы:* на S23 Ultra окно «Зачем?» перекрывало строку состояния и кнопки навигации — шторку и «Домой» нельзя было нажать.
  - *Что сработало:* `tool/kotlin_check.sh` — OK. На телефоне не проверено.

---

## 2026-12-03 23:30 CET

- **AI-агент и версия:** Claude Code
- **Суть изменения:** Кнопка «Открыть Instagram» на главном экране (видна, когда служба включена): сбрасывает сессию Instagram и запускает его — окно «Зачем?» появляется гарантированно. Новый метод канала `openApp`. Исправлено: переход в экран самого Purpose (Activity) больше не считается «сквозным» окном — это уход из целевого приложения (пауза); сквозными остаются только оверлеи Purpose (`ForegroundFilter.isTransient` теперь учитывает `className`).
- **Затронутые файлы:**
  - `android/.../MainActivity.kt`, `android/.../engine/ForegroundFilter.kt`, `android/.../engine/SessionEngine.kt`, `android/.../service/PurposeAccessibilityService.kt`
  - `lib/native/purpose_channel.dart`, `lib/pages/home_page.dart`, `test/widget_test.dart`
  - `CLAUDE.md`, `CHANGELOG.md`, `.ai/ARCHITECTURE.md`, `.ai/CHANGELOG_AI.md`
- **Проблемы, попытки и решения:**
  - *Проблемы:* весь пакет Purpose считался сквозным, поэтому сценарий «Instagram → Purpose → Instagram» не ставил сессию на паузу и не показывал окно.
  - *Что сработало:* `flutter analyze` — без замечаний, `flutter test` — 4/4, `tool/kotlin_check.sh` — OK. На телефоне не проверено.

---

## 2026-12-03 22:52 CET

- **AI-агент и версия:** Claude Code
- **Суть изменения:** Кнопки окна «Зачем?» получили отклик на нажатие: волна (`RippleDrawable`), короткая вибрация, запись в журнал отладки (`OverlayUi.onTap`). Неактивная «Начать» больше не молчит — по тапу показывает подсказку («Напиши задачу» / «Выбери время»). «Пропустить» тоже с волной.
- **Затронутые файлы:**
  - `android/app/src/main/kotlin/io/github/evgeniytsupikov/purpose/overlay/OverlayUi.kt`, `.../overlay/WhyOverlay.kt`
  - `CHANGELOG.md`, `.ai/ARCHITECTURE.md`, `.ai/CHANGELOG_AI.md`
- **Проблемы, попытки и решения:**
  - *Проблемы:* владелец попросил проверить кнопки: у «пилюль» был статичный фон без состояния нажатия, тап по неактивной «Начать» игнорировался без объяснения.
  - *Что сработало:* `tool/kotlin_check.sh` — OK. На телефоне не проверено. Секреты подписи заданы: `purpose-dev.apk` подписан тем же ключом, что CJ 1.1.0 (SHA-256 сертификата `62357de6…c0e5bb2`).

---

## 2026-12-03 16:06 CET

- **AI-агент и версия:** Claude Code
- **Суть изменения:** CI после сборки пересоздаёт пре-релиз `dev` (тег `dev` на текущем коммите) с файлом `purpose-dev.apk` — APK скачивается напрямую по постоянной ссылке, без zip-артефакта. Только для пушей в `main` и `claude/**`; добавлены `permissions: contents: write` и `concurrency`.
- **Затронутые файлы:**
  - `.github/workflows/ci.yml`, `README.md`, `CHANGELOG.md`, `.ai/CONTEXT.md`, `.ai/CHANGELOG_AI.md`
- **Проблемы, попытки и решения:**
  - *Проблемы:* артефакты Actions скачиваются только zip-архивом и только после входа в GitHub — неудобно с телефона.
  - *Что сработало:* проверяется первым запуском CI после этого коммита.

---

## 2026-12-03 15:41 CET

- **AI-агент и версия:** Claude Code
- **Суть изменения:** Журнал отладки открывается заметной кнопкой «Журнал отладки» на главном экране вместо иконки в шапке (по просьбе владельца).
- **Затронутые файлы:**
  - `lib/pages/home_page.dart`, `test/widget_test.dart`, `.ai/CONTEXT.md`, `CHANGELOG.md`, `.ai/CHANGELOG_AI.md`
- **Проблемы, попытки и решения:**
  - *Что сработало:* `flutter analyze` — без замечаний, `flutter test` — 3/3.

---

## 2026-12-03 15:35 CET

- **AI-агент и версия:** Claude Code
- **Суть изменения:** Окно «Зачем?»: фон непрозрачный; клавиатура больше не открывается автоматически (`SOFT_INPUT_STATE_HIDDEN` вместо `STATE_VISIBLE`), а запрашивается `showSoftInput` при фокусе поля; корневой контейнер оверлея больше не фокусируемый. Добавлен журнал отладки в памяти (`debug/DebugLog.kt`, методы канала `getDebugLog`/`clearDebugLog`, Flutter-экран «Отладка» с копированием).
- **Затронутые файлы:**
  - `android/app/src/main/kotlin/io/github/evgeniytsupikov/purpose/{MainActivity.kt, debug/DebugLog.kt, engine/SessionEngine.kt, overlay/OverlayUi.kt, overlay/WhyOverlay.kt, service/PurposeAccessibilityService.kt}`
  - `lib/native/purpose_channel.dart`, `lib/pages/home_page.dart`, `lib/pages/debug_log_page.dart`, `test/widget_test.dart`
  - `CLAUDE.md`, `CHANGELOG.md`, `.ai/CONTEXT.md`, `.ai/ARCHITECTURE.md`, `.ai/CHANGELOG_AI.md`
- **Проблемы, попытки и решения:**
  - *Проблемы:* на S23 Ultra клавиатура в окне «Зачем?» появлялась и сразу исчезала; лента Instagram просвечивала через окно.
  - *Что пробовал:* гипотезы — конфликт автопоказа (`STATE_VISIBLE`) с нажатием на поле и перехват фокуса корневым контейнером (`isFocusableInTouchMode`). Исправлены обе.
  - *Что сработало:* пока не проверено на телефоне. Если не поможет — журнал отладки покажет смену фокуса окна и видимость клавиатуры; запасной вариант — отдельная нативная Activity для ввода задачи.

---

## 2026-12-03 15:22 CET

- **AI-агент и версия:** Claude Code
- **Суть изменения:** Задокументирована блокировка установки APK Play Защитой (приложения со спец. возможностями из неизвестных источников) и обход.
- **Затронутые файлы:**
  - `.ai/ARCHITECTURE.md`, `README.md`, `.ai/CHANGELOG_AI.md`
- **Проблемы, попытки и решения:**
  - *Проблемы:* при установке APK из CI на S23 Ultra — «App blocked to protect your device».
  - *Что сработало:* временное отключение проверки Play Защитой или установка через adb.

---

## 2026-12-03 14:49 CET

- **AI-агент и версия:** Claude Code
- **Суть изменения:** Создан проект Purpose (этап 1 MVP): Flutter 3.50.1 + Kotlin, `applicationId = io.github.evgeniytsupikov.purpose`. Нативная служба спец. возможностей детектирует Instagram и показывает нативный оверлей «Зачем?» (задача, 5/15/30 мин, «Начать», «Пропустить», «Назад» → рабочий стол); настройки захардкожены. Пауза N = 5 мин, чтобы окно не появлялось при каждом возврате. Flutter-экран статуса службы. Подпись release через `android/key.properties` (как в CJ). CI собирает APK и выкладывает в артефакты. Добавлены `PURPOSE_SPEC.md` (ТЗ), `CLAUDE.md`, `.ai/` (по образцу CJ + `ARCHITECTURE.md`, `ROADMAP.md`), `tool/kotlin_check.sh`.
- **Затронутые файлы:**
  - `pubspec.yaml`, `pubspec.lock`, `analysis_options.yaml`, `.gitignore`, `.metadata`
  - `lib/main.dart`, `lib/native/purpose_channel.dart`, `lib/pages/home_page.dart`, `test/widget_test.dart`
  - `android/` (шаблон Flutter), `android/app/build.gradle.kts`, `android/app/src/main/AndroidManifest.xml`
  - `android/app/src/main/res/xml/accessibility_service_config.xml`, `android/app/src/main/res/values/strings.xml`
  - `android/app/src/main/kotlin/io/github/evgeniytsupikov/purpose/**`
  - `.github/workflows/ci.yml`, `tool/kotlin_check.sh`
  - `PURPOSE_SPEC.md`, `CLAUDE.md`, `README.md`, `CHANGELOG.md`, `.ai/*`
- **Проблемы, попытки и решения:**
  - *Проблемы:* в облачной среде нет Android SDK (dl.google.com и jar-файлы maven.google.com закрыты прокси) — `flutter build apk` локально невозможен. У CJ экспорта ещё нет, сравнивать формат не с чем.
  - *Что пробовал:* Flutter 3.50.1 из git (как в CJ) — `flutter create`, `analyze`, `test` работают. Kotlin компилировал kotlinc 2.2.20 против Robolectric `android-all` (Maven Central) и `flutter_embedding` (storage.googleapis.com); `LifecycleOwner` из androidx недоступен — заменён заглушкой.
  - *Что сработало:* `flutter analyze` — без замечаний, `flutter test` — 2/2, `tool/kotlin_check.sh` — Kotlin компилируется с `-Werror`. Сборку APK проверяет CI. Шаблон Flutter 3.50 подключает `material_ui` вместо устаревшего `package:flutter/material.dart` — используется он. Хранилище данных: владелец — Kotlin (SQLite + SharedPreferences), Flutter — только через `MethodChannel` (см. `.ai/ARCHITECTURE.md`).
