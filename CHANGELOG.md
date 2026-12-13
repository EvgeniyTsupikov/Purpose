# Changelog

All notable changes to this project are recorded in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and versions follow [Semantic Versioning](https://semver.org/spec/v2.0.0.html).
The version number matches `version` in `pubspec.yaml` (without `+build`); the git tag is `vX.Y.Z`.

## [Unreleased]

## [0.7.0] - 2026-12-13

### Added
- Interface languages: Russian, English, Ukrainian, German. The language is asked on the first launch and can be changed in Settings → «Язык». Until it is chosen the app follows the system language (English if it is not supported).
- Channel methods `getLanguage` / `setLanguage`: Kotlin stores the language, so the native screens will use the same one.

### Changed
- All texts of the Flutter screens (home, journal, settings, app picker, export / import, debug log) come from translation files. Dates, durations and plural forms follow the language.
- Not translated yet: the native Entry and Check screens, details that Kotlin writes into the events, the accessibility service description — part 2 of the localization.
- CI: the test release also contains the APK with the version in its name (`purpose-dev-0.6.1.apk`); the permanent link `purpose-dev.apk` keeps working.

## [0.6.1] - 2026-12-13

### Fixed
- The bottom of the home screen and of the debug log no longer hides under the navigation buttons: the list scrolls far enough to show the last line.

## [0.6.0] - 2026-12-13

### Added
- Export and import (Settings → «Данные»): share the journal, save it to a JSON file, import from a file. Import does not duplicate sessions and does not overwrite existing ones; settings from the file replace the current ones (except the on/off switch). The journal shows «Импорт данных».

## [0.5.0] - 2026-12-13

### Added
- Settings screen (spec, section 5): minutes on the Entry screen, «Нужно ещё» minutes, the Skip button and its minutes, pause threshold, Check screen repeat after Back, ignores before going home. Changes apply from the next app opening.
- Choosing which apps Purpose watches, from the installed ones, with search.
- «Сегодня» on the home screen: number of sessions, total time and the latest three.
- Battery step: a button that opens the battery settings, so the phone does not stop Purpose (on the home screen and in settings).

## [0.4.0] - 2026-12-13

### Added
- YouTube is tracked by default, next to Instagram.
- A session survives a restart of the service (the phone killed it, the app was updated, the phone rebooted): coming back within 5 minutes continues it without the Entry screen; later — it is closed as «ушёл» at the moment you left. Based on the friend's patch.

## [0.3.0] - 2026-12-13

### Added
- On/off switch next to the «Purpose» title: switched off, Purpose shows nothing (the Entry and Check screens close, the timer stops) while the accessibility service stays on; switched back on, it works again. The journal records «Purpose выключен» / «Purpose включён».

## [0.2.0] - 2026-12-13

### Added
- The project is licensed under GPL-3.0 (`LICENSE`); `CONTRIBUTING.md` describes how to work in the repository.
- Test APK of every branch at a permanent link (`branch-<name>` pre-release); `dev` now follows the `beta` branch.
- Version and build number on the home screen.
- Accessibility service: when Instagram opens, the Entry screen («Зачем?») appears over it — a task and a time limit (5 / 15 / 30 min), Start, Skip. Back returns to the home screen.
- Coming back to Instagram within 5 minutes does not show the Entry screen again.
- Status screen: whether the service is on, links to accessibility settings and App info.
- Ready APK of the latest build at a permanent link (the `dev` pre-release).
- «Открыть Instagram» button for a quick check of the Entry screen.
- Check screen («Still on task?»): when time is up — Done or Distracted (both go to the home screen) or Need more (+1 / +5 min). Back repeats it after a minute; after two ignores in a row — back to the home screen.
- The timer counts only the time the app is on screen.
- «Тест (5 секунд)» button on the Entry screen: the Check screen appears after 5 seconds.
- Journal: sessions (task, app, planned and actual time, outcome) and an event feed (entry, «Зачем?», leaving, returning). Data stays on the phone.
- «Журнал отладки» button on the home screen: service events with copying.

### Changed
- A turned-off screen counts as leaving the app: the timer stops, the Check screen does not appear on the lock screen; after unlocking the session continues (or, after more than 5 minutes, the Entry screen asks again).
- The home screen button «Включить Purpose» opens the Purpose switch directly instead of the general accessibility list; when the service is on it becomes «Настройки службы».
- The status shows a third state: the service is enabled but not running (with a hint to turn it off and on).
- Internal restructuring: feature-based folders, automatic tests of the session rules. No visible changes.

### Fixed
- Typing a task on the Entry screen: it is now a regular Android screen, the keyboard works.
- The Entry screen no longer closes and reopens by itself after half a second.
- The Entry screen no longer flickers or loses the keyboard because of pop-ups of other apps (e.g. screen recording).
- The Entry and Check screens do not cover the bottom navigation bar.
- The Entry screen does not cover the status bar and navigation buttons: the shade, Home, Recents and Back work.
- Switching from Instagram to Purpose now counts as leaving Instagram.
- Buttons on the Entry screen respond to taps (ripple and haptic); Start explains what is missing.
- Entry screen: the keyboard no longer hides right after appearing; the background is opaque, the feed does not show through.
