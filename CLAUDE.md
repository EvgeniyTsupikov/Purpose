# Purpose — памятка для Claude

**Сначала прочитай `.ai/CONTEXT.md`** — там правила работы, журнал (`.ai/CHANGELOG_AI.md`) и устройство проекта (`.ai/ARCHITECTURE.md`). ТЗ — `PURPOSE_SPEC.md`, этапы — `.ai/ROADMAP.md`.

## Архитектура в двух строках

Flutter — только UI (онбординг, журнал, настройки). Служба спец. возможностей, таймеры и экраны «Вход» / «Проверка» — нативный Kotlin, работают без Flutter: «Проверка» — оверлей `TYPE_ACCESSIBILITY_OVERLAY`, «Вход» — нативный Activity (`EntryActivity`; по решению владельца 2026-12-04: в оверлее не работала клавиатура). Flutter-пакеты для оверлеев не используются.

## Словарь (как называем экраны)

| Название | Что это | Заголовок на экране | Код |
|---|---|---|---|
| **«Вход»** | экран при открытии отслеживаемого приложения: задача и время | «Зачем?» | `entry/EntryActivity.kt`, `entry/EntryScreen.kt` |
| **«Проверка»** | окно, когда время сессии вышло | «Still on task?» | `overlay/CheckOverlay.kt` |
| **«Тест (5 секунд)»** | кнопка на «Входе»: сессия без задачи, «Проверка» через 5 с (и повтор после игнорирования — тоже 5 с) | — | `SessionEngine.TEST_MS` |

## Хранение данных (выбранный способ)

**Kotlin — единственный владелец данных; Flutter обращается к ним только через `MethodChannel`.**

- Сессии — SQLite (`SQLiteOpenHelper`, без Room), файл `purpose.db` в каталоге приложения. Пишет служба.
- Настройки — нативные `SharedPreferences`; служба читает их при каждом событии, поэтому изменения из Flutter применяются сразу.
- Flutter не открывает файл БД и не использует sqflite/drift/shared_preferences для данных Purpose.

## MethodChannel `io.github.evgeniytsupikov.purpose/native`

Kotlin: `MainActivity.kt`. Dart: `lib/native/purpose_channel.dart`.

| Метод | Аргументы | Ответ | С этапа |
|---|---|---|---|
| `getStatus` | — | `{accessibilityEnabled: bool, serviceRunning: bool, versionName: String, versionCode: int}` | 1 |
| `openAccessibilitySettings` | — | `null` | 1 |
| `openAppInfo` | — | `null` (экран «О приложении» — для «Разрешить ограниченные настройки») | 1 |
| `openApp` | `{packageName: String, resetSession: bool}` | `bool` — `false`, если приложение не установлено. `resetSession` забывает его сессию, чтобы появилось «Зачем?» | 1 |
| `getSessions` | `{limit: int}` (по умолчанию 200) | `List<Map>` — сессии, новые первыми; поля как в ТЗ, раздел 6 (`startedAt`/`endedAt` — epoch ms, `outcome` = null, пока идёт) | 2 |
| `getEvents` | `{limit: int}` (по умолчанию 500) | `List<Map>` — лента: `{at, type, appPackage, appName, sessionId, details}`, новые первыми; типы — `PurposeStore.Event` | 2 |
| `getDebugLog` | — | `List<String>` — журнал отладки, новые записи первыми | 1 |
| `clearDebugLog` | — | `null` | 1 |

Новый метод — сразу добавить в эту таблицу.

## Команды

```bash
flutter pub get
flutter analyze            # без замечаний
flutter test
tool/kotlin_check.sh       # компиляция Kotlin без Android SDK (облачная среда)
flutter build apk --release   # нужен Android SDK; иначе — CI, артефакт purpose-apk
```
