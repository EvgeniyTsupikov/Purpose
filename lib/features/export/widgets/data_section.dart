import 'package:flutter/services.dart';
import 'package:material_ui/material_ui.dart';

import '../../../core/native/purpose_channel.dart';
import '../export_api.dart';

/// "Данные" rows of the settings screen: share, save, import.
class DataSection extends StatelessWidget {
  const DataSection({super.key, required this.channel, this.onImported});

  final PurposeChannel channel;

  /// Called after an import (settings may have changed).
  final VoidCallback? onImported;

  ExportApi get _api => ExportApi(channel);

  Future<void> _run(
    BuildContext context,
    Future<String?> Function() action,
  ) async {
    final messenger = ScaffoldMessenger.of(context);
    try {
      final message = await action();
      if (message != null) {
        messenger.showSnackBar(SnackBar(content: Text(message)));
      }
    } on PlatformException catch (e) {
      messenger.showSnackBar(
        SnackBar(content: Text(e.message ?? 'Не получилось')),
      );
    }
  }

  @override
  Widget build(BuildContext context) {
    return Column(
      crossAxisAlignment: CrossAxisAlignment.stretch,
      children: [
        Padding(
          padding: const EdgeInsets.fromLTRB(16, 16, 16, 4),
          child: Text('Данные', style: Theme.of(context).textTheme.titleSmall),
        ),
        ListTile(
          leading: const Icon(Icons.share_outlined),
          title: const Text('Поделиться журналом'),
          subtitle: const Text('JSON — в мессенджер, почту, заметки'),
          onTap: () => _run(context, () async {
            await _api.share();
            return null;
          }),
        ),
        ListTile(
          leading: const Icon(Icons.save_alt),
          title: const Text('Сохранить в файл'),
          onTap: () => _run(
            context,
            () async => await _api.saveToFile() ? 'Файл сохранён' : null,
          ),
        ),
        ListTile(
          leading: const Icon(Icons.file_open_outlined),
          title: const Text('Импортировать из файла'),
          subtitle: const Text(
            'Уже имеющиеся сессии пропускаются. Настройки из файла заменяют '
            'текущие (кроме переключателя Purpose).',
          ),
          onTap: () => _run(context, () async {
            final r = await _api.importFile();
            if (r == null) return null;
            onImported?.call();
            return 'Добавлено ${r.imported}, уже было ${r.skipped}'
                '${r.settingsApplied ? '. Настройки заменены' : ''}';
          }),
        ),
      ],
    );
  }
}
