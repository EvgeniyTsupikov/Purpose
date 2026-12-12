package io.github.evgeniytsupikov.purpose

import io.flutter.embedding.android.FlutterActivity
import io.flutter.embedding.engine.FlutterEngine
import io.github.evgeniytsupikov.purpose.channel.AppMethods
import io.github.evgeniytsupikov.purpose.channel.DebugMethods
import io.github.evgeniytsupikov.purpose.channel.JournalMethods
import io.github.evgeniytsupikov.purpose.channel.NativeChannel
import io.github.evgeniytsupikov.purpose.channel.SettingsMethods

/** The Flutter UI. Talks to the native part only through [NativeChannel]. */
class MainActivity : FlutterActivity() {

    override fun configureFlutterEngine(flutterEngine: FlutterEngine) {
        super.configureFlutterEngine(flutterEngine)
        NativeChannel.register(
            flutterEngine.dartExecutor.binaryMessenger,
            listOf(
                AppMethods.handlers(this),
                JournalMethods.handlers(this),
                SettingsMethods.handlers(this),
                DebugMethods.handlers(),
            ),
        )
    }
}
