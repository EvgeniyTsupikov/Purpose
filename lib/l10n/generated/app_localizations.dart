import 'dart:async';

import 'package:flutter/foundation.dart';
import 'package:flutter/widgets.dart';
import 'package:flutter_localizations/flutter_localizations.dart';
import 'package:intl/intl.dart' as intl;

import 'app_localizations_de.dart';
import 'app_localizations_en.dart';
import 'app_localizations_ru.dart';
import 'app_localizations_uk.dart';

// ignore_for_file: type=lint

/// Callers can lookup localized strings with an instance of AppLocalizations
/// returned by `AppLocalizations.of(context)`.
///
/// Applications need to include `AppLocalizations.delegate()` in their app's
/// `localizationDelegates` list, and the locales they support in the app's
/// `supportedLocales` list. For example:
///
/// ```dart
/// import 'generated/app_localizations.dart';
///
/// return MaterialApp(
///   localizationsDelegates: AppLocalizations.localizationsDelegates,
///   supportedLocales: AppLocalizations.supportedLocales,
///   home: MyApplicationHome(),
/// );
/// ```
///
/// ## Update pubspec.yaml
///
/// Please make sure to update your pubspec.yaml to include the following
/// packages:
///
/// ```yaml
/// dependencies:
///   # Internationalization support.
///   flutter_localizations:
///     sdk: flutter
///   intl: any # Use the pinned version from flutter_localizations
///
///   # Rest of dependencies
/// ```
///
/// ## iOS Applications
///
/// iOS applications define key application metadata, including supported
/// locales, in an Info.plist file that is built into the application bundle.
/// To configure the locales supported by your app, you’ll need to edit this
/// file.
///
/// First, open your project’s ios/Runner.xcworkspace Xcode workspace file.
/// Then, in the Project Navigator, open the Info.plist file under the Runner
/// project’s Runner folder.
///
/// Next, select the Information Property List item, select Add Item from the
/// Editor menu, then select Localizations from the pop-up menu.
///
/// Select and expand the newly-created Localizations item then, for each
/// locale your application supports, add a new item and select the locale
/// you wish to add from the pop-up menu in the Value field. This list should
/// be consistent with the languages listed in the AppLocalizations.supportedLocales
/// property.
abstract class AppLocalizations {
  AppLocalizations(String locale)
    : localeName = intl.Intl.canonicalizedLocale(locale.toString());

  final String localeName;

  static AppLocalizations of(BuildContext context) {
    return Localizations.of<AppLocalizations>(context, AppLocalizations)!;
  }

  static const LocalizationsDelegate<AppLocalizations> delegate =
      _AppLocalizationsDelegate();

  /// A list of this localizations delegate along with the default localizations
  /// delegates.
  ///
  /// Returns a list of localizations delegates containing this delegate along with
  /// GlobalMaterialLocalizations.delegate, GlobalCupertinoLocalizations.delegate,
  /// and GlobalWidgetsLocalizations.delegate.
  ///
  /// Additional delegates can be added by appending to this list in
  /// MaterialApp. This list does not have to be used at all if a custom list
  /// of delegates is preferred or required.
  static const List<LocalizationsDelegate<dynamic>> localizationsDelegates =
      <LocalizationsDelegate<dynamic>>[
        delegate,
        GlobalMaterialLocalizations.delegate,
        GlobalCupertinoLocalizations.delegate,
        GlobalWidgetsLocalizations.delegate,
      ];

  /// A list of this localizations delegate's supported locales.
  static const List<Locale> supportedLocales = <Locale>[
    Locale('de'),
    Locale('en'),
    Locale('ru'),
    Locale('uk'),
  ];

  /// No description provided for @cancel.
  ///
  /// In en, this message translates to:
  /// **'Cancel'**
  String get cancel;

  /// No description provided for @save.
  ///
  /// In en, this message translates to:
  /// **'Save'**
  String get save;

  /// No description provided for @errorPrefix.
  ///
  /// In en, this message translates to:
  /// **'Error: {error}'**
  String errorPrefix(String error);

