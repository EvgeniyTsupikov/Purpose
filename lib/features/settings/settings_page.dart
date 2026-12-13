import 'package:material_ui/material_ui.dart';

import '../../core/native/purpose_channel.dart';
import '../export/widgets/data_section.dart';
import 'apps_page.dart';
import 'models/purpose_settings.dart';
import 'settings_api.dart';
import 'widgets/value_dialog.dart';

/// Settings (spec, section 5) and data export / import (section 7). Every change
/// goes to Kotlin at once and applies from the next app opening.
class SettingsPage extends StatefulWidget {
  const SettingsPage({super.key, required this.channel});

  final PurposeChannel channel;

  @override
  State<SettingsPage> createState() => _SettingsPageState();
}

class _SettingsPageState extends State<SettingsPage> {
  late final SettingsApi _api = SettingsApi(widget.channel);
  PurposeSettings? _settings;
  String? _error;

  @override
  void initState() {
    super.initState();
    _load();
  }

  Future<void> _load() async {
    try {
      final settings = await _api.getSettings();
      if (!mounted) return;
      setState(() {
        _settings = settings;
        _error = null;
      });
    } catch (e) {
      if (!mounted) return;
      setState(() => _error = '$e');
    }
  }

  Future<void> _save(PurposeSettings next) async {
    final ok = await _api.setSettings(next);
    if (!mounted) return;
    if (ok) {
      setState(() => _settings = next);
    } else {
      _toast('Не сохранено: значения вне допустимых границ');
    }
  }

  Future<void> _editMinutes({
    required String title,
    required List<int> current,
    required PurposeSettings Function(List<int>) apply,
  }) async {
    final text = await showValueDialog(
      context,
      title: title,
      initial: current.join(', '),
      hint:
          'Через запятую, до ${PurposeSettings.maxButtons} значений, '
          'каждое от 1 до ${PurposeSettings.maxMinutes}',
      keyboardType: TextInputType.text,
    );
    if (text == null || !mounted) return;
    final values = PurposeSettings.parseMinutes(text);
    if (values == null) {
      _toast(
        'Нужно от 1 до ${PurposeSettings.maxButtons} чисел '
        'от 1 до ${PurposeSettings.maxMinutes} через запятую',
      );
      return;
    }
    await _save(apply(values));
  }

  Future<void> _editNumber({
    required String title,
    required int current,
    required int max,
    required PurposeSettings Function(int) apply,
  }) async {
    final text = await showValueDialog(
      context,
      title: title,
      initial: '$current',
      hint: 'От 1 до $max',
    );
    if (text == null || !mounted) return;
    final value = int.tryParse(text.trim());
    if (value == null || value < 1 || value > max) {
      _toast('Нужно число от 1 до $max');
      return;
    }
    await _save(apply(value));
  }

  Future<void> _openApps() async {
    await Navigator.of(context).push(
      MaterialPageRoute<void>(
        builder: (_) => AppsPage(channel: widget.channel),
      ),
    );
    await _load();
  }

  Future<void> _openBattery() async {
    final opened = await _api.openBatterySettings();
    if (!opened && mounted) _toast('Не удалось открыть настройки батареи');
  }

  void _toast(String text) =>
      ScaffoldMessenger.of(context).showSnackBar(SnackBar(content: Text(text)));

