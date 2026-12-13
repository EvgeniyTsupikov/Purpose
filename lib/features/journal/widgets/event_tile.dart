import 'package:material_ui/material_ui.dart';

import '../../../core/format/time_format.dart';
import '../../../core/l10n/l10n.dart';
import '../journal_labels.dart';
import '../models/journal_event.dart';

/// One feed event: icon, label, app and details, time.
class EventTile extends StatelessWidget {
  const EventTile({super.key, required this.event});

  final JournalEvent event;

  @override
  Widget build(BuildContext context) {
    final e = event;
    final l10n = context.l10n;
    final (icon, text) = eventLabel(l10n, e);
    final extra = [?e.appName, ?e.details].join(' · ');
    return ListTile(
      dense: true,
      leading: Icon(icon),
      title: Text(text),
      subtitle: extra.isEmpty ? null : Text(extra),
      trailing: Text(formatDateTime(l10n, e.at)),
    );
  }
}
