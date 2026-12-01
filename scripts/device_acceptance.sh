#!/usr/bin/env bash
# Instrumented Compose journey on a connected emulator/device; screenshots land in docs/evidence/.
set -euo pipefail
mkdir -p docs/evidence
adb install -r -t android/app/build/outputs/apk/debug/app-debug.apk
adb install -r -t android/app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
adb shell am instrument -w -r id.tilas.demo.test/androidx.test.runner.AndroidJUnitRunner | tee docs/evidence/instrumentation.txt
# Android's shell may return zero even when the test runner reports failure.
grep -Eq '^OK \([0-9]+ tests\)' docs/evidence/instrumentation.txt
adb pull /sdcard/Android/data/id.tilas.demo/files/. docs/evidence/screenshots
