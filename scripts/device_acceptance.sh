#!/usr/bin/env bash
set -euo pipefail
mkdir -p docs/evidence-b
adb install -r android/app/build/outputs/apk/debug/app-debug.apk
adb install -r android/app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
adb shell am instrument -w -r id.tilas.demo.test/androidx.test.runner.AndroidJUnitRunner | tee docs/evidence-b/instrumentation.txt
# Android's shell may return zero even when the test runner reports failure.
grep -Eq '^OK \([0-9]+ tests\)' docs/evidence-b/instrumentation.txt
adb pull /sdcard/Android/data/id.tilas.demo/files/. docs/evidence-b/screenshots
python3 scripts/process_restart_smoke.py --adb adb --serial emulator-5554 --clear-demo-data --output docs/evidence-b/restart
