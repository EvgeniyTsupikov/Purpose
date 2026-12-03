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
            return {'accessibilityEnabled': enabled, 'serviceRunning': enabled};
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
}
