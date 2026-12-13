
import 'package:flutter/foundation.dart';
import 'package:material_ui/material_ui.dart';

import '../native/purpose_channel.dart';

/// Interface languages (owner's decision): Russian, English, Ukrainian, German.
/// Each is shown under its own name. Same list: Kotlin `core/settings/AppLanguage.kt`.
const supportedLanguages = <String, String>{
  'ru': 'Русский',
  'en': 'English',
  'uk': 'Українська',
  'de': 'Deutsch',
};

/// The system language if supported, else English.
String systemLanguage() {
  final code = PlatformDispatcher.instance.locale.languageCode;
  return supportedLanguages.containsKey(code) ? code : 'en';
}

/// Reads and stores the chosen language in Kotlin (`getLanguage` / `setLanguage`),
/// so the native Entry and Check screens use the same one.
class LanguageApi {
  LanguageApi(this._channel);

  final PurposeChannel _channel;

  /// null — not chosen yet (first launch).
  Future<String?> get() => _channel.call<String>('getLanguage');

  /// false — Kotlin does not know the code.
  Future<bool> set(String code) async =>
      await _channel.call<bool>('setLanguage', {'code': code}) ?? false;
}

/// The language of the app. [code] is null until the user has chosen one.
class LanguageController extends ChangeNotifier {
  LanguageController(PurposeChannel channel) : _api = LanguageApi(channel);

  final LanguageApi _api;
  String? _code;
  bool _loaded = false;

  /// Chosen language; null — not chosen yet.
  String? get code => _code;

  /// false until the stored value has been read.
  bool get loaded => _loaded;

  /// What the UI is shown in: the chosen language, or the system one before the choice.
  Locale get locale => Locale(_code ?? systemLanguage());

  Future<void> load() async {
    try {
      _code = await _api.get();
    } catch (_) {
      _code = null;
    }
    _loaded = true;
    notifyListeners();
  }

  Future<void> choose(String code) async {
    if (!supportedLanguages.containsKey(code)) return;
    _code = code;
    notifyListeners();
    await _api.set(code);
  }
}

/// Gives pages access to the [LanguageController].
class LanguageScope extends InheritedNotifier<LanguageController> {
  const LanguageScope({
    super.key,
    required LanguageController controller,
    required super.child,
  }) : super(notifier: controller);

  static LanguageController of(BuildContext context) {
    final scope = context.dependOnInheritedWidgetOfExactType<LanguageScope>();
    assert(scope != null, 'No LanguageScope above this context');
    return scope!.notifier!;
  }
}