  /// No description provided for @languageTitle.
  ///
  /// In en, this message translates to:
  /// **'Language'**
  String get languageTitle;

  /// No description provided for @languageChooseTitle.
  ///
  /// In en, this message translates to:
  /// **'Choose a language'**
  String get languageChooseTitle;

  /// No description provided for @languageChooseHint.
  ///
  /// In en, this message translates to:
  /// **'You can change it later in Settings.'**
  String get languageChooseHint;

  /// No description provided for @dateToday.
  ///
  /// In en, this message translates to:
  /// **'today'**
  String get dateToday;

  /// No description provided for @dateYesterday.
  ///
  /// In en, this message translates to:
  /// **'yesterday'**
  String get dateYesterday;

  /// No description provided for @durationSeconds.
  ///
  /// In en, this message translates to:
  /// **'{n} s'**
  String durationSeconds(int n);

  /// No description provided for @durationMinutes.
  ///
  /// In en, this message translates to:
  /// **'{n} min'**
  String durationMinutes(int n);

  /// No description provided for @durationHoursMinutes.
  ///
  /// In en, this message translates to:
  /// **'{h} h {m} min'**
  String durationHoursMinutes(int h, String m);

  /// No description provided for @minutesValue.
  ///
  /// In en, this message translates to:
  /// **'{n} min'**
  String minutesValue(int n);

  /// No description provided for @minutesPlus.
  ///
  /// In en, this message translates to:
  /// **'+{n} min'**
  String minutesPlus(int n);

  /// No description provided for @outcomeRunning.
  ///
  /// In en, this message translates to:
  /// **'running'**
  String get outcomeRunning;

  /// No description provided for @outcomeDone.
  ///
  /// In en, this message translates to:
  /// **'done'**
  String get outcomeDone;

  /// No description provided for @outcomeDistracted.
  ///
  /// In en, this message translates to:
  /// **'distracted'**
  String get outcomeDistracted;

  /// No description provided for @outcomeKicked.
  ///
  /// In en, this message translates to:
  /// **'kicked out'**
  String get outcomeKicked;

  /// No description provided for @outcomeLeft.
  ///
  /// In en, this message translates to:
  /// **'left'**
  String get outcomeLeft;

  /// No description provided for @eventServiceOn.
  ///
  /// In en, this message translates to:
  /// **'Service on'**
  String get eventServiceOn;

  /// No description provided for @eventServiceOff.
  ///
  /// In en, this message translates to:
  /// **'Service stopped'**
  String get eventServiceOff;

  /// No description provided for @eventPurposeOn.
  ///
  /// In en, this message translates to:
  /// **'Purpose turned on'**
  String get eventPurposeOn;

  /// No description provided for @eventPurposeOff.
  ///
  /// In en, this message translates to:
  /// **'Purpose turned off'**
  String get eventPurposeOff;

  /// No description provided for @eventWhyShown.
  ///
  /// In en, this message translates to:
  /// **'Entry screen'**
  String get eventWhyShown;

  /// No description provided for @eventWhyBack.
  ///
  /// In en, this message translates to:
  /// **'“Back” — to the home screen'**
  String get eventWhyBack;

  /// No description provided for @eventSessionStarted.
  ///
  /// In en, this message translates to:
  /// **'Started a session'**
  String get eventSessionStarted;

  /// No description provided for @eventSessionSkipped.
  ///
  /// In en, this message translates to:
  /// **'Skipped the Entry screen'**
  String get eventSessionSkipped;

  /// No description provided for @eventSessionTest.
  ///
  /// In en, this message translates to:
  /// **'Test (5 seconds)'**
  String get eventSessionTest;

  /// No description provided for @eventCheckShown.
  ///
  /// In en, this message translates to:
  /// **'Check screen'**
  String get eventCheckShown;

  /// No description provided for @eventExtended.
  ///
  /// In en, this message translates to:
  /// **'Needed more'**
  String get eventExtended;

  /// No description provided for @eventCheckIgnored.
  ///
  /// In en, this message translates to:
  /// **'Ignored the Check screen'**
  String get eventCheckIgnored;

