package io.github.evgeniytsupikov.purpose.channel

import io.flutter.plugin.common.BinaryMessenger
import io.flutter.plugin.common.MethodCall
import io.flutter.plugin.common.MethodChannel

/** Handles one MethodChannel method. */
typealias MethodHandler = (call: MethodCall, result: MethodChannel.Result) -> Unit

/**
 * The only Flutter ↔ Kotlin link. Methods come in groups (one file per group,
 * e.g. [AppMethods]); the full list with arguments and answers is in CLAUDE.md.
 * Dart side: `lib/core/native/purpose_channel.dart`.
 */
object NativeChannel {
    const val NAME = "io.github.evgeniytsupikov.purpose/native"

    fun register(messenger: BinaryMessenger, groups: List<Map<String, MethodHandler>>) {
        val handlers = groups.fold(emptyMap<String, MethodHandler>()) { all, group ->
            check(all.keys.intersect(group.keys).isEmpty()) { "Duplicate channel method" }
            all + group
        }
        MethodChannel(messenger, NAME).setMethodCallHandler { call, result ->
            handlers[call.method]?.invoke(call, result) ?: result.notImplemented()
        }
    }
}
