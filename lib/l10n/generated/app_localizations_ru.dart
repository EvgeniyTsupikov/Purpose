// ignore: unused_import
import 'package:intl/intl.dart' as intl;

import 'app_localizations.dart';

// ignore_for_file: type=lint

/// The translations for Russian (`ru`).
class AppLocalizationsRu extends AppLocalizations {
  AppLocalizationsRu([String locale = 'ru']) : super(locale);

  @override
  String get cancel => 'Отмена';

  @override
  String get save => 'Сохранить';

  @override
  String errorPrefix(String error) {
    return 'Ошибка: $error';
  }

  @override
  String get languageTitle => 'Язык';

  @override
  String get languageChooseTitle => 'Выберите язык';

  @override
  String get languageChooseHint => 'Позже его можно изменить в настройках.';

  @override
  String get dateToday => 'сегодня';

  @override
  String get dateYesterday => 'вчера';

  @override
  String durationSeconds(int n) {
    return '$n с';
  }

  @override
  String durationMinutes(int n) {
    return '$n мин';
  }

  @override
  String durationHoursMinutes(int h, String m) {
    return '$h ч $m мин';
  }

  @override
  String minutesValue(int n) {
    return '$n мин';
  }

  @override
  String minutesPlus(int n) {
    return '+$n мин';
  }

  @override
  String get outcomeRunning => 'идёт';

  @override
  String get outcomeDone => 'сделал';

  @override
  String get outcomeDistracted => 'залип';

  @override
  String get outcomeKicked => 'выкинуло';

  @override
  String get outcomeLeft => 'ушёл';

  @override
  String get eventServiceOn => 'Служба включена';

  @override
  String get eventServiceOff => 'Служба остановлена';

  @override
  String get eventPurposeOn => 'Purpose включён';

  @override
  String get eventPurposeOff => 'Purpose выключен';

  @override
  String get eventWhyShown => 'Экран «Вход»';

  @override
  String get eventWhyBack => '«Назад» — на рабочий стол';

  @override
  String get eventSessionStarted => 'Начал сессию';

  @override
  String get eventSessionSkipped => 'Пропустил «Вход»';

  @override
  String get eventSessionTest => 'Тест (5 секунд)';

  @override
  String get eventCheckShown => 'Экран «Проверка»';

  @override
  String get eventExtended => 'Нужно ещё';

  @override
  String get eventCheckIgnored => 'Проигнорировал «Проверку»';

  @override
  String get eventAppLeft => 'Вышел из приложения';

  @override
  String get eventAppReturned => 'Вернулся';

  @override
  String get eventSessionEnded => 'Сессия закрыта';

  @override
  String get eventSessionReset => 'Сессия сброшена';

  @override
  String get eventDataImported => 'Импорт данных';

  @override
  String get sessionTest => 'тест 5 с';

