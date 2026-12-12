import 'package:material_ui/material_ui.dart';

import 'core/native/purpose_channel.dart';
import 'features/home/home_page.dart';

/// Root widget: theme and the first screen.
class PurposeApp extends StatelessWidget {
  const PurposeApp({super.key, required this.channel});

  final PurposeChannel channel;

  @override
  Widget build(BuildContext context) {
    const seed = Color(0xFF7C6CFF); // = Palette.ACCENT of the native screens
    return MaterialApp(
      title: 'Purpose',
      debugShowCheckedModeBanner: false,
      theme: ThemeData(colorScheme: ColorScheme.fromSeed(seedColor: seed)),
      darkTheme: ThemeData(
        colorScheme: ColorScheme.fromSeed(
          seedColor: seed,
          brightness: Brightness.dark,
        ),
      ),
      home: HomePage(channel: channel),
    );
  }
}
