import 'package:material_ui/material_ui.dart';

import '../native/purpose_channel.dart';
import 'debug_log_page.dart';
import 'journal_page.dart';

/// Этап 1: статус службы и путь к её включению.
/// Этап 3: сюда добавятся сегодняшние сессии, журнал и настройки.
class HomePage extends StatefulWidget {
  const HomePage({super.key, required this.channel});

  final PurposeChannel channel;

  @override
  State<HomePage> createState() => _HomePageState();
}

const _instagramPackage = 'com.instagram.android';

class _HomePageState extends State<HomePage> with WidgetsBindingObserver {
  ServiceStatus? _status;
  String? _error;

  @override
  void initState() {
    super.initState();
    WidgetsBinding.instance.addObserver(this);
    _refresh();
  }

  @override
  void dispose() {
    WidgetsBinding.instance.removeObserver(this);
    super.dispose();
  }

  @override
  void didChangeAppLifecycleState(AppLifecycleState state) {
    // Вернулись из системных настроек — статус мог измениться.
    if (state == AppLifecycleState.resumed) _refresh();
  }

  Future<void> _refresh() async {
    try {
      final status = await widget.channel.getStatus();
      if (!mounted) return;
      setState(() {
        _status = status;
        _error = null;
      });
    } catch (e) {
      if (!mounted) return;
      setState(() => _error = '$e');
    }
  }

  Future<void> _openInstagram() async {
    final opened = await widget.channel.openApp(
      _instagramPackage,
      resetSession: true,
    );
    if (!opened && mounted) {
      ScaffoldMessenger.of(
        context,
      ).showSnackBar(const SnackBar(content: Text('Instagram не установлен')));
    }
  }

  @override
  Widget build(BuildContext context) {
    final status = _status;
    final active = status != null && status.accessibilityEnabled;
    final theme = Theme.of(context);

    return Scaffold(
      appBar: AppBar(title: const Text('Purpose')),
      body: RefreshIndicator(
        onRefresh: _refresh,
        child: ListView(
          padding: const EdgeInsets.all(16),
          children: [
            Card(
              child: ListTile(
                leading: Icon(
                  active ? Icons.check_circle : Icons.error_outline,
                  color: active ? Colors.green : theme.colorScheme.error,
                  size: 32,
                ),
                title: Text(active ? 'Purpose работает' : 'Служба выключена'),
                subtitle: Text(
                  _error ??
                      (status == null
                          ? 'Проверяю…'
                          : active
                          ? 'Открой Instagram — появится экран «Вход».'
                          : 'Включи службу Purpose в настройках спец. возможностей.'),
                ),
              ),
            ),
            const SizedBox(height: 16),
            if (active) ...[
              FilledButton.icon(
                onPressed: _openInstagram,
                icon: const Icon(Icons.play_arrow),
                label: const Text('Открыть Instagram'),
              ),
              const SizedBox(height: 8),
            ],
            FilledButton.tonalIcon(
              onPressed: widget.channel.openAccessibilitySettings,
              icon: const Icon(Icons.accessibility_new),
              label: const Text('Открыть спец. возможности'),
            ),
            const SizedBox(height: 8),
            OutlinedButton.icon(
              onPressed: () => Navigator.of(context).push(
                MaterialPageRoute<void>(
                  builder: (_) => JournalPage(channel: widget.channel),
                ),
              ),
              icon: const Icon(Icons.history),
              label: const Text('Журнал'),
            ),
            const SizedBox(height: 8),
            OutlinedButton.icon(
              onPressed: () => Navigator.of(context).push(
                MaterialPageRoute<void>(
                  builder: (_) => DebugLogPage(channel: widget.channel),
                ),
              ),
              icon: const Icon(Icons.bug_report_outlined),
              label: const Text('Журнал отладки'),
            ),
            const SizedBox(height: 24),
            Text('Как включить', style: theme.textTheme.titleMedium),
            const SizedBox(height: 8),
            const _Step(
              n: 1,
              text:
                  'Нажми «Открыть спец. возможности» → «Установленные '
                  'приложения» → Purpose → включи.',
            ),
            const _Step(
              n: 2,
              text:
                  'Если переключатель серый или пишет «Ограниченный '
                  'параметр»: открой «О приложении», нажми ⋮ в правом '
                  'верхнем углу → «Разрешить ограниченные настройки», '
                  'и повтори шаг 1.',
            ),
            Align(
              alignment: Alignment.centerLeft,
              child: TextButton(
                onPressed: widget.channel.openAppInfo,
                child: const Text('Открыть «О приложении»'),
              ),
            ),
            const SizedBox(height: 16),
            Text(
              'Версия ${status?.versionName ?? '…'} '
              '(сборка ${status?.versionCode ?? '…'}, $buildCommit)',
              style: theme.textTheme.bodySmall,
            ),
            const SizedBox(height: 4),
            Text(
              'Purpose видит только то, какое приложение открыто. '
              'Содержимое экранов не читается, данные остаются на телефоне.',
              style: theme.textTheme.bodySmall,
            ),
          ],
        ),
      ),
    );
  }
}

class _Step extends StatelessWidget {
  const _Step({required this.n, required this.text});

  final int n;
  final String text;

  @override
  Widget build(BuildContext context) {
    return Padding(
      padding: const EdgeInsets.symmetric(vertical: 6),
      child: Row(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          CircleAvatar(radius: 12, child: Text('$n')),
          const SizedBox(width: 12),
          Expanded(child: Text(text)),
        ],
      ),
    );
  }
}
