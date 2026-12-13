import 'package:flutter/services.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:material_ui/material_ui.dart';
import 'package:purpose/core/native/purpose_channel.dart';
import 'package:purpose/features/settings/settings_page.dart';

import '../../support/fake_native.dart';
import '../../support/test_app.dart';

void main() {
  Future<void> pumpPage(WidgetTester tester) async {
    await tester.pumpWidget(testApp(SettingsPage(channel: PurposeChannel())));
    await tester.pumpAndSettle();
  }

  Map<Object?, Object?> lastSaved(List<MethodCall> calls) =>
      calls.lastWhere((c) => c.method == 'setSettings').arguments
          as Map<Object?, Object?>;

  testWidgets('shows the current settings', (tester) async {
    fakeNative(enabled: true);
    await pumpPage(tester);
    expect(find.text('Instagram, YouTube'), findsOneWidget);
    expect(find.text('5 мин, 15 мин, 30 мин'), findsOneWidget);
    expect(find.text('+1 мин, +5 мин'), findsOneWidget);
  });

  testWidgets('edits the Entry screen minutes', (tester) async {
    final calls = fakeNative(enabled: true);
    await pumpPage(tester);
    await tester.tap(find.text('Время на экране «Вход»'));
    await tester.pumpAndSettle();
    await tester.enterText(find.byKey(const Key('valueField')), '10, 20');
    await tester.tap(find.text('Сохранить'));
    await tester.pumpAndSettle();
    expect(lastSaved(calls)['entryMinutes'], [10, 20]);
    expect(find.text('10 мин, 20 мин'), findsOneWidget);
  });

  testWidgets('refuses wrong minutes without saving', (tester) async {
    final calls = fakeNative(enabled: true);
    await pumpPage(tester);
    await tester.tap(find.text('Время на экране «Вход»'));
    await tester.pumpAndSettle();
    await tester.enterText(find.byKey(const Key('valueField')), '0, abc');
    await tester.tap(find.text('Сохранить'));
    await tester.pumpAndSettle();
    expect(calls.where((c) => c.method == 'setSettings'), isEmpty);
    expect(find.textContaining('через запятую'), findsWidgets);
  });

  testWidgets('switches the Skip button off', (tester) async {
    final calls = fakeNative(enabled: true);
    await pumpPage(tester);
    await tester.tap(find.text('Кнопка «Пропустить»'));
    await tester.pumpAndSettle();
    expect(lastSaved(calls)['skipEnabled'], false);
  });

  testWidgets('edits the pause threshold', (tester) async {
    final calls = fakeNative(enabled: true);
    await pumpPage(tester);
    await tester.tap(find.text('Порог паузы'));
    await tester.pumpAndSettle();
    await tester.enterText(find.byKey(const Key('valueField')), '10');
    await tester.tap(find.text('Сохранить'));
    await tester.pumpAndSettle();
    expect(lastSaved(calls)['pauseThresholdMinutes'], 10);
  });

  testWidgets('opens the battery settings', (tester) async {
    final calls = fakeNative(enabled: true);
    await pumpPage(tester);
    await tester.scrollUntilVisible(find.text('Батарея'), 200);
    await tester.ensureVisible(find.text('Батарея'));
    await tester.pumpAndSettle();
    await tester.tap(find.text('Батарея'));
    await tester.pumpAndSettle();
    expect(calls.map((c) => c.method), contains('openBatterySettings'));
  });

  testWidgets('picks tracked apps', (tester) async {
    final calls = fakeNative(enabled: true);
    await pumpPage(tester);
    await tester.tap(find.text('Отслеживаемые приложения'));
    await tester.pumpAndSettle();
    expect(find.text('Telegram'), findsOneWidget);
    await tester.tap(find.text('Telegram'));
    await tester.pumpAndSettle();
    await tester.tap(find.text('YouTube'));
    await tester.pumpAndSettle();
    expect(lastSaved(calls)['trackedPackages'], [
      'com.instagram.android',
      'org.telegram.messenger',
    ]);
    await tester.tap(
      find.byType(BackButton),
    ); // pageBack looks for the English tooltip
    await tester.pumpAndSettle();
    expect(find.text('Instagram, Telegram'), findsOneWidget);
  });

  testWidgets('the app picker filters by name', (tester) async {
    fakeNative(enabled: true);
    await pumpPage(tester);
    await tester.tap(find.text('Отслеживаемые приложения'));
    await tester.pumpAndSettle();
    await tester.enterText(find.byType(TextField), 'tele');
    await tester.pumpAndSettle();
    expect(find.text('Telegram'), findsOneWidget);
    expect(find.text('Instagram'), findsNothing);
  });
}
