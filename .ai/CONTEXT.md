# AI Assistant Context

This file is the entry point for AI assistants working on **EvgeniyTsupikov/Purpose**.
Purpose belongs to one product line with **EvgeniyTsupikov/CapitansJournal** (CJ): rules, style and the data exchange format are shared.

## Getting started

Before any task:

1. Read this file, `.ai/CHANGELOG_AI.md` and the other files in `.ai/`.
2. **Read `STRUCTURE.md`** — the map of folders and files. Check new and moved files against it, and update it in the same commit when the structure changes.
3. Read `PURPOSE_SPEC.md` (spec) — the sections relevant to the task.
4. Study only the project files directly related to the task.
5. If a new rule or agreement about the repository appears during the work, write it into this file (and note it in the log).

## Language

- Everything inside the project files is **English**: code, comments, debug log messages, docs, commit messages.
- **User-facing texts are Russian**: UI strings, journal event details, accessibility service description. Keep them as they are.
- `PURPOSE_SPEC.md` is the owner's spec and stays in its original language.
- The conversation with the owner is in Russian.

## Glossary

The screen opened over Instagram is the **Entry screen** (owner: «Вход», title «Зачем?»); the screen when time is up is the **Check screen** (owner: «Проверка», title «Still on task?»). Table — in `CLAUDE.md`. Use these names in code and docs; use the Russian ones when talking to the owner.

## Fixed architecture decisions

Details — `.ai/ARCHITECTURE.md`. In short:

- Android only. UI (onboarding, journal, settings) — Flutter.
- App detection — native Kotlin `AccessibilityService`.
- The Check screen is a native Kotlin overlay (`WindowManager`, `TYPE_ACCESSIBILITY_OVERLAY`). The Entry screen is a native Activity (`entry/EntryActivity.kt`) opened by the service: the keyboard did not work in an overlay on the S23 Ultra (owner's decision, 2026-12-04). **No Flutter overlay packages and no Flutter in these screens**: they must work without the Flutter UI running.
- Session timers, pause and ignoring — in the native service.
- Going to the home screen — `performGlobalAction(GLOBAL_ACTION_HOME)`.
- Data is local only. **Kotlin owns the data**; Flutter reaches it only through the `MethodChannel` and never opens the database file.

## Change rules

- Write clean, clear, maintainable code. Follow the structure principles in `STRUCTURE.md` (feature-first, shared `core/`, one job per file, interfaces between features).
- Prefer standard language/framework means and dependencies already in use.
- Do not add a dependency if the task is reliably solved without it. If one is needed, justify it briefly in the change log.
- Keep the change scope minimal; do not refactor unrelated code without an explicit request.
- Do not break existing behaviour; handle edge cases and errors.
- A new `MethodChannel` method — describe it right away in the table in `CLAUDE.md` (name, arguments, answer).
- Session rules change → update `SessionEngineTest.kt`.
- After any project change, update `.ai/CHANGELOG_AI.md`; when a stage closes — `.ai/ROADMAP.md`; when files are added/moved/removed — `STRUCTURE.md`.
- If a change is visible to the user or matters for a release, add an item to `## [Unreleased]` in `CHANGELOG.md` (subsections Added, Changed, Fixed, Removed). Do not set a version or tag without an explicit request.
- Flutter code imports `package:material_ui/material_ui.dart` (in Flutter 3.50 `package:flutter/material.dart` is deprecated).

## Checking changes

- `flutter analyze` — no issues; `flutter test` — all green.
- `tool/structure_check.sh` — every source file is named in `STRUCTURE.md`. CI runs it as a warning only (owner's choice, 2026-12-04): fix the warnings in the same change.
- Kotlin: `tool/kotlin_check.sh` — compiles Kotlin and runs the Kotlin unit tests without the Android SDK (in the AI cloud environment dl.google.com is blocked and `flutter build apk` does not work locally). Warnings are errors. **Caveat:** it compiles against Robolectric `android-all`, which includes hidden (`@hide`) APIs; the real SDK in CI does not. Do not use constants/methods missing from the public docs (2026-12-05: `Settings.ACTION_ACCESSIBILITY_DETAILS_SETTINGS` broke build 23).
- The version on the home screen: `version` from `pubspec.yaml`, build number = CI run number (`--build-number`), commit (`--dart-define=PURPOSE_COMMIT`). The owner refers to a build by this line.
- The full APK build is CI (`.github/workflows/ci.yml`); it also runs the Kotlin unit tests through Gradle. A push to `main` or `claude/**` recreates the `dev` pre-release with `purpose-dev.apk`; permanent link for the owner: https://github.com/EvgeniyTsupikov/Purpose/releases/download/dev/purpose-dev.apk. CI moves the `dev` tag — never use it for real releases.
- If something is wrong on the phone, ask the owner to open «Журнал отладки» (button on the home screen), tap «Копировать» and send the log.
- The owner checks service and screen behaviour on the phone (Samsung Galaxy S23 Ultra). After each stage — a short instruction: how to build, install, what to check.

## Secrets

- Never commit SSH keys, keystores, `key.properties`, tokens, passwords or `.env` files — neither in code nor in the log.
- Check `git status` before committing; do not blindly `git add .`.
- CI secrets live only in GitHub Secrets (names as in CJ: `ANDROID_KEYSTORE_BASE64`, `ANDROID_KEYSTORE_PASSWORD`, `ANDROID_KEY_PASSWORD`; key alias — `upload`).

## Log hygiene

- Entry time — current Berlin time (Europe/Berlin) as `YYYY-MM-DD HH:MM CET` (`CEST` in summer). Get it with `TZ=Europe/Berlin date '+%Y-%m-%d %H:%M %Z'` (bash) or `[System.TimeZoneInfo]::ConvertTimeBySystemTimeZoneId((Get-Date), 'W. Europe Standard Time').ToString('yyyy-MM-dd HH:mm')` (PowerShell).
- Without access to a clock, use your commit time in Europe/Berlin; never write "time not provided".
- Never record secrets, keys, passwords, tokens, personal data or user content (including task texts from sessions).
- When this file changes, note it in the log.

## Other `.ai/` files

- `.ai/CHANGELOG_AI.md` — mandatory log of AI changes.
- `.ai/ARCHITECTURE.md` — how the app works: process, session states, storage, Android/Samsung pitfalls.
- `.ai/ROADMAP.md` — MVP stages, done and next.

The file-by-file map of the repository is `STRUCTURE.md` (root).
