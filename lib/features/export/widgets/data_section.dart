import 'package:flutter/services.dart';
import 'package:material_ui/material_ui.dart';

import '../../../core/l10n/l10n.dart';
import '../../../core/native/purpose_channel.dart';
import '../export_api.dart';

/// "Data" rows of the settings screen: share, save, import.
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
    final failed = context.l10n.dataFailed;
    try {
      final message = await action();
      if (message != null) {
        messenger.showSnackBar(SnackBar(content: Text(message)));
      }
    } on PlatformException catch (e) {
      messenger.showSnackBar(SnackBar(content: Text(e.message ?? failed)));
    }
  }

  @override
  Widget build(BuildContext context) {
    final l10n = context.l10n;
    return Column(
      crossAxisAlignment: CrossAxisAlignment.stretch,
      children: [
        Padding(
          padding: const EdgeInsets.fromLTRB(16, 16, 16, 4),
          child: Text(
            l10n.dataTitle,
            style: Theme.of(context).textTheme.titleSmall,
          ),
        ),
        ListTile(
          leading: const Icon(Icons.share_outlined),
          title: Text(l10n.dataShare),
          subtitle: Text(l10n.dataShareSub),
          onTap: () => _run(context, () async {
            await _api.share();
            return null;
          }),
        ),
        ListTile(
          leading: const Icon(Icons.save_alt),
          title: Text(l10n.dataSave),
          onTap: () => _run(
            context,
            () async => await _api.saveToFile() ? l10n.dataSaved : null,
          ),
        ),
        ListTile(
          leading: const Icon(Icons.file_open_outlined),
          title: Text(l10n.dataImport),
          subtitle: Text(l10n.dataImportSub),
          onTap: () => _run(context, () async {
            final r = await _api.importFile();
            if (r == null) return null;
            onImported?.call();
            return l10n.dataImportResult(r.imported, r.skipped) +
                (r.settingsApplied ? l10n.dataSettingsReplaced : '');
          }),
        ),
      ],
    );
  }
}
