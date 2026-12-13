import 'package:flutter_test/flutter_test.dart';
import 'package:purpose/app.dart';
import 'package:purpose/core/native/purpose_channel.dart';

import '../../support/fake_native.dart';

void main() {
  testWidgets('first launch asks for a language, then opens the home screen', (
    tester,
  ) async {
    final calls = fakeNative(enabled: true, language: null);
    await tester.pumpWidget(PurposeApp(channel: PurposeChannel()));
    await tester.pumpAndSettle();

    for (final name in ['Русский', 'English', 'Українська', 'Deutsch']) {
      expect(find.text(name), findsOneWidget);
    }
    expect(find.text('Instagram öffnen'), findsNothing);

    await tester.tap(find.text('Deutsch'));
    await tester.pumpAndSettle();

    final set = calls.firstWhere((c) => c.method == 'setLanguage');
    expect((set.arguments as Map)['code'], 'de');
    // Home screen, now in German.
    expect(find.text('Einstellungen'), findsOneWidget);
    expect(find.text('Journal'), findsWidgets);
  });

  testWidgets('a stored language skips the question', (tester) async {
    fakeNative(enabled: true, language: 'en');
    await tester.pumpWidget(PurposeApp(channel: PurposeChannel()));
    await tester.pumpAndSettle();
    expect(find.text('Choose a language'), findsNothing);
    expect(find.text('Settings'), findsOneWidget);
    expect(find.text('Open Instagram'), findsOneWidget);
  });

  testWidgets('the language can be changed in the settings', (tester) async {
    final calls = fakeNative(enabled: true, language: 'ru');
    await tester.pumpWidget(PurposeApp(channel: PurposeChannel()));
    await tester.pumpAndSettle();

    await tester.tap(find.text('Настройки'));
    await tester.pumpAndSettle();
    expect(
      find.text('Русский'),
      findsOneWidget,
    ); // current language under «Язык»
    await tester.tap(find.text('Язык'));
    await tester.pumpAndSettle();
    await tester.tap(find.text('Українська'));
    await tester.pumpAndSettle();

    final set = calls.lastWhere((c) => c.method == 'setLanguage');
    expect((set.arguments as Map)['code'], 'uk');
    // Back on the settings page, already in Ukrainian.
    expect(find.text('Налаштування'), findsOneWidget);
    expect(find.text('Українська'), findsOneWidget);
  });
}
