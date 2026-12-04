import 'package:material_ui/material_ui.dart';

import '../../../core/format/time_format.dart';
import '../journal_labels.dart';
import '../models/session.dart';

/// One session: task, app, time span, plan vs. actual, outcome chip.
class SessionTile extends StatelessWidget {
  const SessionTile({super.key, required this.session});

  final Session session;

  @override
  Widget build(BuildContext context) {
    final s = session;
    final (label, color) = outcomeLabel(s.outcome, Theme.of(context));
    final planned = s.totalPlannedMinutes;
    final period = s.endedAt == null
        ? formatDateTime(s.startedAt)
        : '${formatDateTime(s.startedAt)} – ${formatTime(s.endedAt!)}';
    return ListTile(
      title: Text(
        s.intent,
        style: s.skipped ? const TextStyle(fontStyle: FontStyle.italic) : null,
      ),
      subtitle: Text(
        '${s.appName} · $period\n'
        '${planned == 0 ? 'тест 5 с' : 'план $planned мин'} · '
        'факт ${formatDuration(s.activeSeconds)}'
        '${s.skipped ? ' · пропущено' : ''}',
      ),
      isThreeLine: true,
      trailing: Chip(
        label: Text(label),
        backgroundColor: color.withValues(alpha: 0.15),
        side: BorderSide.none,
      ),
    );
  }
}
