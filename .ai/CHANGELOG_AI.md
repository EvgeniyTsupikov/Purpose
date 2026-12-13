# AI assistant change log

Entries are chronological, newest first. (Entries before 2026-12-04 04:56 were written in Russian and translated during the refactoring; file paths in them are the old ones.)

## 2026-12-13 15:00 CET

- **AI agent and version:** Claude Code
- **Change:** Localization part 1 (owner: ru / en / uk / de, language picked at first launch and in settings). Flutter: `flutter_localizations` + `gen-l10n` (`l10n.yaml`, `lib/l10n/app_{en,ru,uk,de}.arb`, generated code committed and excluded from the analyzer). Every string of the Flutter screens moved to ARB; time/duration formats take `AppLocalizations`; the Russian plural helper became an ICU plural. `LanguageController` + `LanguageScope`, `LanguagePage` (first launch and from settings). Kotlin owns the choice: `AppLanguage` (validation), `SettingsStore.language`, channel `getLanguage` / `setLanguage` (CLAUDE.md table). Until chosen the UI follows the system language. Version 0.7.0. Part 2 (native Entry / Check screens, Kotlin-written details, service description) is next — they use the stored language.
- **Files:** `l10n.yaml`, `lib/l10n/**`, `lib/core/l10n/**`, `lib/app.dart`, `lib/features/**` (all screens), `lib/core/format/time_format.dart`, `analysis_options.yaml`, `pubspec.yaml`, Kotlin `core/settings/AppLanguage.kt`, `SettingsStore.kt`, `channel/SettingsMethods.kt`, tests (`test/l10n`, `test/support/test_app.dart`, `language_test.dart`, `AppLanguageTest.kt`), `CLAUDE.md`, `STRUCTURE.md`, `.ai/*`, `CHANGELOG.md`
- **Problems, attempts and solutions:**
  - *Problems:* the generated `AppLocalizations.localizationsDelegates` uses the old `flutter_localizations` Material classes, while the app uses `material_ui` — so the delegates are listed by hand (`GlobalMaterialLocalizations.delegates` from `material_ui`). `tester.pageBack()` looks for the English tooltip «Back», so the settings test taps `BackButton`. `scrollUntilVisible` left the battery row below the screen after the new language row was added — `ensureVisible` added.
  - *What worked:* analyze clean; Flutter 40/40; Kotlin 63/63. Not checked on the phone. The translations (uk, de) are mine — worth a native speaker's look.

## 2026-12-13 05:10 CET

