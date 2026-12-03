# Purpose

> Открывай приложения с целью, а не по привычке.

Android-приложение: перед входом в отвлекающее приложение (Instagram, YouTube) спрашивает «Зачем?» и на сколько минут, а когда время выходит — показывает «Still on task?» с твоей же формулировкой. Выйти — одно нажатие, продолжить — решение.

Линейка вместе с [Captain's Journal](https://github.com/EvgeniyTsupikov/CapitansJournal).

- ТЗ: [`PURPOSE_SPEC.md`](PURPOSE_SPEC.md)
- Этапы: [`.ai/ROADMAP.md`](.ai/ROADMAP.md)
- Устройство: [`.ai/ARCHITECTURE.md`](.ai/ARCHITECTURE.md)

## Сборка

Flutter (stable, 3.50+), JDK 17, Android SDK.

```bash
flutter pub get
flutter run --release        # телефон по USB
# или
flutter build apk --release  # build/app/outputs/flutter-apk/app-release.apk
```

Без локального SDK — готовый APK последней сборки (пре-релиз `dev`, обновляется при каждом пуше в `main` и `claude/**`):

**[purpose-dev.apk](https://github.com/EvgeniyTsupikov/Purpose/releases/download/dev/purpose-dev.apk)**

Также APK есть в GitHub Actions: вкладка **Actions** → запуск → **Artifacts** → `purpose-apk` (zip).

## Первый запуск

0. Если при установке Play Защита пишет «App blocked to protect your device»: Play Маркет → аватарка → Play Защита → ⚙ → выключить «Проверять приложения с помощью Play Защиты», установить APK, включить обратно. Или ставить через `adb install`.

1. Открыть Purpose → «Открыть спец. возможности» → «Установленные приложения» → Purpose → включить.
2. Если переключатель недоступен («Ограниченный параметр»): «О приложении» → ⋮ → «Разрешить ограниченные настройки», затем повторить шаг 1.

Данные хранятся только на телефоне. Purpose видит лишь то, какое приложение открыто, содержимое экранов не читается.
