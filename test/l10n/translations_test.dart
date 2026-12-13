import 'dart:convert';
import 'dart:io';

import 'package:flutter_test/flutter_test.dart';

Map<String, Object?> arb(String code) =>
    jsonDecode(File('lib/l10n/app_$code.arb').readAsStringSync())
        as Map<String, Object?>;

Set<String> keys(Map<String, Object?> m) =>
    m.keys.where((k) => !k.startsWith('@')).toSet();

/// `{name}` placeholders used by a message.
Set<String> placeholders(String text) =>
    RegExp(r'\{(\w+)[,}]').allMatches(text).map((m) => m.group(1)!).toSet();

void main() {
  final en = arb('en');

  for (final code in ['ru', 'uk', 'de']) {
    test('$code has exactly the keys of the English template', () {
      final other = arb(code);
      expect(keys(other).difference(keys(en)), isEmpty, reason: 'extra keys');
      expect(keys(en).difference(keys(other)), isEmpty, reason: 'missing keys');
    });

    test('$code uses the same placeholders as English', () {
      final other = arb(code);
      for (final k in keys(en)) {
        expect(
          placeholders(other[k]! as String),
          placeholders(en[k]! as String),
          reason: 'placeholders of "$k" in $code',
        );
      }
    });
  }
}
