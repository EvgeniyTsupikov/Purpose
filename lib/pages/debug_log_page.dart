import 'package:flutter/services.dart';
import 'package:material_ui/material_ui.dart';

import '../native/purpose_channel.dart';

/// Журнал отладки службы: события окон и решения движка.
/// Нужен, чтобы разбирать поведение на телефоне без компьютера.
class DebugLogPage extends StatefulWidget {
  const DebugLogPage({super.key, required this.channel});

  final PurposeChannel channel;

  @override
  State<DebugLogPage> createState() => _DebugLogPageState();
}

class _DebugLogPageState extends State<DebugLogPage> {
  List<String> _entries = const [];

  @override
  void initState() {
    super.initState();
    _load();
  }

  Future<void> _load() async {
    final entries = await widget.channel.getDebugLog();
    if (mounted) setState(() => _entries = entries);
  }

  Future<void> _copy() async {
    await Clipboard.setData(ClipboardData(text: _entries.join('\n')));
    if (!mounted) return;
    ScaffoldMessenger.of(context)
        .showSnackBar(const SnackBar(content: Text('Журнал скопирован')));
  }

  Future<void> _clear() async {
    await widget.channel.clearDebugLog();
    await _load();
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: const Text('Отладка'),
        actions: [
          IconButton(
            tooltip: 'Обновить',
            icon: const Icon(Icons.refresh),
            onPressed: _load,
          ),
          IconButton(
            tooltip: 'Копировать',
            icon: const Icon(Icons.copy),
            onPressed: _entries.isEmpty ? null : _copy,
          ),
          IconButton(
            tooltip: 'Очистить',
            icon: const Icon(Icons.delete_outline),
            onPressed: _clear,
          ),
        ],
      ),
      body: _entries.isEmpty
          ? const Center(child: Text('Пусто. Открой Instagram и вернись.'))
          : ListView.builder(
              padding: const EdgeInsets.all(12),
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
