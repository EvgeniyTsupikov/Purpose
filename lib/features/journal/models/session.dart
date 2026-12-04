import '../../../core/format/time_format.dart';

/// A session (spec, section 6). Source: the native database via the channel.
class Session {
  const Session({
    required this.id,
    required this.appPackage,
    required this.appName,
    required this.intent,
    required this.plannedMinutes,
    required this.extensions,
    required this.startedAt,
    required this.endedAt,
    required this.activeSeconds,
    required this.outcome,
    required this.skipped,
    required this.ignoredCount,
  });

  final String id;
  final String appPackage;
  final String appName;
  final String intent;
  final int plannedMinutes;
  final List<int> extensions;
  final DateTime startedAt;
  final DateTime? endedAt;
  final int activeSeconds;

  /// `done` | `distracted` | `kicked` | `left`; null — still running.
  final String? outcome;
  final bool skipped;
  final int ignoredCount;

  /// Planned minutes including extensions; 0 — a test session.
  int get totalPlannedMinutes =>
      plannedMinutes + extensions.fold(0, (a, b) => a + b);

  factory Session.fromMap(Map<Object?, Object?> m) => Session(
    id: m['id'] as String,
    appPackage: m['appPackage'] as String,
    appName: m['appName'] as String,
    intent: m['intent'] as String,
    plannedMinutes: (m['plannedMinutes'] as num).toInt(),
    extensions: [
      for (final e in (m['extensions'] as List? ?? const []))
        (e as num).toInt(),
    ],
    startedAt: timeFromMs(m['startedAt'])!,
    endedAt: timeFromMs(m['endedAt']),
    activeSeconds: (m['activeSeconds'] as num? ?? 0).toInt(),
    outcome: m['outcome'] as String?,
    skipped: m['skipped'] == true,
    ignoredCount: (m['ignoredCount'] as num? ?? 0).toInt(),
  );
}
