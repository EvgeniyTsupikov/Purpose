import 'package:material_ui/material_ui.dart';

import '../../../core/format/time_format.dart';
import '../../../core/l10n/l10n.dart';
import '../journal_labels.dart';
import '../models/session.dart';

/// One session: task, app, time span, plan vs. actual, outcome chip.
class SessionTile extends StatelessWidget {
  const SessionTile({super.key, required this.session});

  final Session session;

  @override
  Widget build(BuildContext context) {
    final s = session;
    final l10n = context.l10n;
    final (label, color) = outcomeLabel(l10n, s.outcome, Theme.of(context));
    final planned = s.totalPlannedMinutes;
    final period = s.endedAt == null
        ? formatDateTime(l10n, s.startedAt)
        : '${formatDateTime(l10n, s.startedAt)} – ${formatTime(s.endedAt!)}';
    return ListTile(
      title: Text(
        s.intent,
        style: s.skipped ? const TextStyle(fontStyle: FontStyle.italic) : null,
      ),
      subtitle: Text(
        '${s.appName} · $period\n'
        '${planned == 0 ? l10n.sessionTest : l10n.sessionPlan(planned)} · '
        '${l10n.sessionActual(formatDuration(l10n, s.activeSeconds))}'
        '${s.skipped ? ' · ${l10n.sessionSkipped}' : ''}',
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
