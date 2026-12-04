import '../../core/native/purpose_channel.dart';

/// Channel methods of the native debug log.
class DebugLogApi {
  const DebugLogApi(this._channel);

  final PurposeChannel _channel;

  /// Newest entries first.
  Future<List<String>> getEntries() => _channel.callList<String>('getDebugLog');

  Future<void> clear() => _channel.call<void>('clearDebugLog');
}
