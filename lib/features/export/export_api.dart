import '../../core/native/purpose_channel.dart';

/// What an import did.
class ImportResult {
  const ImportResult({
    required this.imported,
    required this.skipped,
    required this.settingsApplied,
  });

  /// New sessions added.
  final int imported;

  /// Sessions already here (same id) — left untouched.
  final int skipped;
  final bool settingsApplied;

  factory ImportResult.fromMap(Map<Object?, Object?> m) => ImportResult(
    imported: (m['imported'] as num? ?? 0).toInt(),
    skipped: (m['skipped'] as num? ?? 0).toInt(),
    settingsApplied: m['settingsApplied'] == true,
  );
}

/// Export / import channel methods (spec, section 7). Errors come as
/// `PlatformException` with a user-facing message.
class ExportApi {
  const ExportApi(this._channel);

  final PurposeChannel _channel;

  /// System "Share" with the JSON text.
  Future<void> share() => _channel.call<void>('shareExport');

  /// "Save as" dialog; false — cancelled.
  Future<bool> saveToFile() async =>
      await _channel.call<bool>('saveExport') ?? false;

  /// File picker; null — cancelled.
  Future<ImportResult?> importFile() async {
    final map = await _channel.call<Map<Object?, Object?>>('importFile');
    return map == null ? null : ImportResult.fromMap(map);
  }
}
