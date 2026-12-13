// ignore: unused_import
import 'package:intl/intl.dart' as intl;

import 'app_localizations.dart';

// ignore_for_file: type=lint

/// The translations for Ukrainian (`uk`).
class AppLocalizationsUk extends AppLocalizations {
  AppLocalizationsUk([String locale = 'uk']) : super(locale);

  @override
  String get cancel => 'Скасувати';

  @override
  String get save => 'Зберегти';

  @override
  String errorPrefix(String error) {
    return 'Помилка: $error';
  }

  @override
  String get languageTitle => 'Мова';

  @override
  String get languageChooseTitle => 'Оберіть мову';

  @override
  String get languageChooseHint => 'Пізніше її можна змінити в налаштуваннях.';

  @override
  String get dateToday => 'сьогодні';

  @override
  String get dateYesterday => 'вчора';

  @override
  String durationSeconds(int n) {
    return '$n с';
  }

  @override
  String durationMinutes(int n) {
    return '$n хв';
  }

  @override
  String durationHoursMinutes(int h, String m) {
    return '$h год $m хв';
  }

  @override
  String minutesValue(int n) {
    return '$n хв';
  }

  @override
  String minutesPlus(int n) {
    return '+$n хв';
  }

  @override
  String get outcomeRunning => 'триває';

  @override
  String get outcomeDone => 'зробив';

  @override
  String get outcomeDistracted => 'залип';

  @override
  String get outcomeKicked => 'викинуло';

  @override
  String get outcomeLeft => 'пішов';

  @override
  String get eventServiceOn => 'Службу ввімкнено';

  @override
  String get eventServiceOff => 'Службу зупинено';

  @override
  String get eventPurposeOn => 'Purpose ввімкнено';

  @override
  String get eventPurposeOff => 'Purpose вимкнено';

  @override
  String get eventWhyShown => 'Екран «Вхід»';

  @override
  String get eventWhyBack => '«Назад» — на робочий стіл';

  @override
  String get eventSessionStarted => 'Почав сесію';

  @override
  String get eventSessionSkipped => 'Пропустив «Вхід»';

  @override
  String get eventSessionTest => 'Тест (5 секунд)';

  @override
  String get eventCheckShown => 'Екран «Перевірка»';

  @override
  String get eventExtended => 'Потрібно ще';

  @override
  String get eventCheckIgnored => 'Проігнорував «Перевірку»';

  @override
  String get eventAppLeft => 'Вийшов із застосунку';

  @override
  String get eventAppReturned => 'Повернувся';

  @override
  String get eventSessionEnded => 'Сесію закрито';

  @override
  String get eventSessionReset => 'Сесію скинуто';

  @override
  String get eventDataImported => 'Імпорт даних';

  @override
  String get sessionTest => 'тест 5 с';

  @override
  String sessionPlan(int n) {
    return 'план $n хв';
  }

  @override
  String sessionActual(String duration) {
    return 'факт $duration';
  }

  @override
  String get sessionSkipped => 'пропущено';

  @override
  String get journalTitle => 'Журнал';

  @override
  String get journalTabSessions => 'Сесії';

  @override
  String get journalTabEvents => 'Події';

  @override
  String get journalEmptySessions =>
      'Сесій поки немає. Відкрий Instagram або YouTube і дай відповідь на екрані «Вхід».';

  @override
  String get journalEmptyEvents => 'Подій поки немає.';

  @override
  String get todayTitle => 'Сьогодні';

  @override
  String get todayAll => 'Усі';

  @override
  String get todayNone => 'Сесій ще не було';

  @override
  String get debugTitle => 'Налагодження';

  @override
  String get debugRefresh => 'Оновити';

  @override
  String get debugCopy => 'Копіювати';

  @override
  String get debugClear => 'Очистити';

  @override
  String get debugCopied => 'Журнал скопійовано';

  @override
  String get debugEmpty => 'Порожньо. Відкрий Instagram і повернись.';

  @override
  String get homeTurnOff => 'Вимкнути Purpose';

  @override
  String get homeTurnOn => 'Ввімкнути Purpose';

  @override
  String get homeOpenInstagram => 'Відкрити Instagram';

  @override
  String get homeEnable => 'Ввімкнути Purpose';

  @override
  String get homeServiceSettings => 'Налаштування служби';

  @override
  String get homeSettings => 'Налаштування';

  @override
  String get homeJournal => 'Журнал';

  @override
  String get homeDebugLog => 'Журнал налагодження';

  @override
  String homeVersion(String version, String build, String commit) {
    return 'Версія $version (збірка $build, $commit)';
  }

  @override
  String get homePrivacy =>
      'Purpose бачить лише те, який застосунок відкрито. Вміст екранів не читається, дані залишаються на телефоні.';

  @override
  String get homeInstagramMissing => 'Instagram не встановлено';

  @override
  String get homeBatteryFailed => 'Не вдалося відкрити налаштування батареї';

  @override
  String get statusChecking => 'Перевіряю…';

  @override
  String get statusStuckTitle => 'Службу не запущено';

  @override
  String get statusStuckHint =>
      'Її ввімкнено, але Android її не запустив. Натисни «Налаштування служби», вимкни і знову ввімкни Purpose.';

