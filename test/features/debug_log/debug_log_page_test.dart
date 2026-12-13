import 'package:flutter_test/flutter_test.dart';
import 'package:purpose/app.dart';
import 'package:purpose/core/native/purpose_channel.dart';

import '../../support/fake_native.dart';

void main() {
  testWidgets('opens the debug log', (tester) async {
    fakeNative(enabled: true);
    await tester.pumpWidget(PurposeApp(channel: PurposeChannel()));
    await tester.pumpAndSettle();
    final button = find.text('Журнал отладки');
    await tester.ensureVisible(button);
    await tester.pumpAndSettle();
    await tester.tap(button);
    await tester.pumpAndSettle();
    expect(find.textContaining('com.instagram.android'), findsOneWidget);
  });
}
