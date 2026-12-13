# Purpose — memo for Claude

**First read `.ai/CONTEXT.md`** — working rules, the change log (`.ai/CHANGELOG_AI.md`) and how the project works (`.ai/ARCHITECTURE.md`). **Before touching code, check `STRUCTURE.md`** — where every file lives and where new code goes; keep it up to date. Spec — `PURPOSE_SPEC.md`, stages — `.ai/ROADMAP.md`. Branches, PRs into `beta`, commit rules — `CONTRIBUTING.md`. License — GPL-3.0.

## Architecture in two lines

Flutter is UI only (onboarding, journal, settings). The accessibility service, timers and the Entry / Check screens are native Kotlin and work without Flutter: the Check screen is a `TYPE_ACCESSIBILITY_OVERLAY` window, the Entry screen is a native Activity (`EntryActivity`; owner's decision 2026-12-04: the keyboard did not work in an overlay). No Flutter overlay packages.

## Glossary (screen names)

| Name in code / docs | Name with the owner (Russian) | Title on screen | Code |
|---|---|---|---|
| **Entry screen** — shown when a tracked app opens: task and time | **«Вход»** | «Зачем?» | `entry/` |
| **Check screen** — shown when the session time is up | **«Проверка»** | «Still on task?» | `check/` |
| **Test button** — on the Entry screen: session without a task, Check screen after 5 s (and 5 s again after ignoring) | **«Тест (5 секунд)»** | — | `SessionEngine.TEST_MS` |

## Data storage (chosen approach)

**Kotlin is the only owner of the data; Flutter reaches it only through the `MethodChannel`.**

- Sessions — SQLite (`SQLiteOpenHelper`, no Room), file `purpose.db` in the app directory (`core/db/PurposeDatabase.kt`). The service writes.
- Settings — native `SharedPreferences` (`core/settings/SettingsStore.kt`); the service reads them on every event, so changes from Flutter apply at once.
- Flutter never opens the database file and does not use sqflite/drift/shared_preferences for Purpose data.

## MethodChannel `io.github.evgeniytsupikov.purpose/native`

Kotlin: `channel/` (one file per method group). Dart: `lib/core/native/purpose_channel.dart` + the feature's `*_api.dart`.

| Method | Arguments | Answer | Since stage | Kotlin group / Dart API |
|---|---|---|---|---|
| `getStatus` | — | `{accessibilityEnabled: bool, serviceRunning: bool, purposeEnabled: bool, versionName: String, versionCode: int}` (`purposeEnabled` — the master switch) | 1 | `AppMethods` / `HomeApi` |
| `setPurposeEnabled` | `{enabled: bool}` | `null`. Master switch (app bar): off — Purpose shows nothing, running sessions pause, open screens close; stored in SharedPreferences | 2 | `SettingsMethods` / `HomeApi` |
| `openAccessibilitySettings` | — | `null`. Opens the Purpose service's own page (Android 11+ `ACTION_ACCESSIBILITY_DETAILS_SETTINGS`), else the accessibility list with Purpose highlighted | 1 | `AppMethods` / `HomeApi` |
| `openAppInfo` | — | `null` (App info screen — for "Allow restricted settings") | 1 | `AppMethods` / `HomeApi` |
| `openBatterySettings` | — | `bool` — battery optimization settings (fallback: App info); `false` — nothing opened | 3 | `AppMethods` / `SettingsApi` |
| `getSettings` | — | `{enabled, trackedPackages: List<String>, tracked: List<{packageName, appName}>, entryMinutes: List<int>, extensionMinutes: List<int>, skipEnabled: bool, skipMinutes, pauseThresholdMinutes, ignoreRepeatMinutes, ignoresBeforeKick: int}` (spec, section 5) | 3 | `SettingsMethods` / `SettingsApi` |
| `setSettings` | same keys as `getSettings` without `enabled` / `tracked` | `bool` — `false`: a field missing or out of range (limits — `PurposeSettings.isValid`). `enabled` is ignored (use `setPurposeEnabled`) | 3 | `SettingsMethods` / `SettingsApi` |
| `getLanguage` | — | `String?` — interface language `ru`/`en`/`uk`/`de`; `null` — not chosen yet (first launch) | 3 | `SettingsMethods` / `LanguageApi` (`lib/core/l10n/language.dart`) |
| `setLanguage` | `{code: String}` | `bool` — `false`: unknown code (`AppLanguage.parse`) | 3 | `SettingsMethods` / `LanguageApi` |
| `listLaunchableApps` | — | `List<{packageName, appName}>` — apps with a home-screen icon except Purpose, sorted by name | 3 | `SettingsMethods` / `SettingsApi` |
| `openApp` | `{packageName: String, resetSession: bool}` | `bool` — `false` if the app is not installed. `resetSession` forgets its session so the Entry screen appears | 1 | `AppMethods` / `HomeApi` |
| `getSessions` | `{limit: int}` (default 200), `since: int?` (epoch ms — only sessions started from then; home «Сегодня») | `List<Map>` — sessions, newest first; fields as in the spec, section 6 (`startedAt`/`endedAt` — epoch ms, `outcome` = null while running) | 2 | `JournalMethods` / `JournalApi` |
| `getEvents` | `{limit: int}` (default 500) | `List<Map>` — feed: `{at, type, appPackage, appName, sessionId, details}`, newest first; types — `journal/EventType.kt` | 2 | `JournalMethods` / `JournalApi` |
| `shareExport` | — | `null`; system Share with the export JSON as text. Error `too_big` — journal over ~400 KB (use save) | 4 | `ExportMethods` / `ExportApi` |
| `saveExport` | — | `bool` — saved via the system "Save as"; `false` — cancelled | 4 | `ExportMethods` / `ExportApi` |
| `importFile` | — | `{imported: int, skipped: int, settingsApplied: bool}`, `null` — cancelled. Error `import` with a user-facing message — not a Purpose file / broken. Format — `docs/export-format.md` | 4 | `ExportMethods` / `ExportApi` |
| `getDebugLog` | — | `List<String>` — debug log, newest first | 1 | `DebugMethods` / `DebugLogApi` |
| `clearDebugLog` | — | `null` | 1 | `DebugMethods` / `DebugLogApi` |

Add every new method to this table right away.

## Commands

```bash
flutter pub get
flutter analyze            # no issues
flutter test
tool/kotlin_check.sh       # compile Kotlin + run Kotlin unit tests without the Android SDK (cloud sessions)
tool/structure_check.sh    # files not described in STRUCTURE.md (warning only, also in CI)
flutter build apk --release   # needs the Android SDK; otherwise CI, artifact purpose-apk
```
