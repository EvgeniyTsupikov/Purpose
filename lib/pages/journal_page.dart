import 'package:material_ui/material_ui.dart';

import '../models/journal.dart';
import '../native/purpose_channel.dart';

/// Журнал: сессии (итоги) и лента событий (хронология).
class JournalPage extends StatelessWidget {
  const JournalPage({super.key, required this.channel});

  final PurposeChannel channel;

  @override
  Widget build(BuildContext context) {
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
            _SessionsTab(channel: channel),
            _EventsTab(channel: channel),
          ],
        ),
      ),
    );
  }
}

class _SessionsTab extends StatefulWidget {
  const _SessionsTab({required this.channel});

  final PurposeChannel channel;

  @override
  State<_SessionsTab> createState() => _SessionsTabState();
}

class _SessionsTabState extends State<_SessionsTab> {
  late Future<List<Session>> _future = widget.channel.getSessions();

  Future<void> _reload() async {
    final future = widget.channel.getSessions();
    setState(() => _future = future);
    await future;
  }

  @override
  Widget build(BuildContext context) {
    return _Loader<Session>(
      future: _future,
      onRefresh: _reload,
      empty: 'Сессий пока нет. Открой Instagram и ответь на экране «Вход».',
      itemBuilder: (context, s) => _SessionTile(session: s),
    );
  }
}

class _EventsTab extends StatefulWidget {
  const _EventsTab({required this.channel});

  final PurposeChannel channel;

  @override
  State<_EventsTab> createState() => _EventsTabState();
}

class _EventsTabState extends State<_EventsTab> {
  late Future<List<JournalEvent>> _future = widget.channel.getEvents();

  Future<void> _reload() async {
    final future = widget.channel.getEvents();
    setState(() => _future = future);
    await future;
  }

  @override
  Widget build(BuildContext context) {
    return _Loader<JournalEvent>(
      future: _future,
      onRefresh: _reload,
      empty: 'Событий пока нет.',
      itemBuilder: (context, e) => _EventTile(event: e),
    );
  }
}

/// Список с загрузкой, «потяни, чтобы обновить» и пустым состоянием.
class _Loader<T> extends StatelessWidget {
  const _Loader({
    required this.future,
    required this.onRefresh,
    required this.empty,
    required this.itemBuilder,
  });

  final Future<List<T>> future;
  final Future<void> Function() onRefresh;
  final String empty;
  final Widget Function(BuildContext, T) itemBuilder;

  @override
  Widget build(BuildContext context) {
    return FutureBuilder<List<T>>(
      future: future,
      builder: (context, snap) {
        if (snap.hasError) {
          return Center(child: Text('Ошибка: ${snap.error}'));
        }
        final items = snap.data;
        if (items == null) {
          return const Center(child: CircularProgressIndicator());
        }
        return RefreshIndicator(
          onRefresh: onRefresh,
          child: items.isEmpty
              ? ListView(
                  children: [
                    Padding(
                      padding: const EdgeInsets.all(32),
                      child: Text(empty, textAlign: TextAlign.center),
                    ),
                  ],
                )
              : ListView.separated(
                  itemCount: items.length,
                  separatorBuilder: (_, _) => const Divider(height: 1),
                  itemBuilder: (context, i) => itemBuilder(context, items[i]),
                ),
        );
      },
    );
  }
}

class _SessionTile extends StatelessWidget {
  const _SessionTile({required this.session});

  final Session session;

  @override
  Widget build(BuildContext context) {
    final s = session;
    final (label, color) = outcomeLabel(s.outcome, Theme.of(context));
    final planned = s.plannedMinutes + s.extensions.fold(0, (a, b) => a + b);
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

class _EventTile extends StatelessWidget {
  const _EventTile({required this.event});

  final JournalEvent event;

  @override
  Widget build(BuildContext context) {
    final e = event;
    final (icon, text) = eventLabel(e);
    final extra = [
      if (e.appName != null) e.appName!,
      if (e.details != null) e.details!,
    ].join(' · ');
    return ListTile(
      dense: true,
      leading: Icon(icon),
      title: Text(text),
      subtitle: extra.isEmpty ? null : Text(extra),
      trailing: Text(formatDateTime(e.at)),
    );
  }
}

/// Текст и цвет итога сессии.
(String, Color) outcomeLabel(String? outcome, ThemeData theme) =>
    switch (outcome) {
      null => ('идёт', theme.colorScheme.primary),
      'done' => ('сделал', Colors.green),
      'distracted' => ('залип', Colors.orange),
      'kicked' => ('выкинуло', theme.colorScheme.error),
      'left' => ('ушёл', theme.colorScheme.outline),
      _ => (outcome, theme.colorScheme.outline),
    };

/// Иконка и текст события ленты. Типы — `PurposeStore.Event` в Kotlin.
(IconData, String) eventLabel(JournalEvent e) => switch (e.type) {
  'service_on' => (Icons.power_settings_new, 'Служба включена'),
  'service_off' => (Icons.power_off, 'Служба остановлена'),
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
  _ => (Icons.circle_outlined, e.type),
};

String _two(int n) => n.toString().padLeft(2, '0');

String formatTime(DateTime t) => '${_two(t.hour)}:${_two(t.minute)}';

/// «сегодня 14:05», «вчера 23:10» или «03.12 14:05».
String formatDateTime(DateTime t, {DateTime? now}) {
  final today = DateUtils.dateOnly(now ?? DateTime.now());
  final day = DateUtils.dateOnly(t);
  final diff = today.difference(day).inDays;
  final prefix = switch (diff) {
    0 => 'сегодня',
    1 => 'вчера',
    _ => '${_two(t.day)}.${_two(t.month)}',
  };
  return '$prefix ${formatTime(t)}';
}

/// «45 с», «12 мин», «1 ч 05 мин».
String formatDuration(int seconds) {
  if (seconds < 60) return '$seconds с';
  final minutes = seconds ~/ 60;
  if (minutes < 60) return '$minutes мин';
  return '${minutes ~/ 60} ч ${_two(minutes % 60)} мин';
}
