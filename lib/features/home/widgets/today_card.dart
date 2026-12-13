import 'package:material_ui/material_ui.dart';

import '../../../core/format/time_format.dart';
import '../../../core/l10n/l10n.dart';
import '../../journal/models/session.dart';
import '../../journal/widgets/session_tile.dart';

/// Today's sessions: a summary line and the latest few.
class TodayCard extends StatelessWidget {
  const TodayCard({super.key, required this.sessions, required this.onOpenAll});

  /// Sessions started today, newest first; null — still loading.
  final List<Session>? sessions;
  final VoidCallback onOpenAll;

  static const _shown = 3;

  @override
  Widget build(BuildContext context) {
    final list = sessions;
    final l10n = context.l10n;
    final theme = Theme.of(context);
    final active = list?.fold(0, (sum, s) => sum + s.activeSeconds) ?? 0;
    final summary = switch (list) {
      null => '…',
      [] => l10n.todayNone,
      _ => l10n.todaySessions(list.length, formatDuration(l10n, active)),
    };
    return Card(
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.stretch,
        children: [
          ListTile(
            title: Text(l10n.todayTitle, style: theme.textTheme.titleMedium),
            subtitle: Text(summary),
            trailing: list == null || list.isEmpty
                ? null
                : TextButton(onPressed: onOpenAll, child: Text(l10n.todayAll)),
          ),
          for (final s in (list ?? const <Session>[]).take(_shown))
            SessionTile(session: s),
        ],
      ),
    );
  }
}
