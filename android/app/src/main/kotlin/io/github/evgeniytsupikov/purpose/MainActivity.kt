package io.github.evgeniytsupikov.purpose

import android.content.Intent
import io.flutter.embedding.android.FlutterActivity
import io.flutter.embedding.engine.FlutterEngine
import io.github.evgeniytsupikov.purpose.channel.AppMethods
import io.github.evgeniytsupikov.purpose.channel.DebugMethods
import io.github.evgeniytsupikov.purpose.channel.ExportMethods
import io.github.evgeniytsupikov.purpose.channel.JournalMethods
import io.github.evgeniytsupikov.purpose.channel.NativeChannel
import io.github.evgeniytsupikov.purpose.channel.SettingsMethods

/** The Flutter UI. Talks to the native part only through [NativeChannel]. */
class MainActivity : FlutterActivity() {

    private val export = ExportMethods(this)

    override fun configureFlutterEngine(flutterEngine: FlutterEngine) {
        super.configureFlutterEngine(flutterEngine)
        NativeChannel.register(
            flutterEngine.dartExecutor.binaryMessenger,
            listOf(
                AppMethods.handlers(this),
                JournalMethods.handlers(this),
                SettingsMethods.handlers(this),
                DebugMethods.handlers(),
                export.handlers(),
            ),
        )
    }

    /** FlutterActivity is a plain Activity: the system file pickers answer here. */
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        if (!export.onActivityResult(requestCode, resultCode, data)) {
            super.onActivityResult(requestCode, resultCode, data)
        }
    }
}
