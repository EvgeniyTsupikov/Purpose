import 'package:material_ui/material_ui.dart';

import '../../core/l10n/l10n.dart';
import '../../core/l10n/language.dart';

/// Language choice: the first-launch screen ([firstLaunch]) and the page opened from settings.
class LanguagePage extends StatelessWidget {
  const LanguagePage({super.key, this.firstLaunch = false});

  /// First launch: no back button; the app moves on once a language is chosen.
  final bool firstLaunch;

  @override
  Widget build(BuildContext context) {
    final controller = LanguageScope.of(context);
    final current = controller.code ?? (firstLaunch ? null : systemLanguage());
    final l10n = context.l10n;
    return Scaffold(
      appBar: AppBar(
        automaticallyImplyLeading: !firstLaunch,
        title: Text(
          firstLaunch ? l10n.languageChooseTitle : l10n.languageTitle,
        ),
      ),
      body: ListView(
        children: [
          if (firstLaunch)
            Padding(
              padding: const EdgeInsets.fromLTRB(16, 16, 16, 8),
              child: Text(l10n.languageChooseHint),
            ),
          for (final entry in supportedLanguages.entries)
            ListTile(
              key: Key('language_${entry.key}'),
              title: Text(entry.value),
              trailing: entry.key == current ? const Icon(Icons.check) : null,
              onTap: () async {
                final navigator = Navigator.of(context);
                await controller.choose(entry.key);
                if (!firstLaunch) navigator.pop();
              },
            ),
        ],
      ),
    );
  }
}