  @override
  String get statusPausedTitle => 'Purpose вимкнено';

  @override
  String get statusPausedHint =>
      'Екран «Вхід» не з’являється. Увімкни перемикач угорі.';

  @override
  String get statusOkTitle => 'Purpose працює';

  @override
  String get statusOkHint =>
      'Відкрий Instagram або YouTube — з’явиться екран «Вхід».';

  @override
  String get statusOffTitle => 'Службу вимкнено';

  @override
  String get statusOffHint =>
      'Натисни «Ввімкнути Purpose» і ввімкни перемикач.';

  @override
  String get setupTitle => 'Як увімкнути';

  @override
  String get setupStep1 =>
      'Натисни «Ввімкнути Purpose» і ввімкни перемикач. Якщо відкрився загальний список: «Установлені застосунки» → Purpose.';

  @override
  String get setupStep2 =>
      'Якщо перемикач сірий або показує «Обмежений параметр»: відкрий «Про застосунок», натисни ⋮ у правому верхньому куті → «Дозволити обмежені налаштування» і повтори крок 1.';

  @override
  String get setupOpenAppInfo => 'Відкрити «Про застосунок»';

  @override
  String get setupStep3 =>
      'Щоб телефон не зупиняв Purpose: у налаштуваннях батареї вибери для Purpose «Без обмежень» (Samsung: «Батарея» → «Без обмежень»).';

  @override
  String get setupOpenBattery => 'Відкрити налаштування батареї';

  @override
  String get settingsTitle => 'Налаштування';

  @override
  String get settingsNotSaved =>
      'Не збережено: значення поза допустимими межами';

  @override
  String settingsMinutesHint(int count, int max) {
    return 'Через кому, до $count значень, кожне від 1 до $max';
  }

  @override
  String settingsMinutesInvalid(int count, int max) {
    return 'Потрібно від 1 до $count чисел від 1 до $max через кому';
  }

  @override
  String settingsNumberHint(int max) {
    return 'Від 1 до $max';
  }

  @override
  String settingsNumberInvalid(int max) {
    return 'Потрібно число від 1 до $max';
  }

  @override
  String get settingsApps => 'Застосунки під наглядом';

  @override
  String get settingsAppsNone => 'Жодного — Purpose нічого не показує';

  @override
  String get settingsEntryTime => 'Час на екрані «Вхід»';

  @override
  String get settingsEntryTimeDialog => 'Хвилини на екрані «Вхід»';

  @override
  String get settingsExtension => '«Потрібно ще» на екрані «Перевірка»';

  @override
  String get settingsExtensionDialog => 'Хвилини продовження';

  @override
  String get settingsSkip => 'Кнопка «Пропустити»';

  @override
  String get settingsSkipSub => 'Увійти без завдання';

  @override
  String get settingsSkipTime => 'Час після «Пропустити»';

  @override
  String get settingsSkipTimeDialog => 'Хвилини після «Пропустити»';

  @override
  String get settingsPause => 'Поріг паузи';

  @override
  String settingsPauseSub(int n) {
    return '$n хв — повернувся раніше: сесія триває, пізніше: «Вхід» запитає знову';
  }

  @override
  String get settingsPauseDialog => 'Поріг паузи, хвилини';

  @override
  String get settingsRepeat => 'Повтор «Перевірки» після «Назад»';

  @override
  String settingsRepeatSub(int n) {
    return 'через $n хв';
  }

  @override
  String get settingsRepeatDialog => 'Повтор через, хвилини';

  @override
  String get settingsKick => 'Ігнорувань до виходу';

  @override
  String settingsKickSub(int n) {
    return '$n разів поспіль — на робочий стіл';
  }

  @override
  String get settingsKickDialog => 'Скільки ігнорувань поспіль';

  @override
  String get settingsBattery => 'Батарея';

  @override
  String get settingsBatterySub =>
      'Зніми обмеження для Purpose, інакше телефон може зупинити службу';

  @override
  String get appsTitle => 'Застосунки';

  @override
  String get appsSearch => 'Знайти';

  @override
  String get appsNotFound => 'Нічого не знайдено';

  @override
  String get appsSaveFailed => 'Не вдалося зберегти';

  @override
  String get dataTitle => 'Дані';

  @override
  String get dataFailed => 'Не вийшло';

  @override
  String get dataShare => 'Поділитися журналом';

  @override
  String get dataShareSub => 'JSON — у месенджер, пошту, нотатки';

  @override
  String get dataSave => 'Зберегти у файл';

  @override
  String get dataSaved => 'Файл збережено';

  @override
  String get dataImport => 'Імпортувати з файлу';

  @override
  String get dataImportSub =>
      'Наявні сесії пропускаються. Налаштування з файлу замінюють поточні (крім перемикача Purpose).';

  @override
  String dataImportResult(int imported, int skipped) {
    return 'Додано $imported, уже було $skipped';
  }

  @override
  String get dataSettingsReplaced => '. Налаштування замінено';

  @override
  String todaySessions(int count, String duration) {
    String _temp0 = intl.Intl.pluralLogic(
      count,
      locale: localeName,
      other: '$count сесії',
      many: '$count сесій',
      few: '$count сесії',
      one: '$count сесія',
    );
    return '$_temp0 · $duration';
  }
}
