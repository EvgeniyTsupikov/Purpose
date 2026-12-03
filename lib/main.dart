import 'package:material_ui/material_ui.dart';

import 'native/purpose_channel.dart';
import 'pages/home_page.dart';

void main() {
  runApp(PurposeApp(channel: PurposeChannel()));
}

class PurposeApp extends StatelessWidget {
  const PurposeApp({super.key, required this.channel});

  final PurposeChannel channel;

  @override
  Widget build(BuildContext context) {
    const seed = Color(0xFF7C6CFF);
    return MaterialApp(
      title: 'Purpose',
      debugShowCheckedModeBanner: false,
      theme: ThemeData(
        colorScheme: ColorScheme.fromSeed(seedColor: seed),
      ),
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
