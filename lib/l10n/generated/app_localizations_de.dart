// ignore: unused_import
import 'package:intl/intl.dart' as intl;

import 'app_localizations.dart';

// ignore_for_file: type=lint

/// The translations for German (`de`).
class AppLocalizationsDe extends AppLocalizations {
  AppLocalizationsDe([String locale = 'de']) : super(locale);

  @override
  String get cancel => 'Abbrechen';

  @override
  String get save => 'Speichern';

  @override
  String errorPrefix(String error) {
    return 'Fehler: $error';
  }

  @override
  String get languageTitle => 'Sprache';

  @override
  String get languageChooseTitle => 'Sprache wählen';

  @override
  String get languageChooseHint =>
      'Du kannst sie später in den Einstellungen ändern.';

  @override
  String get dateToday => 'heute';

  @override
  String get dateYesterday => 'gestern';

  @override
  String durationSeconds(int n) {
    return '$n s';
  }

  @override
  String durationMinutes(int n) {
    return '$n Min.';
  }

  @override
  String durationHoursMinutes(int h, String m) {
    return '$h Std. $m Min.';
  }

  @override
  String minutesValue(int n) {
    return '$n Min.';
  }

  @override
  String minutesPlus(int n) {
    return '+$n Min.';
  }

  @override
  String get outcomeRunning => 'läuft';

  @override
  String get outcomeDone => 'erledigt';

  @override
  String get outcomeDistracted => 'abgelenkt';

  @override
  String get outcomeKicked => 'rausgeworfen';

  @override
  String get outcomeLeft => 'gegangen';

  @override
  String get eventServiceOn => 'Dienst eingeschaltet';

  @override
  String get eventServiceOff => 'Dienst gestoppt';

  @override
  String get eventPurposeOn => 'Purpose eingeschaltet';

  @override
  String get eventPurposeOff => 'Purpose ausgeschaltet';

  @override
  String get eventWhyShown => 'Eingangsbildschirm';

  @override
  String get eventWhyBack => '„Zurück“ — zum Startbildschirm';

  @override
  String get eventSessionStarted => 'Sitzung gestartet';

  @override
  String get eventSessionSkipped => 'Eingang übersprungen';

  @override
  String get eventSessionTest => 'Test (5 Sekunden)';

  @override
  String get eventCheckShown => 'Prüfbildschirm';

  @override
  String get eventExtended => 'Brauche mehr';

  @override
  String get eventCheckIgnored => 'Prüfung ignoriert';

  @override
  String get eventAppLeft => 'App verlassen';

  @override
  String get eventAppReturned => 'Zurückgekehrt';

  @override
  String get eventSessionEnded => 'Sitzung beendet';

  @override
  String get eventSessionReset => 'Sitzung zurückgesetzt';

  @override
  String get eventDataImported => 'Datenimport';

  @override
  String get sessionTest => 'Test 5 s';

  @override
  String sessionPlan(int n) {
    return 'Plan $n Min.';
  }

  @override
  String sessionActual(String duration) {
    return 'Ist $duration';
  }

  @override
  String get sessionSkipped => 'übersprungen';

  @override
  String get journalTitle => 'Journal';

  @override
  String get journalTabSessions => 'Sitzungen';

  @override
  String get journalTabEvents => 'Ereignisse';

  @override
  String get journalEmptySessions =>
      'Noch keine Sitzungen. Öffne Instagram oder YouTube und antworte auf dem Eingangsbildschirm.';

  @override
  String get journalEmptyEvents => 'Noch keine Ereignisse.';

  @override
  String get todayTitle => 'Heute';

  @override
  String get todayAll => 'Alle';

  @override
  String get todayNone => 'Noch keine Sitzungen';

  @override
  String get debugTitle => 'Debug';

  @override
  String get debugRefresh => 'Aktualisieren';

  @override
  String get debugCopy => 'Kopieren';

  @override
  String get debugClear => 'Leeren';

  @override
  String get debugCopied => 'Protokoll kopiert';

  @override
  String get debugEmpty => 'Leer. Öffne Instagram und komm zurück.';

  @override
  String get homeTurnOff => 'Purpose ausschalten';

  @override
  String get homeTurnOn => 'Purpose einschalten';

  @override
  String get homeOpenInstagram => 'Instagram öffnen';

  @override
  String get homeEnable => 'Purpose aktivieren';

  @override
  String get homeServiceSettings => 'Dienst-Einstellungen';

  @override
  String get homeSettings => 'Einstellungen';

  @override
  String get homeJournal => 'Journal';

  @override
  String get homeDebugLog => 'Debug-Protokoll';

  @override
  String homeVersion(String version, String build, String commit) {
    return 'Version $version (Build $build, $commit)';
  }

  @override
  String get homePrivacy =>
      'Purpose sieht nur, welche App geöffnet ist. Bildschirminhalte werden nicht gelesen, die Daten bleiben auf dem Telefon.';

  @override
  String get homeInstagramMissing => 'Instagram ist nicht installiert';

  @override
  String get homeBatteryFailed =>
      'Akku-Einstellungen konnten nicht geöffnet werden';

  @override
  String get statusChecking => 'Prüfe…';

  @override
  String get statusStuckTitle => 'Dienst läuft nicht';

  @override
  String get statusStuckHint =>
      'Er ist aktiviert, aber Android hat ihn nicht gestartet. Tippe auf „Dienst-Einstellungen“, schalte Purpose aus und wieder ein.';

  @override
  String get statusPausedTitle => 'Purpose ist aus';