  /// No description provided for @eventAppLeft.
  ///
  /// In en, this message translates to:
  /// **'Left the app'**
  String get eventAppLeft;

  /// No description provided for @eventAppReturned.
  ///
  /// In en, this message translates to:
  /// **'Came back'**
  String get eventAppReturned;

  /// No description provided for @eventSessionEnded.
  ///
  /// In en, this message translates to:
  /// **'Session closed'**
  String get eventSessionEnded;

  /// No description provided for @eventSessionReset.
  ///
  /// In en, this message translates to:
  /// **'Session reset'**
  String get eventSessionReset;

  /// No description provided for @eventDataImported.
  ///
  /// In en, this message translates to:
  /// **'Data imported'**
  String get eventDataImported;

  /// No description provided for @sessionTest.
  ///
  /// In en, this message translates to:
  /// **'test 5 s'**
  String get sessionTest;

  /// No description provided for @sessionPlan.
  ///
  /// In en, this message translates to:
  /// **'plan {n} min'**
  String sessionPlan(int n);

  /// No description provided for @sessionActual.
  ///
  /// In en, this message translates to:
  /// **'actual {duration}'**
  String sessionActual(String duration);

  /// No description provided for @sessionSkipped.
  ///
  /// In en, this message translates to:
  /// **'skipped'**
  String get sessionSkipped;

  /// No description provided for @journalTitle.
  ///
  /// In en, this message translates to:
  /// **'Journal'**
  String get journalTitle;

  /// No description provided for @journalTabSessions.
  ///
  /// In en, this message translates to:
  /// **'Sessions'**
  String get journalTabSessions;

  /// No description provided for @journalTabEvents.
  ///
  /// In en, this message translates to:
  /// **'Events'**
  String get journalTabEvents;

  /// No description provided for @journalEmptySessions.
  ///
  /// In en, this message translates to:
  /// **'No sessions yet. Open Instagram or YouTube and answer on the Entry screen.'**
  String get journalEmptySessions;

  /// No description provided for @journalEmptyEvents.
  ///
  /// In en, this message translates to:
  /// **'No events yet.'**
  String get journalEmptyEvents;

  /// No description provided for @todayTitle.
  ///
  /// In en, this message translates to:
  /// **'Today'**
  String get todayTitle;

  /// No description provided for @todayAll.
  ///
  /// In en, this message translates to:
  /// **'All'**
  String get todayAll;

  /// No description provided for @todayNone.
  ///
  /// In en, this message translates to:
  /// **'No sessions yet'**
  String get todayNone;

  /// No description provided for @debugTitle.
  ///
  /// In en, this message translates to:
  /// **'Debug'**
  String get debugTitle;

  /// No description provided for @debugRefresh.
  ///
  /// In en, this message translates to:
  /// **'Refresh'**
  String get debugRefresh;

  /// No description provided for @debugCopy.
  ///
  /// In en, this message translates to:
  /// **'Copy'**
  String get debugCopy;

  /// No description provided for @debugClear.
  ///
  /// In en, this message translates to:
  /// **'Clear'**
  String get debugClear;

  /// No description provided for @debugCopied.
  ///
  /// In en, this message translates to:
  /// **'Log copied'**
  String get debugCopied;

  /// No description provided for @debugEmpty.
  ///
  /// In en, this message translates to:
  /// **'Empty. Open Instagram and come back.'**
  String get debugEmpty;

  /// No description provided for @homeTurnOff.
  ///
  /// In en, this message translates to:
  /// **'Turn off Purpose'**
  String get homeTurnOff;

  /// No description provided for @homeTurnOn.
  ///
  /// In en, this message translates to:
  /// **'Turn on Purpose'**
  String get homeTurnOn;

  /// No description provided for @homeOpenInstagram.
  ///
  /// In en, this message translates to:
  /// **'Open Instagram'**
  String get homeOpenInstagram;

  /// No description provided for @homeEnable.
  ///
  /// In en, this message translates to:
  /// **'Enable Purpose'**
  String get homeEnable;

