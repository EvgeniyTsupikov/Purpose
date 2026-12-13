# Purpose export — `life-control-export` v1

The envelope of spec section 7. Captain's Journal (checked 2026-12-13) has its own backup — a ZIP with Markdown day files and `captains-journal-shared-preferences` v1 (a raw dump of its preferences) — not a shared envelope, so Purpose follows the spec. If the product line later agrees on one envelope, bump `formatVersion`.

File: JSON, UTF-8, `purpose-export-YYYY-MM-DD.json`. Code: `android/.../export/ExportFormat.kt`.

```json
{
  "format": "life-control-export",
  "formatVersion": 1,
  "sourceApp": "purpose",
  "sourceAppVersion": "0.6.0",
  "exportedAt": "2026-12-13T02:00:00+01:00",
  "data": {
    "sessions": [],
    "settings": {}
  }
}
```

## `data.sessions[]` (spec, section 6)

| Field | Type | Meaning |
|---|---|---|
| `id` | string | Permanent id. Import skips an id that already exists and never overwrites it; a repeated id inside the file — the first one wins. |
| `appPackage`, `appName` | string | The app. |
| `intent` | string | The task typed on the Entry screen (`— пропущено —` after Skip, `— тест (5 секунд) —` for a test). |
| `plannedMinutes` | int | Minutes chosen on the Entry screen; `0` — a test session. |
| `extensions` | int[] | Minutes of every «Нужно ещё», in order. |
| `startedAt`, `endedAt` | int | Unix ms. For `left` — the moment the user left, not when it was noticed. |
| `activeSeconds` | int | Time in the app without pauses and screen-off time. |
| `outcome` | string \| null | `done`, `distracted`, `kicked`, `left`; `null` — still running at export time, imported as `left`. |
| `skipped` | bool | Started with Skip. |
| `ignoredCount` | int | Check screens closed without an answer, in a row. |

## `data.settings` (spec, section 5)

`enabled`, `trackedPackages`, `entryMinutes`, `extensionMinutes`, `skipEnabled`, `skipMinutes`, `pauseThresholdMinutes`, `ignoreRepeatMinutes`, `ignoresBeforeKick` — as in `getSettings` (limits: `PurposeSettings.isValid`).

On import the object replaces the current settings, except `enabled` (the master switch stays as it is on the phone). Without the object, settings are not touched. Invalid settings refuse the whole file.

## Not exported

The event feed (`events` table) and the debug log.
