import 'package:flutter_test/flutter_test.dart';
import 'package:purpose/core/format/time_format.dart';

void main() {
  test('formatDuration', () {
    expect(formatDuration(42), '42 с');
    expect(formatDuration(12 * 60 + 5), '12 мин');
    expect(formatDuration(65 * 60), '1 ч 05 мин');
  });

  test('formatDateTime', () {
    final now = DateTime(2026, 12, 3, 23, 0);
    expect(
      formatDateTime(DateTime(2026, 12, 3, 9, 5), now: now),
      'сегодня 09:05',
    );
    expect(
      formatDateTime(DateTime(2026, 12, 2, 22, 30), now: now),
      'вчера 22:30',
    );
    expect(
      formatDateTime(DateTime(2026, 11, 28, 8, 0), now: now),
      '28.11 08:00',
    );
  });

  test('timeFromMs', () {
    expect(timeFromMs(null), isNull);
    expect(timeFromMs(0), DateTime.fromMillisecondsSinceEpoch(0));
  });
}
