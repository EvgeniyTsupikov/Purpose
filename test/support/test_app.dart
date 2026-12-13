import 'package:material_ui/material_ui.dart';
import 'package:purpose/core/l10n/l10n.dart';
import 'package:purpose/core/l10n/language.dart';
import 'package:purpose/core/native/purpose_channel.dart';

/// Russian strings, as the tests were written against them.
AppLocalizations ruStrings() => lookupAppLocalizations(const Locale('ru'));

/// A [MaterialApp] with the app's localization set-up and the language fixed
/// to [language]; the page under test is [home].
Widget testApp(Widget home, {String language = 'ru', PurposeChannel? channel}) {
  final controller = LanguageController(channel ?? PurposeChannel());
  return ListenableBuilder(
    listenable: controller,
    builder: (context, _) => MaterialApp(
      locale: Locale(language),
      supportedLocales: AppLocalizations.supportedLocales,
      localizationsDelegates: const [
        AppLocalizations.delegate,
        ...GlobalMaterialLocalizations.delegates,
      ],
      builder: (context, child) =>
          LanguageScope(controller: controller, child: child!),
      home: home,
    ),
  );
}