  @override
  Widget build(BuildContext context) {
    final s = _settings;
    return Scaffold(
      appBar: AppBar(title: const Text('Настройки')),
      body: s == null
          ? Center(
              child: _error == null
                  ? const CircularProgressIndicator()
                  : Text(_error!),
            )
          : ListView(
              children: [
                ListTile(
                  leading: const Icon(Icons.apps),
                  title: const Text('Отслеживаемые приложения'),
                  subtitle: Text(
                    s.tracked.isEmpty
                        ? 'Ни одного — Purpose ничего не показывает'
                        : s.tracked.map((a) => a.appName).join(', '),
                  ),
                  trailing: const Icon(Icons.chevron_right),
                  onTap: _openApps,
                ),
                const Divider(),
                ListTile(
                  leading: const Icon(Icons.timer_outlined),
                  title: const Text('Время на экране «Вход»'),
                  subtitle: Text(
                    s.entryMinutes.map((m) => '$m мин').join(', '),
                  ),
                  onTap: () => _editMinutes(
                    title: 'Минуты на экране «Вход»',
                    current: s.entryMinutes,
                    apply: (v) => s.copyWith(entryMinutes: v),
                  ),
                ),
                ListTile(
                  leading: const Icon(Icons.more_time),
                  title: const Text('«Нужно ещё» на экране «Проверка»'),
                  subtitle: Text(
                    s.extensionMinutes.map((m) => '+$m мин').join(', '),
                  ),
                  onTap: () => _editMinutes(
                    title: 'Минуты продления',
                    current: s.extensionMinutes,
                    apply: (v) => s.copyWith(extensionMinutes: v),
                  ),
                ),
                SwitchListTile(
                  secondary: const Icon(Icons.skip_next),
                  title: const Text('Кнопка «Пропустить»'),
                  subtitle: const Text('Войти без задачи'),
                  value: s.skipEnabled,
                  onChanged: (v) => _save(s.copyWith(skipEnabled: v)),
                ),
                ListTile(
                  enabled: s.skipEnabled,
                  leading: const SizedBox(),
                  title: const Text('Время после «Пропустить»'),
                  subtitle: Text('${s.skipMinutes} мин'),
                  onTap: () => _editNumber(
                    title: 'Минуты после «Пропустить»',
                    current: s.skipMinutes,
                    max: PurposeSettings.maxMinutes,
                    apply: (v) => s.copyWith(skipMinutes: v),
                  ),
                ),
                const Divider(),
                ListTile(
                  leading: const Icon(Icons.pause_circle_outline),
                  title: const Text('Порог паузы'),
                  subtitle: Text(
                    '${s.pauseThresholdMinutes} мин — вернулся раньше: сессия '
                    'продолжается, позже: «Вход» спросит снова',
                  ),
                  onTap: () => _editNumber(
                    title: 'Порог паузы, минуты',
                    current: s.pauseThresholdMinutes,
                    max: PurposeSettings.maxThresholdMinutes,
                    apply: (v) => s.copyWith(pauseThresholdMinutes: v),
                  ),
                ),
                ListTile(
                  leading: const Icon(Icons.replay),
                  title: const Text('Повтор «Проверки» после «Назад»'),
                  subtitle: Text('через ${s.ignoreRepeatMinutes} мин'),
                  onTap: () => _editNumber(
                    title: 'Повтор через, минуты',
                    current: s.ignoreRepeatMinutes,
                    max: PurposeSettings.maxThresholdMinutes,
                    apply: (v) => s.copyWith(ignoreRepeatMinutes: v),
                  ),
                ),
                ListTile(
                  leading: const Icon(Icons.logout),
                  title: const Text('Игнорирований до выхода'),
                  subtitle: Text(
                    '${s.ignoresBeforeKick} раз подряд — на рабочий стол',
                  ),
                  onTap: () => _editNumber(
                    title: 'Сколько игнорирований подряд',
                    current: s.ignoresBeforeKick,
                    max: PurposeSettings.maxIgnores,
                    apply: (v) => s.copyWith(ignoresBeforeKick: v),
                  ),
                ),
                const Divider(),
                ListTile(
                  leading: const Icon(Icons.battery_alert_outlined),
                  title: const Text('Батарея'),
                  subtitle: const Text(
                    'Сними ограничения для Purpose, иначе телефон может '
                    'остановить службу',
                  ),
                  trailing: const Icon(Icons.open_in_new),
                  onTap: _openBattery,
                ),
                const Divider(),
                DataSection(channel: widget.channel, onImported: _load),
              ],
            ),
    );
  }
}
