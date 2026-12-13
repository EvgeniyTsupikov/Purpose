import '../../core/native/purpose_channel.dart';
import 'models/journal_event.dart';
import 'models/session.dart';

/// Channel methods used by the journal.
class JournalApi {
  const JournalApi(this._channel);

  final PurposeChannel _channel;

  /// Session journal, newest first. [since] — only sessions started at or after it.
  Future<List<Session>> getSessions({int limit = 200, DateTime? since}) async =>
      [
        for (final m in await _channel.callList<Object?>('getSessions', {
          'limit': limit,
          'since': ?since?.millisecondsSinceEpoch,
        }))
          Session.fromMap(m as Map<Object?, Object?>),
      ];

  /// Event feed, newest first.
  Future<List<JournalEvent>> getEvents({int limit = 500}) async => [
    for (final m in await _channel.callList<Object?>('getEvents', {
      'limit': limit,
    }))
      JournalEvent.fromMap(m as Map<Object?, Object?>),
  ];
}
