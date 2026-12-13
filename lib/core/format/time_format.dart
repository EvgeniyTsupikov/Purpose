import 'package:material_ui/material_ui.dart';

import '../l10n/l10n.dart';

// Texts come from the localization files (lib/l10n); dates and times follow them.

String _two(int n) => n.toString().padLeft(2, '0');

/// `14:05`.
String formatTime(DateTime t) => '${_two(t.hour)}:${_two(t.minute)}';

/// `today 14:05`, `yesterday 23:10` or `03.12 14:05` (words in the app language).
String formatDateTime(AppLocalizations l10n, DateTime t, {DateTime? now}) {
  final today = DateUtils.dateOnly(now ?? DateTime.now());
  final day = DateUtils.dateOnly(t);
  final prefix = switch (today.difference(day).inDays) {
    0 => l10n.dateToday,
    1 => l10n.dateYesterday,
    _ => '${_two(t.day)}.${_two(t.month)}',
  };
  return '$prefix ${formatTime(t)}';
}

/// `45 s`, `12 min`, `1 h 05 min` (units in the app language).
String formatDuration(AppLocalizations l10n, int seconds) {
  if (seconds < 60) return l10n.durationSeconds(seconds);
  final minutes = seconds ~/ 60;
  if (minutes < 60) return l10n.durationMinutes(minutes);
  return l10n.durationHoursMinutes(minutes ~/ 60, _two(minutes % 60));
}

/// Epoch milliseconds from the channel → local time.
DateTime? timeFromMs(Object? ms) => ms == null
    ? null
    : DateTime.fromMillisecondsSinceEpoch((ms as num).toInt());
