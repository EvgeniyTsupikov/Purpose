import 'package:flutter/services.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:material_ui/material_ui.dart';
import 'package:purpose/core/native/purpose_channel.dart';
import 'package:purpose/features/export/widgets/data_section.dart';

import '../../support/fake_native.dart';
import '../../support/test_app.dart';

void main() {
  Future<void> pump(WidgetTester tester, {VoidCallback? onImported}) async {
    await tester.pumpWidget(
      testApp(
        Scaffold(
          body: DataSection(channel: PurposeChannel(), onImported: onImported),
        ),
      ),
    );
  }

  testWidgets('share calls the channel', (tester) async {
    final calls = fakeNative(enabled: true);
    await pump(tester);
    await tester.tap(find.text('Поделиться журналом'));
    await tester.pumpAndSettle();
    expect(calls.map((c) => c.method), contains('shareExport'));
  });

  testWidgets('save reports the saved file', (tester) async {
    fakeNative(enabled: true);
    await pump(tester);
    await tester.tap(find.text('Сохранить в файл'));
    await tester.pumpAndSettle();
    expect(find.text('Файл сохранён'), findsOneWidget);
  });

  testWidgets('import reports counts and refreshes', (tester) async {
    fakeNative(enabled: true);
    var refreshed = false;
    await pump(tester, onImported: () => refreshed = true);
    await tester.tap(find.text('Импортировать из файла'));
    await tester.pumpAndSettle();
    expect(
      find.text('Добавлено 3, уже было 1. Настройки заменены'),
      findsOneWidget,
    );
    expect(refreshed, isTrue);
  });

  testWidgets('a refused file shows the reason', (tester) async {
    fakeNative(enabled: true);
    TestDefaultBinaryMessengerBinding.instance.defaultBinaryMessenger
        .setMockMethodCallHandler(
          const MethodChannel(PurposeChannel.channelName),
          (call) async => throw PlatformException(
            code: 'import',
            message: 'Это не файл экспорта Purpose',
          ),
        );
    await pump(tester);
    await tester.tap(find.text('Импортировать из файла'));
    await tester.pumpAndSettle();
    expect(find.text('Это не файл экспорта Purpose'), findsOneWidget);
  });
}
