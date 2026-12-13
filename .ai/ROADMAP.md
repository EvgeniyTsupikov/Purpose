# MVP stages

Status: `[x]` done, `[~]` in progress / waiting for a phone check, `[ ]` not started.

## Stage 1 — service and the Entry screen `[~]`

- [x] Flutter + Kotlin skeleton, `applicationId = io.github.evgeniytsupikov.purpose`.
- [x] `PurposeAccessibilityService`, pass-through window filter.
- [x] Entry screen («Зачем?»): task, 5/15/30 min, Start, Skip, Back → HOME. Native Activity since 2026-12-04.
- [x] Settings hardcoded (`PurposeSettings.DEFAULT`, Instagram only).
- [x] Pause N = 5 min (so the screen does not appear on every return).
- [x] Flutter: service status screen, links to accessibility settings and App info.
- [x] CI: analysis, tests, APK in artifacts and the `dev` pre-release.
- [x] Checked by the owner on the S23 Ultra (input on the Entry screen works, build 19).

## Stage 2 — timer, pause, Check screen, ignoring `[x]`

- [x] Active-time timer, scheduling the Check screen.
- [x] Check screen («Still on task?»): Done / Distracted / Need more (+1 / +5).
- [x] Ignoring: repeat after M, after K — `kicked`.
- [x] Test button («Тест (5 секунд)») on the Entry screen.
- [x] Screen off = leaving the app (2026-12-05).
- [x] SQLite: session journal (spec, section 6) and event feed; sessions left open after a restart — restored or `left`.
- [x] Restore the active session after a service restart within N (0.4.0, from the friend's patch).
- [x] YouTube in the default list (0.4.0).

## Refactoring (2026-12-04, owner's request)

- [x] Feature-first structure with a shared `core/` (Kotlin and Dart), `STRUCTURE.md`.
- [x] Session logic without Android dependencies + JVM unit tests (local and in CI).
- [x] Code, comments and docs in English; UI stays Russian.

## Stage 3 — journal and settings `[~]`

- [x] Settings in SharedPreferences + channel methods; applied at once (master switch 0.3.0; all of section 5 — 0.5.0, from the friend's patch).
- [x] Picking tracked apps from the installed ones (0.5.0).
- [x] Journal screen: Sessions and Events tabs (done before stage 3 at the owner's request).
- [x] Home screen (today), settings (spec, section 5) — 0.5.0.
- [x] Onboarding steps on the home screen: accessibility, restricted settings, battery (0.5.0). A separate first-launch flow with the language picker — together with localization.
- [x] Localization ru / en / uk / de, part 1 — Flutter UI (0.7.0): ARB files + `flutter gen-l10n`, language picker at first launch and in settings, the choice is stored in Kotlin (`getLanguage` / `setLanguage`).
- [ ] Localization, part 2 — native Entry / Check screens, texts Kotlin writes into the journal (`details`), service label and description, export messages (Kotlin side).

## Stage 4 — import / export `[x]`

- [x] Envelope `life-control-export` v1, `docs/export-format.md` (0.6.0; CJ checked — no shared envelope there).
- [x] Export via Share / folder picker, import from a file, idempotent by `id` (0.6.0, from the friend's patch).

## After the MVP

Weekly/monthly statistics, a weekly summary, Google Play release (spec, section 9).
