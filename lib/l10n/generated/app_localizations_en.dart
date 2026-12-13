// ignore: unused_import
import 'package:intl/intl.dart' as intl;

import 'app_localizations.dart';

// ignore_for_file: type=lint

/// The translations for English (`en`).
class AppLocalizationsEn extends AppLocalizations {
  AppLocalizationsEn([String locale = 'en']) : super(locale);

  @override
  String get cancel => 'Cancel';

  @override
  String get save => 'Save';

  @override
  String errorPrefix(String error) {
    return 'Error: $error';
  }

  @override
  String get languageTitle => 'Language';

  @override
  String get languageChooseTitle => 'Choose a language';

  @override
  String get languageChooseHint => 'You can change it later in Settings.';

  @override
  String get dateToday => 'today';

  @override
  String get dateYesterday => 'yesterday';

  @override
  String durationSeconds(int n) {
    return '$n s';
  }

  @override
  String durationMinutes(int n) {
    return '$n min';
  }

  @override
  String durationHoursMinutes(int h, String m) {
    return '$h h $m min';
  }

  @override
  String minutesValue(int n) {
    return '$n min';
  }

  @override
  String minutesPlus(int n) {
    return '+$n min';
  }

  @override
  String get outcomeRunning => 'running';

  @override
  String get outcomeDone => 'done';

  @override
  String get outcomeDistracted => 'distracted';

  @override
  String get outcomeKicked => 'kicked out';

  @override
  String get outcomeLeft => 'left';

  @override
  String get eventServiceOn => 'Service on';

  @override
  String get eventServiceOff => 'Service stopped';

  @override
  String get eventPurposeOn => 'Purpose turned on';

  @override
  String get eventPurposeOff => 'Purpose turned off';

  @override
  String get eventWhyShown => 'Entry screen';

  @override
  String get eventWhyBack => '“Back” — to the home screen';

  @override
  String get eventSessionStarted => 'Started a session';

  @override
  String get eventSessionSkipped => 'Skipped the Entry screen';

  @override
  String get eventSessionTest => 'Test (5 seconds)';

  @override
  String get eventCheckShown => 'Check screen';

  @override
  String get eventExtended => 'Needed more';

  @override
  String get eventCheckIgnored => 'Ignored the Check screen';

  @override
  String get eventAppLeft => 'Left the app';

  @override
  String get eventAppReturned => 'Came back';

  @override
  String get eventSessionEnded => 'Session closed';

  @override
  String get eventSessionReset => 'Session reset';

  @override
  String get eventDataImported => 'Data imported';

  @override
  String get sessionTest => 'test 5 s';

  @override
  String sessionPlan(int n) {
    return 'plan $n min';
  }

  @override
  String sessionActual(String duration) {
    return 'actual $duration';
  }

  @override
  String get sessionSkipped => 'skipped';

  @override
  String get journalTitle => 'Journal';

  @override
  String get journalTabSessions => 'Sessions';

  @override
  String get journalTabEvents => 'Events';

  @override
  String get journalEmptySessions =>
      'No sessions yet. Open Instagram or YouTube and answer on the Entry screen.';

  @override
  String get journalEmptyEvents => 'No events yet.';

  @override
  String get todayTitle => 'Today';

  @override
  String get todayAll => 'All';

  @override
  String get todayNone => 'No sessions yet';

  @override
  String get debugTitle => 'Debug';

  @override
  String get debugRefresh => 'Refresh';

  @override
  String get debugCopy => 'Copy';

  @override
  String get debugClear => 'Clear';

  @override
  String get debugCopied => 'Log copied';

  @override
  String get debugEmpty => 'Empty. Open Instagram and come back.';

  @override
  String get homeTurnOff => 'Turn off Purpose';

  @override
  String get homeTurnOn => 'Turn on Purpose';

  @override
  String get homeOpenInstagram => 'Open Instagram';

  @override
  String get homeEnable => 'Enable Purpose';

  @override
  String get homeServiceSettings => 'Service settings';

  @override
  String get homeSettings => 'Settings';

  @override
  String get homeJournal => 'Journal';

  @override
  String get homeDebugLog => 'Debug log';

  @override
  String homeVersion(String version, String build, String commit) {
    return 'Version $version (build $build, $commit)';
  }

  @override
  String get homePrivacy =>
      'Purpose only sees which app is open. Screen contents are not read; data stays on the phone.';

  @override
  String get homeInstagramMissing => 'Instagram is not installed';

  @override
  String get homeBatteryFailed => 'Could not open battery settings';

  @override
  String get statusChecking => 'Checking…';

  @override
  String get statusStuckTitle => 'Service is not running';

