import '../../../core/format/time_format.dart';

/// An entry of the event feed. Types: Kotlin `journal/EventType.kt`.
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

  /// Short user-facing note written by Kotlin (Russian).
  final String? details;

  factory JournalEvent.fromMap(Map<Object?, Object?> m) => JournalEvent(
    at: timeFromMs(m['at'])!,
    type: m['type'] as String,
    appPackage: m['appPackage'] as String?,
    appName: m['appName'] as String?,
    sessionId: m['sessionId'] as String?,
    details: m['details'] as String?,
  );
}
