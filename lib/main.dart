import 'package:material_ui/material_ui.dart';

import 'app.dart';
import 'core/native/purpose_channel.dart';

void main() {
  runApp(PurposeApp(channel: PurposeChannel()));
}
