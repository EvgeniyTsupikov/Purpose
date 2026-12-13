#!/usr/bin/env bash
# Compiles the Kotlin code and runs the Kotlin unit tests without the Android SDK.
# Meant for places without the SDK (AI assistant cloud sessions: dl.google.com is
# blocked). Compiles android/app/src/main/kotlin against android-all (Robolectric,
# Maven Central) and flutter_embedding, then runs android/app/src/test/kotlin with JUnit.
# A full APK build needs `flutter build apk` or CI.
#
# Usage: tool/kotlin_check.sh   (cache in $PURPOSE_KT_CACHE or /tmp/purpose-kt)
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
# FlutterActivity implements androidx LifecycleOwner; that jar lives on the blocked
# maven.google.com, so compile a stub instead.
# Test runtime: JUnit, Hamcrest, org.json (real implementation; the same version as
# testImplementation in android/app/build.gradle.kts).
for jar in junit/junit/4.13.2/junit-4.13.2 org/hamcrest/hamcrest-core/1.3/hamcrest-core-1.3 org/json/json/20240303/json-20240303; do
  name="$(basename "$jar").jar"
  [ -f "$name" ] || curl -sSfL -o "$name" "https://repo1.maven.org/maven2/$jar.jar" \
    || curl -sSfL -o "$name" "https://repo.maven.apache.org/maven2/$jar.jar"
done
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
test -d out/io || exit 1
echo "Kotlin: compiles"

rm -rf test-out
mapfile -t tests < <(find "$root/android/app/src/test/kotlin" -name '*.kt')
kotlinc/bin/kotlinc \
  -cp "out:junit-4.13.2.jar:android-all.jar" \
  -jvm-target 17 -Werror -d test-out "${tests[@]}" 2>&1 | grep -v '^Picked up' || true
test -d test-out/io || exit 1
mapfile -t classes < <(cd test-out && find . -name '*Test.class' | sed 's|^\./||; s|\.class$||; s|/|.|g')
if java -cp "out:test-out:junit-4.13.2.jar:hamcrest-core-1.3.jar:json-20240303.jar:kotlinc/lib/kotlin-stdlib.jar" \
  org.junit.runner.JUnitCore "${classes[@]}" > test-report.txt 2>&1; then
  grep '^OK' test-report.txt
  echo "Kotlin: OK"
else
  grep -v '^Picked up' test-report.txt | grep -vE '^\s+at (org\.junit|java\.|jdk\.|sun\.)'
  exit 1
fi
