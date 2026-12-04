/// State of the native service and the app version.
class ServiceStatus {
  const ServiceStatus({
    required this.accessibilityEnabled,
    required this.serviceRunning,
    this.versionName = '?',
    this.versionCode = 0,
  });

  /// The service is enabled in the accessibility settings.
  final bool accessibilityEnabled;

  /// The service is connected and running in the app process.
  final bool serviceRunning;

  /// `version` from pubspec.yaml and the build number (CI run number in CI).
  final String versionName;
  final int versionCode;

  bool get active => accessibilityEnabled;

  factory ServiceStatus.fromMap(Map<Object?, Object?> map) => ServiceStatus(
    accessibilityEnabled: map['accessibilityEnabled'] == true,
    serviceRunning: map['serviceRunning'] == true,
    versionName: map['versionName'] as String? ?? '?',
    versionCode: (map['versionCode'] as num? ?? 0).toInt(),
  );
}
