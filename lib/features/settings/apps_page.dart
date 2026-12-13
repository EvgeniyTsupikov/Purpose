import 'package:material_ui/material_ui.dart';

import '../../core/l10n/l10n.dart';
import '../../core/native/purpose_channel.dart';
import 'models/purpose_settings.dart';
import 'settings_api.dart';

/// Picking tracked apps among those with a home-screen icon.
class AppsPage extends StatefulWidget {
  const AppsPage({super.key, required this.channel});

  final PurposeChannel channel;

  @override
  State<AppsPage> createState() => _AppsPageState();
}

class _AppsPageState extends State<AppsPage> {
  late final SettingsApi _api = SettingsApi(widget.channel);
  PurposeSettings? _settings;
  List<TrackedApp> _apps = const [];
  String _query = '';
  String? _error;

  @override
  void initState() {
    super.initState();
    _load();
  }

  Future<void> _load() async {
    try {
      final settings = await _api.getSettings();
      final installed = await _api.listLaunchableApps();
      // Tracked but not installed (e.g. YouTube removed) stay visible, so they can be unticked.
      final byPackage = {for (final a in installed) a.packageName: a};
      for (final a in settings.tracked) {
        byPackage.putIfAbsent(a.packageName, () => a);
      }
      final apps = byPackage.values.toList()
        ..sort(
          (a, b) => a.appName.toLowerCase().compareTo(b.appName.toLowerCase()),
        );
      if (!mounted) return;
      setState(() {
        _settings = settings;
        _apps = apps;
        _error = null;
      });
    } catch (e) {
      if (!mounted) return;
      setState(() => _error = '$e');
    }
  }

  Future<void> _toggle(TrackedApp app, bool selected) async {
    final current = _settings;
    if (current == null) return;
    final next = current.copyWith(
      tracked: [
        for (final a in current.tracked)
          if (a.packageName != app.packageName) a,
        if (selected) app,
      ],
    );
    final ok = await _api.setSettings(next);
    if (!mounted) return;
    if (ok) {
      setState(() => _settings = next);
    } else {
      ScaffoldMessenger.of(context)
          .showSnackBar(SnackBar(content: Text(context.l10n.appsSaveFailed)));
    }
  }

  @override
  Widget build(BuildContext context) {
    final selected = {
      for (final a in _settings?.tracked ?? const <TrackedApp>[]) a.packageName,
    };
    final query = _query.trim().toLowerCase();
    final visible = [
      for (final a in _apps)
        if (query.isEmpty ||
            a.appName.toLowerCase().contains(query) ||
            a.packageName.toLowerCase().contains(query))
          a,
    ];
    return Scaffold(
      appBar: AppBar(title: Text(context.l10n.appsTitle)),
      body: Column(
        children: [
          Padding(
            padding: const EdgeInsets.fromLTRB(16, 8, 16, 8),
            child: TextField(
              decoration: InputDecoration(
                hintText: context.l10n.appsSearch,
                prefixIcon: const Icon(Icons.search),
              ),
              onChanged: (v) => setState(() => _query = v),
            ),
          ),
          Expanded(child: _list(visible, selected)),
        ],
      ),
    );
  }

  Widget _list(List<TrackedApp> visible, Set<String> selected) {
    if (_error != null) return Center(child: Text(_error!));
    if (_settings == null) {
      return const Center(child: CircularProgressIndicator());
    }
    if (visible.isEmpty) return Center(child: Text(context.l10n.appsNotFound));
    return ListView.builder(
      itemCount: visible.length,
      itemBuilder: (_, i) {
        final app = visible[i];
        return CheckboxListTile(
          value: selected.contains(app.packageName),
          title: Text(app.appName),
          subtitle: Text(app.packageName),
          onChanged: (v) => _toggle(app, v == true),
        );
      },
    );
  }
}
