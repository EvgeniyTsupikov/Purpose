# Purpose architecture

File locations — `STRUCTURE.md`. This file explains how the parts work together.

## Process and components

Everything lives in one app process, `io.github.evgeniytsupikov.purpose`.

```
PurposeAccessibilityService (kept alive by the system while enabled; wires everything)
   └─ SessionEngine ── decides what to show (pure Kotlin, unit-tested)
        ├─ WindowFilter      ── drops keyboard, shade, pop-ups, own screens   (AndroidWindowFilter)
        ├─ SessionHost       ── the service: opens/closes screens, goes home
        │    ├─ EntryActivity  ── Entry screen («Вход», «Зачем?»): native Activity
        │    └─ CheckOverlay   ── Check screen («Проверка», «Still on task?»): overlay window
        ├─ SessionRecorder   ── writes to SessionStore (sessions) and EventLog (feed)
        └─ Clock, OneShotTimer ── time and the Check timer (SystemClockSource, HandlerTimer)

MainActivity (Flutter) ── MethodChannel (channel/*Methods.kt) ── reads the journal, status, debug log
```

**Localization** (ru / en / uk / de): Flutter texts live in `lib/l10n/app_*.arb` (template `app_en.arb`); `flutter gen-l10n` generates `lib/l10n/generated/` (committed). The chosen language is stored by Kotlin (`SettingsStore.language`, channel `getLanguage` / `setLanguage`) so that the native screens can use the same one; until it is chosen the UI follows the system language (English if unsupported). Pages read texts with `context.l10n`.

The Flutter UI is needed only for onboarding, the journal and settings. The service and native screens work even if Flutter was never started after a reboot.

## Data storage (decision fixed)

**Kotlin is the only owner of the data. Flutter works with it only through the `MethodChannel`.**

| What | Where | Why |
|---|---|---|
| Sessions | SQLite via `SQLiteOpenHelper` (no Room), file `purpose.db`, table `sessions` | One table, no kapt/ksp; the service writes directly |
| Settings | native `SharedPreferences` (stage 3) | The service reads them on every event — changes apply at once |
| Event feed | same database, table `events` (last 5000) | A readable timeline for the user: entry, «Зачем?», leaving, returning, outcome |
| Active session | the same `sessions` row (`outcome` NULL) with `active_seconds` and `ended_at` = last save | Restore after a service restart |

**Restore after a service restart** (process killed, app updated, phone rebooted — no `onDestroy`): on every pause the engine saves `active_seconds` and `ended_at` (= last seen, wall time). On start the service passes the open rows (`SessionStore.openSessions`) to `SessionEngine.restore`: the gap is measured in **wall time** from the last save (monotonic time does not survive a reboot). Gap ≤ N — the session continues paused (the next opening of the app resumes it, no Entry screen; the Check screen is due at planned + extensions minutes of active time); gap > N, a negative gap (clock moved back) or a test session — closed as `left` at the last save. Active time since the last pause is lost if the process dies while the app is on screen (rare: the user is usually in another app when an update or kill happens). A graceful stop (`onDestroy`, the service switched off) still closes all sessions. Idea and first implementation — the friend's patch of 2026-12-06 (boot counter + elapsedRealtime); reworked onto wall time and the current engine. Database writes happen on the main thread (short operations).

Why not a shared database file: Flutter (sqflite/drift) and the service would write one file through different connections — races and locks. Through the channel the data has a single writer.

## Detecting the app on screen

- Event `TYPE_WINDOW_STATE_CHANGED`, fields `packageName` and `className`.
- `WindowFilter.isTransient()` — windows that do not mean leaving. **Only an Activity counts as an app change** (`PackageManager.getActivityInfo(package/class from the event)`), or any home-screen window (packages with `CATEGORY_HOME`; on Samsung that is also Recents). Pop-ups of other apps (screen recorder panel, bubbles, toasts, dialogs) are ignored — otherwise the Entry screen was recreated. Always transient as well: the Entry screen Activity, `com.android.systemui` (shade, lock screen), `android` (system dialogs), keyboards (`InputMethodManager.enabledInputMethodList`), the Samsung Edge panel. Purpose's own Flutter screen is a normal app change.
- The same package again is ignored (in-app dialogs).
- The launcher / Recents (`com.sec.android.app.launcher` on Samsung) is a normal "other package", i.e. leaving.

## Session states

```
           tracked app opened, no session
 (none) ───────────────────────────────► Entry screen
                                          │ Start / Skip / Test
                                          ▼
 ◄── left (away > N) ──  paused ◄─► active ── time is up ──► Check screen
                                                              │ Done → done, HOME
                                                              │ Distracted → distracted, HOME
                                                              │ Need more → +min, active
                                                              │ Back → ignored: repeat after M;
                                                              │        K in a row → kicked, HOME
```

