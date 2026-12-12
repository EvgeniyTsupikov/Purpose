import 'package:flutter/services.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:purpose/core/native/purpose_channel.dart';

const _channel = MethodChannel(PurposeChannel.channelName);

/// Answers the native channel like the Kotlin side would.
/// [enabled] — whether the accessibility service is on.
/// Returns the list the calls are recorded into.
/// [running] — whether it is actually started (defaults to [enabled]).
/// [purposeEnabled] — the master switch; `setPurposeEnabled` changes it.
List<MethodCall> fakeNative({
  required bool enabled,
  bool? running,
  bool purposeEnabled = true,
}) {
  final calls = <MethodCall>[];
  var switchOn = purposeEnabled;
  TestDefaultBinaryMessengerBinding.instance.defaultBinaryMessenger
      .setMockMethodCallHandler(_channel, (call) async {
        calls.add(call);
        return switch (call.method) {
          'getStatus' => {
            'accessibilityEnabled': enabled,
            'serviceRunning': running ?? enabled,
            'purposeEnabled': switchOn,
            'versionName': '0.1.0',
            'versionCode': 42,
          },
          'getSessions' => [sessionMap()],
          'getEvents' => [
            {
              'at': DateTime.now().millisecondsSinceEpoch,
              'type': 'session_started',
              'appPackage': 'com.instagram.android',
              'appName': 'Instagram',
              'sessionId': 's1',
              'details': '5 мин',
            },
          ],
          'getDebugLog' => ['12:00:00.000 [event] com.instagram.android / X'],
          'openApp' => true,
          'setPurposeEnabled' => () {
            switchOn = (call.arguments as Map)['enabled'] as bool;
            return null;
          }(),
          _ => null,
        };
      });
  addTearDown(
    () => TestDefaultBinaryMessengerBinding.instance.defaultBinaryMessenger
        .setMockMethodCallHandler(_channel, null),
  );
  return calls;
}

/// A session as Kotlin sends it.
Map<String, Object?> sessionMap({
  String? outcome,
  List<int> extensions = const [],
}) => {
  'id': 's1',
  'appPackage': 'com.instagram.android',
  'appName': 'Instagram',
  'intent': 'Ответить Ане',
  'plannedMinutes': 5,
  'extensions': extensions,
  'startedAt': DateTime.now().millisecondsSinceEpoch,
  'endedAt': null,
  'activeSeconds': 42,
  'outcome': outcome,
  'skipped': false,
  'ignoredCount': 0,
};
