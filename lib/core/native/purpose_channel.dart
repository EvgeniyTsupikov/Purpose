import 'package:flutter/services.dart';

/// The only Flutter → Kotlin link (`MethodChannel`).
///
/// Feature-agnostic: each feature wraps the methods it needs in its own API
/// class (e.g. `features/journal/journal_api.dart`). The method list with
/// arguments and answers is in CLAUDE.md; Kotlin side: `channel/` package.
class PurposeChannel {
  PurposeChannel({MethodChannel? channel})
    : _channel = channel ?? const MethodChannel(channelName);

  static const channelName = 'io.github.evgeniytsupikov.purpose/native';

  final MethodChannel _channel;

  Future<T?> call<T>(String method, [Map<String, Object?>? arguments]) =>
      _channel.invokeMethod<T>(method, arguments);

  Future<Map<Object?, Object?>> callMap(
    String method, [
    Map<String, Object?>? arguments,
  ]) async =>
      await _channel.invokeMapMethod<Object?, Object?>(method, arguments) ??
      const {};

  Future<List<T>> callList<T>(
    String method, [
    Map<String, Object?>? arguments,
  ]) async => await _channel.invokeListMethod<T>(method, arguments) ?? const [];
}
