/// Commit the APK was built from (CI passes `--dart-define=PURPOSE_COMMIT=…`).
const buildCommit = String.fromEnvironment(
  'PURPOSE_COMMIT',
  defaultValue: 'local',
);