  /// No description provided for @homeServiceSettings.
  ///
  /// In en, this message translates to:
  /// **'Service settings'**
  String get homeServiceSettings;

  /// No description provided for @homeSettings.
  ///
  /// In en, this message translates to:
  /// **'Settings'**
  String get homeSettings;

  /// No description provided for @homeJournal.
  ///
  /// In en, this message translates to:
  /// **'Journal'**
  String get homeJournal;

  /// No description provided for @homeDebugLog.
  ///
  /// In en, this message translates to:
  /// **'Debug log'**
  String get homeDebugLog;

  /// No description provided for @homeVersion.
  ///
  /// In en, this message translates to:
  /// **'Version {version} (build {build}, {commit})'**
  String homeVersion(String version, String build, String commit);

  /// No description provided for @homePrivacy.
  ///
  /// In en, this message translates to:
  /// **'Purpose only sees which app is open. Screen contents are not read; data stays on the phone.'**
  String get homePrivacy;

  /// No description provided for @homeInstagramMissing.
  ///
  /// In en, this message translates to:
  /// **'Instagram is not installed'**
  String get homeInstagramMissing;

  /// No description provided for @homeBatteryFailed.
  ///
  /// In en, this message translates to:
  /// **'Could not open battery settings'**
  String get homeBatteryFailed;

  /// No description provided for @statusChecking.
  ///
  /// In en, this message translates to:
  /// **'Checking…'**
  String get statusChecking;

  /// No description provided for @statusStuckTitle.
  ///
  /// In en, this message translates to:
  /// **'Service is not running'**
  String get statusStuckTitle;

  /// No description provided for @statusStuckHint.
  ///
  /// In en, this message translates to:
  /// **'It is enabled, but Android has not started it. Tap “Service settings”, then turn Purpose off and on again.'**
  String get statusStuckHint;

  /// No description provided for @statusPausedTitle.
  ///
  /// In en, this message translates to:
  /// **'Purpose is off'**
  String get statusPausedTitle;

  /// No description provided for @statusPausedHint.
  ///
  /// In en, this message translates to:
  /// **'The Entry screen does not appear. Turn on the switch at the top.'**
  String get statusPausedHint;

  /// No description provided for @statusOkTitle.
  ///
  /// In en, this message translates to:
  /// **'Purpose is working'**
  String get statusOkTitle;

  /// No description provided for @statusOkHint.
  ///
  /// In en, this message translates to:
  /// **'Open Instagram or YouTube — the Entry screen will appear.'**
  String get statusOkHint;

  /// No description provided for @statusOffTitle.
  ///
  /// In en, this message translates to:
  /// **'Service is off'**
  String get statusOffTitle;

  /// No description provided for @statusOffHint.
  ///
  /// In en, this message translates to:
  /// **'Tap “Enable Purpose” and turn the switch on.'**
  String get statusOffHint;

  /// No description provided for @setupTitle.
  ///
  /// In en, this message translates to:
  /// **'How to enable'**
  String get setupTitle;

  /// No description provided for @setupStep1.
  ///
  /// In en, this message translates to:
  /// **'Tap “Enable Purpose” and turn the switch on. If a general list opened: “Installed apps” → Purpose.'**
  String get setupStep1;

  /// No description provided for @setupStep2.
  ///
  /// In en, this message translates to:
  /// **'If the switch is grey or says “Restricted setting”: open “App info”, tap ⋮ in the top right → “Allow restricted settings”, and repeat step 1.'**
  String get setupStep2;

  /// No description provided for @setupOpenAppInfo.
  ///
  /// In en, this message translates to:
  /// **'Open “App info”'**
  String get setupOpenAppInfo;

  /// No description provided for @setupStep3.
  ///
  /// In en, this message translates to:
  /// **'So the phone does not stop Purpose: in the battery settings choose “Unrestricted” for Purpose (Samsung: “Battery” → “Unrestricted”).'**
  String get setupStep3;

  /// No description provided for @setupOpenBattery.
  ///
  /// In en, this message translates to:
  /// **'Open battery settings'**
  String get setupOpenBattery;

