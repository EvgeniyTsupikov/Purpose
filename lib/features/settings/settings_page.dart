import 'package:material_ui/material_ui.dart';

import '../../core/l10n/l10n.dart';
import '../../core/l10n/language.dart';
import '../../core/native/purpose_channel.dart';
import '../export/widgets/data_section.dart';
import 'apps_page.dart';
import 'language_page.dart';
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
      _toast(context.l10n.settingsNotSaved);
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
      hint: context.l10n.settingsMinutesHint(
        PurposeSettings.maxButtons,
        PurposeSettings.maxMinutes,
      ),
      keyboardType: TextInputType.text,
    );
    if (text == null || !mounted) return;
    final values = PurposeSettings.parseMinutes(text);
    if (values == null) {
      _toast(
        context.l10n.settingsMinutesInvalid(
          PurposeSettings.maxButtons,
          PurposeSettings.maxMinutes,
        ),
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
      hint: context.l10n.settingsNumberHint(max),
    );
    if (text == null || !mounted) return;
    final value = int.tryParse(text.trim());
    if (value == null || value < 1 || value > max) {
      _toast(context.l10n.settingsNumberInvalid(max));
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
    if (!opened && mounted) _toast(context.l10n.homeBatteryFailed);
  }

  void _toast(String text) =>
      ScaffoldMessenger.of(context).showSnackBar(SnackBar(content: Text(text)));

  @override
  Widget build(BuildContext context) {
    final s = _settings;
    final l10n = context.l10n;
    return Scaffold(
      appBar: AppBar(title: Text(l10n.settingsTitle)),
      body: s == null
          ? Center(
              child: _error == null
                  ? const CircularProgressIndicator()
                  : Text(_error!),
            )
          : ListView(
              children: [
                ListTile(
                  leading: const Icon(Icons.language),
                  title: Text(l10n.languageTitle),
                  subtitle: Text(
                    supportedLanguages[LanguageScope.of(context).code] ?? '',
                  ),
                  trailing: const Icon(Icons.chevron_right),
                  onTap: () => Navigator.of(context).push(
                    MaterialPageRoute<void>(
                      builder: (_) => const LanguagePage(),
                    ),
                  ),
                ),
                const Divider(),
                ListTile(
                  leading: const Icon(Icons.apps),
                  title: Text(l10n.settingsApps),
                  subtitle: Text(
                    s.tracked.isEmpty
                        ? l10n.settingsAppsNone
                        : s.tracked.map((a) => a.appName).join(', '),
                  ),
                  trailing: const Icon(Icons.chevron_right),
                  onTap: _openApps,
                ),
                const Divider(),
                ListTile(
                  leading: const Icon(Icons.timer_outlined),
                  title: Text(l10n.settingsEntryTime),
                  subtitle: Text(
                    s.entryMinutes.map(l10n.minutesValue).join(', '),
                  ),
                  onTap: () => _editMinutes(
                    title: l10n.settingsEntryTimeDialog,
                    current: s.entryMinutes,
                    apply: (v) => s.copyWith(entryMinutes: v),
                  ),
                ),
                ListTile(
                  leading: const Icon(Icons.more_time),
                  title: Text(l10n.settingsExtension),
                  subtitle: Text(
                    s.extensionMinutes.map(l10n.minutesPlus).join(', '),
                  ),
                  onTap: () => _editMinutes(
                    title: l10n.settingsExtensionDialog,
                    current: s.extensionMinutes,
                    apply: (v) => s.copyWith(extensionMinutes: v),
                  ),
                ),
                SwitchListTile(
                  secondary: const Icon(Icons.skip_next),
                  title: Text(l10n.settingsSkip),
                  subtitle: Text(l10n.settingsSkipSub),
                  value: s.skipEnabled,
                  onChanged: (v) => _save(s.copyWith(skipEnabled: v)),
                ),
                ListTile(
                  enabled: s.skipEnabled,
                  leading: const SizedBox(),
                  title: Text(l10n.settingsSkipTime),
                  subtitle: Text(l10n.minutesValue(s.skipMinutes)),
                  onTap: () => _editNumber(
                    title: l10n.settingsSkipTimeDialog,
                    current: s.skipMinutes,
                    max: PurposeSettings.maxMinutes,
                    apply: (v) => s.copyWith(skipMinutes: v),
                  ),
                ),
                const Divider(),
                ListTile(
                  leading: const Icon(Icons.pause_circle_outline),
                  title: Text(l10n.settingsPause),
                  subtitle: Text(
                    l10n.settingsPauseSub(s.pauseThresholdMinutes),
                  ),
                  onTap: () => _editNumber(
                    title: l10n.settingsPauseDialog,
                    current: s.pauseThresholdMinutes,
                    max: PurposeSettings.maxThresholdMinutes,
                    apply: (v) => s.copyWith(pauseThresholdMinutes: v),
                  ),
                ),
                ListTile(
                  leading: const Icon(Icons.replay),
                  title: Text(l10n.settingsRepeat),
                  subtitle: Text(l10n.settingsRepeatSub(s.ignoreRepeatMinutes)),
                  onTap: () => _editNumber(
                    title: l10n.settingsRepeatDialog,
                    current: s.ignoreRepeatMinutes,
                    max: PurposeSettings.maxThresholdMinutes,
                    apply: (v) => s.copyWith(ignoreRepeatMinutes: v),
                  ),
                ),
                ListTile(
                  leading: const Icon(Icons.logout),
                  title: Text(l10n.settingsKick),
                  subtitle: Text(l10n.settingsKickSub(s.ignoresBeforeKick)),
                  onTap: () => _editNumber(
                    title: l10n.settingsKickDialog,
                    current: s.ignoresBeforeKick,
                    max: PurposeSettings.maxIgnores,
                    apply: (v) => s.copyWith(ignoresBeforeKick: v),
                  ),
                ),
                const Divider(),
                ListTile(
                  leading: const Icon(Icons.battery_alert_outlined),
                  title: Text(l10n.settingsBattery),
                  subtitle: Text(l10n.settingsBatterySub),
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
