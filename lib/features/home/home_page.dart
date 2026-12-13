import 'package:material_ui/material_ui.dart';

import '../../core/native/build_info.dart';
import '../../core/native/purpose_channel.dart';
import '../debug_log/debug_log_page.dart';
import '../journal/journal_api.dart';
import '../journal/journal_page.dart';
import '../journal/models/session.dart';
import '../settings/settings_api.dart';
import '../settings/settings_page.dart';
import 'home_api.dart';
import 'service_status.dart';
import 'widgets/setup_steps.dart';
import 'widgets/status_card.dart';
import 'widgets/today_card.dart';

const _instagramPackage = 'com.instagram.android';

/// Home: service status, how to enable it, links to the journal and debug log.
/// Stage 3 adds today's sessions and settings here.
class HomePage extends StatefulWidget {
  const HomePage({super.key, required this.channel});

  final PurposeChannel channel;

  @override
  State<HomePage> createState() => _HomePageState();
}

class _HomePageState extends State<HomePage> with WidgetsBindingObserver {
  late final HomeApi _api = HomeApi(widget.channel);
  late final JournalApi _journal = JournalApi(widget.channel);
  late final SettingsApi _settings = SettingsApi(widget.channel);
  ServiceStatus? _status;
  List<Session>? _today;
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
    // Back from the system settings — the status may have changed.
    if (state == AppLifecycleState.resumed) _refresh();
  }

  Future<void> _refresh() async {
    try {
      final status = await _api.getStatus();
      final now = DateTime.now();
      final today = await _journal.getSessions(
        since: DateTime(now.year, now.month, now.day),
      );
      if (!mounted) return;
      setState(() {
        _status = status;
        _today = today;
        _error = null;
      });
    } catch (e) {
      if (!mounted) return;
      setState(() => _error = '$e');
    }
  }

  Future<void> _openInstagram() async {
    final opened = await _api.openApp(_instagramPackage, resetSession: true);
    if (!opened && mounted) {
      ScaffoldMessenger.of(
        context,
      ).showSnackBar(const SnackBar(content: Text('Instagram не установлен')));
    }
  }

  Future<void> _setEnabled(bool enabled) async {
    await _api.setPurposeEnabled(enabled);
    await _refresh();
  }

  Future<void> _openBattery() async {
    final opened = await _settings.openBatterySettings();
    if (!opened && mounted) {
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(content: Text('Не удалось открыть настройки батареи')),
      );
    }
  }

  /// Opens a page; back on the home screen — refresh (settings or the journal may have changed).
  Future<void> _push(Widget Function(BuildContext) builder) async {
    await Navigator.of(context).push(MaterialPageRoute<void>(builder: builder));
    await _refresh();
  }

  @override
  Widget build(BuildContext context) {
    final status = _status;
    final small = Theme.of(context).textTheme.bodySmall;

    return Scaffold(
      appBar: AppBar(
        title: const Text('Purpose'),
        actions: [
          Tooltip(
            message: (status?.purposeEnabled ?? true)
                ? 'Выключить Purpose'
                : 'Включить Purpose',
            child: Switch(
              key: const Key('purposeSwitch'),
              value: status?.purposeEnabled ?? false,
              onChanged: status == null ? null : _setEnabled,
            ),
          ),
          const SizedBox(width: 12),
        ],
      ),
      body: RefreshIndicator(
        onRefresh: _refresh,
        child: ListView(
          // Explicit padding replaces the automatic safe-area one: add the
          // system navigation bar, or the last lines hide under it.
          padding: EdgeInsets.fromLTRB(
            16,
            16,
            16,
            16 + MediaQuery.paddingOf(context).bottom,
          ),
          children: [
            StatusCard(status: status, error: _error),
            const SizedBox(height: 8),
            TodayCard(
              sessions: _today,
              onOpenAll: () =>
                  _push((_) => JournalPage(channel: widget.channel)),
            ),
            const SizedBox(height: 16),
            if ((status?.active ?? false) && status!.purposeEnabled) ...[
              FilledButton.icon(
                onPressed: _openInstagram,
                icon: const Icon(Icons.play_arrow),
                label: const Text('Открыть Instagram'),
              ),
              const SizedBox(height: 8),
            ],
            if (status != null && !status.active)
              FilledButton.icon(
                onPressed: _api.openAccessibilitySettings,
                icon: const Icon(Icons.toggle_on_outlined),
                label: const Text('Включить Purpose'),
              )
            else
              FilledButton.tonalIcon(
                onPressed: _api.openAccessibilitySettings,
                icon: const Icon(Icons.accessibility_new),
                label: const Text('Настройки службы'),
              ),
            const SizedBox(height: 8),
            OutlinedButton.icon(
              onPressed: () =>
                  _push((_) => SettingsPage(channel: widget.channel)),
              icon: const Icon(Icons.settings_outlined),
              label: const Text('Настройки'),
            ),
            const SizedBox(height: 8),
            OutlinedButton.icon(
              onPressed: () =>
                  _push((_) => JournalPage(channel: widget.channel)),
              icon: const Icon(Icons.history),
              label: const Text('Журнал'),
            ),
            const SizedBox(height: 8),
            OutlinedButton.icon(
              onPressed: () =>
                  _push((_) => DebugLogPage(channel: widget.channel)),
              icon: const Icon(Icons.bug_report_outlined),
              label: const Text('Журнал отладки'),
            ),
            const SizedBox(height: 24),
            SetupSteps(
              onOpenAppInfo: _api.openAppInfo,
              onOpenBattery: _openBattery,
            ),
            const SizedBox(height: 16),
            Text(
              'Версия ${status?.versionName ?? '…'} '
              '(сборка ${status?.versionCode ?? '…'}, $buildCommit)',
              style: small,
            ),
            const SizedBox(height: 4),
            Text(
              'Purpose видит только то, какое приложение открыто. '
              'Содержимое экранов не читается, данные остаются на телефоне.',
              style: small,
            ),
          ],
        ),
      ),
    );
  }
}