- Back on the Entry screen → HOME without a session (no entering without a task).
- Leaving the app while the Entry screen is open → the screen closes; next time it shows again.
- Active time: `SystemClock.elapsedRealtime()` (independent of clock changes), pauses do not count.
- Pause: the app left the screen; back within ≤ N minutes — the same session; otherwise it is closed as `left` (with `endedAt` = the moment of leaving).
- Sessions are kept separately per tracked app.
- **Settings** (spec, section 5): `SettingsStore` (SharedPreferences, file `purpose_settings`) is read on every event via `settings = SettingsStore::current`, so a change from the Flutter settings screen applies from the next window event; nothing is pushed to the engine. Limits live in `PurposeSettings.isValid` (minutes 1..1440, at most 4 buttons per row, N/M 1..720, K 1..20); broken stored values fall back to the defaults. A tracked app removed from the list: its paused session is closed as `left` after N like any other. Ported from the friend's patch (part B).
- **Export / import** (spec, section 7; format — `docs/export-format.md`): `export/ExportFormat` builds and parses the `life-control-export` v1 envelope with org.json; `export/Importer` inserts sessions with `INSERT OR IGNORE` (idempotent by `id`), replaces the settings except the master switch, writes a `data_imported` event. The channel group `ExportMethods` holds the Activity: the system "Save as" / "Open" pickers answer in `MainActivity.onActivityResult` (FlutterActivity is a plain Activity, no Activity Result API). Share sends the JSON as text (Binder limit: over ~400 KB — save instead). Captain's Journal has no shared envelope yet (its backup is a ZIP with `captains-journal-shared-preferences`), so the spec envelope is used.
- **Master switch** (switch in the Flutter app bar → `setPurposeEnabled` → `SettingsStore.enabled` in SharedPreferences; `PurposeSettings.enabled`). The accessibility service stays on (an app cannot switch its own accessibility service); Purpose just shows nothing. Switching off = like leaving: sessions pause, the Entry and Check screens close (`SessionEngine.onDisabled`). Switching on: nothing happens at once; the next opening of a tracked app continues a session paused less than N ago, otherwise asks again. Journal events `purpose_off` / `purpose_on`.
- **Screen off = leaving the app** (`ScreenStateReceiver`, `ACTION_SCREEN_OFF`): sessions pause, the Entry and Check screens close. Coming back = `ACTION_USER_PRESENT` (unlocked) or `ACTION_SCREEN_ON` without a locked keyguard: the engine returns to the app that was on screen (a window event may not come after unlocking), unless a window event already said what is on screen. Locked longer than N — the session is closed as `left`, the Entry screen shows. A Check screen that was due shows again after unlocking (not counted as ignored).
- These rules are covered by `android/app/src/test/.../session/SessionEngineTest.kt`.

## Entry screen — an Activity, not an overlay

In a `TYPE_ACCESSIBILITY_OVERLAY` window the keyboard on the S23 Ultra appeared and hid at once (three attempts: no auto-show, a non-focusable container, filtering pass-through windows). Owner's decision (2026-12-04): the Entry screen is the native `EntryActivity`:
- the service opens it (`startActivity` from an accessibility service is allowed) in its own task (`taskAffinity`), `excludeFromRecents`, without animation; dark opaque theme `EntryTheme`;
- `WindowFilter` treats it as transient: it is not leaving the target app;
- while it is open, home-screen windows that are not Activities (Samsung `launcher / FrameLayout`) are ignored: the service receives one ~0.5 s after the Entry screen opens (the task-switch animation) — before this fix the screen closed and reopened in a loop. Leaving the Entry screen (Home etc.) is reported by the screen itself: `onStop` without an answer → `EntryResult.Left`;
- the answer goes `EntryActivity` → `PurposeAccessibilityService.onEntryResult` → `SessionEngine.onEntryResult`; when the user leaves the app the service closes the screen (`EntryActivity.close`);
- layout shares the building blocks with the overlay (`core/ui`: `Widgets`, `ScreenRoot`).

## Overlays (Check screen)

- `TYPE_ACCESSIBILITY_OVERLAY` — no "draw over other apps" permission needed; available while the service is enabled.
- The Check overlay is focusable (no `FLAG_NOT_FOCUSABLE`), otherwise Back would not work.
- Text input in an overlay is unreliable (2026-12-03, S23 Ultra: the keyboard appeared and hid at once) — screens with input are Activities, like the Entry screen.
- Backgrounds are opaque — the app content is not visible until a choice is made.
- Overlays do not cover the system bars: the window's size and position are explicit — screen minus `systemBars | displayCutout` (`getInsetsIgnoringVisibility`), `FLAG_LAYOUT_IN_SCREEN` (`core/ui/OverlayWindow.kt`). `fitInsetsTypes` did not work for TYPE_ACCESSIBILITY_OVERLAY on the S23 Ultra. `FLAG_NOT_TOUCH_MODAL` — touches outside the window go to the system. Back is caught by the window; Home / Recents leave the app and the window hides.
- Back (button and gesture) is caught by `ScreenRoot`: `dispatchKeyEvent` and `OnBackInvokedCallback` (Android 13+, predictive back on Android 16), with a guard against double firing.
- Layout is code (`core/ui/Widgets`), no XML and no Material libraries. Every tap goes through `Widgets.onTap` (ripple, haptic, debug log entry). A disabled-looking button stays tappable and explains what is missing.

## Android / Samsung pitfalls

- **Play Protect blocks installation** ("App blocked to protect your device"): an APK from a browser/file manager that requests accessibility. Workaround: temporarily turn off "Scan apps with Play Protect" in Play Store for the install, or install via `adb install` / `flutter run`. Confirmed 2026-12-03 on the S23 Ultra.
- **Restricted settings (Android 13+).** For an APK not installed from a store the service switch is grey until App info → ⋮ → "Allow restricted settings".
- **Samsung battery saving.** For the service to survive the night: Battery → Unrestricted, remove Purpose from Sleeping and Deep sleeping apps (onboarding, stage 3).
- **APK signing.** Without secrets CI signs with a random debug key: the new APK does not install over the old one. With the secrets (`ANDROID_KEYSTORE_*`) the signature is permanent.
- **Screen off**: there is no window-change event for it, and after unlocking there may be none either — hence broadcasts (see "Session states"). The receiver is registered at runtime by the service (`RECEIVER_NOT_EXPORTED` on Android 13+); `SCREEN_OFF`/`SCREEN_ON` cannot be received from the manifest.

## Exchange format (stage 4)

Envelope `life-control-export` v1 (spec, section 7). CJ has no export yet as of 2026-12-03 — Purpose defines the format, CJ joins later. It will be described in `docs/export-format.md`.
