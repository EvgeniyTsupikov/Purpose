import 'package:flutter/services.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:purpose/core/native/purpose_channel.dart';

const _channel = MethodChannel(PurposeChannel.channelName);

/// Answers the native channel like the Kotlin side would.
/// [enabled] — whether the accessibility service is on.
/// Returns the list the calls are recorded into.
/// [running] — whether it is actually started (defaults to [enabled]).
/// [purposeEnabled] — the master switch; `setPurposeEnabled` changes it.
/// [language] — the stored interface language; null — first launch.
List<MethodCall> fakeNative({
  required bool enabled,
  bool? running,
  bool purposeEnabled = true,
  String? language = 'ru',
}) {
  final calls = <MethodCall>[];
  var switchOn = purposeEnabled;
  var settings = settingsMap();
  var chosenLanguage = language;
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
          'getLanguage' => chosenLanguage,
          'setLanguage' => () {
            chosenLanguage = (call.arguments as Map)['code'] as String;
            return true;
          }(),
          'openApp' => true,
          'openBatterySettings' => true,
          'shareExport' => null,
          'saveExport' => true,
          'importFile' => {
            'imported': 3,
            'skipped': 1,
            'settingsApplied': true,
          },
          'getSettings' => {
            ...settings,
            'enabled': switchOn,
            'tracked': [
              for (final p in settings['trackedPackages']! as List<Object?>)
                {'packageName': p, 'appName': _names[p] ?? p},
            ],
          },
          'setSettings' => () {
            settings = Map.of((call.arguments as Map).cast<String, Object?>());
            return true;
          }(),
          'listLaunchableApps' => [
            for (final e in _names.entries)
              {'packageName': e.key, 'appName': e.value},
          ],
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

const _names = {
  'com.instagram.android': 'Instagram',
  'com.google.android.youtube': 'YouTube',
  'org.telegram.messenger': 'Telegram',
};

/// Settings as Kotlin sends them (without `enabled` and `tracked`).
Map<String, Object?> settingsMap() => {
  'trackedPackages': ['com.instagram.android', 'com.google.android.youtube'],
  'entryMinutes': [5, 15, 30],
  'extensionMinutes': [1, 5],
  'skipEnabled': true,
  'skipMinutes': 15,
  'pauseThresholdMinutes': 5,
  'ignoreRepeatMinutes': 1,
  'ignoresBeforeKick': 2,
};
