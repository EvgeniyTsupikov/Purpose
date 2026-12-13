# Purpose

> Open apps with a purpose, not out of habit.

An Android app: before you enter a distracting app (Instagram, YouTube) it asks «Зачем?» ("Why?") and for how many minutes; when the time is up it shows «Still on task?» with your own words. Leaving takes one tap; continuing is a decision.

Part of one product line with [Captain's Journal](https://github.com/EvgeniyTsupikov/CapitansJournal).

- Spec: [`PURPOSE_SPEC.md`](PURPOSE_SPEC.md)
- Project structure: [`STRUCTURE.md`](STRUCTURE.md)
- How it works: [`.ai/ARCHITECTURE.md`](.ai/ARCHITECTURE.md)
- Stages: [`.ai/ROADMAP.md`](.ai/ROADMAP.md)
- How to contribute: [`CONTRIBUTING.md`](CONTRIBUTING.md)

## Build

Flutter (stable, 3.50+), JDK 17, Android SDK.

```bash
flutter pub get
flutter run --release        # phone over USB
# or
flutter build apk --release  # build/app/outputs/flutter-apk/app-release.apk
```

Without a local SDK — the ready APK of the latest `beta` build (the `dev` pre-release):

**[purpose-dev.apk](https://github.com/EvgeniyTsupikov/Purpose/releases/download/dev/purpose-dev.apk)** (permanent link)

The [release page](https://github.com/EvgeniyTsupikov/Purpose/releases/tag/dev) also has the same file with the version in its name, e.g. `purpose-dev-0.6.1.apk`.

Every other branch (except `main`) gets its own test APK: `https://github.com/EvgeniyTsupikov/Purpose/releases/download/branch-<name>/purpose-<name>.apk` (the release page also has `purpose-<name>-<version>.apk`), where `<name>` is the branch name with `/` and other symbols replaced by `-`. The APK is also in GitHub Actions: **Actions** → run → **Artifacts** → `purpose-apk` (zip).

## Tests

```bash
flutter analyze
flutter test                 # Flutter UI
tool/kotlin_check.sh         # Kotlin: compile + unit tests of the session logic, no Android SDK needed
```

## First run

0. If Play Protect says "App blocked to protect your device" during installation: Play Store → avatar → Play Protect → ⚙ → turn off "Scan apps with Play Protect", install the APK, turn it back on. Or install with `adb install`.

1. Open Purpose → «Открыть спец. возможности» → Installed apps → Purpose → turn on.
2. If the switch is unavailable ("Restricted setting"): App info → ⋮ → "Allow restricted settings", then repeat step 1.

Data stays on the phone. Purpose only sees which app is open; screen content is never read.

## License

[GPL-3.0](LICENSE). You may use, change and share Purpose; anything derived from it must stay open under the same license.
