#!/usr/bin/env bash
# Проверка, что Kotlin-код компилируется, — без Android SDK.
# Нужна там, где Android SDK недоступен (облачные сессии AI-ассистента:
# dl.google.com закрыт). Компилирует android/app/src/main/kotlin против
# android-all (Robolectric, Maven Central) и flutter_embedding.
# Полная сборка APK — только `flutter build apk` или CI.
#
# Использование: tool/kotlin_check.sh   (кэш — в $PURPOSE_KT_CACHE или /tmp/purpose-kt)
set -euo pipefail

root="$(cd "$(dirname "$0")/.." && pwd)"
cache="${PURPOSE_KT_CACHE:-/tmp/purpose-kt}"
mkdir -p "$cache"
cd "$cache"

kotlin_version=2.2.20
android_all=14-robolectric-10818077

if [ ! -x kotlinc/bin/kotlinc ]; then
  curl -sSfL -o kotlinc.zip "https://github.com/JetBrains/kotlin/releases/download/v$kotlin_version/kotlin-compiler-$kotlin_version.zip"
  unzip -qo kotlinc.zip
fi
if [ ! -f android-all.jar ]; then
  curl -sSfL -o android-all.jar "https://repo1.maven.org/maven2/org/robolectric/android-all/$android_all/android-all-$android_all.jar"
fi
flutter_bin="$(command -v flutter)"
engine="$(cat "$(dirname "$flutter_bin")/internal/engine.version")"
if [ ! -f "flutter_embedding-$engine.jar" ]; then
  curl -sSfL -o "flutter_embedding-$engine.jar" \
    "https://storage.googleapis.com/download.flutter.io/io/flutter/flutter_embedding_release/1.0.0-$engine/flutter_embedding_release-1.0.0-$engine.jar"
fi
# FlutterActivity реализует androidx LifecycleOwner; сам jar лежит на закрытом
# maven.google.com, поэтому компилируем заглушку.
if [ ! -d stub-out ]; then
  mkdir -p stub
  printf 'package androidx.lifecycle\nabstract class Lifecycle\ninterface LifecycleOwner { val lifecycle: Lifecycle }\n' > stub/Lifecycle.kt
  kotlinc/bin/kotlinc stub/Lifecycle.kt -d stub-out 2>&1 | grep -v '^Picked up' || true
fi

rm -rf out
mapfile -t sources < <(find "$root/android/app/src/main/kotlin" -name '*.kt')
kotlinc/bin/kotlinc \
  -cp "android-all.jar:flutter_embedding-$engine.jar:stub-out" \
  -jvm-target 17 -Werror -d out "${sources[@]}" 2>&1 | grep -v '^Picked up' || true
test -d out/io && echo "Kotlin: OK"
