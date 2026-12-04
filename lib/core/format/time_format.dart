import 'package:material_ui/material_ui.dart';

// User-facing formats, hence Russian.

String _two(int n) => n.toString().padLeft(2, '0');

/// `14:05`.
String formatTime(DateTime t) => '${_two(t.hour)}:${_two(t.minute)}';

/// `сегодня 14:05`, `вчера 23:10` or `03.12 14:05`.
String formatDateTime(DateTime t, {DateTime? now}) {
  final today = DateUtils.dateOnly(now ?? DateTime.now());
  final day = DateUtils.dateOnly(t);
  final prefix = switch (today.difference(day).inDays) {
    0 => 'сегодня',
    1 => 'вчера',
    _ => '${_two(t.day)}.${_two(t.month)}',
  };
  return '$prefix ${formatTime(t)}';
}

/// `45 с`, `12 мин`, `1 ч 05 мин`.
String formatDuration(int seconds) {
  if (seconds < 60) return '$seconds с';
  final minutes = seconds ~/ 60;
  if (minutes < 60) return '$minutes мин';
  return '${minutes ~/ 60} ч ${_two(minutes % 60)} мин';
}

/// Epoch milliseconds from the channel → local time.
DateTime? timeFromMs(Object? ms) => ms == null
    ? null
    : DateTime.fromMillisecondsSinceEpoch((ms as num).toInt());
