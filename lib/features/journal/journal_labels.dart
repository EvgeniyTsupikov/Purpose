import 'package:material_ui/material_ui.dart';

import '../../core/l10n/l10n.dart';
import 'models/journal_event.dart';

/// Text and color of a session outcome.
(String, Color) outcomeLabel(
  AppLocalizations l10n,
  String? outcome,
  ThemeData theme,
) => switch (outcome) {
  null => (l10n.outcomeRunning, theme.colorScheme.primary),
  'done' => (l10n.outcomeDone, Colors.green),
  'distracted' => (l10n.outcomeDistracted, Colors.orange),
  'kicked' => (l10n.outcomeKicked, theme.colorScheme.error),
  'left' => (l10n.outcomeLeft, theme.colorScheme.outline),
  _ => (outcome, theme.colorScheme.outline),
};

/// Icon and text of a feed event. Types: Kotlin `journal/EventType.kt`.
(IconData, String) eventLabel(AppLocalizations l10n, JournalEvent e) =>
    switch (e.type) {
      'service_on' => (Icons.power_settings_new, l10n.eventServiceOn),
      'service_off' => (Icons.power_off, l10n.eventServiceOff),
      'purpose_on' => (Icons.toggle_on, l10n.eventPurposeOn),
      'purpose_off' => (Icons.toggle_off, l10n.eventPurposeOff),
      'why_shown' => (Icons.help_outline, l10n.eventWhyShown),
      'why_back' => (Icons.home_outlined, l10n.eventWhyBack),
      'session_started' => (Icons.play_arrow, l10n.eventSessionStarted),
      'session_skipped' => (Icons.skip_next, l10n.eventSessionSkipped),
      'session_test' => (Icons.science_outlined, l10n.eventSessionTest),
      'check_shown' => (Icons.alarm, l10n.eventCheckShown),
      'extended' => (Icons.more_time, l10n.eventExtended),
      'check_ignored' => (Icons.notifications_paused, l10n.eventCheckIgnored),
      'app_left' => (Icons.pause, l10n.eventAppLeft),
      'app_returned' => (Icons.replay, l10n.eventAppReturned),
      'session_ended' => (Icons.stop, l10n.eventSessionEnded),
      'session_reset' => (Icons.restart_alt, l10n.eventSessionReset),
      'data_imported' => (Icons.file_download_done, l10n.eventDataImported),
      _ => (Icons.circle_outlined, e.type),
    };
