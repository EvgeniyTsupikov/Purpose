import 'package:flutter/services.dart';
import 'package:material_ui/material_ui.dart';

import '../../core/l10n/l10n.dart';
import '../../core/native/purpose_channel.dart';
import 'debug_log_api.dart';

/// The service's debug log: window events and engine decisions.
/// Lets the owner diagnose behaviour on the phone without a computer.
class DebugLogPage extends StatefulWidget {
  const DebugLogPage({super.key, required this.channel});

  final PurposeChannel channel;

  @override
  State<DebugLogPage> createState() => _DebugLogPageState();
}

class _DebugLogPageState extends State<DebugLogPage> {
  late final DebugLogApi _api = DebugLogApi(widget.channel);
  List<String> _entries = const [];

  @override
  void initState() {
    super.initState();
    _load();
  }

  Future<void> _load() async {
    final entries = await _api.getEntries();
    if (mounted) setState(() => _entries = entries);
  }

  Future<void> _copy() async {
    await Clipboard.setData(ClipboardData(text: _entries.join('\n')));
    if (!mounted) return;
    ScaffoldMessenger.of(context)
        .showSnackBar(SnackBar(content: Text(context.l10n.debugCopied)));
  }

  Future<void> _clear() async {
    await _api.clear();
    await _load();
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: Text(context.l10n.debugTitle),
        actions: [
          IconButton(
            tooltip: context.l10n.debugRefresh,
            icon: const Icon(Icons.refresh),
            onPressed: _load,
          ),
          IconButton(
            tooltip: context.l10n.debugCopy,
            icon: const Icon(Icons.copy),
            onPressed: _entries.isEmpty ? null : _copy,
          ),
          IconButton(
            tooltip: context.l10n.debugClear,
            icon: const Icon(Icons.delete_outline),
            onPressed: _clear,
          ),
        ],
      ),
      body: _entries.isEmpty
          ? Center(child: Text(context.l10n.debugEmpty))
          : ListView.builder(
              padding: EdgeInsets.fromLTRB(
                12,
                12,
                12,
                12 + MediaQuery.paddingOf(context).bottom,
              ),
              itemCount: _entries.length,
              itemBuilder: (_, i) => Padding(
                padding: const EdgeInsets.symmetric(vertical: 2),
                child: Text(
                  _entries[i],
                  style: const TextStyle(fontFamily: 'monospace', fontSize: 12),
                ),
              ),
            ),
    );
  }
}
