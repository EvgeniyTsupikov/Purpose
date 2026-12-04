import 'package:flutter/services.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:purpose/main.dart';
import 'package:purpose/native/purpose_channel.dart';

void main() {
  TestWidgetsFlutterBinding.ensureInitialized();
  const channel = MethodChannel(PurposeChannel.channelName);

  void mockStatus({required bool enabled}) {
    TestDefaultBinaryMessengerBinding.instance.defaultBinaryMessenger
        .setMockMethodCallHandler(channel, (call) async {
          if (call.method == 'getStatus') {
            return {
              'accessibilityEnabled': enabled,
              'serviceRunning': enabled,
              'versionName': '0.1.0',
              'versionCode': 42,
            };
          }
          if (call.method == 'getSessions') {
            return [
              {
                'id': 's1',
                'appPackage': 'com.instagram.android',
                'appName': 'Instagram',
                'intent': 'Ответить Ане',
                'plannedMinutes': 5,
                'extensions': <int>[],
                'startedAt': DateTime.now().millisecondsSinceEpoch,
                'endedAt': null,
                'activeSeconds': 42,
                'outcome': null,
                'skipped': false,
                'ignoredCount': 0,
              },
            ];
          }
          if (call.method == 'getEvents') {
            return [
              {
                'at': DateTime.now().millisecondsSinceEpoch,
                'type': 'session_started',
                'appPackage': 'com.instagram.android',
                'appName': 'Instagram',
                'sessionId': 's1',
                'details': '5 мин',
              },
            ];
          }
          if (call.method == 'getDebugLog') {
            return ['12:00:00.000 [event] com.instagram.android / X'];
          }
          return null;
        });
  }

  tearDown(() {
    TestDefaultBinaryMessengerBinding.instance.defaultBinaryMessenger
        .setMockMethodCallHandler(channel, null);
  });

  testWidgets('показывает, что служба выключена', (tester) async {
    mockStatus(enabled: false);
    await tester.pumpWidget(PurposeApp(channel: PurposeChannel()));
    await tester.pumpAndSettle();
    expect(find.text('Служба выключена'), findsOneWidget);
  });

  testWidgets('показывает, что служба работает', (tester) async {
    mockStatus(enabled: true);
    await tester.pumpWidget(PurposeApp(channel: PurposeChannel()));
    await tester.pumpAndSettle();
    expect(find.text('Purpose работает'), findsOneWidget);
    expect(find.text('Открыть Instagram'), findsOneWidget);
    final version = find.text('Версия 0.1.0 (сборка 42, local)');
    await tester.scrollUntilVisible(version, 200);
    expect(version, findsOneWidget);
  });

  testWidgets('без службы кнопки Instagram нет', (tester) async {
    mockStatus(enabled: false);
    await tester.pumpWidget(PurposeApp(channel: PurposeChannel()));
    await tester.pumpAndSettle();
    expect(find.text('Открыть Instagram'), findsNothing);
  });

  testWidgets('открывает журнал отладки', (tester) async {
    mockStatus(enabled: true);
    await tester.pumpWidget(PurposeApp(channel: PurposeChannel()));
    await tester.pumpAndSettle();
    await tester.tap(find.text('Журнал отладки'));
    await tester.pumpAndSettle();
    expect(find.textContaining('com.instagram.android'), findsOneWidget);
  });

  testWidgets('журнал: сессии и события', (tester) async {
    mockStatus(enabled: true);
    await tester.pumpWidget(PurposeApp(channel: PurposeChannel()));
    await tester.pumpAndSettle();
    await tester.tap(find.text('Журнал'));
    await tester.pumpAndSettle();
    expect(find.text('Ответить Ане'), findsOneWidget);
    expect(find.text('идёт'), findsOneWidget);
    await tester.tap(find.text('События'));
    await tester.pumpAndSettle();
    expect(find.text('Начал сессию'), findsOneWidget);
  });
}
