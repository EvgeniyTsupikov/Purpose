/// State of the native service and the app version.
class ServiceStatus {
  const ServiceStatus({
    required this.accessibilityEnabled,
    required this.serviceRunning,
    this.purposeEnabled = true,
    this.versionName = '?',
    this.versionCode = 0,
  });

  /// The service is enabled in the accessibility settings.
  final bool accessibilityEnabled;

  /// The service is connected and running in the app process.
  final bool serviceRunning;

  /// The master switch in the app bar: false — Purpose shows nothing.
  final bool purposeEnabled;

  /// `version` from pubspec.yaml and the build number (CI run number in CI).
  final String versionName;
  final int versionCode;

  /// Enabled in settings — the app's screens can work.
  bool get active => accessibilityEnabled;

  /// The service is on, but the master switch is off.
  bool get paused => accessibilityEnabled && serviceRunning && !purposeEnabled;

  /// Enabled in settings, but the system has not started it (e.g. it crashed
  /// or the phone stopped it). Turning it off and on again helps.
  bool get stuck => accessibilityEnabled && !serviceRunning;

  factory ServiceStatus.fromMap(Map<Object?, Object?> map) => ServiceStatus(
    accessibilityEnabled: map['accessibilityEnabled'] == true,
    serviceRunning: map['serviceRunning'] == true,
    purposeEnabled: map['purposeEnabled'] != false,
    versionName: map['versionName'] as String? ?? '?',
    versionCode: (map['versionCode'] as num? ?? 0).toInt(),
  );
}
