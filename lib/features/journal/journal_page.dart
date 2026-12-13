import 'package:material_ui/material_ui.dart';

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
          title: const Text('Журнал'),
          bottom: const TabBar(
            tabs: [
              Tab(text: 'Сессии'),
              Tab(text: 'События'),
            ],
          ),
        ),
        body: TabBarView(
          children: [
            ReloadableList<Session>(
              load: api.getSessions,
              emptyText: 'Сессий пока нет. Открой Instagram или YouTube и ответь на экране «Вход».',
              itemBuilder: (_, s) => SessionTile(session: s),
            ),
            ReloadableList<JournalEvent>(
              load: api.getEvents,
              emptyText: 'Событий пока нет.',
              itemBuilder: (_, e) => EventTile(event: e),
            ),
          ],
        ),
      ),
    );
  }
}