  @override
  String sessionPlan(int n) {
    return 'план $n мин';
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
  String get journalTabSessions => 'Сессии';

  @override
  String get journalTabEvents => 'События';

  @override
  String get journalEmptySessions =>
      'Сессий пока нет. Открой Instagram или YouTube и ответь на экране «Вход».';

  @override
  String get journalEmptyEvents => 'Событий пока нет.';

  @override
  String get todayTitle => 'Сегодня';

  @override
  String get todayAll => 'Все';

  @override
  String get todayNone => 'Сессий пока не было';

  @override
  String get debugTitle => 'Отладка';

  @override
  String get debugRefresh => 'Обновить';

  @override
  String get debugCopy => 'Копировать';

  @override
  String get debugClear => 'Очистить';

  @override
  String get debugCopied => 'Журнал скопирован';

  @override
  String get debugEmpty => 'Пусто. Открой Instagram и вернись.';

  @override
  String get homeTurnOff => 'Выключить Purpose';

  @override
  String get homeTurnOn => 'Включить Purpose';

  @override
  String get homeOpenInstagram => 'Открыть Instagram';

  @override
  String get homeEnable => 'Включить Purpose';

  @override
  String get homeServiceSettings => 'Настройки службы';

  @override
  String get homeSettings => 'Настройки';

  @override
  String get homeJournal => 'Журнал';

  @override
  String get homeDebugLog => 'Журнал отладки';

  @override
  String homeVersion(String version, String build, String commit) {
    return 'Версия $version (сборка $build, $commit)';
  }

  @override
  String get homePrivacy =>
      'Purpose видит только то, какое приложение открыто. Содержимое экранов не читается, данные остаются на телефоне.';

  @override
  String get homeInstagramMissing => 'Instagram не установлен';

  @override
  String get homeBatteryFailed => 'Не удалось открыть настройки батареи';

  @override
  String get statusChecking => 'Проверяю…';

  @override
  String get statusStuckTitle => 'Служба не запущена';

  @override
  String get statusStuckHint =>
      'Она включена, но Android её не запустил. Нажми «Настройки службы», выключи и снова включи Purpose.';

  @override
  String get statusPausedTitle => 'Purpose выключен';

  @override
  String get statusPausedHint =>
      'Экран «Вход» не появляется. Включи переключатель вверху.';

  @override
  String get statusOkTitle => 'Purpose работает';

  @override
  String get statusOkHint =>
      'Открой Instagram или YouTube — появится экран «Вход».';

  @override
  String get statusOffTitle => 'Служба выключена';

  @override
  String get statusOffHint =>
      'Нажми «Включить Purpose» и включи переключатель.';

  @override
  String get setupTitle => 'Как включить';

  @override
  String get setupStep1 =>
      'Нажми «Включить Purpose» и включи переключатель. Если открылся общий список: «Установленные приложения» → Purpose.';

  @override
  String get setupStep2 =>
      'Если переключатель серый или пишет «Ограниченный параметр»: открой «О приложении», нажми ⋮ в правом верхнем углу → «Разрешить ограниченные настройки», и повтори шаг 1.';

  @override
  String get setupOpenAppInfo => 'Открыть «О приложении»';

  @override
  String get setupStep3 =>
      'Чтобы телефон не останавливал Purpose: в настройках батареи выбери для Purpose «Без ограничений» (Samsung: «Батарея» → «Неограниченно»).';

  @override
  String get setupOpenBattery => 'Открыть настройки батареи';

  @override
  String get settingsTitle => 'Настройки';

  @override
  String get settingsNotSaved => 'Не сохранено: значения вне допустимых границ';

  @override
  String settingsMinutesHint(int count, int max) {
    return 'Через запятую, до $count значений, каждое от 1 до $max';
  }

  @override
  String settingsMinutesInvalid(int count, int max) {
    return 'Нужно от 1 до $count чисел от 1 до $max через запятую';
  }

  @override
  String settingsNumberHint(int max) {
    return 'От 1 до $max';
  }

  @override
  String settingsNumberInvalid(int max) {
    return 'Нужно число от 1 до $max';
  }

  @override
  String get settingsApps => 'Отслеживаемые приложения';

  @override
  String get settingsAppsNone => 'Ни одного — Purpose ничего не показывает';

  @override
  String get settingsEntryTime => 'Время на экране «Вход»';

  @override
  String get settingsEntryTimeDialog => 'Минуты на экране «Вход»';

  @override
  String get settingsExtension => '«Нужно ещё» на экране «Проверка»';

  @override
  String get settingsExtensionDialog => 'Минуты продления';

  @override
  String get settingsSkip => 'Кнопка «Пропустить»';

  @override
  String get settingsSkipSub => 'Войти без задачи';

  @override
  String get settingsSkipTime => 'Время после «Пропустить»';

  @override
  String get settingsSkipTimeDialog => 'Минуты после «Пропустить»';

  @override
  String get settingsPause => 'Порог паузы';

  @override
  String settingsPauseSub(int n) {
    return '$n мин — вернулся раньше: сессия продолжается, позже: «Вход» спросит снова';
  }

  @override
  String get settingsPauseDialog => 'Порог паузы, минуты';

  @override
  String get settingsRepeat => 'Повтор «Проверки» после «Назад»';

  @override
  String settingsRepeatSub(int n) {
    return 'через $n мин';
  }

  @override
  String get settingsRepeatDialog => 'Повтор через, минуты';

  @override
  String get settingsKick => 'Игнорирований до выхода';

  @override
  String settingsKickSub(int n) {
    return '$n раз подряд — на рабочий стол';
  }

  @override
  String get settingsKickDialog => 'Сколько игнорирований подряд';

  @override
  String get settingsBattery => 'Батарея';

  @override
  String get settingsBatterySub =>
      'Сними ограничения для Purpose, иначе телефон может остановить службу';

  @override
  String get appsTitle => 'Приложения';

  @override
  String get appsSearch => 'Найти';

  @override
  String get appsNotFound => 'Ничего не найдено';

  @override
  String get appsSaveFailed => 'Не удалось сохранить';

  @override
  String get dataTitle => 'Данные';

  @override
  String get dataFailed => 'Не получилось';

  @override
  String get dataShare => 'Поделиться журналом';

  @override
  String get dataShareSub => 'JSON — в мессенджер, почту, заметки';

  @override
  String get dataSave => 'Сохранить в файл';

  @override
  String get dataSaved => 'Файл сохранён';

  @override
  String get dataImport => 'Импортировать из файла';

  @override
  String get dataImportSub =>
      'Уже имеющиеся сессии пропускаются. Настройки из файла заменяют текущие (кроме переключателя Purpose).';

  @override
  String dataImportResult(int imported, int skipped) {
    return 'Добавлено $imported, уже было $skipped';
  }

  @override
  String get dataSettingsReplaced => '. Настройки заменены';

  @override
  String todaySessions(int count, String duration) {
    String _temp0 = intl.Intl.pluralLogic(
      count,
      locale: localeName,
      other: '$count сессии',
      many: '$count сессий',
      few: '$count сессии',
      one: '$count сессия',
    );
    return '$_temp0 · $duration';
  }
}
