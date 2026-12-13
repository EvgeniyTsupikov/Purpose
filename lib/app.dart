import 'package:material_ui/material_ui.dart';

import 'core/l10n/l10n.dart';
import 'core/l10n/language.dart';
import 'core/native/purpose_channel.dart';
import 'features/home/home_page.dart';
import 'features/settings/language_page.dart';

/// Root widget: theme, language and the first screen.
class PurposeApp extends StatefulWidget {
  const PurposeApp({super.key, required this.channel});

  final PurposeChannel channel;

  @override
  State<PurposeApp> createState() => _PurposeAppState();
}

class _PurposeAppState extends State<PurposeApp> {
  late final LanguageController _language = LanguageController(widget.channel)
    ..load();

  @override
  void dispose() {
    _language.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    const seed = Color(0xFF7C6CFF); // = Palette.ACCENT of the native screens
    return ListenableBuilder(
      listenable: _language,
      builder: (context, _) => MaterialApp(
        onGenerateTitle: (_) => 'Purpose',
        debugShowCheckedModeBanner: false,
        locale: _language.locale,
        supportedLocales: AppLocalizations.supportedLocales,
        localizationsDelegates: const [
          AppLocalizations.delegate,
          ...GlobalMaterialLocalizations.delegates,
        ],
        theme: ThemeData(colorScheme: ColorScheme.fromSeed(seedColor: seed)),
        darkTheme: ThemeData(
          colorScheme: ColorScheme.fromSeed(
            seedColor: seed,
            brightness: Brightness.dark,
          ),
        ),
        builder: (context, child) =>
            LanguageScope(controller: _language, child: child!),
        home: !_language.loaded
            ? const Scaffold()
            : _language.code == null
            ? const LanguagePage(firstLaunch: true)
            : HomePage(channel: widget.channel),
      ),
    );
  }
}
