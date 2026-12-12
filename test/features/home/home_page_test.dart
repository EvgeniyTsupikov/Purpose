import 'package:flutter_test/flutter_test.dart';
import 'package:material_ui/material_ui.dart';
import 'package:purpose/app.dart';
import 'package:purpose/core/native/purpose_channel.dart';

import '../../support/fake_native.dart';

void main() {
  Future<void> pumpApp(WidgetTester tester) async {
    await tester.pumpWidget(PurposeApp(channel: PurposeChannel()));
    await tester.pumpAndSettle();
  }

  testWidgets('shows that the service is off', (tester) async {
    fakeNative(enabled: false);
    await pumpApp(tester);
    expect(find.text('Служба выключена'), findsOneWidget);
    expect(find.text('Открыть Instagram'), findsNothing);
  });

  testWidgets('"Включить Purpose" opens the service settings', (tester) async {
    final calls = fakeNative(enabled: false);
    await pumpApp(tester);
    await tester.tap(find.text('Включить Purpose'));
    await tester.pumpAndSettle();
    expect(calls.map((c) => c.method), contains('openAccessibilitySettings'));
  });

  testWidgets('enabled but not running is shown as stuck', (tester) async {
    fakeNative(enabled: true, running: false);
    await pumpApp(tester);
    expect(find.text('Служба не запущена'), findsOneWidget);
    expect(find.text('Настройки службы'), findsOneWidget);
  });

  testWidgets('shows that the service works, with the version', (tester) async {
    fakeNative(enabled: true);
    await pumpApp(tester);
    expect(find.text('Purpose работает'), findsOneWidget);
    expect(find.text('Открыть Instagram'), findsOneWidget);
    final version = find.text('Версия 0.1.0 (сборка 42, local)');
    await tester.scrollUntilVisible(version, 200);
    expect(version, findsOneWidget);
  });

  testWidgets('"Open Instagram" opens it with a session reset', (tester) async {
    final calls = fakeNative(enabled: true);
    await pumpApp(tester);
    await tester.tap(find.text('Открыть Instagram'));
    await tester.pumpAndSettle();
    final open = calls.singleWhere((c) => c.method == 'openApp');
    expect(open.arguments, {
      'packageName': 'com.instagram.android',
      'resetSession': true,
    });
  });

  testWidgets('the switch turns Purpose off', (tester) async {
    final calls = fakeNative(enabled: true);
    await pumpApp(tester);
    await tester.tap(find.byKey(const Key('purposeSwitch')));
    await tester.pumpAndSettle();
    final set = calls.singleWhere((c) => c.method == 'setPurposeEnabled');
    expect(set.arguments, {'enabled': false});
    expect(find.text('Purpose выключен'), findsOneWidget);
    expect(find.text('Открыть Instagram'), findsNothing);
  });

  testWidgets('the switch turns Purpose back on', (tester) async {
    final calls = fakeNative(enabled: true, purposeEnabled: false);
    await pumpApp(tester);
    expect(find.text('Purpose выключен'), findsOneWidget);
    await tester.tap(find.byKey(const Key('purposeSwitch')));
    await tester.pumpAndSettle();
    final set = calls.singleWhere((c) => c.method == 'setPurposeEnabled');
    expect(set.arguments, {'enabled': true});
    expect(find.text('Purpose работает'), findsOneWidget);
  });
}
