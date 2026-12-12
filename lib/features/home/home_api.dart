import '../../core/native/purpose_channel.dart';
import 'service_status.dart';

/// Channel methods used by the home screen.
class HomeApi {
  const HomeApi(this._channel);

  final PurposeChannel _channel;

  Future<ServiceStatus> getStatus() async =>
      ServiceStatus.fromMap(await _channel.callMap('getStatus'));

  /// The master switch: false — Purpose shows nothing (sessions pause).
  Future<void> setPurposeEnabled(bool enabled) =>
      _channel.call<void>('setPurposeEnabled', {'enabled': enabled});

  /// Opens the Purpose service's own settings page (its on/off switch);
  /// falls back to the accessibility list on phones that refuse.
  Future<void> openAccessibilitySettings() =>
      _channel.call<void>('openAccessibilitySettings');

  Future<void> openAppInfo() => _channel.call<void>('openAppInfo');

  /// Launches an app. [resetSession] forgets its current session first, so the
  /// Entry screen is sure to appear. false — the app is not installed.
  Future<bool> openApp(String packageName, {bool resetSession = false}) async =>
      await _channel.call<bool>('openApp', {
        'packageName': packageName,
        'resetSession': resetSession,
      }) ??
      false;
}
