import '../../core/native/purpose_channel.dart';
import 'models/purpose_settings.dart';

/// Channel methods used by the settings and the app picker.
class SettingsApi {
  const SettingsApi(this._channel);

  final PurposeChannel _channel;

  Future<PurposeSettings> getSettings() async =>
      PurposeSettings.fromMap(await _channel.callMap('getSettings'));

  /// false — Kotlin refused the values (out of range).
  Future<bool> setSettings(PurposeSettings settings) async =>
      await _channel.call<bool>('setSettings', settings.toMap()) ?? false;

  /// Apps with a home-screen icon, sorted by name.
  Future<List<TrackedApp>> listLaunchableApps() async => [
    for (final m in await _channel.callList<Object?>('listLaunchableApps'))
      TrackedApp.fromMap(m as Map<Object?, Object?>),
  ];

  /// Battery optimization settings (or App info). false — nothing opened.
  Future<bool> openBatterySettings() async =>
      await _channel.call<bool>('openBatterySettings') ?? false;
}
