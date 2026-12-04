import 'package:flutter_test/flutter_test.dart';
import 'package:purpose/features/journal/models/session.dart';

import '../../support/fake_native.dart';

void main() {
  test('Session.fromMap reads the channel format', () {
    final s = Session.fromMap(sessionMap(outcome: 'done', extensions: [1, 5]));
    expect(s.intent, 'Ответить Ане');
    expect(s.outcome, 'done');
    expect(s.endedAt, isNull);
    expect(s.totalPlannedMinutes, 11);
  });
}
