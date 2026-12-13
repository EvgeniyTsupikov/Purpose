/// An app Purpose can track.
class TrackedApp {
  const TrackedApp({required this.packageName, required this.appName});

  final String packageName;
  final String appName;

  factory TrackedApp.fromMap(Map<Object?, Object?> map) => TrackedApp(
    packageName: map['packageName'] as String? ?? '',
    appName: map['appName'] as String? ?? map['packageName'] as String? ?? '',
  );
}

/// Purpose settings (spec, section 5) as the channel sends them.
/// Kotlin is the owner and validates again: `core/settings/PurposeSettings.kt`.
class PurposeSettings {
  const PurposeSettings({
    required this.tracked,
    required this.entryMinutes,
    required this.extensionMinutes,
    required this.skipEnabled,
    required this.skipMinutes,
    required this.pauseThresholdMinutes,
    required this.ignoreRepeatMinutes,
    required this.ignoresBeforeKick,
  });

  // Limits, as in Kotlin.
  static const maxMinutes = 24 * 60;
  static const maxThresholdMinutes = 12 * 60;
  static const maxIgnores = 20;
  static const maxButtons = 4;

  final List<TrackedApp> tracked;
  final List<int> entryMinutes;
  final List<int> extensionMinutes;
  final bool skipEnabled;
  final int skipMinutes;
  final int pauseThresholdMinutes;
  final int ignoreRepeatMinutes;
  final int ignoresBeforeKick;

  factory PurposeSettings.fromMap(Map<Object?, Object?> map) => PurposeSettings(
    tracked: [
      for (final m in map['tracked'] as List<Object?>? ?? const [])
        TrackedApp.fromMap(m as Map<Object?, Object?>),
    ],
    entryMinutes: _ints(map['entryMinutes']),
    extensionMinutes: _ints(map['extensionMinutes']),
    skipEnabled: map['skipEnabled'] == true,
    skipMinutes: _int(map['skipMinutes']),
    pauseThresholdMinutes: _int(map['pauseThresholdMinutes']),
    ignoreRepeatMinutes: _int(map['ignoreRepeatMinutes']),
    ignoresBeforeKick: _int(map['ignoresBeforeKick']),
  );

  /// For `setSettings` (the master switch `enabled` has its own method).
  Map<String, Object?> toMap() => {
    'trackedPackages': [for (final app in tracked) app.packageName],
    'entryMinutes': entryMinutes,
    'extensionMinutes': extensionMinutes,
    'skipEnabled': skipEnabled,
    'skipMinutes': skipMinutes,
    'pauseThresholdMinutes': pauseThresholdMinutes,
    'ignoreRepeatMinutes': ignoreRepeatMinutes,
    'ignoresBeforeKick': ignoresBeforeKick,
  };

  PurposeSettings copyWith({
    List<TrackedApp>? tracked,
    List<int>? entryMinutes,
    List<int>? extensionMinutes,
    bool? skipEnabled,
    int? skipMinutes,
    int? pauseThresholdMinutes,
    int? ignoreRepeatMinutes,
    int? ignoresBeforeKick,
  }) => PurposeSettings(
    tracked: tracked ?? this.tracked,
    entryMinutes: entryMinutes ?? this.entryMinutes,
    extensionMinutes: extensionMinutes ?? this.extensionMinutes,
    skipEnabled: skipEnabled ?? this.skipEnabled,
    skipMinutes: skipMinutes ?? this.skipMinutes,
    pauseThresholdMinutes: pauseThresholdMinutes ?? this.pauseThresholdMinutes,
    ignoreRepeatMinutes: ignoreRepeatMinutes ?? this.ignoreRepeatMinutes,
    ignoresBeforeKick: ignoresBeforeKick ?? this.ignoresBeforeKick,
  );

  /// "5, 15, 30" → [5, 15, 30]; null — empty, too many, or out of 1..[maxMinutes].
  static List<int>? parseMinutes(String text) {
    final parts = text
        .split(RegExp(r'[,\s]+'))
        .where((p) => p.isNotEmpty)
        .toList();
    if (parts.isEmpty || parts.length > maxButtons) return null;
    final values = <int>[];
    for (final part in parts) {
      final value = int.tryParse(part);
      if (value == null || value < 1 || value > maxMinutes) return null;
      values.add(value);
    }
    return values;
  }

  static int _int(Object? v) => (v as num? ?? 0).toInt();

  static List<int> _ints(Object? v) => [
    for (final x in v as List<Object?>? ?? const []) (x as num).toInt(),
  ];
}
