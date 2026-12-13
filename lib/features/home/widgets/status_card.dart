import 'package:material_ui/material_ui.dart';

import '../../../core/l10n/l10n.dart';
import '../service_status.dart';

/// Whether Purpose works, with a one-line hint.
class StatusCard extends StatelessWidget {
  const StatusCard({super.key, required this.status, this.error});

  /// null — still loading.
  final ServiceStatus? status;
  final String? error;

  @override
  Widget build(BuildContext context) {
    final status = this.status;
    final ok =
        status != null && status.active && !status.stuck && !status.paused;
    final l10n = context.l10n;
    final (title, hint) = switch (status) {
      null => ('Purpose', l10n.statusChecking),
      ServiceStatus(stuck: true) => (
        l10n.statusStuckTitle,
        l10n.statusStuckHint,
      ),
      ServiceStatus(paused: true) => (
        l10n.statusPausedTitle,
        l10n.statusPausedHint,
      ),
      ServiceStatus(active: true) => (l10n.statusOkTitle, l10n.statusOkHint),
      _ => (l10n.statusOffTitle, l10n.statusOffHint),
    };
    return Card(
      child: ListTile(
        leading: Icon(
          ok
              ? Icons.check_circle
              : status?.paused ?? false
              ? Icons.pause_circle_outline
              : Icons.error_outline,
          color: ok
              ? Colors.green
              : status?.paused ?? false
              ? Colors.orange
              : Theme.of(context).colorScheme.error,
          size: 32,
        ),
        title: Text(title),
        subtitle: Text(error ?? hint),
      ),
    );
  }
}
