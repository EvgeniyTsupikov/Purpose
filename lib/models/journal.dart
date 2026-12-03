/// Сессия (ТЗ, раздел 6). Источник — нативная БД через канал.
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

  /// `done` | `distracted` | `kicked` | `left`; null — сессия идёт.
  final String? outcome;
  final bool skipped;
  final int ignoredCount;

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
    startedAt: _time(m['startedAt'])!,
    endedAt: _time(m['endedAt']),
    activeSeconds: (m['activeSeconds'] as num? ?? 0).toInt(),
    outcome: m['outcome'] as String?,
    skipped: m['skipped'] == true,
    ignoredCount: (m['ignoredCount'] as num? ?? 0).toInt(),
  );
}

/// Запись ленты событий.
class JournalEvent {
  const JournalEvent({
    required this.at,
    required this.type,
    this.appPackage,
    this.appName,
    this.sessionId,
    this.details,
  });

  final DateTime at;
  final String type;
  final String? appPackage;
  final String? appName;
  final String? sessionId;
  final String? details;

  factory JournalEvent.fromMap(Map<Object?, Object?> m) => JournalEvent(
    at: _time(m['at'])!,
    type: m['type'] as String,
    appPackage: m['appPackage'] as String?,
    appName: m['appName'] as String?,
    sessionId: m['sessionId'] as String?,
    details: m['details'] as String?,
  );
}

DateTime? _time(Object? ms) => ms == null
    ? null
    : DateTime.fromMillisecondsSinceEpoch((ms as num).toInt());
