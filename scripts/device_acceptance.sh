#!/usr/bin/env bash
# Instrumented Compose journey on the connected physical test phone; screenshots land in docs/evidence/.
set -euo pipefail
mkdir -p docs/evidence
screen_timeout=$(adb shell settings get system screen_off_timeout | tr -d '\r')
case "$screen_timeout" in ''|*[!0-9]*) echo "Cannot read the phone's screen timeout" >&2; exit 1 ;; esac
trap 'adb shell settings put system screen_off_timeout "$screen_timeout" >/dev/null' EXIT
# A sleeping/locked display removes Compose hierarchies midway through the suite.
adb shell settings put system screen_off_timeout 600000
adb install -r -t android/app/build/outputs/apk/debug/app-debug.apk
adb install -r -t android/app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
adb shell input keyevent KEYCODE_WAKEUP
adb shell wm dismiss-keyguard
adb shell am instrument -w -r id.tilas.demo.test/androidx.test.runner.AndroidJUnitRunner | tee docs/evidence/instrumentation.txt
# Android's shell may return zero even when the test runner reports failure.
grep -Eq '^OK \([0-9]+ tests\)' docs/evidence/instrumentation.txt
adb pull /sdcard/Android/data/id.tilas.demo/files/. docs/evidence/screenshots
