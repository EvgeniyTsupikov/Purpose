# Project structure

The map of the repository: what every folder and file is for, and where new code goes.
**Read it before working on the code, and update it in the same commit whenever you add, move, rename or delete a file.**

## Principles

- **Feature-first with a shared core.** `core/` holds what several features use (database, styles, debug log, time, channel client). Every other folder is one feature. `core/` never imports a feature.
- **Kotlin and Dart mirror each other.** Feature folders have the same names on both sides where both sides exist (`journal`, `debug_log` ↔ `DebugMethods`…).
- **Every file is named here.** `tool/structure_check.sh` (also run in CI as a warning) lists files missing from this document.
- **One job per file**, aiming at ≤ 200 lines. A file that grows past that is a hint to split it.
- **Features talk through small interfaces.** The session logic (`session/SessionEngine.kt`) depends only on interfaces (`SessionHost`, `WindowFilter`, `SessionStore`, `EventLog`, `Clock`, `OneShotTimer`), so it has no Android imports and is unit-tested.
- **Language.** Code, comments and docs are English. User-facing texts (UI, journal entries) are Russian.

## Top level

```
.
├─ STRUCTURE.md          ← this file
├─ CLAUDE.md             short memo for AI assistants: data ownership, channel methods, commands
├─ PURPOSE_SPEC.md       product spec (source of requirements; the owner's document, in Russian)
├─ docs/export-format.md the export file format (`life-control-export` v1)
├─ README.md             what the app is, how to build and install it
├─ CHANGELOG.md          user-facing release history (Keep a Changelog)
├─ CONTRIBUTING.md       how to work in the repo: branches, PRs into beta, checks, commit rules
├─ LICENSE               GPL-3.0 (full text)
├─ .ai/                  AI assistant docs (see below)
├─ lib/                  Flutter UI (Dart)
├─ test/                 Flutter tests, mirroring lib/
├─ android/              Android project; native Kotlin code under android/app/src/
├─ tool/                 developer scripts
├─ .github/workflows/    CI
├─ pubspec.yaml / .lock  Flutter package and dependencies
└─ analysis_options.yaml Dart lints
```

### `.ai/`

| File | Purpose |
|---|---|
| `CONTEXT.md` | Entry point for AI assistants: rules, glossary, how to check changes |
| `ARCHITECTURE.md` | How the app works: process, session states, storage, Android/Samsung pitfalls |
| `ROADMAP.md` | MVP stages: done / next |
| `CHANGELOG_AI.md` | Mandatory log of every AI change, newest first |

## Native part (Kotlin)

`android/app/src/main/kotlin/io/github/evgeniytsupikov/purpose/` — package `io.github.evgeniytsupikov.purpose`. Folder = package.