  /// No description provided for @settingsTitle.
  ///
  /// In en, this message translates to:
  /// **'Settings'**
  String get settingsTitle;

  /// No description provided for @settingsNotSaved.
  ///
  /// In en, this message translates to:
  /// **'Not saved: values out of range'**
  String get settingsNotSaved;

  /// No description provided for @settingsMinutesHint.
  ///
  /// In en, this message translates to:
  /// **'Comma-separated, up to {count} values, each from 1 to {max}'**
  String settingsMinutesHint(int count, int max);

  /// No description provided for @settingsMinutesInvalid.
  ///
  /// In en, this message translates to:
  /// **'Enter 1 to {count} numbers from 1 to {max}, separated by commas'**
  String settingsMinutesInvalid(int count, int max);

  /// No description provided for @settingsNumberHint.
  ///
  /// In en, this message translates to:
  /// **'From 1 to {max}'**
  String settingsNumberHint(int max);

  /// No description provided for @settingsNumberInvalid.
  ///
  /// In en, this message translates to:
  /// **'Enter a number from 1 to {max}'**
  String settingsNumberInvalid(int max);

  /// No description provided for @settingsApps.
  ///
  /// In en, this message translates to:
  /// **'Tracked apps'**
  String get settingsApps;

  /// No description provided for @settingsAppsNone.
  ///
  /// In en, this message translates to:
  /// **'None — Purpose shows nothing'**
  String get settingsAppsNone;

  /// No description provided for @settingsEntryTime.
  ///
  /// In en, this message translates to:
  /// **'Time on the Entry screen'**
  String get settingsEntryTime;

  /// No description provided for @settingsEntryTimeDialog.
  ///
  /// In en, this message translates to:
  /// **'Minutes on the Entry screen'**
  String get settingsEntryTimeDialog;

  /// No description provided for @settingsExtension.
  ///
  /// In en, this message translates to:
  /// **'“Need more” on the Check screen'**
  String get settingsExtension;

  /// No description provided for @settingsExtensionDialog.
  ///
  /// In en, this message translates to:
  /// **'Extension minutes'**
  String get settingsExtensionDialog;

  /// No description provided for @settingsSkip.
  ///
  /// In en, this message translates to:
  /// **'“Skip” button'**
  String get settingsSkip;

  /// No description provided for @settingsSkipSub.
  ///
  /// In en, this message translates to:
  /// **'Enter without a task'**
  String get settingsSkipSub;

  /// No description provided for @settingsSkipTime.
  ///
  /// In en, this message translates to:
  /// **'Time after “Skip”'**
  String get settingsSkipTime;

  /// No description provided for @settingsSkipTimeDialog.
  ///
  /// In en, this message translates to:
  /// **'Minutes after “Skip”'**
  String get settingsSkipTimeDialog;

  /// No description provided for @settingsPause.
  ///
  /// In en, this message translates to:
  /// **'Pause threshold'**
  String get settingsPause;

  /// No description provided for @settingsPauseSub.
  ///
  /// In en, this message translates to:
  /// **'{n} min — back sooner: the session continues, later: the Entry screen asks again'**
  String settingsPauseSub(int n);

  /// No description provided for @settingsPauseDialog.
  ///
  /// In en, this message translates to:
  /// **'Pause threshold, minutes'**
  String get settingsPauseDialog;

  /// No description provided for @settingsRepeat.
  ///
  /// In en, this message translates to:
  /// **'Repeat of the Check screen after “Back”'**
  String get settingsRepeat;

  /// No description provided for @settingsRepeatSub.
  ///
  /// In en, this message translates to:
  /// **'after {n} min'**
  String settingsRepeatSub(int n);

  /// No description provided for @settingsRepeatDialog.
  ///
  /// In en, this message translates to:
  /// **'Repeat after, minutes'**
  String get settingsRepeatDialog;

  /// No description provided for @settingsKick.
  ///
  /// In en, this message translates to:
  /// **'Ignores before leaving'**
  String get settingsKick;

  /// No description provided for @settingsKickSub.
  ///
  /// In en, this message translates to:
  /// **'{n} in a row — to the home screen'**
  String settingsKickSub(int n);

