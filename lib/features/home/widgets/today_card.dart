import 'package:material_ui/material_ui.dart';

import '../../../core/format/time_format.dart';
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
    final theme = Theme.of(context);
    final active = list?.fold(0, (sum, s) => sum + s.activeSeconds) ?? 0;
    final summary = switch (list) {
      null => '…',
      [] => 'Сессий пока не было',
      _ =>
        '${list.length} ${_sessionsWord(list.length)} · ${formatDuration(active)}',
    };
    return Card(
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.stretch,
        children: [
          ListTile(
            title: Text('Сегодня', style: theme.textTheme.titleMedium),
            subtitle: Text(summary),
            trailing: list == null || list.isEmpty
                ? null
                : TextButton(onPressed: onOpenAll, child: const Text('Все')),
          ),
          for (final s in (list ?? const <Session>[]).take(_shown))
            SessionTile(session: s),
        ],
      ),
    );
  }

  /// Russian plural: 1 сессия, 2 сессии, 5 сессий.
  static String _sessionsWord(int n) {
    final mod10 = n % 10;
    final mod100 = n % 100;
    if (mod10 == 1 && mod100 != 11) return 'сессия';
    if (mod10 >= 2 && mod10 <= 4 && (mod100 < 12 || mod100 > 14)) {
      return 'сессии';
    }
    return 'сессий';
  }
}