```
purpose/
├─ MainActivity.kt                 Flutter host; registers the channel method groups
├─ channel/                        Flutter ↔ Kotlin MethodChannel
│  ├─ NativeChannel.kt             channel name, registration, MethodHandler type
│  ├─ AppMethods.kt                getStatus, openAccessibilitySettings, openAppInfo, openBatterySettings, openApp
│  ├─ JournalMethods.kt            getSessions (optionally since a moment), getEvents
│  ├─ SettingsMethods.kt           getSettings, setSettings, setPurposeEnabled (master switch), listLaunchableApps
│  ├─ ExportMethods.kt             shareExport, saveExport, importFile (system file pickers; MainActivity forwards onActivityResult)
│  └─ DebugMethods.kt              getDebugLog, clearDebugLog
├─ service/
│  └─ PurposeAccessibilityService.kt  accessibility service: receives window events, wires the parts
│                                     together, implements SessionHost (opens/closes screens, goes home)
├─ detection/                      what is on screen
│  ├─ WindowFilter.kt              interface: transient windows, home-screen panels
│  ├─ AndroidWindowFilter.kt       implementation via PackageManager (Activity check, launchers, keyboards)
│  └─ ScreenStateReceiver.kt       screen off / unlock broadcasts → SessionEngine.onScreenOff / onUnlocked
├─ session/                        session rules (pure Kotlin, unit-tested)
│  ├─ SessionEngine.kt             decisions: Entry/Check screens, timer, pause, ignoring
│  ├─ Session.kt                   one open session, active-time math
│  ├─ OpenSession.kt               a session row left open by a previous service run (for restore)
│  ├─ Outcome.kt                   done / distracted / kicked / left
│  ├─ SessionHost.kt               interface: what the engine needs from Android
│  ├─ SessionRecorder.kt           writes session changes to the store and the event feed
│  ├─ SessionStore.kt              interface: session journal storage
│  └─ SqliteSessionStore.kt        implementation on the `sessions` table
├─ journal/                        event feed
│  ├─ EventType.kt                 event type codes (labels live in Flutter)
│  ├─ EventLog.kt                  interface
│  └─ SqliteEventLog.kt            implementation on the `events` table
├─ entry/                          Entry screen (UI «Вход», title «Зачем?»)
│  ├─ EntryActivity.kt             native Activity hosting the screen, reports the answer
│  ├─ EntryScreen.kt               layout: task field, time buttons, Start/Skip/Test
│  └─ EntryResult.kt               the user's answer (Start, Skip, Test, Back, Left)
├─ check/                          Check screen (UI «Проверка», title «Still on task?»)
│  ├─ CheckOverlay.kt              shows/hides the accessibility overlay window
│  ├─ CheckScreen.kt               layout: Done / Distracted / Need more
│  └─ CheckResult.kt               the user's answer (Done, Distracted, Extend, Ignored)
├─ export/                         export / import (spec, section 7)
│  ├─ ExportFormat.kt              the `life-control-export` v1 envelope: build and parse (org.json)
│  ├─ ImportedSession.kt           a session read from a file
│  └─ Importer.kt                  applies a parsed file: idempotent by id, settings except the master switch
└─ core/                           shared, feature-agnostic
   ├─ db/PurposeDatabase.kt        `purpose.db` schema, migrations, cursor helpers
   ├─ debug/DebugLog.kt            in-memory debug log (shown in Flutter)
   ├─ apps/InstalledApps.kt        app names and the list of apps with a home-screen icon (app picker)
   ├─ settings/PurposeSettings.kt  settings, defaults (spec, section 5) and their limits (isValid)
   ├─ settings/AppLanguage.kt      supported interface languages (ru, en, uk, de) and code validation
   ├─ settings/SettingsCodec.kt    settings ↔ camelCase map (channel and export format), validated
   ├─ settings/SettingsStore.kt    settings and the interface language persisted in SharedPreferences, read on every event
   ├─ time/
   │  ├─ Clock.kt                  interface: monotonic and wall time
   │  ├─ OneShotTimer.kt           interface: one pending action
   │  ├─ SystemClockSource.kt      Clock on SystemClock / System.currentTimeMillis
   │  └─ HandlerTimer.kt           OneShotTimer on the main-thread Handler
   └─ ui/                          native screen building blocks
      ├─ Palette.kt                colors, dp()
      ├─ Widgets.kt                text, pill and text buttons, rows, tap handling
      ├─ ScreenRoot.kt             root container: Back handling, insets, debug logging
      └─ OverlayWindow.kt          window params of accessibility overlays
```

Other Android files:

| Path | Purpose |
|---|---|
| `android/app/src/test/kotlin/.../session/SessionEngineTest.kt` | JVM unit tests of the session rules |
| `android/app/src/test/kotlin/.../session/SessionTest.kt` | JVM unit tests of active-time math |
| `android/app/src/test/kotlin/.../session/Fakes.kt` | fakes for the tests: time, host, filter, stores |
| `android/app/src/test/kotlin/.../core/settings/SettingsCodecTest.kt` | JVM unit tests of the settings limits and the map format |
| `android/app/src/test/kotlin/.../core/settings/AppLanguageTest.kt` | JVM unit tests of the language codes |
| `android/app/src/test/kotlin/.../export/ExportFormatTest.kt` | JVM unit tests of the export envelope: round trip, refusals |
| `android/app/src/test/kotlin/.../export/ImporterTest.kt` | JVM unit tests of the import: idempotent, settings, master switch |
| `android/app/src/main/AndroidManifest.xml` | activities, the accessibility service, package visibility queries |
| `android/app/src/main/res/xml/accessibility_service_config.xml` | accessibility service config (window changes only) |
| `android/app/src/main/res/values/strings.xml` | service label and description (Russian, user-facing) |
| `android/app/src/main/res/values/styles.xml`, `colors.xml` | launch themes and the Entry screen theme |
| `l10n.yaml` | `flutter gen-l10n` settings: ARB folder, template, output |
| `android/app/build.gradle.kts` | app id, signing (`key.properties`), test dependencies |

## Flutter UI (Dart)