  @override
  String get statusStuckHint =>
      'It is enabled, but Android has not started it. Tap “Service settings”, then turn Purpose off and on again.';

  @override
  String get statusPausedTitle => 'Purpose is off';

  @override
  String get statusPausedHint =>
      'The Entry screen does not appear. Turn on the switch at the top.';

  @override
  String get statusOkTitle => 'Purpose is working';

  @override
  String get statusOkHint =>
      'Open Instagram or YouTube — the Entry screen will appear.';

  @override
  String get statusOffTitle => 'Service is off';

  @override
  String get statusOffHint => 'Tap “Enable Purpose” and turn the switch on.';

  @override
  String get setupTitle => 'How to enable';

  @override
  String get setupStep1 =>
      'Tap “Enable Purpose” and turn the switch on. If a general list opened: “Installed apps” → Purpose.';

  @override
  String get setupStep2 =>
      'If the switch is grey or says “Restricted setting”: open “App info”, tap ⋮ in the top right → “Allow restricted settings”, and repeat step 1.';

  @override
  String get setupOpenAppInfo => 'Open “App info”';

  @override
  String get setupStep3 =>
      'So the phone does not stop Purpose: in the battery settings choose “Unrestricted” for Purpose (Samsung: “Battery” → “Unrestricted”).';

  @override
  String get setupOpenBattery => 'Open battery settings';

  @override
  String get settingsTitle => 'Settings';

  @override
  String get settingsNotSaved => 'Not saved: values out of range';

  @override
  String settingsMinutesHint(int count, int max) {
    return 'Comma-separated, up to $count values, each from 1 to $max';
  }

  @override
  String settingsMinutesInvalid(int count, int max) {
    return 'Enter 1 to $count numbers from 1 to $max, separated by commas';
  }

  @override
  String settingsNumberHint(int max) {
    return 'From 1 to $max';
  }

  @override
  String settingsNumberInvalid(int max) {
    return 'Enter a number from 1 to $max';
  }

  @override
  String get settingsApps => 'Tracked apps';

  @override
  String get settingsAppsNone => 'None — Purpose shows nothing';

  @override
  String get settingsEntryTime => 'Time on the Entry screen';

  @override
  String get settingsEntryTimeDialog => 'Minutes on the Entry screen';

  @override
  String get settingsExtension => '“Need more” on the Check screen';

  @override
  String get settingsExtensionDialog => 'Extension minutes';

  @override
  String get settingsSkip => '“Skip” button';

  @override
  String get settingsSkipSub => 'Enter without a task';

  @override
  String get settingsSkipTime => 'Time after “Skip”';

  @override
  String get settingsSkipTimeDialog => 'Minutes after “Skip”';

  @override
  String get settingsPause => 'Pause threshold';

  @override
  String settingsPauseSub(int n) {
    return '$n min — back sooner: the session continues, later: the Entry screen asks again';
  }

  @override
  String get settingsPauseDialog => 'Pause threshold, minutes';

  @override
  String get settingsRepeat => 'Repeat of the Check screen after “Back”';

  @override
  String settingsRepeatSub(int n) {
    return 'after $n min';
  }

  @override
  String get settingsRepeatDialog => 'Repeat after, minutes';

  @override
  String get settingsKick => 'Ignores before leaving';

  @override
  String settingsKickSub(int n) {
    return '$n in a row — to the home screen';
  }

  @override
  String get settingsKickDialog => 'How many ignores in a row';

  @override
  String get settingsBattery => 'Battery';

  @override
  String get settingsBatterySub =>
      'Remove restrictions for Purpose, otherwise the phone may stop the service';

  @override
  String get appsTitle => 'Apps';

  @override
  String get appsSearch => 'Search';

  @override
  String get appsNotFound => 'Nothing found';

  @override
  String get appsSaveFailed => 'Could not save';

  @override
  String get dataTitle => 'Data';

  @override
  String get dataFailed => 'It did not work';

  @override
  String get dataShare => 'Share the journal';

  @override
  String get dataShareSub => 'JSON — to a messenger, mail, notes';

  @override
  String get dataSave => 'Save to a file';

  @override
  String get dataSaved => 'File saved';

  @override
  String get dataImport => 'Import from a file';

  @override
  String get dataImportSub =>
      'Sessions already here are skipped. Settings from the file replace the current ones (except the Purpose switch).';

  @override
  String dataImportResult(int imported, int skipped) {
    return 'Added $imported, already had $skipped';
  }

  @override
  String get dataSettingsReplaced => '. Settings replaced';

  @override
  String todaySessions(int count, String duration) {
    String _temp0 = intl.Intl.pluralLogic(
      count,
      locale: localeName,
      other: '$count sessions',
      one: '$count session',
    );
    return '$_temp0 · $duration';
  }
}
