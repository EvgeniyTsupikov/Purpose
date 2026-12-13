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
- **User-facing texts are localized** (ru / en / uk / de, owner's decision 2026-12-13). Flutter texts: only through `lib/l10n/app_*.arb` — add every new string to **all four** files (`app_en.arb` is the template, `test/l10n/translations_test.dart` checks keys and placeholders), run `flutter gen-l10n` and commit `lib/l10n/generated/`; use `context.l10n`, never a hard-coded string in a widget. Kotlin texts (Entry / Check screens, journal details, service description) are still Russian until localization part 2.
- `PURPOSE_SPEC.md` is the owner's spec and stays in its original language.
- The conversation with the owner is in Russian. Everything that goes into git is English (owner's decision, 2026-12-13).

## Working with the owner (permanent rules, 2026-12-13)

- Address the owner as «Мастер Евгений». Write in Russian, short and to the point.
- If the owner is wrong, say so and explain why.
- Ask only about the owner's decisions: license, appearance, priorities, irreversible actions. Decide the rest yourself and report what you chose.
- When the owner has to do something, give a direct link.
- Propose ideas as a list; implement only what the owner picks.
- At the end of each task, briefly: what was done, how it was checked, the PR link and (after CI) the test build link. Say honestly what failed or was skipped.
- Never ask for secrets (keys, passwords, tokens) in the chat. Secrets live only in CI secrets, and the owner adds them himself.
- Never disclose the owner's e-mail or personal data in external requests or in code.

## Git workflow (permanent rules, 2026-12-13)

Details for all contributors — `CONTRIBUTING.md`.

- Work in your own branch (AI: `claude/<topic>`), send changes via a PR into **`beta`**. `main` is updated from `beta` by the owner.
- Before each task, pull the fresh base branch (`git fetch origin beta`).
- Never force-push; never rewrite the history of `main` or `beta`.
- Every commit message and every PR description has this line before the service lines (Co-Authored-By etc.):
  `Под руководством и управлением EvgeniyTsupikov https://evgeniy-tsupikov.com/`
- PR description: what was done, how it was checked (analysis, tests), version.
- After opening a PR, watch CI: if it fails, fix it; if it passes, give the owner the test build link.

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
- If a change is visible to the user or matters for a release, add an item to `CHANGELOG.md` (subsections Added, Changed, Fixed, Removed).
- Bump `version` in `pubspec.yaml` on every app change: a fix → patch (0.2.0 → 0.2.1), a feature → minor (0.2.0 → 0.3.0); stay on 0.x. Move the `[Unreleased]` items under the new version heading. Git tags only on the owner's request.
- On changes also update `README.md`, `STRUCTURE.md` (new files), this file (new rules) and `.ai/CHANGELOG_AI.md` (with date and time).
- Write tests for every new feature. Before every commit `flutter analyze`, `flutter test` and `tool/kotlin_check.sh` are green.
- If a test unrelated to your change fails, find out why (does it fail without your change?) and fix it honestly. Never disable or skip tests to get CI green.
- Do not format the whole project; touch only your own files.
- Identifiers in English.
- UI strings: Russian for now. Rule (owner's decision, 2026-12-13): all UI strings go into localization, translated into every project language — **ru, en, uk, de**. The language is chosen at first launch and can be changed in the app settings. Until localization lands (stage 3), new strings are Russian; after it, every new string is added in all four languages.
- New dependencies must be compatible with the project license **GPL-3.0** (`LICENSE`).
- Flutter code imports `package:material_ui/material_ui.dart` (in Flutter 3.50 `package:flutter/material.dart` is deprecated).

## Checking changes

- `flutter analyze` — no issues; `flutter test` — all green.
- `tool/structure_check.sh` — every source file is named in `STRUCTURE.md`. CI runs it as a warning only (owner's choice, 2026-12-04): fix the warnings in the same change.
- Kotlin: `tool/kotlin_check.sh` — compiles Kotlin and runs the Kotlin unit tests without the Android SDK (in the AI cloud environment dl.google.com is blocked and `flutter build apk` does not work locally). Warnings are errors. **Caveat:** it compiles against Robolectric `android-all`, which includes hidden (`@hide`) APIs; the real SDK in CI does not. Do not use constants/methods missing from the public docs (2026-12-05: `Settings.ACTION_ACCESSIBILITY_DETAILS_SETTINGS` broke build 23). Unit tests run on the plain JVM: Android classes are not available at test runtime, except org.json (`testImplementation("org.json:json:20240303")`, the same jar in the script); keep tested logic free of other Android APIs.
- The version on the home screen: `version` from `pubspec.yaml`, build number = CI run number (`--build-number`), commit (`--dart-define=PURPOSE_COMMIT`). The owner refers to a build by this line.
- The full APK build is CI (`.github/workflows/ci.yml`); it also runs the Kotlin unit tests through Gradle. A push to `beta` recreates the `dev` pre-release with `purpose-dev.apk` and the same file as `purpose-dev-<version>.apk` (https://github.com/EvgeniyTsupikov/Purpose/releases/download/dev/purpose-dev.apk); a push to any other branch except `main` recreates `branch-<name>` with `purpose-<name>.apk` and `purpose-<name>-<version>.apk` (`<name>` = branch name, `/` etc. → `-`; the CI log prints the link). CI moves these tags — never use them for real releases.
- If something is wrong on the phone, ask the owner to open «Журнал отладки» (button on the home screen), tap «Копировать» and send the log.
- The owner checks service and screen behaviour on the phone (Samsung Galaxy S23 Ultra). After each stage — a short instruction: how to build, install, what to check.

## Secrets

- Never commit SSH keys, keystores, `key.properties`, tokens, passwords or `.env` files — neither in code nor in the log.
- Check `git status` before committing; do not blindly `git add .`.
- User data (task texts, journal) never leaves the device and never goes into logs; processing happens on the device.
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