- **AI agent and version:** Claude Code
- **Change:** Owner asked for the version in the downloaded APK name (his phone saved `purpose-dev (4).apk` — the "(4)" is the phone's duplicate-name suffix). A permanent link cannot carry a changing version, so the publish step now uploads two copies: `purpose-dev.apk` (stable link) and `purpose-dev-<version>.apk` (version from `pubspec.yaml` without `+build`); branches likewise. Release title and notes show the version and build number. CI-only change — app version unchanged.
- **Files:** `.github/workflows/ci.yml`, `README.md`, `CONTRIBUTING.md`, `STRUCTURE.md`, `.ai/CONTEXT.md`, `CHANGELOG.md`, `.ai/CHANGELOG_AI.md`
- **Problems, attempts and solutions:**
  - *What worked:* YAML parses; version extraction checked locally on `pubspec.yaml`; analyze, Flutter 28/28, Kotlin 61/61, structure check OK. Real check — the CI run of this branch.

## 2026-12-13 04:05 CET

- **AI agent and version:** Claude Code
- **Change:** Owner's screenshot (build 37): the last lines of the home screen were under the navigation bar and could not be scrolled up. Cause: `ListView` with an explicit `padding` does not add the safe-area inset (edge-to-edge since Android 15). Home and debug log lists now add `MediaQuery.paddingOf(context).bottom`. Test with a fake 150 px bottom inset: fails without the fix (584 > 550), passes with it. The owner also missed «Сегодня» / «Настройки» — build 37 is 0.4.0 (part A); they are in 0.6.0 (`dev`). Version 0.6.1.
- **Files:** `lib/features/home/home_page.dart`, `lib/features/debug_log/debug_log_page.dart`, `test/features/home/home_page_test.dart`, `pubspec.yaml`, `CHANGELOG.md`, `STRUCTURE.md`, `.ai/CHANGELOG_AI.md`
- **Problems, attempts and solutions:**
  - *Problems:* `FakeViewPadding` is in physical pixels — the first version of the test compared with logical ones.
  - *What worked:* analyze clean; Flutter 28/28; Kotlin unchanged. Not checked on the phone.

---

## 2026-12-13 03:20 CET

- **AI agent and version:** Claude Code
- **Change:** Port of the friend's patch, part C (stage 4). Checked Captain's Journal first (spec, section 7): its export is a ZIP with Markdown days + `captains-journal-shared-preferences` v1 (a preferences dump), not a shared envelope — so the spec's `life-control-export` v1 is used; written down in `docs/export-format.md`. Kotlin: `export/` (`ExportFormat` build/parse with user-facing refusals, `ImportedSession`, `Importer` — `INSERT OR IGNORE`, settings except the master switch, `data_imported` event), `SessionStore.insertImported`, `Outcome.fromCode`, channel group `ExportMethods` (`shareExport`, `saveExport`, `importFile`; MainActivity forwards `onActivityResult`). Flutter: `features/export/` (API, «Данные» section in settings), journal label. Differences from the friend's version: test sessions (0 minutes) are accepted, bigger file limit (5 MB) with bounded reading, Share refuses over ~400 KB (Binder limit) instead of crashing, the master switch is kept on import. New test dependency `org.json:json:20240303` (public domain since 20231013 — GPL-compatible): android.jar has only stubs; `tool/kotlin_check.sh` downloads the same jar. Version 0.6.0.
- **Files:** `android/.../export/{ExportFormat,ImportedSession,Importer}.kt` (new), `android/.../channel/ExportMethods.kt` (new), `android/.../MainActivity.kt`, `android/.../channel/AppMethods.kt`, `android/.../session/{SessionStore,SqliteSessionStore,Outcome}.kt`, `android/.../journal/EventType.kt`, `android/app/build.gradle.kts`, `android/app/src/test/.../export/{ExportFormatTest,ImporterTest}.kt` (new), `android/app/src/test/.../session/Fakes.kt`, `lib/features/export/` (new), `lib/features/settings/settings_page.dart`, `lib/features/journal/journal_labels.dart`, `test/features/export/data_section_test.dart` (new), `test/support/fake_native.dart`, `tool/kotlin_check.sh`, `docs/export-format.md` (new), `pubspec.yaml`, `CHANGELOG.md`, `CLAUDE.md`, `STRUCTURE.md`, `.ai/ARCHITECTURE.md`, `.ai/ROADMAP.md`, `.ai/CHANGELOG_AI.md`
- **Problems, attempts and solutions:**
  - *Problems:* the first test run failed with `ClassNotFoundException: org.json.JSONObject` — the test runtime had no org.json; fixed with the test dependency. Maven Central answered 429 once; the script's fallback mirror worked.
  - *What worked:* analyze clean; Flutter 27/27 (+4); Kotlin 61/61 (+10); structure check OK. Not checked on the phone (file pickers need a device).

---

## 2026-12-13 02:20 CET

- **AI agent and version:** Claude Code
- **Change:** Port of the friend's patch, part B (stage 3). Kotlin: `PurposeSettings.isValid` + limits; `core/settings/SettingsCodec.kt` (map ↔ settings, also for export in part C); `SettingsStore` stores all section-5 settings (falls back to defaults if broken); `core/apps/InstalledApps.kt` (labels, launchable apps; the service uses it for names); channel `getSettings`, `setSettings` (ignores `enabled`), `listLaunchableApps` (SettingsMethods), `openBatterySettings` (AppMethods), `getSessions` with `since`. Flutter: new feature `settings/` (settings page, app picker with search, value dialog, models, API); home — «Сегодня» card (summary + latest 3), «Настройки» button, setup step 3 «Батарея». Differences from the friend's version: at most 4 buttons per minute list (one row on the Entry/Check screens), the master switch is not part of `setSettings`, the controller of the value dialog is owned by the dialog. Version 0.5.0.
- **Files:** `android/.../core/settings/{PurposeSettings,SettingsCodec,SettingsStore}.kt`, `android/.../core/apps/InstalledApps.kt` (new), `android/.../channel/{SettingsMethods,AppMethods,JournalMethods}.kt`, `android/.../session/{SessionStore,SqliteSessionStore}.kt`, `android/.../service/PurposeAccessibilityService.kt`, `android/app/src/test/.../core/settings/SettingsCodecTest.kt` (new), `android/app/src/test/.../session/Fakes.kt`, `lib/features/settings/` (new), `lib/features/home/{home_page,widgets/today_card,widgets/setup_steps}.dart`, `lib/features/journal/journal_api.dart`, `test/features/settings/settings_page_test.dart` (new), `test/features/home/home_page_test.dart`, `test/features/debug_log/debug_log_page_test.dart`, `test/support/fake_native.dart`, `pubspec.yaml`, `CHANGELOG.md`, `CLAUDE.md`, `STRUCTURE.md`, `.ai/ARCHITECTURE.md`, `.ai/ROADMAP.md`, `.ai/CHANGELOG_AI.md`
- **Problems, attempts and solutions:**
  - *Problems:* the home screen grew, so the debug log button left the 800×600 test viewport — the test now scrolls to it (`ensureVisible`).
  - *What worked:* analyze clean; Flutter 23/23 (+10); Kotlin 51/51 (+7 codec tests); structure check OK. Not checked on the phone.

---

## 2026-12-13 01:30 CET

- **AI agent and version:** Claude Code
- **Change:** Port of the friend's patch, part A (owner chose order A → B → C; the patch was made by Grok 4.7 on the old tree 697363d and cannot be merged as is). Stage 2 closed: (1) restore after a service restart — `SessionStore.closeOrphans` replaced by `openSessions()` → `SessionEngine.restore()`; gap in wall time from the last save, ≤ N → paused session continues, > N / clock back / test session → `left` at the last save; the `service_on` event says how many continued/closed. Simplified against the friend's version: no boot counter or saved `elapsedRealtime` and no schema change — wall time works across reboots. (2) YouTube in `PurposeSettings.DEFAULT`. Home/journal hints mention YouTube. Version 0.4.0.
- **Files:** `android/.../session/OpenSession.kt` (new), `SessionStore.kt`, `SqliteSessionStore.kt`, `Session.kt`, `SessionRecorder.kt`, `SessionEngine.kt`, `android/.../service/PurposeAccessibilityService.kt`, `android/.../core/settings/PurposeSettings.kt`, `android/app/src/test/.../session/{Fakes,SessionEngineTest}.kt`, `lib/features/home/widgets/status_card.dart`, `lib/features/journal/journal_page.dart`, `pubspec.yaml`, `CHANGELOG.md`, `STRUCTURE.md`, `.ai/ARCHITECTURE.md`, `.ai/ROADMAP.md`, `.ai/CHANGELOG_AI.md`
- **Problems, attempts and solutions:**
  - *Problems:* progress is saved only on pause, so active time since the last pause is lost if the process dies while the tracked app is on screen; accepted (documented in ARCHITECTURE).
  - *What worked:* Kotlin 44/44 (+6 restore tests); analyze, Flutter tests, structure check — see the PR. Not checked on the phone.

---

## 2026-12-13 00:55 CET

- **AI agent and version:** Claude Code
- **Change:** Owner's request (screenshot with a 0/1 switch next to the title): master on/off switch. `core/settings/SettingsStore.kt` (SharedPreferences, key `enabled`), the service reads `settings = SettingsStore::current` on every event. New channel group `SettingsMethods` with `setPurposeEnabled`; `getStatus` returns `purposeEnabled`. `SessionEngine.onDisabled()` = `suspendAll()` (shared with `onScreenOff`): sessions pause, Entry/Check close. Journal event types `purpose_on` / `purpose_off`. Flutter: `Switch` in the app bar, status card state «Purpose выключен» (orange), «Открыть Instagram» hidden while off. Version 0.3.0. Decided myself: the accessibility service itself cannot be switched by the app (Android forbids it without `WRITE_SECURE_SETTINGS`), so the switch is Purpose's own setting.
- **Files:** `android/.../core/settings/SettingsStore.kt` (new), `android/.../channel/SettingsMethods.kt` (new), `android/.../channel/AppMethods.kt`, `android/.../MainActivity.kt`, `android/.../service/PurposeAccessibilityService.kt`, `android/.../session/SessionEngine.kt`, `android/.../journal/EventType.kt`, `android/app/src/test/.../session/SessionEngineTest.kt`, `lib/features/home/` (home_page, home_api, service_status, widgets/status_card), `lib/features/journal/journal_labels.dart`, `test/features/home/home_page_test.dart`, `test/support/fake_native.dart`, `pubspec.yaml`, `CHANGELOG.md`, `CLAUDE.md`, `STRUCTURE.md`, `.ai/ARCHITECTURE.md`, `.ai/ROADMAP.md`, `.ai/CHANGELOG_AI.md`
- **Problems, attempts and solutions:**
  - *What worked:* analyze clean; Flutter 13/13 (+2); Kotlin 38/38 (+6 switch tests); structure check OK. Not checked on the phone.

---

## 2026-12-13 00:35 CET

- **AI agent and version:** Claude Code
- **Change:** Owner's decision: UI languages ru / en / uk / de, chosen at first launch and in settings. Recorded in `.ai/CONTEXT.md`, `CONTRIBUTING.md`, `.ai/ROADMAP.md` (stage 3). No code yet.
- **Files:** `.ai/CONTEXT.md`, `CONTRIBUTING.md`, `.ai/ROADMAP.md`, `.ai/CHANGELOG_AI.md`

---

## 2026-12-13 00:21 CET

- **AI agent and version:** Claude Code
- **Change:** Repository cleanup approved by the owner. Permanent rules from the owner's AI template written into `.ai/CONTEXT.md` (sections "Working with the owner", "Git workflow"; versioning, tests, formatting, license compatibility, privacy); chat Russian, git English. GPL-3.0 `LICENSE` (FSF text), `CONTRIBUTING.md` (branches `main`/`beta`/own, PRs into `beta`, checks, versions). Version 0.1.0 → 0.2.0, `CHANGELOG.md` section `[0.2.0]`. CI: `dev` pre-release now follows `beta`; any other branch except `main` gets its own `branch-<name>` pre-release with `purpose-<name>.apk`; the link is printed as a notice; `main` publishes nothing yet.
- **Files:** `LICENSE` (new), `CONTRIBUTING.md` (new), `.ai/CONTEXT.md`, `.github/workflows/ci.yml`, `pubspec.yaml`, `CHANGELOG.md`, `README.md`, `CLAUDE.md`, `STRUCTURE.md`, `.ai/CHANGELOG_AI.md`
- **Problems, attempts and solutions:**
  - *Problems:* the session cannot call GitHub's `licenses` API (repository-scoped access), so the license text was taken from the system copy `/usr/share/common-licenses/GPL-3` (identical FSF text).
  - *What worked:* analyze, Flutter tests, `tool/kotlin_check.sh`, `tool/structure_check.sh` — see the PR.

---

## 2026-12-05 08:56 CET

- **AI agent and version:** Claude Code
- **Change:** Screen off = leaving the app (stage 2, owner approved). New `detection/ScreenStateReceiver.kt` (runtime receiver for `SCREEN_OFF`, `SCREEN_ON` without a locked keyguard, `USER_PRESENT`), registered by the service. `SessionEngine.onScreenOff()` pauses all sessions, closes the Entry and Check screens and forgets `foreground`; `onUnlocked()` returns to the app that was on screen (`lastApp`, which survives the Entry screen's Left) unless a window event already arrived. `onWindowChanged` split: filtering + `onAppOnScreen`. 7 new engine tests (32 total).
- **Files:** `android/.../session/SessionEngine.kt`, `android/.../detection/ScreenStateReceiver.kt` (new), `android/.../service/PurposeAccessibilityService.kt`, `android/app/src/test/.../session/SessionEngineTest.kt`, `STRUCTURE.md`, `CHANGELOG.md`, `.ai/ARCHITECTURE.md`, `.ai/ROADMAP.md`, `.ai/CHANGELOG_AI.md`
- **Problems, attempts and solutions:**
  - *Problems:* the service has `canRetrieveWindowContent = false`, so it cannot ask what is on screen after unlocking; the remembered app is used instead, and a later real window event corrects it.
  - *What worked:* `tool/kotlin_check.sh` — 32/32. Not checked on the phone.

---

## 2026-12-05 08:30 CET

- **AI agent and version:** Claude Code
- **Change:** Owner's request (screenshot, build 22: service off): a button leading straight to the right settings item. `openAccessibilitySettings` now tries the Purpose service's details screen (action `android.settings.ACCESSIBILITY_DETAILS_SETTINGS` + `EXTRA_COMPONENT_NAME`, Android 11+; the constant is hidden in the public SDK, so it is a string literal); on `ActivityNotFoundException` / `SecurityException` or older Android — the accessibility list with `:settings:fragment_args_key` highlighting Purpose. Home: «Включить Purpose» (filled) when off, «Настройки службы» (tonal) when on; the status card has a third state «Служба не запущена» (enabled but `serviceRunning = false`); setup step 1 updated.
- **Files:** `android/.../channel/AppMethods.kt`, `lib/features/home/` (home_page, home_api, service_status, widgets/status_card, widgets/setup_steps), `test/features/home/home_page_test.dart`, `test/support/fake_native.dart`, `CLAUDE.md`, `CHANGELOG.md`, `.ai/CONTEXT.md`, `.ai/CHANGELOG_AI.md`
- **Problems, attempts and solutions:**
  - *Problems:* build 23 failed in CI: `Settings.ACTION_ACCESSIBILITY_DETAILS_SETTINGS` is `@hide`, but `tool/kotlin_check.sh` compiles against `android-all` with hidden APIs and did not catch it. Caveat added to `.ai/CONTEXT.md`. Also unknown why the service was off after installing build 22 (owner or system); if it turns off by itself again — ask for the debug log.
  - *What worked:* `flutter analyze` — no issues, `flutter test` — 11/11, `tool/kotlin_check.sh` — OK, `tool/structure_check.sh` — OK. Not checked on the phone (whether Samsung opens the details screen or falls back to the list).

---

## 2026-12-04 05:13 CET

- **AI agent and version:** Claude Code
- **Change:** Soft structure check (owner's choice): `tool/structure_check.sh` lists source files (`lib/`, `test/`, `android/app/src/**/*.kt`, `tool/`, `.github/workflows/`) whose names are missing from `STRUCTURE.md`; CI runs it after the Flutter tests and turns each into a `::warning::`, never failing the build. `STRUCTURE.md` now names every file (time interfaces, Kotlin and Dart tests).
- **Files:** `tool/structure_check.sh` (new), `.github/workflows/ci.yml`, `STRUCTURE.md`, `CLAUDE.md`, `.ai/CONTEXT.md`, `.ai/CHANGELOG_AI.md`
- **Problems, attempts and solutions:**
  - *What worked:* the check found 11 files named only by folder or class; after the update — `STRUCTURE.md: OK`.

---

## 2026-12-04 04:56 CET

- **AI agent and version:** Claude Code
- **Change:** Refactoring at the owner's request; behaviour unchanged.
  - Feature-first structure with a shared `core/`, the same on the Kotlin and Dart sides. New `STRUCTURE.md` (map of all folders/files, where new code goes); `CLAUDE.md` and `.ai/CONTEXT.md` tell AI assistants to read and maintain it.
  - Kotlin: `engine/`, `overlay/`, `data/`, `debug/` replaced by `channel/` (method groups), `detection/`, `session/`, `journal/`, `entry/`, `check/`, `core/{db,debug,settings,time,ui}`. `PurposeStore` split into `PurposeDatabase` (schema) + `SqliteSessionStore` + `SqliteEventLog` behind interfaces; `SessionRecorder` takes storage out of the engine; `SessionEngine` depends only on interfaces (`SessionHost` now also shows/hides the Check screen, `WindowFilter`, `Clock`, `OneShotTimer`) and has no Android imports. `OverlayUi` split into `Palette`, `Widgets`, `ScreenRoot` (was `OverlayRoot`), `OverlayWindow`; `CheckOverlay` split into `CheckScreen` (layout) + `CheckOverlay` (window). `MainActivity` only registers channel groups.
  - Kotlin unit tests (JUnit 4, `android/app/src/test`): 25 tests of `SessionEngine` and `Session` with fakes. `tool/kotlin_check.sh` now also runs them; CI runs `:app:testDebugUnitTest` after the APK build (AGP 9 creates unit-test tasks for the debug build type only). Dependency: `testImplementation("junit:junit:4.13.2")` — standard JVM test runner, test-only.
  - Dart: `lib/{models,native,pages}` replaced by `lib/app.dart`, `lib/core/{native,format,widgets}`, `lib/features/{home,journal,debug_log}` with a per-feature `*_api.dart` over a feature-agnostic `PurposeChannel`; `test/` mirrors `lib/` with `test/support/fake_native.dart`.
  - Language: code, comments, debug log messages, docs, CI are English (owner's decision); user-facing texts stay Russian; `PURPOSE_SPEC.md` stays as the owner wrote it. Glossary in code: Entry screen («Вход»), Check screen («Проверка»).
- **Files:** everything under `android/app/src/main/kotlin/`, `android/app/src/test/` (new), `android/app/build.gradle.kts`, `AndroidManifest.xml`, `res/`, `lib/`, `test/`, `tool/kotlin_check.sh`, `.github/workflows/ci.yml`, `STRUCTURE.md` (new), `CLAUDE.md`, `README.md`, `CHANGELOG.md`, `.ai/*`.
- **Problems, attempts and solutions:**
  - *Problems:* Maven Central answered 429 through the proxy when downloading hamcrest; `kotlin_check.sh` falls back to `repo.maven.apache.org`.
  - *What worked:* `flutter analyze` — no issues, `flutter test` — 9/9, `tool/kotlin_check.sh` — compiles, 25/25 Kotlin tests. Gradle test task is checked by CI. Not checked on the phone.

---

## 2026-12-04 04:25 CET

- **AI agent and version:** Claude Code
- **Change:** From the owner's debug log (build 18): ~0.5 s after `EntryActivity` opens, the service receives `com.sec.android.app.launcher / android.widget.FrameLayout`; the engine took it for going home, closed the Entry screen, Instagram was on screen again and the Entry screen reopened (a loop). Now, while the Entry screen is open, such home-screen windows (not Activities) are ignored (`ForegroundFilter.isLauncherPanel`), and real leaving is reported by the screen itself: `EntryActivity.onStop` without an answer → `EntryScreen.Result.Left`; the engine resets `foreground` so the Entry screen shows again on return.
- **Files:** `android/.../entry/EntryActivity.kt`, `android/.../entry/EntryScreen.kt`, `android/.../engine/ForegroundFilter.kt`, `android/.../engine/SessionEngine.kt`, `.ai/ARCHITECTURE.md`, `CHANGELOG.md`, `.ai/CHANGELOG_AI.md`
- **Problems, attempts and solutions:**
  - *Problems:* the keyboard on the Entry screen already appeared (log: `keyboard=true`), but the screen was recreated right away.
  - *What worked:* `tool/kotlin_check.sh` — OK. Confirmed by the owner on the phone (build 19).

---

## 2026-12-04 04:10 CET

- **AI agent and version:** Claude Code
- **Change:** The Entry screen moved from an overlay to a native Activity (`entry/EntryActivity.kt`, layout `entry/EntryScreen.kt` from the former `overlay/WhyOverlay.kt`) — the owner's decision, since the keyboard did not hold in `TYPE_ACCESSIBILITY_OVERLAY`. `SessionEngine` opens it via `Host.showEntry`, the answer comes to `onEntryResult`; `ForegroundFilter` treats it as transient. `OverlayRoot` also catches Back via `OnBackInvokedCallback` (Android 13+/16). Version on the home screen: `getStatus` returns `versionName`/`versionCode`, CI builds with `--build-number=run_number` and `--dart-define=PURPOSE_COMMIT`.
- **Files:**
  - `android/.../entry/EntryActivity.kt`, `android/.../entry/EntryScreen.kt` (new), `android/.../overlay/WhyOverlay.kt` (removed), `android/.../overlay/OverlayUi.kt`, `android/.../engine/SessionEngine.kt`, `android/.../engine/ForegroundFilter.kt`, `android/.../service/PurposeAccessibilityService.kt`, `android/.../MainActivity.kt`
  - `android/app/src/main/AndroidManifest.xml`, `res/values/styles.xml`, `res/values/colors.xml` (new)
  - `lib/native/purpose_channel.dart`, `lib/pages/home_page.dart`, `test/widget_test.dart`, `.github/workflows/ci.yml`
  - `CLAUDE.md`, `CHANGELOG.md`, `.ai/CONTEXT.md`, `.ai/ARCHITECTURE.md`, `.ai/CHANGELOG_AI.md`
- **Problems, attempts and solutions:**
  - *Problems:* text input on the Entry screen still did not work after the pass-through window filter.
  - *What worked:* `flutter analyze` — no issues, `flutter test` — 7/7, `tool/kotlin_check.sh` — OK.

---

## 2026-12-04 00:55 CET

- **AI agent and version:** Claude Code
- **Change:** `ForegroundFilter`: only an Activity (`getActivityInfo` by the event's package/class, cached; for hidden packages — by the `Activity` suffix) or a home-screen window (`CATEGORY_HOME`, `<queries>` added) counts as an app change. Dropped events go to the debug log. `OverlayUi.fullScreenParams(context)`: the window's size and position are explicitly the screen minus system bars and cutout (`currentWindowMetrics`, `getInsetsIgnoringVisibility`), `FLAG_LAYOUT_IN_SCREEN`, `fitInsetsTypes = 0`.
- **Files:**
  - `android/.../engine/ForegroundFilter.kt`, `android/.../overlay/OverlayUi.kt`, `android/.../overlay/WhyOverlay.kt`, `android/.../overlay/CheckOverlay.kt`, `android/app/src/main/AndroidManifest.xml`
  - `CHANGELOG.md`, `.ai/ARCHITECTURE.md`, `.ai/CHANGELOG_AI.md`
- **Problems, attempts and solutions:**
  - *Problems:* in a screen recording from the S23 Ultra the Entry screen briefly disappeared (the feed was visible) and came back; the keyboard appeared and disappeared; the bottom navigation bar was covered (the previous attempt with `fitInsetsTypes` and `windowInsetsController.show` did not help).
  - *What I tried:* hypothesis — `TYPE_WINDOW_STATE_CHANGED` events from pop-ups of other packages (the screen recorder panel) counted as leaving Instagram, and the window was recreated — hence both the flicker and the lost keyboard.
  - *What worked:* `tool/kotlin_check.sh` — OK. The debug log shows dropped events (`[filter]`) and the window size.

---

## 2026-12-04 00:38 CET

- **AI agent and version:** Claude Code
- **Change:** Screen glossary introduced: «Вход» («Зачем?») and «Проверка» («Still on task?») — in `CLAUDE.md` and `.ai/CONTEXT.md`. Stage 2 foundation: `SessionEngine` schedules the Check screen by active time (`Handler` + `elapsedRealtime`), a pause removes the timer, returning after the limit shows the Check screen at once. New `overlay/CheckOverlay.kt`: Done (`done`, HOME), Distracted (`distracted`, HOME), Need more → +1 / +5 min (written to `extensions`), Back — ignoring: repeat after M, after K in a row — `kicked`, HOME. Test button on the Entry screen: a session with `planned_minutes = 0`, the Check screen and its repeat after ignoring — after 5 s. New feed events: `session_test`, `check_shown`, `extended`, `check_ignored`; methods `PurposeStore.addExtension`, `setIgnoredCount`.
- **Files:**
  - `android/.../engine/SessionEngine.kt`, `android/.../overlay/CheckOverlay.kt` (new), `android/.../overlay/WhyOverlay.kt`, `android/.../overlay/OverlayUi.kt`, `android/.../data/PurposeStore.kt`, `android/.../service/PurposeAccessibilityService.kt`
  - `lib/pages/journal_page.dart`, `lib/pages/home_page.dart`, `lib/native/purpose_channel.dart`
  - `CLAUDE.md`, `CHANGELOG.md`, `.ai/CONTEXT.md`, `.ai/ROADMAP.md`, `.ai/CHANGELOG_AI.md`
- **Problems, attempts and solutions:**
  - *Problems:* the owner asked for a Test button, which needs the next screen — the Check screen from stage 2; the stage 2 foundation was built.
  - *What worked:* `flutter analyze` — no issues, `flutter test` — 7/7, `tool/kotlin_check.sh` — OK. Not done from stage 2: screen off = leaving, restoring the session after a service restart, YouTube.

---

## 2026-12-04 00:29 CET

- **AI agent and version:** Claude Code
- **Change:** Added the `PurposeStore` storage (SQLite `purpose.db`, no Room): table `sessions` (spec fields, section 6) and `events` (event feed, last 5000). `SessionEngine` counts active time (`elapsedRealtime`, without pauses), records session start/skip, leaving/returning, closing as `left` by rule N, manual reset; the service closes orphaned sessions on connect. Channel methods `getSessions`, `getEvents`. Flutter: Journal screen with Sessions / Events tabs (the owner asked for both journals).
- **Files:**
  - `android/.../data/PurposeStore.kt` (new), `android/.../engine/SessionEngine.kt`, `android/.../service/PurposeAccessibilityService.kt`, `android/.../MainActivity.kt`
  - `lib/models/journal.dart` (new), `lib/pages/journal_page.dart` (new), `lib/native/purpose_channel.dart`, `lib/pages/home_page.dart`
  - `test/widget_test.dart`, `test/journal_format_test.dart` (new)
  - `CLAUDE.md`, `CHANGELOG.md`, `.ai/CONTEXT.md`, `.ai/ARCHITECTURE.md`, `.ai/ROADMAP.md`, `.ai/CHANGELOG_AI.md`
- **Problems, attempts and solutions:**
  - *Problems:* the outcomes `done` / `distracted` / `kicked` appear only with the «Still on task?» window (stage 2); until then sessions close as `left`.
  - *What worked:* `flutter analyze` — no issues, `flutter test` — 7/7, `tool/kotlin_check.sh` — OK.

---

## 2026-12-04 00:18 CET

- **AI agent and version:** Claude Code
- **Change:** When shown, the overlay explicitly asks the system to show the system bars (`windowInsetsController.show(systemBars)`, `BEHAVIOR_DEFAULT`). The debug log records the visibility of the status bar, navigation bar, keyboard and the window size.
- **Files:** `android/app/src/main/kotlin/io/github/evgeniytsupikov/purpose/overlay/OverlayUi.kt`, `.ai/CHANGELOG_AI.md`
- **Problems, attempts and solutions:**
  - *Problems:* on the S23 Ultra the bottom navigation bar disappears when «Зачем?» shows (after the `fitInsetsTypes` change).
  - *What I tried:* hypothesis — the focused window becomes the controlling one for the system bars, and Samsung hides them.
  - *What worked:* `tool/kotlin_check.sh` — OK.

---

## 2026-12-03 23:47 CET

- **AI agent and version:** Claude Code
- **Change:** Overlays no longer cover the system bars: no `FLAG_LAYOUT_IN_SCREEN`, `fitInsetsTypes = systemBars | displayCutout` (Android 11+), `FLAG_NOT_TOUCH_MODAL` — touches outside the window go to the shade and navigation buttons. Back still leads to the home screen; Home / Recents leave Instagram and hide the window.
- **Files:** `android/app/src/main/kotlin/io/github/evgeniytsupikov/purpose/overlay/OverlayUi.kt`, `CHANGELOG.md`, `.ai/ARCHITECTURE.md`, `.ai/CHANGELOG_AI.md`
- **Problems, attempts and solutions:**
  - *Problems:* on the S23 Ultra the «Зачем?» window covered the status bar and navigation buttons — the shade and Home could not be tapped.
  - *What worked:* `tool/kotlin_check.sh` — OK.

---

## 2026-12-03 23:30 CET

- **AI agent and version:** Claude Code
- **Change:** «Открыть Instagram» button on the home screen (visible when the service is on): resets the Instagram session and launches it — the «Зачем?» window is guaranteed to appear. New channel method `openApp`. Fixed: switching to Purpose's own screen (an Activity) is no longer a pass-through window — it is leaving the target app (pause); only Purpose's overlays stay pass-through (`ForegroundFilter.isTransient` now takes `className` into account).
- **Files:**
  - `android/.../MainActivity.kt`, `android/.../engine/ForegroundFilter.kt`, `android/.../engine/SessionEngine.kt`, `android/.../service/PurposeAccessibilityService.kt`
  - `lib/native/purpose_channel.dart`, `lib/pages/home_page.dart`, `test/widget_test.dart`
  - `CLAUDE.md`, `CHANGELOG.md`, `.ai/ARCHITECTURE.md`, `.ai/CHANGELOG_AI.md`
- **Problems, attempts and solutions:**
  - *Problems:* the whole Purpose package was pass-through, so "Instagram → Purpose → Instagram" did not pause the session or show the window.
  - *What worked:* `flutter analyze` — no issues, `flutter test` — 4/4, `tool/kotlin_check.sh` — OK.

---

## 2026-12-03 22:52 CET

- **AI agent and version:** Claude Code
- **Change:** Buttons of the «Зачем?» window got tap feedback: ripple (`RippleDrawable`), a short haptic, a debug log entry (`OverlayUi.onTap`). A disabled Start no longer stays silent — a tap shows a hint ("Напиши задачу" / "Выбери время"). Skip also has a ripple.
- **Files:** `android/app/src/main/kotlin/io/github/evgeniytsupikov/purpose/overlay/OverlayUi.kt`, `.../overlay/WhyOverlay.kt`, `CHANGELOG.md`, `.ai/ARCHITECTURE.md`, `.ai/CHANGELOG_AI.md`
- **Problems, attempts and solutions:**
  - *Problems:* the owner asked to check the buttons: pills had a static background without a pressed state; a tap on a disabled Start was ignored without explanation.
  - *What worked:* `tool/kotlin_check.sh` — OK. Signing secrets are set: `purpose-dev.apk` is signed with the same key as CJ 1.1.0 (certificate SHA-256 `62357de6…c0e5bb2`).

---

## 2026-12-03 16:06 CET

- **AI agent and version:** Claude Code
- **Change:** After the build, CI recreates the `dev` pre-release (tag `dev` on the current commit) with `purpose-dev.apk` — the APK downloads directly from a permanent link, without a zip artifact. Only for pushes to `main` and `claude/**`; added `permissions: contents: write` and `concurrency`.
- **Files:** `.github/workflows/ci.yml`, `README.md`, `CHANGELOG.md`, `.ai/CONTEXT.md`, `.ai/CHANGELOG_AI.md`
- **Problems, attempts and solutions:**
  - *Problems:* Actions artifacts download only as zip and only when signed in to GitHub — inconvenient on a phone.

---

## 2026-12-03 15:41 CET

- **AI agent and version:** Claude Code
- **Change:** The debug log opens with a visible «Журнал отладки» button on the home screen instead of an icon in the app bar (owner's request).
- **Files:** `lib/pages/home_page.dart`, `test/widget_test.dart`, `.ai/CONTEXT.md`, `CHANGELOG.md`, `.ai/CHANGELOG_AI.md`
- **Problems, attempts and solutions:**
  - *What worked:* `flutter analyze` — no issues, `flutter test` — 3/3.

---

## 2026-12-03 15:35 CET

- **AI agent and version:** Claude Code
- **Change:** «Зачем?» window: opaque background; the keyboard no longer opens automatically (`SOFT_INPUT_STATE_HIDDEN` instead of `STATE_VISIBLE`) but is requested with `showSoftInput` when the field gets focus; the overlay's root container is no longer focusable. Added an in-memory debug log (`debug/DebugLog.kt`, channel methods `getDebugLog`/`clearDebugLog`, a Flutter debug screen with copying).
- **Files:**
  - `android/app/src/main/kotlin/io/github/evgeniytsupikov/purpose/{MainActivity.kt, debug/DebugLog.kt, engine/SessionEngine.kt, overlay/OverlayUi.kt, overlay/WhyOverlay.kt, service/PurposeAccessibilityService.kt}`
  - `lib/native/purpose_channel.dart`, `lib/pages/home_page.dart`, `lib/pages/debug_log_page.dart`, `test/widget_test.dart`
  - `CLAUDE.md`, `CHANGELOG.md`, `.ai/CONTEXT.md`, `.ai/ARCHITECTURE.md`, `.ai/CHANGELOG_AI.md`
- **Problems, attempts and solutions:**
  - *Problems:* on the S23 Ultra the keyboard in the «Зачем?» window appeared and disappeared at once; the Instagram feed showed through the window.
  - *What I tried:* hypotheses — auto-show (`STATE_VISIBLE`) conflicting with tapping the field, and the root container stealing focus (`isFocusableInTouchMode`). Both fixed.
  - *What worked:* not checked on the phone. Fallback: a separate native Activity for typing the task (done on 2026-12-04).

---

## 2026-12-03 15:22 CET

- **AI agent and version:** Claude Code
- **Change:** Documented Play Protect blocking the APK install (accessibility apps from unknown sources) and the workaround.
- **Files:** `.ai/ARCHITECTURE.md`, `README.md`, `.ai/CHANGELOG_AI.md`
- **Problems, attempts and solutions:**
  - *Problems:* installing the CI APK on the S23 Ultra — "App blocked to protect your device".
  - *What worked:* temporarily turning off Play Protect scanning, or installing via adb.

---

## 2026-12-03 14:49 CET

- **AI agent and version:** Claude Code
- **Change:** Created the Purpose project (MVP stage 1): Flutter 3.50.1 + Kotlin, `applicationId = io.github.evgeniytsupikov.purpose`. The native accessibility service detects Instagram and shows the native «Зачем?» overlay (task, 5/15/30 min, Start, Skip, Back → home screen); settings are hardcoded. Pause N = 5 min so the window does not appear on every return. Flutter service status screen. Release signing through `android/key.properties` (as in CJ). CI builds the APK and uploads it as an artifact. Added `PURPOSE_SPEC.md` (spec), `CLAUDE.md`, `.ai/` (modelled on CJ + `ARCHITECTURE.md`, `ROADMAP.md`), `tool/kotlin_check.sh`.
- **Files:**
  - `pubspec.yaml`, `pubspec.lock`, `analysis_options.yaml`, `.gitignore`, `.metadata`
  - `lib/main.dart`, `lib/native/purpose_channel.dart`, `lib/pages/home_page.dart`, `test/widget_test.dart`
  - `android/` (Flutter template), `android/app/build.gradle.kts`, `android/app/src/main/AndroidManifest.xml`
  - `android/app/src/main/res/xml/accessibility_service_config.xml`, `android/app/src/main/res/values/strings.xml`
  - `android/app/src/main/kotlin/io/github/evgeniytsupikov/purpose/**`
  - `.github/workflows/ci.yml`, `tool/kotlin_check.sh`
  - `PURPOSE_SPEC.md`, `CLAUDE.md`, `README.md`, `CHANGELOG.md`, `.ai/*`
- **Problems, attempts and solutions:**
  - *Problems:* the cloud environment has no Android SDK (dl.google.com and maven.google.com jars are blocked by the proxy) — `flutter build apk` is impossible locally. CJ has no export yet, nothing to compare the format with.
  - *What I tried:* Flutter 3.50.1 from git (as in CJ) — `flutter create`, `analyze`, `test` work. Kotlin was compiled with kotlinc 2.2.20 against Robolectric `android-all` (Maven Central) and `flutter_embedding` (storage.googleapis.com); androidx `LifecycleOwner` is unavailable — replaced by a stub.
  - *What worked:* `flutter analyze` — no issues, `flutter test` — 2/2, `tool/kotlin_check.sh` — Kotlin compiles with `-Werror`. CI checks the APK build. The Flutter 3.50 template uses `material_ui` instead of the deprecated `package:flutter/material.dart`. Data storage: Kotlin owns the data (SQLite + SharedPreferences), Flutter only through `MethodChannel` (see `.ai/ARCHITECTURE.md`).
