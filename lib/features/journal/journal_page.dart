import 'package:material_ui/material_ui.dart';

import '../../core/l10n/l10n.dart';
import '../../core/native/purpose_channel.dart';
import 'journal_api.dart';
import 'models/journal_event.dart';
import 'models/session.dart';
import 'widgets/event_tile.dart';
import 'widgets/reloadable_list.dart';
import 'widgets/session_tile.dart';

/// Journal: sessions (outcomes) and the event feed (timeline).
class JournalPage extends StatelessWidget {
  const JournalPage({super.key, required this.channel});

  final PurposeChannel channel;

  @override
  Widget build(BuildContext context) {
    final api = JournalApi(channel);
    return DefaultTabController(
      length: 2,
      child: Scaffold(
        appBar: AppBar(
          title: Text(context.l10n.journalTitle),
          bottom: TabBar(
            tabs: [
              Tab(text: context.l10n.journalTabSessions),
              Tab(text: context.l10n.journalTabEvents),
            ],
          ),
        ),
        body: TabBarView(
          children: [
            ReloadableList<Session>(
              load: api.getSessions,
              emptyText: context.l10n.journalEmptySessions,
              itemBuilder: (_, s) => SessionTile(session: s),
            ),
            ReloadableList<JournalEvent>(
              load: api.getEvents,
              emptyText: context.l10n.journalEmptyEvents,
              itemBuilder: (_, e) => EventTile(event: e),
            ),
          ],
        ),
      ),
    );
  }
}
