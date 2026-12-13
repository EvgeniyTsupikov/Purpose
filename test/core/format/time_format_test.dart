import 'package:flutter/widgets.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:purpose/core/format/time_format.dart';
import 'package:purpose/core/l10n/l10n.dart';

AppLocalizations l(String code) => lookupAppLocalizations(Locale(code));

void main() {
  test('formatDuration', () {
    final ru = l('ru');
    expect(formatDuration(ru, 42), '42 с');
    expect(formatDuration(ru, 12 * 60 + 5), '12 мин');
    expect(formatDuration(ru, 65 * 60), '1 ч 05 мин');
  });

  test('formatDuration in the other languages', () {
    expect(formatDuration(l('en'), 65 * 60), '1 h 05 min');
    expect(formatDuration(l('uk'), 12 * 60), '12 хв');
    expect(formatDuration(l('de'), 42), '42 s');
  });

  test('formatDateTime', () {
    final ru = l('ru');
    final now = DateTime(2026, 12, 3, 23, 0);
    expect(
      formatDateTime(ru, DateTime(2026, 12, 3, 9, 5), now: now),
      'сегодня 09:05',
    );
    expect(
      formatDateTime(ru, DateTime(2026, 12, 2, 22, 30), now: now),
      'вчера 22:30',
    );
    expect(
      formatDateTime(ru, DateTime(2026, 11, 28, 8, 0), now: now),
      '28.11 08:00',
    );
  });

  test('formatDateTime words follow the language', () {
    final now = DateTime(2026, 12, 3, 23, 0);
    final t = DateTime(2026, 12, 2, 22, 30);
    expect(formatDateTime(l('en'), t, now: now), 'yesterday 22:30');
    expect(formatDateTime(l('de'), t, now: now), 'gestern 22:30');
    expect(formatDateTime(l('uk'), t, now: now), 'вчора 22:30');
  });

  test('session plural forms', () {
    expect(l('ru').todaySessions(1, 'x'), '1 сессия · x');
    expect(l('ru').todaySessions(3, 'x'), '3 сессии · x');
    expect(l('ru').todaySessions(5, 'x'), '5 сессий · x');
    expect(l('ru').todaySessions(11, 'x'), '11 сессий · x');
    expect(l('ru').todaySessions(21, 'x'), '21 сессия · x');
    expect(l('uk').todaySessions(2, 'x'), '2 сесії · x');
    expect(l('uk').todaySessions(7, 'x'), '7 сесій · x');
    expect(l('en').todaySessions(1, 'x'), '1 session · x');
    expect(l('en').todaySessions(2, 'x'), '2 sessions · x');
    expect(l('de').todaySessions(2, 'x'), '2 Sitzungen · x');
  });

  test('timeFromMs', () {
    expect(timeFromMs(null), isNull);
    expect(timeFromMs(0), DateTime.fromMillisecondsSinceEpoch(0));
  });
}