```
lib/
├─ main.dart                       entry point: runApp
├─ app.dart                        PurposeApp: theme, language, first screen (language picker on first launch)
├─ l10n/                           UI texts: app_en.arb (template), app_ru / app_uk / app_de .arb
│  └─ generated/                   generated by `flutter gen-l10n`, committed (do not edit):
│     ├─ app_localizations.dart    the AppLocalizations class
│     ├─ app_localizations_en.dart
│     ├─ app_localizations_ru.dart
│     ├─ app_localizations_uk.dart
│     └─ app_localizations_de.dart
├─ core/                           shared, feature-agnostic
│  ├─ native/purpose_channel.dart  MethodChannel client (call / callMap / callList)
│  ├─ native/build_info.dart       commit the APK was built from
│  ├─ l10n/l10n.dart               `context.l10n` shortcut and the AppLocalizations export
│  ├─ l10n/language.dart           supported languages, LanguageController / LanguageScope, getLanguage / setLanguage client
│  ├─ format/time_format.dart      time, date and duration formats (words in the app language)
│  └─ widgets/async_list.dart      Future-backed list with spinner, error, empty text, refresh
└─ features/
   ├─ home/                        home screen
   │  ├─ home_page.dart            status, master switch, today, buttons, setup steps, version
   │  ├─ home_api.dart             channel methods: status, master switch, system screens, openApp
   │  ├─ service_status.dart       status model
   │  └─ widgets/                  status_card.dart, today_card.dart (today's sessions), setup_steps.dart
   ├─ journal/                     journal screen
   │  ├─ journal_page.dart         tabs: sessions, events
   │  ├─ journal_api.dart          channel methods: getSessions, getEvents
   │  ├─ journal_labels.dart       outcome and event labels
   │  ├─ models/                   session.dart, journal_event.dart
   │  └─ widgets/                  session_tile.dart, event_tile.dart, reloadable_list.dart
   ├─ settings/                    settings screen and app picker
   │  ├─ settings_page.dart        spec section 5: minutes, Skip, thresholds, battery
   │  ├─ language_page.dart        language choice: first launch and from settings
   │  ├─ apps_page.dart            tracked apps among installed ones, with search
   │  ├─ settings_api.dart         channel methods: getSettings, setSettings, listLaunchableApps, openBatterySettings
   │  ├─ models/purpose_settings.dart  settings and TrackedApp models, limits, minute-list parsing
   │  └─ widgets/value_dialog.dart one-value input dialog
   ├─ export/                      export / import (rows of the settings screen)
   │  ├─ export_api.dart           channel methods: shareExport, saveExport, importFile; ImportResult
   │  └─ widgets/data_section.dart "Data": share, save, import
   └─ debug_log/                   debug log screen
      ├─ debug_log_page.dart
      └─ debug_log_api.dart
```

`test/` mirrors `lib/`:

```
test/
├─ support/fake_native.dart               answers the channel like Kotlin; sample session and settings
├─ support/test_app.dart                  MaterialApp with the localization set-up and a fixed language
├─ l10n/translations_test.dart            all ARB files have the same keys and placeholders
├─ core/format/time_format_test.dart      time, date, duration formats, plural forms
└─ features/
   ├─ home/home_page_test.dart            status, version, master switch, today, "open Instagram", bottom inset
   ├─ settings/settings_page_test.dart    editing settings, battery, app picker
   ├─ settings/language_test.dart         language asked on first launch, remembered, changed in settings
   ├─ export/data_section_test.dart       share, save, import, refused file
   ├─ journal/journal_page_test.dart      sessions and events tabs
   ├─ journal/session_test.dart           Session.fromMap
   └─ debug_log/debug_log_page_test.dart  opening the debug log
```

## Tools and CI

| Path | Purpose |
|---|---|
| `tool/kotlin_check.sh` | compiles Kotlin and runs the Kotlin unit tests without the Android SDK (AI cloud sessions) |
| `tool/structure_check.sh` | soft check: lists source files not named in this document (warning only) |
| `.github/workflows/ci.yml` | analyze, Flutter tests, structure check (warning), APK build, Kotlin unit tests, publish test APKs (stable name + a copy with the version from `pubspec.yaml`): `beta` → `dev` pre-release, other branches (not `main`) → `branch-<name>` pre-release |

## Where new things go

| Adding… | Put it in |
|---|---|
| a new feature (e.g. settings, onboarding, export) | `lib/features/<name>/` with its own `<name>_api.dart`; native side `purpose/<name>/` if needed |
| a channel method | a handler in the matching `channel/*Methods.kt` group (new group → new file + one line in `MainActivity`), the Dart call in the feature's `*_api.dart`, a row in the CLAUDE.md table |
| a session rule | `session/SessionEngine.kt` + a test in `SessionEngineTest.kt` |
| something two features need | `core/` (Kotlin or Dart) |
| a database table or column | schema/migration in `core/db/PurposeDatabase.kt`, access in the feature's `Sqlite*` class |
| a native screen | its own feature folder with `*Screen.kt` (layout) + host (Activity or overlay) + `*Result.kt` |
