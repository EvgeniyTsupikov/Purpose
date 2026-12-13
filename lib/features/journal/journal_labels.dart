import 'package:material_ui/material_ui.dart';

import 'models/journal_event.dart';

// User-facing labels, hence Russian.

/// Text and color of a session outcome.
(String, Color) outcomeLabel(String? outcome, ThemeData theme) =>
    switch (outcome) {
      null => ('идёт', theme.colorScheme.primary),
      'done' => ('сделал', Colors.green),
      'distracted' => ('залип', Colors.orange),
      'kicked' => ('выкинуло', theme.colorScheme.error),
      'left' => ('ушёл', theme.colorScheme.outline),
      _ => (outcome, theme.colorScheme.outline),
    };

/// Icon and text of a feed event. Types: Kotlin `journal/EventType.kt`.
(IconData, String) eventLabel(JournalEvent e) => switch (e.type) {
  'service_on' => (Icons.power_settings_new, 'Служба включена'),
  'service_off' => (Icons.power_off, 'Служба остановлена'),
  'purpose_on' => (Icons.toggle_on, 'Purpose включён'),
  'purpose_off' => (Icons.toggle_off, 'Purpose выключен'),
  'why_shown' => (Icons.help_outline, 'Экран «Вход»'),
  'why_back' => (Icons.home_outlined, '«Назад» — на рабочий стол'),
  'session_started' => (Icons.play_arrow, 'Начал сессию'),
  'session_skipped' => (Icons.skip_next, 'Пропустил «Вход»'),
  'session_test' => (Icons.science_outlined, 'Тест (5 секунд)'),
  'check_shown' => (Icons.alarm, 'Экран «Проверка»'),
  'extended' => (Icons.more_time, 'Нужно ещё'),
  'check_ignored' => (Icons.notifications_paused, 'Проигнорировал «Проверку»'),
  'app_left' => (Icons.pause, 'Вышел из приложения'),
  'app_returned' => (Icons.replay, 'Вернулся'),
  'session_ended' => (Icons.stop, 'Сессия закрыта'),
  'session_reset' => (Icons.restart_alt, 'Сессия сброшена'),
  'data_imported' => (Icons.file_download_done, 'Импорт данных'),
  _ => (Icons.circle_outlined, e.type),
};