  /// No description provided for @settingsKickDialog.
  ///
  /// In en, this message translates to:
  /// **'How many ignores in a row'**
  String get settingsKickDialog;

  /// No description provided for @settingsBattery.
  ///
  /// In en, this message translates to:
  /// **'Battery'**
  String get settingsBattery;

  /// No description provided for @settingsBatterySub.
  ///
  /// In en, this message translates to:
  /// **'Remove restrictions for Purpose, otherwise the phone may stop the service'**
  String get settingsBatterySub;

  /// No description provided for @appsTitle.
  ///
  /// In en, this message translates to:
  /// **'Apps'**
  String get appsTitle;

  /// No description provided for @appsSearch.
  ///
  /// In en, this message translates to:
  /// **'Search'**
  String get appsSearch;

  /// No description provided for @appsNotFound.
  ///
  /// In en, this message translates to:
  /// **'Nothing found'**
  String get appsNotFound;

  /// No description provided for @appsSaveFailed.
  ///
  /// In en, this message translates to:
  /// **'Could not save'**
  String get appsSaveFailed;

  /// No description provided for @dataTitle.
  ///
  /// In en, this message translates to:
  /// **'Data'**
  String get dataTitle;

  /// No description provided for @dataFailed.
  ///
  /// In en, this message translates to:
  /// **'It did not work'**
  String get dataFailed;

  /// No description provided for @dataShare.
  ///
  /// In en, this message translates to:
  /// **'Share the journal'**
  String get dataShare;

  /// No description provided for @dataShareSub.
  ///
  /// In en, this message translates to:
  /// **'JSON — to a messenger, mail, notes'**
  String get dataShareSub;

  /// No description provided for @dataSave.
  ///
  /// In en, this message translates to:
  /// **'Save to a file'**
  String get dataSave;

  /// No description provided for @dataSaved.
  ///
  /// In en, this message translates to:
  /// **'File saved'**
  String get dataSaved;

  /// No description provided for @dataImport.
  ///
  /// In en, this message translates to:
  /// **'Import from a file'**
  String get dataImport;

  /// No description provided for @dataImportSub.
  ///
  /// In en, this message translates to:
  /// **'Sessions already here are skipped. Settings from the file replace the current ones (except the Purpose switch).'**
  String get dataImportSub;

  /// No description provided for @dataImportResult.
  ///
  /// In en, this message translates to:
  /// **'Added {imported}, already had {skipped}'**
  String dataImportResult(int imported, int skipped);

  /// No description provided for @dataSettingsReplaced.
  ///
  /// In en, this message translates to:
  /// **'. Settings replaced'**
  String get dataSettingsReplaced;

  /// No description provided for @todaySessions.
  ///
  /// In en, this message translates to:
  /// **'{count, plural, one{{count} session} other{{count} sessions}} · {duration}'**
  String todaySessions(int count, String duration);
}

class _AppLocalizationsDelegate
    extends LocalizationsDelegate<AppLocalizations> {
  const _AppLocalizationsDelegate();

  @override
  Future<AppLocalizations> load(Locale locale) {
    return SynchronousFuture<AppLocalizations>(lookupAppLocalizations(locale));
  }

  @override
  bool isSupported(Locale locale) =>
      <String>['de', 'en', 'ru', 'uk'].contains(locale.languageCode);

  @override
  bool shouldReload(_AppLocalizationsDelegate old) => false;
}

AppLocalizations lookupAppLocalizations(Locale locale) {
  // Lookup logic when only language code is specified.
  switch (locale.languageCode) {
    case 'de':
      return AppLocalizationsDe();
    case 'en':
      return AppLocalizationsEn();
    case 'ru':
      return AppLocalizationsRu();
    case 'uk':
      return AppLocalizationsUk();
  }

  throw FlutterError(
    'AppLocalizations.delegate failed to load unsupported locale "$locale". This is likely '
    'an issue with the localizations generation tool. Please file an issue '
    'on GitHub with a reproducible sample app and the gen-l10n configuration '
    'that was used.',
  );
}
