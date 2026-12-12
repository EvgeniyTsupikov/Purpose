import 'package:flutter_test/flutter_test.dart';
import 'package:purpose/app.dart';
import 'package:purpose/core/native/purpose_channel.dart';

import '../../support/fake_native.dart';

void main() {
  testWidgets('journal shows sessions and events', (tester) async {
    fakeNative(enabled: true);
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
