## Repeating emulator checks

Install both debug APKs only after confirming each adb install succeeds. Verify versionName 0.2.0-m2 before running AndroidJUnitRunner. A failed app install can otherwise run new tests against an old installed APK.

Run process_restart_smoke.py after instrumentation; it requires --clear-demo-data and clears only id.tilas.demo. Run map_smoke.py last: it grants location permissions on an explicitly selected emulator, loads network tiles, saves a screenshot, and returns to Demo. Its synthetic GPS input is not evidence of field accuracy. Both accept --adb, --serial and --output.