  @override
  String get statusPausedHint =>
      'Der Eingangsbildschirm erscheint nicht. Schalte den Schalter oben ein.';

  @override
  String get statusOkTitle => 'Purpose läuft';

  @override
  String get statusOkHint =>
      'Öffne Instagram oder YouTube — der Eingangsbildschirm erscheint.';

  @override
  String get statusOffTitle => 'Dienst ist aus';

  @override
  String get statusOffHint =>
      'Tippe auf „Purpose aktivieren“ und schalte den Schalter ein.';

  @override
  String get setupTitle => 'So aktivierst du es';

  @override
  String get setupStep1 =>
      'Tippe auf „Purpose aktivieren“ und schalte den Schalter ein. Falls eine allgemeine Liste geöffnet wurde: „Installierte Apps“ → Purpose.';

  @override
  String get setupStep2 =>
      'Wenn der Schalter grau ist oder „Eingeschränkte Einstellung“ anzeigt: öffne „App-Info“, tippe oben rechts auf ⋮ → „Eingeschränkte Einstellungen zulassen“ und wiederhole Schritt 1.';

  @override
  String get setupOpenAppInfo => '„App-Info“ öffnen';

  @override
  String get setupStep3 =>
      'Damit das Telefon Purpose nicht stoppt: Wähle in den Akku-Einstellungen für Purpose „Unbeschränkt“ (Samsung: „Akku“ → „Unbeschränkt“).';

  @override
  String get setupOpenBattery => 'Akku-Einstellungen öffnen';

  @override
  String get settingsTitle => 'Einstellungen';

  @override
  String get settingsNotSaved =>
      'Nicht gespeichert: Werte außerhalb des erlaubten Bereichs';

  @override
  String settingsMinutesHint(int count, int max) {
    return 'Kommagetrennt, bis zu $count Werte, jeweils von 1 bis $max';
  }

  @override
  String settingsMinutesInvalid(int count, int max) {
    return 'Gib 1 bis $count Zahlen von 1 bis $max ein, durch Kommas getrennt';
  }

  @override
  String settingsNumberHint(int max) {
    return 'Von 1 bis $max';
  }

  @override
  String settingsNumberInvalid(int max) {
    return 'Gib eine Zahl von 1 bis $max ein';
  }

  @override
  String get settingsApps => 'Überwachte Apps';

  @override
  String get settingsAppsNone => 'Keine — Purpose zeigt nichts an';

  @override
  String get settingsEntryTime => 'Zeit im Eingangsbildschirm';

  @override
  String get settingsEntryTimeDialog => 'Minuten im Eingangsbildschirm';

  @override
  String get settingsExtension => '„Brauche mehr“ im Prüfbildschirm';

  @override
  String get settingsExtensionDialog => 'Verlängerung in Minuten';

  @override
  String get settingsSkip => 'Schaltfläche „Überspringen“';

  @override
  String get settingsSkipSub => 'Ohne Aufgabe eintreten';

  @override
  String get settingsSkipTime => 'Zeit nach „Überspringen“';

  @override
  String get settingsSkipTimeDialog => 'Minuten nach „Überspringen“';

  @override
  String get settingsPause => 'Pausenschwelle';

  @override
  String settingsPauseSub(int n) {
    return '$n Min. — früher zurück: Sitzung läuft weiter, später: der Eingang fragt erneut';
  }

  @override
  String get settingsPauseDialog => 'Pausenschwelle in Minuten';

  @override
  String get settingsRepeat => 'Wiederholung der Prüfung nach „Zurück“';

  @override
  String settingsRepeatSub(int n) {
    return 'nach $n Min.';
  }

  @override
  String get settingsRepeatDialog => 'Wiederholung nach, Minuten';

  @override
  String get settingsKick => 'Ignorieren bis zum Verlassen';

  @override
  String settingsKickSub(int n) {
    return '$n-mal hintereinander — zum Startbildschirm';
  }

  @override
  String get settingsKickDialog => 'Wie oft hintereinander ignorieren';

  @override
  String get settingsBattery => 'Akku';

  @override
  String get settingsBatterySub =>
      'Entferne die Beschränkungen für Purpose, sonst kann das Telefon den Dienst stoppen';

  @override
  String get appsTitle => 'Apps';

  @override
  String get appsSearch => 'Suchen';

  @override
  String get appsNotFound => 'Nichts gefunden';

  @override
  String get appsSaveFailed => 'Speichern fehlgeschlagen';

  @override
  String get dataTitle => 'Daten';

  @override
  String get dataFailed => 'Es hat nicht geklappt';

  @override
  String get dataShare => 'Journal teilen';

  @override
  String get dataShareSub => 'JSON — an Messenger, Mail, Notizen';

  @override
  String get dataSave => 'In Datei speichern';

  @override
  String get dataSaved => 'Datei gespeichert';

  @override
  String get dataImport => 'Aus Datei importieren';

  @override
  String get dataImportSub =>
      'Bereits vorhandene Sitzungen werden übersprungen. Einstellungen aus der Datei ersetzen die aktuellen (außer dem Purpose-Schalter).';

  @override
  String dataImportResult(int imported, int skipped) {
    return '$imported hinzugefügt, $skipped schon vorhanden';
  }

  @override
  String get dataSettingsReplaced => '. Einstellungen ersetzt';

  @override
  String todaySessions(int count, String duration) {
    String _temp0 = intl.Intl.pluralLogic(
      count,
      locale: localeName,
      other: '$count Sitzungen',
      one: '$count Sitzung',
    );
    return '$_temp0 · $duration';
  }
}
