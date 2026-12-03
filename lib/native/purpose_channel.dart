import 'package:flutter/services.dart';

import '../models/journal.dart';

/// Состояние нативной службы.
class ServiceStatus {
  const ServiceStatus({
    required this.accessibilityEnabled,
    required this.serviceRunning,
  });

  /// Служба включена в настройках спец. возможностей.
  final bool accessibilityEnabled;

  /// Служба подключена и работает в процессе приложения.
  final bool serviceRunning;

  factory ServiceStatus.fromMap(Map<Object?, Object?> map) => ServiceStatus(
    accessibilityEnabled: map['accessibilityEnabled'] == true,
    serviceRunning: map['serviceRunning'] == true,
  );
}

/// Единственная точка связи Flutter → Kotlin. Методы описаны в CLAUDE.md.
class PurposeChannel {
  PurposeChannel({MethodChannel? channel})
    : _channel = channel ?? const MethodChannel(channelName);

  static const channelName = 'io.github.evgeniytsupikov.purpose/native';

  final MethodChannel _channel;

  Future<ServiceStatus> getStatus() async {
    final map = await _channel.invokeMapMethod<Object?, Object?>('getStatus');
    return ServiceStatus.fromMap(map ?? const {});
  }

  Future<void> openAccessibilitySettings() =>
      _channel.invokeMethod<void>('openAccessibilitySettings');

  Future<void> openAppInfo() => _channel.invokeMethod<void>('openAppInfo');

  /// Запускает приложение. [resetSession] — сначала забыть его текущую сессию,
  /// чтобы точно появилось окно «Зачем?». false — приложение не установлено.
  Future<bool> openApp(String packageName, {bool resetSession = false}) async =>
      await _channel.invokeMethod<bool>('openApp', {
        'packageName': packageName,
        'resetSession': resetSession,
      }) ??
      false;

  /// Журнал сессий, новые первыми.
  Future<List<Session>> getSessions({int limit = 200}) async {
    final list = await _channel.invokeListMethod<Object?>('getSessions', {
      'limit': limit,
    });
    return [
      for (final m in list ?? const [])
        Session.fromMap(m as Map<Object?, Object?>),
    ];
  }

  /// Лента событий, новые первыми.
  Future<List<JournalEvent>> getEvents({int limit = 500}) async {
    final list = await _channel.invokeListMethod<Object?>('getEvents', {
      'limit': limit,
    });
    return [
      for (final m in list ?? const [])
        JournalEvent.fromMap(m as Map<Object?, Object?>),
    ];
  }

  /// Журнал отладки службы (новые записи первыми).
  Future<List<String>> getDebugLog() async =>
      await _channel.invokeListMethod<String>('getDebugLog') ?? const [];

  Future<void> clearDebugLog() => _channel.invokeMethod<void>('clearDebugLog');
}
